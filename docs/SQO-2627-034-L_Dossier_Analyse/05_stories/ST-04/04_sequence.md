# ST-04 — Diagramme de séquence

```mermaid
sequenceDiagram
  actor C as Conseillère PCI
  participant UI as Fiche patient (UI-04)
  participant API as ParcoursController
  participant L as ChronologieLecture (port)
  C->>UI: Ouvrir la chronologie
  UI->>API: GET /api/v1/patients/{id}/chronologie?apres=&taille=
  API->>L: lire(locataire, patient, portée, curseur)
  L-->>API: séjours, mouvements, précautions (paginé par curseur)
  API-->>UI: 200 {elements, curseurSuivant}
  UI-->>C: Ligne du temps + « Afficher plus »
```
