# ST-07 — Déclarer à SI-SPIN et échanger via ESV2

| Épopée | Modules | Exigences |
|---|---|---|
| Interopérabilité | `integration`, `surveillance` | EF-010, EF-011 |

## Récit
En tant que responsable PCI, je veux transmettre les données requises vers SI-SPIN et échanger via ESV2 afin de réduire les doubles saisies.

## Règles métier vérifiables
1. Une transmission est écrite dans la **boîte d'envoi** dans la même transaction que la décision qui la déclenche, puis distribuée au moins une fois.
2. Le format est produit par un adaptateur ; aucun appel externe depuis un écran.
3. Une transmission refusée passe en reprise contrôlée ; elle n'est jamais perdue.
4. Seules les données exigées par le programme sont transmises (minimisation).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un cas confirmé d'un programme déclarable, **lorsque** la décision est enregistrée, **alors** une transmission en attente est créée dans la même transaction. |
| CA-2 | **Étant donné** SI-SPIN indisponible, **lorsque** la distribution est tentée, **alors** la transmission reste en attente avec un prochain essai planifié. |
| CA-3 | **Étant donné** un accusé d'erreur, **lorsque** il est reçu, **alors** la transmission passe en exception visible dans UI-10. |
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
| Verdict | **Bloquée (Q-07)** |
| Constats | Contrat SI-SPIN et standards ESV2 inconnus ; seule la boîte d'envoi générique est réalisable. |
| Tests E2E (données JSON) | Transmission visible en attente puis traitée (`e2e/donnees/st07-transmissions.json`). |
| Tests de performance (JMeter, données CSV) | Débit de distribution de la boîte d'envoi (T1). |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).
