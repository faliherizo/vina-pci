# MT-07 — Diagramme de séquence

```mermaid
sequenceDiagram
  actor U as Utilisateur
  participant S as Chaîne de sécurité (commun)
  participant R as ResolutionPermissions (identite)
  participant O as Module organisation
  U->>S: requête + jeton (tenant T, sub)
  S->>R: permissions(T, sub)
  R-->>S: tenant-entier ∪ par installation (+ identite.* si administrateur initial)
  S->>O: requête autorisée si la permission est détenue
  O->>R: installations autorisées pour organisation.lire
  O-->>U: données filtrées (autre installation → 404)
```
