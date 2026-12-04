# 백엔드 이미지. 빌드 컨텍스트는 레포 루트다 (나중에 content/를 이미지에 넣기 위해, D-068).
#   docker build -f backend/Dockerfile -t what-is-yagu-backend .
FROM eclipse-temurin:21-jdk AS build
WORKDIR /src
COPY backend/ backend/
WORKDIR /src/backend
# 테스트는 CI에서 돌리므로 이미지 빌드에서는 건너뛴다
RUN chmod +x gradlew && ./gradlew bootJar -x test --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --no-create-home app
COPY --from=build /src/backend/build/libs/*.jar app.jar
# 시작할 때 읽어 DB에 넣는 콘텐츠 (D-068)
COPY content/ /app/content/
USER app
EXPOSE 8080
# t3.small(메모리 2GB)에서 DB·nginx와 같이 돌기 때문에 힙을 제한한다
ENV JAVA_TOOL_OPTIONS="-Xmx512m"
ENV YAGU_CONTENT_PATH=/app/content
ENTRYPOINT ["java", "-jar", "app.jar"]
