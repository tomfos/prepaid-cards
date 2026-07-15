# --- Etape 1 : build ---------------------------------------------------------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Cache des dependances Maven : copiees seules d'abord pour profiter du cache
# Docker tant que le pom.xml ne change pas.
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# --- Etape 2 : image d'execution ---------------------------------------------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring

# Pre-cree avec les bons droits : Docker initialise un volume nomme vide en y
# recopiant proprietaire/permissions du repertoire de l'image a ce chemin.
# /data/nas-archive represente le partage reseau (NAS) monte sur ce serveur -
# le stockage MinIO (collecte) est desormais un vrai conteneur, plus un stub disque.
RUN mkdir -p /data/nas-archive && chown -R spring:spring /data/nas-archive

USER spring:spring

COPY --from=build /app/target/cartes-prepayees.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
