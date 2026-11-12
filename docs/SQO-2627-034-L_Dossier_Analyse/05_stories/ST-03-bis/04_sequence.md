# ST-03 bis — Diagramme de séquence

```mermaid
sequenceDiagram
  actor C as Conseillère PCI
  participant API as DenominateursController
  participant G as CalculerDenominateursGestionnaire
  participant P as PresenceSejours (port parcours)
  participant R as ExpositionLecture
  C->>API: GET /api/v1/expositions/denominateurs?installation&debut&fin
  API->>G: requête (portée exposition.lire)
  G->>P: patientsJours(installation, période)
  G->>R: expositions chevauchant la période
  G->>G: CalculDenominateurs (modes du tenant)
  API-->>C: patients-jours, jours-exposition, événements
```
