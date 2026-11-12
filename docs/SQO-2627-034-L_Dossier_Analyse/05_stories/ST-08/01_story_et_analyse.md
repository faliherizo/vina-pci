# ST-08 — Consulter les indicateurs et exporter

| Épopée | Modules | Exigences |
|---|---|---|
| Analytique | `analytique` | EF-007, EF-008, EF-009 |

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
| Verdict | **Prête après ST-02, ST-04** |
| Constats | Bibliothèque d'export Word/PowerPoint : ADR à rédiger. Définitions officielles des taux à obtenir. |
| Tests E2E (données JSON) | Indicateur affiché avec sa définition, export dé-identifié (`e2e/donnees/st08-indicateurs.json`). |
| Tests de performance (JMeter, données CSV) | Calcul d'indicateur (T1), export (T1). |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).

## Validation au regard du besoin du client (11 novembre 2026)

Écarts relevés et corrections retenues : [planificateur §3](../02_planificateur.md#3-validation-des-analyses-restantes-au-regard-du-besoin-du-client-11-novembre-2026). Ils sont intégrés à cette fiche au moment de son traitement.
