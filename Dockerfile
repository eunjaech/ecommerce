# ── Stage 1: Build ────────────────────────────────────────
# Gradle 프로젝트 기준. Maven이면 하단 "Maven 버전" 참고.
# alpine 대신 jammy를 쓰는 이유: alpine 이미지는 아키텍처별 지원이
# 들쭉날쭉해서, M1/M2 맥(ARM64)에서 "no match for platform in manifest"
# 에러가 날 수 있음. jammy(Ubuntu 기반)는 amd64/arm64를 모두 안정적으로 지원.
FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app

COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./
RUN chmod +x gradlew

# 의존성만 먼저 받아서 레이어 캐싱 (소스 변경 시 재다운로드 방지)
RUN ./gradlew dependencies --no-daemon || true

COPY src src
RUN ./gradlew bootJar --no-daemon -x test

# ── Stage 2: Run ──────────────────────────────────────────
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# root 권한 실행 방지 (보안 관례, 면접에서 언급 포인트)
RUN groupadd -r spring && useradd -r -g spring spring
USER spring

COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

# ── Maven 버전 (build.gradle 대신 pom.xml 사용 시) ──────────
# FROM eclipse-temurin:17-jdk-alpine AS build
# WORKDIR /app
# COPY .mvn/ .mvn
# COPY mvnw pom.xml ./
# RUN chmod +x mvnw
# RUN ./mvnw dependency:go-offline
# COPY src src
# RUN ./mvnw clean package -DskipTests
#
# FROM eclipse-temurin:17-jre-alpine
# WORKDIR /app
# COPY --from=build /app/target/*.jar app.jar
# EXPOSE 8080
# ENTRYPOINT ["java", "-jar", "app.jar"]