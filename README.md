# 야구!게뭔데

야구를 처음 보는 사람(야알못 뉴비)이 야구를 즐길 만큼 이해를 쌓도록, 기본 경기 규칙·용어·현재 KBO 정보를 묶어서 보여 주는 서비스. 개인 사이드 프로젝트이고 SDD(스펙 주도 개발) 방식으로 진행한다.

## 배포 주소

- <https://what-is-yagu.kro.kr>

AWS EC2(시드니) 한 대에서 Docker Compose로 돌아간다. 도메인은 내도메인.한국 무료 서브도메인이고, HTTPS 인증서는 Caddy가 받아 스스로 갱신한다 (D-103, D-104). 서버 IP가 바뀌면 내도메인.한국의 A 레코드를 고친다.

반영 방식: `develop`에 병합한 것은 서버에 가지 않는다. `develop`을 `main`으로 릴리스하는 PR을 병합하면 이미지가 올라가고, 서버가 5분마다 새 이미지를 가져간다 (D-082, D-085). `deploy/`의 compose·Caddyfile은 서버가 가져가지 않으니, 바꾸면 서버에서 직접 받아 `docker compose up -d` 한다.

## 구성

- `backend/`: Spring Boot (Java 21), PostgreSQL
- `frontend/`: React + Vite + TypeScript + Tailwind
- `content/`: 서비스에 나가는 콘텐츠 (CSV, Markdown). 앱이 시작할 때 DB에 적재한다
- `deploy/`: Docker Compose, 서버 자동 반영 스크립트

## 문서

- `docs/plan.md`: 전체 계획
- `docs/decisions.md`: 결정 목차
- `docs/design/`: 지금 상태의 전체 설계
- `docs/specs/`: 작업 단위별 계획과 기능 명세
- `CLAUDE.md`: 작업 규칙
