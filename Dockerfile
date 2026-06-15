# syntax=docker/dockerfile:1

# --- Build stage ---
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# --- Runtime stage ---
FROM eclipse-temurin:17-jre-jammy AS runtime
WORKDIR /app
ENV TZ=America/Sao_Paulo
COPY --from=build /app/target/navalha-backend-*.jar app.jar
# Cloud Run injects PORT; Spring binds 0.0.0.0:${PORT}
EXPOSE 3001
ENTRYPOINT ["sh", "-c", "java -XX:MaxRAMPercentage=75 -jar app.jar"]
