# ST-10 — Diagramme de séquence

```mermaid
sequenceDiagram
  actor P as Pilote
  participant L as Lot de migration
  participant C as Pipeline d'intégration (mêmes règles que ST-01)
  participant R as Rapport de réconciliation
  P->>L: charger extraction (tenant explicite)
  L->>C: rejouer chaque enregistrement
  C-->>L: accepté / rejeté (cause)
  L->>R: volumes, écarts, échantillons
  R-->>P: procès-verbal
```
