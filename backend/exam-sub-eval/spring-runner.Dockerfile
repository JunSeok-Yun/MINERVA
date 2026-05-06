FROM openjdk:17-slim

# Gradle 설치
RUN apt-get update && \
    apt-get install -y --no-install-recommends \
        wget unzip tar bash dos2unix && \
    wget -q https://services.gradle.org/distributions/gradle-8.5-bin.zip -P /tmp && \
    unzip -q -d /opt/gradle /tmp/gradle-8.5-bin.zip && \
    ln -s /opt/gradle/gradle-8.5/bin/gradle /usr/bin/gradle && \
    rm -rf /var/lib/apt/lists/* /tmp/gradle-8.5-bin.zip

WORKDIR /workspace

# entrypoint
COPY entrypoint-daemon.sh /entrypoint-daemon.sh
COPY entrypoint-gradle.sh /entrypoint-gradle.sh
RUN dos2unix /entrypoint-daemon.sh /entrypoint-gradle.sh
RUN chmod +x /entrypoint-daemon.sh /entrypoint-gradle.sh

CMD ["/entrypoint-daemon.sh"]
