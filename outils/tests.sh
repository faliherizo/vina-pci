#!/usr/bin/env bash
# Lance chaque famille de tests séparément ; « tout » enchaîne du plus rapide au plus lent (les très lents en dernier).
# Poste partagé : les familles marquées (lent) se lancent en fin de semaine ou de nuit, ou sur demande explicite (CLAUDE.md).
# Usage : outils/tests.sh <commande> [arguments]      outils/tests.sh aide
set -euo pipefail
RACINE="$(cd "$(dirname "$0")/.." && pwd)"
SERVEUR="$RACINE/backend"; CLIENT="$RACINE/frontend"; E2E="$RACINE/e2e"; PERF="$RACINE/perf"; INTRUSION="$RACINE/pentest"; SIMULATEURS="$RACINE/simulateurs"; OIDC="$RACINE/identite-oidc"
LARGEURS=(largeur-390 largeur-768 largeur-1280 largeur-1680)
# Un sous-ensemble ne peut pas tenir les portes de couverture agrégées : elles ne s'appliquent qu'aux exécutions complètes.
PARTIEL=(-Djacoco.skip=true -Dsurefire.failIfNoSpecifiedTests=false)

aide() {
  cat <<'AIDE'
Serveur (backend/, Maven)
  serveur:unitaires            tests sans base de données (domaine, application, ArchUnit, conventions)
  serveur:integration          tests sur PostgreSQL réel (Testcontainers), étiquette « integration »
  serveur:cible <Motif> [-D…]  tests choisis, ex. 'PatientControllerTest' ; options Maven en sus (ex. -Dopenapi.regenerer=true)
  serveur:bdd ['regex']        scénarios BDD (Cucumber), tous ou ceux dont le nom correspond à l'expression
  serveur:test                 mvn test (tous les tests, sans les portes)
  serveur:verify               mvn verify : Checkstyle, tests, ArchUnit, portes JaCoCo
  serveur:openapi              mvn verify en régénérant docs/api/openapi.json
  serveur:install              mvn clean install
  serveur:mutation [lot] (lent) PIT, tout le code ou un lot (domaine, application, infrastructure, api) ; reprise incrémentale
Client (frontend/, Vitest)
  client:test [chemin]         tests Vitest, tous ou ceux d'un dossier
  client:verifier              ESLint, tsc, tests et couverture
  client:mutation    (lent)    Stryker
Bout en bout (e2e/, Playwright ; démarre l'API 8092 et le client 5181 au besoin)
  e2e:cible <spec...> [-- largeurs]   spécifications choisies à 1280 px, ou aux largeurs données (ex. -- tout)
  e2e:exigences [A.x.y|EF-nnn…] [-- largeurs]  spécifications des exigences fonctionnelles (annexe 7.00, section A, et catalogue
                               EF/EFT), toutes ou celles des identifiants donnés, et le contrôle de leurs matrices
                               (e2e/donnees/exigences-fonctionnelles.json, e2e/donnees/exigences-catalogue.json)
  e2e:verifier                 ESLint et tsc du projet E2E
  e2e:complet        (lent)    toutes les spécifications, 4 largeurs
  e2e:conteneur      (lent)    toutes les spécifications contre la pile conteneurisée
Fournisseur d'identité (identite-oidc/, extension Keycloak, ST-55)
  oidc:verify                  tests JUnit, ArchUnit, portes JaCoCo et tests Node du script (100 %)
  oidc:script                  tests Node du script du thème seul, seuils de couverture à 100 %
  oidc:integration   (lent)    Keycloak 26.8.2 réel avec le JAR (Testcontainers, Docker requis)
  oidc:mutation      (lent)    PIT du domaine (MSI ≥ 90 %)
Simulateurs des systèmes externes (simulateurs/, ST-44)
  simulateurs:test             tests et couverture des simulateurs (SI-SPIN, admission, émetteur MLLP)
  simulateurs:emettre <scénario> [options]   envoie un scénario HL7 fictif à l'écouteur MLLP (sans scénario : la liste)
Performance et sécurité
  perf <plan> [fils] [durée]  (lent)  tir JMeter contre l'API de mesure (8091), verdict SLO
  intrusion          (lent)    tests de pénétration de la pile locale, ZAP, Trivy
  audit              (lent)    dépendances : OWASP dependency-check (clé NVD : propriété nvdApiKey de ~/.m2/settings.xml), npm audit
Enchaînements
  rapide                       serveur:unitaires, client:verifier, e2e:verifier, simulateurs:test, oidc:script, oidc:verify
  tout               (lent)    serveur:verify, client:verifier, e2e:verifier, simulateurs:test, oidc:script, oidc:verify, e2e:complet,
                               oidc:integration, mutations, perf (PLANS_PERF), intrusion, audit
AIDE
}

etape() {
  local nom="$1"; shift
  local debut=$SECONDS
  printf '\n=== %s ===\n' "$nom"
  "$@"
  printf '=== %s : réussi en %ss ===\n' "$nom" "$((SECONDS - debut))"
}

mvn_() { (cd "$SERVEUR" && ./mvnw "$@"); }
oidc_() { (cd "$OIDC" && ./mvnw "$@"); }
oidc_script() {
  (cd "$OIDC" && node --test --experimental-test-coverage --test-coverage-include='src/main/resources/**/*.js' \
    --test-coverage-lines=100 --test-coverage-branches=100 --test-coverage-functions=100 src/test/js/defi-anti-robot.test.cjs)
}
npm_() { local dossier="$1"; shift; (cd "$dossier" && npm "$@"); }

e2e_cible() {
  local specs=() largeurs=(largeur-1280)
  while (($#)); do
    if [[ "$1" == "--" ]]; then shift; [[ "${1:-}" == "tout" ]] && largeurs=("${LARGEURS[@]}") || largeurs=("$@"); break; fi
    specs+=("$1"); shift
  done
  ((${#specs[@]})) || { echo "spécification attendue (ex. tests/ef020-recherche.spec.ts)" >&2; exit 2; }
  local projets=(); for largeur in "${largeurs[@]}"; do projets+=("--project=$largeur"); done
  (cd "$E2E" && npx playwright test "${specs[@]}" "${projets[@]}")
}

# Spécifications des matrices d'exigences (annexe A et catalogue EF/EFT), pour les identifiants donnés (aucun : tous), puis e2e_cible.
e2e_exigences() {
  local criteres=() reste=()
  while (($#)); do [[ "$1" == "--" ]] && { reste=("$@"); break; }; criteres+=("$1"); shift; done
  local specs
  specs=$(cd "$E2E" && node -e '
    const lire = (fichier) => JSON.parse(require("fs").readFileSync(fichier, "utf8")).exigences;
    const exigences = [...lire("donnees/exigences-fonctionnelles.json"), ...lire("donnees/exigences-catalogue.json")];
    const voulus = process.argv.slice(1);
    const choisies = exigences.filter((e) => voulus.length === 0 || voulus.includes(e.id));
    if (choisies.length === 0) { console.error("critère inconnu : " + voulus.join(" ")); process.exit(2); }
    const noms = new Set(["a00-exigences-fonctionnelles", ...choisies.flatMap((e) => e.specifications)]);
    console.log([...noms].map((nom) => "tests/" + nom + ".spec.ts").join("\n"));' ${criteres[@]+"${criteres[@]}"})
  # shellcheck disable=SC2086 # une spécification par ligne, sans espace
  e2e_cible $specs ${reste[@]+"${reste[@]}"}
}

perf_() {
  (cd "$RACINE" && docker compose up -d --wait postgres)
  "$PERF/outils/executer.sh" "$@"
}

intrusion() {
  npm_ "$INTRUSION" test
  npm_ "$INTRUSION" run zap
  npm_ "$INTRUSION" run trivy
}

tout() {
  etape "serveur:verify" mvn_ verify
  etape "client:verifier" npm_ "$CLIENT" run verifier
  etape "e2e:verifier" npm_ "$E2E" run verifier
  etape "simulateurs:test" npm_ "$SIMULATEURS" test
  etape "oidc:script" oidc_script
  etape "oidc:verify" oidc_ verify
  echo "--- Familles lentes ---"
  etape "e2e:complet" npm_ "$E2E" test
  etape "oidc:integration" oidc_ -Pintegration verify
  mkdir -p "$SERVEUR/.pit"; etape "serveur:mutation" mvn_ -Ppitest verify
  etape "oidc:mutation" oidc_ -Ppitest verify
  etape "client:mutation" npm_ "$CLIENT" run mutation
  local plan
  for plan in ${PLANS_PERF:-}; do etape "perf $plan" perf_ "$plan"; done
  [[ -n "${PLANS_PERF:-}" ]] || echo "perf : ignoré (PLANS_PERF non défini, ex. PLANS_PERF='st13 mt04')"
  etape "intrusion" intrusion
  etape "audit" audit
}

# Normes §4 : dépendances auditées. La clé NVD n'est jamais versionnée : elle vient de ~/.m2/settings.xml (ou de -DnvdApiKey=…).
audit() {
  mvn_ org.owasp:dependency-check-maven:check -DfailBuildOnCVSS=7
  npm_ "$CLIENT" audit --audit-level=high
}

commande="${1:-aide}"; (($#)) && shift
case "$commande" in
  serveur:unitaires)   etape "$commande" mvn_ test -DexcludedGroups=integration "${PARTIEL[@]}" ;;
  serveur:integration) etape "$commande" mvn_ test -Dgroups=integration "${PARTIEL[@]}" ;;
  serveur:cible)       etape "$commande" mvn_ test -Dtest="${1:?motif attendu}" "${PARTIEL[@]}" "${@:2}" ;;
  serveur:bdd)         etape "$commande" mvn_ test -Dtest=ScenariosBddTest ${1:+"-Dcucumber.filter.name=$1"} "${PARTIEL[@]}" ;;
  serveur:test)        etape "$commande" mvn_ test ;;
  serveur:verify)      etape "$commande" mvn_ verify ;;
  serveur:openapi)     etape "$commande" mvn_ verify -Dopenapi.regenerer=true ;;
  serveur:install)     etape "$commande" mvn_ clean install ;;
  serveur:mutation)    etape "$commande $*" mvn_ -Ppitest verify ${1:+-Dpit.cibles="ca.vinaitsolution.pci.*.$1.*"} ;;
  client:test)         etape "$commande" npm_ "$CLIENT" exec -- vitest run "$@" ;;
  client:verifier)     etape "$commande" npm_ "$CLIENT" run verifier ;;
  client:mutation)     etape "$commande" npm_ "$CLIENT" run mutation ;;
  e2e:cible)           etape "$commande" e2e_cible "$@" ;;
  e2e:exigences)       etape "$commande" e2e_exigences "$@" ;;
  e2e:verifier)        etape "$commande" npm_ "$E2E" run verifier ;;
  e2e:complet)         etape "$commande" npm_ "$E2E" test ;;
  e2e:conteneur)       etape "$commande" bash -c "cd '$RACINE' && docker compose --profile e2e run --rm e2e" ;;
  simulateurs:test)    etape "$commande" npm_ "$SIMULATEURS" test ;;
  oidc:verify)         etape "$commande" oidc_ verify ;;
  oidc:script)         etape "$commande" oidc_script ;;
  oidc:integration)    etape "$commande" oidc_ -Pintegration verify ;;
  oidc:mutation)       etape "$commande" oidc_ -Ppitest verify ;;
  simulateurs:emettre) etape "$commande" npm_ "$SIMULATEURS" run emettre -- "$@" ;;
  perf)                etape "$commande $*" perf_ "$@" ;;
  intrusion)           etape "$commande" intrusion ;;
  audit)               etape "$commande" audit ;;
  rapide)              etape "serveur:unitaires" mvn_ test -DexcludedGroups=integration "${PARTIEL[@]}"
                       etape "client:verifier" npm_ "$CLIENT" run verifier
                       etape "e2e:verifier" npm_ "$E2E" run verifier
                       etape "simulateurs:test" npm_ "$SIMULATEURS" test
                       etape "oidc:script" oidc_script
                       etape "oidc:verify" oidc_ verify ;;
  tout)                tout ;;
  aide|-h|--help)      aide ;;
  *)                   echo "commande inconnue : $commande" >&2; aide; exit 2 ;;
esac
