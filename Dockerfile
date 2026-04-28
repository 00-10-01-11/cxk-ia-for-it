# ============================================================
# Dockerfile – AssuRDirect Habitation Service
# Build multi-étapes : compile avec Maven, exécute avec JRE
# ============================================================

# ---- Étape 1 : Build avec Maven ----
FROM eclipse-temurin:17-jdk-alpine AS build

LABEL maintainer="AssuRDirect DSI <dsi@assurdirect.com>"
LABEL description="Serious Game IA – Micro-service Habitation (bug race condition inclus)"

WORKDIR /workspace

# Copie du pom.xml en premier pour profiter du cache des couches Docker
COPY pom.xml .
COPY .mvn/ .mvn/
COPY mvnw .
RUN chmod +x mvnw

# Téléchargement des dépendances Maven (couche cachée si pom.xml inchangé)
RUN ./mvnw dependency:go-offline -B -q

# Copie des sources et compilation
COPY src/ src/

# Package sans les tests (les tests nécessitent une BDD en mémoire active)
RUN ./mvnw package -DskipTests -B -q

# ---- Étape 2 : Image d'exécution (JRE allégé) ----
FROM eclipse-temurin:17-jre-alpine AS runtime

WORKDIR /app

# Utilisateur non-root pour la sécurité
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

# Copie du jar compilé depuis l'étape build
COPY --from=build /workspace/target/habitation-service-*.jar app.jar

# Port exposé
EXPOSE 8080

# Variables d'environnement configurables
ENV JAVA_OPTS="-Xms256m -Xmx512m" \
    AS400_LATENCY_MS=300 \
    SPRING_PROFILES_ACTIVE=default

# Point d'entrée
ENTRYPOINT ["sh", "-c", \
  "java $JAVA_OPTS \
   -Das400.simulated-latency-ms=$AS400_LATENCY_MS \
   -Dspring.profiles.active=$SPRING_PROFILES_ACTIVE \
   -jar app.jar"]
