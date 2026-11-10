# ST-11 — Former les pilotes et les utilisateurs

| Épopée | Modules | Exigences |
|---|---|---|
| Formation | aucun module logiciel ; tenant de formation | ENF-015, DV-p.13 |

## Récit
En tant que pilote, je veux former les utilisateurs et accéder aux guides afin de favoriser l'autonomie.

## Règles métier vérifiables
1. Formation des pilotes ≥ 2 jours pour ≥ 2 pilotes ; ~20 utilisateurs ; en français, sur le quart de jour.
2. Les exercices se font dans un **tenant de formation** (données fictives, même version), jamais en production.
3. L'aide contextuelle de l'interface est traduite comme le reste (clés i18n).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** le plan de formation, **lorsque** il est soumis, **alors** il est approuvé par les personnes mandatées avant la première session. |
| CA-2 | **Étant donné** le tenant de formation, **lorsque** un exercice crée des cas, **alors** aucune donnée n'apparaît dans le tenant de production. |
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
| Verdict | **Hors logiciel** |
| Constats | Seul le tenant de formation (MT-01) est logiciel. |
| Tests E2E (données JSON) | — |
| Tests de performance (JMeter, données CSV) | — |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).
