# 프론트 이미지: React 빌드 결과를 nginx로 서빙하고 /api만 백엔드로 넘긴다.
#   docker build -f frontend/Dockerfile -t what-is-yagu-frontend .
FROM node:24-alpine AS build
WORKDIR /src/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
# 카카오맵 JavaScript 키는 빌드 때 번들에 들어간다. 비어 있으면 지도 없이 링크만 남는다 (D-095, D-103)
ARG VITE_KAKAO_MAP_KEY=""
ENV VITE_KAKAO_MAP_KEY=$VITE_KAKAO_MAP_KEY
RUN npm run build

FROM nginx:1.29-alpine
COPY frontend/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /src/frontend/dist /usr/share/nginx/html
# 문서 그림은 content/ 에 한 벌만 두고 /images/ 로 내보낸다 (D-115)
COPY content/images /usr/share/nginx/html/images
EXPOSE 80
