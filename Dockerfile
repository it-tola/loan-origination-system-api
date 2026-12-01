
# Stage 1: Build application
FROM eclipse-temurin:25-jdk AS build

WORKDIR /workspace

# Copy project source and Gradle files
COPY . .

# Build Spring Boot executable JAR
RUN chmod +x gradlew && \
    ./gradlew clean bootJar --no-daemon

# Stage 2: Run application
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /workspace/build/libs/*.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
