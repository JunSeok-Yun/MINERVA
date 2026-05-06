#build stage
FROM gradle:8.14.3-jdk21 AS build
WORKDIR /app/gateway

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
WORKDIR /app/gateway
COPY --from=build /app/gateway/build/libs/*SNAPSHOT.jar gateway.jar
ENTRYPOINT ["java", "-jar", "gateway.jar"]