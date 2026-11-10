# ST-12 — Diagramme de séquence

```mermaid
sequenceDiagram
  actor U as Pilote
  participant S as Centre de soutien (fournisseur)
  participant O as Observabilité
  U->>S: demande (P1..P4)
  S->>S: horodater, calculer échéances
  O-->>S: alerte technique (SLO dépassé)
  S-->>U: prise en charge, résolution, rapport
```
