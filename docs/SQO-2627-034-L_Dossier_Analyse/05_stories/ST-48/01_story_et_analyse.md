# ST-48 — Reprise des précautions additionnelles (isolements) du système maison par gabarit CSV ou description des colonnes

| Épopée | Modules | Exigences |
|---|---|---|
| Interopérabilité, migration | `integration` (reprise, mécanisme de ST-47), `precaution` (port publié de reprise des précautions), `patient`, `organisation` et `referentiel` (ports existants) | Réponse C-28 (addenda 02), B.7.13, B.7.18, B.7.11 ; Q-85, Q-104, Q-105 ; EF-006 ; [ADR 0050](../../../adr/0050-reprise-du-systeme-maison-par-gabarit.md) |

## Récit
En tant que pilote du système de prévention des infections, je veux charger dans la plateforme les précautions additionnelles
(isolements) consignées dans le système maison « Service de protection des infections », à partir du gabarit CSV publié avec la
solution ou d'un fichier dont je décris les colonnes, afin que le parcours du patient (ST-04) montre ses isolements en cours et
récents dès la mise en service, sans saisie manuelle ni programmation.

## Validation au regard du besoin
- **C-28 (addenda 02)** : le système maison est repris par un fichier CSV ; **Q-85** : ses colonnes ne sont pas connues. Même
  réponse que ST-47 (**Q-104**) : **gabarit publié** et **description des colonnes** saisie par le pilote.
- **B.7.18** : la reprise est relançable ; un même fichier rechargé ne crée aucun doublon.
- **B.7.13, B.7.11** : la profondeur reprise est celle des portages (2 ans, hypothèse Q-105).
- **Même mécanisme que ST-47** (ADR 0050) : `integration` lit, rapproche le patient et rend compte ; `precaution` traduit les codes,
  applique ses invariants et décide du doublon, par un port publié. Une nature de plus (`NatureReprise.PRECAUTION`), sans nouvelle
  table : la contrainte de `integration.reprise.nature` est élargie par un nouveau changeset.
- Hypothèses retenues sans réponse :
  - Q-104 : les précautions se chargent **après les portages** et après la reprise ADT (le patient doit exister ; la reprise ne crée
    pas de dossier) ;
  - Q-104 : l'installation est donnée **par son code** dans la plateforme (comme l'établissement d'un message ADT, ST-30) ;
  - Q-105 : profondeur de **2 ans** — précautions en cours, et précautions levées depuis moins de 2 ans ;
  - les codes du type, du motif et du motif de levée du système maison sont traduits par les **correspondances** (MT-04) dans les
    catalogues désignés par le tenant pour les précautions (ST-04) ; aucune liste n'est figée.
- **Hors de cette story** : cas et éclosions (natures suivantes, même patron).

