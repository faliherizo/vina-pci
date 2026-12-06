# ST-47 — Reprise du système maison « Service de protection des infections » par gabarit CSV ou description des colonnes

| Épopée | Modules | Exigences |
|---|---|---|
| Interopérabilité, migration | `integration` (reprise), `alerte` (port publié de reprise des portages), `patient` et `referentiel` (ports existants) | Réponse C-28 (addenda 02), B.7.13, B.7.18, B.7.11 ; Q-85, Q-104, Q-105 ; EF-006 ; [ADR 0050](../../../adr/0050-reprise-du-systeme-maison-par-gabarit.md) |

## Récit
En tant que pilote du système de prévention des infections, je veux charger dans la plateforme les portages consignés dans le système
maison « Service de protection des infections », à partir du gabarit CSV publié avec la solution ou d'un fichier dont je décris les
colonnes, afin que l'alerte à l'admission (ST-28) connaisse les porteurs dès la mise en service, sans saisie manuelle ni programmation.

## Validation au regard du besoin
- **C-28 (addenda 02)** : le système maison est repris par un fichier CSV ; **Q-85** : ses colonnes ne sont pas connues. Le
  [questionnaire](../../06_questions_client/04_questionnaire_dependances_externes.md) §4 (Q-104) propose d'inverser la démarche :
  **gabarit publié** et **description des colonnes** saisie par le pilote, comme le CSV des admissions (ST-29).
