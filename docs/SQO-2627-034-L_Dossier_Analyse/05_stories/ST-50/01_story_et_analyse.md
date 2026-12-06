# ST-50 — Reprise des éclosions du système maison par gabarit CSV ou description des colonnes

| Épopée | Modules | Exigences |
|---|---|---|
| Interopérabilité, migration | `integration` (reprise, cadre commun de ST-47 à ST-49), `eclosion` (port publié de reprise des éclosions), `organisation` et `referentiel` (ports existants) | Réponse C-28 (addenda 02), B.7.18, B.7.11 ; Q-85, Q-104, Q-105, Q-108, Q-109, Q-110 ; EF-005, EF-021 (éclosions), ST-06 ; [ADR 0050](../../../adr/0050-reprise-du-systeme-maison-par-gabarit.md) (complément ST-50), [ADR 0053](../../../adr/0053-origine-reprise-du-cas-de-surveillance.md) (principe de l'origine « reprise ») |

## Récit
En tant que pilote du système de prévention des infections, je veux charger dans la plateforme les éclosions consignées dans le
système maison « Service de protection des infections », à partir du gabarit CSV publié avec la solution ou d'un fichier dont je
décris les colonnes, afin que l'historique des éclosions (registre, fiche, numérotation) reste continu après la mise en service,
sans saisie manuelle et sans qu'aucune alerte, notification ni transmission n'en découle.

## Validation au regard du besoin
- **C-28 (addenda 02)** : le système maison est repris par un fichier CSV ; **Q-85** : ses colonnes ne sont pas connues. Même
  réponse que ST-47 à ST-49 (**Q-104**) : **gabarit publié** et **description des colonnes** saisie par le pilote.
- **B.7.18** : la reprise est relançable ; un même fichier rechargé ne crée aucun doublon.
- **B.7.11, Q-105** : profondeur de **2 ans**. Comme un portage ou une précaution, une éclosion a une fin : une éclosion **clôturée
  depuis plus de 2 ans** est hors profondeur ; une éclosion **encore ouverte** est toujours reprise, quelle que soit sa date de
  début ; une éclosion clôturée depuis moins de 2 ans est reprise même si elle a débuté avant.
- **Même mécanisme que ST-47 à ST-49** (ADR 0050) : `integration` lit et rend compte ; `eclosion` traduit les codes, applique ses
  invariants et décide du doublon, par un port publié. Une nature de plus (`NatureReprise.ECLOSION`), sans nouvelle table
  d'intégration : la contrainte de `integration.reprise.nature` est élargie par un nouveau changeset (`reprise-004`).
- **Une éclosion n'a pas de patient** : le cadre commun ne rapproche aucun patient ; seul le système source est exigé. Le type
  d'identifiant n'est donc pas demandé pour cette nature (il est ignoré s'il est fourni).
- **Une éclosion reprise est historique** (décision de cette story, complément de l'ADR 0050 sur le principe de l'ADR 0053) :
  - elle porte son **origine** : le système source (`repris_de`), à côté de l'ouverture signée par le pilote au moment de la
    reprise ; la fiche affiche « Reprise de <système> » ;
  - elle est créée **dans son état** du système maison : clôturée à sa date de fin, ou ouverte ; en **version 0** ;
  - elle ne déclenche **rien** : le module `eclosion` ne publie aucun événement (aucun type d'événement n'existe dans le module, et
    le port n'a aucun publicateur), aucun autre module ne l'écoute ; aucune alerte, aucune notification, aucune transmission. Le
    test d'intégration de l'adaptateur le prouve sur PostgreSQL (CA-8) ;
  - une éclosion reprise **ouverte** se gère ensuite comme toute éclosion (ajustement, rattachement de cas, clôture), dans la portée
    de l'utilisateur : ce sont des actes nouveaux, signés de leur auteur ;
  - une éclosion reprise ouverte **compte dans l'indicateur `ECLOSIONS_OUVERTES`** du tableau de bord (lu à la demande sur le
    registre) : c'est voulu, l'éclosion est bien en cours dans le système maison au moment de la bascule ;
  - **relance après une clôture dans le système maison** : si une éclosion reprise ouverte est ensuite clôturée dans le système
    maison puis le fichier relancé, la ligne (même numéro, même début) est comptée en **doublon** et la clôture **n'est pas
    appliquée** : la reprise ne met jamais à jour une éclosion existante (une mise à jour écraserait des actes faits dans la
    plateforme depuis la reprise). La clôture se fait alors dans la plateforme ; la question **Q-110** demande au client si la
    bascule gèle le système maison (aucune clôture après l'extraction).
- **Signaux de regroupement (ST-06)** : ils sont calculés à la lecture sur les cas non rattachés. La reprise d'une éclosion ne crée
  aucun signal et n'en retire aucun ; elle n'émet donc aucune alerte.
- **Liaison des cas à l'éclosion — non reprise en phase 1** (question **Q-108**) :
  - le gabarit retenu par Q-104 ne décrit pas la liaison, et rien n'indique que le système maison l'exporte ;
  - un cas repris (ST-49) n'a pas d'identifiant externe : le relier exigerait de rapprocher, ligne par ligne, patient, programme et
    date de début, puis de fournir la **justification** obligatoire de chaque rattachement (règle 2 de ST-06), que le système
    maison ne porte pas ;
  - une éclosion reprise ouverte peut recevoir ses cas par le rattachement ordinaire ; une éclosion reprise clôturée garde son
    périmètre, sa période et ses mesures, mais pas sa ligne du temps ni sa courbe épidémique (aucun cas rattaché) ;
  - conséquence connue : les cas repris d'une éclosion historique récente peuvent apparaître dans un signal de regroupement, que
    l'équipe écarte comme aujourd'hui. Si le client confirme un export de la liaison, une story suivante ajoutera une nature
    « rattachements » au même cadre.
- Hypothèses retenues sans réponse :
  - Q-104 : chaque installation touchée est donnée **par son code** dans la plateforme (comme ST-48 et ST-49) ; une éclosion en touche
    au moins une ; plusieurs codes se séparent par `|` dans la même colonne (une valeur qui contient le séparateur du fichier se met
    entre guillemets, RFC 4180) ;
  - Q-109 : le **numéro** du système maison est conservé, tel quel, comme numéro de l'éclosion (règle 4 de ST-06 : unique dans le
    tenant, aucun format figé). Une éclosion du même numéro et du même début est un doublon ; un numéro déjà pris par une autre
    éclosion (autre début) rejette la ligne (`eclosion.numero.deja-utilise`) : la plateforme ne renumérote pas ;
  - les codes de la **catégorie**, de l'**agent** (facultatif) et des **mesures** (facultatives) sont traduits par les
    **correspondances** (MT-04) dans les catalogues désignés par le tenant (ST-06) ; aucune liste n'est figée. Comme pour l'état d'un
    cas repris (ADR 0053), la valeur traduite n'a pas à être **en vigueur** aujourd'hui : la correspondance suffit.
- **Hors de cette story** : liaison des cas (Q-108) ; historique des ajustements (lieux et mesures successifs) — seul le périmètre
  final est repris.

## Ce que le domaine `eclosion` exige (lu dans le code)
| Donnée | Exigence du module | Colonne du gabarit |
|---|---|---|
| Numéro | `NumeroEclosion` : `[A-Za-z0-9._-]{1,30}`, unique dans le tenant (`eclosion_numero_uk`) | `numero` |
| Lieux | `Eclosion.Perimetre#lieux` : au moins une `InstallationRef` du tenant ; à l'ouverture : dans la portée `eclosion.gerer` | `installations` (codes séparés par `\|`) ; **ouvertes pendant l'éclosion** |
| Catégorie | `ValeurRef` du catalogue des catégories désigné (`ParametresEclosion.Designation#categories`), obligatoire | `categorie` (code du système source) |
| Agent | `Optional<ValeurRef>` du catalogue des agents désigné | `agent` (code, facultatif) |
| Mesures | `Eclosion.Perimetre#mesures` : valeurs du catalogue des mesures désigné, ensemble éventuellement vide | `mesures` (codes séparés par `\|`, facultatif) |
| Début | `LocalDate`, non futur | `debut` (`yyyy-MM-dd` au gabarit) |
| Clôture | `Cloture(fin, signature)` : fin ≥ début, non future ; sans fin, l'éclosion est ouverte | `cloture` (date, facultative) |
| Signature | `Signature(auteur, le)` à l'ouverture et à la clôture | — (le pilote, au moment de la reprise) |
| Origine | `Eclosion.Ouverture#reprisDe` : système source, au plus 30 caractères (`SystemeSource`) | — (système source de la reprise) |

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Le pilote (`integration.migrer`) télécharge le **gabarit** des éclosions : en-tête `numero,installations,categorie,agent,mesures,debut,cloture` et deux lignes **fictives**. | `RepriseEclosionsControllerTest#doitPublierLeGabaritDesEclosions`, `RepriseEclosionsDomaineTest#doitPublierUnGabaritFictifQueLaLectureAccepte`, `PageReprise.test.tsx` |
| CA-2 | Un fichier au gabarit, avec le système source choisi, crée une éclosion par ligne valable, ouverte ou clôturée selon le fichier ; elle apparaît au registre et sa fiche affiche « Reprise de <système> ». | `RepriseEclosionsControllerTest#doitRapporterLaRepriseDesEclosionsDuGabarit`, `#doitMontrerLaFicheDeLEclosionRepriseAvecSonOrigine`, `ReprendreEclosionTest`, `ReprendreFichierEclosionsTest`, `PageEclosion.test.tsx`, `mappeurEclosion.test.ts`, E2E `st50-reprise-eclosions` |
| CA-3 | Une **description des colonnes** (séparateur, colonne de chaque donnée, format de date) remplace le gabarit, sans programmation. | `ReprendreFichierEclosionsTest#doitLireUnFichierSelonLaDescriptionDuPilote`, `RepriseEclosionsDomaineTest#doitLireUnFichierDecritAvecDesDatesEtHeures`, `RepriseEclosionsControllerTest#doitReprendreUnFichierDecritParLePilote` |
| CA-4 | Les codes de la catégorie, de l'agent et des mesures sont traduits par les **correspondances du référentiel** (MT-04) dans les catalogues désignés ; chaque installation est trouvée par son code ; un code sans correspondance ou une installation inconnue rejette la ligne. | `ReprendreEclosionTest`, `RepriseDEclosionsContrat` × 2 |
| CA-5 | Le **rapport** est celui de ST-47 : volumes et lignes rejetées par numéro et code stable ; il porte la nature `ECLOSION` et figure à l'historique. | `RepriseEclosionsControllerTest#doitRapporterLesLignesRejeteesParLeurCode` |
| CA-6 | Relancer le même fichier ne crée **aucun doublon** : une éclosion du même numéro et du même début compte comme doublon, qu'elle ait été reprise ou saisie ; un numéro déjà pris par une autre éclosion rejette la ligne. | `RepriseEclosionsControllerTest#doitCompterLesDoublonsALaRelance`, `RepriseDEclosionsContrat#doitCompterCommeDoublonLaMemeEclosionReprise`, `#doitRefuserUnNumeroDejaPrisParUneAutreEclosion` × 2, `EclosionRepositoryContrat#doitReconnaitreUneEclosionDuMemeNumeroEtDuMemeDebut` × 2 |
| CA-7 | Une éclosion **clôturée** depuis plus de 2 ans est **hors profondeur** : comptée, non reprise ; une éclosion ouverte est toujours reprise. | `RepriseEclosionsDomaineTest#doitCompterHorsProfondeurUneEclosionClotureeAvantDeuxAns`, `#doitLireUneEclosionOuverteQuelQueSoitSonDebut`, `ReprendreFichierEclosionsTest#doitCompterChaqueIssueDuFichier` |
| CA-8 | **Aucun effet** : la reprise d'une éclosion ne publie aucun événement ; aucune alerte, notification ni transmission n'en découle ; elle ne rattache aucun cas. | `RepriseDEclosionsAdaptateurTest#doitNePublierAucunEvenementNiRattacherDeCas` |
| CA-9 | Isolation : installations, correspondances, numéro et doublon se cherchent dans le tenant de la reprise ; une installation d'un tenant A n'est jamais reconnue dans un tenant B, qui ne reçoit aucune éclosion ; sans `integration.migrer`, 403. | `RepriseDEclosionsContrat#doitRefuserDansUnTenantLInstallationDUnAutreTenant` (doublure et PostgreSQL), `RepriseEclosionsControllerTest#doitExigerLaPermissionDeMigrer` |
| CA-10 | Page `/administration/reprise` (UI-91) : quatrième nature (éclosions) pour le gabarit et le chargement en modale `<dialog>`, **sans type d'identifiant** ; axe-core à 0 dans chaque état, 4 largeurs, cibles ≥ 44 px. | `PageReprise.test.tsx`, E2E `st50-reprise-eclosions` aux 4 largeurs (modale sans type d'identifiant et fiche avec « Origine », axe-core à chaque étape) et `ecrans` |

## Règles vérifiables
| ID | Règle | Vérification |
|---|---|---|
| R-1 | Une ligne est rejetée pour le premier défaut trouvé, dans cet ordre : valeur obligatoire vide — numéro, installations, catégorie, début — (`integration.reprise.valeur-manquante`), valeur trop longue (`integration.reprise.valeur-trop-longue` : numéro 30, installations 300, codes 100, mesures 1 000, dates 30), date illisible (`integration.csv.date-illisible`), clôture antérieure au début (`integration.reprise.fin-anterieure`). Une liste de codes sans aucun code (`\|` seul) vaut une valeur manquante. | `RepriseEclosionsDomaineTest#doitRefuserUneLignePourSonPremierDefaut` |
| R-2 | Fichier vide, de plus de 5 000 lignes ou de 2 000 000 de caractères, ou dont une colonne désignée manque : refusé en entier (400), lecture commune `LectureReprise`. | `RepriseEclosionsDomaineTest#doitRefuserUnFichierDEclosionsSansUneColonneDuGabarit`, `ReprisePortagesDomaineTest` |
| R-3 | Provenance : système source vide ou de plus de 30 caractères → 400 (`integration.reprise.systeme-source-invalide`), contrôlé par le cadre commun ; aucun type d'identifiant n'est exigé pour cette nature. | `ReprendreFichierEclosionsTest#doitExigerLeSystemeSourceSansTypeDIdentifiant` |
| R-4 | Chaque installation est trouvée par son code dans le tenant (`eclosion.reprise.installation-inconnue`) ; elle doit avoir été **ouverte pendant l'éclosion** — un jour au moins entre le début et la clôture (ou aujourd'hui) — (`eclosion.reprise.installation-fermee`) ; une installation fermée depuis est admise. | `ReprendreEclosionTest`, `RepriseDEclosionsContrat#doitReprendreUneEclosionDansUneInstallationFermeeDepuis` |
| R-5 | Catégorie, agent et mesures résolus par `ValeursCatalogue.resoudre` dans les catalogues désignés : sinon `eclosion.reprise.categorie-sans-correspondance`, `eclosion.reprise.agent-sans-correspondance`, `eclosion.reprise.mesure-sans-correspondance` ; un catalogue non désigné ne résout rien. La valeur n'a pas à être en vigueur aujourd'hui. | `ReprendreEclosionTest` |
| R-6 | Système source vide ou de plus de 30 caractères : `eclosion.reprise.systeme-source-invalide`, contrôlé par `eclosion` lui-même ; numéro invalide : `eclosion.numero-invalide` ; début futur : `eclosion.reprise.debut-futur` ; clôture future : `eclosion.reprise.fin-future` ; clôture avant le début : `eclosion.cloture.fin-anterieure-debut` (invariant de `Eclosion.reprendre`). Les erreurs de validation sont rendues ensemble ; le rapport garde le premier code. | `ReprendreEclosionTest`, `EclosionDomaineTest` |
| R-7 | Ordre des contrôles du port : doublon d'abord (sa clé, numéro et début, se lit sans traduction : une relance reste sans risque même après le retrait d'une correspondance ou la fermeture d'une installation ; ST-49 cherche le doublon après la traduction parce que sa clé contient le programme traduit), puis validation (provenance, numéro, installations, correspondances, dates), puis numéro libre. Doublon = une éclosion du tenant porte déjà ce numéro **et** ce début (reprise ou saisie) : rien n'est créé. Un numéro pris par une éclosion d'un autre début : `eclosion.numero.deja-utilise`. Deux reprises concurrentes du même fichier ne peuvent pas créer deux fois la même éclosion : la contrainte d'unicité `eclosion_numero_uk` (locataire, numéro) refuse la seconde, rejetée en `eclosion.numero.deja-utilise`, comptée en doublon à la relance. | `RepriseDEclosionsContrat#doitCompterCommeDoublonLaMemeEclosionReprise`, `#doitRefuserUnNumeroDejaPrisParUneAutreEclosion`, `EclosionRepositoryContrat#doitReconnaitreUneEclosionDuMemeNumeroEtDuMemeDebut` et ses trois cas négatifs × 2, `ReprendreEclosionTest#doitReconnaitreLeDoublonMemeSansCorrespondanceALaRelance` |
| R-8 | Chaque éclosion est créée dans sa propre transaction (`REQUIRES_NEW`, port `RepriseDEclosions`) : une interruption laisse les éclosions déjà reprises ; la relance les compte comme doublons. | `RepriseDEclosionsAdaptateurTest#doitConserverLEclosionRepriseQuandLaTransactionEnglobanteEchoue` (PostgreSQL) |
| R-9 | Le contenu du fichier n'est ni conservé ni journalisé ; `toString()` de la commande masqué. Le fichier des éclosions ne porte aucun renseignement personnel (ni patient ni identifiant). | `ReprendreFichierEclosionsTest#doitMasquerLeContenuDeLaCommande` |
| R-10 | Une éclosion reprise porte l'origine (système source), l'ouverture signée du pilote au moment de la reprise, la clôture éventuelle signée de même, la version 0 et aucun rattachement ; ouverte, elle se gère ensuite comme toute éclosion. | `EclosionDomaineTest#doitReprendreUneEclosionClotureeDansSonEtatHistorique`, `#doitGererUneEclosionRepriseOuverteCommeUneAutre`, `EclosionRepositoryContrat#doitRelireUneEclosionRepriseAvecSonOrigine` × 2 |

