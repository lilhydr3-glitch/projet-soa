# syntax=docker/dockerfile:1
# ============================================================
#  API REST locationvoiture (port 8082, contexte /locationvoiture)
# ============================================================

# --- Etape 1 : construction du jar ---------------------------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace

# Les dependances sont mises en cache tant que le pom.xml ne change pas.
COPY pom.xml ./
RUN mvn -B -q -DskipTests dependency:resolve

COPY src ./src
RUN mvn -B -q -DskipTests package

# --- Etape 2 : image d'execution -----------------------------
FROM eclipse-temurin:17-jre-alpine

# Utilisateur non root dedie a l'application.
RUN addgroup -S app && adduser -S -G app app

WORKDIR /app
COPY --from=build /workspace/target/*.jar /app/app.jar
RUN chown -R app:app /app

USER app
EXPOSE 8082

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -Djava.security.egd=file:/dev/./urandom"

# Sonde de sante de l'orchestrateur (route exposee par HealthController).
HEALTHCHECK --interval=15s --timeout=3s --start-period=45s --retries=5 \
  CMD wget -qO- http://127.0.0.1:8082/locationvoiture/health >/dev/null || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
