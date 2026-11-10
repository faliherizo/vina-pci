# ST-04 — Suivre transferts et isolements

| Épopée | Modules | Exigences |
|---|---|---|
| Parcours patient | `parcours`, `precaution` | EF-004, EF-006, EF-018, EF-020 |

## Récit
En tant que conseillère PCI, je veux visualiser les séjours, transferts et isolements régionaux d'un patient afin d'assurer la continuité du suivi.

## Règles métier vérifiables
1. Les mouvements sont des événements horodatés ; la localisation courante est **calculée**, jamais écrasée.
2. Une précaution porte un type, un motif et (à la levée) un motif de levée issus des catalogues du tenant.
3. Début ≤ fin ; une précaution levée ne peut être modifiée que par une transition configurée.
4. La chronologie régionale agrège toutes les installations du tenant visibles selon la portée de l'utilisateur.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un patient transféré de l'Hôpital de Hull vers l'Hôpital de Gatineau, **lorsque** j'ouvre sa chronologie, **alors** les deux séjours et le mouvement apparaissent dans l'ordre, avec leur provenance. |
| CA-2 | **Étant donné** une précaution active, **lorsque** je la lève sans motif de levée, **alors** la réponse est 400 avec l'erreur de champ `motifLevee`. |
| CA-3 | **Étant donné** un mouvement ADT corrigé (A13), **lorsque** il est traité, **alors** l'ancien mouvement reste dans l'historique, marqué remplacé. |
| CA-4 | **Étant donné** un utilisateur limité à une installation, **lorsque** il consulte la chronologie, **alors** seuls les éléments de son installation sont visibles. |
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
| Verdict | **Prête après MT-03, MT-04, ST-01** |
| Constats | Unités et types de précaution configurés requis. |
| Tests E2E (données JSON) | Chronologie d'un patient transféré (`e2e/donnees/st04-parcours.json`). |
| Tests de performance (JMeter, données CSV) | Chronologie par curseur (L2). |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).
