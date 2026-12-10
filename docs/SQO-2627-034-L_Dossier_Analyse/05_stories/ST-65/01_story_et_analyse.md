# ST-65 — Espace super-administrateur : vue d'ensemble, modules et registre des tenants

| Épopée | Modules | Exigences |
|---|---|---|
| Console de l'éditeur (multi-tenant) | `locataire` (serveur et client), navigation `app` | MT-01, MT-01 bis, MT-10 a, ADR 0011, ADR 0019 |

## Récit
En tant qu'opérateur de la plateforme, je veux une vue d'ensemble des tenants et des modules et gérer les modules depuis le catalogue
lui-même, afin de piloter le parc des organisations sans ouvrir chaque fiche de tenant une à une.

## Validation au regard du besoin
- Demande du 9 décembre 2026 : « mettre en place un espace superadmin pour gérer les modules et les tenants ».
- La console existe (MT-01 bis : registre, fiche, statut, destruction ; MT-10 a : modules par tenant ; MT-10 b/c : offres et
  facturation ; ST-41 : arrêts). Il manque une vue d'ensemble, une recherche dans le registre et une gestion des modules par module
  (qui l'a, qui ne l'a pas), reprise de l'espace super-administrateur d'urgences-sante (catalogue groupé par famille, recherche,
  effet des dépendances annoncé avant l'enregistrement).
- Les règles d'activation restent celles du serveur (ADR 0019 : socle jamais désactivable, dépendances, offre du tenant) ; la console
  ne fait qu'annoncer leur effet.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | `GET /api/v1/plateforme/synthese` (permission `plateforme.locataires.lire`) rend le nombre de tenants inscrits, actifs et suspendus, et pour chaque module connu : socle, modules requis, modules qui le requièrent, nombre de tenants où il est actif (un module du socle l'est partout). | `SynthesePlateformeApplicationTest`, `SynthesePlateformeControllerTest` |
| CA-2 | `GET /api/v1/plateforme/locataires?recherche=&statut=` filtre le registre côté serveur : texte cherché sans casse dans le code ou le nom (`%` et `_` pris littéralement), statut `ACTIF` ou `SUSPENDU` ; un autre statut → 400 `locataire.statut-inconnu` sur le champ `statut`. La pagination porte sur la liste filtrée. | `LocataireControllerTest`, `SynthesePlateformeApplicationTest`, `RegistreLocatairesContrat` (doublure et adaptateur) |
| CA-3 | `GET /api/v1/plateforme/modules/{code}/locataires` (permission `plateforme.locataires.lire`) rend, paginés, les tenants avec l'état du module pour chacun ; module inconnu → 404 `locataire.module-introuvable`. | `SynthesePlateformeApplicationTest`, `SynthesePlateformeControllerTest` |
| CA-4 | Page « Vue d'ensemble » (`/plateforme`, accueil de l'opérateur) : indicateurs, adoption de chaque module, accès au registre et aux modules. | `PageVueEnsemble.test.tsx`, `st65-console-plateforme.spec.ts` |
| CA-5 | Page « Modules » (`/plateforme/modules`) : catalogue groupé par famille, filtrable ; un module choisi montre ses tenants paginés et permet de l'activer ou de le désactiver pour chacun, après une confirmation (modale native) qui annonce les modules entraînés par les dépendances ; l'enregistrement passe par la route existante `POST /locataires/{id}/modules` (permission `plateforme.locataires.administrer`) ; un refus du serveur (offre, socle) est affiché. | `effetBascule.test.ts`, `familleDuModule.test.ts`, `PageModules.test.tsx`, `st65-console-plateforme.spec.ts` |
| CA-6 | Registre : champ de recherche et filtre de statut ; la page revient à 1 à chaque changement. | `PageLocataires.test.tsx`, `st65-console-plateforme.spec.ts` |
| CA-7 | Les deux nouveaux écrans passent les contrôles de conformité (axe-core à 0, 4 largeurs sans débordement ni superposition, cibles ≥ 44 px). | `st65-console-plateforme.spec.ts` (`verifierConformite` sur chaque écran et la modale, 4 largeurs) ; `PageVueEnsemble.test.tsx`, `PageModules.test.tsx` (axe) |

