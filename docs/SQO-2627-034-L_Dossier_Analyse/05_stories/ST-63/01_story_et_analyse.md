# ST-63 — Chaîne de livraison par paliers (dev sur OVH ; preprod et prod sur Azure, plus tard)

| Épopée | Modules | Exigences |
|---|---|---|
| Exploitation, sécurité de la chaîne d'approvisionnement logicielle | `.github/workflows`, `deploiement/` (pipeline, OVH), documentation d'exploitation | Sécurité (normes §8), qualité (portes bloquantes), [ADR 0057](../../../adr/0057-chaine-de-livraison-par-paliers.md) |

## Récit
En tant qu'éditeur, je veux que chaque fusion soit construite, contrôlée (essais, sécurité, vulnérabilités) et déployée par une
chaîne automatisée, découpée en étapes distinctes et promue de palier en palier, afin que rien n'arrive sur un serveur sans avoir
passé les mêmes portes qu'en local.

## Validation au regard du besoin
- Demande du 8 décembre 2026 : « pipeline de déploiement CI/CD en orchestrateur de pipeline, tous les steps séparés, pas dans un seul
  gros fichier, avec des étapes build, analyse de sécurité, vulnérabilités, etc., et déploiement dans les différents paliers (dev sur
  OVH ; preprod et prod sur Azure plus tard) ».
- Le dépôt n'avait aucune chaîne d'intégration : les portes (`./mvnw verify`, `npm run verifier`, ArchUnit, JaCoCo, ESLint) ne
  tournaient que sur le poste.
- Modèle : la chaîne de télésoin (orchestrateur sans règle, gabarits `workflow_call`, logique dans des scripts essayés).

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Un orchestrateur (`livraison.yml`) n'enchaîne que des étapes, chacune dans son propre fichier `etape-*.yml` (`workflow_call`) ; il ne contient aucune règle. | `actionlint` ; `organisation.test.mjs` |
| CA-2 | Étapes : paramètres, qualité de la chaîne, serveur, client, fournisseur d'identité, E2E de fumée, sécurité du code (CodeQL, secrets), sécurité des dépendances et de la configuration (Dependency-Check, `npm audit`, Trivy), images, analyse et signature des images (Trivy, cosign, SBOM, provenance), déploiement. | idem |
| CA-3 | Plan de livraison : `develop` → dev ; `main` → dev, preprod ; étiquette `vX.Y.Z` → dev, preprod, prod ; manuel de « depuis » à « jusqu'à » sans dépasser ce que la référence admet (refus au premier job). Preprod et prod visent Azure et restent inactifs tant que `PCI_AZURE_ACTIF` n'est pas vrai : le plan les annonce reportés, sans échec. | `paliers.test.mjs` |
| CA-4 | Les images sont construites une fois et déployées **par empreinte** ; le manifeste refuse toute image sans empreinte `sha256` ou hors du registre attendu. | `manifeste.test.mjs` |
| CA-5 | Le palier dev se déploie sur OVH par SSH, empreinte d'hôte épinglée : sauvegarde de toutes les bases avant toute écriture (un vidage en échec ou vide arrête tout), tirage, démarrage sans construction, attente de la santé, essai de fumée ; tout échec après la première écriture rétablit la dernière version validée (composition et images). | `ovh.test.mjs`, `executeur.test.mjs` |
| CA-6 | Preprod et prod exigent tous les contrôles réussis et une approbation humaine (environnements GitHub) ; prod exige une étiquette de version. | `actionlint` ; revue de `livraison.yml` |
| CA-7 | La composition OVH ne reprend rien du profil `local` : aucun secret en clair, aucune session de démonstration en un clic (ADR 0018), API et base non publiées, limites de mémoire ; les secrets sont tirés sur le serveur par `preparer-le-palier.sh`, jamais versionnés. | `docker compose config` ; `preparer-le-palier.test.mjs` |
| CA-8 | Les scripts de la chaîne sont couverts à ≥ 96 % des lignes et ≥ 92 % des branches ; `actionlint` et `shellcheck` sans écart. | étape « qualité de la chaîne » |

## Conception
- **Orchestrateur** `.github/workflows/livraison.yml` : déclencheurs (`develop`, `main`, `v*`, manuel), concurrence par référence,
  enchaînement des étapes. Chemin rapide : les images partent dès les paramètres, dev se déploie dès qu'elles sont poussées ; les
  contrôles tournent en parallèle et leur échec bloque preprod et prod.
