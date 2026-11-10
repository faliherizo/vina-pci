# ST-06 — Diagramme de séquence

```mermaid
sequenceDiagram
  actor C as Conseillère PCI
  participant API as EclosionController
  participant G as RattacherCasGestionnaire
  participant R as EclosionRepository
  participant CL as CasLecture (port surveillance)
  C->>API: POST /api/v1/eclosions/{id}/cas {casId, justification}
  API->>G: RattacherCasCommande
  G->>R: charger(locataire, eclosion)
  G->>CL: cas visible dans la portée ?
  alt non
    G-->>API: 404
  else
    G->>R: enregistrer(lien + justification)
    API-->>C: 204
  end
```
