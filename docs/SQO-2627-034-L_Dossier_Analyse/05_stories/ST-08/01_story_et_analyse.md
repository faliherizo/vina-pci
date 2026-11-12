# ST-08 — Consulter les indicateurs et exporter

| Épopée | Modules | Exigences |
|---|---|---|
| Analytique | `analytique` (nouveau), `surveillance`, `exposition`, `patient`, `audit` | EF-007, EF-008, EF-009, EF-022, ENF-022 |

## Récit
En tant que gestionnaire PCI, je veux consulter des indicateurs et exporter les rapports afin de piloter les programmes.

## Règles métier vérifiables
1. Un indicateur affiche sa définition, sa version, sa période, son périmètre et son dénominateur.
2. Les exports appliquent la portée et le masquage de l'utilisateur ; un export nominatif exige une permission et un motif, et est journalisé.
3. Les formats Microsoft (xlsx, docx, pptx) et CSV sont des stratégies d'export du code.
4. Les calculs lourds sont lus depuis des projections, jamais depuis les agrégats.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** une période et une installation, **lorsque** je consulte le taux de DACD, **alors** la valeur, le numérateur, le dénominateur et la définition appliquée sont affichés. |
| CA-2 | **Étant donné** un utilisateur sans permission d'export nominatif, **lorsque** il exporte, **alors** l'export est dé-identifié. |
| CA-3 | **Étant donné** un export nominatif, **lorsque** il est produit, **alors** une entrée `EXPORT_NOMINATIF` est écrite au journal de consultation. |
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
| Verdict | **Prête après ST-02, ST-04** — révisé le 12 novembre 2026 : prête (ST-03 bis livre les dénominateurs) |
| Constats | Bibliothèque d'export Word/PowerPoint : ADR à rédiger. Définitions officielles des taux à obtenir. |
| Tests E2E (données JSON) | Indicateur affiché avec sa définition, export dé-identifié (`e2e/donnees/st08-indicateurs.json`). |
| Tests de performance (JMeter, données CSV) | Calcul d'indicateur (T1), export (T1). |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).

## Validation au regard du besoin du client (11 novembre 2026)

