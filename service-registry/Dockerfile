# ── Stage 1: Build ────────────────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml ./pom.xml
COPY service-registry/pom.xml ./service-registry/pom.xml
COPY service-registry/src     ./service-registry/src

RUN mvn -f pom.xml install -N -DskipTests -B
RUN mvn -f service-registry/pom.xml dependency:go-offline -B
RUN mvn -f service-registry/pom.xml package -DskipTests -B

# ── Stage 2: Runtime ──────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Install curl so Docker healthchecks work
RUN apk add --no-cache curl

RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build /app/service-registry/target/*.jar app.jar
RUN chown spring:spring app.jar
USER spring

EXPOSE 8761
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
