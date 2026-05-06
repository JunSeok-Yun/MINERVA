FROM openjdk:17-slim

WORKDIR /workspace

# 필수 도구 설치 (Gradle 빌드 및 dos2unix 포함)
RUN apt-get update && apt-get install -y \
    unzip tar bash dos2unix uuid-runtime \
 && rm -rf /var/lib/apt/lists/*

# entrypoint 파일 복사
COPY entrypoint-daemon.sh /entrypoint-daemon.sh
COPY entrypoint-java.sh /entrypoint-java.sh
RUN dos2unix /entrypoint-java.sh \
    && chmod +x /entrypoint-java.sh
RUN chmod +x /entrypoint-daemon.sh

# 기본 실행 명령
CMD ["./entrypoint-daemon.sh"]