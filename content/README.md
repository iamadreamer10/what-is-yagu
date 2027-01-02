# content: 서비스에 나가는 콘텐츠

> 서비스 화면에 나가는 데이터와 문서를 모두 여기에 둔다 (D-068). 앱이 시작할 때 이 폴더를 읽어 콘텐츠 표를 통째로 바꾼다. 고칠 때는 PR을 거친다.
> 모두 사람이 옮기거나 쓴 것이다. 자동 수집이 아니다 (D-047). 기록(`team_standings`, `*_top5`)은 내가 기록 화면을 보고 캡처한 것을 AI가 옮겨 적었다 (2026-11-29). `teams.csv`, `korean_series_winners.csv`는 AI 초안을 내가 확인했다.

## 폴더

```
content/
├─ records/<시즌>/   팀 순위, 타자·투수 TOP 5 (csv)
├─ teams/            구단 기본 정보, 한국시리즈 우승, 구장 정보, 응원가, 대표 선수, 팀 특이사항 (csv)
├─ stat-guides/      기록 기준표 (csv)
├─ quiz/             응원팀 알맹이: 질문, 선택지, 어울리는 팀과 점수, 이유 문장 (yaml)
├─ docs/basics/      야구 기본 문서 (md + 머리말)
├─ docs/league/      리그 운영 문서 (md + 머리말)
├─ images/           문서에 넣는 직접 그린 그림 (svg). 앱이 아니라 nginx가 /images/ 로 내보낸다 (D-115, D-118)
└─ sources/          DB에 넣지 않는 원자료 (올스타 팬 투표, 대표 선수 검수 메모)
```

- 표는 CSV(UTF-8, 첫 줄은 칸 이름)로 둔다. 응원팀 알맹이만 YAML 파일 하나다 (D-136).
- 문서는 Markdown이고, 맨 위 머리말(front matter)에 아래 "문서 머리말 칸"을 적는다. 본문은 `## 정의`, `## 풀이`, `## 밈` 순서다. 밈은 없어도 된다.
- 화면과 API는 자연 키(팀 짧은 이름, 문서 slug)로 가리킨다. 통째로 바꿔도 링크가 깨지지 않는다.
- 아직 없는 폴더는 처음 파일을 넣을 때 만든다.

### 문서 머리말 칸

적재할 때 아래 칸만 받는다. 모르는 칸이 있으면 적재가 멈춘다 (`backend/.../content/ContentParser.java`의 `FRONT_KEYS`).

| 칸 | 필수 | 설명 |
| --- | --- | --- |
| `slug` | 예 | 자연 키. 파일 이름과 같다. 문서 전체에서 겹치면 안 된다 |
| `title` | 예 | 제목 |
| `kind` | 예 | `BASICS` 또는 `LEAGUE`. 들어 있는 폴더(`docs/basics/`, `docs/league/`)와 같아야 한다 |
| `who` | 예 | "누가" 꼬리표 목록: `PITCHER`, `BATTER`, `RUNNER`, `FIELDER`, `UMPIRE_BENCH`, `STANDS` |
| `emotions` | 예 | "감정" 꼬리표 목록: `CHEER`(환호), `SIGH`(한숨), `TENSE`(긴장), `BUZZ`(웅성) |
| `related` | 예 | 관련 문서 slug 목록. 없으면 `[]`. 있는 문서여야 하고 자기 자신은 안 된다 (AC-F1-15) |
| `display_order` | 예 | 목록 순서. 같은 종류 안에서 겹치면 안 된다 |
| `meme_video_id`, `meme_video_title` | 아니오 | 밈 유튜브 영상 ID와 제목. 둘 다 있거나 둘 다 없다. 본문에 밈이 없으면 둘 수 없다 (D-107) |
| `scene_video_id`, `scene_video_title` | 아니오 | 실제 경기 장면 유튜브 영상 ID와 제목. 둘 다 있거나 둘 다 없다 (D-108) |
| `meme_video_vertical`, `scene_video_vertical` | 아니오 | 세로 영상(쇼츠)이면 `true`. 안 적으면 가로다. 그 영상이 있을 때만 둔다 (D-127) |
| `diagram`, `diagram_alt` | 아니오 | `images/` 안의 그림 파일 이름(영문 소문자·숫자·`-`, `.svg`)과 그림을 글로 옮긴 한 줄. 둘 다 있거나 둘 다 없고, 파일이 있어야 한다 (D-115) |
| `stat_links` | 아니오 | 기록 읽는 법의 부문 코드 목록(`avg`, `hr`, `era` …, TOP 5의 15개 부문). 그 부문 카드로 잇는다 (D-116) |

