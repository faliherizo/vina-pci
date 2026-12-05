# ST-38 b — Vue consolidée d'un dossier survivant : données des dossiers absorbés, avec leur dossier d'origine

| Épopée | Modules | Exigences |
|---|---|---|
| Intégration ADT et identité du patient | `patient` (port publié `EquivalencesPatients`, réunion des dossiers), `parcours`, `precaution`, `alerte` (portages), `exposition`, `mortalite`, `surveillance` (cas), `laboratoire` (résultats), client (fiche patient) | EF-020, EF-024 ; addenda 03, réponse 76 (notre Q-33) |

## Récit
En tant que conseillère PCI, je veux voir, depuis la fiche du dossier qui a survécu à une fusion, les séjours, précautions,
portages, expositions, cas, résultats et décès des dossiers qu'il a absorbés, chacun marqué de son dossier d'origine, afin de suivre
une seule personne sans ouvrir chaque ancien dossier.

## Validation au regard du besoin
- **Réponse 76 (addenda 03)** : « consolider le patient » par le NAM et les dossiers, « recevoir et gérer les fusions ». ST-38 a
  applique la fusion `A40` sans rien déplacer ([ADR 0041](../../../adr/0041-fusion-de-dossiers-sans-deplacement.md)) : les données
  antérieures restent sur le dossier absorbé. Sans vue consolidée, la fiche du survivant **sous-déclare** le passé du patient : un
  portage de BMR porté par l'ancien dossier n'y figure pas, alors que c'est précisément ce que la conseillère doit voir à
  l'admission. ST-38 b comble ce manque.
- La consolidation reste **réversible** : elle est calculée à la lecture à partir des fusions actives ; une défusion (ST-38 a, R-7)
  la défait d'elle-même, sans écriture dans aucun module.
- **Le dossier d'origine reste visible** : une donnée d'un dossier absorbé n'est jamais présentée comme si elle avait été saisie
  sur le survivant (traçabilité, preuve).

## Conception
Décision structurante : [ADR 0047](../../../adr/0047-vue-consolidee-par-port-d-equivalences.md).

- **Port publié `patient.application.port.EquivalencesPatients`** : `dossiersReunis(locataire, patient)` rend, en UUID textuels, le
  dossier demandé **en tête** puis chaque dossier qu'il a absorbé par une fusion **active**, chaînage compris (parcours en largeur,
  plus ancienne génération d'abord). Types neutres seulement (règle 5).
- **Domaine `patient`** : service `ReunionDossiers` (pur, sur le port `FusionRepository#absorbesActifs`) ; borne de 64 générations,
  comme `ResolutionSurvivant` : une chaîne plus longue ne peut venir que d'une donnée corrompue et interrompt la lecture.
- **Application `patient`** : requête `ListerDossiersReunisRequete` et son gestionnaire ; l'adaptateur publié
  `EquivalencesPatientsAdaptateur` y délègue, comme `FusionsPatientsAdaptateur` pour la fusion.
- **Chaque module consommateur** reçoit le port dans le gestionnaire de sa lecture « par patient » ; son port de lecture prend la
  **liste des dossiers** (`List<PatientRef>`) au lieu d'un seul dossier, et sa requête devient `patient_id IN (…)` (Spring Data,
  dérivée ou JPQL : portable, ADR 0039, aucun SQL natif nouveau). La pagination reste côté serveur sur l'ensemble consolidé.
- **Chaque vue porte son dossier d'origine** (`patientId`) : ajouté à `SejourVue`, `PortageVue` et aux réponses `SejourReponse`,
  `PrecautionReponse`, `PortageReponse`, `ExpositionReponse`, `ResultatReponse` (déjà présent dans `DecesReponse`, `CasReponse`).
  Ajout de champ seulement : aucun client existant n'est rompu.
