# ST-10 — Migrer les données historiques

| Épopée | Modules | Exigences |
|---|---|---|
| Migration | `integration` (lots de migration) | EF-013, C-04 |

## Récit
En tant que pilote, je veux migrer les données historiques pertinentes afin de préserver la continuité du suivi.

## Règles métier vérifiables
1. Chaque lot de migration cible un tenant explicite ; il passe par les mêmes validations et correspondances que les flux courants.
2. Rapport de réconciliation par lot : volumes source, chargés, rejetés, échantillons contrôlés.
3. Rejouable sans doublon (idempotence par identifiant source).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un lot de 2 ans de Clinibase CI chargé en test, **lorsque** la réconciliation est produite, **alors** les écarts sont listés par cause et le taux de rejet est mesuré. |
| CA-2 | **Étant donné** le même lot rejoué, **lorsque** il est chargé, **alors** aucun doublon n'est créé. |
| CA-3 | **Étant donné** un enregistrement sans installation connue, **lorsque** il est chargé, **alors** il est rejeté avec sa cause, rien n'est attribué par défaut. |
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
| Verdict | **Bloquée (Q-05)** |
| Constats | Extractions et volumes inconnus ; réutilise le pipeline de ST-01. |
| Tests E2E (données JSON) | Rapport de réconciliation d'un lot (`e2e/donnees/st10-lots.json`). |
| Tests de performance (JMeter, données CSV) | Chargement d'un lot (T1). |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).
