# Stage 1: Build all modules
FROM maven:3.9.14-eclipse-temurin-25-alpine AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline

COPY . .
RUN mvn clean package -DskipTests

# Stage 2: Hungry Feed Application
FROM openjdk:25-ea-slim-bookworm AS bot
COPY --from=builder /app/target/*.jar hungry_feed.jar
ENTRYPOINT ["java", "-jar", "/hungry_feed.jar"]
