# ST-11 — Diagramme de séquence

```mermaid
sequenceDiagram
  participant F as Fournisseur
  participant P as Pilotes
  participant T as Tenant de formation
  F->>P: plan et supports (approbation)
  F->>T: provisionner (gabarit, données fictives)
  P->>T: exercices par rôle
  F->>P: suivi post-formation
```
