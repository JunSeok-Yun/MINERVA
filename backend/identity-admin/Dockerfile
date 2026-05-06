#build stage
FROM gradle:8.14.3-jdk21 AS build
WORKDIR /app/identity-admin

#환경변수 설정
ARG NEXUS_RELEASE_WEB_URL
ARG NEXUS_RELEASE_JPA_URL
ARG NEXUS_RELEASE_MESSAGING_URL
ARG NEXUS_USER_NAME
ARG NEXUS_PASSWORD

ENV NEXUS_RELEASE_JPA_URL=${NEXUS_RELEASE_JPA_URL}\
    NEXUS_RELEASE_WEB_URL=${NEXUS_RELEASE_WEB_URL}\
    NEXUS_RELEASE_MESSAGING_URL=${NEXUS_RELEASE_MESSAGING_URL}\
    NEXUS_USER_NAME=${NEXUS_USER_NAME}\ 
    NEXUS_PASSWORD=${NEXUS_PASSWORD}

RUN echo "${NEXUS_RELEASE_JPA_URL} ${NEXUS_RELEASE_WEB_URL}"

# 의존성 관련 파일만 먼저 복사 (캐시 레이어)
COPY build.gradle settings.gradle gradlew ./
COPY gradle gradle
RUN chmod +x ./gradlew
RUN ./gradlew dependencies

COPY . .
RUN chmod +x ./gradlew
RUN ./gradlew clean build -x test

#run stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app/identity-admin
COPY --from=build /app/identity-admin/build/libs/*SNAPSHOT.jar identity-admin.jar
ENTRYPOINT ["java", "-jar", "identity-admin.jar"] 