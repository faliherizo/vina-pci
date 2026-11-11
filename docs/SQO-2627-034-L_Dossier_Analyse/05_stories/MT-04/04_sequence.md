# MT-04 — Diagramme de séquence

```mermaid
sequenceDiagram
  actor A as Administrateur du tenant
  participant UI as PageCatalogues (modale)
  participant API as CorrespondanceController
  participant G as CreerCorrespondanceGestionnaire
  participant V as ValeurCatalogueRepository
  participant C as CorrespondanceRepository
  A->>UI: Nouvelle correspondance (système, code source, valeur)
  UI->>API: POST /api/v1/referentiels/catalogues/{id}/correspondances
  API->>G: CreerCorrespondanceCommande(locataire, catalogue, système, code, valeur)
  G->>V: charger(locataire, valeur)
  alt autre catalogue, autre tenant ou retirée
    G-->>API: 400 sur valeurId
  else en vigueur
    G->>C: ajouter(correspondance) [index unique partiel]
    alt déjà une correspondance en vigueur
      C-->>API: 409 referentiel.correspondance.collision
    else
      API-->>UI: 201
    end
  end
  Note over API,C: ST-01 : ResolutionCodes.resoudre(locataire, système, catalogue, code, date) → valeur | sans correspondance
