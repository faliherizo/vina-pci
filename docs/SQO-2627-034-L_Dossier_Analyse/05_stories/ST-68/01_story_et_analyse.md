# ST-68 — Billetterie de soutien : signalement depuis l'application, file P1 à P4 de l'éditeur

| Épopée | Modules | Exigences |
|---|---|---|
| Soutien et exploitation | nouveau module `soutien` (serveur et client), navigation `app`, console de la plateforme | B.13.7, B.13.13, annexe 5 (niveaux de services), B.12.1, B.10.10, Loi 25 ; [ADR 0060](../../../adr/0060-billets-de-soutien-envoyes-a-l-editeur.md) |

## Récit
En tant qu'utilisateur d'un établissement, je veux signaler un problème depuis l'écran où je le rencontre, avec un message et une
capture de ce que je vois, puis suivre la réponse du soutien. En tant qu'opérateur de l'éditeur, je veux une file des billets classés
de P1 à P4, avec leurs échéances, afin de respecter les niveaux de services du contrat.

## Validation au regard du besoin
- Demande du 9 décembre 2026 : « Ajoute la gestion des billetteries dans l'espace superadmin, P1 à P4, gère les messages + capture
  d'écran que les utilisateurs rencontrent dans l'application. »
- B.13.7 : « Un système de billets permet de garder une trace. » B.13.13 : schéma d'escalade et délais de résolution.
- Annexe 5 du devis (`00_sources/01_devis_technique.md`) : priorités et délais repris tels quels.

| Priorité | Prise en charge | Résolution | Catégorisation (annexe 5) |
|---|---|---|---|
| P1 Haute | 4 h | 1 jour ouvrable | Empêche d'utiliser l'application, sans contournement |
| P2 Moyenne | 1 jour ouvrable | 2 jours ouvrables | Problème, mais utilisation possible ou contournement |
| P3 Basse | 2 jours ouvrables | 4 jours ouvrables | Un seul utilisateur, problème localisé, contournement |
| P4 Information | 5 jours ouvrables | 10 jours ouvrables | Demande d'information ou commentaire |

- Décisions de l'utilisateur (9 décembre 2026) : envoi consenti, module ouvert à la portée plateforme (ADR 0060) ; capture
  automatique dans le navigateur.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Toute session de tenant peut créer un billet : titre (1 à 120 caractères), description (1 à 4 000), priorité P1 à P4, écran (chemin de la page, au plus 300 caractères), capture facultative (PNG ou JPEG reconnus par leur signature, au plus 3 Mio). Le consentement à l'envoi est obligatoire (`soutien.consentement-requis`) ; une capture exige l'attestation « aucun renseignement de santé » (`soutien.attestation-capture-requise`). Toutes les erreurs de saisie sont rapportées en une fois (400). Un corps de plus de 5 Mio est refusé en 413 avant lecture, un corps sans longueur annoncée en 411. | `BilletDomaineTest`, `SignalementBilletTest`, `BilletControllerTest`, `LimiteCorpsSignalementFiltreTest` |
