# ST-03 — Diagramme de séquence

```mermaid
sequenceDiagram
  participant EVT as Événement (résultat, mouvement, exposition)
  participant M as MoteurSurveillance
  participant D as Définitions publiées (tenant)
  participant S as Stratégies de critères (code)
  participant R as CasRepository
  EVT->>M: événement de domaine (locataire)
  M->>D: versions applicables à la date de l'événement
  loop chaque version
    M->>S: évaluer critères (paramètres de la version)
    S-->>M: satisfait / non satisfait + justification
  end
  alt au moins une définition satisfaite
    M->>R: créer cas candidat (version, justification)
  else
    M->>M: tracer l'évaluation négative
  end
```
