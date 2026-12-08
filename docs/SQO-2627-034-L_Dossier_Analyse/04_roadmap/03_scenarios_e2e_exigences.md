# Cas d'essai de bout en bout par exigence fonctionnelle

> L'[inventaire complet des scénarios par exigence](04_scenarios_exigences/README.md) couvre toutes les grilles (A, B, EF/EFT, ENF)
> avec les scénarios BDD du backend (`backend/src/bdd`). Cette matrice est la référence des **cas d'essai E2E** : pour chacune des
> 27 exigences fonctionnelles du [catalogue](../02_exigences/01_exigences_fonctionnelles.md) (issues du [Devis](../00_sources/01_devis_technique.md)),
> elle liste le **cas nominal**, les **cas limites** et les **refus** (validation par champ 400, droit 403, autre tenant ou élément
> inexistant 404, conflit 409/422), avec la spécification Playwright (`e2e/tests/`) et son jeu de données JSON (`e2e/donnees/`, validé
> au chargement par `e2e/src/donnees.ts`) : aucun littéral métier dans les tests. Les écrans traversés sont contrôlés aux quatre
> largeurs (390, 768, 1280, 1680 px) par `verifierConformite` (axe-core, débordement, cibles ≥ 44 px), y compris dans leur état
> d'erreur. Mise à jour : **8 décembre 2026** (ST-62 : [scénarios ajoutés](../../../e2e/scenarios/exigences-st62.md)).

**Statuts** — ✅ automatisé · 🆕 automatisé le 26 novembre 2026 (refus et cas limites, [scénarios](../../../e2e/scenarios/refus-par-exigence.md)) · 🆕² automatisé le 8 décembre 2026 (ST-62, [scénarios](../../../e2e/scenarios/exigences-st62.md)) ·
◐ partiel (écart nommé) · ⛔ bloqué par une question au client (nommée) · ➖ prouvé hors E2E (BDD, intégration, architecture).

**Nature du cas** — **N** nominal · **L** limite · **R** refus.

**Exécution** — ciblée : `cd e2e && PCI_E2E_API=http://localhost:8093 PCI_E2E_CLIENT=http://localhost:5182 npx playwright test tests/<spécification>.spec.ts --project=largeur-1280`
(pile conteneurisée) ou `PCI_BASE=pci_e2e docker compose --profile e2e run --rm e2e tests/<spécification>.spec.ts` ; suite complète :
en fin de semaine ou de nuit (cadence du dépôt).

## Bilan

