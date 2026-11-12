# ST-02 — Diagramme de séquence

```mermaid
sequenceDiagram
  actor C as Conseillère PCI
  participant UI as Registre des cas (UI-38)
  participant API as CasController
  participant G as DeciderCasGestionnaire
  participant P as PorteeUtilisateur (MT-07)
  participant WF as ParametresSurveillance (workflow)
  participant R as CasRepository
  C->>UI: Décider (état d'arrivée, motif)
  UI->>API: POST /api/v1/surveillance/cas/{id}/decisions {version, etatId, motifId}
  API->>G: DeciderCasCommande(locataire, cas, version, choix, auteur)
  G->>R: charger(locataire, cas)
  G->>P: installation autorisée (surveillance.valider) ? [404 sinon]
  G->>WF: workflow configuré, motif en vigueur ? [422 / 400]
  G->>G: cas.decider : version (409), transition permise (422)
  G->>R: decider(cas, décision) — verrou de ligne, version comparée
  API-->>UI: 204
```
