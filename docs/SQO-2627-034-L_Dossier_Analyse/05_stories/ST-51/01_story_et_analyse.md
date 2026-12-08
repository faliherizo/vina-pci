# ST-51 — Rendez-vous eRDV reçus en HL7 `SIU` et alerte « porteur attendu en clinique »

| Épopée | Modules | Exigences |
|---|---|---|
| Interfaces, alerte | `integration` (réception), `parcours` (agrégat `RendezVous`, écran), `alerte` et `precaution` (statuts publiés), `notification` (avis, ST-32) | Réponse **D-101** (addenda 04) ; devis, section Interfaces (eRDV à développer) ; EF-006 ; B.7.1, B.7.13, B.7.16 ; Q-07, Q-32, **Q-116** ; [ADR 0051](../../../adr/0051-actes-recus-par-pr1-en-expositions.md) (non remis en cause) ; [ADR 0054](../../../adr/0054-rendez-vous-siu-dans-le-parcours.md) |

## Récit
En tant que conseillère en prévention des infections, je veux être avertie dans l'application lorsqu'un usager porteur d'une bactérie
multirésistante ou sous précautions additionnelles a un rendez-vous à venir en clinique externe, et retrouver la liste de ces
rendez-vous, afin de prévenir la clinique avant sa venue (salle, matériel, horaire en fin de journée) sans consulter l'agenda eRDV.

## Validation au regard du besoin
- **D-101** : les transactions eRDV sont des messages **HL7 SIU**. Le devis range eRDV parmi les interfaces **à développer** : sans
  lecteur `SIU`, l'interface n'est pas livrable. ST-51 livre la réception, démontrable contre le simulateur, sans dépendre d'une réponse.
- **Q-116** (sans réponse, hypothèse par défaut qui fait foi) : `SIU^S12` création, `S13` déplacement, `S14` modification, `S15`
  annulation ; HL7 **2.5** ; clinique en **`AIL-3`** ; alerte **dans l'application** (canal de ST-32). `S26` (absence) est accusé et
  laissé **sans effet** : il ne sert pas l'alerte, et ne doit pas encombrer les exceptions (UI-23).
- **EF-006** (« pendant tout leur parcours ») : l'alerte à l'admission (ST-05) couvre l'hospitalisation ; ST-51 couvre la venue en
  clinique, annoncée **avant** l'arrivée de l'usager.
