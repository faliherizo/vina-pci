# ST-04 — Diagramme de séquence

```mermaid
sequenceDiagram
  actor C as Conseillère PCI
  participant UI as Fiche patient (UI-36)
  participant P as SejourController (parcours)
  participant R as PrecautionController (precaution)
  participant S as PorteeUtilisateur (MT-07)
  C->>UI: Ouvrir la fiche
  UI->>P: GET /api/v1/patients/{id}/sejours
  P->>S: installations autorisées (parcours.lire)
  P-->>UI: 200 séjours visibles, mouvements (annulés marqués)
  UI->>R: GET /api/v1/patients/{id}/precautions?page=&taille=
  R->>S: installations autorisées (precaution.lire)
  R-->>UI: 200 {elements, total}
  C->>UI: Lever une précaution (modale)
  UI->>R: POST /api/v1/patients/{id}/precautions/{precautionId}/levee
  R-->>UI: 204, ou 400 motifLevee / fin, 422 déjà levée
```
