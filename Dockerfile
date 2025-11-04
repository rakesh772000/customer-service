# ------------------------------
# 1️⃣ Build Stage (Maven + JDK)
# ------------------------------
FROM maven:3.9.4-eclipse-temurin-17 AS build

WORKDIR /app

# Copy pom.xml and download dependencies first (for Docker cache efficiency)
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy actual source and build
COPY src ./src
RUN mvn clean package -DskipTests

# ------------------------------
# 2️⃣ Runtime Stage (Lightweight JRE)
# ------------------------------
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copy built JAR from previous stage
COPY --from=build /app/target/*.jar app.jar

# Set environment variables (used for Spring profiles or JVM tuning)
ENV SPRING_PROFILES_ACTIVE=prod
ENV JAVA_OPTS=""

# Expose Spring Boot port
EXPOSE 8080

# Run application with flexible JVM options
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
