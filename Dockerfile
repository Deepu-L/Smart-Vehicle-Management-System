# Stage 1: Build executable Spring Boot JAR
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Lightweight JRE runtime tuned for Render Free Tier (512 MB RAM)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY --from=build /app/target/*.jar app.jar
COPY docker-entrypoint.sh /app/docker-entrypoint.sh
RUN chmod +x /app/docker-entrypoint.sh && chown appuser:appgroup /app/app.jar /app/docker-entrypoint.sh

USER appuser

ENV SERVER_PORT=8081 \
    AUTO_OPEN_BROWSER=false \
    JAVA_OPTS="-XX:MaxRAMPercentage=70.0 -XX:+UseSerialGC -Xss512k"

EXPOSE 8081

HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=3 \
    CMD sh -c 'wget -qO- "http://localhost:${PORT:-${SERVER_PORT:-8081}}/actuator/health" | grep -q "\"status\":\"UP\"" || exit 1'

ENTRYPOINT ["/app/docker-entrypoint.sh"]
