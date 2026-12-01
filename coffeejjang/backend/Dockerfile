# ---- 1단계: 빌드 (JDK + Gradle로 jar 만들기) ----
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app

# 의존성 먼저 받아두기 (build.gradle이 안 바뀌면 이 단계는 캐시 재사용 → 빌드 빨라짐)
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew && ./gradlew dependencies --no-daemon -q > /dev/null

# 소스 복사 후 실행용 jar 빌드 (테스트는 CI에서 돌리고 여기선 생략)
COPY src src
RUN ./gradlew bootJar --no-daemon -q

# ---- 2단계: 실행 (JRE만 있는 가벼운 이미지) ----
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
