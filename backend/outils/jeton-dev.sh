#!/usr/bin/env bash
# Jeton HS256 de DÉVELOPPEMENT pour le profil « local » (secret public de application-local.yml, jamais en production).
# Usage : outils/jeton-dev.sh [tenant] [permissions séparées par des virgules]
set -euo pipefail
SECRET="secret-de-developpement-pci-local-non-confidentiel-32o"
LOCATAIRE="${1:-0f3c2b1a-0000-4000-8000-00000000d3a0}"
PERMISSIONS="${2:-patient.lire,patient.creer,patient.identifiant.demasquer,referentiel.lire,referentiel.administrer,organisation.lire,organisation.administrer}"
b64() { openssl base64 -A | tr '+/' '-_' | tr -d '='; }
MAINTENANT=$(date +%s)
ENTETE=$(printf '{"alg":"HS256","typ":"JWT"}' | b64)
LISTE=$(printf '"%s",' ${PERMISSIONS//,/ }); LISTE="[${LISTE%,}]"
CHARGE=$(printf '{"sub":"developpeur-local","locataire":"%s","permissions":%s,"iat":%s,"exp":%s}' \
  "$LOCATAIRE" "$LISTE" "$MAINTENANT" "$((MAINTENANT + 28800))" | b64)
SIGNATURE=$(printf '%s.%s' "$ENTETE" "$CHARGE" | openssl dgst -sha256 -hmac "$SECRET" -binary | b64)
printf '%s.%s.%s\n' "$ENTETE" "$CHARGE" "$SIGNATURE"
