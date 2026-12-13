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
# RoyaumesVersionnesTest (ST-73) lit les royaumes du dépôt (docker/, deploiement/), hors du contexte de cette image : il tourne
# dans la chaîne (etape-identite-oidc.yml) et par outils/tests.sh, sur le dépôt complet.
RUN --mount=type=cache,target=/root/.m2 ./mvnw -q -B package -Dtest='!RoyaumesVersionnesTest,!*IT' -Dsurefire.failIfNoSpecifiedTests=false

FROM quay.io/keycloak/keycloak:26.8.2@sha256:b12c63c23040beff917078db3d32acfefae21383dc96362cd4b47dd7a9e3ec43
COPY --from=construction --chown=keycloak:keycloak /src/target/pci-identite-oidc.jar /opt/keycloak/providers/pci-identite-oidc.jar
# CVE-2026-102554 (Guava, déni de service, élevée) : Keycloak 26.8.2, dernière version publiée, embarque Guava 33.6.0. Le jar est
# remplacé par la 33.7.2-jre corrigée (empreinte SHA-256 épinglée, recoupée avec le SHA-1 de Maven Central), SOUS LE MÊME NOM : la
# liste des jars de Quarkus désigne les fichiers par leur nom. À retirer dès qu'une version de Keycloak embarque Guava ≥ 33.7.2.
ADD --chown=keycloak:keycloak \
    --checksum=sha256:b530942257fb935f8b2cfaa5f8eb5bd59c555fd8e8d01b8ce98912e077ea606c \
    https://repo1.maven.org/maven2/com/google/guava/guava/33.7.2-jre/guava-33.7.2-jre.jar \
    /opt/keycloak/lib/lib/main/com.google.guava.guava-33.6.0-jre.jar
# Options de construction figées dans l'image (démarrage « start --optimized » en installation réelle). Le mode « start-dev » de la
# pile de démonstration recalcule sa configuration au démarrage et charge le même fournisseur.
RUN /opt/keycloak/bin/kc.sh build --health-enabled=true --http-relative-path=/oidc
# Aucun secret dans l'image : comptes d'administration, base et liaison à l'annuaire sont fournis à l'exécution.
