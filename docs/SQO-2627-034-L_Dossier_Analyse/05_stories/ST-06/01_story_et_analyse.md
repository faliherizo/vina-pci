# ST-06 — Gérer une éclosion

| Épopée | Modules | Exigences |
|---|---|---|
| Éclosions | `eclosion`, `surveillance` | EF-005, EF-021, EF-008 (ligne du temps, courbe de l'éclosion), EF-018 |

## Récit
En tant que conseillère PCI, je veux regrouper et suivre des cas potentiellement liés afin d'investiguer une éclosion.

## Règles métier vérifiables
1. Une éclosion est un agrégat : numéro unique par tenant, catégorie et agent du catalogue, lieux, mesures, cas liés.
2. Le rattachement d'un cas exige une justification ; une suggestion automatique n'est jamais rattachée sans décision.
3. La clôture suit le workflow configuré et exige une date de fin ≥ dernier cas.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** trois cas de gastroentérite dans la même unité en 48 h, **lorsque** le signal de regroupement est évalué, **alors** une investigation est proposée, sans création automatique d'éclosion. |
| CA-2 | **Étant donné** une éclosion ouverte, **lorsque** j'y rattache un cas avec justification, **alors** le lien est tracé (auteur, justification). |
| CA-3 | **Étant donné** une éclosion dont le dernier cas date du 10 mars, **lorsque** je la clôture au 5 mars, **alors** la réponse est 422 `eclosion.cloture.anterieure-dernier-cas`. |
| CA-T | **Étant donné** un second tenant configuré différemment, **lorsque** les scénarios ci-dessus y sont rejoués, **alors** aucune donnée ni configuration n'est partagée (MT-CA-1, MT-CA-2). |

Chaque critère est couvert par un test automatisé au format AAA ([normes §6.2](../../../normes/04-normes-de-developpement.md#62-structure-aaa--obligatoire-pour-tout-test)).

## Portée tenant
Exécutée dans le tenant établi par le jeton ; listes, règles, rôles et paramètres proviennent de la configuration publiée du tenant
([source unique](../../03_architecture/07_architecture_multitenant_parametrage.md)).

## Dépendances
- Grille officielle de conformité A/B (Q-01) pour le rattachement aux énoncés.
- Référentiels et définitions PCI approuvés par le tenant.

## Validation (10 novembre 2026)

| Élément | Résultat |
|---|---|
| Verdict | **Prête après ST-02** — révisé le 12 novembre 2026 : prête (ST-02 livrée) ; signal par installation (voir ci-dessous) |
| Constats | Seuils d'investigation configurables (MT-05). |
| Tests E2E (données JSON) | Rattacher un cas à une éclosion (`e2e/donnees/st06-eclosions.json`). |
| Tests de performance (JMeter, données CSV) | Registre des éclosions (L2). |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).

## Validation au regard du besoin du client (11 novembre 2026)

Écarts relevés et corrections retenues : [planificateur §3](../02_planificateur.md#3-validation-des-analyses-restantes-au-regard-du-besoin-du-client-11-novembre-2026),
intégrés ci-dessous.

## Validation détaillée (12 novembre 2026)

Dépendances livrées : ST-02 (cas détectés ou déclarés, date de début, installation), ST-03 (programmes), MT-03 (installations),
MT-04 (catalogues désignés), MT-07 (portée par installation). Constats tranchés avant le code :

- **Module** : nouveau module `eclosion` (prévu par l'architecture), Spring Data JPA / Hibernate (ADR 0009). Il lit les cas par
  un **port publié** de `surveillance` (`ObservationCas` : identifiant, patient, programme, installation, date de début) ; il ne
  touche jamais aux tables de `surveillance`.
- **Règle 1** : le **numéro** est saisi par l'équipe PCI selon sa propre convention (aucun format figé) et unique dans le tenant
  (409). La **catégorie** (courte ou longue durée, type d'éclosion : EF-005), l'**agent** (facultatif tant qu'il n'est pas
  identifié) et les **mesures** proviennent de catalogues **désignés par le tenant** (ADR 0005). Les **lieux** sont des
  installations du tenant (au moins une).
- **CA-1, signal de regroupement** : le tenant définit ses règles de signal (programme, seuil de cas, fenêtre en jours) ; le
  signal compte, par programme et par installation, les cas dont la date de début tombe dans la fenêtre se terminant aujourd'hui
  et qui ne sont rattachés à aucune éclosion. Il est **calculé à la lecture** et ne crée jamais d'éclosion (règle 2) : l'écran
  propose d'en ouvrir une. **Écart** : un cas de ST-02 porte une installation mais pas d'unité ; le signal se calcule donc par
  installation (le lieu le plus fin connu). « 48 h » s'exprime par une fenêtre de 2 jours, la date de début étant une date.
  Granularité unité : à reprendre quand le cas portera l'unité (ST-03 bis).
- **Règle 2, CA-2** : le rattachement exige une justification (1 à 500 caractères), un cas du tenant **visible dans la portée**
  de l'utilisateur (404 sinon) et une éclosion ouverte ; auteur et moment sont tracés ; un cas n'est rattaché qu'une fois à une
  même éclosion (422 `eclosion.cas.deja-rattache`). Un cas peut appartenir à plusieurs éclosions (MCD).
- **Règle 3, CA-3** : la clôture fixe une date de fin non future, ≥ début de l'éclosion (400 `fin`) et ≥ date de début du
  **dernier cas rattaché**, relue dans `surveillance` au moment de la clôture (422 `eclosion.cloture.anterieure-dernier-cas`).
  **Workflow** : MT-06 n'est pas livré ; le cycle de vie est ouverte → clôturée, une éclosion clôturée ne se modifie plus (422
  `eclosion.cloturee`). Les étapes intermédiaires configurables relèvent de MT-06, comme pour ST-02.
- **EF-008 (planificateur §3)** : la fiche de l'éclosion présente une **ligne du temps** (ouverture, rattachements, clôture,
  dans l'ordre chronologique) et une **courbe épidémique** (nombre de cas par date de début, jours sans cas compris), rendue en
  graphique accessible doublé d'un tableau.
- **Concurrence** : chaque modification incrémente la version de l'éclosion ; l'adaptateur verrouille la ligne et refuse une
  écriture concurrente (409 `eclosion.modifiee-entre-temps`).
- **Portée** : une éclosion est visible si l'un de ses lieux est dans la portée `eclosion.lire` ; la modifier exige
  `eclosion.gerer` sur l'un de ses lieux (404 sinon) ; les paramètres exigent `eclosion.administrer`.

### Règles complémentaires vérifiables
4. Ouvrir une éclosion exige un numéro (1 à 30 caractères, lettres, chiffres, `.`, `_`, `-`) unique, une catégorie et des mesures
   en vigueur des catalogues désignés, un agent en vigueur s'il est fourni, une date de début non future et au moins un lieu
   dans la portée `eclosion.gerer` ; toutes les erreurs de champ sont rendues ensemble (400).
5. Les lieux et mesures d'une éclosion ouverte s'ajustent (mêmes contrôles) ; rien ne se supprime (EF-018).
6. Une règle de signal exige un programme en vigueur du catalogue désigné, un seuil de 2 à 50 cas et une fenêtre de 1 à 14 jours ;
   au plus 50 règles, une par programme.

### Critères ajoutés
| ID | Critère |
|---|---|
| CA-4 | **Étant donné** une éclosion à laquelle trois cas sont rattachés, **lorsque** j'ouvre sa fiche, **alors** la ligne du temps les présente dans l'ordre et la courbe épidémique compte les cas par date de début, jours sans cas compris. |
| CA-5 | **Étant donné** une conseillère limitée à l'installation de Hull, **lorsqu'elle** consulte le registre, **alors** elle ne voit pas l'éclosion de Gatineau et ne peut pas y rattacher de cas (404). |
| CA-6 | **Étant donné** un numéro déjà utilisé dans le tenant, **lorsque** j'ouvre une éclosion avec ce numéro, **alors** la réponse est 409 `eclosion.numero.deja-utilise`. |

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 objet | Applicable | Tenant du jeton, RLS forcée ; portée par lieu (registre, fiche, écritures) ; cas hors portée → 404 ; autre tenant → 404 | CA-5, CA-T |
| API3 propriétés | Applicable | DTO explicites ; ni tenant, ni auteur, ni version acceptés du client | Contrôleurs |
| API4 ressources | Applicable | Registre paginé ≤ 100 ; justification ≤ 500 ; ≤ 50 règles de signal, fenêtre ≤ 14 jours ; observation de cas bornée | Contrôleurs |
| API5 fonction | Applicable | `eclosion.lire`, `eclosion.gerer`, `eclosion.administrer` ; refus par défaut | Contrôleurs (403) |
| Renseignements de santé | Applicable | Aucun nom ni identifiant : les cas sont désignés par lien interne ; la justification n'est jamais journalisée | Revue, tests |

## Plan de tests
| Critère | Unitaire | Intégration (PostgreSQL réel) | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, règle 6 | `EclosionDomaineTest` (`DetecteurRegroupements`), `CommandesEclosionTest` | `EclosionControllerTest` (signal sans création) | `st06-eclosions.spec.ts` | `plans/st06.jmx` : signaux |
| CA-2, règle 2 | `EclosionDomaineTest`, `CommandesEclosionTest`, `PageEclosion.test.tsx` | `EclosionControllerTest` | `st06-eclosions.spec.ts` (`donnees/st06-eclosions.json`) | rattachement (`donnees/st06-eclosions.csv`) |
| CA-3, règle 3 | `EclosionDomaineTest`, `CommandesEclosionTest` | `EclosionControllerTest` (422) | `st06-eclosions.spec.ts` | — |
| CA-4 | `EclosionDomaineTest` (`CourbeEpidemique`), `PageEclosion.test.tsx` | `EclosionControllerTest` | `st06-eclosions.spec.ts` | fiche |
| CA-5, CA-6, règles 4, 5 | `CommandesEclosionTest` | `EclosionControllerTest` (portée, 409) | — | registre (L2) |
| CA-T | contrat `EclosionRepositoryContrat` (doublure **et** PostgreSQL) | `EclosionControllerTest` (second tenant : 404) | — | — |

Écrans : registre `PageEclosions` (`/eclosions`, signaux et ouverture en modale `<dialog>`), fiche `PageEclosion`
(`/eclosions/:id` : ligne du temps, courbe, rattachement, ajustement, clôture en modales), `PageParametresEclosion`
(`/administration/eclosions`). Maquette [UI-40](../../07_maquettes_UI/svg/UI-40_eclosions.svg), entrées dans
`e2e/donnees/ecrans.json`. Tests réels : `EclosionDomaineTest`, `CommandesEclosionTest`, contrat `EclosionRepositoryContrat`
(`EclosionMemoireTest`, `EclosionAdaptateursTest`), `ObservationCasAdaptateurTest`, `EclosionControllerTest` ; client
`PageEclosions.test.tsx`, `PageEclosion.test.tsx`, `PageParametresEclosion.test.tsx`, `EclosionGatewayHttp.test.ts`,
`ligneDuTemps.test.ts` ; E2E `st06-eclosions.spec.ts` (`donnees/st06-eclosions.json`) ; plan `perf/plans/st06.jmx`
(`donnees/st06-eclosions.csv`).
