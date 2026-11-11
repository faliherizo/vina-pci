# ST-04 — Suivre transferts et isolements

| Épopée | Modules | Exigences |
|---|---|---|
| Parcours patient | `parcours`, `precaution`, `integration` (A12, A13) | EF-004, EF-006, EF-018, EF-020 |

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

## Validation détaillée (11 novembre 2026)

Dépendances livrées : MT-03 (installations, unités), MT-04 (catalogues désignés), MT-07 (portée par installation,
`PorteeUtilisateur`), ST-01 (séjours, mouvements, réception ADT). Constats tranchés avant le code :

- **CA-3 et l'événement A13** : en HL7 v2, A13 est l'**annulation d'une sortie** (A12 : annulation d'un transfert). « Marqué
  remplacé » s'implante ainsi : la sortie devient un **mouvement** de nature `SORTIE` ; une annulation **marque** le mouvement
  visé (`annuleLe`) sans le supprimer, et la localisation courante comme la sortie sont **calculées** sur les mouvements non annulés
  (règle 1). A12 suit la même règle pour le dernier transfert : c'est le même mécanisme, et une erreur de transfert fausse les
  expositions (ST-03). Les séjours clos avant ce changement reçoivent leur mouvement `SORTIE` par migration.
- **Règle 3, « transition configurée »** : les workflows configurables relèvent de MT-06. D'ici là, **aucune** transition n'est
  configurée : une précaution levée est définitive (422 `precaution.deja-levee`).
- **Provenance (CA-1)** : installation et numéro de visite du séjour (la trace du message ADT reste dans `integration`).
- **Rien de figé** (ADR 0005) : le tenant **désigne** ses catalogues des types de précaution, des motifs et des motifs de levée
  (paramètres du module `precaution`, comme MT-04 et ST-01 bis). Type, motif et motif de levée doivent être des valeurs **en
  vigueur** du catalogue désigné.
- **Précaution rattachée à une installation** (obligatoire) : c'est ce qui permet la portée (CA-4) ; le séjour du MCD est
  facultatif et reporté (une précaution suit le patient dans l'installation, ST-05 en tirera les alertes).
- **Chronologie** : la fiche patient compose deux lectures déjà filtrées par la portée — les **séjours** (référentiel borné
  ≤ 200 par patient, livré en ST-01) et les **précautions** (paginées côté serveur, ≤ 100). Le curseur prévu par la séquence
  initiale n'apporte rien à ces volumes ; la séquence est mise à jour.
- Persistance du nouveau module `precaution` : Spring Data JPA / Hibernate (ADR 0009).

### Règles complémentaires vérifiables
5. Annuler un transfert exige que le dernier mouvement non annulé du séjour soit un transfert ; annuler une sortie exige un séjour
   clos ; sinon exception `parcours.annulation-impossible` (message ADT en exception). Un séjour rouvert reçoit à nouveau des
   transferts et une sortie.
6. Une précaution exige un patient du tenant (404 sinon), une installation active du tenant **dans la portée** de l'utilisateur
   (400 `installationId`), un type et un motif en vigueur (400 `typeId`, `motifId`), un début ; la levée exige une fin ≥ début
   (400 `fin`) et un motif de levée en vigueur (400 `motifLevee`).
7. Catalogue non désigné : aucune valeur n'est proposée et toute déclaration est refusée sur le champ concerné.

### Critères ajoutés
| ID | Critère |
|---|---|
| CA-5 | **Étant donné** un transfert reçu par erreur, **lorsqu'un** A12 est reçu, **alors** le transfert reste dans l'historique, marqué annulé, et la localisation courante redevient l'unité précédente. |
| CA-6 | **Étant donné** une précaution levée, **lorsqu'on** la lève à nouveau, **alors** la réponse est 422 `precaution.deja-levee`. |
| CA-7 | **Étant donné** un administrateur, **lorsqu'il** désigne les trois catalogues dans l'écran Précautions, **alors** la fiche patient propose leurs valeurs en vigueur ; le catalogue d'un autre tenant donne 400. |

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 objet | Applicable | Tenant du jeton, RLS forcée, autre tenant → 404 ; portée par installation (lecture et écriture) | CA-4, CA-T |
| API3 propriétés | Applicable | DTO explicites ; aucun `locataireId` accepté | Tests de contrôleur |
| API4 ressources | Applicable | Précautions paginées ≤ 100, séjours ≤ 200, catalogues ≤ 200 | Contrôleurs |
| API5 fonction | Applicable | `precaution.lire`, `precaution.gerer`, `precaution.administrer`, `parcours.lire` ; refus par défaut | Contrôleurs (403) |
| Renseignements de santé | Applicable | Aucun identifiant patient en URL autre que l'UUID interne ; aucun journal de contenu | Revue, tests |

## Plan de tests
| Critère | Unitaire | Intégration (PostgreSQL réel) | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-4 | `ParcoursDomaineTest`, `CommandesParcoursTest` (portée), `SectionParcours.test.tsx`, `ParcoursGatewayHttp.test.ts` | `IntegrationControllerTest` (séjours de deux installations, portée limitée) | `st04-parcours.spec.ts` (`donnees/st04-parcours.json`) | `plans/st04.jmx` : séjours et précautions d'un patient |
| CA-3, CA-5, règle 5 | `ParcoursDomaineTest`, `CommandesParcoursTest`, `RecevoirMessageTest` (A12, A13) | `IntegrationControllerTest`, `SejourRepositoryAdaptateurTest` (annulations persistées, migration) | `st04-parcours.spec.ts` | — |
| CA-2, CA-6, règles 6–7 | `PrecautionDomaineTest`, `CommandesPrecautionTest`, `PagePrecautionsPatient.test.tsx`, `PrecautionGatewayHttp.test.ts`, `mappeurPrecaution.test.ts` | `PrecautionControllerTest` | `st04-parcours.spec.ts` (modales) | déclaration, levée (`donnees/st04-precautions.csv`) |
| CA-7 | `CommandesPrecautionTest`, `PagePrecautions.test.tsx` | `PrecautionControllerTest` | `st04-parcours.spec.ts`, `ecrans.spec.ts` | `GET /precaution/parametres` |
| CA-T | contrats `SejourRepositoryContrat`, `PrecautionRepositoryContrat` (doublure **et** PostgreSQL) | `PrecautionControllerTest` (second tenant : liste vide, levée 404) | — | — |

Écrans : section « Parcours et précautions » de la fiche patient (modales `<dialog>` de déclaration et de levée) ; page
`PagePrecautions` (`/administration/precautions`, désignation des catalogues). Maquettes
[UI-36](../../07_maquettes_UI/svg/UI-36_parcours_et_precautions.svg), entrée dans `e2e/donnees/ecrans.json`.

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).
