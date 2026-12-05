# 야구!게뭔데

야구를 처음 보는 사람(야알못 뉴비)이 야구를 즐길 만큼 이해를 쌓도록, 기본 경기 규칙·용어·현재 KBO 정보를 묶어서 보여 주는 서비스. 개인 사이드 프로젝트이고 SDD(스펙 주도 개발) 방식으로 진행한다.

## 배포 주소

- 서비스: <http://54.253.9.49>
- 부문별 TOP 5: <http://54.253.9.49/top5>
- 헬스체크: <http://54.253.9.49/api/health>

AWS EC2(시드니) 한 대에서 Docker Compose로 돌아간다. HTTPS와 도메인은 아직 없어서 `http://`로 접속한다. 서버를 끄고 켜면 주소(IP)가 바뀔 수 있으니, 바뀌면 이 파일을 고친다.

반영 방식: `develop`에 병합한 것은 서버에 가지 않는다. `develop`을 `main`으로 릴리스하는 PR을 병합하면 이미지가 올라가고, 서버가 5분마다 새 이미지를 가져간다 (D-082, D-085).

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
