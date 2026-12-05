FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
RUN chmod +x gradlew

COPY src ./src

# Pre-aquece dependencias Gradle na imagem para execucao instantanea no container
RUN ./gradlew testClasses --no-daemon

CMD ["./gradlew", "test", "--no-daemon"]