| CA-2 | Les échéances suivent l'annexe 5. P1 : prise en charge 4 h après la création. Sinon, prise en charge et résolution comptées en jours ouvrables (lundi à vendredi, fuseau `pci.soutien.fuseau`, America/Toronto par défaut). Un billet est en retard s'il n'est pas pris en charge après l'échéance de prise en charge, ou pas résolu après l'échéance de résolution. | `EcheancesTest` |
| CA-3 | Le demandeur voit ses seuls billets (paginés), leur fil de messages et les consultations de sa capture par l'éditeur ; il répond tant que le billet n'est pas fermé (`soutien.billet-ferme`, 409). Sa réponse fait revenir un billet en attente ou résolu à « pris en charge ». Le billet d'un autre utilisateur ou d'un autre tenant donne 404. | `BilletControllerTest`, `IsolationSoutienTest` |
| CA-4 | L'opérateur (permission `plateforme.soutien.lire`) voit la file de tous les tenants, filtrable par priorité, statut et « ouverts seulement », triée par échéance. Il voit aussi la synthèse (ouverts par priorité, en retard) et le détail du billet, avec le code du tenant. | `BilletsPlateformeControllerTest` |
| CA-5 | L'opérateur (permission `plateforme.soutien.traiter`) peut : répondre (la première réponse vaut prise en charge, ou mise « en attente du demandeur » sur demande) ; reclasser la priorité, ce qui recalcule les échéances ; passer le billet à « résolu » ou « fermé ». Les transitions interdites donnent 409 `soutien.transition-invalide`. | `BilletDomaineTest`, `TraitementBilletTest`, `BilletsPlateformeControllerTest`, `st68-billetterie.spec.ts` (reclassement, conflit 409 en modale) |
| CA-6 | La capture est chiffrée au repos (AES-GCM, clé par tenant, données associées tenant et billet). Chaque lecture par l'éditeur est consignée (opérateur, heure). Aucune capture ni aucun texte de billet n'apparaît dans un journal. | `ChiffrementCaptureContrat` (adaptateur et doublure), `BilletsPlateformeControllerTest`, `MasquageSoutienTest` |
| CA-7 | Client : le bouton « Signaler un problème » de l'en-tête capture l'écran, puis ouvre une modale native. La modale affiche l'aperçu de la capture (retirable), le titre, la priorité (avec la catégorisation de l'annexe 5), la description et les deux consentements. Page « Mes billets » ; console : « Billets de soutien » (file, filtres, synthèse) et fiche du billet (fil, capture affichée à la demande, réponse, priorité, statut). | Vitest, `st68-billetterie.spec.ts` |
| CA-8 | Les nouveaux écrans passent les contrôles de conformité : axe-core à 0 dans chaque état (modale ouverte, erreur affichée), aux 4 largeurs, sans débordement ni superposition, avec des cibles ≥ 44 px. | `ecrans.spec.ts` (UI-95 à UI-98) |

## Contrat d'API
Les erreurs suivent la RFC 9457 (`code`, `erreurs[{champ, code}]`). Les dates sont en ISO 8601 UTC. Pagination : `page`, `taille`
→ `{elements, page, taille, total, totalPages}`.

**Portée du tenant** (toute session de tenant ; seulement les billets du demandeur) :
- `POST /api/v1/soutien/billets` : `{titre, description, priorite: "P1"|"P2"|"P3"|"P4", ecran, capture: base64|null,
  typeCapture: "image/png"|"image/jpeg"|null, consentementEnvoi: boolean, attestationCapture: boolean}`. Répond 201 `{id}`.
- `GET /api/v1/soutien/billets?page&taille` renvoie une page de `ResumeBillet`. `GET /api/v1/soutien/billets/{id}` renvoie un
  `Billet`.
- `POST /api/v1/soutien/billets/{id}/messages` : `{texte}`. Répond 204.
- `GET /api/v1/soutien/billets/{id}/capture` renvoie l'image (type d'origine), ou 404 sans capture.

**Portée plateforme :**
- Lecture (`plateforme.soutien.lire`) :
  - `GET /api/v1/plateforme/billets?priorite&statut&ouverts&page&taille` ;
  - `GET /api/v1/plateforme/billets/synthese` → `{ouvertsParPriorite: {P1,P2,P3,P4}, enRetard}` ;
  - `GET /api/v1/plateforme/billets/{id}` ;
  - `GET .../{id}/capture` (consignée).
- Traitement (`plateforme.soutien.traiter`) :
  - `POST .../{id}/messages` : `{texte, attendreDemandeur: boolean}` ;
  - `POST .../{id}/priorite` : `{priorite}` ;
  - `POST .../{id}/statut` : `{statut: "RESOLU"|"FERME"}`.
  Chacun répond 204.

**Formes des réponses :**
- `ResumeBillet` : `{id, titre, priorite, statut, creeLe, echeance, estEnRetard, locataireCode}`.
  - `echeance` est celle de l'étape en cours.
  - `locataireCode` vaut `null` en portée du tenant.
