# ST-02 — Valider les cas candidats

| Épopée | Modules | Exigences |
|---|---|---|
| Surveillance | `surveillance` | EF-001, EF-002, EF-014, EF-018 |

## Récit
En tant que conseillère PCI, je veux consulter les cas candidats générés à partir des résultats et événements afin de les confirmer ou de les exclure.

## Règles métier vérifiables
1. Un candidat n'est jamais confirmé automatiquement (décision humaine obligatoire).
2. Les décisions possibles, leurs motifs et les transitions d'état viennent du **workflow configuré** du tenant.
3. La décision enregistre auteur, horodatage, motif et version de définition appliquée.
4. Une conseillère ne voit que les cas des installations de sa portée.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un cas candidat dans une installation de ma portée, **lorsque** je le confirme avec un motif, **alors** son état devient l'état cible configuré et une `DECISION_CAS` est enregistrée. |
| CA-2 | **Étant donné** un cas candidat, **lorsque** je tente une transition non prévue par le workflow, **alors** la réponse est 422 `surveillance.cas.transition-interdite`. |
| CA-3 | **Étant donné** un cas d'une installation hors de ma portée, **lorsque** je le consulte, **alors** la réponse est 404. |
| CA-4 | **Étant donné** un cas déjà décidé par une autre personne entre-temps, **lorsque** j'envoie ma décision, **alors** la réponse est 409 (verrou optimiste). |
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
| Verdict | **Prête après ST-03 et MT-06** |
| Constats | Les candidats viennent de ST-03 : traiter ST-03 avant. Workflow d'amorçage minimal si MT-06 n'est pas livré. |
| Tests E2E (données JSON) | Confirmer un cas candidat avec motif (`e2e/donnees/st02-cas.json`). |
| Tests de performance (JMeter, données CSV) | Liste paginée des cas (L2), décision (E1). |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).

## Validation au regard du besoin du client (11 novembre 2026)

Écarts relevés et corrections retenues : [planificateur §3](../02_planificateur.md#3-validation-des-analyses-restantes-au-regard-du-besoin-du-client-11-novembre-2026). Ils sont intégrés à cette fiche au moment de son traitement.
