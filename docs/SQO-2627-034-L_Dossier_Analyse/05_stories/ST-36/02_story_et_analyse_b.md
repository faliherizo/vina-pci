# ST-36 b — Ventilations : unité de soins, clientèle de l'unité, tranche d'âge

| Épopée | Modules | Exigences |
|---|---|---|
| Rapports et indicateurs | `analytique` (axes, stratégies, tranches d'âge), `parcours` (port publié `OccupationUnites`, axe `AGE`), `organisation` (clientèle de l'unité, port publié `Clienteles`), `surveillance` (cas par séjour et par jour), client (`analytique`, `organisation`) | A.1.5, A.7.2 ; addenda 03, C-68 / C-69 / Q-76 |

## Récit
En tant que gestionnaire ou conseillère en PCI, je veux ventiler un taux par **unité de soins**, par **clientèle** (pédiatrie,
néonatologie…) et par **tranche d'âge** définie par mon organisation, afin de comparer des populations comparables plutôt qu'une
installation entière.

## Validation au regard du besoin
- **C-68 / C-69 / Q-76 (addenda 03)** : regroupements configurables — tranche d'âge, unité ou secteur, installation ou mission,
  spécialité, type de soins, clientèle ([analyse](../../reponses/06_analyse_addenda_03.md)). ST-36 a livré la mission ; ST-36 b livre
  les trois axes portés par le **séjour**, reportés tant que le module `parcours` était réservé à ST-34.
- **Aucune borne figée** (ADR 0005) : les tranches d'âge sont des bornes du tenant ; la clientèle est une valeur d'un catalogue que le
  tenant **désigne**, comme le type d'installation (MT-04) ; l'unité est celle de la structure du tenant (MT-03).
- **Type de soins** : Q-76 ne le définit pas (ni liste, ni source ADT) ; hors périmètre.

## Hypothèses
| ID | Hypothèse |
|---|---|
| H-1 | Un cas est attribué à l'**unité occupée par son séjour au jour de début du cas** : dernier mouvement effectif (admission ou transfert, non annulé) commencé au plus tard ce jour ; avant l'admission, l'unité d'admission ; après la sortie, la dernière unité. Un cas sans séjour est non attribué. |
| H-2 | Les patients-jours d'une unité se comptent **présence par présence**, selon la convention de ST-03 bis : jour d'arrivée compté, jour de départ non compté ; un transfert le jour J compte J pour l'unité d'arrivée. La somme par unité égale les patients-jours de l'installation. |
| H-3 | La clientèle d'un cas est celle de l'unité retenue (H-1) ; le taux d'une clientèle pool ses unités (somme des cas / somme des patients-jours). Une unité sans clientèle, ou dont la clientèle n'est plus dans le catalogue désigné : cas non attribués, patients-jours au seul taux global. |
| H-4 | Les tranches d'âge se définissent par leurs **âges de début** (1 à 12, de 0 à 150, strictement croissants) ; chaque tranche s'arrête la veille de la suivante, la dernière est ouverte (`65+`). Un âge sous la première borne, ou inconnu, est non attribué. L'âge retenu est l'**âge à l'admission** (ST-20). |
| H-5 | Les trois axes exigent une installation et un indicateur rapporté aux **patients-jours** (seuls les séjours portent une unité ou un âge) ; un indicateur rapporté à une exposition est refusé (422), comme pour les axes de séjour de ST-16 b. |

## Décision de conception
- **Extension par ajout (OCP)** : trois stratégies autonomes (`VentilationParUniteGestionnaire`, `VentilationParClienteleGestionnaire`,
  `VentilationParTrancheAgeGestionnaire`) ajoutées à la table `StrategiesAutonomes` de `ConfigurationAnalytique` ; aiguillage inchangé.
- **Unité** : nouveau port publié `parcours.application.port.OccupationUnites` (vues neutres `SejourJourVue`, `PresenceUniteVue`) ;
  calcul dans le domaine du parcours (`Occupation`, pur) ; adaptateur JPA (`SejourDepot`, JPQL portable, lots de 1 000 séjours). Les
  cas par séjour et par jour viennent de `surveillance` (`StatistiquesCas.parSejourEtJour`).
