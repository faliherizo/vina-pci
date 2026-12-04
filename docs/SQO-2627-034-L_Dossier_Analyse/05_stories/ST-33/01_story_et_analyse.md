# ST-33 — Réadmissions : exclusion des réadmissions programmées

| Épopée | Modules | Exigences |
|---|---|---|
| Rapports et indicateurs | `parcours` (séjour, requête), `integration` (ADT, CSV d'historique), `referentiel` (désignation, correspondances : inchangé), client (`integration`, `parcours`) | A.4.11 ; addenda 03, C-64 / Q-72 |

## Récit
En tant que gestionnaire ou conseillère en PCI, je veux que le taux de réadmission **n'inclue pas les réadmissions programmées**
(chirurgie élective, traitement planifié), afin que l'indicateur ne retienne que les retours imprévus, ceux qui peuvent signaler une
infection acquise lors du premier séjour.

## Validation au regard du besoin
- **C-64 / Q-72 (addenda 03)** : réadmission à **30 jours**, sur **toute la région**, en **excluant les réadmissions programmées**.
  ST-18 calcule déjà 30 jours configurables sur tout le tenant, **sans exclusion** ([analyse](../../reponses/06_analyse_addenda_03.md)).
- Le caractère programmé d'une admission est transmis par le système d'admission dans **PV1-4** (*Admission Type*, table HL7 0007 :
  ex. `E` élective, `U` urgente, `R` de routine). Les valeurs varient d'un système à l'autre (Clinibase, SICHELD) : le code ne fige
  **aucune valeur** (ADR 0005). Le tenant dit quels codes reçus désignent une admission programmée, par ses **correspondances**
  (MT-04, règle 7), comme le sexe (ST-13 bis) et la spécialité (ST-16 a).
- Le CSV d'historique (ST-29, B-27) doit pouvoir porter la même donnée : colonne **facultative**.
- Une admission dont le type est absent ou non traduit **reste comptée** : l'exclusion n'est jamais devinée.

## Hypothèses
| ID | Hypothèse |
|---|---|
| H-1 | Seule l'**admission de retour** est examinée : un séjour index programmé reste un séjour index (dénominateur de ST-18 inchangé). |
| H-2 | Une réadmission programmée **n'éteint pas** l'examen : la première admission **non programmée** du même patient dans le délai est la réadmission comptée (convention des indicateurs de réadmission « non planifiée »). |
| H-3 | Le type d'admission est celui du dernier message reçu qui le porte (A01, A02, A08) ; un message sans PV1-4 laisse la valeur connue (règle 1 de ST-16 a). |
| H-4 | La traduction se fait **à la lecture** (ADR 0027) : une correspondance ajoutée après le chargement de l'historique s'applique sans rejeu. |

## Décision de conception
Le tenant **désigne** (référentiel, `POST /api/v1/referentiels/designations`) pour le rôle `parcours.admission-programmee` le catalogue
de ses **types d'admission programmée** (ex. valeur `ELECTIVE`), et y fait correspondre les codes PV1-4 de chaque système source
(ex. `CLINIBASE` / `E` → `ELECTIVE`). Une admission est programmée si et seulement si son code a une correspondance en vigueur vers ce
catalogue. Sans catalogue désigné, rien n'est exclu (comportement de ST-18). Ce choix applique l'ADR 0027 (codes source conservés,
traduits à la lecture) et le mécanisme de désignation de ST-13 bis ; il n'ajoute aucun écran de configuration ni aucune table au
référentiel. Option écartée : traduire PV1-4 à la réception (ST-13 bis) — l'historique chargé avant les correspondances ne serait
jamais exclu (motif de l'ADR 0027). Aucun nouvel ADR : la décision structurante est déjà l'ADR 0027.

## Règles vérifiables
| ID | Règle | Test |
|---|---|---|
| R-1 | L'ADT lit le type d'admission dans la **première composante de PV1-4**, borné à 20 caractères ; vide → absent. | `AnalyseurHl7Test.doitLireLeContexteClinique` (PV1-4 `E^Elective` → `E`), `doitRetenirLePremierDiagnosticSansTypeAdmissionEtBornerLesLongueurs` (PV1-4 vide), `doitLaisserLeContexteVideSansChampsCliniques` ; `ContexteCliniqueTransmisTest.unSeulChampRenseigneRendLeContexteNonVide` (cas « type d'admission ») |
| R-2 | Le séjour conserve le type reçu en **(système source du connecteur, code)** ; un message ultérieur qui le porte le remplace, un message sans PV1-4 le laisse inchangé. | `ContexteCliniqueTest.doitRemplacerLeTypeDAdmissionParLaValeurRecue`, `doitConserverLeTypeDAdmissionSansValeurRecue`, `doitExigerChaqueElement` ; `CompleterSejourTest.doitCompleterLeSejourAvecLesCodesDuSystemeSource` ; `RecevoirMessageTest.doitTransmettreLeContexteCliniqueDeLAdmission` ; `SejourRepositoryContrat.doitConserverLeContexteClinique` (doublure et PostgreSQL) |
| R-3 | Une admission est **programmée** si son code a une correspondance en vigueur vers le catalogue désigné pour `parcours.admission-programmee` ; sans désignation, aucune exclusion (ST-18 inchangée). Aucune valeur figée dans le code. | `CalculerReadmissionsTest.doitExclureLesTypesDAdmissionQuiOntUneCorrespondanceProgrammee`, `doitNExclureAucuneAdmissionSansCatalogueDesigne` ; `MesureReadmissionsContrat.doitCompterUneReadmissionTypeeSansExclusionDemandee` |
| R-4 | Une réadmission dont l'admission de retour est programmée **n'est pas comptée** ; la première admission non programmée dans le délai l'est (H-2). | `MesureReadmissionsContrat.doitIgnorerUneReadmissionProgrammee`, `doitRetenirLaPremiereReadmissionNonProgrammee` (doublure et PostgreSQL) ; `ReadmissionsControllerTest.doitExclureUneReadmissionProgrammeeSelonLaCorrespondanceDuTenant` (A08 portant PV1-4, catalogue, correspondance et désignation par l'API) ; E2E `st18-readmissions.spec.ts` |
| R-5 | Une admission **sans type**, ou dont le code **n'a pas de correspondance** (y compris le même code d'un autre système source), reste comptée : jamais devinée. | `MesureReadmissionsContrat.doitCompterUneReadmissionSansTypeOuDUnAutreSysteme` ; `CalculerReadmissionsTest.doitExclureLesTypesDAdmissionQuiOntUneCorrespondanceProgrammee` (`U` et `SICHELD`/`E` non retenus) ; `ReadmissionsControllerTest.doitCompterUneReadmissionDontLeTypeNEstPasTraduit` |
| R-6 | Le dénombrement des séjours index est inchangé (H-1). | `MesureReadmissionsContrat.doitGarderUnSejourIndexProgramme` ; `ReadmissionsControllerTest.doitExclureUneReadmissionProgrammeeSelonLaCorrespondanceDuTenant` (2 séjours index) |
| R-7 | Les types d'admission examinés sont ceux du **tenant** seulement (RLS et filtre), distincts, triés, au plus 200. | `MesureReadmissionsContrat.doitListerLesTypesDAdmissionDistinctsDuSeulTenant` (doublure et PostgreSQL) |
| R-8 | Le CSV d'historique accepte une colonne **facultative** « type d'admission », reportée dans PV1-4 du message rejoué ; sans colonne, PV1-4 est vide. | `CsvAdmissionsTest.doitConvertirUneLigneCompleteEnMessageAdtLisibleParLaReception`, `doitLaisserLeTypeDAdmissionAbsentSansSaColonne` ; `descriptionCsv.test.ts` (« transmet la colonne facultative du type d'admission ») ; `PageMigration.test.tsx` ; E2E `st10-migration.spec.ts` (colonne présente dans le fichier) |
| R-9 | Interface : l'écran des réadmissions et son aide disent que les réadmissions programmées sont exclues ; le formulaire du CSV propose la colonne ; textes fr-CA et en-CA, WCAG 2.2 AA. | `PageReadmissions.test.tsx` (explication, axe-core), `PageMigration.test.tsx` (axe-core) ; parité i18n ; E2E `st18-readmissions.spec.ts`, `st10-migration.spec.ts` (axe-core) |

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** le catalogue des admissions programmées désigné et la correspondance `CLINIBASE` / `E` → `ELECTIVE`, **lorsque** un patient sorti de Hull est réadmis 10 jours plus tard avec PV1-4 = `E`, **alors** la réadmission n'est pas comptée. |
| CA-2 | **Étant donné** la même réadmission avec PV1-4 = `U` (sans correspondance) ou sans PV1-4, **alors** elle est comptée. |
| CA-3 | **Étant donné** aucune désignation, **alors** le taux est celui de ST-18. |
| CA-4 | **Étant donné** un CSV dont la colonne « type d'admission » vaut `E`, **alors** le séjour historique porte ce type et la règle CA-1 s'applique. |
| CA-T | Les types d'admission et correspondances d'un autre tenant ne sont jamais utilisés. |

## Conception
- `integration` : `ContexteCliniqueTransmis.typeAdmission` (PV1-4) lu par `AnalyseurHl7.contexte` ; transmis par
  `TraitementAdtGestionnaire` dans `CompletionVue.Clinique.typeAdmission` ; `ChampCsv.TYPE_ADMISSION` (facultatif) reporté par
  `ConversionCsvAdt` en PV1-4.
- `parcours` : `ContexteClinique.typeAdmission` (`CodeSource`, même règle de complétion que la spécialité) ; colonnes
  `type_admission_systeme`, `type_admission_code` de `parcours.sejour` (changeset `parcours:007-type-admission`, nouveau fichier
  `schema-002.sql`) ; `MesureReadmissions.typesAdmission` (couples distincts du tenant, JPQL portable par `SejourDepot` et `Limit`,
  borne 200, `@ReferentielBorne`) ;
  `CriteresReadmission.programmees` ; `CalculerReadmissionsGestionnaire` résout chaque couple distinct une fois par
  `ValeursCatalogue.resoudre` sur le catalogue désigné (`DesignationsCatalogues`, rôle `parcours.admission-programmee`) ;
  `ReadmissionsSql` exclut, dans l'appariement, les admissions dont le couple est programmé (`CONCAT` à deux arguments, portable ;
  aucune nouvelle construction propre à PostgreSQL dans ce fichier de la dette).
- API : contrat inchangé (`GET /api/v1/parcours/readmissions`, `docs/api/openapi.json` identique) ; le champ `colonnes` de la
  description CSV (carte libre) admet la clé `TYPE_ADMISSION`.
- Client : colonne « type d'admission » du formulaire de chargement CSV (maquette UI-81) ; explication et aide de l'écran des
  réadmissions mises à jour.
- Démonstration : catalogue fictif `admission-programmee` (`ELECTIVE`), correspondance `CLINIBASE` / `E`, désigné pour le tenant fictif
  (changeset `referentiel:demo-006-admissions-programmees`, nouveau fichier `demo-002.sql`, contexte `demo`).

## Sécurité (OWASP API 2023)
- API1 : tenant du jeton, RLS forcée sur `parcours.sejour` ; les correspondances sont lues par le port publié du référentiel, dans
  le tenant. API3 : aucune donnée nouvelle dans la réponse. API4 : couples distincts bornés à 200, chacun résolu une fois par calcul.

## Hors périmètre
- Affichage du type d'admission sur la fiche du séjour et nombre de réadmissions programmées exclues dans le résultat (non demandés).
- Exclusion d'autres catégories (transferts inter-établissements, obstétrique) : non demandée par C-64.

## Statut
Réalisée le 4 décembre 2026 sur `feature/st33-readmissions-programmees`.

| Porte | Résultat |
|---|---|
| Serveur, tests ciblés (`parcours`, `integration`, `ArchitectureTest`, `ResidenceTest`, `ConventionsTestsTest`, `PortabiliteSgbdTest`, `MessagesPariteTest`, `ContratApiDocumentationTest`) | 643 tests, 0 échec ; classes touchées à 100 % des lignes (JaCoCo sur ce périmètre) ; Checkstyle : 0 ; `openapi.json` inchangé |
| Client (`eslint`, `tsc`, `vitest` sur `integration`, `parcours`, `commun/i18n`) | 0 erreur ; 77 tests, 0 échec |
| E2E (`tsc`, `eslint` des fichiers touchés) | 0 erreur |
| E2E `st18-readmissions`, `st10-migration`, suite complète, `mvn verify` complet, PIT, Stryker, JMeter | **Non exécutés** (poste partagé : nuit ou fin de semaine) |

Le scénario E2E ST-33 s'appuie sur la désignation du tenant de démonstration (`referentiel:demo-006`, contexte `demo`).
