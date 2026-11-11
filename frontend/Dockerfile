# syntax=docker/dockerfile:1.7
# Client web PCI servi par nginx (compte sans privilège), qui relaie /api vers l'API.
#   production : docker build --target production -t pci-web frontend/
#   démonstration locale (jeton de DÉVELOPPEMENT généré au démarrage) : docker build --target demo -t pci-web-demo frontend/
# Les vérifications (`npm run verifier`) tournent dans la chaîne d'intégration avant la construction de l'image.

FROM node:22-alpine AS dependances
WORKDIR /src
COPY package.json package-lock.json ./
RUN --mount=type=cache,target=/root/.npm npm ci --no-audit --no-fund

FROM dependances AS construction
# Aucun jeton en production : l'authentification OIDC du tenant remplacera la session de développement (MT-02).
COPY . .
RUN npm run build

FROM nginxinc/nginx-unprivileged:1.29-alpine AS production
COPY docker/nginx/pci.conf.template /etc/nginx/templates/default.conf.template
COPY --from=construction /src/dist/ /usr/share/nginx/html/
# Adresse de l'API vue depuis ce conteneur ; résolue au démarrage par le gabarit nginx (envsubst).
ENV PCI_API_AMONT=http://api:8091
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --retries=3 CMD wget -q -O /dev/null http://127.0.0.1:8080/sante || exit 1

FROM dependances AS construction-demo
# Marqueur remplacé au démarrage du conteneur par un jeton frais : aucun jeton n'est figé dans l'image.
COPY . .
RUN VITE_JETON_DEVELOPPEMENT="__PCI_JETON_DEVELOPPEMENT__" npm run build

# DÉMONSTRATION LOCALE UNIQUEMENT : tout visiteur agit avec le jeton généré (tenant et permissions de PCI_DEMO_*).
FROM production AS demo
USER root
RUN apk add --no-cache openssl \
    && rm -rf /usr/share/nginx/html/* && chown nginx:nginx /usr/share/nginx/html
COPY --chmod=0755 docker/nginx/15-jeton-developpement.sh /docker-entrypoint.d/15-jeton-developpement.sh
# Modèle intact : chaque démarrage le recopie puis y insère un nouveau jeton (un redémarrage renouvelle le jeton).
COPY --from=construction-demo /src/dist/ /opt/pci/modele/
USER nginx
