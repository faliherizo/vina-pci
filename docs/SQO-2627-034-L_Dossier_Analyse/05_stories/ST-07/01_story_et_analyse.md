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

# ST-07 b — Canal SI-SPIN : format provisoire et accusés (version de base, 18 novembre 2026)

## Validation au regard du besoin
- EF-010 et EF-011 exigent la transmission vers SI-SPIN et l'échange via ESV2. **Q-07 reste sans réponse** (contrat d'interface,
  standards ESV2, authentification). Décision de l'éditeur (18 novembre 2026) : livrer une **version de base** fondée sur des
  hypothèses consignées, à remplacer par le contrat officiel sans toucher à la boîte d'envoi ([ADR 0022](../../../adr/0022-canal-si-spin-provisoire.md)).
- Hypothèses : SI-SPIN reçoit un document JSON par transmission sur une adresse HTTPS unique (configurée par l'exploitation) ; il rend
  un **accusé synchrone** dans la réponse ; l'authentification est un jeton porteur fourni par l'exploitation (secret hors du dépôt).

## Règles vérifiables
1. Sans adresse configurée (`pci.transmission.si-spin.adresse`), le canal reste **non configuré** : comportement de ST-07 a inchangé.
2. **Format provisoire** `pci-si-spin/0` : identifiants internes du cas, du programme, de l'installation et de l'état, date de début,
   moment de la décision ; aucun nom ni identifiant de patient (minimisation, règle 4). Clé d'idempotence = cas et moment de la décision.
3. **Accusés** : réponse 2xx `{"statut": "ACCEPTE"}` → acceptée ; `{"statut": "REFUSE", "motif": …}` ou réponse 4xx → **exception**
   motivée visible dans la file (CA-3) ; 5xx, délai dépassé ou réseau indisponible → **indisponible**, reprise espacée (CA-2).
4. Aucun contenu de transmission ni jeton dans un journal.

## Critères d'acceptation (ST-07 b)
| ID | Critère |
|---|---|
| CA-3 | **Étant donné** un accusé de refus, **alors** la transmission passe en exception avec le motif rendu par SI-SPIN. |
| CA-5 | **Étant donné** un accusé d'acceptation, **alors** la transmission est acceptée et ne sera plus envoyée. |
| CA-6 | **Étant donné** SI-SPIN en erreur serveur ou hors délai, **alors** la transmission reste en attente avec un prochain essai. |
| CA-7 | **Étant donné** aucune adresse configurée, **alors** la transmission reste en attente sans tentative comptée (ST-07 a, CA-2 bis). |

## Tests
Unitaires de l'adaptateur contre un serveur HTTP local (accepté, refusé, 422, 503, délai, réponse illisible, sans adresse),
distribution existante (issues du canal), E2E inchangé (destination non configurée dans la pile conteneurisée).

## Bilan ST-07 b (18 novembre 2026, version de base)
- `CanalSiSpinAdaptateur` : document `pci-si-spin/0` (identifiants internes et dates), en-têtes `Idempotency-Key` et jeton porteur ;
  accusé 2xx `ACCEPTE` → acceptée, `REFUSE` ou 4xx → exception motivée (motif tronqué à 200 caractères), 5xx, délai, réseau, réponse
  illisible → indisponible (reprise de ST-07 a). Sans adresse : non configurée, comme avant.
- `ProprietesSiSpin` (`PCI_SI_SPIN_ADRESSE`, `PCI_SI_SPIN_JETON`, `PCI_SI_SPIN_DELAI`) : HTTPS exigé hors poste local, jeton masqué.
- Tests contre un SI-SPIN simulé (12 cas, dont délai dépassé, serveur arrêté et interruption). E2E inchangé : la pile conteneurisée n'a
  pas d'adresse SI-SPIN (transmission en attente, ST-07 a).
- Portes (18 novembre 2026) : backend `verify` vert (2 404 tests, couverture globale, par classe et 100 % domaine tenues, OpenAPI
  régénéré) ; frontend `verifier` vert (682 tests, 100 % des lignes, seuils par fichier tenus) ; **suite E2E complète sur base neuve :
  516/516** aux 4 largeurs (premier passage 512/516 : un sélecteur ambigu du scénario MT-10 c, corrigé et rejoué 8/8).
- Non exécutés (cadence) : PIT/Stryker, tirs JMeter.
- Reste à faire avec Q-07 : contrat officiel, codes des catalogues (MT-04), accusés asynchrones ESV2 (nouvel ADR).

## Addenda 01 (19 novembre 2026)
- **A-10** : ESV2 impose **HL7** (version et transport à préciser, Q-51). Le document JSON provisoire de ST-07 b est remplacé par un
  **message HL7 v2 provisoire** (ST-07 c, ADR 0022 révisé).
- **A-15** : SI-SPIN requiert **date de naissance, numéro de dossier et sexe** du patient. La minimisation (règle 4) se lit désormais :
  la transmission porte ces trois données, et elles seules ; elles sont lues au moment de l'envoi, jamais copiées dans la boîte d'envoi.

# ST-07 c — SI-SPIN en HL7 v2 provisoire avec les données démographiques exigées (addenda 01)

## Règles vérifiables
1. Le message transmis est un **HL7 v2 provisoire** (`MSH`, `PID` avec numéro de dossier en PID-3, date de naissance en PID-7, sexe en
   PID-8 — code de la valeur du catalogue —, `OBR`/`OBX` du cas : programme, installation, date de début, état), version et type de
   message configurables en attendant Q-51.
2. Les données du patient sont **lues au moment de l'envoi** par le port publié du module patient ; elles ne sont jamais stockées dans la
   boîte d'envoi ni journalisées. Patient sans numéro de dossier ou sans sexe : exception motivée (`transmission.donnees-patient-incompletes`).
3. Accusé lu dans `MSA` : `AA` → acceptée ; `AE`/`AR` → exception avec `MSA-3` ; illisible ou erreur serveur → indisponible.

## Critères d'acceptation (ST-07 c)
| ID | Critère |
|---|---|
| CA-8 | **Étant donné** un cas déclarable d'une patiente connue, **alors** le message porte son dossier, sa date de naissance et son sexe. |
| CA-9 | **Étant donné** une patiente sans sexe connu, **alors** la transmission passe en exception, motif stable, sans appel à SI-SPIN. |
| CA-10 | **Étant donné** un accusé `AE`, **alors** la transmission est en exception avec le texte de l'accusé. |

## Version de base de ST-07 c (20 novembre 2026) — conception et hypothèses
- **Référence du patient** : l'événement `CasDecide` et la charge de la boîte d'envoi portent l'**identifiant interne** du patient
  (UUID opaque, nouvelle colonne `patient_id`) ; aucune donnée démographique n'y est copiée (règle 2). Une transmission antérieure,
  sans patient, passe en exception `transmission.donnees-patient-incompletes`.
- **Port publié** `patient.application.port.DonneesDeclarationPatient.donnees(locataire, patient, installation)` →
  `DonneesDeclarationVue` (numéro de dossier, date de naissance, code du sexe), lu au moment de l'envoi, déchiffré en mémoire.
- **Numéro de dossier (H-7)** : l'identifiant du patient rattaché à l'installation du cas (type de portée installation), le plus ancien
  s'il y en a plusieurs ; cas sans installation : pas de dossier, donc exception. À confirmer avec Q-51 / Q-07.
- **Sexe** : code de la valeur du catalogue désigné `patient.sexe` (ST-13 bis) ; sans sexe connu : exception (CA-9).
- **Message** (`HL7 v2.5` provisoire, `ORU^R01` configurable) : `MSH`, `PID` (PID-3 dossier^^^installation^MR, PID-7 AAAAMMJJ, PID-8
  sexe), `OBR` (identifiant du cas), `OBX` 1 à 4 (programme, installation, date de début, état — identifiants internes en attendant
  les codes des catalogues, MT-04). Transport HTTPS inchangé (`Content-Type: x-application/hl7-v2+er7`).
- **Accusé** : `MSA-1` `AA` (ou `CA`) → acceptée ; `AE`/`AR` (ou `CE`/`CR`) → exception avec `MSA-3` (200 caractères au plus) ;
  5xx, réponse sans `MSA` ou illisible → indisponible.
- **Journal de consultation** : la divulgation des trois données à SI-SPIN est consignée (motif `transmission.si-spin`) avant l'envoi,
  comme un démasquage (ADR 0006).

## Bilan ST-07 c (20 novembre 2026, version de base)
- `surveillance` : `CasDecide` porte l'identifiant interne du patient. `transmission` : charge avec patient (JSON relu sans patient pour
  les transmissions antérieures), distribution qui vérifie la destination, lit les données du patient (`DonneesDeclarationPatient`),
  met en exception `transmission.donnees-patient-incompletes` sans appel (CA-9), annonce la divulgation puis envoie ; canal HL7 v2
  (MSH, PID-3/7/8, OBR, OBX 1 à 4) et accusé `MSA` (CA-8, CA-10). `patient` : port publié et adaptateur (dossier de l'installation
  déchiffré, code du sexe du catalogue désigné). `audit` : nature `TRANSMISSION_EXTERNE` et écouteur synchrone.
- Écarts assumés : dossier = identifiant rattaché à l'installation du cas (H-7, à confirmer) ; OBX en identifiants internes en attendant
  les codes des catalogues (MT-04) ; transport HTTPS (MLLP possible par un second adaptateur, Q-51) ; E2E inchangé (la pile
  conteneurisée n'a pas d'adresse SI-SPIN : transmissions en attente, sans lecture ni divulgation).

| Porte (ST-07 c) | Résultat |
|---|---|
| Backend `verify` | **Vert** : 2 690 tests, 0 échec ; couverture agrégée, par classe et 100 % domaine tenues |
| Frontend | libellé de nature ajouté (fr-CA, en-CA) ; tests i18n et audit verts (24) |
| E2E `st07a-transmissions` (1280 px, pile reconstruite) | 1/1 |
| Suite E2E complète, PIT, Stryker | **Non exécutés** (cadence) |
