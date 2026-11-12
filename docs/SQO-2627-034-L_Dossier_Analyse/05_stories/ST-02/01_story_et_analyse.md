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
| Verdict | **Prête après ST-03 et MT-06** — révisé le 11 novembre 2026 : prête après ST-03, workflow minimal livré ici |
| Constats | Les candidats viennent de ST-03 : traiter ST-03 avant. Workflow d'amorçage minimal si MT-06 n'est pas livré. |
| Tests E2E (données JSON) | Confirmer un cas candidat avec motif (`e2e/donnees/st02-cas.json`). |
| Tests de performance (JMeter, données CSV) | Liste paginée des cas (L2), décision (E1). |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).

## Validation au regard du besoin du client (11 novembre 2026)

Écarts relevés et corrections retenues : [planificateur §3](../02_planificateur.md#3-validation-des-analyses-restantes-au-regard-du-besoin-du-client-11-novembre-2026),
intégrés ci-dessous.

## Validation détaillée (11 novembre 2026)

Dépendances livrées : ST-03 (cas candidats, version appliquée), MT-04 (catalogues désignés), MT-07 (portée par installation),
patients (`RepertoirePatients.existe`), installations (`RepertoireInstallations`). MT-06 n'est pas livré. Constats tranchés avant
le code :

- **EF-014 « création, modification et validation »** : la fiche ne couvrait que la validation. Un cas peut aussi être **déclaré
  manuellement** (programme, patient, installation, date de début) et modifié tant qu'aucune décision n'est prise. C'est aussi la
  voie des programmes sans critère de laboratoire (**EF-002** : gastroentérite, influenza clinique, surveillance syndromique).
- **Workflow minimal configurable** (règle 2, sans attendre MT-06) : le tenant **désigne** son catalogue des états et son catalogue
  des motifs de décision, choisit l'**état initial** et énumère les **transitions** autorisées (état de départ → état d'arrivée).
  Aucun état n'est nommé dans le code (ADR 0005) : « confirmé », « exclu », « à revoir » sont des valeurs du tenant. MT-06 généralisera
  ce workflow aux autres objets.
- **État d'un cas** : tant qu'aucune décision n'est prise, le cas est dans l'état initial du workflow en vigueur ; chaque décision
  fixe l'état d'arrivée. Un cas créé avant la configuration du workflow est donc décidable dès qu'elle existe.
- **Date de début** (préparation de ST-06 et ST-08) : date du prélèvement pour un cas détecté, date saisie pour un cas déclaré.
- **Programme du cas** : celui de la définition pour un cas détecté, celui saisi pour un cas déclaré ; il est porté par le cas.
- **Verrou optimiste (CA-4)** : chaque cas porte un numéro de version renvoyé au client ; toute décision ou modification le
  rappelle. La mise à jour verrouille la ligne (`SELECT … FOR UPDATE`) puis compare le numéro : deux décisions concurrentes ne
  peuvent pas réussir toutes les deux.
- **Traçabilité (EF-018, règle 3)** : chaque décision est une ligne en ajout seul (état de départ, état d'arrivée, motif, auteur,
  horodatage, version de définition appliquée pour un cas détecté) ; le détail d'un cas restitue cet historique.
- Permissions distinctes : `surveillance.declarer` (déclarer, modifier) et `surveillance.valider` (décider), en plus de
  `surveillance.lire` et `surveillance.administrer` (workflow).

### Règles complémentaires vérifiables
5. Une décision exige un workflow configuré (sinon 422 `surveillance.cas.workflow-absent`), un état d'arrivée (400 `etatId`) et un
   motif en vigueur du catalogue désigné (400 `motifId`, `surveillance.cas.motif-requis` ou `surveillance.cas.motif-inconnu`).
6. Le workflow exige un catalogue des états et un catalogue des motifs du tenant (400 `catalogueEtatsId`, `catalogueMotifsId`), un
   état initial en vigueur de ce catalogue (400 `etatInitialId`), et des transitions entre deux états différents en vigueur du même
   catalogue, au plus 100 (400 `transitions`).