### 응원팀 알맹이 쓰는 법 (`quiz/quiz.yaml`)

모양과 검사 전체는 `docs/specs/009-M2-응원팀/spec.md` 6.1과 6.6에 있다. 틀린 곳이 있으면 모두 모아 알리고 적재가 멈춘다.

```yaml
questions:
  - text: (임시) 질문 1            # 100자까지
    choices:
      - text: (임시) 선택지 1      # 50자까지
        teams:                     # 어울리는 팀만 적는다. 1팀 이상
          - { team: KT, score: 3, reasons: ["(임시) 이유 문장"] }   # 점수는 1 이상의 정수, 이유는 1개 이상, 하나에 100자까지
```

- 번호는 쓰지 않는다. 적은 순서가 화면 순서다.
- "상관없어요"는 적지 않는다. 프로그램이 질문마다 맨 끝에 붙인다.
- 유니폼 색을 묻는 질문에만 `color: true`를 적는다. 하나까지만 둔다.
- `team`은 `teams.csv`의 짧은 이름(`short_name`)이다.
- 들여쓰기는 탭이 아니라 빈칸으로 한다. 글이 숫자로만 되어 있거나 `: `, ` #`가 들어가면 따옴표로 감싼다.
- 넣거나 바꾼 뒤 `python tools/quiz-balance.py`를 돌리면 틀린 곳, 팀마다 나오는 비율, 임시 글이 남은 곳을 알려 준다 (명세 6.4). JDK 21이 필요하고 DB는 필요 없다.

## 파일

