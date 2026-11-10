# ST-02 — Diagramme de séquence

```mermaid
sequenceDiagram
  actor C as Conseillère PCI
  participant UI as Registre des cas (UI-03 / UI-17)
  participant API as CasController
  participant G as DeciderCasGestionnaire
  participant WF as Workflow publié (configuration)
  participant R as CasRepository
  C->>UI: Confirmer (motif)
  UI->>API: POST /api/v1/cas/{id}/decisions
  API->>G: DeciderCasCommande(locataire, cas, decision, motif, version)
  G->>R: charger(locataire, cas) [404 si hors tenant ou portée]
  G->>WF: transition autorisée ?
  alt interdite
    G-->>API: RegleMetierViolee → 422
  else version périmée
    G-->>API: ConflitMetier → 409
  else
    G->>R: enregistrer(cas + décision)
    API-->>UI: 204
  end
```
