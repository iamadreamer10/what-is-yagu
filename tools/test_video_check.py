"""tools/video-check.py 단위 테스트. 층: L1 (파일은 임시 폴더, 네트워크는 쓰지 않는다).

수용 기준 (Issue #62):
    AC-62-01 영상 ID 모으기와 결과 판정(있음/없음/확인 실패)
    AC-62-02 깨진 영상이 없으면 종료 코드 0, 있으면 1

실행: python -m unittest discover -s tools -p "test_*.py"
"""

import importlib.util
import io
import tempfile
import unittest
from pathlib import Path

_spec = importlib.util.spec_from_file_location("video_check", Path(__file__).with_name("video-check.py"))
vc = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(vc)


class CollectVideosTest(unittest.TestCase):
    """AC-62-01 (L1): 머리말에서 영상 ID 모으기"""

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.root = Path(self.tmp.name)

    def tearDown(self):
        self.tmp.cleanup()

    def write(self, name, text):
        path = self.root / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text, encoding="utf-8")

    def test_AC_62_01_장면과_밈_영상_ID를_문서_이름과_함께_모은다(self):
        self.write("basics/a.md", '---\nslug: a\nscene_video_id: AAAAAAAAAAA\nscene_video_title: "제목: 콜론"\n---\n본문\n')
        self.write("basics/b.md", "---\nslug: b\nmeme_video_id: BBBBBBBBBBB\nmeme_video_title: 밈\n---\n")
        videos = vc.collect_videos(self.root)
        self.assertEqual(
            videos,
            [
                vc.Video("basics/a.md", "scene_video_id", "AAAAAAAAAAA"),
                vc.Video("basics/b.md", "meme_video_id", "BBBBBBBBBBB"),
            ],
        )

    def test_AC_62_01_한_문서에_두_영상이_있으면_둘_다_모은다(self):
        self.write("c.md", "---\nmeme_video_id: MMMMMMMMMMM\nscene_video_id: SSSSSSSSSSS\n---\n")
        ids = [v.video_id for v in vc.collect_videos(self.root)]
        self.assertEqual(ids, ["SSSSSSSSSSS", "MMMMMMMMMMM"])

    def test_AC_62_01_따옴표로_감싼_ID도_읽는다(self):
        self.write("q.md", "---\nscene_video_id: \"-_juxh9DyL2\"\n---\n")
        self.assertEqual(vc.collect_videos(self.root)[0].video_id, "-_juxh9DyL2")

    def test_AC_62_01_머리말_밖이나_영상이_없는_문서는_건너뛴다(self):
        self.write("none.md", "---\nslug: none\n---\nscene_video_id: XXXXXXXXXXX\n")
        self.write("nofront.md", "scene_video_id: YYYYYYYYYYY\n")
        self.write("unclosed.md", "---\nscene_video_id: ZZZZZZZZZZZ\n")
        self.write("empty.md", "---\nscene_video_id:\n---\n")
        self.assertEqual(vc.collect_videos(self.root), [])


class JudgeTest(unittest.TestCase):
    """AC-62-01 (L1): oEmbed 응답으로 있음/없음/확인 실패 판정"""

    def test_AC_62_01_200이면_있음(self):
        self.assertEqual(vc.judge(200), vc.FOUND)

    def test_AC_62_01_404_401_403이면_없음(self):
        for status in (404, 401, 403):
            with self.subTest(status=status):
                self.assertEqual(vc.judge(status), vc.MISSING)

    def test_AC_62_01_네트워크_오류나_다른_응답이면_확인_실패(self):
        for status in (None, 400, 429, 500, 503):
            with self.subTest(status=status):
                self.assertEqual(vc.judge(status), vc.UNKNOWN)

    def test_AC_62_01_같은_ID는_한_번만_조회한다(self):
        calls = []

        def fake(video_id):
            calls.append(video_id)
            return 200

        videos = [vc.Video("a.md", "scene_video_id", "AAAAAAAAAAA"), vc.Video("b.md", "meme_video_id", "AAAAAAAAAAA")]
        results = vc.check(videos, fake)
        self.assertEqual(calls, ["AAAAAAAAAAA"])
        self.assertEqual([r[1] for r in results], [vc.FOUND, vc.FOUND])


class ExitCodeTest(unittest.TestCase):
    """AC-62-02 (L1): 종료 코드와 출력"""

    videos = [
        vc.Video("basics/ok.md", "scene_video_id", "OKOKOKOKOKO"),
        vc.Video("basics/gone.md", "scene_video_id", "GONEGONEGON"),
        vc.Video("basics/flaky.md", "meme_video_id", "FLAKYFLAKYF"),
    ]

    def run_report(self, statuses):
        out = io.StringIO()
        code = vc.report(vc.check(self.videos, statuses.get), out)
        return code, out.getvalue()

    def test_AC_62_02_깨진_영상이_없으면_0(self):
        code, out = self.run_report({"OKOKOKOKOKO": 200, "GONEGONEGON": 200, "FLAKYFLAKYF": 200})
        self.assertEqual(code, 0)
        self.assertNotIn("[없음]", out)

    def test_AC_62_02_깨진_영상이_있으면_1이고_문서_이름을_출력한다(self):
        code, out = self.run_report({"OKOKOKOKOKO": 200, "GONEGONEGON": 404, "FLAKYFLAKYF": 200})
        self.assertEqual(code, 1)
        self.assertIn("[없음] basics/gone.md", out)
        self.assertNotIn("basics/ok.md", out)

    def test_AC_62_02_확인_실패만_있으면_깨진_것으로_보지_않아_0(self):
        code, out = self.run_report({"OKOKOKOKOKO": 200, "GONEGONEGON": 200, "FLAKYFLAKYF": None})
        self.assertEqual(code, 0)
        self.assertIn("[확인 실패] basics/flaky.md", out)
        self.assertNotIn("[없음]", out)


if __name__ == "__main__":
    unittest.main()