## Conception
- **Serveur** (module `locataire`, portée plateforme, ADR 0011) :
  - critère `application/critere/CriteresRegistre` (recherche, enum `CriteresRegistre.Statut`) porté par `ListerLocatairesRequete` ;
  - port `EtatsLocatairesLecture` (état de chaque tenant : code, nom, actif, modules inactifs), implanté par l'adaptateur existant
    `LocataireLectureAdaptateur` (aucun nouvel adaptateur `JdbcClient`). Requêtes nouvelles portables (ADR 0039) : pagination
    `OFFSET … ROWS FETCH NEXT … ROWS ONLY` (SQL:2008), critères désactivés par un indicateur 1 et non par une chaîne vide (Oracle la
    confond avec NULL), tableau `modules_inactifs` lu par `java.sql.Array` ; la colonne tableau elle-même reste la dette de MT-10 a ;
  - requêtes `LireSynthesePlateformeRequete` et `ListerLocatairesDuModuleRequete` : l'agrégation se fait en mémoire, le registre
    des tenants d'une plateforme restant de l'ordre de la dizaine à la centaine de lignes ;
  - exception `ModuleIntrouvable` (404).
- **Client** (module `locataire`) : règles pures `familleDuModule`, `effetBascule` (fermeture des dépendances dans les deux sens) ;
  pages `PageVueEnsemble`, `PageModules` ; modale `ModaleBasculeModule` ; registre filtrable.
- **Navigation** : groupe « Plateforme » ouvert par « Vue d'ensemble » (`/plateforme`, nouvel accueil de l'opérateur, au lieu du
  registre), puis « Tenants de la plateforme » et « Modules » ; `mt01bis-console.spec.ts` passe désormais par la vue d'ensemble.