## Ce que le domaine `precaution` exige (lu dans le code)
| Donnée | Exigence du module | Colonne du gabarit |
|---|---|---|
| Patient | `PatientRef` (UUID) d'un patient du tenant | `identifiant` (valeur de l'identifiant du type choisi, rapprochée par empreinte) |
| Installation | `InstallationRef` ; à la saisie : installation du tenant, active | `installation` (code de l'installation, 30 caractères au plus) |
| Type | `ValeurRef` du catalogue désigné pour les types (`RolePrecaution.TYPE`) | `type` (code du système source) |
| Motif | `ValeurRef` du catalogue désigné pour les motifs (`RolePrecaution.MOTIF`) | `motif` (code du système source) |
| Début | `LocalDateTime` obligatoire | `debut` (`yyyy-MM-dd HH:mm` au gabarit ; un format sans heure donne minuit) |
| Levée | `Levee(fin, motif)` : fin et motif de levée ensemble, fin non antérieure au début (`precaution.periode-invalide`), levée unique | `fin`, `motif_levee` (code du système source) |

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Le pilote (`integration.migrer`) télécharge le **gabarit** des précautions : en-tête `identifiant,installation,type,motif,debut,fin,motif_levee` et deux lignes **fictives**. | `ReprisePrecautionsControllerTest#doitPublierLeGabaritDesPrecautions`, `ReprisePrecautionsDomaineTest#doitPublierUnGabaritFictifQueLaLectureAccepte`, `PageReprise.test.tsx` |
| CA-2 | Un fichier au gabarit, avec le type d'identifiant et le système source choisis, crée une précaution par ligne valable ; la précaution levée l'est à sa date avec son motif de levée ; elle apparaît au parcours du patient. | `ReprisePrecautionsControllerTest#doitRapporterLaRepriseDesPrecautionsDuGabarit`, `#doitMontrerAuPatientLesPrecautionsReprises`, `ReprendrePrecautionTest`, `ReprendrePrecautionsTest` |
| CA-3 | Une **description des colonnes** (séparateur, colonne de chaque donnée, format de date) remplace le gabarit, sans programmation. | `ReprisePrecautionsControllerTest#doitReprendreUnFichierDecritParLePilote`, `DescriptionRepriseMappeurTest` |
| CA-4 | Les codes du type, du motif et du motif de levée sont traduits par les **correspondances du référentiel** (MT-04) dans les catalogues désignés par le tenant ; l'installation est trouvée par son code ; un code sans correspondance ou une installation inconnue rejette la ligne. | `ReprendrePrecautionTest`, `RepriseDePrecautionsContrat` × 2 |
| CA-5 | Le **rapport** (volumes, lignes rejetées par numéro et code stable) est celui de ST-47 : **jamais** la valeur d'un identifiant ; il porte la nature `PRECAUTION` et figure à l'historique. | `ReprisePrecautionsControllerTest#doitRapporterLesLignesRejeteesSansValeurDuFichier` |
| CA-6 | Relancer le même fichier ne crée **aucun doublon** : une précaution du même patient, du même type et du même début compte comme doublon. | `ReprisePrecautionsControllerTest#doitCompterLesDoublonsALaRelance`, `#doitNeCreerAucunDoublonDePrecautionALaRelance`, `#doitAjouterChaqueRepriseDePrecautionsALHistorique`, `RepriseDePrecautionsContrat` × 2 |
| CA-7 | Une précaution levée depuis plus de 2 ans est **hors profondeur** : comptée, non reprise. | `ReprisePrecautionsDomaineTest`, `ReprendrePrecautionsTest` |
| CA-8 | Isolation : le port publié exige que le patient appartienne au tenant de la reprise (`precaution.patient-introuvable`, ligne rejetée) ; le patient d'un tenant A n'est jamais repris dans un tenant B, qui ne reçoit aucune précaution ; installations et correspondances se cherchent dans le tenant ; les rapports d'un autre tenant restent invisibles (ST-47) ; sans `integration.migrer`, 403. | `ReprisePrecautionsControllerTest#doitExigerLaPermissionDeMigrer`, `RepriseDePrecautionsContrat#doitRefuserDansUnTenantLePatientDUnAutreTenant` (doublure et PostgreSQL), `ReprendrePrecautionTest#doitRefuserUnPatientInconnuDuTenantAvantToutEcriture` |
| CA-9 | Page `/administration/reprise` (UI-91) : choix de la nature (portages ou précautions) pour le gabarit et le chargement en modale `<dialog>` ; axe-core à 0 dans chaque état, 4 largeurs, cibles ≥ 44 px. | `PageReprise.test.tsx`, E2E `st48-reprise-precautions` et `ecrans` |

## Règles vérifiables
| ID | Règle | Vérification |
|---|---|---|
| R-1 | Une ligne est rejetée pour le premier défaut trouvé, dans cet ordre : valeur obligatoire vide (`integration.reprise.valeur-manquante` ; identifiant, installation, type, motif, début), valeur trop longue (`integration.reprise.valeur-trop-longue`), date illisible (`integration.csv.date-illisible`), levée incomplète (`integration.reprise.levee-incomplete`), fin antérieure au début (`integration.reprise.fin-anterieure`). | `ReprisePrecautionsDomaineTest` |
| R-2 | Fichier vide, de plus de 5 000 lignes ou de 2 000 000 de caractères, ou dont une colonne désignée manque : refusé en entier (400), comme ST-47 (lecture commune `LectureReprise`). | `ReprisePortagesDomaineTest`, `ReprisePrecautionsDomaineTest` |
| R-3 | Patient rapproché par le type d'identifiant **actif** choisi ; aucun → `integration.reprise.patient-introuvable`, plusieurs → `integration.reprise.patient-ambigu` (cadre commun `CadreRepriseGestionnaire`). | `ReprendrePrecautionsTest` |
| R-4 | Installation trouvée par son code dans le tenant (`precaution.reprise.installation-inconnue`) ; une précaution **en cours** exige une installation active aujourd'hui (`precaution.reprise.installation-inactive`) ; une précaution levée peut viser une installation fermée depuis. | `ReprendrePrecautionTest`, `RepriseDePrecautionsContrat` |
| R-5 | Type, motif et motif de levée résolus par `ValeursCatalogue.resoudre` dans les catalogues désignés : sinon `precaution.reprise.type-sans-correspondance`, `precaution.reprise.motif-sans-correspondance`, `precaution.reprise.motif-levee-sans-correspondance` ; un catalogue non désigné ne résout rien. | `ReprendrePrecautionTest` |
| R-6 | Début futur (`precaution.reprise.debut-futur`) ou fin future (`precaution.reprise.fin-future`) : rejet ; fin antérieure au début : invariant du domaine (`precaution.periode-invalide`). | `ReprendrePrecautionTest` |
| R-7 | Ordre des contrôles du port : patient du tenant, puis validation (installation, correspondances, dates), puis doublon. Doublon = une précaution du patient, du même type **traduit** et du même début existe déjà (saisie ou reprise) : rien n'est créé. Le doublon vient après la validation parce qu'il se reconnaît au type traduit : sans correspondance, il n'y a pas de type à comparer. Une relance du même fichier rapporte donc des doublons tant que les correspondances sont inchangées ; si une correspondance a été retirée entre-temps, la ligne est rejetée pour ce motif, ce qui est l'information utile au pilote. | `RepriseDePrecautionsContrat#doitCompterCommeDoublonLaMemePrecautionReprise`, `PrecautionRepositoryContrat` (5 cas : même type et début, autre type, autre début, autre patient, autre tenant) |
| R-8 | Chaque précaution est créée dans sa propre transaction (`REQUIRES_NEW`, port `RepriseDePrecautions`) : une interruption laisse les lignes déjà reprises ; la relance les compte comme doublons. | `RepriseDePrecautionsAdaptateurTest#doitConserverLaPrecautionRepriseQuandLaTransactionEnglobanteEchoue` (PostgreSQL : réussite puis refus dans une `TransactionTemplate` englobante qui échoue ; la réussite reste) |
| R-9 | Le contenu du fichier n'est ni conservé ni journalisé ; `toString()` de la commande et des lignes lues masqué. | `ReprendrePrecautionsTest#doitMasquerLeContenuDeLaCommande`, `ReprisePrecautionsDomaineTest` |

## Conception
- **integration** (ADR 0050, complété) — la lecture et le rapport de ST-47 deviennent communs à toutes les natures :
  - domaine : `ChampRepris` (contrat des données d'une nature), `ChampPortageRepris` et `ChampPrecautionReprise` (stratégies),
    `DescriptionReprise<C>` générique (`GABARIT_PORTAGES`, `GABARIT_PRECAUTIONS`), `LectureReprise` (bornes, en-tête, valeurs
    manquantes ou trop longues — commune), `LecturePortagesRepris` et `LecturePrecautionsReprises` (interprétation propre à la
    nature), `LignePrecautionReprise` (scellée : lue, hors profondeur, refusée), `GabaritReprise.precautions()` ;
    `NatureReprise.PRECAUTION` ;
  - application : `CadreRepriseGestionnaire` (provenance, rapprochement du patient, issue d'une ligne, rapport ; partagé par les deux
    gestionnaires), `ReprendrePrecautionsCommande` + `ReprendrePrecautionsGestionnaire` ; `DescriptionRepriseMappeur` reçoit le
    gabarit de la nature ;
  - API : `ReprisePrecautionsController` — `GET /reprises/precautions/gabarit`, `POST /reprises/precautions` ; l'historique et les
    lignes rejetées restent servis par `RepriseController` et `RejetsRepriseController`.
- **precaution** : port publié `RepriseDePrecautions` (application.port), vues `PrecautionReprisVue` et `IssueReprisePrecautionVue` ;
  cas d'utilisation `ReprendrePrecautionGestionnaire` (patient du tenant exigé d'abord par `RepertoirePatients`) ; adaptateur `RepriseDePrecautionsAdaptateur`
  (infrastructure/publication, `REQUIRES_NEW`) ; `PrecautionRepository#existe` (doublon).
- **Client** : la page UI-91 propose la nature ; `ModaleReprise` (renommée, paramétrée par la nature) et
  `DescriptionFichierReprise` reçoivent les données de la nature (`CHAMPS_REPRISE`, `GABARITS_REPRISE`).

## Séquences
**Nominal — reprise des précautions au gabarit.**
1. Le pilote télécharge le gabarit des précautions (`GET /reprises/precautions/gabarit`), le remplit, ouvre la modale « Reprendre
   des précautions », choisit le type d'identifiant et le système source, joint le fichier.
2. `POST /reprises/precautions` → `ReprendrePrecautionsGestionnaire` : provenance vérifiée (`CadreRepriseGestionnaire`), description résolue
   (gabarit des précautions), `LecturePrecautionsReprises.lire` (lignes, profondeur au jour de l'horloge).
3. Pour chaque ligne lue : patient rapproché (`RepertoirePatients`) ; `RepriseDePrecautions.reprendre` (precaution) : patient du tenant exigé, installation par
   son code, codes traduits par correspondance, dates contrôlées, doublon recherché, `Precaution` créée (levée si fin) et enregistrée.
4. Le rapport (nature `PRECAUTION`) est enregistré et rendu (201).

**Erreurs.**
| Cas | Où | Réponse |
|---|---|---|
| Type d'identifiant inconnu, système source invalide, description invalide | `CadreRepriseGestionnaire`, `DescriptionReprise`, mappeur | 400 |
| Fichier vide, trop volumineux, colonne absente | `LectureReprise` | 400 |
| Ligne fautive, patient introuvable ou ambigu, patient d'un autre tenant, installation inconnue ou inactive, code sans correspondance, date future | ligne | 201, ligne rejetée avec son code |
| Sans `integration.migrer` | `ReglesAccesIntegration` | 403 |

## MCD local
- Aucune table nouvelle. `integration.reprise.nature` admet `PORTAGE` et `PRECAUTION` (changeset `pci:integration:reprise-002`,
  contrainte supprimée puis recréée, SQL portable — ADR 0039).
- `precaution.precaution` : inchangée ; le doublon se cherche par `(locataire_id, patient_id, type_id, debut)`.

## Contrat d'API
| Opération | Permission | Réponses |
|---|---|---|
| `GET /api/v1/integration/reprises/precautions/gabarit` | `integration.migrer` | 200 `text/csv` (pièce jointe `gabarit-reprise-precautions.csv`) |
| `POST /api/v1/integration/reprises/precautions` `{contenu, typeIdentifiant, systemeSource, description?}` | `integration.migrer` | 201 rapport (`nature` = `PRECAUTION`) · 400 · 403 |

Les routes d'historique et de lignes rejetées de ST-47 servent sans changement.
Détail : [`docs/api/openapi.json`](../../../api/openapi.json) ; SLO : [`sli-slo-sla.md`](../../../performance/sli-slo-sla.md).

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 Autorisation au niveau objet | Applicable | Le port publié ne fait pas confiance à l'UUID reçu : patient exigé dans le tenant (`RepertoirePatients#existe`, `precaution.patient-introuvable`) avant toute écriture ; installation, correspondances et doublon cherchés dans le tenant seulement (RLS, `PorteeLocataire`) | `RepriseDePrecautionsContrat#doitRefuserDansUnTenantLePatientDUnAutreTenant` (deux tenants complets, doublure et PostgreSQL) |
| API2 Authentification | Applicable | Jeton de session ; tenant inscrit et actif (socle) | socle |
| API3 Propriétés | Applicable | DTO explicites ; rapport sans valeur du fichier | `ReprisePrecautionsControllerTest#doitRapporterLesLignesRejeteesSansValeurDuFichier` |
| API4 Ressources | Applicable | Bornes communes de ST-47 (5 000 lignes, 2 000 000 de caractères, longueur par champ) | `ReprisePrecautionsDomaineTest` |
| API5 Autorisation par fonction | Applicable | 2 routes nouvelles sous `integration.migrer` ; `denyAll` par défaut ; le pilote crée des précautions sans `precaution.gerer` (acte de reprise signé au rapport, ADR 0050) | `ReprisePrecautionsControllerTest#doitExigerLaPermissionDeMigrer`, `pentest/donnees/matrice-acces.json` |
| API6 Flux sensibles | Applicable | Reprise bornée, rapport conservé | `RepriseContrat` |
| API8 Configuration | Applicable | Erreurs RFC 9457 sans détail | socle |
| API9 Inventaire | Applicable | 2 opérations dans l'OpenAPI, la matrice du pentest et le tableau des SLO | `ContratApiDocumentationTest` |
| Données sensibles (A02, A09) | Applicable | Valeur d'identifiant seulement en paramètre du rapprochement ; `toString()` masqués | R-9 |
| Injection (A03) | Applicable | CSV lu par automate, JPQL dérivé paramétré, formats de date validés | `ReprisePrecautionsDomaineTest` |
| Injection de formules (CSV) | Applicable | Gabarit fixe et fictif | `ReprisePrecautionsControllerTest#doitPublierLeGabaritDesPrecautions` |
| API7 SSRF, API10 API tierces | Non applicable | Aucun appel sortant | — |

## Plan de tests
- **Unitaires (domaine, 100 %)** : `ReprisePrecautionsDomaineTest` (champs, gabarit, lecture, profondeur) ; `ReprisePortagesDomaineTest`
  inchangé dans ses attentes (non-régression de la lecture commune).
- **Application** : `ReprendrePrecautionsTest` (integration, doublures), `ReprendrePrecautionTest` (precaution), `DescriptionRepriseMappeurTest`.
- **Contrat** : `RepriseDePrecautionsContrat` contre le cas d'utilisation sur doublures (`RepriseDePrecautionsMemoireTest`) et contre
  l'adaptateur réel sur PostgreSQL (`RepriseDePrecautionsAdaptateurTest`), isolation entre deux tenants complets comprise ;
  `PrecautionRepositoryContrat` étendu (doublon, 5 cas) × 2 ; R-8 (`REQUIRES_NEW`) vérifié sur PostgreSQL dans une transaction
  englobante. Correctif ST-47 : `RepriseDePortagesContrat` contre `RepriseDePortagesMemoireTest` et `RepriseDePortagesAdaptateurTest`.
- **Intégration de bout en bout** : `ReprisePrecautionsControllerTest` (PostgreSQL).
- **Client** : `descriptionReprise.test.ts`, `PageReprise.test.tsx` (axe-core dans chaque état), `IntegrationGatewayHttp.test.ts`.
- **E2E** : `e2e/tests/st48-reprise-precautions.spec.ts` (1280 px sur pile isolée).

## Statut
Implantée (5 décembre 2026) sur la branche `feature/st48-reprise-precautions`, non fusionnée.

- **Livré** : gabarit des précautions, reprise au gabarit ou décrite, lecture commune générique (`LectureReprise`), cadre commun
  des gestionnaires (`CadreRepriseGestionnaire`), port publié `RepriseDePrecautions` (une transaction `REQUIRES_NEW` par ligne),
  changeset `integration:reprise-002`, écran UI-91 à deux natures, ADR 0050 complété, OpenAPI, SLO, plan `perf/plans/st48.jmx`,
  matrice d'accès des tests de pénétration.
- **Exécutés** :
  - serveur : 260 tests ciblés (domaine, application, contrats sur doublure et PostgreSQL, contrôleurs, `ArchitectureTest`,
    `ResidenceTest`, `ConventionsTestsTest`, parité des messages, portabilité) : 0 échec ; Checkstyle à 0 ;
    JaCoCo : 100 % lignes et branches sur chaque classe ajoutée ou modifiée ;
  - `ContratApiDocumentationTest` (OpenAPI régénérée) : vert ;
  - client : Vitest `src/integration` 60/60, ESLint et tsc à 0 ; fichiers de l'intégration à 100 % lignes ;
  - E2E sur pile isolée (base `pci_st48` supprimée ensuite) : `st48-reprise-precautions.spec.ts` et `st47-reprise.spec.ts` à
    1280 px (4/4), écran « Reprise du système maison » de `ecrans.spec.ts` aux 4 largeurs (12/12).
- **Revue `gardien-architecture` du 5 décembre 2026** : non conforme, 0 bloquant, 2 majeurs ; corrigée le jour même.
  - Majeur 1 (API1) : les ports `RepriseDePrecautions` et `RepriseDePortages` (ST-47) exigent le patient dans le tenant.
  - Majeur 2 : les contrats d'isolation préparent deux tenants complets ; le patient de A est refusé dans B, qui reste vide.
  - Autres corrections : test R-8 sur PostgreSQL, tests AAA découpés, cadre injecté dans `ReprendrePortagesGestionnaire`, ordre
    validation puis doublon documenté (R-7), glossaire, ADR 0050 (rollback de `reprise-002`), plan JMeter, maquette UI-91.
  - Tests rejoués après correction :
    - serveur : 234 tests ciblés, 0 échec ; Checkstyle à 0 ; JaCoCo à 100 % lignes et branches sur chaque classe touchée ;
    - client : Vitest `src/integration` 61/61, ESLint et tsc à 0 ;
    - E2E sur une base PostgreSQL éphémère dédiée (`st47` et `st48` à 1280 px : 4/4 ; écran de la reprise aux 4 largeurs : 12/12).
- **Non exécutés** (nuit ou fin de semaine) : suite E2E complète, spécifications ST-48 aux largeurs 390, 768 et 1680, PIT, Stryker,
  tir JMeter, tests de pénétration.
- **Hypothèses en attente du client** : Q-104 (volumes et colonnes réelles), Q-105 (profondeur), codes des types, motifs et motifs
  de levée du système maison à mettre en correspondance (MT-04) avant la reprise.