- **Clientèle** : `organisation.unite.clientele_id` et `organisation.parametre_organisation.catalogue_clienteles_id` (changeset
  `pci:organisation:006-clientele-unite`), port publié `Clienteles`, routes de désignation et d'attribution.
- **Tranche d'âge** : axe `AGE` de `VentilationSejours` (âge à l'admission) regroupé par les bornes du tenant
  (`analytique.parametre_ventilation`, changeset `pci:analytique:004-tranches-age`, Spring Data JPA) ; clé triable `%03d`, code lisible
  `18-64` / `65+` mis en forme par le client.
- **Correctif de persistance (première forme normale, 5 décembre 2026, branche `fix/bornes-age-normalisees`)** : la liste texte
  `parametre_ventilation.bornes_age` (bornes séparées par des virgules) est remplacée par la table `analytique.borne_tranche_age`
  (`locataire_id`, `rang` 1 à 12, `borne` 0 à 150 ; clé primaire `(locataire_id, rang)`, unicité `(locataire_id, borne)`, clé
  étrangère vers `parametre_ventilation`, RLS forcée, `DELETE` accordé pour la réécriture de la collection par Hibernate).
  Changesets `pci:analytique:005-bornes-tranche-age` (table et isolation), `006-reprise-bornes-tranche-age` (reprise des bornes
  existantes, RLS levée dans la transaction de migration ; `string_to_array … WITH ORDINALITY`, propre au changelog de PostgreSQL,
  ADR 0039) et `007-retrait-bornes-age-texte` (retrait de la colonne, rollback qui la reconstitue). `ParametreVentilationJpa` porte les
  bornes en `@ElementCollection` ordonnée (`@OrderColumn rang`, base 1) ; la liste est remplacée, jamais modifiée sur place, pour que
  Hibernate supprime puis réinsère les lignes sans heurter l'unicité. Domaine, application et API inchangés.
- Options écartées : (a) bornes figées (0-17, 18-64, 65+) — contraire à l'ADR 0005 ; (b) unité de **l'admission** pour tout le séjour —
  fausse le dénominateur dès le premier transfert ; (c) lecture des tables `parcours` depuis l'analytique — viole l'isolation (règle 5) ;
  (d) attribution à l'unité **au jour de la déclaration** — le jour de début du cas est celui que retiennent les définitions de
  surveillance (ST-02). **Aucun ADR** : les décisions structurantes (désignation de catalogue, ADR 0005 ; ventilation par attribution,
  ADR 0027 ; stratégies autonomes, ST-36) existent ; ST-36 b les applique.

