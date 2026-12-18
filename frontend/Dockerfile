# syntax=docker/dockerfile:1.7
# Client web PCI servi par nginx (compte sans privilège), qui relaie /api vers l'API.
#   production : docker build --target production -t pci-web frontend/
#   démonstration locale (connexion par la page /connexion, ADR 0018) : docker build --target demo -t pci-web-demo frontend/
# Les vérifications (`npm run verifier`) tournent dans la chaîne d'intégration avant la construction de l'image.

FROM node:22-alpine AS dependances
WORKDIR /src
COPY package.json package-lock.json ./
RUN --mount=type=cache,target=/root/.npm npm ci --no-audit --no-fund

FROM dependances AS construction
# Aucun jeton en production : l'authentification OIDC du tenant remplacera la session de développement (MT-02).
# Royaume du bouton de connexion par défaut (ST-64) : celui de l'éditeur dans les images de la chaîne de livraison ; pci-demo sinon.
ARG VITE_OIDC_ROYAUME=pci-demo
ENV VITE_OIDC_ROYAUME=$VITE_OIDC_ROYAUME
# « console » : le bouton par défaut est présenté comme la connexion à la console de l'éditeur, pas comme un compte d'organisation.
ARG VITE_CONNEXION_PAR_DEFAUT=organisation
ENV VITE_CONNEXION_PAR_DEFAUT=$VITE_CONNEXION_PAR_DEFAUT
COPY . .
RUN npm run build

FROM nginxinc/nginx-unprivileged:1.31-alpine AS production
# Paquets Alpine à jour au moment de la construction (Trivy, 22 novembre 2026 : curl, OpenSSL, expat, musl… corrigés en amont après
# la publication de l'image de base) ; l'image reste exécutée par l'utilisateur non privilégié de nginx-unprivileged.
USER root
# CORRECTIFS_DU_JOUR (date fournie par la chaîne) : la mise à jour est rejouée chaque jour au lieu d'être reprise du cache.
ARG CORRECTIFS_DU_JOUR=local
RUN echo "correctifs du ${CORRECTIFS_DU_JOUR}" && apk upgrade --no-cache
USER 101
COPY docker/nginx/pci.conf.template /etc/nginx/templates/default.conf.template
COPY docker/nginx/pci-en-tetes-securite.conf /etc/nginx/snippets/pci-en-tetes-securite.conf
COPY docker/nginx/pci-compression.conf /etc/nginx/snippets/pci-compression.conf
COPY --from=construction /src/dist/ /usr/share/nginx/html/
# Adresse de l'API vue depuis ce conteneur ; résolue au démarrage par le gabarit nginx (envsubst).
ENV PCI_API_AMONT=http://api:8091
ENV PCI_OIDC_AMONT=http://identite-oidc:8080
ENV PCI_OIDC_ROYAUME=pci-demo
ENV PCI_CSP_CONNEXION=""
ENV PCI_DOMAINE_ORGANISATIONS=""
ENV PCI_RELAIS_DE_CONFIANCE=127.0.0.1/32
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --retries=3 CMD wget -q -O /dev/null http://127.0.0.1:8080/sante || exit 1

# DÉMONSTRATION LOCALE : même client que la production, aucun jeton dans l'image ni inséré au démarrage. Le visiteur se connecte
# par la page /connexion, servie par l'émetteur de démonstration de l'API en profil « local » (ADR 0018).
FROM production AS demo