- `Billet` : `ResumeBillet` + `{description, ecran, demandeur, echeancePriseEnCharge, echeanceResolution, prisEnChargeLe,
  resoluLe, aCapture, messages: [{auteur: "DEMANDEUR"|"EDITEUR", texte, envoyeLe}], consultationsCapture: [{consulteeLe}]}`.
- `statut` vaut `NOUVEAU`, `PRIS_EN_CHARGE`, `EN_ATTENTE_DEMANDEUR`, `RESOLU` ou `FERME`.

## Conception
- **Domaine** `soutien/domaine` :
  - agrégat `Billet`, qui porte les transitions et les messages ;
  - valeurs `Priorite` (délais de l'annexe 5), `StatutBillet`, `TitreBillet`, `DescriptionBillet`, `CheminEcran`, `TexteMessage`,
    `Capture` (signature PNG ou JPEG, taille) ;
  - service `CalculEcheances` (jours ouvrables, horloge injectée) ;
  - exceptions à code stable.
- **Application** : `ConsulterCaptureCommande` rend une vue (la capture déchiffrée) : c'est une commande parce que la lecture est
  consignée avant divulgation, sur le précédent d'`ExporterJournalGestionnaire`. Commandes `SignalerBillet`, `RepondreDemandeur`, `RepondreEditeur`, `ReclasserBillet`, `ChangerStatutBillet` ;
  requêtes de lecture par les ports `BilletsDemandeurLecture` et `BilletsPlateformeLecture` ; port `ChiffrementCapture` ; port de
  lecture du code du tenant par le port existant du module `locataire`.
- **Infrastructure** :
  - Spring Data JPA (ADR 0009) : `BilletJpa`, `MessageBilletJpa`, `CaptureBilletJpa`, `ConsultationCaptureJpa` ;
  - adaptateurs transactionnels, avec `PorteeLocataire` côté tenant et `PorteePlateforme` côté console (ADR 0060) ;
  - filtre `LimiteCorpsSignalementFiltre` (5 Mio, OWASP API4), même borne dans le relais nginx du client ;
  - chiffrement HKDF et AES-GCM ;
  - règles d'accès `ReglesAccesSoutien`.
- **Base** : schéma `soutien`, changelog `soutien/schema.sql`, RLS forcée (tenant courant ou portée plateforme).
- **Client** :
  - module `soutien` : bouton d'en-tête, modale de signalement, page « Mes billets », pages de la console ;
  - capture par `html-to-image`, derrière un port `CaptureEcran` (adaptateur remplaçable en test) ; adaptateurs du navigateur
    (`CaptureEcranNavigateur`, `LectureImageNavigateur`, utilisé par les passerelles HTTP du module) dans `infrastructure/navigateur`.
- **Maquettes** : UI-95 (modale de signalement), UI-96 (mes billets), UI-97 (file de la console), UI-98 (fiche du billet).

## Séquences

**Nominale — signalement puis traitement :**
```mermaid
sequenceDiagram
  actor U as Utilisateur du tenant
  participant C as Client (module soutien)
  participant A as API (BilletController)
  participant G as SignalerBilletGestionnaire
  participant K as ChiffrementCapture
  participant B as Base (RLS forcée)
  actor E as Opérateur de l'éditeur
  U->>C: « Signaler un problème »
  C->>C: capture html-to-image (port CaptureEcran)
  U->>C: titre, priorité, description, consentements
  C->>A: POST /api/v1/soutien/billets (≤ 5 Mio)
  A->>G: SignalerBilletCommande (tenant et sujet du jeton)
  G->>G: SaisieBilletValidator → SaisieValidee ; échéances (annexe 5)
  G->>K: chiffrer(capture, tenant, billet)
  G->>B: billet + capture chiffrée (PorteeLocataire)
  A-->>C: 201 {id}
  E->>A: GET /api/v1/plateforme/billets (PorteePlateforme)
  E->>A: GET …/{id}/capture
  A->>B: consultation (opérateur, heure) puis lecture
  A-->>E: image, Cache-Control no-store
  E->>A: POST …/{id}/messages : première réponse = prise en charge
  U->>A: GET /api/v1/soutien/billets/{id} : réponse et consultations visibles
```

**Erreurs :**

| Cas | Réponse | Code |
|---|---|---|
| Saisie invalide (titre, description, écran, capture, consentements) | 400, toutes les erreurs de champ | `soutien.*` |
| Corps de plus de 5 Mio / sans longueur annoncée | 413 / 411, avant désérialisation | — |
| Billet d'un autre utilisateur ou d'un autre tenant | 404 | `soutien.billet-introuvable` |
| Capture absente | 404 | `soutien.capture-absente` |
| Réponse à un billet fermé | 409 | `soutien.billet-ferme` |
| Transition interdite (ex. fermer un billet déjà fermé par un autre opérateur) | 409, affiché dans la modale | `soutien.transition-invalide` |
| Fil de 200 messages atteint | 422 | `soutien.fil-complet` |
| Session de tenant sur une route plateforme, ou l'inverse | 403 | `commun.securite.acces-refuse` |

## Modèle de données local

```mermaid
erDiagram
  BILLET ||--o{ MESSAGE_BILLET : "fil (≤ 200)"
  BILLET ||--o| CAPTURE_BILLET : "capture chiffrée"
  BILLET ||--o{ CONSULTATION_CAPTURE : "lectures de l'éditeur"
  BILLET {
    uuid locataire_id PK
    uuid id PK "unique aussi seul (billet_id_uk)"
    string demandeur "sujet du jeton, jamais le nom"
    string titre "1 à 120"
    string description "1 à 4 000"
    string ecran "chemin de la page"
    string priorite "P1 à P4"
    string statut "NOUVEAU … FERME"
    datetime echeance_prise_en_charge
    datetime echeance_resolution
  }
  MESSAGE_BILLET {
    uuid locataire_id PK
    uuid id PK
    string auteur "DEMANDEUR, EDITEUR"
    string texte "1 à 4 000"
    datetime envoye_le
  }
  CAPTURE_BILLET {
    uuid locataire_id PK
    uuid billet_id PK
    string type_capture "PNG, JPEG"
    bytes contenu "AES-256-GCM, AAD tenant et billet"
  }
  CONSULTATION_CAPTURE {
    uuid locataire_id PK
    uuid id PK
    string operateur "sujet du jeton de l'opérateur"
    datetime consultee_le
  }
```

RLS (changesets 002 et 003) : lecture par le tenant courant **ou** la portée plateforme ; insertion d'un billet, d'un message du
demandeur et d'une capture par le tenant seulement ; mise à jour par l'un ou l'autre ; consultation insérée par la portée
plateforme seulement. Index `billet_echeance_courante_ix` sur l'échéance de l'étape en cours, clé du tri de la file.

## Grille OWASP API Top 10 (2023)
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 Autorisation au niveau de l'objet | Applicable | Billet du demandeur filtré par tenant **et** sujet ; autre tenant ou autre sujet → 404 ; RLS forcée | `BilletControllerTest`, `IsolationSoutienTest` |
| API2 Authentification | Applicable | Jeton de tenant inscrit et actif, ou jeton `portee: plateforme` ; aucune route anonyme | Chaîne de sécurité commune (tests du module `commun`) ; `pentest/donnees/matrice-acces.json` (routes du soutien sans jeton) |
| API3 Autorisation au niveau des propriétés | Applicable | DTO dédiés : `locataireCode` nul côté tenant ; l'opérateur ne voit pas le nom du demandeur, seulement son sujet | `BilletControllerTest` |
| API4 Consommation de ressources | Applicable | Corps borné à 5 Mio (filtre et nginx), capture ≤ 3 Mio, fil ≤ 200 messages, consultations listées ≤ 50, pagination bornée | `LimiteCorpsSignalementFiltreTest`, `BilletDomaineTest`, `ValeursSoutienTest` |
| API5 Autorisation au niveau des fonctions | Applicable | `ReglesAccesSoutien` : `plateforme.soutien.lire` / `traiter` ; session de tenant refusée sur la console, et l'inverse | `BilletsPlateformeControllerTest`, `pentest/donnees/matrice-acces.json` |
| API6 Accès sans restriction aux flux sensibles | Applicable | Lecture de capture consignée **avant** divulgation, visible du demandeur | `BilletsPlateformeControllerTest`, `st68-billetterie.spec.ts` |
| API8 Mauvaise configuration | Applicable | Capture servie `no-store`, `nosniff`, type d'origine ; affichage par `data:` (CSP sans `blob:`) | `BilletsPlateformeControllerTest` |
| A02 Défaillances cryptographiques | Applicable | HKDF par tenant, AES-GCM, IV de 12 octets, AAD tenant et billet ; clé maîtresse masquée dans `toString` | `ChiffrementCaptureContrat`, `MasquageSoutienTest` |
| A09 Journalisation | Applicable | Aucun texte de billet ni capture au journal ; `toString` masqués | `MasquageSoutienTest` |
| API7, API9, API10 | Non applicable | Aucun appel sortant, aucune nouvelle version d'API, aucune API tierce consommée | — |

## Plan de tests
| Niveau | Essai |
|---|---|
| Domaine (100 %) | `BilletDomaineTest`, `EcheancesTest`, `ValeursSoutienTest` |
| Application | `SignalementBilletTest`, `TraitementBilletTest`, `LecturesSoutienTest` (sur la doublure `SoutienMemoire`) |
| **Contrats de port** | `BilletRepositoryContrat` et `LecturesSoutienContrat` exécutés contre `SoutienMemoire` **et** les adaptateurs JPA (`SoutienAdaptateursTest`) ; `ChiffrementCaptureContrat` contre `ChiffrementCaptureFactice` **et** `ChiffrementCaptureAdaptateur` |
| Intégration (Testcontainers, rôle applicatif) | `SoutienAdaptateursTest`, `IsolationSoutienTest` (RLS directe), `InspectionCatalogueTest` (politiques), `BilletControllerTest`, `BilletsPlateformeControllerTest` |
| Architecture | `ArchitectureTest` (registre et portée plateforme réservés à `locataire` et `soutien`), `ResidenceTest`, `ConventionsTestsTest` |
| Client | Vitest du module `soutien` (gateways, pages, modales, capture) |
| E2E | `st68-billetterie.spec.ts` (signalement, file, capture, réponse, reclassement, conflit 409 en modale, « Mes billets ») et `ecrans.spec.ts`, aux 4 largeurs |
| Performance | Plan JMeter `perf/plans/st68.jmx` **à écrire** (voir Limites) |

## Limites
- **Opérateur non tracé sur les actions de traitement** : la consultation d'une capture enregistre l'opérateur, mais une réponse,
  un reclassement ou un changement de statut n'enregistrent que l'auteur « EDITEUR » et l'heure. La console des tenants
  (module `locataire`) a la même lacune : un journal des actions de la plateforme, commun aux deux modules, est à décider.
- **Capture et renseignements de santé** : l'attestation du demandeur ne garantit pas que la capture ne montre aucun patient. Le
  risque résiduel est accepté dans l'ADR 0060 (chiffrement, lecture à la demande consignée, visibilité du demandeur).
- **Performance** : aucun plan JMeter ni volume de référence (§ 4.1 des SLO) pour la file et la synthèse ; l'index sur l'échéance
  courante est en place, le tir reste à faire.
- **Jours fériés** ignorés dans le calcul des jours ouvrables (hors périmètre).

## Statut
Livré sur `fonction/st68-billetterie`. Suite E2E complète, PIT et Stryker non exécutés (cadence de nuit).

## Hors périmètre
Notifications par courriel des réponses (à brancher sur le module `notification` plus tard), jours fériés, pièces jointes autres
que la capture, escalade automatique.
