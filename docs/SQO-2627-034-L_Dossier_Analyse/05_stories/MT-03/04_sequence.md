# MT-03 — Diagramme de séquence

```mermaid
sequenceDiagram
  actor A as Administrateur du tenant
  participant UI as PageInstallations (modale)
  participant API as InstallationController
  participant G as CreerUniteGestionnaire
  participant R as InstallationRepository
  participant U as UniteRepository
  A->>UI: Nouvelle unité (code, nom)
  UI->>API: POST /api/v1/installations/{id}/unites
  API->>G: CreerUniteCommande(locataire, installation, code, nom)
  G->>R: charger(locataire, installation)
  alt autre tenant ou inconnue
    G-->>API: 404
  else fermée
    G-->>API: 422 organisation.installation.fermee
  else
    G->>U: ajouter(unité) [409 si code pris]
    API-->>UI: 201
  end
```
