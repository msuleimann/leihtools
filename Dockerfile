# ===================================================================
# LeihTools Dockerfile - Multi-Stage Build
# ===================================================================
# 
# Dieses Dockerfile erstellt ein optimiertes Docker-Image für die
# LeihTools-Anwendung mit einem Multi-Stage-Build-Prozess.
#
# Stage 1: Build-Umgebung (Maven + OpenJDK)
# Stage 2: Runtime-Umgebung (nur JRE)
#
# Design Pattern: Builder Pattern
# - Trennt Build-Prozess von Runtime-Umgebung
# - Reduziert finale Image-Größe erheblich
# ===================================================================

# ===================================================================
# STAGE 1: BUILD STAGE
# ===================================================================
FROM maven:3.9.6-eclipse-temurin-17 AS builder

# Metadaten für das Image
LABEL maintainer="LeihTools Team"
LABEL description="LeihTools - Werkzeugverleih-Plattform"
LABEL version="1.0.0"

# Arbeitsverzeichnis im Container setzen
WORKDIR /app

# Nur pom.xml kopieren für besseres Caching der Dependencies
COPY pom.xml .

# Dependencies herunterladen (wird gecacht wenn pom.xml unverändert)
RUN mvn dependency:go-offline -B

# Quellcode kopieren
COPY src ./src

# Anwendung kompilieren und paketieren
# -DskipTests: Tests überspringen für schnelleren Build
# -B: Batch-Modus (weniger Ausgabe)
RUN mvn clean package -DskipTests -B

# ===================================================================
# STAGE 2: RUNTIME STAGE
# ===================================================================
FROM eclipse-temurin:17-jre AS runtime

# Metadaten für Runtime-Image
LABEL stage="runtime"

# Arbeitsverzeichnis für Runtime
WORKDIR /app

# Benutzer für Sicherheit erstellen (nicht als root laufen)
RUN groupadd -r leihtools && useradd -r -g leihtools leihtools

# JAR-Datei aus Build-Stage kopieren
COPY --from=builder /app/target/leihtools-*.jar app.jar

# Create data directory and assign ownership for tables if not in Memory
RUN mkdir -p /app/data && chown -R leihtools:leihtools /app/data

# Define a volume for persistent data storage
VOLUME ["/app/data"]

# Ownership an leihtools-User übertragen
RUN chown leihtools:leihtools app.jar

# Zu non-root User wechseln
USER leihtools

# Port freigeben (obwohl CLI-only, für zukünftige Erweiterungen)
EXPOSE 8080

# Health Check definieren
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
    CMD java -version || exit 1

# JVM-Optimierungen für Container-Umgebung
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC"

# Anwendung starten
# exec form für bessere Signal-Behandlung
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

# ===================================================================
# BUILD INSTRUCTIONS:
# ===================================================================
# 
# Image erstellen:
# docker build -t leihtools:latest .
#
# Container starten:
# docker run -it --rm leihtools:latest
#
# Mit Volume für Persistierung:
# docker run -it --rm -v leihtools-data:/app/data leihtools:latest
#
# ===================================================================

