# decisions.md (목차)

> 결정의 본문은 `docs/specs/<번호>-<작업명>/decisions.md`에 있다. 이 파일은 전체 목차이며, 새 결정을 쓰면 여기에 한 줄 추가한다.
> 상태(유효/대체됨)는 본문 파일에서만 바꾼다. 목차에는 적지 않는다. 한 번 기재된 결정은 지우지 않는다.

| 번호 | 제목 | 위치 |
| --- | --- | --- |
| D-001 | 개인으로 진행한다 | `specs/001-초기-기획/decisions.md` |
| D-002 | 6주(2주 기획/설계 + 4주 개발), MVP만 만든다 | `specs/001-초기-기획/decisions.md` |
| D-003 | 목표 우선순위를 정한다 | `specs/001-초기-기획/decisions.md` |
| D-004 | 소상공인·중소기업 전자증빙(후보 B)을 제외한다 | `specs/001-초기-기획/decisions.md` |
| D-005 | 주제를 C(자동으로 나가는 돈 미리 알려 주기)로 확정한다 | `specs/001-초기-기획/decisions.md` |
| D-006 | 주제를 A(야구 입문자 서비스)로 변경한다 | `specs/001-초기-기획/decisions.md` |
| D-007 | 응원팀 정하기는 재미 콘텐츠로 둔다 | `specs/001-초기-기획/decisions.md` |
| D-008 | 금융 기능은 확장판에서 생각한다 | `specs/001-초기-기획/decisions.md` |
| D-009 | 백엔드는 Spring으로 한다 | `specs/001-초기-기획/decisions.md` |
| D-010 | 레포 이름은 what-is-yagu로 한다 | `specs/001-초기-기획/decisions.md` |
| D-011 | SDD 방식으로 진행하고, 세부 운영은 레포에서 정하며 기록한다 | `specs/001-초기-기획/decisions.md` |
| D-012 | 문서를 작업 단위별 폴더로 나눈다 | `specs/001-초기-기획/decisions.md` |
| D-013 | 첫날(2026-11-12) 작업 단위를 하나로 합친다 | `specs/001-초기-기획/decisions.md` |
| D-014 | SDD 툴 없이 단계를 직접 구성한다 | `specs/002-1주차-설계/decisions.md` |
| D-015 | 1주차 목표를 설계 산출물까지로 넓힌다 | `specs/002-1주차-설계/decisions.md` |
| D-016 | SDD 단계는 기능 단위로 돈다 | `specs/002-1주차-설계/decisions.md` |
| D-017 | 기술스택은 효율을 기준으로 고른다 | `specs/002-1주차-설계/decisions.md` |
| D-018 | 프론트엔드는 React + Vite(SPA)로 한다 | `specs/002-1주차-설계/decisions.md` |
| D-019 | DB는 PostgreSQL + pgvector로 한다 | `specs/002-1주차-설계/decisions.md` |
| D-020 | 인프라는 AWS 무료 플랜 안에서 EC2 1대 + Docker Compose로 한다 | `specs/002-1주차-설계/decisions.md` |
| D-021 | CI/CD는 GitHub Actions로 한다 | `specs/002-1주차-설계/decisions.md` |
| D-022 | Java 21을 쓰고, Spring Boot는 Spring AI와 호환되는 최신 안정 버전으로 한다 | `specs/002-1주차-설계/decisions.md` |
| D-023 | 와이어프레임은 Stitch로 만들고, 프롬프트와 결과를 레포에 남긴다 | `specs/002-1주차-설계/decisions.md` |
| D-024 | ERD와 배포 아키텍처는 Mermaid로 그린다 | `specs/002-1주차-설계/decisions.md` |
| D-025 | API 명세는 레포의 OpenAPI 파일을 원본으로 두고, Notion에 동기화한다 | `specs/002-1주차-설계/decisions.md` |
| D-026 | 문서를 "지금 상태"와 "과정 기록"으로 나눠 둔다 | `specs/002-1주차-설계/decisions.md` |
| D-027 | Notion API 명세 템플릿과 레포 OpenAPI의 대응 규칙을 정한다 | `specs/002-1주차-설계/decisions.md` |
| D-028 | 테스트 원칙을 정한다 | `specs/002-1주차-설계/decisions.md` |
| D-029 | AI 사용 원칙(비용 최적화)을 정한다 | `specs/002-1주차-설계/decisions.md` |
| D-030 | 작업 관리는 GitHub Issues로 하고, 판단은 내가, 입력은 AI가 한다 | `specs/002-1주차-설계/decisions.md` |
| D-031 | 브랜치는 develop과 main을 둔다 | `specs/002-1주차-설계/decisions.md` |
| D-032 | Notion은 API 명세만 다루고, 진행 상태는 GitHub Issues로 관리한다 | `specs/002-1주차-설계/decisions.md` |
| D-033 | 작업 단위 폴더 이름은 번호 + 작업명으로 한다 | `specs/002-1주차-설계/decisions.md` |
| D-034 | 스터디 기록 양식에 맞춰 결정에 "결과"를 더하고, 트러블슈팅·주간 보고 템플릿을 둔다 | `specs/002-1주차-설계/decisions.md` |
| D-035 | 직관과 중계 시청을 동등하게 본다 | `specs/002-1주차-설계/decisions.md` |
| D-036 | 고객과 목적 문장을 확정한다: 한 번의 답이 아니라 이해를 쌓아 가는 서비스 | `specs/002-1주차-설계/decisions.md` |
| D-037 | 서비스의 출발점은 뉴비가 알아야 할 정보를 묶어서 보여 주는 것이다 | `specs/002-1주차-설계/decisions.md` |
| D-038 | 목적과 고객에서 출발하지 않은 기능은 제안하지 않는다 | `specs/002-1주차-설계/decisions.md` |
| D-039 | 관중 수 근거는 증가 추세만 보여 주면 충분하다 | `specs/002-1주차-설계/decisions.md` |
| D-040 | 2-2a는 AI와 내가 번갈아 제안하고 보완하는 방식으로 진행한다 | `specs/002-1주차-설계/decisions.md` |
| D-041 | 뉴비의 일상 언어를 이해하는 것을 문제 정의에 넣고, 내 감각의 한계를 고민거리로 둔다 | `specs/002-1주차-설계/decisions.md` |
| D-042 | 고객을 아직 야구를 보지 않은 관심자까지 넓힌다 | `specs/002-1주차-설계/decisions.md` |
| D-043 | 설문은 지인·가족·스터디원 중 스스로 야구를 잘 모른다고 느끼는 사람에게 보낸다 | `specs/002-1주차-설계/decisions.md` |
| D-044 | 설문은 11-17에 1차로 마감하되, 개발 전까지 계속 받는다 | `specs/002-1주차-설계/decisions.md` |
| D-045 | 야구를 잘 아는 사람(고인물)은 짧은 별도 섹션에서 입문 때를 돌아보게 한다 | `specs/002-1주차-설계/decisions.md` |
| D-046 | 핵심 기능 1은 "야구 정보"다: 리그 운영 정보, 기록 읽는 방법, 팀·선수 정보 | `specs/002-1주차-설계/decisions.md` |
| D-047 | MVP의 야구 데이터는 크롤링 없이 공식 출처를 보고 직접 쓰거나 필요한 만큼 옮긴다 | `specs/002-1주차-설계/decisions.md` |
| D-048 | 기록 읽는 방법은 1차 스탯 기준표로 시작하고, 기준·말투·풀이는 내가 쓴다 | `specs/002-1주차-설계/decisions.md` |
| D-049 | 기능 1에 야구 기본과 감정별 상황을 넣고, 문서마다 "누가"·"감정" 꼬리표를 단다 | `specs/002-1주차-설계/decisions.md` |
| D-050 | 기능 2는 "재미로 정해 보는 응원팀"이다 | `specs/002-1주차-설계/decisions.md` |
| D-051 | 기능 3은 상황 검색이다: 장면을 자기 말로 적으면 내가 쓴 문서를 찾아 보여 준다 | `specs/002-1주차-설계/decisions.md` |
| D-052 | MVP 기능 우선순위는 1 야구 정보 → 2 응원팀 → 3 상황 검색이다 | `specs/002-1주차-설계/decisions.md` |
| D-053 | 감정별 상황은 따로 묶지 않고, 야구 기본 문서에 장면 예시로 녹인다 | `specs/002-1주차-설계/decisions.md` |
| D-054 | 상황 검색에서 AI는 뉴비의 말을 알아듣는 데 쓴다: 질문 다듬기 단계를 넣는다 | `specs/002-1주차-설계/decisions.md` |
| D-055 | 서비스 이름은 "야구!게뭔데"로 한다 | `specs/002-1주차-설계/decisions.md` |
| D-056 | 2주차는 데이터를 먼저 구하고, 명세·설계·CI 뼈대 순으로 간다 | `specs/003-2주차-설계/decisions.md` |
| D-057 | 일정이 1주 밀려 범위를 줄인다: 상황 검색을 확장판으로 미룬다 | `specs/003-2주차-설계/decisions.md` |
| D-058 | 데이터는 기록 → 구단 기본 정보 → 구단 서술 → 야구 기본 개념 순으로 구한다. 팀 순위는 정규시즌 승률 순, 한국시리즈 우승팀은 따로 표시 | `specs/003-2주차-설계/decisions.md` |
| D-059 | 서비스는 10구단 체제가 된 2015년 이후 정보만 다룬다 | `specs/003-2주차-설계/decisions.md` |
| D-060 | 한국시리즈 우승 기록은 전신 시절까지 모두 둔다 | `specs/003-2주차-설계/decisions.md` |
| D-061 | 팀 소개의 주요 선수는 3명, 응원가는 팀 1개와 타자 응원가로 한다 | `specs/003-2주차-설계/decisions.md` |
| D-062 | 대표 선수는 기록 순위가 아니라 팬이 생각하는 선수로 고른다 | `specs/003-2주차-설계/decisions.md` |
| D-063 | 대표 선수의 팬 평가 근거는 KBO 올스타전 팬 투표로 한다 | `specs/003-2주차-설계/decisions.md` |
| D-064 | 직관 팁은 구장별 대표 메뉴와 지도 검색 링크로 한다. 별점·리뷰는 넣지 않는다 | `specs/003-2주차-설계/decisions.md` |
| D-065 | 대표 선수는 1년에 한 번 미리 정해 두고, 화면은 결과만 읽는다 | `specs/003-2주차-설계/decisions.md` |
| D-066 | 대표 선수는 올스타 팬 투표 5년치에서 정한 규칙으로 뽑는다 | `specs/003-2주차-설계/decisions.md` |
| D-067 | 대표 선수 규칙의 빈틈: 투수·타자가 TOP 3에 없을 때와 동률일 때 | `specs/003-2주차-설계/decisions.md` |
| D-068 | 콘텐츠는 레포의 `content/`에 CSV·Markdown으로 두고, 앱이 시작할 때 통째로 넣는다 | `specs/003-2주차-설계/decisions.md` |
| D-069 | 전체 설계: ERD·API 목록·배포 아키텍처 (전체 수준) | `specs/003-2주차-설계/decisions.md` |
| D-070 | 야구 기본 문서는 뉴비가 실제로 마주치는 규칙까지 다룬다 | `specs/003-2주차-설계/decisions.md` |
| D-071 | 야구 정보 화면 상세와 API 상세: 시즌 최종 판정, 기준표 없는 부문, 모바일 먼저 | `specs/003-2주차-설계/decisions.md` |
| D-072 | 레포는 모노레포 하나로 두고 backend·frontend·content·deploy를 나란히 둔다 | `specs/003-2주차-설계/decisions.md` |
| D-073 | 빌드 도구는 Gradle Kotlin DSL, Spring Boot는 4.2.0으로 한다 | `specs/003-2주차-설계/decisions.md` |
| D-074 | 백엔드 CI는 Temurin 21, 실패 요약은 workflow 안 스크립트로 만든다 | `specs/003-2주차-설계/decisions.md` |
| D-075 | develop·main은 Ruleset으로 보호하고, 관리자 우회는 문서 직접 커밋에만 쓴다 | `specs/003-2주차-설계/decisions.md` |
| D-076 | Projects 보드는 상태 세 칸과 주차 선택 필드로 구성한다 | `specs/003-2주차-설계/decisions.md` |
| D-077 | 범위는 그대로 두고 끝을 7주차로 늦춘다. 주차 번호는 스터디 주차에 맞춘다 | `specs/003-2주차-설계/decisions.md` |
| D-078 | 취업으로 스터디 참석이 안 돼, 주간 보고는 주말 작업 정리로 바꾸고 끝 날짜를 2027년 3~4월로 늦춘다 | `specs/005-4주차-개발/decisions.md` |
| D-079 | 프론트는 TypeScript와 Tailwind CSS로 만들고, 테스트는 Vitest로 한다 | `specs/005-4주차-개발/decisions.md` |
| D-080 | 서버는 시드니 리전의 t3.small 한 대로 한다 | `specs/005-4주차-개발/decisions.md` |
| D-081 | 콘텐츠 표는 Hibernate 자동 생성으로 만들고, 시작할 때 검사한 뒤 한 트랜잭션으로 통째로 바꾼다 | `specs/005-4주차-개발/decisions.md` |
| D-082 | 자동 배포는 서버가 5분마다 새 이미지를 가져가는 방식으로 한다 | `specs/005-4주차-개발/decisions.md` |
| D-083 | 야구 기본 목록은 "누가" 칩만 쓰고, 묶음 소제목과 오른쪽 작은 글자는 두지 않는다 | `specs/005-4주차-개발/decisions.md` |
| D-084 | 구단 서술은 조사가 끝난 뒤에 넣고, 팀 정보 화면은 있는 데이터부터 만든다 | `specs/005-4주차-개발/decisions.md` |
| D-085 | 배포는 develop을 main으로 릴리스하는 PR을 병합할 때만 반영한다 | `specs/005-4주차-개발/decisions.md` |
| D-086 | 팀 상세는 확인할 수 있는 사실, 규칙으로 뽑은 선수, 검색 링크로 채우고 특징 서술·대표 메뉴는 뺀다 | `specs/005-4주차-개발/decisions.md` |
| D-087 | 대표 선수는 규칙으로 뽑지 않고 내가 고른다 (AI가 야알못이었다). 팀 특이사항 칸을 더한다 | `specs/005-4주차-개발/decisions.md` |
| D-088 | 팀 상세의 TOP 5 선수는 지금 소속으로 보여 주고, 이적은 따로 적는다 | `specs/005-4주차-개발/decisions.md` |
| D-089 | 위의 ← 는 브라우저 뒤로 가기가 아니라 상위 화면으로 간다 | `specs/005-4주차-개발/decisions.md` |
| D-090 | 아래 탭 맨 앞에 "홈"을 둔다 (탭 5개) | `specs/005-4주차-개발/decisions.md` |
| D-091 | 대표 선수에 외국인이 없는지는 프로그램으로 검사하지 않는다 | `specs/005-4주차-개발/decisions.md` |
| D-092 | 응원가는 곡 제목만 내가 고르고, 링크는 유튜브 검색으로 만든다. 대표 선수 중 타자에 선수 응원가 검색 링크를 더한다 | `specs/005-4주차-개발/decisions.md` |
| D-093 | 구장 개장 연도는 시설이 지어진 해, 좌석 수는 구단·구장 공식 값을 먼저 쓰고 없으면 기사·위키 값을 쓴다 | `specs/005-4주차-개발/decisions.md` |
| D-094 | 팀 순위에 "팀을 누르면 팀 소개"를 알리는 안내 한 줄과 줄마다 › 표시를 둔다 | `specs/005-4주차-개발/decisions.md` |
| D-095 | 홈구장 위치는 카카오맵 지도로 사이트 안에서 보여 주고, "지도에서 보기"는 구장에 핀을 꽂은 카카오맵 링크로 바꾼다 | `specs/005-4주차-개발/decisions.md` |
| D-096 | 기록 읽는 법을 M1로 당기고, 기준표는 TOP 5의 15개 부문 모두로 만든다 | `specs/005-4주차-개발/decisions.md` |
| D-097 | 기준표에 "리그 트렌드" 안내를 한 번 두고, 구간마다 관련 용어 칩으로 야구 기본 문서에 잇는다. 팬 용어는 확장판 후보로 모은다 | `specs/005-4주차-개발/decisions.md` |
| D-098 | 등급은 타율·홈런·도루·평균자책점에만 매기고, 나머지 11개 부문은 기록이 어떻게 쌓이는지를 알려 준다 | `specs/005-4주차-개발/decisions.md` |
| D-099 | 기준표의 구간은 주전으로 한 시즌(144경기)을 다 뛴 선수 기준이라고 화면 위에 함께 밝힌다 | `specs/005-4주차-개발/decisions.md` |
| D-100 | 등급 구간의 풀이는 한 줄 표현만으로 뜻이 안 통할 때만 쓴다 | `specs/005-4주차-개발/decisions.md` |
| D-101 | 기록 읽는 법 화면 위에 "무슨 소리인지 모르겠어요 → 야구 기본부터" 한 줄을 두고, 설명 카드에 기본 용어 칩을 붙인다 | `specs/005-4주차-개발/decisions.md` |
| D-102 | 기준표는 직관·중계에서 본 숫자를 가늠하는 가이드다. TOP 5 선수에게 등급을 붙이지 않는다 | `specs/005-4주차-개발/decisions.md` |
| D-103 | https는 내도메인.한국 무료 도메인과 Caddy로 연다 | `specs/005-4주차-개발/decisions.md` |
| D-104 | Caddy에 인증서 알림 이메일을 넣어 Let's Encrypt가 막히면 ZeroSSL로 받는다 | `specs/005-4주차-개발/decisions.md` |
| D-105 | 주말 6시간을 기준으로 범위는 그대로 두고, M2를 1월 중순으로 당겨 M3를 1월 하순부터 시작한다 | `specs/006-출근-후-일정/decisions.md` |
| D-106 | M3(야구 기본·리그 운영)를 M2(응원팀)보다 먼저 한다 | `specs/006-출근-후-일정/decisions.md` |
| D-107 | 밈에 유튜브 영상 하나를 골라 썸네일 카드로 붙일 수 있다 | `specs/007-M3-야구기본/decisions.md` |
| D-108 | "이런 장면에서"에 공식 채널의 실제 경기 장면 영상을 하나 붙일 수 있다 | `specs/007-M3-야구기본/decisions.md` |
| D-109 | 팬이라면 다 아는 "전설의 장면"은 공식 채널 영상이 아니어도 장면 영상으로 붙인다 | `specs/007-M3-야구기본/decisions.md` |
| D-110 | 선수를 기리는 긍정적인 밈은 넣는다. 놀리는 밈은 그대로 넣지 않는다 | `specs/007-M3-야구기본/decisions.md` |
| D-111 | 장면 영상은 채널을 묻지 않고 주제가 맞는 것을 고른다. 깨진 영상은 사람이 다시 고른다 | `specs/007-M3-야구기본/decisions.md` |
| D-112 | 진루타는 따로 문서를 두지 않고 희생번트·희생플라이 문서에 같은 개념으로 넣는다 | `specs/007-M3-야구기본/decisions.md` |
| D-113 | 문서에서 "이런 장면에서" 칸을 없앤다. 장면 영상은 풀이 아래에 그대로 둔다 | `specs/007-M3-야구기본/decisions.md` |
| D-114 | 연장·무승부는 따로 문서를 두지 않고 9이닝·초말 문서에 넣는다 | `specs/007-M3-야구기본/decisions.md` |
| D-115 | 직접 그린 그림(SVG)은 문서에 하나 넣을 수 있다 | `specs/007-M3-야구기본/decisions.md` |
| D-116 | 야구 기본 문서에서 기록 읽는 법의 부문 카드로 잇는 링크 칸을 둔다 | `specs/007-M3-야구기본/decisions.md` |
| D-117 | 문서 적재 검사에 명세에 없던 형식 검사를 더한다 | `specs/007-M3-야구기본/decisions.md` |
| D-118 | 문서 글은 라이브러리 없이 쓰는 Markdown만 그리고, 그림은 프론트 이미지가 내보낸다 | `specs/007-M3-야구기본/decisions.md` |
| D-119 | 출근하는 평일에는 클라우드 세션에 작업을 맡기고, 저녁 브리핑에서 다음 날 계획을 정한다 | `specs/008-평일-자동화/decisions.md` |