## Conception
- **integration** (ADR 0050, complément ST-50) :
  - domaine : `ChampEclosionReprise` (numéro, installations, catégorie, agent, mesures, début, clôture), `DescriptionReprise.GABARIT_ECLOSIONS`,
    `LectureEclosionsReprises` (dates sans heure ; listes de codes séparés par `|`), `LigneEclosionReprise` (scellée : lue, hors
    profondeur, refusée), `GabaritReprise.eclosions()` ; `NatureReprise.ECLOSION` ;
  - application : `ReprendreFichierEclosionsCommande` + `ReprendreFichierEclosionsGestionnaire` ; le cadre commun reçoit
    `exigerSystemeSource` (provenance sans patient) et `confier` (issue d'une ligne sans patient), que `reprendre` réutilise ;
  - API : `RepriseEclosionsController` — `GET /reprises/eclosions/gabarit`, `POST /reprises/eclosions`.
- **eclosion** :
  - domaine : `SystemeSource` (1 à 30 caractères), `Eclosion.Ouverture#reprisDe` (constructeur à cinq arguments conservé : une
    ouverture saisie n'a pas d'origine reprise), fabrique `Eclosion.reprendre` (état historique : clôture éventuelle, version 0),
    `Eclosion.ouvrir` refuse une ouverture qui porte un système source (`eclosion.origine-incoherente`, erreur de programmation) ;
    `EclosionRepository#existe(locataire, numero, debut)` (doublon) ;
  - application : port publié `RepriseDEclosions`, vues `EclosionReprisVue` et `IssueRepriseEclosionVue`, cas d'utilisation
    `ReprendreEclosionGestionnaire` (doublon, puis traduction, validation, numéro libre) ; `EclosionDetailVue#reprisDe` ;
  - infrastructure : `RepriseDEclosionsAdaptateur` (`infrastructure/publication/adaptateur`, `REQUIRES_NEW`), colonne `repris_de`
    de `EclosionJpa`, changeset `eclosion:003-eclosion-reprise` ;
  - API : `EclosionDetailReponse#reprisDe` (ajout d'un champ facultatif ; opérations inchangées).
- **Client** : quatrième nature de l'écran UI-91 par ses seules données (`NATURES_REPRISE`, `CHAMPS_REPRISE`, `GABARITS_REPRISE`,
  `NATURES_SANS_PATIENT`, ressources HTTP) ; la modale n'affiche pas le type d'identifiant pour les éclosions ; origine « Reprise de
  <système> » sur la fiche d'une éclosion (`PageEclosion`).

## Séquences
**Nominal — reprise des éclosions au gabarit.**
1. Le pilote télécharge le gabarit des éclosions (`GET /reprises/eclosions/gabarit`), le remplit, ouvre la modale « Reprendre des
   éclosions », saisit le système source, joint le fichier.
2. `POST /reprises/eclosions` → `ReprendreFichierEclosionsGestionnaire` : système source vérifié (cadre commun), description résolue
   (gabarit des éclosions), `LectureEclosionsReprises.lire` (lignes, profondeur au jour de l'horloge).
3. Pour chaque ligne lue : `RepriseDEclosions.reprendre` (eclosion) : doublon recherché d'abord (numéro et début lus tels quels),
   puis installations par leur code, catégorie, agent et mesures traduits par correspondance, dates contrôlées, numéro libre exigé ; `Eclosion.reprendre` enregistrée. Aucun
   événement, aucun rattachement.
4. Le rapport (nature `ECLOSION`) est enregistré et rendu (201).

**Erreurs.**
| Cas | Où | Réponse |
|---|---|---|
| Système source invalide, description invalide | cadre commun, `DescriptionReprise`, mappeur | 400 |
| Fichier vide, trop volumineux, colonne absente | `LectureReprise` | 400 |
| Ligne fautive, installation inconnue ou fermée pendant l'éclosion, code sans correspondance, date future, numéro invalide ou déjà pris | ligne | 201, ligne rejetée avec son code |
| Sans `integration.migrer` | `ReglesAccesIntegration` | 403 |

## MCD local
- `integration.reprise.nature` admet `PORTAGE`, `PRECAUTION`, `CAS` et `ECLOSION` (changeset `pci:integration:reprise-004`,
  contrainte supprimée puis recréée, SQL portable — ADR 0039).
- `eclosion.eclosion` : colonne `repris_de VARCHAR(30)` (système source), nulle pour une éclosion ouverte dans la plateforme
  (changeset `pci:eclosion:003-eclosion-reprise`). Le doublon se cherche par `(locataire_id, numero, debut)` : la contrainte
  `eclosion_numero_uk (locataire_id, numero)` en fournit l'index ; aucun index n'est ajouté.

## Contrat d'API
| Opération | Permission | Réponses |
|---|---|---|
| `GET /api/v1/integration/reprises/eclosions/gabarit` | `integration.migrer` | 200 `text/csv` (pièce jointe `gabarit-reprise-eclosions.csv`) |
| `POST /api/v1/integration/reprises/eclosions` `{contenu, systemeSource, description?}` | `integration.migrer` | 201 rapport (`nature` = `ECLOSION`) · 400 · 403 |
| Fiche (`GET /api/v1/eclosions/{id}`) | inchangée | champ facultatif `reprisDe` ajouté à `EclosionDetailReponse` |

Détail : [`docs/api/openapi.json`](../../../api/openapi.json) ; SLO : [`sli-slo-sla.md`](../../../performance/sli-slo-sla.md).

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 Autorisation au niveau objet | Applicable | Aucun UUID reçu du fichier : installations, valeurs de catalogue, numéro et doublon sont cherchés dans le tenant de la reprise seulement (RLS, `PorteeLocataire`) | `RepriseDEclosionsContrat#doitRefuserDansUnTenantLInstallationDUnAutreTenant` (deux tenants complets, doublure et PostgreSQL) |
| API2 Authentification | Applicable | Jeton de session ; tenant inscrit et actif (socle) | socle |
| API3 Propriétés | Applicable | DTO explicites ; rapport sans valeur du fichier ; `reprisDe` = nom du système source saisi par le pilote, sans renseignement personnel | `RepriseEclosionsControllerTest#doitRapporterLesLignesRejeteesParLeurCode` |
| API4 Ressources | Applicable | Bornes communes de ST-47 (5 000 lignes, 2 000 000 de caractères) et longueur par champ (listes bornées à 300 et 1 000 caractères) | `RepriseEclosionsDomaineTest` |
| API5 Autorisation par fonction | Applicable | 2 routes nouvelles sous `integration.migrer` ; `denyAll` par défaut ; le pilote crée des éclosions sans `eclosion.gerer` ni portée d'installation (acte de reprise signé au rapport et sur l'éclosion, ADR 0050) | `RepriseEclosionsControllerTest#doitExigerLaPermissionDeMigrer`, `pentest/donnees/matrice-acces.json` |
| API6 Flux sensibles | Applicable | Reprise bornée ; aucun événement, aucune notification ni transmission | CA-8 |
| API8 Configuration | Applicable | Erreurs RFC 9457 sans détail | socle |
| API9 Inventaire | Applicable | 2 opérations dans l'OpenAPI, la matrice du pentest et le tableau des SLO | `ContratApiDocumentationTest` |
| Données sensibles (A02, A09) | Applicable | Aucun renseignement personnel dans le fichier des éclosions ; contenu jamais journalisé, `toString()` masqué | R-9 |
| Injection (A03) | Applicable | CSV lu par automate, JPQL dérivé paramétré, formats de date validés, numéro validé par motif | `RepriseEclosionsDomaineTest`, `ReprendreEclosionTest` |
| Injection de formules (CSV) | Applicable | Gabarit fixe et fictif | `RepriseEclosionsControllerTest#doitPublierLeGabaritDesEclosions` |
| API7 SSRF, API10 API tierces | Non applicable | Aucun appel sortant | — |

## Plan de tests
- **Unitaires (domaine, 100 %)** : `RepriseEclosionsDomaineTest` (champs, gabarit, lecture, listes, profondeur) ; `EclosionDomaineTest`
  (fabrique `reprendre`, origine, clôture historique, gestion ultérieure, `SystemeSource`).
- **Application** : `ReprendreFichierEclosionsTest` (integration, doublures), `ReprendreEclosionTest` (eclosion).
- **Contrat** : `RepriseDEclosionsContrat` contre le cas d'utilisation sur doublures (`RepriseDEclosionsMemoireTest`) et contre
  l'adaptateur réel sur PostgreSQL (`RepriseDEclosionsAdaptateurTest`), isolation entre deux tenants complets comprise ;
  `EclosionRepositoryContrat` étendu (relecture d'une éclosion reprise, doublon) × 2 ; R-8 (`REQUIRES_NEW`) et CA-8 (aucun événement,
  aucun rattachement) vérifiés sur PostgreSQL.
- **Intégration de bout en bout** : `RepriseEclosionsControllerTest` (PostgreSQL).
- **Client** : `descriptionReprise.test.ts`, `PageReprise.test.tsx` (axe-core dans chaque état), `IntegrationGatewayHttp.test.ts`,
  `EclosionGatewayHttp.test.ts` (lecture de `reprisDe`) et `PageEclosion.test.tsx` (origine reprise, axe-core).
- **E2E** : `e2e/tests/st50-reprise-eclosions.spec.ts` (données `e2e/donnees/st50-reprise-eclosions.json`, dates relatives au jour
  calculées dans `e2e/src/donnees.ts`).

## Statut
Livrée sur la branche `feature/st50-reprise-eclosions` (5 décembre 2026), en attente de revue et de fusion.
- **Serveur (ciblé)** : 334 tests verts (domaine, application, contrat × 2 dont PostgreSQL, contrôleurs ST-47 à ST-50, éclosions,
  `ArchitectureTest`, `ResidenceTest`, `ConventionsTestsTest`, `MessagesPariteTest`, `PortabiliteSgbdTest`) ; `ContratApiDocumentationTest`
  vert après régénération de l'OpenAPI (2 opérations : `gabaritEclosions`, `reprendreEclosions`) ; Checkstyle à 0.
- **Couverture JaCoCo (ciblée)** : 100 % des lignes de chaque classe ajoutée ou touchée ; 100 % des branches du domaine
  (`Eclosion` 14/14, `SystemeSource` 6/6, `LectureEclosionsReprises` 16/16, `DescriptionReprise` 18/18).
- **Client** : 114 tests Vitest verts (`src/integration`, `src/eclosion`, parité i18n de `src/commun/i18n`) ; 100 % des lignes des fichiers touchés (branches de
  `ModaleReprise` à 95 %) ; ESLint et `tsc` à 0.
- **E2E (pile isolée, base jetable)** : ST-50 12/12 aux quatre largeurs (390, 768, 1280, 1680 ; modale sans type d'identifiant et
  fiche avec « Origine » conformes à axe-core à chaque largeur) ; ST-47 à ST-49 7/7 en non-régression à 1280 px ; écran « Reprise
  du système maison » de `ecrans.spec.ts` 12/12 aux quatre largeurs.
- **Corrections de la revue d'architecture** : 239 tests serveur ciblés verts (16 classes, PostgreSQL compris), Checkstyle à 0,
  `Eclosion`, `ReprendreEclosionGestionnaire`, `SystemeSource` et `LectureEclosionsReprises` à 100 % des lignes et des branches ;
  client 114 tests verts, ESLint et `tsc` à 0 (client et E2E).
- **Non exécutés** (cadence des tests lourds) : suite serveur complète, suite E2E complète, PIT, Stryker, tir JMeter `st50`.
