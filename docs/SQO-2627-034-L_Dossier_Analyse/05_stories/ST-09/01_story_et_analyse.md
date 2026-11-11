# ST-09 — Gérer utilisateurs, rôles et portées

| Épopée | Modules | Exigences |
|---|---|---|
| Sécurité | `identite`, `commun` | EF-014, EF-017, ENF-003, ENF-021 |

## Récit
En tant que pilote, je veux gérer les utilisateurs, rôles et périmètres afin de protéger les renseignements de santé.

## Règles métier vérifiables
1. Les **permissions** sont définies par le logiciel ; les **rôles** sont des ensembles de permissions créés par le tenant.
2. Une attribution de rôle porte une portée : tout le tenant ou une installation.
3. Le tenant vient du jeton ; l'appartenance de l'utilisateur au tenant est vérifiée côté serveur.
4. Toute modification d'accès est journalisée ; une révocation prend effet à la requête suivante.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un rôle « Conseillère PCI » sans `patient.identifiant.demasquer`, **lorsque** un utilisateur de ce rôle demande un démasquage, **alors** la réponse est 403. |
| CA-2 | **Étant donné** une attribution limitée à l'Hôpital de Hull, **lorsque** l'utilisateur liste les cas, **alors** seuls ceux de Hull sont retournés. |
| CA-3 | **Étant donné** un jeton du tenant A, **lorsque** il appelle une route avec l'identifiant d'une ressource de B, **alors** la réponse est 404. |
| CA-4 | **Étant donné** un administrateur d'accès, **lorsque** il révoque une attribution, **alors** la requête suivante de l'utilisateur est refusée. |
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
| Verdict | **Fusionnée avec MT-07** — fiche de référence : [MT-07](../MT-07/01_story_et_analyse.md) (CA-2 corrigé, amorçage ajouté) |
| Constats | Même périmètre que MT-07. |
| Tests E2E (données JSON) | Attribution d'un rôle limité à une installation (`e2e/donnees/mt07-acces.json`). |
| Tests de performance (JMeter, données CSV) | Résolution des droits par requête (L1). |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).
