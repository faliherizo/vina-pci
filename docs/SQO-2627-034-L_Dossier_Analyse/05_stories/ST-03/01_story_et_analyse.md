# ST-03 — Appliquer des définitions de surveillance versionnées

| Épopée | Modules | Exigences |
|---|---|---|
| Surveillance | `surveillance`, `laboratoire`, `parcours`, `referentiel` | EF-001, EF-002, EF-003, EF-016, EF-019 |

## Récit
En tant que conseillère PCI, je veux appliquer les définitions de surveillance aux infections nosocomiales et associées aux procédures afin de suivre les programmes requis.

## Règles métier vérifiables
1. Une définition est composée de **critères déclaratifs** dont les types (présence d'organisme, délai depuis l'admission, exposition à un dispositif…) sont des stratégies du code ; leurs paramètres sont des données.
2. Une version publiée est immuable ; elle exige une approbation par une personne différente de l'auteur.
3. Une évaluation conserve la version utilisée, les critères satisfaits et les données sources.
4. Les dénominateurs (patients-jours, jours-dispositif, interventions) sont des catalogues du tenant alimentés par les expositions.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** une définition en brouillon, **lorsque** son auteur tente de l'approuver, **alors** la réponse est 422 `surveillance.definition.auto-approbation`. |
| CA-2 | **Étant donné** une version 2 publiée avec effet au 1er mars, **lorsque** un résultat prélevé le 28 février est évalué, **alors** la version 1 est appliquée. |
| CA-3 | **Étant donné** une définition simulée sur 90 jours d'historique, **lorsque** la simulation se termine, **alors** le nombre de candidats par version est affiché sans créer de cas. |
| CA-4 | **Étant donné** un critère dont le type n'existe pas dans le code, **lorsque** la définition est soumise, **alors** la validation échoue (aucun code arbitraire accepté). |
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
| Verdict | **Prête après ST-01, MT-04, MT-05** |
| Constats | Simulation sur 90 jours : données historiques requises. Dénominateurs ISO/hémodialyse : Q-04. |
| Tests E2E (données JSON) | Publier une version et voir la date d'effet (`e2e/donnees/st03-definitions.json`). |
| Tests de performance (JMeter, données CSV) | Évaluation d'un lot de résultats (T1). |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).

## Validation détaillée au regard du besoin du client (11 novembre 2026)

Dépendances livrées : ST-01 (séjours), ST-01 bis (résultats normalisés), MT-04 (catalogues), MT-07 (portée). Écarts tranchés
avant le code ([planificateur §3](../02_planificateur.md)) :

- **EF-001 « en temps réel »** : chaque résultat accepté (ST-01 bis) est évalué **dans la même unité de travail** que sa réception
  ([ADR 0012](../../../adr/0012-unite-de-travail-pour-les-commandes-inter-modules.md)) ; aucun résultat n'échappe à l'évaluation.
- **Approbation (règle 2) sans MT-05** : le cycle des **définitions** est livré ici (brouillon → publiée par une autre personne
  titulaire de `surveillance.approuver`) ; MT-05 généralisera au reste de la configuration.
- **Périmètre des critères (EF-002, EF-003)** : critères calculables sur les données reçues — organisme, type de spécimen, délai
  depuis l'admission (attribution nosocomiale). Programmes sans laboratoire (gastroentérite, syndromique) : déclaration manuelle
  (ST-02). Critères d'exposition et dénominateurs : **ST-03 bis** (règle 4 reportée, Q-04).
- **Rien de figé** : le tenant désigne le catalogue de ses **programmes** ; organismes et spécimens d'un critère sont des valeurs
  des catalogues désignés par le laboratoire (ST-01 bis). Les seuls éléments du code sont les **types** de critère.
- **CA-3 (90 jours)** : simulation sur les résultats déjà reçus (≤ 90 jours, ≤ 10 000 résultats), sans créer de cas.

### Règles complémentaires vérifiables
5. Définition : code `[a-z0-9][a-z0-9-]{0,39}` unique dans le tenant, libellé fr-CA (1 à 120 caractères), programme = valeur en
   vigueur du catalogue désigné (400 `programmeId`).
6. Critères : 1 à 10, tous requis (ET) ; types `ORGANISME` (1 à 50 organismes), `SPECIMEN` (1 à 50 types), `DELAI_ADMISSION`
   (0 à 8 760 heures) ; type inconnu → 400 `surveillance.critere.type-inconnu` (CA-4) ; valeur hors catalogue désigné → 400.
7. Une définition a au plus un brouillon ; publier exige une date d'effet postérieure à celle de la dernière version publiée ; une
   version publiée est immuable.
8. Version applicable à un résultat : la version publiée de date d'effet la plus récente ≤ date du prélèvement (CA-2).
9. Chaque évaluation est tracée (version, résultat, critères satisfaits) ; un résultat satisfaisant crée **au plus un** cas
   candidat par définition (une correction est réévaluée sans doublon) ; le cas porte patient, installation du séjour, résultat,
   version ; il n'est jamais confirmé (ST-02).

### Critères ajoutés
| ID | Critère |
|---|---|
| CA-5 | **Étant donné** une définition publiée « SARM en hémoculture après 48 h », **lorsqu'un** ORU d'hémoculture à SARM prélevée 72 h après l'admission est reçu, **alors** un cas candidat est créé avec la version appliquée ; prélevée à 24 h, aucun cas. |
| CA-6 | **Étant donné** un utilisateur limité à une installation, **lorsqu'il** liste les cas candidats, **alors** seuls ceux de son installation apparaissent. |

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 objet | Applicable | Tenant du jeton, RLS forcée, portée par installation sur les cas | CA-6, CA-T |
| API3 propriétés | Applicable | DTO explicites ; critères désérialisés vers des types fermés (aucun code ni expression arbitraire) | CA-4 |
| API4 ressources | Applicable | ≤ 200 définitions, ≤ 10 critères, ≤ 50 valeurs par critère, simulation ≤ 90 jours et ≤ 10 000 résultats, cas paginés | Tests de valeurs, contrôleur |
| API5 fonction | Applicable | `surveillance.lire`, `surveillance.administrer`, `surveillance.approuver` ; auto-approbation refusée | CA-1 |
| Injection | Applicable | Critères en JSON typé, jamais interprétés comme du code ; requêtes dérivées Spring Data | CA-4 |

## Plan de tests
| Critère | Unitaire | Intégration (PostgreSQL réel) | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-2, CA-4, règles 5–8 | `DefinitionDomaineTest`, `CriteresTest`, `CommandesDefinitionTest` | `DefinitionControllerTest` | `st03-surveillance.spec.ts` (`donnees/st03-surveillance.json`) | `plans/st03.jmx` : ORU évalués (`donnees/st03-resultats.csv`) |
| CA-5, règle 9 | `EvaluerResultatTest`, `CriteresTest` | `SurveillanceIntegrationTest` (ORU → cas candidat) | `st03-surveillance.spec.ts` | réception ORU avec évaluation |
| CA-3 | `SimulerVersionTest` | `DefinitionControllerTest` | — | simulation |
| CA-6, CA-T | contrat `SurveillanceRepositoryContrat` (doublure **et** PostgreSQL) | `DefinitionControllerTest` (portée, second tenant) | — | — |

Écran : `PageSurveillance` (`/administration/surveillance`) — désignation du catalogue des programmes, définitions, versions,
approbation, simulation (modales `<dialog>`) ; maquette [UI-37](../../07_maquettes_UI/svg/UI-37_definitions_de_surveillance.svg).
