# syntax=docker/dockerfile:1.7
# ST-55 (ADR 0055) : image du fournisseur d'identité de la plateforme PCI — Keycloak 26.8.2 et son extension
# (authentificateur « formulaire de connexion avec défi anti-robot » et thème de connexion « pci », livrés dans le même JAR).
# Les tests JUnit et ArchUnit du module tournent ici (phase « test » de « package ») : une image ne se construit pas sur un module
# rouge. Les portes de couverture, les tests Node du script et l'intégration Keycloak tournent par outils/tests.sh (oidc:verify,
# oidc:integration), l'image de construction n'ayant ni Node ni Docker.
# Images épinglées par empreinte (relevée le 7 décembre 2026) ; à rafraîchir avec la montée de version de Keycloak.
# Construction : docker build -t pci-identite-oidc identite-oidc/

FROM eclipse-temurin:21-jdk@sha256:c861c938f5ca89b5f2c22ac53d1dc270a1b029bace4fbccb6aa7966d569656d0 AS construction
WORKDIR /src
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
# Dépendances dans une couche distincte : un changement de code ne les retélécharge pas.
RUN --mount=type=cache,target=/root/.m2 ./mvnw -q -B dependency:go-offline
COPY src/ src/
RUN --mount=type=cache,target=/root/.m2 ./mvnw -q -B package

FROM quay.io/keycloak/keycloak:26.8.2@sha256:b12c63c23040beff917078db3d32acfefae21383dc96362cd4b47dd7a9e3ec43
COPY --from=construction --chown=keycloak:keycloak /src/target/pci-identite-oidc.jar /opt/keycloak/providers/pci-identite-oidc.jar
# Options de construction figées dans l'image (démarrage « start --optimized » en installation réelle). Le mode « start-dev » de la
# pile de démonstration recalcule sa configuration au démarrage et charge le même fournisseur.
RUN /opt/keycloak/bin/kc.sh build --health-enabled=true --http-relative-path=/oidc
# Aucun secret dans l'image : comptes d'administration, base et liaison à l'annuaire sont fournis à l'exécution.
