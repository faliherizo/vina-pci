# ST-49 — Reprise des cas de surveillance du système maison par gabarit CSV ou description des colonnes

| Épopée | Modules | Exigences |
|---|---|---|
| Interopérabilité, migration | `integration` (reprise, mécanisme de ST-47 et ST-48), `surveillance` (port publié de reprise des cas), `patient`, `organisation`, `referentiel` et `parcours` (ports existants) | Réponse C-28 (addenda 02), B.7.18, B.7.11 ; Q-85, Q-104, Q-105 ; EF-002, EF-014 (cas), ST-08 (taux) ; [ADR 0050](../../../adr/0050-reprise-du-systeme-maison-par-gabarit.md), [ADR 0053](../../../adr/0053-origine-reprise-du-cas-de-surveillance.md) |

## Récit
En tant que pilote du système de prévention des infections, je veux charger dans la plateforme les cas de surveillance consignés
dans le système maison « Service de protection des infections », à partir du gabarit CSV publié avec la solution ou d'un fichier
dont je décris les colonnes, afin que les taux (ST-08) et l'historique du patient restent continus après la mise en service, sans
saisie manuelle, sans relancer le workflow des cas et sans transmettre de nouveau ces cas à SI-SPIN.

## Validation au regard du besoin
- **C-28 (addenda 02)** : le système maison est repris par un fichier CSV ; **Q-85** : ses colonnes ne sont pas connues. Même
  réponse que ST-47 et ST-48 (**Q-104**) : **gabarit publié** et **description des colonnes** saisie par le pilote.
- **B.7.18** : la reprise est relançable ; un même fichier rechargé ne crée aucun doublon.
- **B.7.11, Q-105** : profondeur de **2 ans**. Un cas n'a pas de fin : la profondeur porte sur sa **date de début**. Un cas débuté
  depuis moins de 2 ans est repris ; un cas plus ancien est compté hors profondeur. Les taux des deux dernières années sont
  donc continus.
- **Même mécanisme que ST-47 et ST-48** (ADR 0050) : `integration` lit, rapproche le patient et rend compte ; `surveillance`
  traduit les codes, applique ses invariants et décide du doublon, par un port publié. Une nature de plus (`NatureReprise.CAS`),
  sans nouvelle table d'intégration : la contrainte de `integration.reprise.nature` est élargie par un nouveau changeset
  (`reprise-003`).
- **Un cas repris est historique** ([ADR 0053](../../../adr/0053-origine-reprise-du-cas-de-surveillance.md)) :
  - il porte une **troisième origine**, `Reprise` (pilote et système source), à côté de la détection et de la déclaration ;
  - il prend **l'état traduit du système maison**, sans décision consignée ni événement `CasDecide`. Aucune transmission SI-SPIN
    n'est donc préparée (ST-21) ; la reprise ne publie aucun événement, d'aucune sorte ;
  - il n'est pas corrigeable (règle 8 de ST-02 : seul un cas déclaré sans décision l'est).
