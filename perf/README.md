# Tests de performance (JMeter) — plateforme PCI

Projet **indépendant** (PERF-01) : aucun code applicatif, rien d'importé de `backend/` ni de `frontend/` ; il ne parle à l'API
que par HTTP. Les cibles (classes, SLO par opération) viennent **uniquement** de
[`docs/performance/sli-slo-sla.md`](../docs/performance/sli-slo-sla.md) : `verifier-slo` les y lit, rien n'est recopié ici.

```
perf/
├── plans/      un plan par story (st13.jmx…) — générés par outils/generer-plans (catalogue déclaratif)
├── donnees/    CSV d'entrée (séparateur « ; », en-tête) — générés par outils/generer-donnees (graine fixe)
├── outils/     generer-donnees · generer-plans · executer.sh · verifier-slo
└── rapports/<date>_<plan>/   verdict.md, tableau-de-bord/ (HTML JMeter), resultats.jtl, jmeter.log
```

Prérequis : JMeter 5.6 (`jmeter` dans le `PATH`), Python ≥ 3.10, `curl`, `openssl`.

## 1. Environnement de mesure

Base dédiée `pci_perf` et API en profils `local,perf` (le profil `perf` ajoute le contexte Liquibase `volume` :
400 000 patients répartis sur trois tenants qui partagent les tables — le tenant mesuré et deux voisins).

```bash
docker compose up -d --wait postgres
docker exec pci-postgres psql -U pci_proprietaire -d postgres -c "CREATE DATABASE pci_perf OWNER pci_proprietaire"
cd backend && ./mvnw -q package -DskipTests
PCI_DB_URL=jdbc:postgresql://localhost:55433/pci_perf java -Xmx2g -jar target/pci-api-0.1.0-SNAPSHOT.jar \
  --spring.profiles.active=local,perf          # premier démarrage ≈ 13 min (chargement du volume), ensuite ≈ 30 s
```

## 2. Exécuter

```bash
perf/outils/generer-donnees                   # si les CSV doivent être régénérés
perf/outils/generer-plans                     # après toute modification du catalogue
perf/outils/executer.sh st13 10 120           # plan, utilisateurs simultanés, durée (s) ; code 1 si un SLO échoue
```

Unicité par tir : les NAM créés valent `PERF` + code de tir + compteur ; les types d'identifiant créés, `PERF-<tir>-<n>`. Le
code de tir (deux chiffres, imposés par le format du NAM) avance d'un cran à chaque tir et se conserve dans `rapports/.tir` (non
versionné) : cent tirs sur une même base `pci_perf` avant qu'un code revienne — au-delà, recréer la base.

### Variante conteneurisée (sans JMeter ni Python sur le poste — ADR 0010)

```bash
PCI_PROFILS=local,perf PCI_BASE=pci_perf docker compose --profile perf run --rm perf mt04 10 120
```

L'image `perf` (JMeter 5.6.3, empreinte vérifiée) monte le dépôt et vise l'API conteneurisée (`HOTE=api`) ; les rapports
restent dans `perf/rapports/`.

## 3. Ajouter une story

1. Ajouter ses opérations au §3 de `docs/performance/sli-slo-sla.md` (`ContratApiDocumentationTest` l'exige).
2. Ajouter ses CSV dans `outils/generer-donnees` et ses requêtes dans le catalogue de `outils/generer-plans`.
3. Étendre le contexte Liquibase `volume` si la story crée une table.
4. Exécuter le profil nominal et consigner le statut dans le document des SLO.

## 4. Lire le verdict

- Les fils de **préparation** (groupe `preparation()` de `generer-plans`, nom préfixé « Préparation — ») créent les données du
  tir une fois, à froid : leurs échantillons ne sont pas mesurés, mais un seul échec fait échouer le verdict.
- Une opération de classe **Traitement** s'engage sur un débit (« 5 000 lignes en 10 min ») que les petits fichiers d'un plan ne
  mesurent pas : ses durées sont rapportées, seuls ses 5xx et ses assertions décident. Le débit se mesure avec les volumes du client.
- Une opération sans ligne au §3 du document des SLO fait échouer le verdict (« opération sans engagement »).
