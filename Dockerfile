# ---------- Stage 1: Build ----------
FROM maven:3.9.8-eclipse-temurin-21 AS build
WORKDIR /app
# Copy pom and source
COPY pom.xml .
RUN mvn -q -e -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

# ---------- Stage 2: Run ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
# Copy the fat jar (adjust artifactId/version if needed)
COPY --from=build /app/target/*.jar app.jar

# Health check uses Actuator (optional but nice)
HEALTHCHECK --interval=10s --timeout=3s --retries=10 CMD curl -f http://localhost:8080/actuator/health || exit 1

# Helpful defaults (can be overridden by docker-compose)
ENV JAVA_OPTS=""
ENV DB_HOST=postgres
ENV DB_PORT=5432
ENV DB_NAME=upsell_db
ENV DB_USER=upsell
ENV DB_PASSWORD=upsell

EXPOSE 8080
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"]
