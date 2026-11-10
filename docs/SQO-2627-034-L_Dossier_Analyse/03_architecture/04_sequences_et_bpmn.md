# Séquences et processus BPMN 2.0

## 1. Séquence — résultat de laboratoire vers cas candidat
```mermaid
sequenceDiagram
  participant LAB as SIL-P
  participant INT as Intégration
  participant MQ as File d'événements
  participant PCI as Service PCI
  participant RULE as Moteur de règles
  participant DB as Base PCI
  participant USER as Conseillère PCI
  LAB->>INT: Résultat laboratoire
  INT->>INT: Valider format / identité / doublon
  INT->>MQ: Publier événement normalisé
  MQ->>PCI: Consommer résultat
  PCI->>DB: Rapprocher patient et séjour
  PCI->>RULE: Évaluer définitions applicables
  RULE-->>PCI: Candidat / non-candidat + justification
  PCI->>DB: Enregistrer candidat et provenance
  PCI-->>USER: Présenter tâche de validation
  USER->>PCI: Confirmer / exclure / demander correction
  PCI->>DB: Enregistrer décision et audit
```

## 2. Séquence — transfert et alerte porteur
```mermaid
sequenceDiagram
  participant ADT as Système ADT
  participant INT as Intégration
  participant PCI as Plateforme PCI
  participant DB as Référentiel régional
  participant ALERT as Notification
  participant DEST as Équipe PCI destination
  ADT->>INT: Mouvement patient
  INT->>PCI: Événement ADT normalisé
  PCI->>DB: Mettre à jour séjour / localisation
  PCI->>DB: Rechercher portage actif et isolement
  alt Porteur ou précaution applicable
    PCI->>ALERT: Créer alerte contextualisée
    ALERT-->>DEST: Alerte selon règles de diffusion
    DEST->>PCI: Accuser réception / consulter dossier
    PCI->>DB: Tracer prise en charge
  else Aucun signal
    PCI->>DB: Tracer mouvement traité
  end
```

## 3. Séquence — gestion d'éclosion
```mermaid
sequenceDiagram
  participant RULE as Moteur de règles
  participant PCI as Plateforme PCI
  participant USER as Conseillère PCI
  participant DB as Base PCI
  participant DASH as Tableau de bord
  RULE->>PCI: Signal de regroupement de cas
  PCI->>DB: Enregistrer signal
  PCI-->>USER: Proposer investigation
  USER->>PCI: Ouvrir enquête / créer éclosion
  PCI->>DB: Créer éclosion
  USER->>PCI: Associer cas et lieux
  PCI->>DB: Enregistrer liens et mesures
  PCI->>DASH: Actualiser indicateurs
  DASH-->>USER: Courbe / chronologie / liste des cas
```

## 4. BPMN 2.0 — processus de surveillance (vue textuelle)
Le diagramme ci-dessous est une vue de processus BPMN simplifiée. Les pools/lanes représentent les participants; les événements et gateways sont nommés. Pour un modèle BPMN 2.0 exécutable/importable, formaliser ensuite les identifiants BPMN, événements de message, tâches de service et associations de données dans un outil BPMN.

```mermaid
flowchart TB
  subgraph S1["Pool : Système source (ADT / SIL-P)"]
    A((Événement de départ : donnée clinique disponible))
    B[Émettre message patient / séjour / résultat]
  end
  subgraph S2["Pool : Plateforme PCI"]
    C[Réceptionner message]
    D{Message valide et identité rapprochée ?}
    E[Mettre en quarantaine et créer anomalie]
    F[Normaliser et enregistrer événement]
    G[Évaluer les règles de surveillance]
    H{Cas candidat détecté ?}
    I[Tracer absence de cas]
    J[Créer cas candidat]
  end
  subgraph S3["Pool : Équipe PCI"]
    K[Examiner le cas]
    L{Cas confirmé ?}
    M[Confirmer et classifier]
    N[Exclure / demander complément]
    O[Déterminer mesures PCI]
  end
  subgraph S4["Pool : Plateforme PCI"]
    P[Créer alertes et actualiser rapports]
    Q((Événement de fin : traitement tracé))
  end
  A --> B --> C --> D
  D -- Non --> E --> Q
  D -- Oui --> F --> G --> H
  H -- Non --> I --> Q
  H -- Oui --> J --> K --> L
  L -- Oui --> M --> O --> P --> Q
  L -- Non --> N --> Q
```

## 5. Éléments BPMN à détailler avec le client
- Événements de début par flux (résultat, admission, transfert, signalement manuel).
- Délais d'attente, événements temporisés et règles d'escalade.
- Tâches humaines PCI vs tâches automatiques.
- Cas de données incomplètes, identité incertaine, résultats corrigés et doublons.
- Points de décision selon les définitions provinciales de surveillance.

## 6. Séquence — création d'un patient avec identifiants (ST-13)
```mermaid
sequenceDiagram
  actor CPCI as Conseillère PCI
  participant UI as Portail (modale « Nouveau patient »)
  participant API as PatientController
  participant G as CreerPatientGestionnaire
  participant REF as TypesIdentifiantPatient (port → module referentiel)
  participant CH as ChiffrementIdentifiants (port)
  participant REPO as PatientRepository
  CPCI->>UI: Saisir nom, naissance, identifiants
  UI->>API: POST /api/v1/patients (jeton : locataire)
  API->>G: CreerPatientCommande(LocataireId, ...)
  G->>REF: types actifs du tenant
  alt type inconnu, inactif ou valeur invalide (Luhn, motif)
    G-->>API: ValidationEchouee (code par champ)
    API-->>UI: 400 RFC 9457
  else identifiant unique déjà attribué
    G-->>API: ConflitMetier patient.identifiant.deja-attribue
    API-->>UI: 409
  else valide
    G->>CH: chiffrer + empreinte (clé du tenant)
    G->>REPO: enregistrer(Patient)
    API-->>UI: 201 Location /api/v1/patients/{id}
  end
```

## 7. Séquence — démasquage audité d'un identifiant (ST-13)
```mermaid
sequenceDiagram
  actor U as Utilisateur autorisé
  participant UI as Portail (modale « Afficher l'identifiant »)
  participant API as PatientController
  participant G as DemasquerIdentifiantGestionnaire
  participant REPO as PatientRepository
  participant CH as ChiffrementIdentifiants
  participant AUD as JournalConsultation (port → module audit)
  U->>UI: Demander l'affichage, saisir le motif
  UI->>API: POST /api/v1/patients/{id}/identifiants/{identifiantId}/demasquage {motif}
  API->>API: permission patient.identifiant.demasquer ?
  alt permission absente
    API-->>UI: 403
  else patient d'un autre tenant
    G-->>API: RessourceIntrouvable → 404
  else motif exigé et absent
    G-->>API: ValidationEchouee → 400
  else
    G->>REPO: charger (LocataireId, PatientId)
    G->>CH: déchiffrer (clé du tenant)
    G->>AUD: consigner DEMASQUAGE (acteur, patient, type, motif) — même transaction
    API-->>UI: 200 {valeur} Cache-Control: no-store
  end
```

## Multi-tenant et paramétrage

Les règles transverses (isolation par tenant, aucune référence fonctionnelle figée, administration par tenant, critères d'acceptation MT-CA-1 à MT-CA-8) sont définies **une seule fois** dans [`07_architecture_multitenant_parametrage.md`](07_architecture_multitenant_parametrage.md). Ce document s'y conforme et ne les répète pas.