Écarts relevés et corrections retenues : [planificateur §3](../02_planificateur.md#3-validation-des-analyses-restantes-au-regard-du-besoin-du-client-11-novembre-2026),
intégrés ci-dessous.

## Validation détaillée (12 novembre 2026)

Dépendances livrées : ST-02 (cas et états du workflow), ST-03 (programmes), ST-03 bis (dénominateurs), MT-07 (portée),
ST-13 (journal de consultation). Constats tranchés avant le code :

- **Module** `analytique` (Spring Data JPA pour ses indicateurs, ADR 0009) ; il ne lit jamais les tables des autres modules : cas
  par le port publié `StatistiquesCas` de `surveillance` (agrégats SQL), dénominateurs par `RepertoireDenominateurs` d'`exposition`,
  identités par `IdentitesPatients` de `patient`. Règle 4 : les calculs sont des agrégats en base (projections de lecture),
  jamais un chargement d'agrégats.
- **Formules (Q-01, INSPQ non fournies)** : un indicateur est une **donnée du tenant** : code, libellés, programme (catalogue des
  programmes), états retenus au numérateur (catalogue des états du workflow ; aucun : tous les cas), dénominateur (patients-jours
  ou un type d'exposition, ST-03 bis), multiplicateur (1 à 100 000). Toute révision de la formule incrémente sa **version**
  (règle 1). Numérateur : cas du programme dont la date de début tombe dans la période, dans l'installation, aux états retenus
  (un cas sans décision est dans l'état initial du workflow).
- **CA-1** : le résultat affiche valeur, numérateur, dénominateur, multiplicateur, période, installation, définition et version ;
  un dénominateur nul rend la valeur « non calculable » plutôt qu'une division par zéro.
- **EF-008 / EF-007 (planificateur §3)** : **courbe épidémique** d'un programme (cas par jour ou par semaine de début, jours sans
  cas compris) et **ventilation par installation** de la portée.
- **Exports (règles 2 et 3, EF-009)** : formats `CSV`, `XLSX`, `DOCX`, `PPTX` = stratégies du code (Apache POI, ADR). Un résultat
  d'indicateur est agrégé (aucun renseignement personnel). La **liste des cas** est **dé-identifiée** par défaut (pseudonyme propre
  à chaque export, CA-2) ; l'export **nominatif** (nom, prénom, date de naissance) exige `analytique.exporter-nominatif` et un
  motif, et écrit une entrée `EXPORT_NOMINATIF` par patient exporté au journal de consultation **avant** de rendre le fichier
  (CA-3) ; au plus 1 000 cas par export.
- **Portée** : toute lecture est limitée aux installations où l'utilisateur détient `analytique.lire` ; installation hors portée :
  404 ; les cas hors séjour ne sont visibles qu'avec une portée sur tout le tenant.

### Règles complémentaires vérifiables
5. Un indicateur exige un code unique (409), un libellé français, un programme et des états en vigueur des catalogues désignés par
   la surveillance, un type d'exposition en vigueur s'il est le dénominateur, un multiplicateur de 1 à 100 000 (400 par champ).
6. Une période compte au plus 366 jours ; la courbe par jour au plus 366 points, par semaine au plus 53.

### Critères ajoutés
| ID | Critère |
|---|---|
| CA-4 | **Étant donné** des cas de gastroentérite les 2 et 4 mars à Hull, **lorsque** je consulte la courbe de mars par jour, **alors** elle compte 1 cas le 2, 0 le 3 et 1 le 4, et la ventilation attribue 2 cas à Hull. |
| CA-5 | **Étant donné** un indicateur révisé, **lorsque** je le calcule, **alors** la version 2 est affichée. |

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 objet | Applicable | Tenant du jeton, RLS ; portée par installation (calcul, courbe, ventilation, exports) | Contrôleurs |
| API3 propriétés | Applicable | DTO explicites ; le pseudonyme ne laisse pas déduire l'identifiant | CA-2 |
| API4 ressources | Applicable | Période ≤ 366 jours ; ≤ 1 000 cas par export ; ≤ 200 indicateurs | Contrôleurs |
| API5 fonction | Applicable | `analytique.lire`, `analytique.administrer`, `analytique.exporter-nominatif` ; refus par défaut | Contrôleurs (403) |
| Renseignements de santé | Applicable | Dé-identification par défaut ; nominatif = permission + motif + journal avant divulgation ; aucun contenu exporté journalisé | CA-2, CA-3 |

## Plan de tests
| Critère | Unitaire | Intégration (PostgreSQL réel) | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-5, règle 5 | `AnalytiqueDomaineTest` (taux, version), `IndicateursAnalytiqueTest`, `PageIndicateurs.test.tsx`, `PageRapports.test.tsx` | `AnalytiqueControllerTest`, `IndicateurRepositoryAdaptateurTest`, `ExpositionAdaptateursTest` (dénominateurs publiés) | `st08-indicateurs.spec.ts` (`donnees/st08-indicateurs.json`) | `plans/st08.jmx` : taux (`donnees/st08-periodes.csv`) |
| CA-4, règle 6 | `AnalytiqueDomaineTest` (courbe), `ExportsAnalytiqueTest` | `StatistiquesCasAdaptateurTest`, `AnalytiqueControllerTest` | `st08-indicateurs.spec.ts` | courbe hebdomadaire |
| CA-2, CA-3, règles 2 et 3 | `ExportsAdaptateursTest` (quatre formats, injection de formule CSV, échec d'écriture), `ExportsAnalytiqueTest`, `PageExports.test.tsx` | `AnalytiqueControllerTest` (journal `EXPORT_NOMINATIF` relu en base), `IdentitesPatientsAdaptateurTest` | `st08-indicateurs.spec.ts` (fichier dé-identifié relu, motif exigé) | export CSV, export XLSX |
| CA-T | contrat `IndicateurRepositoryContrat` (doublure **et** PostgreSQL) | `AnalytiqueControllerTest` | — | — |

Écrans : `PageRapports` (`/analytique/rapports` : taux avec définition, version, périmètre et période ; exports du résultat ;
courbe et ventilation), `PageExports` (`/analytique/exports` : liste des cas), `PageIndicateurs` (`/administration/indicateurs` :
création, révision). Maquette [UI-42](../../07_maquettes_UI/svg/UI-42_indicateurs_et_exports.svg) (UI-11, UI-12 intégrées ;
UI-02, UI-05 complétées).

## Livraison (12 novembre 2026)

| Contrôle | Résultat |
|---|---|
| Backend `./mvnw verify` | **BUILD SUCCESS** : 1 729 tests ; couverture 99,99 % des lignes, 98,64 % des branches ; aucune ligne non couverte dans `analytique` ; Checkstyle, ArchUnit, portes JaCoCo par classe |
| Client `npm run verifier` | 483 tests ; 100 % des lignes, 99,55 % des branches ; ESLint (frontières, nommage, AAA) à 0 |
| E2E `st08-indicateurs` + `ecrans` (4 largeurs) | 100 / 100 |
| OpenAPI | `docs/api/openapi.json` régénéré ; huit opérations engagées dans [sli-slo-sla](../../../performance/sli-slo-sla.md) |
| Non exécutés (cadence des tests lourds) | suite E2E complète, mutation (PIT, Stryker), tir JMeter `st08` : fin de semaine ou nuit |

Décisions de réalisation : le paramètre de chemin des opérations est `{id}` ; l'installation d'un résultat est exigée par champ
(`analytique.installation.requise`) ; un export nominatif demandé sans la permission est remis **dé-identifié** (CA-2), jamais
refusé ; les dénominateurs passent au port publié `RepertoireDenominateurs` par la vue `PeriodeDenominateurVue`.