- **B.7.18** : la reprise est relançable ; un même fichier rechargé ne crée aucun doublon.
- Hypothèses retenues sans réponse :
  - Q-104 : gabarit et description ; les **portages sont chargés d'abord** (ils alimentent l'alerte à l'admission, ST-28) ;
  - Q-105 : profondeur de **2 ans** (comme l'ADT, B.7.11) — portages actifs, et portages levés depuis moins de 2 ans ;
  - le patient doit déjà exister (reprise ADT de ST-10 ou ST-29 faite d'abord) : la reprise des portages ne crée pas de dossier.
- **Hors de cette story (suite documentée)** : les natures **cas**, **éclosions** et **précautions** suivent le même patron
  (une nature = un gabarit, un port publié par le module propriétaire, un rapport). Elles feront l'objet de ST-47 b, c, d après la
  réponse à Q-104 ; le modèle (`NatureReprise`, table `integration.reprise`) les accueille sans changement de schéma.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Le pilote (`integration.migrer`) télécharge le **gabarit** des portages : en-tête `identifiant,agent,debut,fin,motif_fin` et deux lignes **fictives**. | `RepriseControllerTest#doitPublierLeGabaritDesPortages`, `PageReprise.test.tsx` |
| CA-2 | Un fichier au gabarit, avec le type d'identifiant et le système source choisis, crée un portage par ligne valable ; le portage levé l'est à sa date avec son motif ; un portage actif déclenche l'alerte à l'admission (ST-28) et est signalé à l'ADT. | `RepriseControllerTest#doitReprendreLesPortagesDuGabaritPuisAlerterAuTransfert`, `ReprendrePortageTest`, `ReprendrePortagesTest` |
| CA-3 | Une **description des colonnes** (séparateur, colonne de chaque donnée, format de date) remplace le gabarit, sans programmation. | `RepriseControllerTest#doitReprendreUnFichierDecritParLePilote`, `DescriptionRepriseMappeurTest` |
| CA-4 | Les codes d'agent et de motif de fin du système source sont traduits par les **correspondances du référentiel** (MT-04) dans les catalogues désignés par le tenant (ST-05) ; un code sans correspondance rejette la ligne. | `ReprendrePortageTest`, `RepriseControllerTest` |
| CA-5 | Le **rapport** donne les volumes (lues, reprises, hors profondeur, doublons, rejetées, taux) et chaque **ligne rejetée** par son numéro et un code stable, **jamais** la valeur d'un identifiant ; il est conservé et relu, paginé. | `RepriseControllerTest#doitRapporterLesLignesRejeteesSansValeurDuFichier`, `RepriseContrat` × 2 |
| CA-6 | Relancer le même fichier ne crée **aucun doublon** : chaque portage déjà repris (même patient, même agent, même début) compte comme doublon. | `RepriseControllerTest#doitCompterLesDoublonsALaRelance`, `ReprendrePortageTest` |
| CA-7 | Un portage levé depuis plus de 2 ans est **hors profondeur** : compté, non repris. | `LecturePortagesReprisTest`, `ReprendrePortagesTest` |
| CA-8 | Isolation : un autre tenant ne voit ni les rapports ni leurs lignes (404 sur un rapport d'un autre tenant) ; le port publié `RepriseDePortages` exige que le patient appartienne au tenant de la reprise (`alerte.patient.introuvable`, correctif du 5 décembre 2026 à la revue de ST-48) : le patient d'un tenant A n'est jamais repris dans un tenant B ; sans `integration.migrer`, 403. | `RepriseControllerTest#doitIsolerLesReprisesEtExigerLaPermissionDeMigrer`, `RepriseDePortagesContrat#doitRefuserDansUnTenantLePatientDUnAutreTenant` (doublure et PostgreSQL), `ReprendrePortageTest#doitRefuserUnPatientInconnuDuTenantAvantToutEcriture` |
| CA-9 | Page `/administration/reprise` (UI-91) : gabarit, chargement en modale `<dialog>`, rapport et historique paginés ; axe-core à 0 dans chaque état, 4 largeurs, cibles ≥ 44 px. | `PageReprise.test.tsx`, E2E `st47-reprise` et `ecrans` (écrits, non exécutés) |

## Règles vérifiables
| ID | Règle | Vérification |
|---|---|---|
| R-1 | Une ligne est rejetée pour le premier défaut trouvé, dans cet ordre : valeur obligatoire vide (`integration.reprise.valeur-manquante`), date illisible (`integration.csv.date-illisible`), levée incomplète — fin sans motif ou motif sans fin (`integration.reprise.levee-incomplete`), fin antérieure au début (`integration.reprise.fin-anterieure`). | `ReprisePortagesDomaineTest` |
| R-2 | Un fichier sans ligne de données (`integration.reprise.vide`), de plus de 5 000 lignes (`integration.reprise.trop-volumineux`) ou dont une colonne désignée manque à l'en-tête (`integration.csv.colonne-absente`) est refusé en entier (400). | `ReprisePortagesDomaineTest`, `RepriseControllerTest` |
| R-3 | Patient rapproché par le type d'identifiant choisi (empreinte, port `RepertoirePatients`) : aucun → `integration.reprise.patient-introuvable` ; plusieurs → `integration.reprise.patient-ambigu`. Le type doit être un type **actif** du tenant (`integration.reprise.type-identifiant-inconnu`). | `ReprendrePortagesTest`, `RepriseControllerTest` |
| R-4 | Agent et motif de fin résolus par `ValeursCatalogue.resoudre` dans les catalogues désignés : sinon `alerte.reprise.agent-sans-correspondance` / `alerte.reprise.motif-sans-correspondance` ; début futur : `alerte.portage.debut-futur`. | `ReprendrePortageTest` |
| R-5 | Doublon = un portage du patient, du même agent et du même début existe déjà (manuel ou repris) : rien n'est créé. | `ReprendrePortageTest`, `RepriseControllerTest` |
| R-6 | Seul un portage **actif** (non levé) est signalé (`PortageSignale` DEBUT) : un portage historique levé n'est pas transmis à l'ADT. | `ReprendrePortageTest` |
| R-7 | Chaque portage est créé dans sa propre transaction (port `RepriseDePortages`) : une interruption laisse les lignes déjà reprises, et la relance les compte comme doublons. | `RepriseDePortagesAdaptateur` (`@Transactional`), `RepriseDePortagesContrat#doitCompterCommeDoublonLeMemePortageRepris`, `RepriseControllerTest` |
| R-8 | Le contenu du fichier n'est ni conservé ni journalisé ; `toString()` de la commande masqué. | `ReprendrePortagesTest#doitMasquerLeContenuDeLaCommande`, `RepriseDemandeTest` |

## Conception
- **integration** (contexte des lots de migration, ST-10 et ST-29 ; voir l'ADR 0050) :
  - domaine : `ChampPortageRepris` (stratégies), `DescriptionReprise` (séparateur, colonnes, format de date ; `GABARIT_PORTAGES`),
    `LecturePortagesRepris` (réutilise `LectureCsv`), `LignePortageRepris` (scellée : lue, levée, hors profondeur, refusée), `IssueLigneReprise`, `VolumesReprise`,
    `BilanReprise` (volumes et lignes rejetées), agrégat `Reprise`, port `RepriseRepository` ;
  - application : `ReprendrePortagesCommande` + gestionnaire, `ListerReprisesRequete`, `ListerRejetsRepriseRequete`, port
    `RepriseLecture`, mappeur `DescriptionRepriseMappeur`, vues `RepriseVue`, `LigneRejeteeVue`, `SaisieRepriseVue` ;
  - infrastructure : `RepriseJpa`, `RejetRepriseJpa`, dépôts, adaptateur JPA transactionnel (`PorteeLocataire`) ;
  - API : `RepriseController` (gabarit, reprise, historique) et `RejetsRepriseController` (lignes rejetées), mappeur
    `RepriseApiMappeur`.

- **alerte** : port publié `RepriseDePortages` (application.port), vues `PortageReprisVue` et `IssueReprisePortageVue` ; cas d'utilisation
  `ReprendrePortageGestionnaire` ; adaptateur `RepriseDePortagesAdaptateur` (infrastructure/publication, transactionnel).
- **Client** : page `PageReprise`, modale `ModaleReprise` (nommée `ModaleReprisePortages` jusqu'à ST-48), composants `DescriptionFichierReprise`, `RapportReprise`,
  `TableauReprises` ; règle `descriptionReprise` ; passerelle `IntegrationGatewayHttp` et doublure `IntegrationMemoire`.

## Séquences
**Nominal — reprise des portages au gabarit.**
1. Le pilote télécharge le gabarit (`GET /reprises/gabarit`), le remplit, ouvre la modale, choisit le type d'identifiant et le
   système source, laisse « Fichier au gabarit » et joint le fichier (lu dans le navigateur, UTF-8 ou Windows-1252).
2. `POST /reprises/portages` → `ReprendrePortagesGestionnaire` : type d'identifiant actif vérifié, description résolue (gabarit),
   `LecturePortagesRepris.lire` (lignes, profondeur au jour de l'horloge).
3. Pour chaque ligne lue : `RepertoirePatients.rapprocher(type, valeur)` → un patient ; `RepriseDePortages.reprendre` (alerte) :
   agent et motif résolus par correspondance, doublon recherché, `Portage` déclaré puis levé si fin, enregistré ; signalé s'il est actif.
4. Le bilan (volumes, lignes rejetées) est enregistré (`integration.reprise`, `integration.reprise_rejet`) et rendu (201).

**Erreurs.**
| Cas | Où | Réponse |
|---|---|---|
| Type d'identifiant vide ou inconnu, système source vide, description invalide (séparateur, colonne requise, champ inconnu, format) | gestionnaire, `DescriptionReprise`, mappeur | 400 (`ValidationEchouee`) |
| Fichier vide, trop volumineux, colonne absente | `LecturePortagesRepris` | 400 |
| Ligne fautive, patient introuvable ou ambigu, code sans correspondance, début futur, fin antérieure | ligne | 201, ligne comptée rejetée avec son code |
| Rapport d'un autre tenant ou inconnu | `ListerRejetsRepriseGestionnaire` | 404 `integration.reprise.introuvable` |
| Sans `integration.migrer` | `ReglesAccesIntegration` | 403 |

## MCD local
- `REPRISE` (`integration.reprise`) : `locataire_id`, `id` (PK `(locataire_id, id)`, RLS forcée), `nature` (`PORTAGE`), `charge_le`,
  `charge_par` (sujet), `reprises`, `hors_profondeur`, `doublons`, `rejetees` (le nombre de lignes lues en est la somme).
- `REPRISE_REJET` (`integration.reprise_rejet`) : `locataire_id`, `reprise_id`, `ligne` (PK des trois, RLS forcée), `cause` (code
  stable). Clé étrangère `(locataire_id, reprise_id)` → `REPRISE`. Aucune valeur du fichier n'est conservée.
- Types portables (ADR 0039) : `UUID`, `VARCHAR`, `INTEGER`, `TIMESTAMP WITH TIME ZONE` ; aucun `jsonb`.

## Contrat d'API
| Opération | Permission | Réponses |
|---|---|---|
| `GET /api/v1/integration/reprises/gabarit` | `integration.migrer` | 200 `text/csv` (pièce jointe `gabarit-reprise-portages.csv`) |
| `POST /api/v1/integration/reprises/portages` `{contenu, typeIdentifiant, systemeSource, description?: {separateur, colonnes, formatDate}}` | `integration.migrer` | 201 `{id, nature, chargeLe, lues, reprises, horsProfondeur, doublons, rejetees, tauxRejet}` · 400 · 403 |
| `GET /api/v1/integration/reprises?page&taille` | `integration.migrer` | 200 page de rapports |
| `GET /api/v1/integration/reprises/{reprise}/rejets?page&taille` | `integration.migrer` | 200 page de `{ligne, code}` · 404 |

Détail : [`docs/api/openapi.json`](../../../api/openapi.json) ; SLO : [`sli-slo-sla.md`](../../../performance/sli-slo-sla.md).

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 Autorisation au niveau objet | Applicable | Rapports et lignes lus sous la RLS du tenant ; rapport d'un autre tenant → 404 ; patient rapproché dans le tenant ; le port publié `RepriseDePortages` ne fait pas confiance à l'UUID reçu et exige le patient dans le tenant avant toute écriture | `RepriseControllerTest#doitIsolerLesReprisesEtExigerLaPermissionDeMigrer`, `RepriseContrat` (PostgreSQL), `RepriseDePortagesContrat#doitRefuserDansUnTenantLePatientDUnAutreTenant` (doublure et PostgreSQL) |
| API2 Authentification | Applicable | Jeton de session ; tenant inscrit et actif (socle) | socle (`ConfigurationJeton*Test`) |
| API3 Propriétés | Applicable | DTO explicites ; rapport sans aucune valeur du fichier (numéro de ligne et code seulement) | `RepriseControllerTest#doitRapporterLesLignesRejeteesSansValeurDuFichier` |
| API4 Ressources | Applicable | 5 000 lignes et 2 000 000 de caractères au plus par fichier, longueur bornée par champ ; listes paginées (taille bornée par `Pagination`) | `ReprisePortagesDomaineTest`, `RepriseControllerTest` |
| API5 Autorisation par fonction | Applicable | 4 routes sous `integration.migrer` (pilote) ; `denyAll` par défaut ; la reprise crée des portages au nom du pilote, signés de son sujet | `RepriseControllerTest#doitIsolerLesReprisesEtExigerLaPermissionDeMigrer`, `pentest/donnees/matrice-acces.json` |
| API6 Flux sensibles | Applicable | Une reprise est un acte du pilote, borné en volume ; rapport conservé et signé | `RepriseContrat` |
| API8 Configuration | Applicable | Erreurs RFC 9457 sans détail ; aucune trace de pile | socle (`TraitementErreursController`) |
| API9 Inventaire | Applicable | 4 opérations dans l'OpenAPI, la matrice d'accès du pentest et le tableau des SLO | `ContratApiDocumentationTest` |
| Données sensibles (A02, A09) | Applicable | Valeur d'identifiant seulement en paramètre du rapprochement (empreinte) : jamais conservée, journalisée, ni rendue ; contenu non conservé ; `toString()` masqué | `ReprendrePortagesTest`, R-8 |
| Injection (A03) | Applicable | CSV lu par automate (RFC 4180), aucune évaluation ; JPQL paramétré ; formats de date validés par `DateTimeFormatter` | `ReprisePortagesDomaineTest`, `DescriptionRepriseMappeurTest` |
| Injection de formules (CSV) | Applicable | Le gabarit rendu est fixe et fictif ; aucune valeur saisie n'est réexportée | `RepriseControllerTest#doitPublierLeGabaritDesPortages` |
| API7 SSRF, API10 API tierces | Non applicable | Aucun appel sortant | — |

## Plan de tests
- **Unitaires (domaine, 100 %)** : `ReprisePortagesDomaineTest` (description, lecture, profondeur, bilan, agrégat).
- **Application** : `ReprendrePortagesTest` (doublures `RepriseMemoire`, ports voisins fixes), `ReprendrePortageTest` (alerte,
  doublures d'alerte et `CorrespondancesFixes`), `DescriptionRepriseMappeurTest`.
- **Contrat** : `RepriseContrat` contre `RepriseMemoire` et `RepriseRepositoryAdaptateur` (PostgreSQL, Testcontainers).
- **Intégration de bout en bout** : `RepriseControllerTest` (PostgreSQL).
- **Client** : `descriptionReprise.test.ts`, `PageReprise.test.tsx` (axe-core dans chaque état), `IntegrationGatewayHttp.test.ts`.
- **E2E** : `e2e/tests/st47-reprise.spec.ts` et l'entrée de `ecrans.json` (écrits ; exécution en fin de semaine).

## Statut
Implantée pour les **portages** (5 décembre 2026), fusionnée dans develop ; E2E `st47-reprise.spec.ts` et `ecrans.spec.ts` verts aux 4 largeurs (104/104).

- **Livré** : gabarit, reprise au gabarit ou décrite, rapprochement par type d'identifiant, traduction des codes par
  correspondance, rapport sans valeur du fichier, idempotence, profondeur de deux ans, écran UI-91, ADR 0050.
- **À suivre (même mécanisme, une nature par story)** : cas, éclosions et précautions du système maison. Chaque nature ajoute
  une valeur à `NatureReprise`, sa lecture et un port publié d'écriture dans le module propriétaire ; `integration.reprise.nature`
  reçoit une contrainte élargie par un nouveau changeset.
- **Hypothèses en attente du client** : Q-104 (volumes, colonnes réelles du système maison), Q-105 (profondeur), ordre de chargement
  (portages d'abord, ST-28).
- **Revue d'architecture** (5 décembre 2026) : non conforme, corrigée le jour même.
  - Bornes : 2 000 000 de caractères avant l'analyse ; longueur maximale par champ, refusée à la ligne
    (`integration.reprise.valeur-trop-longue`).
  - Transactions : chaque portage est confié à `alerte` dans sa propre transaction (`REQUIRES_NEW`).
  - Typage : patient en `UUID` dans la vue publiée.
  - Tests : `RepriseControllerTest` découpé en un comportement par test.
  - Client : historique dans une région défilable au clavier ; taux selon la langue.
  - Mesure : plan JMeter `perf/plans/st47.jmx` ; lectures en SLO L2.
  - Les points mineurs restés ouverts sont listés dans l'ADR 0050.
- **Exécutés** :
  - tests unitaires, d'application, de contrat et `RepriseControllerTest` sur PostgreSQL : verts ;
  - Vitest `src/integration` : 58/58, ESLint et tsc à 0.
- **Non exécutés** (nuit ou fin de semaine) : tests de pénétration, PIT, Stryker, tir JMeter, suite E2E complète.
