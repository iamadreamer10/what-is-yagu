# API 전체 목록

> 상태: 승인 (나, 2026-12-01, 2주차 2-2). 전체 수준이다. 필드·요청/응답 상세는 기능 상세 설계 때 채운다.
> 지금 상태 문서다. 목록만 둔다. 요청·응답 모양은 기능 폴더의 `api.yaml`이 원본이다 (D-025).
> 근거: `features.md`, `specs/004-F1-야구정보/spec.md` 7번

## 공통 규칙

- 모든 API는 `/api` 아래에 둔다. nginx가 `/api`만 Spring Boot로 넘긴다 (architecture.md).
- MVP의 API는 F2 결과 계산 하나를 빼면 모두 읽기(`GET`)다. 로그인이 없다.
- 자원은 자연 키로 가리킨다: 팀 `code`(예: `kt`), 문서 `slug`, 기록 부문 `stat`(예: `hr`). 내부 `id`는 내보내지 않는다 (erd.md).
- 시즌이 있는 기록은 `season`을 받는다. 없으면 가장 최근 시즌이다. 응답에는 `season`과 `asOf`(기준 날짜)를 담는다 (AC-F1-18).
- 날짜는 `YYYY-MM-DD`, 칸 이름은 camelCase다.

### 공통 에러 응답

```json
{
  "code": "NOT_FOUND",
  "message": "찾을 수 없어요",
  "traceId": "8f2c…"
}
```

| 상태 코드 | `code` | 언제 |
| --- | --- | --- |
| 400 | `BAD_REQUEST` | 값이 잘못됨 (없는 시즌 형식, F2 답 개수가 맞지 않음 등) |
| 404 | `NOT_FOUND` | 없는 팀·선수·문서·부문 (AC-F1-16) |
| 500 | `INTERNAL_ERROR` | 그 밖의 오류. 서버 로그에 같은 `traceId`를 남긴다 (principles 3.8) |

## F1 야구 정보

| API | 하는 일 | 화면 | 수용 기준 |
| --- | --- | --- | --- |
| `GET /api/standings?season=` | 팀 순위표. 정규시즌 승률 순, 한국시리즈 우승팀 표시, 기준 시즌·날짜 | 팀 순위 | AC-F1-01, 02, 18 |
| `GET /api/teams/{code}` | 팀 상세: 기본 정보, 우승 횟수·연도, 최근 시즌 성적, 대표 선수 3명, 팀 특이사항, TOP 5에 든 선수, 팀 응원가(제목·유튜브 검색 링크), 홈구장 정보(좌표, 카카오맵·먹거리 검색 링크) | 팀 상세 | AC-F1-03~07, 17, 22~26, 28 |
| `GET /api/leaderboards/{stat}?season=` | 부문별 TOP 5. 동률 모두, 선수 검색 링크. 등급은 붙이지 않는다 (D-102) | 부문별 TOP 5 | AC-F1-08, 10, 11, 18 |
| `GET /api/stat-guides` | 기록 기준표 (타자·투수. 등급 부문 구간과 나머지 부문 설명, D-098) | 기록 읽는 법 | AC-F1-12 |
| `GET /api/docs?kind=&who=` | 문서 목록. 종류(야구 기본·리그 운영·한 단계 더), "누가"로 거르기 | 야구 기본 목록(`kind=BASICS`), 리그 운영 목록(`kind=LEAGUE`, D-123, #71에서 만드는 중), 기록 읽는 법(거르기 없이. 있는 문서에만 링크를 띄운다, D-097) | AC-F1-13 |
| `GET /api/docs/{slug}` | 문서 하나와 관련 문서 | 문서 상세 | AC-F1-14, 15 |

- features.md의 `GET /teams`(팀 목록)는 순위표가 팀 목록을 겸하므로 `GET /api/standings`로 바꿨다. 명세 열린 질문("`/teams`에 합칠지, `/standings`로 따로 둘지")의 답이다.
- features.md의 `GET /players/{id}`(선수 상세)는 뺐다. 선수 화면이 따로 없다. 선수 기록은 TOP 5 응답에 담고, 자세한 건 네이버 검색 링크로 넘긴다 (D-046).
- 그래서 F1 API는 7개에서 6개가 된다.

## F2 재미로 정해 보는 응원팀

| API | 하는 일 | 화면 |
| --- | --- | --- |
| `GET /api/team-quiz` | 질문과 선택지 (점수는 내보내지 않는다) | 질문 |
| `POST /api/team-quiz/result` | 고른 답 → 팀 순위 1~3과 이유. 계산은 프로그램이 한다 | 결과 |

- 상세는 F2 명세 때 정한다.

## 공통

| API | 하는 일 |
| --- | --- |
| `GET /api/health` | 서버와 DB가 살아 있는지. 배포 뒤 확인과 CI에서 쓴다. 컨트롤러가 아니라 Spring Actuator의 health를 이 주소로 연다 (`application.properties`) |

## F3 상황 검색 (확장판, D-057)

| API | 하는 일 |
| --- | --- |
| `POST /api/search` | 질문 → 결과 종류와 후보·문서 카드 |
| `POST /api/search/clarify` | 되묻기 답으로 다시 찾기 (`/search`에 합칠 수 있음) |

## 합계

| | MVP | 확장판 |
| --- | --- | --- |
| F1 | 6 | — |
| F2 | 2 | — |
| 공통 | 1 | — |
| F3 | — | 2 |
| 합계 | 9 | 2 |
