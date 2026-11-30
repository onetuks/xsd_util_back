# syntax=docker/dockerfile:1

# ---------- build ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# Windows 에서 커밋된 경우를 대비해 줄바꿈/실행 권한 정리
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

# 의존성 먼저 받아 두기 (소스만 바뀌면 이 레이어는 캐시 재사용)
RUN --mount=type=cache,target=/root/.gradle ./gradlew --no-daemon dependencies > /dev/null

COPY src ./src
RUN --mount=type=cache,target=/root/.gradle ./gradlew --no-daemon bootJar -x test \
 && find build/libs -name '*.jar' ! -name '*-plain.jar' -exec cp {} app.jar \;

# ---------- run ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN groupadd --system app && useradd --system --gid app --home-dir /app app \
 && mkdir -p /data && chown app:app /data

COPY --from=build --chown=app:app /workspace/app.jar /app/app.jar

USER app
ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -Duser.timezone=Asia/Seoul"
EXPOSE 38080
VOLUME ["/data"]

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