- **Étapes** `.github/workflows/etape-*.yml`, une responsabilité chacune, actions épinglées par empreinte de commit.
- **Logique** `deploiement/pipeline/*.mjs` (Node 22, sans dépendance) : `paliers` (plan), `manifeste` (images par empreinte),
  `ovh` (étapes du déploiement et retour arrière), `executeur` (SSH), `livraison` (ligne de commande). Essais `node:test`.
- **Palier OVH** `deploiement/ovh/` : composition autonome (PostgreSQL 17, API, client, Keycloak), rôle applicatif créé avec un mot
  de passe tiré sur le serveur, préparation unique du palier, bloc nginx `pci` et `*.pci`.

## Séquence du déploiement OVH

```mermaid
sequenceDiagram
  participant O as Orchestrateur
  participant D as Étape déploiement OVH
  participant S as Serveur (SSH, empreinte épinglée)
  O->>D: manifeste (images par empreinte)
  D->>S: palier préparé ? (.env)
  D->>S: sauvegarde des bases (pg_dumpall, si une version validée existe)
  D->>S: composition, puis .env.images (entrée standard)
  D->>S: tirage (jeton éphémère, configuration Docker temporaire)
  D->>S: bascule up --wait, essai de fumée (santé, route de démonstration 401/404)
  D->>S: version validée (valide/ ← composition + images)
```

| Cas | Comportement |
|---|---|
| Nominal | Toutes les étapes réussissent ; `valide/` reçoit la composition et les images en place. |
| Palier non préparé | Arrêt à la première étape (code 3), rien n'est écrit. |
| Premier déploiement (pas de `valide/`) | Aucune sauvegarde (aucune base) ; un échec n'a rien à rétablir : il est annoncé tel quel. |
| Sauvegarde en échec ou vide | Arrêt avant toute écriture : aucune migration ne part sans vidage. Base arrêtée sur un palier existant : elle est démarrée pour être sauvegardée. |
| Échec après la première écriture (composition, images, tirage, santé, fumée) | Retour à la version validée (composition **et** images) ; le message dit si le retour a réussi. Les migrations déjà appliquées ne sont pas défaites : restauration du vidage (exploitation § 8). |

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| A05 Mauvaise configuration de sécurité | Applicable | Composition autonome : aucun profil Spring (pas de session de démonstration), aucun port publié, base sur un réseau interne sans sortie, API et client en lecture seule sans privilège, limites de mémoire et de processus | `etape-qualite-chaine.yml` (jq sur `docker compose config`) ; essai de fumée (401/404) |
| A08 Intégrité du logiciel et de la chaîne d'approvisionnement | Applicable | Actions épinglées par commit ; outils téléchargés vérifiés par SHA-256 ; images par empreinte ; signature cosign, attestations SLSA et CycloneDX ; Trivy, Dependency-Check, `npm audit` | `organisation.test.mjs`, `manifeste.test.mjs`, étapes de sécurité |
| A07 Identification et authentification | Applicable | Clé SSH dédiée, `StrictHostKeyChecking=yes` avec empreinte vérifiée hors bande ; jeton du registre éphémère, jamais écrit sur le serveur | `executeur.test.mjs`, `ovh.test.mjs` (jeton absent de la commande) |
| A03 Injection (commandes distantes) | Applicable | Commandes formées de valeurs validées par liste blanche ; contenus et jeton par l'entrée standard ; `spawn` sans interpréteur local | `ovh.test.mjs`, `manifeste.test.mjs`, `executeur.test.mjs` |
| A02 Défaillances cryptographiques / secrets | Applicable | Secrets tirés sur le serveur (`openssl`), `.env` 600 dans un répertoire 700, jamais versionnés ; gitleaks sur tout l'historique | `preparer-le-palier.test.mjs` ; `etape-securite-code.yml` |
| A09 Journalisation et surveillance | Applicable | Journal du déploiement étape par étape dans l'exécution ; environnement du palier inscrit dans chaque ligne JSON de l'API (SIEM, ST-40) | `livraison.test.mjs` |
| API8 Mauvaise configuration (API) | Applicable | Mêmes contrôles que A05 ; route de démonstration absente en essai de fumée | essai de fumée |
| A01, A04, A06, A10 ; API1 à API7, API9, API10 | Non applicable | Aucune route, aucun objet métier ni règle d'autorisation nouveaux ; A06 (composants vulnérables) est couvert par A08 | — |

