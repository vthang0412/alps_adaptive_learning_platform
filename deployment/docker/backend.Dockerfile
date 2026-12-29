# Backend Dockerfile for ALPS
# Multi-stage build: Gradle build + JRE 21

# Stage 1: Build with Gradle Wrapper
FROM gradle:8.14.3-jdk21 AS builder

WORKDIR /app

# Copy gradle wrapper and source
COPY backend/gradlew backend/gradle/wrapper/ ./gradle/wrapper/
COPY backend/build.gradle.kts backend/settings.gradle.kts backend/src ./backend/src/

# Grant execute permission to gradlew
RUN chmod +x gradlew

# Run Gradle wrapper to generate dependencies and compile
# Using --no-daemon for container environment
RUN ./gradlew clean bootJar --no-daemon -x test

# Stage 2: Run with JRE 21
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copy the JAR from builder
COPY --from=builder /app/build/libs/*.jar app.jar

# Expose port
EXPOSE 8080

# Set entrypoint
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
