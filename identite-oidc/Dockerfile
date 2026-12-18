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

# Socle d'exécution reconstruit, comme le fait le Containerfile officiel de Keycloak : paquets installés dans une racine vierge depuis
# UBI 9, puis copiés sur UBI 9 micro. Raison : l'image officielle 26.8.2 (dernière publiée, 7 décembre 2026) embarque
# glibc 2.34-290.el9_9, touchée par CVE-2026-136270 (élévation de privilèges, élevée, corrigée en 2.34-290.el9_9.2) que la porte
# Trivy refuse. Reconstruire prend les correctifs Red Hat du jour sans attendre une nouvelle image de Keycloak. La distribution
# Keycloak elle-même (/opt/keycloak) reste celle de l'image officielle épinglée. À revenir à « FROM keycloak » dès qu'une image
# officielle passe la porte (ADR 0066).
FROM registry.access.redhat.com/ubi9@sha256:b53a088876cc7b894a4facb45f9e9833bd13f33c017208932ad24d263314c7b9 AS socle
# CORRECTIFS_DU_JOUR (date fournie par la chaîne) : l'installation reprend chaque jour les paquets Red Hat du jour au lieu du cache
# des constructions, qui gardait dbus et expat vulnérables (17 décembre 2026).
ARG CORRECTIFS_DU_JOUR=local
RUN echo "correctifs du ${CORRECTIFS_DU_JOUR}" && mkdir -p /mnt/rootfs \
    && dnf install --installroot /mnt/rootfs java-21-openjdk-headless glibc-langpack-en findutils \
        --releasever 9 --setopt install_weak_deps=false --nodocs -y \
    && dnf --installroot /mnt/rootfs clean all \
    && rpm --root /mnt/rootfs -e --nodeps setup

FROM quay.io/keycloak/keycloak:26.8.2@sha256:b12c63c23040beff917078db3d32acfefae21383dc96362cd4b47dd7a9e3ec43 AS keycloak

FROM registry.access.redhat.com/ubi9-micro@sha256:9a20f9b755ac6d976f5259bc482b244d61afc340fd3b435f4465d5b4c7ba6d50
ENV LANG=en_US.UTF-8 KC_RUN_IN_CONTAINER=true
COPY --from=socle /mnt/rootfs/ /
COPY --from=keycloak --chown=1000:0 /opt/keycloak /opt/keycloak
RUN echo "keycloak:x:0:root" >> /etc/group \
    && echo "keycloak:x:1000:0:keycloak user:/opt/keycloak:/sbin/nologin" >> /etc/passwd
USER 1000
EXPOSE 8080 8443 9000
ENTRYPOINT ["/opt/keycloak/bin/kc.sh"]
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