- Hypothèses retenues sans réponse :
  - Q-104 : les cas se chargent **après la reprise ADT** (ST-29) et les portages : le patient doit exister et le séjour en cours au
    début du cas sert à son rattachement (ST-16 b) et à son acquisition (ST-17) ;
  - Q-104 : l'installation est donnée **par son code** dans la plateforme (comme pour les précautions, ST-48) ;
  - l'**acquisition** n'est pas reprise : elle est calculée comme pour un cas déclaré (séjour en cours au début, seuil du tenant).
    Les taux nosocomiaux restent ainsi calculés selon une seule règle, avant et après la mise en service ;
  - les codes du **programme** et de l'**état** du système maison sont traduits par les **correspondances** (MT-04) dans le
    catalogue des programmes et dans le catalogue des états désignés par le tenant (ST-02, ST-03) ; aucune liste n'est figée.
  - questions posées au client sur ces hypothèses : **Q-111** (acquisition recalculée), **Q-112** (état final seul), **Q-113**
    (date de déclaration d'origine), **Q-114** (installations fermées), **Q-115** (cas sans état).
- **Hors de cette story** : éclosions (nature suivante, même patron) ; décisions intermédiaires du système maison (seul l'état
  final est repris).

## Ce que le domaine `surveillance` exige (lu dans le code)
| Donnée | Exigence du module | Colonne du gabarit |
|---|---|---|
| Patient | `PatientRef` (UUID) d'un patient du tenant (`ContexteCasGestionnaire#exigerPatient`) | `identifiant` (valeur de l'identifiant du type choisi, rapprochée par empreinte) |
| Installation | `InstallationRef` facultative dans `ConstatCas` ; à la déclaration : installation active de la portée | `installation` (code de l'installation, 30 caractères au plus) ; **ouverte à la date du début** |
| Programme | `ValeurRef` du catalogue des programmes désigné (`ParametresSurveillance#programmes`) | `programme` (code du système source) |
| État | `Suivi.etat` : valeur du catalogue des états désigné (`WorkflowCas#etats`) ; vide = état initial | `etat` (code du système source), **obligatoire** : un cas repris n'entre pas dans le workflow |
| Début | `LocalDate`, non future | `debut` (`yyyy-MM-dd` au gabarit) |
| Acquisition, séjour | Fixés à la création (`AcquisitionCasGestionnaire`, ADR 0025, ADR 0027) | — (calculés) |
| Origine | `OrigineCas` scellée : `Detection`, `Declaration`, **`Reprise`** (ADR 0053) | — (pilote et système source de la reprise) |

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Le pilote (`integration.migrer`) télécharge le **gabarit** des cas : en-tête `identifiant,installation,programme,etat,debut` et deux lignes **fictives**. | `RepriseCasControllerTest#doitPublierLeGabaritDesCas`, `RepriseCasDomaineTest#doitPublierUnGabaritFictifQueLaLectureAccepte`, `PageReprise.test.tsx` |
| CA-2 | Un fichier au gabarit, avec le type d'identifiant et le système source choisis, crée un cas par ligne valable, dans l'état traduit, rattaché au séjour en cours à son début ; il apparaît aux cas du patient avec l'origine « repris de <système> ». | `RepriseCasControllerTest#doitRapporterLaRepriseDesCasDuGabarit`, `#doitMontrerAuPatientLesCasReprisAvecLeurOrigine`, `ReprendreCasTest`, `ReprendreFichierCasTest`, `PageRegistreCas.test.tsx`, `mappeurSurveillance.test.ts`, E2E `st49-reprise-cas` |
| CA-3 | Une **description des colonnes** (séparateur, colonne de chaque donnée, format de date) remplace le gabarit, sans programmation. | `ReprendreFichierCasTest#doitLireUnFichierSelonLaDescriptionDuPilote`, `RepriseCasDomaineTest#doitLireUnFichierDecritAvecDesDatesEtHeures` |
| CA-4 | Les codes du programme et de l'état sont traduits par les **correspondances du référentiel** (MT-04) dans les catalogues désignés par le tenant ; l'installation est trouvée par son code ; un code sans correspondance ou une installation inconnue rejette la ligne. | `ReprendreCasTest`, `RepriseDeCasContrat` × 2 |
| CA-5 | Le **rapport** est celui de ST-47 : volumes et lignes rejetées par numéro et code stable, **jamais** la valeur d'un identifiant ; il porte la nature `CAS` et figure à l'historique. | `RepriseCasControllerTest#doitRapporterLesLignesRejeteesSansValeurDuFichier` |
| CA-6 | Relancer le même fichier ne crée **aucun doublon** : un cas du même patient, du même programme et du même début compte comme doublon, qu'il ait été repris, déclaré ou détecté. | `RepriseCasControllerTest#doitCompterLesDoublonsALaRelance`, `RepriseDeCasContrat#doitCompterCommeDoublonLeMemeCasRepris` × 2, `SurveillanceRepositoryContrat` (5 cas) × 2 |
| CA-7 | Un cas débuté depuis plus de 2 ans est **hors profondeur** : compté, non repris. | `RepriseCasDomaineTest#doitCompterHorsProfondeurUnCasDebuteAvantDeuxAns`, `ReprendreFichierCasTest#doitCompterChaqueIssueDuFichier` |
| CA-8 | **Aucun effet** : la reprise d'un cas ne consigne aucune décision, ne publie aucun événement (donc aucune transmission SI-SPIN, ST-21) et ne rend pas le cas corrigeable. | `RepriseDeCasAdaptateurTest#doitNePublierAucunEvenementNiPreparerDeTransmission`, `CasDomaineTest#doitReprendreUnCasDansSonEtatHistoriqueSansDecision`, `#doitRefuserLaCorrectionDUnCasRepris` |
| CA-9 | Isolation : le port publié exige que le patient appartienne au tenant de la reprise (`surveillance.patient.introuvable`, ligne rejetée) ; le patient d'un tenant A n'est jamais repris dans un tenant B, qui ne reçoit aucun cas ; installations et correspondances se cherchent dans le tenant ; sans `integration.migrer`, 403. | `RepriseDeCasContrat#doitRefuserDansUnTenantLePatientDUnAutreTenant` (doublure et PostgreSQL), `RepriseCasControllerTest#doitExigerLaPermissionDeMigrer` |
| CA-10 | Page `/administration/reprise` (UI-91) : troisième nature (cas) pour le gabarit et le chargement en modale `<dialog>` ; axe-core à 0 dans chaque état, 4 largeurs, cibles ≥ 44 px. | `PageReprise.test.tsx`, E2E `st49-reprise-cas` et `ecrans` |

## Règles vérifiables
| ID | Règle | Vérification |
|---|---|---|
| R-1 | Une ligne est rejetée pour le premier défaut trouvé, dans cet ordre : valeur obligatoire vide (`integration.reprise.valeur-manquante` ; toutes les données sont obligatoires), valeur trop longue (`integration.reprise.valeur-trop-longue`), date illisible (`integration.csv.date-illisible`). | `RepriseCasDomaineTest#doitRefuserUneLignePourSonPremierDefaut` |
| R-2 | Fichier vide, de plus de 5 000 lignes ou de 2 000 000 de caractères, ou dont une colonne désignée manque : refusé en entier (400), comme ST-47 (lecture commune `LectureReprise`). | `RepriseCasDomaineTest#doitRefuserUnFichierDeCasSansUneColonneDuGabarit`, `ReprisePortagesDomaineTest` |
| R-3 | Patient rapproché par le type d'identifiant **actif** choisi ; aucun → `integration.reprise.patient-introuvable`, plusieurs → `integration.reprise.patient-ambigu` (cadre commun). | `ReprendreFichierCasTest#doitRapporterChaqueLigneRejeteeParSonNumeroEtSonCodeSeulement` |
| R-4 | Installation trouvée par son code dans le tenant (`surveillance.reprise.installation-inconnue`) ; elle doit être **ouverte à la date du début** (`surveillance.reprise.installation-fermee`) ; une installation fermée depuis est admise (l'historique reste fidèle). | `ReprendreCasTest`, `RepriseDeCasContrat#doitReprendreUnCasDansUneInstallationFermeeDepuis` |
| R-5 | Programme et état résolus par `ValeursCatalogue.resoudre` dans les catalogues désignés : sinon `surveillance.reprise.programme-sans-correspondance`, `surveillance.reprise.etat-sans-correspondance` ; un catalogue non désigné ne résout rien. L'état n'a pas à être **en vigueur** aujourd'hui : un état retiré depuis reste l'état historique du cas (ADR 0053). | `ReprendreCasTest` |
| R-6 | Système source vide ou de plus de 30 caractères : `surveillance.reprise.systeme-source-invalide`, contrôlé par `surveillance` lui-même. Début futur : `surveillance.reprise.debut-futur`. Les erreurs de validation d'une ligne sont rendues ensemble ; le rapport garde le premier code. | `ReprendreCasTest` |
| R-7 | Ordre des contrôles du port : patient du tenant, puis validation (installation, correspondances, date), puis doublon. Doublon = un cas du patient, du même programme **traduit** et du même début existe déjà (repris, déclaré ou détecté) : rien n'est créé. Le contrôle est une lecture suivie d'une écriture, sans contrainte d'unicité (un cas détecté et un cas déclaré identiques peuvent coexister) : deux reprises concurrentes du même fichier pourraient créer un doublon, risque accepté (ADR 0053). | `RepriseDeCasContrat#doitCompterCommeDoublonLeMemeCasRepris`, `SurveillanceRepositoryContrat#doitReconnaitreUnCasDuMemePatientProgrammeEtDebut` (+ 4 cas négatifs) |
| R-8 | Chaque cas est créé dans sa propre transaction (`REQUIRES_NEW`, port `RepriseDeCas`) : une interruption laisse les cas déjà repris ; la relance les compte comme doublons. | `RepriseDeCasAdaptateurTest#doitConserverLeCasReprisQuandLaTransactionEnglobanteEchoue` (PostgreSQL) |
| R-9 | Le contenu du fichier n'est ni conservé ni journalisé ; `toString()` de la commande et des lignes lues masqué. | `ReprendreFichierCasTest#doitMasquerLeContenuDeLaCommande`, `RepriseCasDomaineTest#doitMasquerLIdentifiantDUnCasLu` |
| R-10 | Un cas repris porte l'origine `Reprise` (pilote, système source), son état historique et la version 0 ; il n'a aucune décision ; il n'est pas corrigeable ; une décision ultérieure d'une personne suit le workflow ordinaire (et publie alors `CasDecide`). | `CasDomaineTest`, `SurveillanceRepositoryContrat#doitRelireUnCasReprisAvecSonOrigine` × 2, `workflow.test.ts` (cas repris non corrigeable) |

## Conception
- **integration** (ADR 0050, complété) :
  - domaine : `ChampCasRepris` (5 données obligatoires), `DescriptionReprise.GABARIT_CAS`, `LectureCasRepris` (dates sans heure ;
    un format avec heure est admis, l'heure est ignorée), `LigneCasRepris` (scellée : lue, hors profondeur, refusée),
    `GabaritReprise.cas()` ; `NatureReprise.CAS` ;
  - application : `ReprendreFichierCasCommande` + `ReprendreFichierCasGestionnaire` sur le cadre commun `CadreRepriseGestionnaire` ;
  - API : `RepriseCasController` — `GET /reprises/cas/gabarit`, `POST /reprises/cas`.
- **surveillance** (ADR 0053) :
  - domaine : `OrigineCas.Reprise(pilote, systeme)`, fabrique `Cas.reprendre` recevant un `Cas.Historique(etat, origine)` (état historique, version 0) ;
    `CasRepository#existe(locataire, patient, programme, debut)` (doublon) ;
  - application : port publié `RepriseDeCas`, vues `CasReprisVue` et `IssueRepriseCasVue`, cas d'utilisation
    `ReprendreCasGestionnaire` (patient du tenant exigé d'abord, puis traduction, validation, doublon, acquisition et séjour comme une
    déclaration) ; `CasVue.Origine#reprisDe` ;
  - infrastructure : `RepriseDeCasAdaptateur` (`infrastructure/publication/adaptateur`, `REQUIRES_NEW`), colonne `repris_de` de
    `CasJpa`, changeset `surveillance:007-cas-repris` ;
  - API : `CasReponse#reprisDe` (ajout d'un champ facultatif ; opérations inchangées).
- **Client** : troisième nature de l'écran UI-91 par ses seules données (`NATURES_REPRISE`, `CHAMPS_REPRISE`, `GABARITS_REPRISE`,
  ressources HTTP) ; origine « Repris de <système> » au tableau des cas (`TableauCas`) ; cas repris non corrigeable (`workflow.ts#estModifiable`, inchangé : seule l'origine `declaration` se corrige ; test ajouté).

## Séquences
**Nominal — reprise des cas au gabarit.**
1. Le pilote télécharge le gabarit des cas (`GET /reprises/cas/gabarit`), le remplit, ouvre la modale « Reprendre des cas »,
   choisit le type d'identifiant et le système source, joint le fichier.
2. `POST /reprises/cas` → `ReprendreFichierCasGestionnaire` : provenance vérifiée (cadre commun), description résolue (gabarit des
   cas), `LectureCasRepris.lire` (lignes, profondeur au jour de l'horloge).
3. Pour chaque ligne lue : patient rapproché (`RepertoirePatients`) ; `RepriseDeCas.reprendre` (surveillance) : patient du tenant
   exigé, installation par son code, programme et état traduits par correspondance, date contrôlée, doublon recherché ; séjour en
   cours et acquisition calculés ; `Cas.reprendre` enregistré. Aucune décision, aucun événement.
4. Le rapport (nature `CAS`) est enregistré et rendu (201).

**Erreurs.**
| Cas | Où | Réponse |
|---|---|---|
| Type d'identifiant inconnu, système source invalide, description invalide | cadre commun, `DescriptionReprise`, mappeur | 400 |
| Fichier vide, trop volumineux, colonne absente | `LectureReprise` | 400 |
| Ligne fautive, patient introuvable ou ambigu, patient d'un autre tenant, installation inconnue ou fermée au début, code sans correspondance, date future | ligne | 201, ligne rejetée avec son code |
| Sans `integration.migrer` | `ReglesAccesIntegration` | 403 |

## MCD local
- `integration.reprise.nature` admet `PORTAGE`, `PRECAUTION` et `CAS` (changeset `pci:integration:reprise-003`, contrainte supprimée
  puis recréée, SQL portable — ADR 0039).
- `surveillance.cas` : colonne `repris_de VARCHAR(30)` (système source) ; un cas repris porte `declare_par` (le pilote) et
  `repris_de` ; `cas_origine_ck` recréée : un cas détecté n'a ni `declare_par` ni `repris_de` (changeset
  `pci:surveillance:007-cas-repris`). Le doublon se cherche par `(locataire_id, patient_id, programme_id, debut)` : la requête dérivée
  `existsByLocataireIdAndPatientIdAndProgrammeIdAndDebut` s'appuie sur l'index existant `cas_patient_ix (locataire_id, patient_id)`
  (changeset `surveillance:003-validation-des-cas`), puis filtre le programme et le début parmi les quelques cas du patient. Aucun index ni contrainte
  d'unicité n'est ajouté (voir R-7).

## Contrat d'API
| Opération | Permission | Réponses |
|---|---|---|
| `GET /api/v1/integration/reprises/cas/gabarit` | `integration.migrer` | 200 `text/csv` (pièce jointe `gabarit-reprise-cas.csv`) |
| `POST /api/v1/integration/reprises/cas` `{contenu, typeIdentifiant, systemeSource, description?}` | `integration.migrer` | 201 rapport (`nature` = `CAS`) · 400 · 403 |
| Cas (`GET /api/v1/surveillance/cas…`) | inchangée | champ facultatif `reprisDe` ajouté à `CasReponse` |

Détail : [`docs/api/openapi.json`](../../../api/openapi.json) ; SLO : [`sli-slo-sla.md`](../../../performance/sli-slo-sla.md).

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 Autorisation au niveau objet | Applicable | Le port publié ne fait pas confiance à l'UUID reçu : patient exigé dans le tenant (`RepertoirePatients#existe`) avant toute écriture ; installation, correspondances et doublon cherchés dans le tenant seulement (RLS, `PorteeLocataire`) | `RepriseDeCasContrat#doitRefuserDansUnTenantLePatientDUnAutreTenant` (deux tenants complets, doublure et PostgreSQL) |
| API2 Authentification | Applicable | Jeton de session ; tenant inscrit et actif (socle) | socle |
| API3 Propriétés | Applicable | DTO explicites ; rapport sans valeur du fichier ; `reprisDe` = nom du système source saisi par le pilote, sans renseignement personnel | `RepriseCasControllerTest#doitRapporterLesLignesRejeteesSansValeurDuFichier` |
| API4 Ressources | Applicable | Bornes communes de ST-47 (5 000 lignes, 2 000 000 de caractères, longueur par champ) | `RepriseCasDomaineTest` |
| API5 Autorisation par fonction | Applicable | 2 routes nouvelles sous `integration.migrer` ; `denyAll` par défaut ; le pilote crée des cas sans `surveillance.cas.declarer` (acte de reprise signé au rapport et sur le cas, ADR 0050, ADR 0053) | `RepriseCasControllerTest#doitExigerLaPermissionDeMigrer`, `pentest/donnees/matrice-acces.json` |
| API6 Flux sensibles | Applicable | Reprise bornée ; aucune transmission SI-SPIN ni notification déclenchée | CA-8 |
| API8 Configuration | Applicable | Erreurs RFC 9457 sans détail | socle |
| API9 Inventaire | Applicable | 2 opérations dans l'OpenAPI, la matrice du pentest et le tableau des SLO | `ContratApiDocumentationTest` |
| Données sensibles (A02, A09) | Applicable | Valeur d'identifiant seulement en paramètre du rapprochement ; `toString()` masqués | R-9 |
| Injection (A03) | Applicable | CSV lu par automate, JPQL dérivé paramétré, formats de date validés | `RepriseCasDomaineTest` |
| Injection de formules (CSV) | Applicable | Gabarit fixe et fictif | `RepriseCasControllerTest#doitPublierLeGabaritDesCas` |
| API7 SSRF, API10 API tierces | Non applicable | Aucun appel sortant | — |

## Plan de tests
- **Unitaires (domaine, 100 %)** : `RepriseCasDomaineTest` (champs, gabarit, lecture, profondeur, masquage) ; `CasDomaineTest`
  (origine `Reprise`, état historique, non corrigeable).
- **Application** : `ReprendreFichierCasTest` (integration, doublures), `ReprendreCasTest` (surveillance), `DescriptionRepriseMappeurTest`.
- **Contrat** : `RepriseDeCasContrat` contre le cas d'utilisation sur doublures (`RepriseDeCasMemoireTest`) et contre l'adaptateur
  réel sur PostgreSQL (`RepriseDeCasAdaptateurTest`), isolation entre deux tenants complets comprise ; `SurveillanceRepositoryContrat`
  étendu (relecture d'un cas repris, doublon en 5 cas) × 2 ; R-8 (`REQUIRES_NEW`) et CA-8 (aucun événement, aucune transmission)
  vérifiés sur PostgreSQL.
- **Intégration de bout en bout** : `RepriseCasControllerTest` (PostgreSQL).
- **Client** : `descriptionReprise.test.ts`, `PageReprise.test.tsx` (axe-core dans chaque état), `IntegrationGatewayHttp.test.ts`,
  `mappeurSurveillance` et `TableauCas` (origine reprise), `workflow.test.ts`.
- **E2E** : `e2e/tests/st49-reprise-cas.spec.ts` (données `e2e/donnees/st49-reprise-cas.json`).

## Statut
Implantée (5 décembre 2026) sur la branche `feature/st49-reprise-cas`, non fusionnée ; corrections de la revue
`gardien-architecture` appliquées le même jour.
- **Revue — corrections** :
  - M-1 : les dates de reprise qui doivent rester dans la profondeur de deux ans sont relatives au jour (tests d'API de ST-47,
    ST-48 et ST-49, qui s'exécutent sur l'horloge réelle ; E2E ST-49 calculée dans `e2e/src/donnees.ts` ; plan JMeter `st49`
    par `__timeShift` et `LocalDate.now()`). Les lignes en cours (sans levée) de ST-47 et ST-48 ne vieillissent pas et restent
    datées ; les données E2E et les plans de ST-47 et ST-48 n'ont que de telles lignes, ou des lignes volontairement hors profondeur.
  - Mineurs : test client « un cas repris n'est pas corrigeable » (`workflow.test.ts`) ; système source borné à 30 caractères par
    `surveillance` lui-même (`surveillance.reprise.systeme-source-invalide`, fr et en, cas de contrat du port) ; ADR 0053 et R-5, R-7
    complétés (état non exigé en vigueur, doublon concurrent accepté, option « table d'historique séparée » écartée) ; index réel
    de la recherche de doublon au § MCD local ; ordre des imports.
- **Serveur, tests ciblés** (poste partagé) :
  - première passe : 32 classes de test, **395 tests, 0 échec** (classes de ST-49, `*Surveillance*`, `*Cas*`, `Reprise*`,
    `ArchitectureTest`, `ResidenceTest`, `ConventionsTestsTest`, `MessagesPariteTest`, `PortabiliteSgbdTest`) ;
  - après la revue : 13 classes, **194 tests, 0 échec** (`RepriseCasControllerTest`, `ReprisePrecautionsControllerTest`,
    `RepriseControllerTest`, `ReprendreCasTest`, `RepriseDeCasMemoireTest`, `RepriseDeCasAdaptateurTest`, `CasDomaineTest`,
    `ReprendreFichierCasTest`, `RepriseCasDomaineTest`, `ArchitectureTest`, `ResidenceTest`, `ConventionsTestsTest`,
    `MessagesPariteTest`) ; Testcontainers PostgreSQL 17 ; Checkstyle : 0 violation.
- **Couverture JaCoCo** (exécutions ciblées) : **100 % lignes** sur chaque classe créée ou modifiée par ST-49 (première passe) et sur
  les classes modifiées par la revue (`ReprendreCasGestionnaire` 48/48 lignes, 100 % branches) ; 100 % branches sur `Cas`,
  `ReprendreCasGestionnaire`, `ReprendreFichierCasGestionnaire`, `DescriptionReprise`, `CasJpa`, `CasPersistanceMappeur`,
  `CasMappeur`. `JournalSurveillanceAdaptateur` : 92,6 % dans l'exécution partielle, les deux lignes manquantes étant la méthode
  `concerne`, antérieure à ST-49 ; la méthode `existe` ajoutée est couverte.
- **Client** : `tsc` et ESLint sans erreur (client et E2E) ; Vitest `src/integration` et `src/surveillance` : 17 fichiers,
  **173 tests, 0 échec** ; parité i18n : 4 tests verts ; 100 % lignes sur les fichiers touchés.
- **OpenAPI** régénérée : deux opérations ajoutées (`gabaritCas`, `reprendreCas`) et le champ `reprisDe` de `CasReponse` ; aucun
  `operationId` existant modifié.
- **B-1 — en attente, à exécuter par l'orchestrateur après les tirs de nuit** : E2E `st49-reprise-cas.spec.ts` (écrite, `tsc` et
  ESLint verts) et `ecrans.spec.ts` aux 4 largeurs, puis `mvn verify` (portes agrégées et par classe).
- **Non exécutés** (poste partagé) : PIT, Stryker, tir JMeter `st49.jmx` (plan généré), tests de pénétration (matrice d'accès
  complétée).