7. Une déclaration exige un patient du tenant (404), un programme en vigueur du catalogue des programmes (400 `programmeId`), une
   installation active dans la portée de déclaration (400 `installationId`) et une date de début non future (400 `debut`).
8. Seul un cas **déclaré** et **sans décision** est modifiable (sinon 422 `surveillance.cas.non-modifiable`) ; mêmes contrôles
   qu'à la déclaration.
9. Un cas sans installation (prélèvement hors séjour) n'est visible, décidable et consultable que d'une portée sur tout le tenant.

### Critères ajoutés
| ID | Critère |
|---|---|
| CA-5 | **Étant donné** un patient de ma portée, **lorsque** je déclare un cas de gastroentérite avec sa date de début, **alors** il apparaît au registre dans l'état initial, d'origine « déclaration ». |
| CA-6 | **Étant donné** un cas déclaré sans décision, **lorsque** je corrige son installation, **alors** la modification est enregistrée ; **une fois décidé**, la modification donne 422 `surveillance.cas.non-modifiable`. |
| CA-7 | **Étant donné** un administrateur, **lorsqu'il** désigne états et motifs, choisit l'état initial et les transitions, **alors** seules ces transitions sont proposées à la décision ; un état d'un autre catalogue donne 400. |
| CA-8 | **Étant donné** un cas décidé deux fois, **lorsque** j'en ouvre le détail, **alors** les deux décisions apparaissent dans l'ordre, avec auteur, motif, états et version de définition. |

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 objet | Applicable | Tenant du jeton, RLS forcée, autre tenant → 404 ; portée par installation en lecture, déclaration et décision | CA-3, CA-T |
| API3 propriétés | Applicable | DTO explicites ; ni `locataireId`, ni état, ni auteur acceptés du client (auteur = sujet du jeton) | Tests de contrôleur |
| API4 ressources | Applicable | Cas paginés ≤ 100 ; décisions d'un cas ≤ 200 ; transitions ≤ 100 | Contrôleurs, domaine |
| API5 fonction | Applicable | `surveillance.lire`, `surveillance.declarer`, `surveillance.valider`, `surveillance.administrer` ; refus par défaut | Contrôleurs (403) |
| API6 flux sensibles | Applicable | Verrou optimiste : aucune décision ne s'applique sur un état périmé | CA-4 |
| Renseignements de santé | Applicable | Aucun identifiant patient en URL autre que l'UUID interne ; aucun journal de contenu | Revue, tests |

## Plan de tests
| Critère | Unitaire | Intégration (PostgreSQL réel) | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-2, CA-4, CA-8, règles 1, 3, 5 | `CasDomaineTest`, `CommandesCasTest`, `PageRegistreCas.test.tsx`, `SurveillanceGatewayHttp.test.ts` | `CasControllerTest` (décision, 409, 422, historique) | `st02-cas.spec.ts` (`donnees/st02-cas.json`) | `plans/st02.jmx` : registre paginé, décision (`donnees/st02-cas.csv`) |
| CA-3, règle 9 | `CommandesCasTest` (portée) | `CasControllerTest` (portée limitée → 404) | — | — |
| CA-5, CA-6, règles 7, 8 | `CasDomaineTest`, `CommandesCasTest`, `PageCasPatient.test.tsx` | `CasControllerTest` | `st02-cas.spec.ts` (fiche patient) | déclaration |
| CA-7, règle 6 | `WorkflowTest`, `CommandesCasTest`, `PageSurveillance.test.tsx` | `CasControllerTest` | `st02-cas.spec.ts`, `ecrans.spec.ts` | — |
| CA-T | contrat `SurveillanceRepositoryContrat` (doublure **et** PostgreSQL) | `CasControllerTest` (second tenant : 404) | — | — |

Écrans : registre des cas `PageRegistreCas` (`/surveillance/cas`, décision et historique en modale `<dialog>`) ; section « Cas de
surveillance » de la fiche patient (déclaration et modification en modale) ; modale « Workflow des cas » de la page Surveillance.
Maquette [UI-38](../../07_maquettes_UI/svg/UI-38_registre_des_cas.svg), entrées dans `e2e/donnees/ecrans.json`.
