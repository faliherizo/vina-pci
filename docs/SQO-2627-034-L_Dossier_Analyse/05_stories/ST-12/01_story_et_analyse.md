# ST-12 — Suivre les incidents et les niveaux de service

| Épopée | Modules | Exigences |
|---|---|---|
| Exploitation | hors plateforme (outil de billetterie du fournisseur) + observabilité | ENF-008, ENF-009, ENF-028 |

## Récit
En tant que gestionnaire de service, je veux suivre les incidents et les niveaux de service afin de maintenir le service.

## Règles métier vérifiables
1. Chaque demande est classée P1 à P4 et horodatée ; les échéances sont calculées selon le calendrier contractuel.
2. Un événement de sécurité suit la procédure du Contrat 10.15.04 (signalement immédiat, six rubriques, rapport post-événement).
3. La disponibilité et les temps de réponse sont mesurés par tenant (SLI) et comparés aux SLO.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un incident P1 ouvert à 9 h un mardi, **lorsque** il est enregistré, **alors** l'échéance de prise en charge est 13 h et celle de résolution le mercredi 9 h. |
| CA-2 | **Étant donné** un événement de sécurité, **lorsque** il est détecté, **alors** l'organisme est avisé immédiatement avec les six rubriques disponibles. |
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
| Verdict | **Hors logiciel (en partie)** |
| Constats | Billetterie fournisseur ; part logicielle = SLI par tenant et PERF-01. |
| Tests E2E (données JSON) | — |
| Tests de performance (JMeter, données CSV) | Couvert par PERF-01. |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).