- **ADR 0051** reste valable : un rendez-vous n'est pas un acte réalisé, il ne crée **aucune exposition**.
- **Minimisation (Loi 5)** : le rendez-vous ne conserve que l'identifiant de la source, la date-heure, la clinique et l'installation ;
  ni motif, ni intervenant, ni note du `SIU`.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Un `SIU^S12` reçu par un connecteur actif du tenant (même route HTTP et même écouteur MLLP que l'ADT, idempotence MSH-10) crée le rendez-vous du patient rapproché par ses identifiants `PID-3` : identifiant `SCH-2.1` (à défaut `SCH-1.1`), date-heure `SCH-11.4` (à défaut `AIS-4`), clinique `AIL-3.1`, installation du connecteur ou de l'établissement `AIL-3.4` (flux consolidé, ST-30). Message « traité ». | `RecevoirRendezVousTest`, `RecevoirRendezVousGestionnaireTest`, `ReceptionRendezVousControllerTest` |
| CA-2 | Un patient inconnu du tenant n'est **pas inscrit** : le message est mis en exception `integration.patient-inconnu` ; aucun rendez-vous n'est créé. | `RecevoirRendezVousTest`, `ReceptionRendezVousControllerTest` |
| CA-3 | `S13` et `S14` mettent à jour le rendez-vous de même identifiant (date-heure, clinique, installation) et en créent une **nouvelle version** ; un message identique au rendez-vous conservé est « sans effet ». Un `S13`/`S14` d'un rendez-vous inconnu le crée (message `S12` perdu). | `RendezVousTest`, `RecevoirRendezVousGestionnaireTest` |
| CA-4 | `S15` annule le rendez-vous (nouvelle version, statut annulé) ; l'annulation d'un rendez-vous inconnu ou déjà annulé est « sans effet ». | `RendezVousTest`, `RecevoirRendezVousGestionnaireTest` |
| CA-5 | À la réception d'un `S12`, `S13` ou `S14` d'un rendez-vous **à venir**, si le patient a, ce jour-là, un **portage actif** (ST-05) **ou** une **précaution additionnelle active** (ST-04), un **avis** `PORTEUR_ATTENDU` est émis pour le tenant (et le courriel préparé si le canal est actif) : **au plus un par rendez-vous et par version**, sans identifiant ni renseignement du patient (type et moment seulement). Rendez-vous passé, annulé ou patient sans statut : aucun avis. | `RendezVousTest`, `RecevoirRendezVousGestionnaireTest`, `RecevoirRendezVousTest`, `ReceptionRendezVousControllerTest` |
| CA-6 | `S26` (absence) est accusé « sans effet », jamais en exception ; tout autre événement `SIU` est mis en exception `integration.evenement-non-pris-en-charge`. | `AnalyseurRendezVousTest`, `RecevoirRendezVousTest` |
| CA-7 | Un `SIU` sans `SCH`, sans identifiant de rendez-vous, sans date-heure lisible, à l'identifiant de plus de 50 caractères ou à la clinique de plus de 20 caractères est **illisible** (`integration.message.illisible`). | `AnalyseurRendezVousTest` |
| CA-8 | Page « Porteurs attendus en clinique » (`/parcours/rendez-vous-attendus`, UI-92, permission `parcours.lire`) : rendez-vous à venir, non annulés, dont la version courante a été signalée, triés par date-heure, paginés côté serveur, limités aux installations de la portée ; lien vers la fiche du patient ; l'avis mène à cette page. WCAG 2.2 AA (axe-core à 0), 4 largeurs, cibles ≥ 44 px. | `RendezVousAttendusControllerTest`, `ReceptionRendezVousControllerTest`, `ListerRendezVousAttendusGestionnaireTest`, `PageRendezVousAttendus.test.tsx`, E2E `st51-rendez-vous-attendus`, `ecrans` |

## Règles vérifiables
| ID | Règle | Vérification |
|---|---|---|
| R-1 | Le module `integration` ne connaît de `parcours` que le port publié `EnregistrementRendezVous` et la vue `RendezVousRecuVue` ; de `precaution`, le port publié `StatutPrecautions` ; de `alerte`, le port existant `StatutPorteur`. | `ArchitectureTest`, `ResidenceTest` |
| R-2 | L'événement `PorteurAttenduSignale` ne porte que le tenant et l'identifiant du rendez-vous (types neutres) ; l'avis n'en garde que le type et le moment. | `RendezVousTest`, `ReceptionRendezVousControllerTest` (avis sans donnée) |
| R-3 | Le port publié `EnregistrementRendezVous` a le même contrat dans la doublure du module integration et dans l'adaptateur réel (création, version identique sans effet, annulation, isolation du tenant). | `EnregistrementRendezVousContrat` × 2 |
| R-4 | Le port publié `StatutPrecautions` a le même contrat dans la doublure et dans l'adaptateur JPA : précaution en vigueur **le jour** de réception (débutée au plus tard ce jour, non levée ou levée ce jour-là ou après), levée la veille, future, autre patient, autre tenant. Le jour entier compte, comme pour le portage (`StatutPorteur.actifsLe`) : une précaution levée le matin même déclenche encore l'avis, la clinique pouvant avoir reçu l'usager plus tôt. | `StatutPrecautionsContrat` × 2 |
| R-5 | `RendezVousRepository` a le même contrat dans la doublure et dans l'adaptateur JPA (tenant compris, lecture des attendus paginée). | `RendezVousRepositoryContrat` × 2 |
| R-6 | Un rendez-vous déjà connu reçu pour un **autre patient** est refusé (`parcours.rendez-vous.autre-patient`) : jamais de rattachement silencieux. Exception : après une fusion (`A40`, ADR 0041), le survivant reçu poursuit le rendez-vous de son dossier absorbé (port publié `patient.EquivalencesPatients`, ADR 0047), qui reste rattaché au dossier d'origine. | `RendezVousTest`, `RecevoirRendezVousGestionnaireTest` |
| R-7 | Aucune valeur d'identifiant ni nom dans un `toString()`, un journal, le texte de l'avis ou une URL. | `AnalyseurRendezVousTest`, revue |

## Conception
- **Module propriétaire : `parcours`** ([ADR 0054](../../../adr/0054-rendez-vous-siu-dans-le-parcours.md)). Le rendez-vous est une étape
  annoncée du parcours de l'usager (séjours, mouvements, et maintenant venues en clinique) ; `integration` reste une couche
  anticorruption sans donnée métier (comme pour l'ADT et les actes de ST-46). `alerte` ne peut pas en être propriétaire : il dépend
  déjà de `parcours` (mouvements), et la décision combine portage **et** précaution.
- **integration** : `MessageRendezVous` et `MessageSansEffet` (scellés `MessageHl7`), `AnalyseurRendezVous` (appelé par `AnalyseurHl7`
  pour `SIU`), `TraitementRendezVousGestionnaire` (événement, rapprochement **sans inscription**, installation, statuts porteur et
  précautions **le jour de l'horloge**, remise au parcours), exception `PatientNonRapproche`.
- **parcours** : agrégat `RendezVous` (référence source, planification, statut, version, version signalée), objets valeur
  `RendezVousId`, `ReferenceRendezVous`, `Planification`, `StatutRendezVous` (voir le code), événement `PorteurAttenduSignale`, exception
  `RendezVousAutrePatient`, port `RendezVousRepository` ; commande `RecevoirRendezVousCommande` et gestionnaire ; port publié
  `EnregistrementRendezVous` et vue `RendezVousRecuVue` ; requête `ListerRendezVousAttendusRequete` et port `RendezVousLecture` ;
  `RendezVousJpa`, `RendezVousDepot` (requêtes JPQL, aucun SQL natif — ADR 0039), adaptateurs transactionnels (`PorteeLocataire`).
- **precaution** : port publié `StatutPrecautions` (`estSousPrecautionsLe(locataire, patient, jour)`), adaptateur JPA.
- **notification** : type `PORTEUR_ATTENDU` (vue `/parcours/rendez-vous-attendus`, permission `parcours.lire`), écouteur
  `PorteurAttenduSignaleEcouteur` (dans la transaction du message : aucun avis perdu, aucun avis d'un message en exception).
- **Version** : la création vaut version 1 ; chaque changement effectif (date-heure, clinique, installation, annulation, reprise d'un
  rendez-vous annulé) incrémente la version. L'avis est émis au plus une fois par version (`versionSignalee`) : un message rejoué
  sous un autre MSH-10 ne crée ni version ni avis.
- **Écran** : sans liste, l'avis (qui ne porte aucune donnée, ST-32 R-1) ne dirait pas **qui** est attendu ; UI-92 est la vue vers
  laquelle il mène. Lecture seule, aucune modale.

## Séquences
```mermaid
sequenceDiagram
  participant Engin as Engin d'interface (eRDV)
  participant Int as integration
  participant Al as alerte
  participant Pr as precaution
  participant Pa as parcours
  participant No as notification
  Engin->>Int: SIU^S12..S15 (MSH, SCH, PID, AIS, AIL)
  Int->>Int: analyser, rapprocher (sans inscrire), installation
  alt S12, S13, S14
    Int->>Al: StatutPorteur.actifsLe(patient, aujourd'hui)
    Int->>Pr: StatutPrecautions.estSousPrecautionsLe(patient, aujourd'hui)
  end
  Int->>Pa: EnregistrementRendezVous.recevoir(rendez-vous, à signaler ?)
  Pa->>Pa: créer, déplacer ou annuler (nouvelle version ?)
  opt nouvelle version à venir et patient à signaler
    Pa-->>No: PorteurAttenduSignale(tenant, rendez-vous)
    No->>No: avis PORTEUR_ATTENDU (courriel si actif)
  end
  Pa-->>Int: modifié ?
  Int-->>Engin: ACK (TRAITE, SANS_EFFET ou EXCEPTION)
```

## MCD local
`parcours.rendez_vous` (`locataire_id`, `id`, `patient_id`, `installation_id`, `systeme_source`, `identifiant_source`, `debut`,
`clinique`, `statut`, `version`, `version_signalee`) ; clé primaire `(locataire_id, id)`, unicité
`(locataire_id, systeme_source, identifiant_source)`, RLS forcée. Un patient a 0..n rendez-vous ; un rendez-vous a une installation.

## Contrat d'API
- `GET /api/v1/parcours/rendez-vous-attendus?page&taille` (`parcours.lire`) : page de `{ id, patientId, installationId, debut,
  clinique }`. Aucun identifiant de patient (NAM, dossier) ni nom.
- Le corps accepté par `POST /api/v1/integration/connecteurs/{code}/messages` (et l'écouteur MLLP) s'étend aux types `SIU`.

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 Autorisation au niveau objet | Applicable | Connecteur, patient, statuts et rendez-vous lus sous la RLS du tenant du jeton ; liste limitée à la portée | `RendezVousRepositoryContrat` (autre tenant), `ListerRendezVousAttendusGestionnaireTest`, `RendezVousAttendusControllerTest` (autre tenant, portée) |
| API3 Exposition excessive | Applicable | Réponse sans nom ni identifiant patient ; avis sans donnée | `RendezVousAttendusControllerTest` |
| API4 Ressources | Applicable | Champs bornés (50, 20) ; liste paginée (taille ≤ 100) | `AnalyseurRendezVousTest`, `RendezVousAttendusControllerTest` |
| API5 Autorisation par fonction | Applicable | Réception : `integration.recevoir` ; liste : `parcours.lire` (`ReglesAccesParcours`) ; sinon 403 | `ReceptionRendezVousControllerTest` |
| API6 Flux sensibles | Applicable | Rejouer un message : sans effet, aucun avis supplémentaire | `RecevoirRendezVousGestionnaireTest` |
| Injection (A03) | Applicable | JPQL paramétré ; champs HL7 bornés | `RendezVousAdaptateursTest`, `AnalyseurRendezVousTest` |
| API2, API7 à API10 | Non applicable | Aucune authentification, appel sortant ni inventaire nouveaux | — |

## Hypothèses (à confirmer par Q-116)
- `S12` à `S15`, HL7 2.5 ; identifiant du rendez-vous chez eRDV en `SCH-2` (*filler*), `SCH-1` (*placer*) à défaut ; date-heure en
  `SCH-11.4` (TQ), `AIS-4` à défaut ; clinique en `AIL-3.1`, établissement en `AIL-3.4`.
- Le statut porteur ou sous précautions s'apprécie **à la réception** (jour de l'horloge, fuseau de la plateforme), pas à la date du rendez-vous.
- Un patient inconnu n'est pas créé depuis un rendez-vous : l'ADT d'eClinibase (ou la reprise ST-29/ST-53) le crée.
- **Rétention non couverte** : la purge de MT-08 c ne traite que `parcours.sejour` et `parcours.mouvement` ; `parcours.rendez_vous`
  n'est pas encore purgé. Écart signalé à la revue (gardien, C2), à traiter par une story de suite (catégorie `RENDEZ_VOUS` des
  fonctions `retention.purger` et `retention.archiver`).
- L'avis `PORTEUR_ATTENDU` vise les personnes du tenant ayant `parcours.lire` ; la liste, elle, est limitée à leur portée : une
  personne hors portée peut recevoir l'avis et voir une liste vide (même comportement que les autres avis de ST-32).

## Statut
**Livrée le 7 décembre 2026** sur `story/st-51-erdv-siu` (ADR 0054, UI-92).

- Serveur (`mvnw verify`) : 4 838 tests, 0 échec ; Checkstyle 0 ; ArchUnit vert ; JaCoCo agrégé 99,96 % lignes, 97,95 % branches ;
  toutes les classes ajoutées à 100 % de lignes ; OpenAPI régénérée.
- Client (`npm run verifier`) : 1 238 tests, 0 échec ; 99,95 % lignes, 98,76 % branches ; portes par fichier vertes.
- Simulateurs : 51 tests, scénario `erdv-rendez-vous` (`S12`, `S13`, `S15`).
- Après intégration de develop (ST-52 à ST-54) : serveur 4 904 tests, client 1 258 tests, verts. E2E `st51-rendez-vous-attendus` et
  `ecrans` aux 4 largeurs : 563 réussis, 1 échec instable (`Types d'identifiant`, aide, 1680 px, 3/3 vert relancé seul). La
  préparation déclare la correspondance de sexe `ERDV` (sans elle, l'admission A01 tombait en exception).
- Revue `gardien-architecture` : B1 (OpenAPI), B2 (matrice d'accès), C1 (fusion de dossiers), C3 à C6 corrigés ; C2 (rétention
  des rendez-vous) consignée en hypothèse et à traiter par une story de suite. Mutation (PIT, Stryker) non lancée (cadence).
