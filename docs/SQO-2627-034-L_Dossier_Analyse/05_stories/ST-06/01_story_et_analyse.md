# ST-06 — Gérer une éclosion

| Épopée | Modules | Exigences |
|---|---|---|
| Éclosions | `eclosion` | EF-005, EF-021 |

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
| Verdict | **Prête après ST-02** |
| Constats | Seuils d'investigation configurables (MT-05). |
| Tests E2E (données JSON) | Rattacher un cas à une éclosion (`e2e/donnees/st06-eclosions.json`). |
| Tests de performance (JMeter, données CSV) | Registre des éclosions (L2). |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).

## Validation au regard du besoin du client (11 novembre 2026)

Écarts relevés et corrections retenues : [planificateur §3](../02_planificateur.md#3-validation-des-analyses-restantes-au-regard-du-besoin-du-client-11-novembre-2026). Ils sont intégrés à cette fiche au moment de son traitement.
