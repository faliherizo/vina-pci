#!/usr/bin/env bash
# Joue un plan contre l'API de mesure (profils local,perf, jeu « volume ») puis rend le verdict SLO.
# Usage : outils/executer.sh <plan> [fils] [duree_s]     ex. : outils/executer.sh st13 10 120
set -euo pipefail
RACINE="$(cd "$(dirname "$0")/.." && pwd)"
PLAN="${1:?plan attendu (ex. st13)}"; FILS="${2:-10}"; DUREE="${3:-120}"
# PCI_PERF_TENANT : tenant visé à la place de celui du jeu « volume », pour une pile sans ce jeu (pile SQL Server : tenant de
# démonstration). Seuls les plans qui préparent leurs propres données ont alors un sens.
TENANT_VOLUME="${PCI_PERF_TENANT:-0f3c2b1a-0000-4000-8000-0000000001f0}"
JETON="$("$RACINE/../backend/outils/jeton-dev.sh" "$TENANT_VOLUME")"
JETON_PLATEFORME="$("$RACINE/../backend/outils/jeton-dev.sh" --plateforme)"
# Second sujet (fictif, jeu « volume ») : une définition de surveillance est publiée par une autre personne que son auteur (ST-03).
JETON_APPROBATEUR="$(SUJET=approbateur-surveillance "$RACINE/../backend/outils/jeton-dev.sh" "$TENANT_VOLUME")"
# Code de tir à deux chiffres (le NAM du jeu volume est [A-Z]{4}[0-9]{8} : PERF + tir + compteur à six chiffres). Il avance d'un
# cran à chaque tir, conservé dans rapports/.tir : la minute courante, employée auparavant, revenait toutes les heures et rejouait
# les mêmes codes (409 à la préparation) sur la base de mesure, qui garde les données des tirs précédents.
COMPTEUR_TIR="$RACINE/rapports/.tir"
PRECEDENT="$(cat "$COMPTEUR_TIR" 2>/dev/null || date +%M)"
TIR="$(printf '%02d' $(( (10#$PRECEDENT + 1) % 100 )))"
echo "$TIR" > "$COMPTEUR_TIR"
SORTIE="$RACINE/rapports/$(date +%Y-%m-%d_%H%M%S)_$PLAN"
mkdir -p "$SORTIE"
curl -fsS "http://${HOTE:-localhost}:${PORT:-8091}/actuator/health" >/dev/null || { echo "API de mesure injoignable" >&2; exit 2; }
jmeter -n -t "$RACINE/plans/$PLAN.jmx" -l "$SORTIE/resultats.jtl" -j "$SORTIE/jmeter.log" -e -o "$SORTIE/tableau-de-bord" \
  -Jjeton="$JETON" -JjetonPlateforme="$JETON_PLATEFORME" -JjetonApprobateur="$JETON_APPROBATEUR" -Jtir="$TIR" -Jfils="$FILS" -Jduree="$DUREE" -Jdonnees="$RACINE/donnees" \
  -Jhote="${HOTE:-localhost}" -Jport="${PORT:-8091}" -Jjmeter.save.saveservice.output_format=csv
"$RACINE/outils/verifier-slo" "$SORTIE/resultats.jtl" "$SORTIE/verdict.md"
