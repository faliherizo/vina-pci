# ST-03 — Appliquer des définitions de surveillance versionnées

| Épopée | Modules | Exigences |
|---|---|---|
| Surveillance | `surveillance`, `referentiel` | EF-002, EF-003, EF-016, EF-019 |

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