## Plan de tests
| Critère | Essai |
|---|---|
| CA-1 | `organisation.test.mjs` : orchestrateur sans `steps`/`run`, chaque étape appelée est un `workflow_call`, actions épinglées, permissions en lecture par défaut ; `actionlint` |
| CA-3 | `paliers.test.mjs` : plan par référence, reports Azure, refus (référence, palier inconnu, au-delà du maximum) ; `livraison.test.mjs` (sorties, code 1) |
| CA-4 | `manifeste.test.mjs` : empreinte, registre, version, JSON illisible |
| CA-5 | `ovh.test.mjs` : ordre des étapes, retour arrière (déclenché ou non, issue annoncée), sauvegarde **exécutée** dans `sh` avec un faux `docker` (succès, premier déploiement, `pg_dumpall` en échec, vidage vide) ; `executeur.test.mjs` |
| CA-7 | `etape-qualite-chaine.yml` (jq), `preparer-le-palier.test.mjs`, essai de fumée ; essai réel local de la composition |
| CA-8 | `npm test` (seuils 96/92/96) ; `actionlint`, `shellcheck` |

## Limites
- **Promotion par référence, non par artefact** : chaque livraison (`develop`, `main`, étiquette) reconstruit ses images. Les
  contrôles portent sur les octets livrés par cette même exécution, mais une étiquette ne réutilise pas l'empreinte validée sur `main`.
- **E2E de fumée** sur la pile construite depuis les sources (profil `local`), non sur les images poussées.
- **Étiquette hors de `main`** : `paliers.mjs` ne vérifie pas l'ascendance ; une règle de protection des étiquettes `v*` du dépôt
  est à poser (exploitation § 2).
- **Keycloak** démarre en `start` (configuration reconstruite au démarrage) : ni lecture seule ni `--optimized` sans image dédiée.
  L'administrateur d'amorçage reste dans l'environnement du conteneur jusqu'à ST-64.
- **Limite de débit** du client (`limit_req` par adresse) : derrière le nginx central, toutes les requêtes viennent de la même
  adresse ; à régler avec `set_real_ip_from` en ST-64.
- **Compte `deploy` du groupe `docker`** : équivalent administrateur du serveur partagé ; une compromission de la chaîne donne le
  serveur. Raison de la clé dédiée, de l'empreinte épinglée et de l'environnement « dev » limité aux références livrables.

## Hors périmètre (ST-64)
Comptes et données de démonstration, royaume Keycloak de démonstration sans annuaire, sous-domaine de tenant qui préremplit
l'organisation à la connexion. Sans eux, le palier dev démarre et répond à sa sonde, mais personne ne peut s'y connecter.

## Statut
Réalisée le 8 décembre 2026 sur `story/st-63-chaine-de-livraison`.
- Essais de la chaîne : **94 réussis**, couverture 100 % lignes et fonctions, 97,9 % branches ; `actionlint`, `shellcheck` sans
  écart ; gitleaks sur l'historique (154 commits) : aucun constat.
- **Essais réels sur le poste** : composition OVH démarrée (4 services sains, route de démonstration 401, base sans sortie réseau,
  ≈ 1,15 Gio au repos) ; commandes du déploiement exécutées : sauvegarde `pg_dumpall` (PCI et Keycloak), version validée, retour
  arrière effectif après un tirage en échec.
- **Revue `gardien-architecture`** : non conforme au premier passage, sans bloquant ; six majeurs (sortie de l'étape paramètres sans
  `pipefail`, sauvegarde silencieuse ou sautée, retour arrière limité aux images, version précédente non vérifiée, CA-7 sans test,
  fiche incomplète) et mineurs, corrigés le même jour ; restes écrits aux limites ci-dessus.
- **Non exécuté** : la chaîne elle-même sur GitHub (dépôt sans environnements ni variables réglés ; c'est l'utilisateur qui pousse),
  le déploiement sur un serveur OVH (serveur cible à décider : mémoire insuffisante sur le serveur partagé actuel).
