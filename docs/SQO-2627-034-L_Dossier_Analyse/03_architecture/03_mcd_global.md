# MCD global — version validée

> **Statut : validé pour le démarrage du développement** (revue du 9 novembre 2026, voir
> [validation de l'appel d'offres](../01_analyse/03_validation_appel_offres.md) §5–§6). Les attributs cliniques fins
> (champs de cas, critères) restent **configurables** et seront précisés en atelier PCI ; ils ne modifient pas ce modèle.
> Règles transverses : [multi-tenant](07_architecture_multitenant_parametrage.md). Implantation physique :
> [architecture logicielle §5](../../architecture/02-architecture-logicielle.md#5-persistance).

## 0. Principes de modélisation

1. **Tout est rattaché au tenant.** Chaque entité métier porte `locataire_id` ; il est omis des diagrammes pour la lisibilité
   (sauf §1) mais **présent partout**, inclus dans chaque unicité et dans chaque clé étrangère composite.
2. **Aucune liste figée.** Tout attribut « type », « catégorie », « agent », « motif » référence une `VALEUR_CATALOGUE` du tenant
   (§2), jamais une énumération du code. Les seules énumérations du code sont des **invariants techniques** : sensibilité
   (`FAIBLE`, `MODEREE`, `ELEVEE`), état de publication (`BROUILLON`, `PUBLIEE`, `RETIREE`), état d'identité
   (`PROVISOIRE`, `CONFIRMEE`, `FUSIONNEE`), portée d'identifiant (`LOCATAIRE`, `INSTALLATION`).
3. **Identifiants patient = données**, typés par un `TYPE_IDENTIFIANT` configuré par le tenant (NAM, numéro de dossier, NAS…).
4. **Champs complémentaires configurables** : les données facultatives d'une entité (sexe, langue, date de décès, champs cliniques
   d'un cas) sont des `VALEUR_CHAMP` typées par une `DEFINITION_CHAMP` du tenant ; seules les colonnes indispensables aux
   invariants (rapprochement d'identité, dates, liens) sont fixes.
5. **Historisation.** Un événement source n'est jamais écrasé ; une correction crée une nouvelle version. Suppression logique
   pour les données métier auditées ; purge physique seulement par la politique de rétention.
6. **Provenance.** Toute donnée importée porte `systeme_source`, `identifiant_source`, `message_id` et l'horodatage de réception.

## 1. Tenant, organisation et accès

```mermaid
erDiagram
  LOCATAIRE ||--o{ INSTALLATION : possede
  INSTALLATION ||--o{ UNITE : contient
  LOCATAIRE ||--o{ AFFECTATION : autorise
  UTILISATEUR ||--o{ AFFECTATION : "est affecte"
  LOCATAIRE ||--o{ ROLE : definit
  ROLE ||--o{ PERMISSION_ROLE : accorde
  AFFECTATION ||--o{ ATTRIBUTION_ROLE : recoit
  ROLE ||--o{ ATTRIBUTION_ROLE : "est attribue"
  INSTALLATION |o--o{ ATTRIBUTION_ROLE : "restreint la portee"
  VALEUR_CATALOGUE ||--o{ INSTALLATION : "type d'installation"

  LOCATAIRE {
    uuid id PK
    string code UK "unique plateforme"
    string nom
    string statut "ACTIF, SUSPENDU, CLOS"
    string langues_actives "fr-CA, en-CA"
    string fuseau_horaire
  }
  INSTALLATION {
    uuid id PK
    uuid locataire_id FK
    string code "unique par tenant"
    string nom
    uuid type_installation_id FK
    date active_du
    date active_au
  }
  UNITE {
    uuid id PK
    uuid locataire_id FK
    uuid installation_id FK
    string code "unique par installation"
    string nom
    date active_du
    date active_au
  }
  UTILISATEUR {
    uuid id PK
    string sujet_idp UK "sub du fournisseur d'identite"
    string nom_affiche
  }
  AFFECTATION {
    uuid id PK
    uuid locataire_id FK
    uuid utilisateur_id FK
    string statut
    date debut
    date fin
  }
  ROLE {
    uuid id PK
    uuid locataire_id FK
    string code "unique par tenant"
    json libelles
  }
  PERMISSION_ROLE {
    uuid role_id FK
    string permission "code defini par le logiciel"
  }
  ATTRIBUTION_ROLE {
    uuid id PK
    uuid affectation_id FK
    uuid role_id FK
    uuid installation_id FK "nul = tout le tenant"
  }
```

## 2. Référentiels et configuration dynamique

```mermaid
erDiagram
  CATALOGUE ||--o{ VALEUR_CATALOGUE : contient
  VALEUR_CATALOGUE ||--o{ CORRESPONDANCE_CODE : "est la cible"
  CONNECTEUR ||--o{ CORRESPONDANCE_CODE : "traduit"
  TYPE_IDENTIFIANT ||--o{ IDENTIFIANT_PATIENT : type
  CONFIGURATION ||--o{ VERSION_CONFIGURATION : versionne
  DEFINITION_CHAMP ||--o{ VALEUR_CHAMP : type

  CATALOGUE {
    uuid id PK
    string code "pathogene, type-isolement, type-installation, motif-levee, ..."
    json libelles
    string statut
  }
  VALEUR_CATALOGUE {
    uuid id PK
    uuid catalogue_id FK
    string code "unique par catalogue"
    json libelles "par langue active"
    int ordre
    boolean est_suspendue "MT-04 bis : réversible, distinct du retrait"
    date effet_du
    date effet_au
  }
  CORRESPONDANCE_CODE {
    uuid id PK
    uuid connecteur_id FK
    string code_source
    uuid valeur_catalogue_id FK
    int version
  }
  TYPE_IDENTIFIANT {
    uuid id PK
    string code "unique par tenant : NAM, DOSSIER, NAS ..."
    json libelles
    string portee "LOCATAIRE ou INSTALLATION"
    string algorithme_validation "AUCUNE, MOTIF, LUHN"
    string motif_validation "si MOTIF"
    string sensibilite "FAIBLE, MODEREE, ELEVEE"
    int caracteres_visibles
    boolean est_unique
    boolean exige_motif_demasquage
    boolean est_actif
    string justification_activation "obligatoire si ELEVEE"
    int version
  }
  CONFIGURATION {
    uuid id PK
    string domaine "formulaire, workflow, menu, tableau-de-bord, notification"
    string cle
    int version_publiee
  }
  VERSION_CONFIGURATION {
    uuid id PK
    uuid configuration_id FK
    int numero
    json contenu "valide par un schema versionne"
    string etat "BROUILLON, PUBLIEE, RETIREE"
    uuid auteur_id
    uuid approbateur_id
    datetime effet_du
  }
  DEFINITION_CHAMP {
    uuid id PK
    string entite "patient, cas, isolement, eclosion"
    string cle "stable, independante du libelle"
    json libelles
    string type_donnee "texte, date, nombre, booleen, choix"
    uuid catalogue_id FK "si choix"
    boolean est_obligatoire
    string sensibilite
    boolean est_actif
  }
```

## 3. Patient, identifiants et parcours

```mermaid
erDiagram
  PATIENT ||--o{ IDENTIFIANT_PATIENT : "est identifie par"
  INSTALLATION |o--o{ IDENTIFIANT_PATIENT : "emet (portee installation)"
  PATIENT ||--o{ VALEUR_CHAMP : complete
  PATIENT ||--o{ SEJOUR : effectue
  INSTALLATION ||--o{ SEJOUR : accueille
  SEJOUR ||--o{ MOUVEMENT : comprend
  UNITE ||--o{ MOUVEMENT : localise
  PATIENT ||--o{ FUSION_PATIENT : "absorbe"
  PATIENT ||--o{ PRECAUTION : "fait l'objet"
  SEJOUR |o--o{ PRECAUTION : contexte
  PATIENT ||--o{ PORTAGE : "est porteur"
  PRECAUTION ||--o| ORIGINE_REPRISE : "reprise avec (ST-54)"
  PATIENT ||--o{ RESULTAT_LABO : possede
  SEJOUR |o--o{ RESULTAT_LABO : "preleve pendant"

  PATIENT {
    uuid id PK
    string nom
    string prenom
    date date_naissance
    string etat_identite "PROVISOIRE, CONFIRMEE, FUSIONNEE"
    uuid fusionne_dans_id FK
    int version "verrou optimiste"
  }
  IDENTIFIANT_PATIENT {
    uuid id PK
    uuid patient_id FK
    uuid type_identifiant_id FK
    uuid installation_id FK "si portee INSTALLATION"
    bytes valeur_chiffree "AES-GCM, cle du tenant"
    bytes empreinte "HMAC pour recherche exacte"
    string suffixe_visible "caracteres_visibles derniers"
    string provenance "SAISIE ou code du connecteur"
    date valide_du
    date valide_au
  }
  VALEUR_CHAMP {
    uuid id PK
    uuid entite_id "patient, cas ..."
    uuid definition_champ_id FK
    json valeur
  }
  FUSION_PATIENT {
    uuid id PK
    uuid patient_conserve_id FK
    uuid patient_absorbe_id FK
    uuid auteur_id
    string motif
    datetime fusionne_le
  }
  SEJOUR {
    uuid id PK
    uuid patient_id FK
    uuid installation_id FK
    string numero_episode_source
    datetime admission
    datetime depart
    uuid type_sejour_id FK "catalogue"
  }
  MOUVEMENT {
    uuid id PK
    uuid sejour_id FK
    uuid unite_id FK
    string chambre
    string lit
    datetime debut
    datetime fin
    string message_id "provenance ADT"
  }
  PRECAUTION {
    uuid id PK
    uuid patient_id FK
    uuid sejour_id FK
    uuid type_precaution_id FK "catalogue"
    uuid motif_id FK "catalogue"
    datetime debut
    datetime fin
    uuid motif_levee_id FK "catalogue"
  }
  PORTAGE {
    uuid id PK
    uuid patient_id FK
    uuid agent_id FK "catalogue pathogene"
    string statut
    date debut
    date fin
    uuid cas_origine_id FK
    string origine_notes "ST-54, repris du systeme maison, 4000"
    date origine_prelevement_le "ST-54"
    string origine_resultat "ST-54, 100"
  }
  ORIGINE_REPRISE {
    uuid id PK "= id de la precaution reprise"
    string notes "4000, texte libre de sante"
    date prelevement_le
    string resultat "100"
  }
  RESULTAT_LABO {
    uuid id PK
    uuid patient_id FK
    uuid sejour_id FK
    uuid type_specimen_id FK "catalogue"
    uuid organisme_id FK "catalogue, par correspondance"
    datetime preleve_le
    string statut_resultat "preliminaire, final, corrige"
    string identifiant_source
    int version
  }
```

## 4. Surveillance, éclosions et alertes

```mermaid
erDiagram
  DEFINITION_SURVEILLANCE ||--o{ VERSION_DEFINITION : versionne
  VERSION_DEFINITION ||--o{ CAS : "a detecte ou qualifie"
  PATIENT ||--o{ CAS : concerne
  SEJOUR |o--o{ CAS : "rattache a"
  CAS ||--o{ DECISION_CAS : recoit
  CAS }o--o{ RESULTAT_LABO : "s'appuie sur"
  PATIENT ||--o{ EXPOSITION : "expose a"
  ECLOSION ||--o{ CAS_ECLOSION : regroupe
  CAS ||--o{ CAS_ECLOSION : "est rattache"
  ECLOSION ||--o{ LIEU_ECLOSION : touche
  ECLOSION ||--o{ MESURE_ECLOSION : prescrit
  CAS ||--o{ ALERTE : declenche
  PORTAGE ||--o{ ALERTE : declenche

  DEFINITION_SURVEILLANCE {
    uuid id PK
    string code "unique par tenant"
    uuid programme_id FK "catalogue : DACD, SARM, ERV, EPC, BAC, ISO, PAV..."
    json libelles
  }
  VERSION_DEFINITION {
    uuid id PK
    uuid definition_id FK
    int numero
    json criteres "declaratifs, strategies du code"
    json fenetres_et_seuils
    uuid denominateur_id FK "catalogue"
    string etat "BROUILLON, PUBLIEE, RETIREE"
    uuid approbateur_id
    date effet_du
  }
  CAS {
    uuid id PK
    uuid patient_id FK
    uuid sejour_id FK
    uuid version_definition_id FK
    uuid agent_id FK "catalogue"
    uuid installation_id FK
    uuid unite_id FK
    uuid statut_id FK "etat du workflow configure"
    uuid attribution_id FK "catalogue : nosocomial, communautaire..."
    datetime detecte_le
    string origine "AUTOMATIQUE ou MANUELLE"
  }
  DECISION_CAS {
    uuid id PK
    uuid cas_id FK
    uuid decision_id FK "catalogue"
    string motif
    uuid auteur_id
    datetime decide_le
  }
  EXPOSITION {
    uuid id PK
    uuid patient_id FK
    uuid sejour_id FK
    uuid type_exposition_id FK "catalogue : ventilateur, catheter, intervention..."
    datetime debut
    datetime fin
    string provenance
  }
  ECLOSION {
    uuid id PK
    string numero "unique par tenant"
    uuid categorie_id FK "catalogue"
    uuid agent_id FK "catalogue"
    uuid statut_id FK "workflow configure"
    date debut
    date fin
    string repris_de "systeme source d'une eclosion reprise (ST-50), nul sinon"
  }
  CAS_ECLOSION {
    uuid eclosion_id FK
    uuid cas_id FK
    string justification
    uuid auteur_id
  }
  LIEU_ECLOSION {
    uuid eclosion_id FK
    uuid installation_id FK
    uuid unite_id FK
  }
  MESURE_ECLOSION {
    uuid id PK
    uuid eclosion_id FK
    uuid type_mesure_id FK "catalogue"
    date debut
    date fin
  }
  ALERTE {
    uuid id PK
    uuid patient_id FK
    uuid type_alerte_id FK "catalogue"
    string statut
    uuid destinataire_installation_id FK
    datetime emise_le
    datetime accusee_le
    uuid accusee_par
  }
```

## 5. Intégration et audit

```mermaid
erDiagram
  CONNECTEUR ||--o{ MESSAGE_ENTRANT : recoit
  MESSAGE_ENTRANT ||--o| EXCEPTION_INTEGRATION : "peut produire"
  CONNECTEUR ||--o{ TRANSMISSION_SORTANTE : emet
  CAS ||--o{ TRANSMISSION_SORTANTE : "declare (SI-SPIN)"
  REPRISE ||--o{ LIGNE_REJETEE_REPRISE : "rapporte"

  CONNECTEUR {
    uuid id PK
    string code "unique par tenant"
    uuid systeme_id FK "catalogue : Clinibase CI, SICHELD, SIL-P, GIC..."
    string sens "ENTRANT, SORTANT"
    json parametres "non secrets"
    string reference_secret "cle dans le coffre, jamais la valeur"
    string etat
  }
  MESSAGE_ENTRANT {
    uuid id PK
    uuid connecteur_id FK
    string identifiant_message UK "idempotence, unique par connecteur"
    string type_evenement "ADT^A02, ORU^R01 ..."
    datetime recu_le
    string statut "RECU, TRAITE, REJETE, EN_EXCEPTION"
    int tentatives
  }
  EXCEPTION_INTEGRATION {
    uuid id PK
    uuid message_id FK
    string code_erreur
    string statut
    uuid assigne_a
    string resolution
  }
  TRANSMISSION_SORTANTE {
    uuid id PK
    uuid connecteur_id FK
    uuid cas_id FK
    string statut
    string accuse
    datetime emise_le
  }
  REPRISE {
    uuid id PK
    string nature "PORTAGE, PRECAUTION, CAS, ECLOSION"
    datetime charge_le
    string charge_par "sujet du pilote"
    int reprises
    int hors_profondeur "affiche Hors portee (ST-52)"
    int doublons
    int rejetees
    date depuis "ST-52, portee choisie, nulle avant ST-52"
    string agents "ST-52, codes retenus, vide = tous"
  }
  LIGNE_REJETEE_REPRISE {
    uuid reprise_id FK
    int ligne "numero de ligne, jamais la valeur"
    string cause "code stable"
  }
  JOURNAL_AUDIT {
    uuid id PK
    uuid acteur_id
    string action "CREER, MODIFIER, VALIDER, PUBLIER, EXPORTER, ..."
    string ressource
    uuid ressource_id
    json avant_apres "sans valeur sensible en clair"
    string correlation
    datetime horodatage
  }
  CONSULTATION_SENSIBLE {
    uuid id PK
    uuid acteur_id
    string nature "DEMASQUAGE_IDENTIFIANT, CONSULTATION_DOSSIER, EXPORT_NOMINATIF"
    uuid patient_id
    string motif
    string correlation
    datetime horodatage
  }
```

`JOURNAL_AUDIT` et `CONSULTATION_SENSIBLE` sont en **ajout seul** (droits SQL `INSERT, SELECT` uniquement) : aucune mise à jour,
aucune suppression hors purge de rétention. Ils ne contiennent jamais la valeur d'un identifiant.

## 5 bis. Soutien (ST-68, ADR 0060)

```mermaid
erDiagram
  BILLET ||--o{ MESSAGE_BILLET : "fil (au plus 200)"
  BILLET ||--o| CAPTURE_BILLET : "capture chiffrée"
  BILLET ||--o{ CONSULTATION_CAPTURE : "lectures de l'éditeur"

  BILLET {
    uuid id PK
    string demandeur "sujet du jeton, jamais le nom"
    string titre
    string description
    string ecran "chemin de la page"
    string priorite "P1, P2, P3, P4 (annexe 5)"
    string statut "NOUVEAU, PRIS_EN_CHARGE, EN_ATTENTE_DEMANDEUR, RESOLU, FERME"
    datetime echeance_prise_en_charge
    datetime echeance_resolution
  }
  MESSAGE_BILLET {
    uuid id PK
    uuid billet_id FK
    string auteur "DEMANDEUR, EDITEUR"
    string texte
    datetime envoye_le
  }
  CAPTURE_BILLET {
    uuid billet_id PK
    string type_capture "PNG, JPEG"
    bytes contenu "AES-256-GCM, clé par tenant"
  }
  CONSULTATION_CAPTURE {
    uuid id PK
    uuid billet_id FK
    string operateur "sujet de l'opérateur de l'éditeur"
    datetime consultee_le
  }
```

Seul module, avec `locataire`, ouvert à la **portée plateforme** : l'éditeur lit et traite les billets de tous les tenants, mais
n'en crée aucun (RLS d'insertion réservée au tenant). Rien ne se supprime : un billet se ferme.

## 6. Dictionnaire des données sensibles

| Donnée | Classe | Stockage | Affichage | Journal de consultation |
|---|---|---|---|---|
| Valeur d'identifiant de sensibilité `ELEVEE` (ex. NAS) | Renseignement personnel sensible | Chiffrée (AES-GCM) + empreinte HMAC | Masquée ; démasquage = permission + motif | Oui, à chaque démasquage |
| Valeur d'identifiant `MODEREE` (ex. NAM, n° de dossier) | Renseignement de santé (identifiant) | Chiffrée + empreinte | Masquée par défaut | Oui, au démasquage |
| Valeur d'identifiant `FAIBLE` | Identifiant technique | Chiffrée + empreinte | En clair | Non |
| Nom, prénom, date de naissance | Renseignement de santé | En clair sous RLS, disque chiffré | Selon permission `patient.lire` | Consultation du dossier |
| Résultats, cas, précautions, portage | Renseignement de santé | En clair sous RLS | Selon permission et portée | Consultation du dossier |
| Notes et prélèvement d'origine d'un portage ou d'une précaution repris (ST-54) | Renseignement de santé (texte libre) | En clair sous RLS forcée, disque chiffré ; jamais au journal ni au rapport de reprise | Replié sous le portage ou la précaution, selon `alerte.lire` / `precaution.lire` et la portée | Consultation du dossier |
| Contenu d'un message HL7 | Renseignement de santé | Conservé chiffré le temps de la rétention technique | Résumé masqué | Oui |
| Capture d'écran d'un billet de soutien (ST-68) | Peut contenir un renseignement de santé malgré l'attestation du demandeur | Chiffrée (AES-GCM, clé par tenant, données associées tenant et billet) | À la demande seulement, jamais en vignette | Oui, chaque lecture par l'éditeur, visible du demandeur |

## 7. Contraintes d'intégrité (implantées en base)

1. `locataire_id NOT NULL` sur chaque table ; **RLS activée et forcée** ; politique `locataire_id = current_setting('app.locataire_id')`.
2. Unicités : `(locataire_id, code)` pour chaque référentiel ; `(locataire_id, type_identifiant_id, installation_id, empreinte)`
   pour un identifiant **unique** (index partiel `WHERE est_actif`) ; `(locataire_id, connecteur_id, identifiant_message)` pour l'idempotence.
3. Clés étrangères **composites** `(locataire_id, id)` à l'intérieur d'un module : un identifiant du tenant A ne peut pas
   référencer un patient de B. Entre modules, la référence est logique (§8) et la RLS garantit le même cloisonnement.
4. `TYPE_IDENTIFIANT` de sensibilité `ELEVEE` actif ⇒ `justification_activation` non vide (contrainte `CHECK`).
5. `IDENTIFIANT_PATIENT.installation_id` obligatoire si et seulement si la portée du type est `INSTALLATION` (contrôle applicatif,
   le type pouvant être versionné).
6. Dates : `debut ≤ fin` partout où une période existe.
7. Aucune colonne ne contient de libellé d'interface : les libellés vivent dans `libelles` (JSON par langue) ou dans les fichiers
   de traduction du client.

## 8. Correspondance avec les modules

| Module | Entités |
|---|---|
| `locataire` | LOCATAIRE |
| `identite` | UTILISATEUR, AFFECTATION, ROLE, PERMISSION_ROLE, ATTRIBUTION_ROLE |
| `organisation` | INSTALLATION, UNITE |
| `referentiel` | CATALOGUE, VALEUR_CATALOGUE, CORRESPONDANCE_CODE, TYPE_IDENTIFIANT |
| `configuration` | CONFIGURATION, VERSION_CONFIGURATION, DEFINITION_CHAMP |
| `patient` | PATIENT, IDENTIFIANT_PATIENT, VALEUR_CHAMP (patient), FUSION_PATIENT |
| `parcours` | SEJOUR, MOUVEMENT |
| `precaution` | PRECAUTION, ORIGINE_REPRISE (ST-54) |
| `laboratoire` | RESULTAT_LABO |
| `surveillance` | DEFINITION_SURVEILLANCE, VERSION_DEFINITION, CAS, DECISION_CAS |
| `exposition` | EXPOSITION, PARAMETRES_EXPOSITION (ADR de ST-03 bis) |
| `eclosion` | ECLOSION, CAS_ECLOSION, LIEU_ECLOSION, MESURE_ECLOSION |
| `alerte` | PORTAGE (origine reprise comprise, ST-54), ALERTE |
| `integration` | CONNECTEUR, MESSAGE_ENTRANT, EXCEPTION_INTEGRATION, TRANSMISSION_SORTANTE, REPRISE et LIGNE_REJETEE_REPRISE (tables `reprise`, `reprise_rejet` ; ST-47 à ST-52, ADR 0050) |
| `audit` | JOURNAL_AUDIT, CONSULTATION_SENSIBLE |
| `mortalite` | DECES (ST-22, ST-34) |
| `extraction` | CLE_EXTRACTION (ST-45, ADR 0049) : clé d'extraction personnelle, seule l'empreinte du secret est conservée |
| `soutien` | BILLET, MESSAGE_BILLET, CAPTURE_BILLET, CONSULTATION_CAPTURE (ST-68, ADR 0060) |

Un module ne lit jamais les tables d'un autre : il passe par un port de lecture (vue) ou un événement de domaine. Les clés
étrangères **inter-modules** (ex. `IDENTIFIANT_PATIENT.type_identifiant_id`) sont des **références logiques** vérifiées par
l'application, pas des contraintes SQL entre schémas, afin que chaque module reste déployable et migrable seul.

## Multi-tenant et paramétrage

Les règles transverses sont définies **une seule fois** dans [`07_architecture_multitenant_parametrage.md`](07_architecture_multitenant_parametrage.md).
