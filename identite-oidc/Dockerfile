# syntax=docker/dockerfile:1.7
# ST-55 (ADR 0055) : image du fournisseur d'identité de la plateforme PCI — Keycloak 26.8.2 et son extension
# (authentificateur « formulaire de connexion avec défi anti-robot » et thème de connexion « pci », livrés dans le même JAR).
# Les tests ne s'exécutent pas ici : ils tournent avant, par `./mvnw verify` (portes JaCoCo), et l'image n'en reprend que l'artefact.
# Construction : docker build -t pci-identite-oidc identite-oidc/

FROM eclipse-temurin:21-jdk AS construction
WORKDIR /src
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
# Dépendances dans une couche distincte : un changement de code ne les retélécharge pas.
RUN --mount=type=cache,target=/root/.m2 ./mvnw -q -B dependency:go-offline
COPY src/ src/
RUN --mount=type=cache,target=/root/.m2 ./mvnw -q -B -DskipTests package

FROM quay.io/keycloak/keycloak:26.8.2
COPY --from=construction --chown=keycloak:keycloak /src/target/pci-identite-oidc.jar /opt/keycloak/providers/pci-identite-oidc.jar
# Options de construction figées dans l'image (démarrage « start --optimized » en installation réelle). Le mode « start-dev » de la
# pile de démonstration recalcule sa configuration au démarrage et charge le même fournisseur.
RUN /opt/keycloak/bin/kc.sh build --health-enabled=true --http-relative-path=/oidc
# Aucun secret dans l'image : comptes d'administration, base et liaison à l'annuaire sont fournis à l'exécution.
