"""응원팀 알맹이(content/quiz/quiz.yaml)의 결과가 한 팀에 쏠리는지 숫자로 보여 준다. (F2 명세 6.4)

알맹이를 넣거나 바꿀 때 사람이 돌린다. 알려 주기만 하고, 쏠렸는지는 사람이 판단한다.

사용법:
    python tools/quiz-balance.py                    # content/ 를 본다
    python tools/quiz-balance.py --content <폴더>   # 다른 콘텐츠 폴더를 볼 때

알려 주는 것:
    1. 팀마다 1위로 나온 비율과 결과에 나온 비율, 한 번도 1위가 되지 않은 팀
    2. "고른 답과 잘 맞는 팀이에요"가 나온 비율
    3. "(임시)" 글이 남은 곳

계산은 서비스와 같은 자바 코드가 한다 (backend의 QuizBalance, D-137). JDK 21이 필요하고 DB는 필요 없다.
종료 코드: 계산했으면 0, 콘텐츠를 읽을 수 없거나 실행에 실패하면 1.
"""

import argparse
import os
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent


def main() -> int:
    sys.stdout.reconfigure(encoding="utf-8")
    parser = argparse.ArgumentParser(description="응원팀 쏠림 검사")
    parser.add_argument("--content", type=Path, default=ROOT / "content")
    content = parser.parse_args().content.resolve()

    backend = ROOT / "backend"
    gradlew = [str(backend / "gradlew.bat")] if os.name == "nt" else ["sh", str(backend / "gradlew")]
    with tempfile.TemporaryDirectory() as tmp:
        report = Path(tmp) / "report.md"
        command = [*gradlew, "-q", "--console=plain", "quizBalance",
                   f"-PquizContent={content}", f"-PquizReport={report}"]
        done = subprocess.run(command, cwd=backend, stdout=subprocess.DEVNULL)
        if done.returncode != 0 or not report.exists():
            print("실행하지 못했다. 위의 오류를 본다", file=sys.stderr)
            return 1
        text = report.read_text(encoding="utf-8")
    print(text, end="")
    return 1 if text.startswith("오류") else 0


if __name__ == "__main__":
    sys.exit(main())
