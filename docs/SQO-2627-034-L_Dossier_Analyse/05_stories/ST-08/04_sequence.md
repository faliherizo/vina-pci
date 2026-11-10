# ST-08 — Diagramme de séquence

```mermaid
sequenceDiagram
  actor G as Gestionnaire PCI
  participant API as RapportController
  participant L as IndicateursLecture (projection)
  participant E as StrategieExport (xlsx, csv...)
  G->>API: GET /api/v1/indicateurs?periode=&installation=
  API->>L: lire(locataire, critères, portée)
  L-->>API: valeurs + définitions
  G->>API: POST /api/v1/exports {modele, format}
  API->>E: produire (masquage selon permission)
  API-->>G: fichier
```
