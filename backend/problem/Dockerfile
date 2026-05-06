FROM gradle:8.14.3-jdk21 AS build
WORKDIR /app/problem

#환경변수 설정
ARG NEXUS_RELEASE_WEB_URL
ARG NEXUS_RELEASE_JPA_URL
ARG NEXUS_USER_NAME
ARG NEXUS_PASSWORD

ENV NEXUS_RELEASE_JPA_URL=${NEXUS_RELEASE_JPA_URL}\
    NEXUS_RELEASE_WEB_URL=${NEXUS_RELEASE_WEB_URL}\
    NEXUS_USER_NAME=${NEXUS_USER_NAME}\ 
    NEXUS_PASSWORD=${NEXUS_PASSWORD}

# 의존성 관련 파일만 먼저 복사 (캐시 레이어)
COPY build.gradle settings.gradle gradlew ./
COPY gradle gradle
RUN chmod +x ./gradlew
RUN ./gradlew dependencies

COPY . .
RUN chmod +x ./gradlew
RUN ./gradlew clean build -x test

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app/problem
COPY --from=build /app/problem/build/libs/*SNAPSHOT.jar problem.jar
ENTRYPOINT [ "java", "-jar", "problem.jar" ]