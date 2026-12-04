# ST-34 — Décès lu dans l'ADT, saisie conservée en complément

| Épopée | Modules | Exigences |
|---|---|---|
| Rapports et indicateurs | `integration` (ADT : PID-29, PID-30, PV1-36, PDA-1), `mortalite` (réception, provenance, complément), `referentiel` (désignation, correspondances : inchangé), client (`mortalite`) | A.4.6, A.4.8 ; addenda 03, C-66 / Q-74 |

## Récit
En tant que conseillère ou gestionnaire en PCI, je veux que le décès d'un patient soit **reçu du système d'admission** (date et, s'il
la transmet, cause), sans ressaisie, tout en pouvant **compléter** à la main la cause et l'imputabilité, afin que le rapport de
mortalité (ST-22) repose sur la source officielle et que rien de ce qui est saisi ne soit perdu.

## Validation au regard du besoin
- **C-66 / Q-74 (addenda 03)** : « la date (et la cause) viennent de l'ADT ». Avant ST-34, le décès n'était que **saisi** dans la
  fiche (ST-22, [ADR 0034](../../../adr/0034-module-mortalite.md), hypothèse H-1) ([analyse](../../reponses/06_analyse_addenda_03.md)).
- HL7 v2.5 porte le décès dans **PID-29** (date et heure du décès), **PID-30** (indicateur de décès, `Y`/`N`), **PV1-36** (disposition
  de sortie, table 0112 définie par l'utilisateur) et, s'il est transmis, le segment **PDA** (PDA-1 : cause du décès, CE).
- La valeur « décédé » de PV1-36 est **propre au système source** (Clinibase, SICHELD) : le code n'en fige **aucune** (ADR 0005). Le
  tenant dit quels codes de disposition désignent un décès par ses **correspondances** (MT-04, règle 7), comme ST-33 pour PV1-4.
- La saisie manuelle reste possible (établissement sans ADT, décès hors séjour), et sert à **compléter** un décès reçu.
- **Q-74 reste partielle** : la distinction « mortalité attribuable » / « toutes causes » n'est pas répondue ; ST-34 ne l'invente pas
  (voir hors périmètre).

## Hypothèses
| ID | Hypothèse |
|---|---|
| H-1 | Un message ADT signale un décès si **PID-30 = `Y`**, ou si **PID-29** est renseigné, ou si **PV1-36** a une correspondance en vigueur vers le catalogue que le tenant désigne pour le rôle `mortalite.disposition-deces`. `PID-30 = N` ne retire jamais un décès (le retrait est une décision humaine, tracée). |
| H-2 | La **date** est celle de PID-29 (8 premiers caractères) ; à défaut, pour une sortie (A03), celle de la sortie (PV1-45, sinon EVN-2). Sans l'une ni l'autre (A01, A02, A08 sans PID-29), le décès **n'est pas enregistré** : la date n'est jamais devinée. Une date future est ignorée. |
| H-3 | Le **patient** et l'**installation** sont ceux du **séjour** désigné par PV1-19 (port publié `RepertoireSejours`) : aucun rapprochement d'identité supplémentaire ; séjour inconnu → décès non enregistré (le reste du message est traité comme avant). |
| H-4 | La **cause** reçue est la première répétition de **PDA-1** (libellé, à défaut code), bornée à 250 caractères ; sans PDA, la cause reste à compléter. |
| H-5 | La traduction de PV1-36 se fait **à la réception** (le décès est un agrégat à créer). Une correspondance ajoutée plus tard ne s'applique qu'aux messages suivants (rejeu possible par le CSV ou la source). |
| H-6 | Événements examinés : A01, A02, A03, A08 (ceux qui portent un séjour) ; une annulation (A11, A12, A13) ne retire pas un décès. |

## Décision de conception — priorité entre décès reçu et décès saisi ([ADR 0044](../../../adr/0044-deces-recu-de-l-adt-et-priorite-sur-la-saisie.md))
- **L'ADT fait foi pour la date** : un décès reçu crée le décès s'il n'y en a pas d'actif ; s'il y en a un, la date reçue le remplace.
  Si la date remplacée avait été **saisie** et diffère, elle est **conservée** (`dateSaisieRemplacee`) et affichée : une saisie n'est
  jamais écrasée silencieusement. Une date saisie identique devient « confirmée par l'ADT ».
- **La saisie fait foi pour la cause et l'imputabilité** : une cause reçue (PDA-1) remplit une cause absente ou remplace une cause
  reçue antérieurement ; elle ne remplace **jamais** une cause saisie. L'imputabilité d'un décès reçu est « indéterminée » jusqu'à la
  revue de mortalité.
- **Provenance tracée** par élément : origine de la date (`SAISIE`, `INTERFACE`), origine de la cause, date saisie remplacée,
  dernière modification (auteur, moment ; l'auteur d'une réception est `hl7:<système source>`).
- **Compléter** (`POST …/deces/{deces}/complement`, permission `mortalite.declarer`) : cause et imputabilité d'un décès actif, reçu ou
  saisi, sans toucher à la date. Une nouvelle **déclaration** reste refusée (409) tant qu'un décès est actif.
- Options écartées : (a) la saisie prime sur tout — contraire à C-66 ; (b) l'ADT écrase tout — perd la revue de mortalité ;
  (c) deux décès parallèles (reçu, saisi) réconciliés à l'écran — double compte possible dans le rapport et règle H-2 de ST-22 rompue ;
  (d) traduire PV1-36 à la lecture (ADR 0027) — il faudrait conserver la disposition de chaque sortie et recalculer les décès à chaque
  rapport.

## Règles vérifiables
| ID | Règle | Test |
|---|---|---|
| R-1 | L'ADT lit PID-29 (date, 8 premiers caractères ; malformée → message illisible), PID-30 (`Y` seulement), PV1-36 (première composante, ≤ 20) et PDA-1 (première répétition, libellé sinon code, ≤ 250) ; champs absents → absents. | `AnalyseurHl7Test.doitLireLeDecesTransmis`, `doitLaisserLeDecesVideSansChampsDeDeces`, `doitRefuserUneDateDeDecesMalformee`, `doitRetenirLeCodeDeLaCauseSansLibelleEtBornerLaDisposition`, `doitIgnorerUnSegmentPdaSansCause` ; `DecesTransmisTest` |
| R-2 | Le décès transmis est signalé à `mortalite` avec le patient et l'installation **du séjour** (PV1-19), le système source du connecteur et, pour un A03, la date de sortie ; aucun signal sans champ de décès, sans séjour connu, ni pour une annulation. | `RecevoirMessageTest.doitSignalerLeDecesDuSejourAuModuleMortalite`, `doitSignalerLeDecesSansDateDeSortieHorsDUnA03`, `doitIgnorerLeDecesDUnSejourInconnu`, `doitNeRienSignalerSansChampDeDeces`, `doitTraiterUnA08QuiNePorteQueLeDeces` |
| R-3 | Le décès est retenu si PID-30 = `Y`, si PID-29 est présent, ou si PV1-36 a une correspondance vers le catalogue désigné pour `mortalite.disposition-deces` ; sans désignation ni correspondance (y compris le même code d'un autre système), la disposition seule n'est jamais un décès. Aucune valeur figée. | `RecevoirDecesTest.doitRetenirLIndicateurAvecLaDateDeSortie`, `doitRetenirLaDateDeDecesSansIndicateur`, `doitRetenirLaDispositionTraduiteParLaCorrespondance`, `doitIgnorerUneDispositionSansCorrespondanceOuDUnAutreSysteme`, `doitIgnorerUneDispositionSansCatalogueDesigne`, `doitIgnorerUneDispositionSansAucunChampDeDeces` ; `DecesAdtControllerTest.doitRetenirLaDispositionDeSortieTraduiteParLeTenant`, `doitIgnorerUneDispositionSansCorrespondance` |
| R-4 | Date : PID-29, sinon date de sortie ; aucune → rien n'est enregistré ; date future → ignorée. | `RecevoirDecesTest.doitRetenirLIndicateurAvecLaDateDeSortie`, `doitIgnorerUnDecesSansDate`, `doitIgnorerUneDateFutureSansSeRabattreSurLaSortie` |
| R-5 | Sans décès actif, un décès reçu est créé : origine `INTERFACE`, imputabilité indéterminée, cause reçue ou absente, auteur `hl7:<système>`. | `DecesProvenanceTest.doitRecevoirUnDecesDeLInterface`, `doitTracerUneCauseRecueALaCreation`, `doitTracerLaSaisieALaDeclaration` ; `RecevoirDecesTest.doitCreerLeDecesRecu` ; `DecesContrat.doitRelireUnDecesRecuSansCause` (doublure et JPA) ; `DecesAdtControllerTest.doitCreerLeDecesRecuDeLADT` |
| R-6 | Décès actif : la date reçue fait foi ; une date **saisie** différente est conservée comme « date saisie remplacée » ; un message identique est sans effet (idempotence). | `DecesProvenanceTest.doitConserverLaDateSaisieRemplaceeParLADT`, `doitConfirmerUneDateSaisieIdentique`, `doitEtreSansEffetSurUnMessageIdentique`, `doitRemplacerUneDateRecueParLaPlusRecenteSansLaTracerCommeSaisie`, `doitGarderLaDateSaisieRemplaceeAUneReceptionSuivante` ; `RecevoirDecesTest.doitRemplacerLaDateSaisieEnLaConservant`, `doitEtreSansEffetSurUnSignalementRepete` ; `DecesContrat.doitConserverLaProvenanceDUnDecesSaisiPuisRecuDeLADT` ; `DecesAdtControllerTest.doitFaireFoiPourLaDateEnConservantLaSaisie` |
| R-7 | Une cause reçue remplit une cause absente ou remplace une cause reçue ; elle ne remplace jamais une cause saisie. | `DecesProvenanceTest.doitCompleterUneCauseAbsenteParLaCauseRecue`, `doitIgnorerUneCauseRecueIdentique`, `doitGarderLaCauseSaisieMalgreUneCauseRecue` |
| R-8 | Compléter : décès du patient dans la portée (sinon 404), cause requise (≤ 250) et imputabilité connue (toutes les erreurs ensemble), décès retiré → 422 ; la date est inchangée ; origine de la cause `SAISIE`. | `CompleterDecesTest.doitCompleterLaCauseEtLImputabiliteDUnDecesRecu`, `doitSignalerToutesLesErreursDuComplementEnsemble`, `doitRefuserUneCauseTropLongueEtUneImputabiliteInconnue`, `doitTraiterCommeIntrouvableLeDecesDUnAutrePatient`, `doitRefuserLeComplementHorsPortee`, `doitRefuserDeCompleterUnDecesRetire` ; `DecesProvenanceTest.doitCompleterLaCauseEtLImputabiliteSansChangerLaDate`, `doitRefuserDeCompleterUnDecesRetire`, `doitRefuserDeRecevoirDeNouveauUnDecesRetire` ; `DecesAdtControllerTest.doitCompleterUnDecesRecu` |
| R-9 | La fiche et le rapport exposent l'origine de la date et de la cause, la date saisie remplacée et la dernière modification ; une cause absente s'affiche « à compléter ». | `DecesMappeurTest.doitExposerLaProvenanceDUnDecesRecuSansCause`, `doitLaisserVideLaModificationDUnDecesSaisi` ; `PageDecesPatient.test.tsx`, `PageRapportMortalite.test.tsx`, `MortaliteGatewayHttp.test.ts` |
| R-10 | Sécurité : `mortalite.declarer` pour compléter ; tenant du jeton (RLS) ; un décès d'un autre tenant → 404 ; aucune cause dans un journal ni un `toString()`. | `DecesAdtControllerTest.doitSignalerLesErreursDuComplementEtExigerLaPermission` ; `RecevoirDecesTest.doitIgnorerLaDesignationDUnAutreTenant` ; `DecesTransmisTest.doitMasquerLaCause` ; `DecesMappeurTest` (masquage de la demande) |
| R-11 | Interface : origine affichée en toutes lettres, modale `<dialog>` « Compléter », textes fr-CA et en-CA, WCAG 2.2 AA. | `PageDecesPatient.test.tsx` (axe-core dans chaque état) ; parité i18n ; E2E `st22-mortalite.spec.ts` |

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un séjour connu, **lorsqu'**un A03 porte PID-29 = `20261103` et PID-30 = `Y`, **alors** la fiche montre un décès du 3 novembre « reçu de l'ADT », cause à compléter, imputabilité indéterminée. |
| CA-2 | **Étant donné** la correspondance `CLINIBASE` / `20` → `DECEDE` du catalogue désigné pour `mortalite.disposition-deces`, **lorsqu'**un A03 porte PV1-36 = `20` sans PID-29, **alors** le décès est enregistré à la date de sortie ; avec PV1-36 = `01` (sans correspondance), rien n'est enregistré. |
| CA-3 | **Étant donné** un décès saisi au 2 novembre, **lorsque** l'ADT transmet le 3 novembre, **alors** la date devient le 3 novembre (origine ADT), la fiche indique « date saisie remplacée : 2 novembre », la cause saisie est conservée. |
| CA-4 | **Étant donné** un décès reçu sans cause, **lorsque** la conseillère le complète (cause, imputabilité « attribuable »), **alors** la date reste celle de l'ADT et le rapport compte le décès parmi les attribuables. |
| CA-T | Les correspondances, désignations et décès d'un autre tenant ne sont jamais utilisés. |

## Conception
- `integration` : `DecesTransmis` (domaine, valeur) lu par `AnalyseurHl7.deces` ; `MessageAdt.deces` ; `TraitementDecesGestionnaire`
  (séjour par `RepertoireSejours.parNumero`, signal par le port publié `EnregistrementDeces`) appelé par `TraitementAdtGestionnaire`
  après A01, A02, A03, A08 ; un A08 qui ne porte que le décès est `TRAITE` s'il change quelque chose.
- `mortalite` : port publié `application.port.EnregistrementDeces` (vue neutre `DecesSignaleVue`), adaptateur
  `infrastructure.publication.adaptateur.EnregistrementDecesAdaptateur` ; `RecevoirDecesGestionnaire` (désignation
  `mortalite.disposition-deces`, `ValeursCatalogue.resoudre`) ; `CompleterDecesGestionnaire` ; agrégat `Deces` : `Constat.cause`
  facultative, `Origine` (provenance de la date et de la cause, date saisie remplacée), dernière modification ; colonnes
  `origine_date`, `origine_cause`, `date_saisie_remplacee`, `modifie_par`, `modifie_le`, `cause` facultative (changeset
  `mortalite:002-provenance`, nouveau fichier `schema-002.sql`) ; JPA (ADR 0009), aucun SQL propre à PostgreSQL ajouté.
- API : `POST /api/v1/patients/{patient}/deces/{deces}/complement` (204) ; `DecesReponse` porte `origine` ; `cause` peut être nulle.
- Client : fiche « Décès » (origine de la date et de la cause, date saisie remplacée, bouton « Compléter » en modale `<dialog>`) ;
  rapport : cause « à compléter » et origine de la date (maquette UI-84).
- Démonstration : catalogue fictif `disposition-deces` (`DECEDE`), correspondance `CLINIBASE` / `20`, désigné pour le tenant fictif
  (changeset `referentiel:demo-st34-dispositions-deces`, nouveau fichier `demo-dispositions-deces.sql`, contexte `demo`).

## Sécurité (OWASP API 2023)
- API1 : tenant du jeton, RLS forcée sur `mortalite.deces` ; décès d'un autre tenant ou hors portée → 404. API3 : la réponse
  n'ajoute que la provenance. API5 : la nouvelle route exige `mortalite.declarer`. Aucune cause dans un journal, une URL ou un
  `toString()` (`DecesTransmis`, `DecesSignaleVue`, `ComplementDecesDemande`).

## Hors périmètre
- **Q-74, partie non répondue** : mortalité « attribuable » ou « toutes causes » — le rapport garde les totaux de ST-22 (décès,
  associés, attribuables) ; aucun nouvel indicateur n'est inventé.
- Retrait automatique d'un décès sur `PID-30 = N` ou sur annulation de sortie (A13) : le retrait reste humain. Un décès reçu puis
  retiré à tort est **recréé** si la source le transmet de nouveau : la correction se fait à la source.
- Nomenclature de la cause (CIM-10 de PDA-1) : conservée en texte, comme ST-22 (H-4).
- Colonne « date de décès » du CSV d'historique (ST-29) : non retenue, voir le bilan.

## Statut
Réalisée le 4 décembre 2026 sur `feature/st34-deces-adt`.

| Porte | Résultat |
|---|---|
| Serveur, tests ciblés (`mortalite`, `integration`, `ReadmissionsControllerTest`, `ArchitectureTest`, `ResidenceTest`, `ConventionsTestsTest`, `PortabiliteSgbdTest`, `MessagesPariteTest`, `ContratApiDocumentationTest`) | 547 tests, 0 échec ; Checkstyle : 0 |
| Couverture JaCoCo (tests `mortalite` et `integration`) | 26 classes touchées mesurées, toutes à 100 % des lignes et des branches ; `EnregistrementDeces` (interface) et `DecesSql` (constantes) sans code exécutable |
| Client (`eslint src`, `tsc`, `vitest` sur `mortalite`, `test/MortaliteMemoire`, `commun/i18n`) | 0 erreur ; 45 tests, 0 échec ; module `mortalite` : 100 % des lignes, 99,04 % des branches |
| E2E (`tsc`, `eslint` du projet) | 0 erreur ; scénario 3 ajouté à `st22-mortalite.spec.ts` |
| OpenAPI | `docs/api/openapi.json` régénéré (route `…/complement`, `origine` dans `DecesReponse`) |
| E2E `st22-mortalite`, suite complète, `mvn verify` complet, PIT, Stryker, JMeter, tests de pénétration | **Non exécutés** (poste partagé : nuit ou fin de semaine) |

Colonne « date de décès » du CSV d'historique (ST-29) : non retenue. Le chargement de lots crée des séjours, pas des décès ; y
ajouter un décès demanderait une règle de priorité propre aux reprises (lot ancien contre saisie récente) qui n'est pas demandée
par C-66. La reprise d'historique des décès reste possible par la saisie ou par la réémission ADT.

Le jeu de démonstration (`referentiel:demo-st34-dispositions-deces`, contexte `demo`) n'est vérifié par aucun test automatisé :
le scénario E2E s'appuie sur PID-29 et PID-30, non sur la correspondance de PV1-36.