## Règles vérifiables
| ID | Règle | Test |
|---|---|---|
| R-1 | L'axe `UNITE` attribue chaque cas à l'unité occupée au jour de son début (H-1) ; une ligne par unité (clé = identifiant, code et nom de l'unité ; unité inconnue de l'installation : son identifiant pour code). | `OccupationTest` (7 tests) ; `OccupationUnitesContrat.doitRendreLUniteOccupeeAuJourDemande`, `doitIgnorerUnTransfertAnnule` (doublure **et** adaptateur JPA) ; `VentilationAxesSejourAnalytiqueTest.doitVentilerParUniteSelonLUniteOccupeeAuJourDuCas`, `doitNommerParSonIdentifiantUneUniteInconnueDeLInstallation` ; `AnalytiqueControllerTest.doitVentilerParUniteDeSoinsOccupeeAuJourDuCas` |
| R-2 | Patients-jours par unité, présence par présence (H-2), bornés à la période et à l'installation. | `OccupationTest.doitCompterLesJoursDeChaquePresenceSansLeJourDeFin`, `doitBornerLesJoursALaPeriodeEtOmettreUneUniteSansJour`, `doitCompterUnePresenceEnCoursJusquALaFinDeLaPeriode`, `doitCompterLeJourDUnTransfertPourLUniteDArrivee` ; `OccupationUnitesContrat.doitCompterLesPatientsJoursParUniteSurLaPeriodeEtLInstallation` |
| R-3 | Cas par séjour et par jour de début, aux états de la formule (SQL portable, ADR 0039). | `StatistiquesCasAdaptateurTest.doitCompterLesCasParSejourEtParJourDeDebut` ; `PortabiliteSgbdTest` |
| R-4 | L'axe `CLIENTELE` regroupe les unités par leur clientèle (taux poolé) ; unité sans clientèle ou clientèle hors catalogue : cas non attribués (H-3). | `VentilationAxesSejourAnalytiqueTest.doitVentilerParClienteleEnPoolantSesUnites` ; `AnalytiqueControllerTest.doitVentilerParClienteleAttribueeALUnite`, `doitLaisserNonAttribuesLesCasDUneUniteSansClientele` |
| R-5 | Le tenant désigne le catalogue des clientèles (catalogue inconnu : 400 `catalogueClientelesId`) ; la désignation des types d'installation est inchangée. | `ParametresOrganisationTest.doitDesignerLeCatalogueDesClientelesSansToucherAuxTypes`, `doitRefuserUnCatalogueDesClientelesInconnu`, `doitRetirerLaDesignationDuCatalogueDesClienteles` ; `ParametresOrganisationContrat` ; `ClientelesControllerTest.doitRelireLeCatalogueDesClientelesDesigne` |
| R-6 | Une unité reçoit une clientèle **en vigueur** du catalogue désigné, ou aucune ; sinon 400 `clienteleId` ; unité inconnue ou hors portée : 404 ; autre tenant : 404. | `ClientelesUnitesTest` (6 tests) ; `InstallationRepositoryContrat.doitRelireLaClienteleAttribueeAUneUnite`, `doitRetirerLaClienteleDUneUnite` ; `ClientelesControllerTest.doitAttribuerPuisRetirerLaClienteleDUneUnite`, `doitRefuserUneClienteleHorsDuCatalogueDesigne`, `doitIsolerLUniteDUnAutreTenant` |
| R-7 | Tranches d'âge du tenant : 1 à 12 bornes de 0 à 150, strictement croissantes, sinon 400 `bornes` ; relues telles quelles ; isolées par tenant. | `TranchesAgeTest` (5 tests) ; `TranchesAgeRepositoryContrat` (doublure **et** adaptateur JPA, dont `doitDecalerLesBornesSansHeurterLUnicite`) ; `TranchesAgeRepositoryAdaptateurTest.doitRangerUneBorneParLigneDansLOrdre` ; `AnalytiqueControllerTest.doitRelireLesTranchesAgeDefinies`, `doitRefuserDesBornesInvalides` |
| R-8 | L'axe `TRANCHE_AGE` range l'âge à l'admission dans les tranches (H-4) : une ligne par tranche, triée par âge ; âge sous la première borne : non attribué. | `VentilationAxesSejourAnalytiqueTest.doitRegrouperLesAgesDansLesTranchesDuTenant` ; `VentilationSejoursContrat.doitRendreLAgeALAdmissionCommeValeurDeLAxe`, `doitCompterLesPatientsJoursParAgeALAdmission` ; `AnalytiqueControllerTest.doitVentilerParTrancheAgeDefinieParLeTenant` |
| R-9 | Sans tranches définies, la ventilation par tranche d'âge est refusée (422 `analytique.ventilation.tranches-age-non-definies`). | `VentilationAxesSejourAnalytiqueTest.doitRefuserLaVentilationParTrancheAgeSansTranchesDefinies` ; `AnalytiqueControllerTest.doitRefuserLaVentilationParTrancheAgeAvantLaDefinitionDesTranches` |
| R-10 | Les trois axes exigent une installation (400) et un dénominateur en patients-jours (422) ; indicateur inconnu : 404. | `VentilationAxesSejourAnalytiqueTest.doitExigerLInstallationPourLesAxesDeSejour`, `doitRefuserUnIndicateurRapporteAUneExposition`, `doitRendreVideUnIndicateurInconnu` |
| R-11 | Permissions : lire les tranches et ventiler = `analytique.lire` ; définir les tranches = `analytique.administrer` ; clientèles = `organisation.lire` / `organisation.administrer` ; chaque écriture est journalisée (MT-05). | `AnalytiqueControllerTest.doitReserverLaDefinitionDesTranchesAgeAuxAdministrateurs` ; `ClientelesControllerTest.doitExigerLaPermissionDAdministrer`, `doitExigerLaPermissionDAdministrerPourDesignerLesClienteles` ; `JournalConfigurationArchitectureTest` |
| R-12 | Interface : axes « Unité de soins », « Clientèle », « Tranche d'âge » ; tranches libellées « 18 à 64 ans », « 65 ans et plus » ; modale des tranches d'âge (Indicateurs) ; catalogue des clientèles (paramètres de la structure) ; clientèle par unité (modale des unités) ; fr-CA / en-CA ; WCAG 2.2 AA. | `PageRapports.test.tsx` (3 tests ST-36 b, axe-core) ; `PageIndicateurs.test.tsx` (4 tests) ; `PageInstallations.test.tsx` (6 tests) ; `libelleAnalytique.test.ts` ; E2E `st36b-axes-ventilation.spec.ts` |

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un séjour passé de l'urgence à la pédiatrie, **lorsque** je ventile par unité, **alors** un cas du 2 mars compte à l'urgence, un cas du 6 mars à la pédiatrie, et chaque unité a ses propres patients-jours. |
| CA-2 | **Étant donné** la pédiatrie rangée dans la clientèle « Pédiatrie », **lorsque** je ventile par clientèle, **alors** j'obtiens le taux de la clientèle et les cas des unités sans clientèle sont non attribués. |
| CA-3 | **Étant donné** les tranches 0, 18, 65 définies par mon organisation, **lorsque** je ventile par tranche d'âge, **alors** une admission à 70 ans compte dans « 65 ans et plus ». |
| CA-4 | **Étant donné** aucune tranche définie, **alors** la ventilation par tranche d'âge m'invite à les définir. |
| CA-T | Les unités, clientèles, séjours et tranches d'un autre tenant ne sont jamais lus (ports filtrés par tenant, RLS forcée). |