| 파일 | 내용 | 상태 |
| --- | --- | --- |
| `records/2026/team_standings.csv` | 팀 순위 10개 구단 | 순위는 화면 그대로 (아래) |
| `records/2026/batting_top5.csv` | 타자 8개 부문 TOP 5 (타율, 홈런, 타점, 득점, 도루, 출루율, 장타율, OPS) | 다 받음 |
| `records/2026/pitching_top5.csv` | 투수 7개 부문 TOP 5 (평균자책점, 승, 홀드, 세이브, 삼진, 이닝, WHIP) | 다 받음 |
| `records/2026/season.csv` | 시즌 기준 날짜(`as_of`). 2026은 정규시즌 마지막 날 | 2026-10-12 (정규시즌 마지막 날, 한국시리즈는 11-08 종료. 나, 2026-12-04) |
| `teams/teams.csv` | 10개 구단 기본 정보 (code, 정식 이름, 연고지, 홈구장, 대표 색, 공식 사이트) | AI 초안, 나 확인 (LG·두산은 2027 시즌부터 임시 구장) |
| `teams/korean_series_winners.csv` | 1982~2026 한국시리즈 우승팀 (그때 이름, 지금 구단) | AI 초안, 나 확인 |
| `teams/featured_players.csv` | 팀마다 대표 선수 3명 (season, team, player, position_group, fact, source). 적은 순서가 화면 순서 (D-087) | 나 고름, AI 확인 (2026-12-07). 적재함 |
| `teams/team_notes.csv` | 팀 특이사항 (season, team, note, source) (D-087) | AI 초안, 나 지정 (2026-12-07). 적재함 |
| `teams/stadiums.csv` | 구장 사실 (name, opened_year, capacity, roof, source, lat, lng). 이름은 `teams.csv`의 home_stadium과 같아야 한다 (D-093, D-095) | 9개 구장 모두 좌표 있음 (2026-12-08) |
| `teams/cheer_songs.csv` | 팀 대표 응원가 (team, title, source). 영상 주소는 두지 않고 유튜브 검색 링크를 만든다 (D-092) | 10개 팀 모두 씀, 출처는 5개 팀만 (2026-12-08) |
| `teams/transfers.csv` | 기록을 낸 뒤 팀을 옮긴 선수 (player, from_team, to_team, source). 팀 상세의 TOP 5 선수에 반영 (D-088) | 나 지정 (2026-12-07). 다른 TOP 5 선수의 이동은 아직 확인 전 |
| `stat-guides/stat_guides.csv` | 기록 기준표, 등급 부문 4개(타율·홈런·도루·평균자책점) (category, basis_season, better, min_value, max_value, grade, label, explanation, term_slugs). 구간 시작 포함, 끝 미포함 (D-048, D-098) | 4개 부문 구간·한 줄까지 씀, 풀이는 비워 둠 (2026-12-08, D-100). 구간·한 줄·풀이는 내가 쓴다. 쓰는 법은 `docs/specs/005-4주차-개발/stat-guide-worksheet.md` |
| `stat-guides/stat_notes.csv` | 나머지 TOP 5 부문 11개의 "어떻게 쌓이나" 설명 (category, basis_season, note, term_slugs) (D-098) | 11개 부문과 타율·평균자책점 설명 씀 (2026-12-08) |
| `quiz/quiz.yaml` | 응원팀 알맹이 (D-136) | 모두 "(임시)" 글이다. 점수에도 뜻이 없다. 진짜 내용은 내가 나중에 정한다 (D-135) |
| `sources/allstar_fan_votes.csv` | 2024~2026 올스타전 팬 투표 후보 전체 득표 (year, league, position, player, team, fan_votes, player_votes, total_score). 대표 선수 사실 한 줄의 출처로만 쓴다 (D-087) | 내가 준 이미지를 AI가 옮김. 2024 서호철 총점은 계산값 |
| `sources/featured_candidates_review.md` | 대표 선수 고르는 기준과 후보 검수 메모. 적재하지 않는다 | 2026-12-07 초안 |
| `docs/basics/*.md` | 야구 기본 문서 29개 (D-070, D-112, D-114, D-125) | AI 초안, 나 검토 (2026-12-13, #57). `batting-order`는 AI 초안, 나 검토 (2026-12-20, #82). `rainout`·`video-review`는 리그규정으로 확인 (2026-12-20, #61) |
| `docs/league/*.md` | 리그 운영 문서 5개 (`teams`, `regular-season`, `postseason`, `standings-rules`, `schedule`) | AI 초안, 나 확인 (2026-12-16, #60). 리그규정과 대조해 `schedule`·`standings-rules` 한 줄씩 고침 (2026-12-20) |
| `images/positions.svg` | 수비 위치 그림. 야구 기본 문서 1개가 쓴다 (D-115) | 2026-12-13 (#57) |
| `images/rainout.svg` | 우천 취소 갈래 흐름도. 야구 기본 문서 1개가 쓴다 (D-124) | 2026-12-17 (#79) |

- 같은 순위(동률)는 화면 그대로 같은 숫자로 두었다 (타점 4위 2명, 득점 5위 2명, 승 1위 2명·5위 3명, 홀드 3위 3명, WHIP 2위 2명). 그래서 부문에 따라 5명보다 많다.
- 이닝은 화면 표기 그대로 "172 2/3"처럼 적었다 (1/3 = 아웃 1개).
- 출처: (화면 출처를 적는다)

## 참고

- 팀 순위의 `rank`는 정규시즌 승률 순서다 (KT 1위). 처음 받은 화면은 1위 삼성, 2위 KT로 표시돼 있었는데, 승률·게임차와 맞는 정규시즌 순위로 바꿨다 (나, 2026-11-29).
- 한국시리즈 우승팀은 `korean_series_winners.csv`에서 가져와 화면에서 황금색 띠로 구분한다 (나, 2026-11-29). 2026 우승팀은 삼성이다.
- 승·패·무, 승률, 게임차 숫자는 계산과 모두 맞는다.
- 구단 정보는 10구단 체제가 된 2015년 이후만 둔다 (D-059). 단, 한국시리즈 우승 기록은 전신 시절까지 모두 둔다 (D-060). `verify`·`note` 칸은 확인이 필요한 곳이다.
- 대표 색은 이름만 적었다. 화면에 쓸 색상 코드는 3-1 와이어프레임 때 정한다.
- 우승 횟수·연도와 해마다의 우승팀은 `korean_series_winners.csv` 한 곳에만 둔다. 팀 표와 순위 표에는 다시 적지 않는다 (같은 정보를 두 곳에 두지 않기 위해). DB에서는 우승 목록이 팀을 외래키로 가리키고(현대는 비움), 횟수는 세어서 낸다.
