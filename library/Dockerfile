# Use the pre-built JAR (built locally by Gradle) directly.
# This avoids Gradle having to download its distribution inside the container.
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
