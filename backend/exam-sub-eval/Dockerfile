# Docker CLI 포함된 이미지로 시작
FROM gradle:8.14.3-jdk21 AS build

#build stage
WORKDIR /app/exam-submission-evaluation

#환경변수 설정
ARG NEXUS_RELEASE_WEB_URL
ARG NEXUS_RELEASE_JPA_URL
ARG NEXUS_USER_NAME
ARG NEXUS_PASSWORD

ENV NEXUS_RELEASE_JPA_URL=${NEXUS_RELEASE_JPA_URL}\
    NEXUS_RELEASE_WEB_URL=${NEXUS_RELEASE_WEB_URL}\
    NEXUS_USER_NAME=${NEXUS_USER_NAME}\ 
    NEXUS_PASSWORD=${NEXUS_PASSWORD}

#캐시 레이어
COPY build.gradle settings.gradle gradlew ./
COPY gradle gradle
RUN chmod +x ./gradlew
RUN ./gradlew dependencies

COPY . .
RUN chmod +x ./gradlew
RUN ./gradlew clean build -x test

#run stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app/exam-submission-evaluation
RUN apk update && apk add --no-cache docker-cli
COPY --from=build /app/exam-submission-evaluation/build/libs/*SNAPSHOT.jar exam-submission-evaluation.jar
ENTRYPOINT ["java", "-jar", "exam-submission-evaluation.jar"]