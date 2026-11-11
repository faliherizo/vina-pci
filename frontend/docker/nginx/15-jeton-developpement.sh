#!/bin/sh
# DÉMONSTRATION LOCALE UNIQUEMENT (cible « demo ») : recopie le client et y insère un jeton HS256 de développement frais
# pour le sujet « developpeur-local » (ses droits viennent du rôle de démonstration du tenant, MT-07),
# signé avec le secret public du profil « local » de l'API (même logique que backend/outils/jeton-dev.sh).
set -eu
: "${PCI_JETON_SECRET_DEVELOPPEMENT:?secret de développement attendu (profil local de l'API)}"
LOCATAIRE="${PCI_DEMO_LOCATAIRE:-0f3c2b1a-0000-4000-8000-00000000d3a0}"
PERMISSIONS="${PCI_DEMO_PERMISSIONS:-patient.lire,patient.creer,patient.identifiant.demasquer,referentiel.lire,referentiel.administrer,organisation.lire,organisation.administrer}"
DUREE="${PCI_DEMO_DUREE_JETON_S:-28800}"

b64() { openssl base64 -A | tr '+/' '-_' | tr -d '='; }
MAINTENANT=$(date +%s)
LISTE=$(printf '%s' "$PERMISSIONS" | awk -F, '{for (i = 1; i <= NF; i++) printf "%s\"%s\"", (i > 1 ? "," : ""), $i}')
ENTETE=$(printf '{"alg":"HS256","typ":"JWT"}' | b64)
CHARGE=$(printf '{"sub":"developpeur-local","locataire":"%s","permissions":[%s],"iat":%s,"exp":%s}' \
  "$LOCATAIRE" "$LISTE" "$MAINTENANT" "$((MAINTENANT + DUREE))" | b64)
SIGNATURE=$(printf '%s.%s' "$ENTETE" "$CHARGE" | openssl dgst -sha256 -hmac "$PCI_JETON_SECRET_DEVELOPPEMENT" -binary | b64)

rm -rf /usr/share/nginx/html/*
cp -R /opt/pci/modele/. /usr/share/nginx/html/
grep -rl "__PCI_JETON_DEVELOPPEMENT__" /usr/share/nginx/html/assets \
  | xargs sed -i "s/__PCI_JETON_DEVELOPPEMENT__/$ENTETE.$CHARGE.$SIGNATURE/g"
echo "Jeton de démonstration inséré (tenant $LOCATAIRE, valide $DUREE s)."