## Conception
- `parcours` : `AxeSejourVue.AGE` (`VentilationSejoursSql`) ; `domaine.service.Occupation` ; `application.port.OccupationUnites`,
  `application.vue.SejourJourVue`, `PresenceUniteVue` ; `infrastructure.persistance.enregistrement.MouvementSejourEnregistrement`,
  requêtes JPQL de `SejourDepot`, `OccupationUnitesAdaptateur`.
- `surveillance` : `StatistiquesCas.parSejourEtJour`, `application.vue.CompteSejourJourVue`.
- `organisation` : `Unite.clientele`, `ParametresOrganisation.catalogueClienteles`, `ClienteleId`, `UniteIntrouvable` ; commandes
  `DesignerCatalogueClientelesCommande`, `AttribuerClienteleCommande` ; requête `ListerClientelesRequete` ; port publié `Clienteles`
  (`ClienteleVue`) ; `InstallationLecture.unites(LocataireId, InstallationVue)` (méthode par défaut, pour les modules qui ne connaissent
  pas `InstallationId`).
- `analytique` : `AxeVentilation.UNITE`, `CLIENTELE`, `TRANCHE_AGE` ; `TranchesAge`, `TrancheAge`, `TranchesAgeRepository` ;
  `TauxGlobalSejourGestionnaire`, `AttributionUnitesGestionnaire`, trois stratégies ; `DefinirTranchesAgeGestionnaire`,
  `LireTranchesAgeGestionnaire` ; `ParametreVentilationJpa`, `ParametreVentilationDepot`, `TranchesAgeRepositoryAdaptateur`.