- **MCD** : sans objet (aucune table, aucune colonne). **Contrat d'API** : `docs/api/openapi.json` régénéré.
- **Maquettes** : UI-93 (vue d'ensemble), UI-94 (modules) dans `07_maquettes_UI/`.

## Contrat d'API
| Route | Permission | Réponses |
|---|---|---|
| `GET /api/v1/plateforme/synthese` | `plateforme.locataires.lire` | 200 `SynthesePlateformeReponse` (tenants inscrits, actifs, suspendus ; modules : code, socle, requis, requis par, tenants actifs) ; 401 ; 403 |
| `GET /api/v1/plateforme/locataires?recherche=&statut=&page=&taille=` | `plateforme.locataires.lire` | 200 page filtrée ; 400 `locataire.statut-inconnu` (champ `statut`) ; 401 ; 403 |
| `GET /api/v1/plateforme/modules/{code}/locataires?page=&taille=` | `plateforme.locataires.lire` | 200 page de `LocataireModuleReponse` (id, code, nom, statut, état du module) ; 404 `locataire.module-introuvable` ; 401 ; 403 |

La bascule réutilise `POST /api/v1/plateforme/locataires/{id}/modules` (MT-10 a, `plateforme.locataires.administrer`) : aucune route d'écriture
nouvelle. `docs/api/openapi.json` régénéré ; matrice d'accès du pentest à jour.

## Séquence
```mermaid
sequenceDiagram
  participant O as Opérateur (console)
  participant API as SynthesePlateformeController / ModulesPlateformeController
  participant G as Gestionnaires de requête
  participant L as EtatsLocatairesLecture (LocataireLectureAdaptateur)
  O->>API: GET /plateforme/modules/alerte/locataires?page=1
  API->>G: ListerLocatairesDuModuleRequete
  G->>G: module connu ? sinon ModuleIntrouvable (404)
  G->>L: états des tenants (code, statut, modules inactifs), paginés par code
  L-->>G: page d'états
  G-->>API: page de LocataireModuleVue (socle : actif partout)
  API-->>O: 200
  O->>O: ModaleBasculeModule : effetBascule (dépendances dans les deux sens)
  O->>API: POST /plateforme/locataires/{id}/modules (MT-10 a, règles ADR 0019)
```

## Grille OWASP API Top 10 (2023)
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 Autorisation au niveau de l'objet | Non applicable | Données d'installation (portée plateforme, ADR 0011) ; aucune donnée de tenant exposée hors code, nom, statut et modules | — |
| API2 Authentification | Applicable | Jeton `portee: plateforme` exigé ; jeton de tenant refusé (403) | `SynthesePlateformeControllerTest` (`doitRefuser…AUnJetonDeTenant`) |
| API3 Autorisation au niveau des propriétés | Applicable | Vues dédiées : ni administrateur initial ni motif de suspension dans la synthèse ou les tenants d'un module | `SynthesePlateformeControllerTest` (`doitTaire…`, `doitNeRendreQueDesDecomptes…`) |
| API4 Consommation de ressources | Applicable | Pagination bornée ; texte cherché de 100 caractères au plus (400 `locataire.recherche-trop-longue` sur le champ `recherche`) ; agrégation en mémoire sur un registre de l'ordre de la centaine | `LocataireControllerTest`, `SynthesePlateformeApplicationTest` |
| API5 Autorisation au niveau des fonctions | Applicable | Routes déclarées dans `ReglesAccesLocataire` (`plateforme.locataires.lire`), le reste `denyAll` | `SynthesePlateformeControllerTest` (403), pentest `09-privileges` |
| API6 Flux métier sensibles | Non applicable | Lecture seule ; la bascule passe par la route de MT-10 a | — |
| API7 SSRF | Non applicable | Aucun appel sortant | — |
| API8 Mauvaise configuration | Applicable | `%` et `_` de la recherche pris littéralement ; statut inconnu refusé en 400 | `RegistreLocatairesContrat`, `LocataireControllerTest` |
| API9 Inventaire | Applicable | OpenAPI régénéré, matrice d'accès du pentest, lignes SLO | `ContratApiDocumentationTest`, `09-privileges` |
| API10 Consommation d'API tierces | Non applicable | Aucune API tierce | — |

## Plan de tests
| Niveau | Fichier | Couvre |
|---|---|---|
| Application | `SynthesePlateformeApplicationTest` | CA-1 à CA-3 : décompte, adoption, socle, module inconnu, critères du registre |
| Contrat de port | `RegistreLocatairesContrat` (`RegistreLocatairesMemoireTest`, `RegistreLocatairesAdaptateurTest`) | recherche sans casse, jokers littéraux, filtre de statut, pagination de la liste filtrée |
| Intégration (PostgreSQL, Testcontainers) | `SynthesePlateformeControllerTest`, `LocataireControllerTest` | routes, permissions, 400 et 404 |
| Client | `familleDuModule.test.ts`, `effetBascule.test.ts`, `PageVueEnsemble.test.tsx`, `PageModules.test.tsx`, `PageLocataires.test.tsx`, `routes.test.tsx` | CA-4 à CA-6, axe-core, accueil de l'opérateur |
| E2E | `st65-console-plateforme.spec.ts`, `mt01bis-console.spec.ts` | CA-2 et CA-4 à CA-7 aux 4 largeurs |

## Limites
- L'E2E de la bascule ouvre la modale sur le premier tenant puis s'arrête avant de confirmer : le registre local compte des
  centaines de tenants de test triés par code, celui du test n'est pas garanti en première page. L'effet de la bascule reste prouvé
  par `PageModules.test.tsx` et par `mt10a-modules.spec.ts` (même route).
- Les familles de modules sont un regroupement d'affichage côté client (`familleDuModule`) ; un module nouveau va dans « Autres »
  tant que la console ne le range pas.
- La synthèse agrège en mémoire : à revoir si le registre dépasse quelques milliers de tenants.
- Les écrans de la console (`/plateforme`, `/plateforme/modules`) ne figurent pas dans `e2e/donnees/ecrans.json`, parcouru avec une
  session de tenant : comme les autres écrans de la console (UI-50, UI-78, UI-97), leur conformité est contrôlée par leur spécification
  (`verifierConformite` aux 4 largeurs, modale ouverte comprise).

## Hors périmètre
Quotas, consommation, bannière de maintenance globale (déjà couverte par les arrêts planifiés, ST-41), emprunt d'identité.

## Statut
Livré le 2026-12-10, fusionné dans `develop`.

- Serveur : 5 148 tests, couverture 99,96 % lignes, 97,88 % branches ; Checkstyle, ArchUnit, `PortabiliteSgbdTest` et portes JaCoCo
  vertes ; `docs/api/openapi.json` régénéré.
- Client : 1 466 tests, couverture 99,93 % lignes, 98,7 % branches ; ESLint et tsc à 0.
- E2E ciblés (`st65-console-plateforme`, `mt01bis-console`, `mt10a-modules`) : 28 tests réussis aux 4 largeurs. `mt01bis-console`
  passe désormais par le filtre du registre : le tenant inscrit n'était pas garanti en première page (fragilité antérieure).
- Revue `gardien-architecture` : recherche bornée à 100 caractères, SQL de filtre et de pagination portable, bascule sans
  code mort, familles en `Map` (clés héritées d'`Object`), libellés de tous les modules, tests d'autorisation et de vues dédiées
  ajoutés, fiche corrigée (POST, `CriteresRegistre.Statut`, `ContratApiDocumentationTest`), termes ajoutés au glossaire.
- Non exécutés (cadence de nuit) : suite E2E complète, PIT, Stryker, JMeter.
