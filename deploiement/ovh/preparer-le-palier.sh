#!/usr/bin/env bash
# Préparation UNIQUE d'un palier OVH, sur le serveur (ADR 0057) : répertoire privé et fichier .env dont chaque secret est tiré ici
# par openssl. Rien ne quitte le serveur ; la chaîne de livraison n'apporte ensuite que la composition et les images.
#
#   deploiement/ovh/preparer-le-palier.sh <répertoire> <domaine> [projet]
#   ex. : preparer-le-palier.sh ~/pci-dev pci.vinaitsolution.com pci-dev
#
# Refuse d'écraser un .env existant : des secrets retirés rendraient la base et les identifiants chiffrés illisibles.
set -euo pipefail

usage() { echo "usage : $0 <répertoire> <domaine> [projet]" >&2; exit 64; }
[[ $# -ge 2 && $# -le 3 ]] || usage
repertoire="$1"
domaine="$2"
projet="${3:-pci-dev}"
[[ "$domaine" =~ ^[a-z0-9]([a-z0-9.-]*[a-z0-9])?$ ]] || { echo "Domaine invalide : $domaine" >&2; exit 65; }
[[ "$projet" =~ ^[a-z0-9][a-z0-9-]{0,40}$ ]] || { echo "Projet invalide : $projet" >&2; exit 65; }

fichier="$repertoire/.env"
if [[ -e "$fichier" ]]; then
  echo "Palier déjà préparé : $fichier existe (le remplacer rendrait les données chiffrées illisibles)." >&2
  exit 73
fi

hex() { openssl rand -hex 32; }
cle() { openssl rand -base64 32; }
# Mots de passe des comptes de démonstration (ST-64) : saisis à la main, donc plus courts, mais tirés ici comme les autres.
mdp() { openssl rand -hex 10; }

umask 077
mkdir -p "$repertoire/initdb" "$repertoire/keycloak" "$repertoire/amorcage" "$repertoire/sauvegardes"
chmod 700 "$repertoire"
# initdb/ et keycloak/ sont montés dans les conteneurs (base : uid 70, Keycloak : uid 1000) : lisibles par eux ; amorcage/ (lu par
# l'hôte) suit la même règle. Leur contenu vient du dépôt, sans secret ; seul .env est privé.
chmod 755 "$repertoire/initdb" "$repertoire/keycloak" "$repertoire/amorcage"
cat > "$fichier" <<EOF
# Palier OVH de la plateforme PCI — secrets tirés le $(date -u +%Y-%m-%dT%H:%M:%SZ) sur ce serveur. NE JAMAIS VERSIONNER NI COPIER.
# Les clés de chiffrement protègent les noms et identifiants des patients : leur perte rend ces données illisibles.
PCI_PROJET=$projet
PCI_DOMAINE=$domaine
# Palier OVH = démonstration (ADR 0058) : données de référence FICTIVES du contexte « demo », jamais de donnée client.
PCI_LIQUIBASE_CONTEXTES=production,demo
PCI_DB_PROPRIETAIRE_MOT_DE_PASSE=$(hex)
PCI_DB_MOT_DE_PASSE=$(hex)
PCI_KEYCLOAK_DB_MOT_DE_PASSE=$(hex)
PCI_KEYCLOAK_ADMIN=admin-pci
PCI_KEYCLOAK_ADMIN_MOT_DE_PASSE=$(hex)
PCI_CHIFFREMENT_CLE_MAITRESSE=$(cle)
PCI_CHIFFREMENT_CLE_EMPREINTE=$(cle)
# Comptes de démonstration des royaumes Keycloak (deploiement/ovh/keycloak), fixés au premier démarrage de Keycloak ; profils
# métier ST-67 ; comptes du comité d'évaluation de l'appel d'offres SQO-2627-034-L (EVALUATIONA à C). Sur un palier déjà préparé, le déploiement ajoute les seuls comptes manquants (pipeline/ovh.mjs).
PCI_DEMO_MDP_OPERATEUR=$(mdp)
PCI_DEMO_MDP_APPROBATRICE=$(mdp)
PCI_DEMO_MDP_ADMINISTRATRICE=$(mdp)
PCI_DEMO_MDP_CONSEILLERE=$(mdp)
PCI_DEMO_MDP_GESTIONNAIRE=$(mdp)
PCI_DEMO_MDP_PILOTE=$(mdp)
PCI_DEMO_MDP_MICROBIOLOGISTE=$(mdp)
PCI_DEMO_MDP_SUPERUTILISATEUR=$(mdp)
PCI_DEMO_MDP_TI=$(mdp)
PCI_DEMO_MDP_EVALUATIONA=$(mdp)
PCI_DEMO_MDP_EVALUATIONB=$(mdp)
PCI_DEMO_MDP_EVALUATIONC=$(mdp)
EOF
chmod 600 "$fichier"
echo "Palier préparé : $fichier (600). Sauvegarder ce fichier hors du serveur, dans le gestionnaire de secrets de l'équipe."