| | Exigences | Cas nominaux | Cas limites et refus |
|---|---:|---|---|
| Avant le 26 novembre | 27 | 27 exigences (◐ nommés ci-dessous) | refus ponctuels (EF-001, EF-004, EF-009, EF-014, EF-016, EF-017, EF-025, EF-027) |
| Au 26 novembre | 27 | inchangés | **+ 81 cas** dans 5 nouvelles spécifications (77 refus d'API, 4 états d'erreur à l'écran) : chaque exigence dont l'API existe a désormais au moins un refus automatisé |
| Exécution du 26 novembre | | | 81 tests verts à 1 280 px contre la pile conteneurisée ; 4 tests d'écran verts à 390 px |
| Au 8 décembre (ST-62) | 27 + 8 EFT | **+ 15 tests** dans 6 nouvelles spécifications pour les fonctions livrées depuis sans E2E (ST-24, ST-28, ST-30, ST-46, activation justifiée, simulation et date d'effet future) ; statuts ⛔ et ◐ levés par ST-28, ST-44, ST-46, ST-47 à ST-54, ST-51 | 96 tests verts aux 4 largeurs, avec A.5.1, ST-07 a et EF-027 existantes ; ST-44 non exécutée (profil `simulateurs` absent) |

## 1. Surveillance

| Exigence | Nature | Cas d'essai (étant donné · lorsque · alors) | Spécification · données | Statut |
|---|---|---|---|---|
| **EF-001** Surveillance prospective, en temps réel | N | Définition publiée par une autre personne que son auteur · résultat ORU conforme reçu · un cas **candidat** naît aussitôt, jamais confirmé sans validation. | `st03-surveillance` · `st03-surveillance.json` | ✅ |
| EF-001 | N, R | Cas décidé selon le workflow du tenant · état choisi ; décision concurrente (version périmée) → 409 `surveillance.cas.version-perimee`. | `st02-cas` · `st02-cas.json` | ✅ |
| EF-001 | R | Cas sans patient → 400 `patientId` ; décision sans version → 400 `version` ; cas ou décision sur un cas inexistant → 404 `surveillance.cas.introuvable`. | `ef001-surveillance-refus` · `ef001-surveillance-refus.json` | 🆕 |
| EF-001 | L | Cas daté du lendemain → 400 `debut` (`surveillance.cas.debut-futur`), à l'API et **dans la modale** de déclaration (message sous la date, modale ouverte, axe-core à 0). | `ef001-surveillance-refus` | 🆕 |
| EF-001 | L | Registre paginé par 0 ou par 500 → 400 `taille` (`commun.pagination.taille-invalide`). | `ef001-surveillance-refus` | 🆕 |
| EF-001 | R | Cas d'un patient de l'organisation voisine déclaré depuis celle-ci → 404 ; cas lu depuis l'organisation voisine → 404. | `ef001-surveillance-refus` | 🆕 |
| **EF-002** Programmes DACD, SARM, ERV, EPC, bactériémies, influenza, gastroentérite, syndromique | N | Pour **chacun des huit programmes** du devis · un cas est déclaré · le cas figure dans la fiche avec son programme. | `ef002-programmes` · `ef002-programmes.json` | ✅ |
| EF-002 | N | SARM, ERV, BGNPC, BGNMR, COVID-19 (résultat textuel), pathogène émergent : un résultat conforme crée un cas du programme. | `a51-surveillance-programmes` · `a51-surveillance-programmes.json` | ✅ |
| EF-002 | R | Cas d'un programme absent du catalogue du tenant → 400 `programmeId` (`surveillance.cas.programme-inconnu`). | `ef001-surveillance-refus` | 🆕 |
| EF-002 | L | Résultat d'un autre organisme que celui de la définition → aucun cas. | `a51-surveillance-programmes` | ✅ |
| **EF-003** Procédures de soins (PAV, cathéter d'hémodialyse, sonde urinaire, ISO) | N | Pour **chacune des quatre procédures** · déclarée dans la fiche · exposition active listée, retirable. | `ef003-procedures` · `ef003-procedures.json` | ✅ |
| EF-003 | N | Ventilation déclarée puis retirée · dénominateurs de la période non nuls ; intervention avec chirurgien et type de chirurgie. | `st03bis-expositions`, `st21-interventions` | ✅ |
| EF-003 | R | Exposition sans type, installation ni début → 400 (trois champs) ; déclarée par l'approbateur → 403 ; expositions lues depuis l'organisation voisine → 404 ; retrait d'une exposition inexistante → 404. | `ef004-parcours-refus` · `ef004-parcours-refus.json` | 🆕 |
| EF-003 | N, R | Acte `BAR^P12` du bloc (GIC) et de l'hémodialyse (Renal insight) · exposition de provenance « Interface » dans la fiche ; même acte reçu de nouveau · sans effet, une seule exposition ; code sans correspondance · aucune exposition. | `ef003-actes` · `ef003-actes.json` | 🆕² (ST-46) |
| **EF-016** Pratiques uniformisées | N, R | Catalogue créé, valeur en vigueur, correspondance de code source ; seconde correspondance refusée (409/422) puis remplacée ; catalogue d'un autre tenant → 404. | `mt04-catalogues` · `mt04-catalogues.json` | ✅ |
| EF-016 | R | Catalogue sans code ni libellé français → 400 (deux champs) ; créé par l'approbateur → 403. | `ef012-referentiels-refus` · `ef012-referentiels-refus.json` | 🆕 |
| **EF-019** Règles configurables et évolutives | N | Définition rédigée, publiée par un approbateur, effective sans redéploiement ; indicateur révisé (version 2) ; formulaire publié par un autre que son auteur ; nouveau programme surveillé sans redéploiement. | `st03-surveillance`, `st08-indicateurs`, `mt06b-formulaires`, `a51-surveillance-programmes` | ✅ |
| EF-019 | R | Définition sans programme → 400 `programmeId` ; rédigée par l'approbateur → 403 ; publication d'une définition inexistante → 404. | `ef001-surveillance-refus` | 🆕 |
| EF-019 | L | Version publiée avec une date d'effet future · résultat reçu avant cette date · aucun cas ; l'écran affiche la date d'effet. | `ef019-regles` · `ef019-regles.json` | 🆕² |
| EF-019 | L | La même version appliquée **à partir** de sa date d'effet. | BDD `01-surveillance` « Révision d'une définition » | ➖ |
| EF-019 | N | Brouillon simulé dans sa modale sur 7 jours de résultats d'un organisme dédié · « N résultats évalués, M cas candidats. » (M ≥ 1) · aucun cas créé pour la définition (EFT-004). | `ef019-regles` | 🆕² |

## 2. Parcours, isolements, porteurs, éclosions

| Exigence | Nature | Cas d'essai | Spécification · données | Statut |
|---|---|---|---|---|
| **EF-004** Isolements et transferts en temps réel | N | Admission, transfert, annulation et sortie ADT dans deux installations · deux séjours, transfert annulé gardé dans l'historique. | `st04-parcours` · `st04-parcours.json` | ✅ |
| EF-004 | N, R | Précaution déclarée puis levée ; levée sans motif expliquée dans la modale ; seconde levée → 422 `precaution.deja-levee`. | `st04-parcours` | ✅ |
| EF-004 | R | Précaution sans installation, type, motif ni début → 400 (quatre champs) ; déclarée par l'approbateur → 403 ; précautions déclarées ou lues depuis l'organisation voisine → 404 ; levée d'une précaution inexistante → 404 ; séjours lus depuis l'organisation voisine → 404. | `ef004-parcours-refus` · `ef004-parcours-refus.json` | 🆕 |
| EF-004 | R | Séjours ou réadmissions demandés sans installation : 400 sur le champ `installationId` (`commun.validation.requis`). | `ef004-parcours-refus` | 🆕 (D-02 corrigé) |
| **EF-006** Porteurs de BMR suivis tout au long du parcours | N | Portage déclaré · transfert rejoué · une seule alerte, accusée dans la file ; nouvel agent ajouté au catalogue · ses alertes. | `st05-portages`, `a77-nouvel-agent` | ✅ |
| EF-006 | N | Message en exception · notification préparée par adresse désignée. | `mt08-notifications` · `mt08-notifications.json` | ✅ |
| EF-006 | R | Portage sans agent ni début → 400 (deux champs) ; déclaré par l'approbateur → 403 ; portages déclarés ou lus depuis l'organisation voisine → 404 ; levée d'un portage inexistant → 404. | `ef004-parcours-refus` | 🆕 |
| EF-006 | N | Marquage porteur renvoyé au système d'admission (A.4.3, ST-28) : portage déclaré pendant le séjour · transmission « Statut de porteur » préparée vers l'admission (lue à l'API : la file à l'écran ne nomme pas l'élément visé) ; levée · seconde transmission. Case du renvoi et file à l'écran : `st07a` (CA-5). Distribution et accusé de l'admission : contre le simulateur, de nuit. | `ef006-statut-porteur` · `ef006-statut-porteur.json` | 🆕² |
| EF-006 | N | Porteur sous précautions attendu en clinique : rendez-vous eRDV `SIU^S12` signalé, retiré à l'annulation `S15`. | `st51-rendez-vous-attendus` · `st51-rendez-vous-attendus.json` | ✅ (ST-51) |
| **EF-005** Éclosions (courte et longue durée) | N, R | Signal de regroupement · investigation, éclosion ouverte, cas rattaché avec justification · clôture refusée avant le dernier cas. | `st06-eclosions` · `st06-eclosions.json` | ✅ |
| EF-005 | R | Éclosion sans numéro, catégorie, début ni lieux → 400 (quatre champs) ; déclarée par l'approbateur → 403 ; éclosion inexistante (lecture, clôture) → 404. | `ef001-surveillance-refus` | 🆕 |
| EF-005 | N | Même parcours dans un milieu de vie (CHSLD, catégorie « soins de longue durée ») : signal, éclosion ouverte, cas rattaché, clôture prématurée refusée. | `st06-eclosions` · `st06-eclosions.json` (`milieux`) | 🆕 |
| **EF-021** Cas liés, constitution d'une éclosion | N | Cas rattachés à l'éclosion avec justification. | `st06-eclosions` ; BDD `05-eclosions` | ✅ |
| EF-021 | R | Cas rattaché à une éclosion inexistante → 404. | `ef001-surveillance-refus` | 🆕 |

## 3. Répartition, rapports, extractions

| Exigence | Nature | Cas d'essai | Spécification · données | Statut |
|---|---|---|---|---|
| **EF-007** Répartition par installation, secteur, unité | N, R | Installations et unités créées dans la console ; unité d'un autre tenant introuvable. | `mt03-installations` · `mt03-installations.json` | ✅ |
| EF-007 | N | Courbe hebdomadaire, ventilation des cas par installation ; taux ventilé par unité, médecin, spécialité. | `st08-indicateurs`, `st16-taux-ventiles`, `a15-ventilation-specialite` | ✅ |
| EF-007 | R | Installation ou unité sans code ni nom → 400 (deux champs) ; unité dans une installation inexistante ou de l'organisation voisine → 404. | `ef012-referentiels-refus` | 🆕 |
| EF-007 | N | Taux ventilé par **pathogène** (A.4.7, ST-24) : ligne de l'organisme (« SARM ») et ligne « non attribué » présentes après un cas détecté et un cas déclaré sans résultat (présence, non compte : l'installation est partagée). | `ef007-pathogene` · `ef007-pathogene.json` | 🆕² |
| **EF-008** Rapports à jour (courbes, lignes du temps, taux) | N | Indicateur révisé, taux recalculé avec version, période et périmètre ; ligne du temps et courbe d'une éclosion ; deux courbes comparées. | `st08-indicateurs`, `st06-eclosions`, `a74-comparaison-courbes` | ✅ |
| EF-008 | R | Courbe sans programme → 400 ; indicateur sans code, libellé, programme, dénominateur ni multiplicateur → 400 (cinq champs) ; résultat sans installation → 400 ; rapport des événements sans formulaire, champ ni installation → 400 (quatre champs) ; mortalité sans début → 400. | `ef008-rapports-refus` · `ef008-rapports-refus.json` | 🆕 |
| EF-008 | L | Fin avant le début (courbe, mortalité, réadmissions, événements) → 400 ; courbe de deux ans (> 366 jours) → 400 `fin` ; délai de réadmission de 0 jour → 400 `delaiJours`. | `ef008-rapports-refus` | 🆕 |
| **EF-009** Extraction Word, Excel, PowerPoint | N | Pour **chaque format** (XLSX, DOCX, PPTX, CSV) · fichier nommé d'après la période, signature OOXML « PK ». | `ef009-formats` · `ef009-formats.json` | ✅ |
| EF-009 | N, R | Export dé-identifié par défaut ; export nominatif sans motif refusé sur son champ ; résultat d'indicateur en XLSX. | `st08-indicateurs` | ✅ |
| EF-009 | R | Extraction sans programme → 400 à l'API et **à l'écran** (champ marqué invalide, message sous le champ, aucun fichier remis, axe-core à 0) ; extraction par l'approbateur → 403. | `ef008-rapports-refus` | 🆕 |
| **EF-022** Vues par rôle | N, R | Indicateur monté en tête affiché en premier ; menu de l'approbateur limité à son rôle ; console de l'opérateur limitée à la plateforme. | `mt06-tableau-de-bord`, `ef014-droits`, `mt01bis-console` | ✅ |

## 4. Interopérabilité

| Exigence | Nature | Cas d'essai | Spécification · données | Statut |
|---|---|---|---|---|
| **EF-012** Systèmes sources | N | Pour **chaque système d'admission** (Clinibase CI, Clinibase MDAA, SICHELD) · ADT^A01 reçu · séjour visible dans la fiche. | `ef012-sources` · `ef012-sources.json` | ✅ |
| EF-012 | N, R | Connecteur créé dans l'interface · admission, doublon, sortie ; unité inconnue → file des exceptions, rien d'enregistré. | `st01-adt` · `st01-messages.json` | ✅ |
| EF-012 | N, R | Résultat SIL-P (ORU^R01) traduit puis corrigé ; organisme sans correspondance → exception ; réception MLLP. | `st01bis-oru`, `st15-mllp` | ✅ |
| EF-012 | R | Connecteur sans code, nom ni installation → 400 (trois champs) ; créé par l'approbateur → 403 ; message HL7 adressé à un connecteur inconnu → 404 `integration.connecteur.introuvable`. | `ef012-referentiels-refus` | 🆕 |
| EF-012 | N, R | Flux d'admission consolidé (ST-30) : case cochée dans la modale · enregistrée, colonne « (flux consolidé) » ; connecteur consolidé · séjour ouvert dans l'installation reçue en `PV1-3.4` ; établissement inconnu → exception motivée ; sans l'option, `PV1-3.4` ignoré. | `ef012-flux-consolide` · `ef012-flux-consolide.json` | 🆕² |
| EF-012 | N | eRDV (rendez-vous `SIU`, ST-51) ; GIC et Renal insight (actes `BAR^P12`, ST-46). | `st51-rendez-vous-attendus`, `ef003-actes` | ✅ 🆕² |
| EF-012 | — | Radimage (imagerie). | — | ⛔ Q-60 (aucun flux livré) |
| **EF-010** SI-SPIN | N | Déclencheur désigné · cas décidé dans l'état désigné · transmission « en attente », sans tentative perdue. | `st07a-transmissions` · `st07a-transmissions.json` | ✅ |
| EF-010 | N, R | Transmission distribuée au simulateur SI-SPIN : accusé `MSA AA` → « TRANSMISE » ; refus `MSA AE` → exception avec le motif reçu (ADR 0022). | `st44-simulateurs` · `st44-simulateurs.json` | ✅ (ST-44 ; pile avec le profil `simulateurs`, de nuit) |
| **EF-011** ESV2 | — | Transport ESV2 et ses accusés (le canal provisoire HTTP est prouvé par `st44-simulateurs`). | — | ⛔ Q-51 (version HL7, message, transport, accusé ESV2) |
| **EF-013** Chargement initial de l'outil maison | N | Lot HL7 rejoué dans la réception courante · rapport de réconciliation ; CSV d'admissions décrit dans l'écran (ST-29). | `st10-migration` · `st10-migration.json` | ✅ |
| EF-013 | N, R | Reprise au gabarit CSV des portages, précautions, cas et éclosions du système maison : ligne fautive rapportée sans sa valeur, relance sans doublon, portée choisie (profondeur, agents), dossier créé, origine affichée (ST-47 à ST-54). | `st47-reprise`, `st48-reprise-precautions`, `st49-reprise-cas`, `st50-reprise-eclosions` · JSON homonymes | ✅ |

## 5. Patients, identifiants, recherche

| Exigence | Nature | Cas d'essai | Spécification · données | Statut |
|---|---|---|---|---|
| **EF-020 / EF-025** Recherche et chronologie | N, L | Recherche par **nom et date de naissance** dans l'écran · trouvé ; autre date · exclu. | `ef020-recherche` · `ef020-recherche.json` | ✅ |
| EF-025 | N, L, R | Recherche par **valeur exacte d'identifiant** (corps, jamais l'URL) · trouvé ; valeur voisine · personne ; saisie incomplète expliquée sous le champ. | `ef025-recherche-identifiant` | ✅ |
| EF-025 | L | Recherche par un nom d'une lettre (minimum : deux) → 400 `nom` (`patient.recherche.nom-trop-court`). | `ef023-patient-refus` · `ef023-patient-refus.json` | 🆕 |
| EF-020 | N | Chronologie régionale : séjours de deux installations dans la même fiche. | `st04-parcours` | ✅ |
| **EF-023** Fiche patient | N | Fiche avec nom, prénom, date de naissance et identifiants ; sexe administratif configurable ; décès déclaré. | `st13-identifiants`, `st13bis-sexe`, `st22-mortalite` | ✅ |
| EF-023 | R | Fiche sans nom, prénom ni date de naissance → 400 (trois champs) ; créée ou consultée par l'approbateur → 403 ; consultée depuis l'organisation voisine ou inexistante → 404 `patient.introuvable`. | `ef023-patient-refus` | 🆕 |
| EF-023 | L | Date de naissance au lendemain → 400 `dateNaissance` (`patient.date-naissance.future`) ; date impossible (13e mois) → 400 `commun.requete.illisible`. | `ef023-patient-refus` | 🆕 |
| EF-023 | R | Fiche d'un patient de l'organisation voisine ouverte par son adresse · l'écran dit « Ce patient est introuvable. », axe-core à 0. | `ef023-patient-refus` | 🆕 |
| EF-023 | — | Champs au-delà du sexe et du décès (langue, code postal) : non requis, Q-13 répondue (A-15 : date de naissance, numéro de dossier, sexe). | — | ➖ hors besoin (A-15) |
| **EF-024** Identifiants typés configurables | N | NAM et dossier par installation ; types attendus (code, sensibilité, état) dans la console. | `st13-identifiants` | ✅ |
| EF-024 | R | Identifiant d'un type inconnu → 400 `identifiants[0].codeType` ; NAM non conforme à la validation du type → 400 `identifiants[0].valeur` ; type créé sans paramètre → 400 (six champs) ; types lus par l'approbateur → 403. | `ef023-patient-refus` | 🆕 |
| EF-024 | R | NAM unique déjà attribué à un autre patient → 409 `patient.identifiant.deja-attribue`. | `ef023-patient-refus` | 🆕 |
| **EF-026** Masquage, démasquage motivé | N | Identifiant masqué sur la fiche ; démasquage avec motif, valeur affichée dans la modale ; démasquages au-delà du seuil → événement de sécurité. | `st13-identifiants`, `st12a-securite` | ✅ |
| EF-026 | N | Type qui exige un motif · démasquage avec motif · valeur rendue **et** consultation `DEMASQUAGE_IDENTIFIANT` consignée au journal de preuve avec ce motif. | `ef023-patient-refus` | 🆕 |
| EF-026 | R | Même type, sans motif → 400 `motif` (`patient.demasquage.motif-requis`) et **rien** au journal ; démasquage par l'approbateur → 403 ; depuis l'organisation voisine ou d'un identifiant que le patient ne porte pas → 404. | `ef023-patient-refus` | 🆕 |
| EF-026 | L | Motif de quatre caractères (minimum : cinq) → 400 `motif` (`patient.demasquage.motif-invalide`) ; dans la modale : refus annoncé, champ « motif » marqué invalide avec son message, aucune valeur affichée, axe-core à 0. | `ef023-patient-refus` | 🆕 (D-01 corrigé) |
| **EF-027** Type de sensibilité élevée | R | NAS inactif · activation sans justification → 400 `justification`, état inchangé. | `ef027-sensibilite` · `ef027-sensibilite.json` | ✅ |
| EF-027 | R | NAS inactif employé pour un patient → 400 `identifiants[0].codeType` ; activation par l'approbateur → 403. | `ef023-patient-refus` | 🆕 |
| EF-027 | N, L | Type de sensibilité élevée inactif · activé **avec** justification, enregistrée, « Actif » dans la console ; justification trop courte → 400 `justification`, type inactif. Type fixe par largeur, désactivé avant et après chaque test (le NAS n'est pas touché). | `ef027-activation` · `ef027-activation.json` | 🆕² |

## 6. Droits, ergonomie, traçabilité

| Exigence | Nature | Cas d'essai | Spécification · données | Statut |
|---|---|---|---|---|
| **EF-014** Création, modification, validation selon les droits | N, R | Pour **chaque accès** du jeu · l'approbateur l'essaie · 200 ou 403 selon son rôle ; l'administratrice autorisée (400 sur une demande incomplète). | `ef014-droits` · `ef014-droits.json` | ✅ |
| EF-014 | N, R | Rôle attribué dans l'interface → droits donnés, retirés à la révocation (403) ; cas déclaré, corrigé puis validé. | `mt07-acces`, `st02-cas` | ✅ |
| EF-014 | R | Refus de droit (403) de l'approbateur sur chaque création ou modification hors de son rôle : patient, démasquage, types d'identifiant, NAS, précaution, portage, exposition, éclosion, définition, extraction, journal, connecteur, catalogue. | `ef023`, `ef004`, `ef001`, `ef008`, `ef012-referentiels-refus` | 🆕 |
| **EF-015** Interface conviviale | N | Pour **chaque écran** de `ecrans.json` · titre visible, axe-core à 0, aucun débordement, cibles ≥ 44 px. | `ecrans` · `ecrans.json` | ✅ |
| EF-015 | L | États d'erreur contrôlés comme les écrans : fiche introuvable, modale de démasquage refusée, modale de cas refusée, extraction refusée. | `ef023-patient-refus`, `ef001-surveillance-refus`, `ef008-rapports-refus` | 🆕 |
| EF-015 | N, R | Aucune page sans session ; reconnexion par profil ; déconnexion. | `mt02ter-connexion` · `mt02ter-connexion.json` | ✅ |
| **EF-017** Consultation régionale autorisée | N, R | Fiche réunissant les séjours de plusieurs installations ; utilisateur limité à une installation ; données d'un autre tenant introuvables. | `st04-parcours`, `ef017-portee-installation`, `st13-identifiants` | ✅ |
| EF-017 | R | Toute donnée patient (fiche, identifiant, précautions, séjours, portages, expositions, cas) demandée depuis l'organisation voisine → 404, jamais 403. | `ef023`, `ef004`, `ef001-surveillance-refus` | 🆕 |
| **EF-018** Historique et traçabilité | N | Journal de configuration (domaine, objet, version), chaîne intègre, export CSV ; transfert annulé gardé ; version du cas ; dossier de preuves. | `mt05-journal`, `st04-parcours`, `st02-cas`, `mt09c-preuves` | ✅ |
| EF-018 | N, R | Démasquage consigné au journal de consultation ; démasquage refusé non consigné. | `ef023-patient-refus` | 🆕 |
| EF-018 | R | Journal de configuration lu ou exporté par l'approbateur → 403. | `ef008-rapports-refus` | 🆕 |

## 7. Exigences transverses multi-tenant

| Exigence | Cas d'essai | Spécification · données | Statut |
|---|---|---|---|
| **EFT-001** Isolation | Installation, catalogue, patient d'un autre tenant introuvables ; attestation d'isolement ; **+ 12 refus 404 depuis l'organisation voisine** (11 à l'API, 1 à l'écran) (patient, identifiant, précautions, séjours, portages, expositions, cas, unité). | `mt03-installations`, `mt04-catalogues`, `st13-identifiants`, `mt09c-preuves`, `ef023`, `ef004`, `ef001`, `ef012-referentiels-refus` | ✅ 🆕 |
| **EFT-002** Tenant résolu côté serveur | Tenant non inscrit ou suspendu refusé ; jeton de tenant refusé à la console. | `mt01-locataires` · `mt01-locataires.json` | ✅ |
| **EFT-003** Console d'administration du tenant | Catalogues, règles, tableaux de bord, formulaires, rôles, notifications, rétention, transmissions paramétrés dans l'interface. | `mt04`, `st03`, `mt06`, `mt06b`, `mt07`, `mt08`, `mt08b-retention`, `st07a` | ✅ |
| **EFT-004** Configuration versionnée, auditée, testable, approuvée | Publication par une autre personne ; version au journal ; chaîne vérifiée ; **brouillon simulé avant publication** ; date d'effet future. | `st03-surveillance`, `mt05-journal`, `mt06b-formulaires`, `ef019-regles` | ✅ 🆕² |
| **EFT-005** Appliquée sans redéploiement | Définition publiée → effective sur le résultat suivant ; déclencheur désigné → effectif à la décision suivante. | `st03-surveillance`, `st07a-transmissions` | ✅ |
| **EFT-006** Utilisateur dans plusieurs tenants | Le même sujet connecté à deux organisations ne voit que les données de chacune. | `eft006-multi-tenant` · `eft006-multi-tenant.json` | ✅ |
| **EFT-007** Traitements asynchrones dans le contexte du tenant | Notification préparée par le traitement planifié ; transmission distribuée ; export complet téléchargé. | `mt08-notifications`, `st07a-transmissions`, `mt09-export` | ✅ |
| **EFT-008** Console opérateur séparée | Tenant inscrit, suspendu, détruit après approbation d'une autre personne ; aucun accès clinique. | `mt01bis-console`, `mt09b-destruction` | ✅ |

## 8. Critères fonctionnels des sources (grille A) sans cas E2E

Les critères A.x de la [grille de conformité](04_scenarios_exigences/01_grille_A_fonctionnelle.md) qui n'ont aucune spécification E2E :

| Critère | Raison | Statut |
|---|---|---|
| A.3.1 Normes et nomenclature SPIN | Nomenclature officielle à charger dans les catalogues. | ⛔ Q-51 |
| A.3.2, A.3.3 Classification et interface SPIN testée | Format et transport SI-SPIN (la préparation de la transmission est couverte par `st07a-transmissions`). | ⛔ Q-51 |
| A.3.4, A.5.3 Cadre de référence, exemples de règles | Livrables documentaires. | 📄 |
| A.3.5 Mises à jour INSPQ avant leur entrée en vigueur | Date d'effet future d'une version de définition. | 🆕² `ef019-regles` ; jeu de référence : `st31-jeu-reference` |
| A.4.1, A.4.4, A.4.9 Comptes et taux d'organismes résistants | Calcul du taux d'indicateur (le parcours d'écran est celui de `st08-indicateurs`). | ➖ BDD `02-indicateurs` |
| A.4.3 Synchronisation bidirectionnelle avec l'admission | Flux sortant vers l'admission : transmission préparée prouvée ; distribution et accusé contre le simulateur d'admission pas encore en E2E. | ◐ `ef006-statut-porteur` (ST-28) |
| A.5.2 Adapter les règles (version 2 d'une définition) | Révision publiée. | ➖ BDD `01-surveillance` |
| A.7.5 Croiser les domaines (corrélations) | Axe croisé avec les périodes financières (ST-27, `st27-ventilation-par-periode` existante) ; dix axes de ventilation dont le pathogène (ST-62). | ✅ `st27-ventilation-par-periode`, `ef007-pathogene` |

## 9. Écarts restants

| Écart | Exigence | Suite proposée |
|---|---|---|
| **D-01** La modale de démasquage n'affiche que « Certaines valeurs sont invalides. » quand le motif est refusé ; le message du champ (« Le motif doit compter de 5 à 500 caractères. ») existe dans `fr-CA.json` mais n'est pas affiché, et la zone n'est pas marquée `aria-invalid` (WCAG 3.3.1, 3.3.3). | EF-026 | **Corrigé le 26 novembre 2026** : erreur par champ dans `ModaleDemasquage` ; `ef023-patient-refus` exige le texte du champ. |
| **D-02** `GET /parcours/sejours` et `/parcours/readmissions` sans `installationId` répondent `400 commun.http.400` sans liste `erreurs`. | EF-004, EF-008 | **Corrigé le 26 novembre 2026** : un paramètre obligatoire absent est refusé sur son champ (`commun.validation.requis`). |
| Champs patient configurables (langue, code postal) | EF-023 | Non requis : Q-13 répondue (A-15) ; sexe, date de naissance, dossier et décès livrés. |
| Interfaces GIC, Renal insight, eRDV, synchronisation vers l'admission | EF-003, EF-006, EF-012 | **Levé** : ST-46, ST-51, ST-28, prouvés en E2E (`ef003-actes`, `st51`, `ef006-statut-porteur`). Reste Radimage (Q-60). |
| SI-SPIN / ESV2 | EF-010, EF-011 | SI-SPIN prouvé contre le simulateur (`st44-simulateurs`) ; ESV2 : Q-51. |
| Extraction de l'outil maison | EF-013 | **Levé** : reprise au gabarit CSV (ST-47 à ST-54), prouvée en E2E ; volumes réels selon Q-05. |
