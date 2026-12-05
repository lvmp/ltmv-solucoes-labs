FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
RUN apk add --no-cache bash
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
RUN chmod +x ./gradlew
COPY src ./src
CMD ["./gradlew", "test", "--no-daemon"]
