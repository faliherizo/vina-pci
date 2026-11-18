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

---

## Découpage (12 novembre 2026)
- **ST-07 a — boîte d'envoi des transmissions** (réalisable sans Q-07) : règles 1, 3 et 4, CA-1, CA-2, CA-T.
- **ST-07 b — format SI-SPIN / ESV2 et accusés** (CA-3, règle 2 côté format) : **bloquée par Q-07** (contrat d'interface, standards).

# ST-07 a — Boîte d'envoi des transmissions

## Règles vérifiables
1. **Déclencheur configurable** (aucune référence figée) : le tenant désigne l'**état de décision** déclencheur (valeur du catalogue des
   états de son workflow) et les **programmes déclarables** (valeurs du catalogue des programmes). Sans désignation, rien n'est préparé.
2. **Préparation** dans la transaction de la décision (événement `CasDecide` publié par `surveillance`) : une transmission « en attente »
   vers la destination `SI_SPIN`, avec une charge **minimisée** (cas, programme, installation, date de début, état, moment de la
   décision : identifiants internes et dates, aucun nom ni identifiant de patient).
3. **Distribution planifiée**, tenant par tenant, au moins une fois : destination indisponible → reprise espacée (2ⁿ minutes, au plus
   24 h) ; destination **non configurée** (cas actuel, Q-07) → la transmission reste en attente, revue chaque heure, sans compter de
   tentative ; refus explicite → « exception » motivée, visible. Une transmission n'est jamais perdue.
4. Permission `transmission.administrer` (désignation, file des transmissions paginée) ; désignation journalisée (MT-05).

## Critères d'acceptation (ST-07 a)
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un programme déclarable et l'état déclencheur, **lorsque** un cas de ce programme est décidé dans cet état, **alors** une transmission en attente est créée dans la même transaction. |
| CA-2 | **Étant donné** la destination indisponible, **alors** la transmission reste en attente avec un prochain essai planifié plus tard. |
| CA-2 bis | **Étant donné** la destination non configurée, **alors** la transmission reste en attente sans perdre de tentative. |
| CA-4 | **Étant donné** un autre programme ou un autre état, **alors** aucune transmission n'est créée. |
| CA-T | La file et la désignation d'un tenant sont invisibles d'un autre. |

Écran : `/administration/transmissions` (désignation, file des transmissions), UI-52.

## Bilan ST-07 a (12 novembre 2026)
- `surveillance` publie `CasDecide` (types neutres) dans la transaction de la décision ; module `transmission` : désignation du
  déclencheur (état + programmes, identifiants validés, au plus 100 programmes, journalisée MT-05), préparation de la charge minimisée,
  distribution planifiée tenant par tenant (`pci.transmission`, `FOR UPDATE SKIP LOCKED`, échec d'un tenant isolé et journalisé),
  canal `SI_SPIN` déclaré **non configuré** (Q-07) : la transmission reste en attente, revue chaque heure, sans tentative comptée ;
  reprise 2ⁿ minutes bornée à 24 h ; refus → exception motivée ; UI-52 (`/administration/transmissions`, groupe Interopérabilité).
- Les valeurs désignables sont lues par le client sur `GET /api/v1/surveillance/parametres` : la page demande donc aussi
  `surveillance.lire` (rôle d'administration de démonstration : les deux).
- Corrections en chemin : l'E2E a révélé que la passerelle lisait les valeurs à la racine de la réponse au lieu de `valeurs` ;
  assertion E2E rendue indépendante des largeurs exécutées en parallèle (recherche par cas, non par total).
- Portes : backend `verify` vert (2 177 tests, portes JaCoCo par classe) ; frontend `verifier` vert (610 tests, 100 % des lignes) ;
  E2E `st07a-transmissions` et `ecrans` verts aux 4 largeurs (120/120, base neuve).
- Non exécutés (cadence) : PIT/Stryker, tir JMeter `plans/st07a.jmx` (`donnees/st07a-designations.csv`), suite E2E complète.
- Reste bloqué : ST-07 b (format SI-SPIN / ESV2, accusés) — Q-07.
- Correctif du 13 novembre 2026 (suite E2E complète) : la désignation affichait les états et programmes par leur seul libellé ; deux
  programmes homonymes du catalogue devenaient indiscernables. Ils s'affichent désormais « code — libellé », comme ailleurs.