- API : `GET /api/v1/installations/clienteles`, `POST /api/v1/installations/parametres/clienteles`,
  `PUT /api/v1/installations/{id}/unites/{uniteId}/clientele`, `GET` et `POST /api/v1/analytique/tranches-age` ; règles d'accès,
  matrice de pentest, lignes SLO, OpenAPI régénérée. Messages `analytique.ventilation.tranches-age-non-definies`,
  `analytique.tranches-age.bornes-invalides`, `organisation.unite.clientele-inconnue`, `organisation.unite.introuvable` (fr-CA, en-CA).
- Client : `AxeVentilation` += `UNITE`, `CLIENTELE`, `TRANCHE_AGE` ; `trancheAge`, `lireBornes` ; `ModaleTranchesAge` (bouton
  « Tranches d'âge » de la page Indicateurs) ; catalogue des clientèles dans `ModaleParametresOrganisation` ; clientèle par unité dans
  `ModaleUnites` ; maquette **UI-86**.

## Sécurité (OWASP API 2023)
| Risque | Traitement |
|---|---|
| API1 (BOLA) | Tenant du jeton ; unités, séjours, cas et tranches lus par des ports filtrés par tenant (RLS forcée, `PorteeLocataire`) ; unité d'un autre tenant → 404 (R-6) ; installation hors portée → 404 (`PorteeUtilisateur`). |
| API2 (authentification) | Jeton exigé, aucune route anonyme. |
| API3 (propriétés) | Réponses sans renseignement personnel : identifiants d'unité et de clientèle, codes, libellés, comptes agrégés ; l'âge n'apparaît qu'agrégé par tranche. |
| API4 (ressources) | Au plus 12 bornes ; mouvements lus par lots de 1 000 séjours ; référentiels bornés à 200 (unités, clientèles) ; période ≤ 366 jours. |
| API5 (fonctions) | Écritures réservées à `analytique.administrer` / `organisation.administrer`, déclarées dans `ReglesAcces*` ; le reste `denyAll`. |
| API6, API7, API10 | Sans objet : aucun flux métier sensible, aucune URL sortante, aucune API tierce consommée. |
| API8 (configuration) | Erreurs RFC 9457 sans détail interne ; écritures journalisées (MT-05). |
| API9 (inventaire) | Cinq routes ajoutées à l'OpenAPI, à la matrice d'accès et au document des SLO. |
| Injection | JPQL paramétré, SQL paramétré des modules en `JdbcClient` sans construction nouvelle ; bornes en entiers validés. |

## Hors périmètre
- Axe **type de soins** (non défini par Q-76).
- Croisement des nouveaux axes avec les périodes financières : la route `…/ventilation/periodes` les accepte par les stratégies autonomes
  (comme la mission), sans test dédié à ST-36 b.
- Export du taux ventilé (l'export reste celui du taux global, ST-16 b').
- Unité tirée du **séjour au jour de la déclaration** ou de l'**emplacement** (chambre, lit) : l'unité du mouvement suffit à C-68.

## Statut
**Réalisée** le 4 décembre 2026 sur `feature/st36b-axes-ventilation` (portes complètes non exécutées : voir ci-dessous).

| Porte | Résultat |
|---|---|
| Serveur, tests ciblés (parcours, surveillance, organisation, analytique, `ArchitectureTest`, `ResidenceTest`, `ConventionsTestsTest`, `JournalConfigurationArchitectureTest`, `MessagesPariteTest`, `PortabiliteSgbdTest`, `ContratApiDocumentationTest`) | 269 tests, 0 échec ; puis `VentilationAxesSejourAnalytiqueTest` (10), `IntegrationControllerTest` (25), `ConventionsTestsTest` : 0 échec ; Checkstyle 0 ; `openapi.json` régénérée |
| JaCoCo (64 classes de production touchées, tests ciblés) | 599 / 602 lignes, 77 / 78 branches ; deux classes sous 96 % corrigées ensuite (`AttributionUnitesGestionnaire` : test du refus au-delà de 20 000 séjours ; `UniteVue` : constructeur secondaire retiré), non remesurées |
| Client (`eslint src`, `tsc`, `vitest` sur `analytique`, `organisation`, `commun/i18n`) | 0 erreur ; 125 tests, 0 échec ; fichiers touchés à 100 % des lignes, branches ≥ 95 % (hors `use…Gateway`, inchangés) |
| E2E `st36b-axes-ventilation` (3 tests) et `ecrans` (Indicateurs, Installations et unités, Rapports) aux 4 largeurs | 48 / 48 réussis, sur une pile isolée (API 8096, client 5186, base `pci_st36b` supprimée ensuite) |
| Suite E2E complète, `mvn verify` complet, PIT, Stryker, JMeter | **Non exécutés** (poste partagé, cadence des tests lourds) |

### Correctif « bornes d'âge normalisées » (5 décembre 2026, `fix/bornes-age-normalisees`)
Revue d'architecture : `parametre_ventilation.bornes_age` n'était pas en première forme normale. **Corrigé** (voir Conception).

| Porte | Résultat |
|---|---|
| Changesets 005 à 007 et rollback de 007, sur une base jetable, propriétaire **non superutilisateur** (RLS forcée) | Reprise exacte de deux tenants (3 et 12 bornes), RLS forcée rétablie sur les quatre tables, colonne reconstituée par le rollback |
| Serveur, tests ciblés (`TranchesAge*`, `AnalytiqueControllerTest`, `VentilationAxesSejourAnalytiqueTest`, `PortabiliteSgbdTest`, `InspectionCatalogueTest`, `ArchitectureTest`, `ResidenceTest`, `ConventionsTestsTest`) | 103 tests, 0 échec ; Checkstyle 0 |
| JaCoCo (classes touchées) | `ParametreVentilationJpa` 10 / 10 lignes ; `TranchesAgeRepositoryAdaptateur` 10 / 10 lignes ; `TranchesAge` 11 / 11 lignes, 18 / 18 branches |
| E2E `st36b-axes-ventilation` à 1 280 px | 3 / 3 réussis, pile isolée (API 8096, client 5186, base `pci_fix_bornes` supprimée ensuite) |
| OpenAPI | Inchangée (aucune route ni DTO touché) |
| Suite E2E complète, autres largeurs, `mvn verify` complet, PIT | **Non exécutés** (poste partagé, cadence des tests lourds) |

### Correctif « lecture des présences bornée » (5 décembre 2026, `fix/anomalies-revue`)
La revue d'architecture a relevé une lecture non bornée (OWASP API4) : `SejourDepot.mouvementsPresents` chargeait en une fois les
mouvements de **tous** les séjours présents sur la période. **Corrigé.**
- `SejourDepot.sejoursPresents` lit les identifiants des séjours présents par pages de 1 000. La pagination se fait par curseur :
  identifiant croissant, et chaque page reprend après le dernier identifiant lu (JPQL portable, `Limit`).
- Les mouvements de chaque page sont lus par `mouvementsDesSejours`, la requête déjà utilisée par `unites`.
- Les patients-jours sont cumulés page après page : la mémoire reste constante quel que soit le volume, et le résultat est
  inchangé.

| Porte | Résultat |
|---|---|
| `OccupationUnitesAdaptateurTest` (dont 1 001 séjours présents, lus sur deux pages, sans perte), `OccupationUnitesMemoireTest`, `PresenceSejoursAdaptateurTest`, `VentilationSejoursAdaptateurTest`, `ArchitectureTest`, `ResidenceTest`, `ConventionsTestsTest` | 58 tests, 0 échec ; Checkstyle 0 |
| JaCoCo | `OccupationUnitesAdaptateur` 37 / 37 lignes, 0 branche manquée |
| Tir JMeter de la ventilation par unité, suite E2E complète, PIT | **Non exécutés** (tirs de nuit) |
