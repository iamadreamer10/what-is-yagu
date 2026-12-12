# content: 서비스에 나가는 콘텐츠

> 서비스 화면에 나가는 데이터와 문서를 모두 여기에 둔다 (D-068). 앱이 시작할 때 이 폴더를 읽어 콘텐츠 표를 통째로 바꾼다. 고칠 때는 PR을 거친다.
> 모두 사람이 옮기거나 쓴 것이다. 자동 수집이 아니다 (D-047). 기록(`team_standings`, `*_top5`)은 내가 기록 화면을 보고 캡처한 것을 AI가 옮겨 적었다 (2026-11-29). `teams.csv`, `korean_series_winners.csv`는 AI 초안을 내가 확인했다.

## 폴더

```
content/
├─ records/<시즌>/   팀 순위, 타자·투수 TOP 5 (csv)
├─ teams/            구단 기본 정보, 한국시리즈 우승, 구장 정보, 응원가, 대표 선수, 팀 특이사항 (csv)
├─ stat-guides/      기록 기준표 (csv)
├─ docs/basics/      야구 기본 문서 (md + 머리말)
├─ docs/league/      리그 운영 문서 (md + 머리말)
└─ sources/          DB에 넣지 않는 원자료 (올스타 팬 투표 등)
```

- 표는 CSV(UTF-8, 첫 줄은 칸 이름)로 둔다.
- 문서는 Markdown이고, 맨 위 머리말(front matter)에 slug, 제목, "누가"·"감정" 꼬리표, 관련 문서를 적는다. 본문은 정의, 풀이, 밈 순서다. 장면 영상·밈 영상은 머리말에 영상 ID와 제목으로 적는다 (D-107, D-108, D-113).
- 화면과 API는 자연 키(팀 짧은 이름, 문서 slug)로 가리킨다. 통째로 바꿔도 링크가 깨지지 않는다.
- 아직 없는 폴더는 처음 파일을 넣을 때 만든다.

## 파일

| 파일 | 내용 | 상태 |
| --- | --- | --- |
| `records/2026/team_standings.csv` | 팀 순위 10개 구단 | 순위는 화면 그대로 (아래) |
| `records/2026/batting_top5.csv` | 타자 8개 부문 TOP 5 (타율, 홈런, 타점, 득점, 도루, 출루율, 장타율, OPS) | 다 받음 |
| `records/2026/pitching_top5.csv` | 투수 7개 부문 TOP 5 (평균자책점, 승, 홀드, 세이브, 삼진, 이닝, WHIP) | 다 받음 |
| `records/2026/season.csv` | 시즌 기준 날짜(`as_of`). 2026은 정규시즌 마지막 날 | 2026-10-12 (정규시즌 마지막 날, 한국시리즈는 11-08 종료. 나, 2026-12-04) |
| `teams/teams.csv` | 10개 구단 기본 정보 (code, 정식 이름, 연고지, 홈구장, 대표 색, 공식 사이트) | AI 초안, 나 확인 (LG·두산은 2027 시즌부터 임시 구장) |
| `teams/korean_series_winners.csv` | 1982~2026 한국시리즈 우승팀 (그때 이름, 지금 구단) | AI 초안, 나 확인 |
| `teams/featured_players.csv` | 팀마다 대표 선수 3명 (season, team, player, position_group, fact, source). 적은 순서가 화면 순서 (D-087) | 나 고름, AI 확인 (2026-12-07). 아직 적재하지 않음 |
| `teams/team_notes.csv` | 팀 특이사항 (season, team, note, source) (D-087) | AI 초안, 나 지정 (2026-12-07). 아직 적재하지 않음 |
| `teams/transfers.csv` | 기록을 낸 뒤 팀을 옮긴 선수 (player, from_team, to_team, source). 팀 상세의 TOP 5 선수에 반영 (D-088) | 나 지정 (2026-12-07). 다른 TOP 5 선수의 이동은 아직 확인 전 |
| `stat-guides/stat_guides.csv` | 기록 기준표, 등급 부문 4개(타율·홈런·도루·평균자책점) (category, basis_season, better, min_value, max_value, grade, label, explanation, term_slugs). 구간 시작 포함, 끝 미포함 (D-048, D-098) | 4개 부문 구간·한 줄까지 씀, 풀이는 비워 둠 (2026-12-08, D-100). 구간·한 줄·풀이는 내가 쓴다. 쓰는 법은 `docs/specs/005-4주차-개발/stat-guide-worksheet.md` |
| `stat-guides/stat_notes.csv` | 나머지 TOP 5 부문 11개의 "어떻게 쌓이나" 설명 (category, basis_season, note, term_slugs) (D-098) | 11개 부문과 평균자책점 설명 씀 (2026-12-08) |
| `sources/allstar_fan_votes.csv` | 2024~2026 올스타전 팬 투표 후보 전체 득표 (year, league, position, player, team, fan_votes, player_votes, total_score). 대표 선수 사실 한 줄의 출처로만 쓴다 (D-087) | 내가 준 이미지를 AI가 옮김. 2024 서호철 총점은 계산값 |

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
