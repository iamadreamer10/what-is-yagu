# 프론트 이미지: React 빌드 결과를 nginx로 서빙하고 /api만 백엔드로 넘긴다.
#   docker build -f frontend/Dockerfile -t what-is-yagu-frontend .
FROM node:24-alpine AS build
WORKDIR /src/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

FROM nginx:1.29-alpine
COPY frontend/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /src/frontend/dist /usr/share/nginx/html
EXPOSE 80
