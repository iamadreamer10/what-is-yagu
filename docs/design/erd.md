# ERD (전체 엔티티와 관계)

> 상태: 승인 (나, 2026-12-01, 2주차 2-2). 전체 수준이다. 필드·요청/응답 상세는 기능 상세 설계 때 채운다.
> 지금 상태 문서다. ERD 그림은 이 파일에만 둔다 (D-026). 그림에는 키(PK·FK·자연 키)와 관계를 가르는 칸만 적고, 나머지 필드는 기능 명세(`specs/<번호>-F1-…/spec.md` 5번)에 적는다. 다만 DOCUMENT는 머리말 칸이 많아 코드(`domain/Document.java`)의 칸을 모두 적는다 (#73).
> 근거: `features.md` (승인 2026-12-01), D-058~D-068, D-086, D-087
> F2의 QUIZ 표 3개는 초안이다 (2026-12-28, #100). 필드는 `specs/009-M2-응원팀/spec.md` 5번.

## 한눈에 보기

- MVP는 F1(야구 정보) 12개, F2(응원팀) 3개 엔티티다. F3(상황 검색)은 확장판이라 아래에 따로 둔다.
- F1 12개는 코드(`backend/.../domain/`)에 있다. DOCUMENT_TAG는 따로 된 엔티티가 아니라 DOCUMENT에 딸린 표(`document_tag`)다. F2의 QUIZ 표 3개는 아직 코드가 없다.
- **MVP의 모든 표는 콘텐츠 표다.** 앱이 시작할 때 `content/`를 읽어 통째로 바꾼다 (D-068). 사용자가 쓰는 데이터는 없다 (로그인 없음).
- 그래서 API·화면은 자연 키(팀 `code`, 문서 `slug`)로 가리킨다. 내부 `id`는 다시 넣을 때마다 바뀔 수 있다.
- 시즌마다 바뀌는 기록에는 `season`과 `as_of`(기준 날짜)를 둔다. 지금은 2026 최종 기록 한 벌이지만, 시즌 중 매일 넣는 방식(확장판)으로 바꿔도 구조가 그대로다 (spec 6번).

## F1 야구 정보 + F2 응원팀 (MVP)

```mermaid
erDiagram
    STADIUM ||--o{ TEAM : "홈구장 (LG·두산은 한 구장)"
    TEAM ||--o{ PLAYER : "지금 소속"
    TEAM ||--o{ TEAM_STANDING : "시즌 순위"
    TEAM |o--o{ KOREAN_SERIES_WINNER : "우승 (해체 팀은 비움)"
    PLAYER ||--o{ PLAYER_STAT : "부문별 기록"
    TEAM ||--o{ PLAYER_STAT : "그때 소속"
    TEAM ||--o{ FEATURED_PLAYER : "시즌별 대표 3명"
    PLAYER ||--o{ FEATURED_PLAYER : ""
    TEAM ||--o{ TEAM_NOTE : "특이사항"
    DOCUMENT ||--o{ DOCUMENT_TAG : "누가·감정 꼬리표"
    QUIZ_QUESTION ||--o{ QUIZ_CHOICE : ""
    QUIZ_CHOICE ||--o{ QUIZ_CHOICE_SCORE : "팀별 점수"
    TEAM ||--o{ QUIZ_CHOICE_SCORE : ""

    TEAM {
        bigint id PK
        string code UK "자연 키 (kt, samsung …)"
        bigint stadium_id FK
    }
    STADIUM {
        bigint id PK
        string name UK
        double latitude "구장 위치 (D-095)"
        double longitude
    }
    PLAYER {
        bigint id PK
        bigint team_id FK
        boolean is_foreign "나중에 (D-081). 코드에는 아직 없다"
    }
    PLAYER_STAT {
        bigint id PK
        bigint player_id FK
        bigint team_id FK
        int season
        date as_of
        string stat "AVG, HR … (StatCategory)"
    }
    TEAM_STANDING {
        bigint id PK
        bigint team_id FK
        int season
        date as_of
    }
    KOREAN_SERIES_WINNER {
        int year PK
        bigint team_id FK "nullable (현대)"
        string winner_name_then
    }
    FEATURED_PLAYER {
        bigint id PK
        int season
        bigint team_id FK
        bigint player_id FK
        int display_order
    }
    TEAM_NOTE {
        bigint id PK
        int season
        bigint team_id FK
    }
    STAT_GUIDE {
        bigint id PK
        string stat "타율, 홈런, 도루, 평균자책점 (D-098)"
        int basis_season "2026 KBO 기준"
    }
    STAT_NOTE {
        bigint id PK
        string stat "어떻게 쌓이나 (D-098)"
        int basis_season "2026 KBO 기준"
    }
    DOCUMENT {
        bigint id PK
        string slug UK "파일 이름"
        string kind "BASICS, LEAGUE, STAT_MORE"
        string title
        text definition "본문 정의"
        text explanation "본문 풀이"
        text meme "본문 밈, 없으면 숨김"
        string meme_video_id "밈 영상 (D-107)"
        string meme_video_title
        boolean meme_video_vertical "쇼츠 (D-127)"
        string scene_video_id "장면 영상 (D-108)"
        string scene_video_title
        boolean scene_video_vertical "쇼츠 (D-127)"
        string diagram "content/images/ 그림 (D-115)"
        string diagram_alt "그림 대체 글"
        text[] related_slugs "관련 문서 slug"
        text[] stat_links "기록 읽는 법 부문 코드 (D-116)"
        int display_order
    }
    DOCUMENT_TAG {
        bigint document_id FK
        string tag_type "WHO, EMOTION"
        string value
    }
    QUIZ_QUESTION {
        bigint id PK
        int question_no UK "자연 키, 화면 순서"
        string axis "STADIUM, TRADITION, STAR_TEAM, BATTING, UNIFORM_COLOR"
    }
    QUIZ_CHOICE {
        bigint id PK
        bigint question_id FK
        int choice_no "질문 안에서 유일, 화면 순서"
    }
    QUIZ_CHOICE_SCORE {
        bigint id PK
        bigint choice_id FK
        bigint team_id FK
        int score
    }
```

### 관계에서 짚을 점

| 관계 | 왜 이렇게 | 결정 |
| --- | --- | --- |
| STADIUM을 TEAM에서 뺐다 | LG·두산이 한 구장을 쓴다. 구장 정보를 두 번 적지 않는다 | AC-F1-07 |
| KOREAN_SERIES_WINNER.team_id는 비워도 된다 | 현대 유니콘스(1998·2000·2003·2004)는 지금 구단이 없다. 우승 횟수는 저장하지 않고 센다 | D-060, AC-F1-03 |
| PLAYER_STAT에 team_id를 따로 둔다 | 선수의 지금 팀(PLAYER.team_id)과 그 기록을 낼 때 팀이 다를 수 있다 (FA 이동). 이적은 `content/teams/transfers.csv`에 적는다 | D-088 |
| FEATURED_PLAYER는 시즌별이다 | 1년에 한 번 내가 골라 넣고, 해마다 기록으로 남는다. 팀마다 3명, `(season, team_id, player_id)`는 하나뿐이다 | D-065, D-087 |
| 올스타 팬 투표는 표가 없다 | 사실 한 줄의 출처로만 쓴다. `content/sources/`에만 둔다 | D-087 |
| DOCUMENT의 관련 문서 | 따로 표를 두지 않고 DOCUMENT에 관련 slug 목록 칸(배열)으로 둔다 | AC-F1-15 |
| QUIZ_CHOICE_SCORE를 따로 둔다 | 선택지마다 팀별 점수가 붙는다. `(choice_id, team_id)`는 하나뿐이다. 없는 팀 이름은 적재할 때 걸린다. "상관없어요"는 줄이 없고 0점으로 센다 | D-131 (제안), AC-F2-11 |
| QUIZ_QUESTION에 axis를 둔다 | 동점일 때 고른 색을 먼저 보므로 어느 질문이 색 질문인지 알아야 한다 | D-131 (제안), F2 명세 6.3 |
| 고른 답과 결과는 표가 없다 | 저장·공유는 MVP 범위 밖이다. 보낸 답으로 그때 계산한다 | F2 명세 2번 |

## F3 상황 검색 (확장판, D-057)

```mermaid
erDiagram
    DOCUMENT ||--o{ DOCUMENT_CHUNK : "조각 + 임베딩"
    QUERY_LOG }o--o{ DOCUMENT : "찾은 문서·점수"

    DOCUMENT_CHUNK {
        bigint id PK
        bigint document_id FK
        vector embedding "pgvector"
    }
    QUERY_LOG {
        bigint id PK
        string result_type "FOUND, AMBIGUOUS, OUT_OF_SCOPE, NOT_FOUND"
        timestamp created_at
    }
```

- QUERY_LOG는 사용자가 만드는 첫 데이터다. 콘텐츠처럼 통째로 바꾸면 안 되므로, 붙일 때 콘텐츠 표와 넣는 방식을 나눈다.

## 정할 것

- ~~선수의 자연 키~~ → "이름 + 지금 팀". 같은 팀에 동명이인이 생기면 구분 칸을 더한다 (F1 명세 5번).
- ~~고정 목록을 DB 표로 둘지 enum으로 둘지~~ → 코드의 enum (F1 명세 5번).