- **Aucune route nouvelle**, aucune table, aucun changeset : la consolidation passe par les routes existantes de la fiche.
- Options écartées (détail dans l'ADR) : (a) déplacer les données à la fusion — irréversible en pratique, contraire à l'ADR 0041 ;
  (b) consolider dans le client (une requête par dossier et par section) — pagination fausse, N×7 requêtes, et chaque module devrait
  exposer les dossiers réunis à l'écran ; (c) vue SQL transversale lisant les tables des autres modules — viole l'isolation (règle 5)
  et la portabilité ; (d) inclure aussi, depuis un dossier absorbé, les données du survivant — la fiche d'un dossier absorbé doit
  renvoyer au survivant (ST-38 a, R-6), pas devenir une seconde vue consolidée.

## Règles vérifiables
| ID | Règle | Test |
|---|---|---|
| R-1 | Les dossiers réunis d'un dossier sont lui-même, en tête, puis chaque dossier qu'il a absorbé par une fusion active, chaînage compris ; une fusion défaite n'en réunit plus ; un dossier absorbé ne réunit que ses propres absorbés (jamais son survivant) ; une chaîne de plus de 64 générations interrompt la lecture. | `ReunionDossiersTest` (domaine, 7 cas) ; `FusionRepositoryContrat.doitListerLesAbsorbesActifsDesSurvivantsDonnes`, `doitTaireLesAbsorbesDUnAutreTenant`, `doitRendreAucunAbsorbeSansSurvivantDemande` (doublure **et** JPA) |
| R-2 | Le port publié rend des UUID textuels ; un dossier inconnu ou d'un autre tenant ne réunit que lui-même (la lecture du module répond ensuite 404). | `EquivalencesPatientsContrat` (doublure `EquivalencesPatientsFixes` **et** `EquivalencesPatientsAdaptateurTest` sur PostgreSQL) ; `VueConsolideeFusionTest.doitRefuserLaVueConsolideeDUnAutreTenant` |
| R-3 | Séjours : la fiche du survivant liste aussi ceux des dossiers absorbés, chacun avec son `patientId` ; la portée de l'utilisateur (MT-07) s'applique à tous. | `CommandesParcoursTest.doitListerLesSejoursDesDossiersReunisAvecLeurDossierDOrigine` ; `SejourLectureAdaptateurTest.doitListerLesSejoursDeTousLesDossiersDonnesDansLeurTenantSeulement` (PostgreSQL) |
| R-4 | Précautions : idem, paginées côté serveur sur l'ensemble, portée appliquée. | `CommandesPrecautionTest.doitListerLesPrecautionsDesDossiersReunis` ; `PrecautionRepositoryContrat.doitListerLesPrecautionsDeTousLesDossiersDonnes` |
| R-5 | Portages : idem. | `CommandesAlerteTest.doitTransmettreLaPorteeEtLesDossiersReunisALaLecture`, `doitRefuserLesPortagesDUnPatientInconnuDuTenant` ; `AlerteAdaptateursTest.doitListerLesPortagesDeTousLesDossiersDonnes` ; `VueConsolideeFusionTest.doitReunirSurLaFicheDuSurvivantLesDonneesDuDossierAbsorbe` |
| R-6 | Expositions : idem (nom du chirurgien résolu comme ST-37). | `CommandesExpositionTest.doitListerLesExpositionsDesDossiersReunis` ; `ExpositionRepositoryContrat.doitListerLesExpositionsDeTousLesDossiersDonnes` |
| R-7 | Décès : le décès actif du survivant prime ; sinon celui du premier dossier réuni qui en a un, avec son `patientId`. | `CommandesMortaliteTest.doitMontrerLeDecesDUnDossierAbsorbe`, `doitPreferLeDecesDuSurvivant` ; `DecesContrat.doitRendreLeDecesDuPremierDossierQuiEnAUn` |
| R-8 | Cas : le registre filtré par patient inclut les cas des dossiers réunis. | `EvaluerResultatTest.doitTransmettreLaPorteeEtLesDossiersReunisALaLecture` ; `SurveillanceAdaptateursTest.doitFiltrerLeRegistreParLesDossiersReunis` |
| R-9 | Résultats de laboratoire (API) : idem. | `CommandesLaboratoireTest.doitListerLesResultatsDesDossiersReunis` ; `LaboratoireRepositoryContrat.doitListerLesResultatsDeTousLesDossiersDonnes` |
| R-10 | Un dossier absorbé consulté directement garde le bandeau « Dossier fusionné dans … » (ST-38 a) et ne montre que ses données (et celles de ses propres absorbés). | `VueConsolideeFusionTest.doitNeMontrerQueSesDonneesSurLaFicheDuDossierAbsorbe` ; `PageFichePatientFusions.test.tsx` (inchangé) |
| R-11 | Défusion : les données de l'ancien absorbé quittent la fiche du survivant dès la défusion. | `VueConsolideeFusionTest.doitRetirerLesDonneesDuDossierDefusionne` |
| R-12 | Interface : chaque donnée d'un dossier absorbé porte la **mention textuelle** « Dossier d'origine : … (dossier absorbé) » et un lien vers ce dossier ; elle est en **lecture seule** dans la vue consolidée (lever, corriger, retirer se font depuis la fiche du dossier d'origine) ; fr-CA / en-CA ; WCAG 2.2 AA. | `dossierOrigine.test.ts` ; tests « vue consolidée » des sections (`SectionParcours`, `PagePrecautionsPatient`, `PagePortagesPatient`, `PageExpositionsPatient`, `PageDecesPatient`, `PageCasPatient`) ; E2E `st38b-vue-consolidee.spec.ts` |

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** le dossier H-200 absorbé par H-100 et une précaution déclarée sur H-200 avant la fusion, **lorsque** j'ouvre la fiche de H-100, **alors** la précaution est listée avec la mention « Dossier d'origine » et un lien vers H-200. |
| CA-2 | **Étant donné** la même fusion, **lorsque** j'ouvre la fiche de H-200, **alors** je vois le bandeau « Dossier fusionné dans … » et seulement ses propres données. |
| CA-3 | **Étant donné** la fusion défaite par le pilote, **lorsque** j'ouvre la fiche de H-100, **alors** la précaution de H-200 n'y figure plus. |
| CA-T | Les fusions et les données d'un autre tenant ne sont jamais lues (ports filtrés par tenant, RLS forcée) ; patient d'un autre tenant : 404. |

## Interface
Maquette **UI-89** (`07_maquettes_UI/svg/UI-89_vue_consolidee_fusion.svg`). Aucune section nouvelle : chaque section de la fiche
(parcours, précautions, portages, expositions, décès, cas) affiche, sur une donnée venue d'un dossier absorbé, la mention
« Dossier d'origine : <référence courte> (dossier absorbé) » suivie du lien « Ouvrir le dossier d'origine ». La référence courte
est le début de l'identifiant technique du dossier (jamais une valeur d'identifiant du patient). Les actions de modification de ces
lignes ne sont pas proposées : elles relèvent de la fiche du dossier d'origine.

## Sécurité (OWASP API 2023)
| Risque | Traitement |
|---|---|
| API1 (BOLA) | Tenant du jeton ; fusions lues par un port filtré par tenant (RLS forcée, `PorteeLocataire`) ; chaque module filtre aussi par tenant ; patient d'un autre tenant → 404 (inchangé). |
| API3 (propriétés) | Seul ajout : `patientId` (UUID technique) sur chaque élément ; aucune valeur d'identifiant ni nom. |
| API4 (ressources) | Chaînage borné (64 générations) ; listes toujours paginées ou bornées (`ReferentielBorne`). |
| API5 (fonctions) | Aucune route nouvelle ; permissions des lectures inchangées. |
| Injection | Requêtes Spring Data dérivées ou JPQL paramétrées (`IN (:patients)`). |

## Hors périmètre
- **Événements** (`evenement`, formulaires saisis) : la section reste celle du dossier consulté ; même patron à appliquer (port
  `EvenementLecture#duPatient` par liste de dossiers).
- **Contacts** (`/patients/{id}/contacts`, ST-15), **dossiers de déclaration** (transmission), **éclosions**, **mortalité
  (rapport)** et **indicateurs agrégés** : ils comptent toujours chaque dossier séparément sur la période antérieure à la fusion
  (conséquence déjà notée par l'ADR 0041).
- **Écritures** sur une donnée d'un dossier absorbé depuis la fiche du survivant (lever une précaution, corriger un cas, retirer un
  décès) : elles restent faites depuis la fiche du dossier d'origine.
- **Défusion** : inchangée (ST-38 a) ; elle défait la consolidation d'elle-même, rien d'autre n'est ajouté.
- **Résultats de laboratoire à l'écran** : aucune section de la fiche ne les affiche ; la consolidation est livrée dans l'API
  (`GET /api/v1/patients/{id}/resultats`).
- `A47`, `A37` (Q-07 / Q-32).

## Résultats (4 décembre 2026)
- **Serveur (tests ciblés)** : modules touchés + `ArchitectureTest`, `ResidenceTest`, `ConventionsTestsTest`, `MessagesPariteTest`,
  `ContratApiDocumentationTest`, `PortabiliteSgbdTest` — verts ; Checkstyle à 0 ; JaCoCo : chaque classe de production touchée à
  100 % des lignes.
- **Client** : 1 173 tests verts (173 fichiers), ESLint et `tsc` à 0, portes de couverture par fichier respectées (agrégé 99,96 %
  lignes, 98,85 % branches) ; axe-core à 0 dans chaque section en vue consolidée.
- **E2E** : `st38b-vue-consolidee.spec.ts` (A01 × 2 puis A40 par l'API d'intégration) et `ecrans.spec.ts` (fiche patient), aux
  4 largeurs : 20 / 20 verts sur une pile et une base dédiées ; suite complète, PIT,
  Stryker et JMeter non exécutés (cadence nuit / fin de semaine).

## Statut
Livrée le 4 décembre 2026.
