"""근거 문서에 넣은 유튜브 영상(장면 영상, 밈 영상) 중 없어진 것을 찾는다.

장면 영상은 개인 채널에서도 고르므로 언젠가 지워질 수 있다. 깨진 영상은 사람이 다시 고른다. (D-111)
이 스크립트는 알려 주기만 하고 문서를 고치지 않는다.

사용법:
    python tools/video-check.py                       # content/docs 아래 전부 확인
    python tools/video-check.py --root content/docs   # 다른 폴더를 볼 때

하는 일:
    1. content/docs/**/*.md 머리말에서 scene_video_id, meme_video_id 를 모은다 (ContentParser와 같은 칸)
    2. 영상마다 유튜브 공개 oEmbed(https://www.youtube.com/oembed?url=...&format=json)를 한 번 부른다
       (크롤링이 아니라 공개 조회 엔드포인트다)
    3. 판정: 있음(200) / 없음(404, 401·403 = 지워졌거나 비공개·퍼가기 막힘이라 화면에 못 띄움)
       / 확인 실패(그 밖의 응답, 네트워크 오류)
    4. 없음만 문서 이름과 함께 출력한다. 확인 실패는 따로 알려 준다(깨졌다고 보지 않는다)

종료 코드: 없어진 영상이 없으면 0, 하나라도 있으면 1.

테스트(L1, 네트워크 없음): python -m unittest discover -s tools -p "test_*.py"
"""

import argparse
import sys
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path
from typing import Callable, NamedTuple

VIDEO_FIELDS = ("scene_video_id", "meme_video_id")  # ContentParser의 영상 칸 (D-107, D-115)
OEMBED = "https://www.youtube.com/oembed?url={url}&format=json"

FOUND = "있음"
MISSING = "없음"
UNKNOWN = "확인 실패"


class Video(NamedTuple):
    doc: str  # 문서 경로 (root 기준)
    field: str  # 머리말 칸 이름
    video_id: str


def front_matter(text: str) -> dict:
    """문서 맨 앞 --- 사이의 '키: 값' 줄을 읽는다. 머리말이 없으면 빈 dict."""
    lines = text.lstrip("﻿").splitlines()
    if not lines or lines[0].strip() != "---":
        return {}
    fields = {}
    for line in lines[1:]:
        if line.strip() == "---":
            return fields
        key, sep, value = line.partition(":")
        if not sep or line[:1].isspace():
            continue
        value = value.strip()
        if len(value) >= 2 and value[0] == value[-1] and value[0] in "\"'":
            value = value[1:-1]
        fields[key.strip()] = value
    return {}  # 닫는 --- 가 없으면 머리말로 보지 않는다


def collect_videos(root: Path) -> list:
    """root 아래 모든 .md 문서에서 영상 ID를 모은다. 문서 이름 순."""
    videos = []
    for path in sorted(root.rglob("*.md")):
        fields = front_matter(path.read_text(encoding="utf-8"))
        for field in VIDEO_FIELDS:
            video_id = fields.get(field, "")
            if video_id:
                videos.append(Video(path.relative_to(root).as_posix(), field, video_id))
    return videos


def judge(status) -> str:
    """oEmbed 응답 코드로 판정한다. status가 None이면 응답을 못 받은 것(네트워크 오류)."""
    if status == 200:
        return FOUND
    if status in (401, 403, 404):
        return MISSING
    return UNKNOWN


def fetch_status(video_id: str, timeout: float = 10.0):
    """oEmbed를 불러 HTTP 응답 코드를 돌려준다. 응답 자체를 못 받으면 None."""
    url = OEMBED.format(url=urllib.parse.quote(f"https://www.youtube.com/watch?v={video_id}", safe=""))
    request = urllib.request.Request(url, headers={"User-Agent": "video-check"})
    try:
        with urllib.request.urlopen(request, timeout=timeout) as response:
            return response.status
    except urllib.error.HTTPError as e:
        return e.code
    except (urllib.error.URLError, OSError):
        return None


def check(videos: list, fetch: Callable = fetch_status) -> list:
    """영상마다 (Video, 판정, 응답 코드)를 돌려준다. 같은 ID는 한 번만 부른다."""
    seen = {}
    results = []
    for video in videos:
        if video.video_id not in seen:
            seen[video.video_id] = fetch(video.video_id)
        status = seen[video.video_id]
        results.append((video, judge(status), status))
    return results


def report(results: list, out=sys.stdout) -> int:
    """없어진 영상만 출력하고 종료 코드를 돌려준다 (없으면 0, 있으면 1)."""
    missing = [r for r in results if r[1] == MISSING]
    unknown = [r for r in results if r[1] == UNKNOWN]
    for video, _, status in missing:
        print(f"[없음] {video.doc}  {video.field}={video.video_id}  (HTTP {status})", file=out)
    for video, _, status in unknown:
        reason = "응답 없음" if status is None else f"HTTP {status}"
        print(f"[확인 실패] {video.doc}  {video.field}={video.video_id}  ({reason})", file=out)
    found = len(results) - len(missing) - len(unknown)
    print(f"영상 {len(results)}개: 있음 {found}, 없음 {len(missing)}, 확인 실패 {len(unknown)}", file=out)
    return 1 if missing else 0


def main() -> None:
    sys.stdout.reconfigure(encoding="utf-8")  # Windows 콘솔에서 한글이 깨지지 않게
    parser = argparse.ArgumentParser(description="근거 문서의 유튜브 영상 중 없어진 것을 찾는다 (D-111)")
    parser.add_argument("--root", type=Path, default=Path("content/docs"), help="문서 폴더 (기본: content/docs)")
    args = parser.parse_args()
    if not args.root.is_dir():
        raise SystemExit(f"문서 폴더를 찾지 못했어요: {args.root}")
    sys.exit(report(check(collect_videos(args.root))))


if __name__ == "__main__":
    main()
