# 배포 아키텍처

> 상태: 승인 (나, 2026-12-01, 2주차 2-2). 전체 수준이다. 필드·요청/응답 상세는 기능 상세 설계 때 채운다.
> 지금 상태 문서다. 그림은 Mermaid로 그린다 (D-024).
> 근거: principles 1.2 (D-017~D-021, D-031), D-068

## 그림

```mermaid
flowchart LR
    user["사용자 브라우저"]

    subgraph gh["GitHub"]
        repo["레포<br/>코드 + content/"]
        actions["GitHub Actions<br/>빌드·테스트 (L1~L3)"]
        ghcr["GHCR<br/>Docker 이미지"]
    end

    subgraph ec2["AWS EC2 1대 (docker compose)"]
        caddy["Caddy<br/>HTTPS (Let's Encrypt)"]
        nginx["nginx<br/>React 정적 파일·문서 그림<br/>/api 프록시"]
        app["Spring Boot<br/>시작할 때 content/ 적재"]
        db[("PostgreSQL<br/>(pgvector 이미지)")]
    end

    ext["외부 링크<br/>네이버 검색, 카카오맵, 유튜브(검색·영상), KBO"]
    ytimg["유튜브 썸네일 이미지<br/>(문서 상세 영상 칸)"]
    kakao["카카오맵 JavaScript API<br/>(팀 상세 구장 지도)"]

    user -->|"HTTPS"| caddy
    caddy --> nginx
    nginx -->|"/api"| app
    app --> db
    user -.->|"새 탭"| ext
    user -.->|"지도 SDK·타일"| kakao
    user -.->|"이미지"| ytimg

    repo -->|"PR, push"| actions
    actions -->|"main만: 이미지 빌드"| ghcr
    ghcr -->|"5분마다 pull"| ec2
```

## 구성 요소

| 구성 | 하는 일 | 비고 |
| --- | --- | --- |
| Caddy | 맨 앞에서 80·443을 받는다. Let's Encrypt 인증서를 받아 스스로 갱신하고, http는 https로 넘긴다. 받은 요청은 nginx로 넘긴다 (D-103) | 도메인 `what-is-yagu.kro.kr`(내도메인.한국 무료). 설정은 `deploy/Caddyfile` |
| nginx | React 빌드 결과(정적 파일)와 문서 그림(`content/images/`, `/images/`)을 내보내고, `/api`만 Spring Boot로 넘긴다 (D-118) | 프론트엔드 이미지 안에 nginx와 정적 파일을 같이 담는다. 밖으로는 열지 않는다 |
| Spring Boot | API. 시작할 때 이미지 안의 `content/`를 읽어 콘텐츠 표를 통째로 바꾼다 (D-068) | 적재가 실패하면 앱이 뜨지 않게 한다. 반쯤 들어간 콘텐츠로 서비스하지 않는다 |
| PostgreSQL | 콘텐츠 표 (erd.md) | MVP에는 사용자 데이터가 없다. 그래도 컨테이너를 다시 만들 때 사라지지 않게 볼륨에 둔다 |
| GitHub Actions | develop: 빌드·테스트만. main: 빌드·테스트 → 이미지 빌드·올리기. 배포는 서버가 5분마다 새 이미지를 가져가 반영한다(`deploy/update.sh`, cron) | D-021, D-031, D-082 |
| GHCR | Docker 이미지 저장소 | 아래 "정할 것" |
| 유튜브 썸네일 | 문서 상세의 장면·밈 영상 칸에 썸네일(`i.ytimg.com`)을 보이고, 누르면 유튜브 새 탭으로 간다. 브라우저가 바로 부른다 (D-107, D-108) | 영상 ID는 문서 머리말에 있다. 플레이어를 끼워 넣지 않는다 |
| 카카오맵 JavaScript API | 팀 상세 홈구장 칸의 지도. 브라우저가 바로 부른다 (D-095) | 키는 빌드 때 `VITE_KAKAO_MAP_KEY`로 넣는다(로컬 `frontend/.env.local`, 배포는 GitHub Secrets `KAKAO_MAP_KEY`, D-103). 키가 없으면 지도 없이 링크만 남는다. 쓰는 주소(도메인)를 카카오 개발자 콘솔에 등록해야 한다 |

## 콘텐츠가 서비스에 나가는 길

```
content/ 고침 → PR → CI (CSV 형식·교차 검증 테스트) → 사람 승인 → main 병합
 → 이미지 다시 빌드 (content/ 포함) → EC2 배포 → 앱 시작 때 통째로 적재
```

- 콘텐츠만 바꿔도 다시 배포한다. 콘텐츠가 작아 적재는 몇 초 안에 끝난다.
- 시즌 중 기록 매일 갱신(확장판)은 이 길과 따로 둔다. 데이터 이용 승인을 받은 뒤 정한다 (D-047).

## 운영

- 로그: 컨테이너 로그(docker)에 남긴다. 에러 응답의 `traceId`를 로그에도 같이 찍어, 트러블슈팅 때 이 값으로 찾는다 (principles 3.8). 따로 로그 수집 서버는 두지 않는다 (서버·도구 개수를 늘리지 않는다, D-017).
- 확인: 배포 뒤 Actions가 `GET /api/health`를 불러 살아 있는지 본다.
- 비밀값(DB 비밀번호)은 EC2의 `.env`에만 둔다. 레포에 넣지 않는다.

## 확장판에서 바뀌는 곳

- F3: Spring Boot가 LLM·임베딩 API를 밖으로 부른다. PostgreSQL에서 pgvector를 켠다. 질문 로그가 첫 사용자 데이터가 되므로 DB 백업을 정한다.

## 정할 것

| 항목 | 추천 | 이유 | 정하는 때 |
| --- | --- | --- | --- |
| ~~이미지 저장소~~ → GHCR로 정했다 (`.github/workflows/images.yml`) | GHCR | GitHub Actions와 붙어 있고 따로 AWS 비용이 들지 않는다. ECR은 AWS 크레딧을 쓴다 | 이번 검토 |
| EC2 인스턴스 타입 | 메모리 2GB 이상 | Spring Boot와 PostgreSQL을 한 대에 올리면 1GB로는 빠듯하다 | AWS 플랜 확인 후 (principles 1.3) |
| ~~도메인·HTTPS~~ → Caddy가 Let's Encrypt 인증서를 받는다 (D-103, 위 표) | 도메인 하나 + Let's Encrypt (nginx) | 무료 인증서. 도메인 구입 여부는 내가 정한다 | 첫 배포(3주차) 전 |
