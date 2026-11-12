# ST-06 — Diagramme de séquence

```mermaid
sequenceDiagram
  actor C as Conseillère PCI
  participant API as RattachementController
  participant G as RattacherCasGestionnaire
  participant R as EclosionRepository
  participant O as ObservationCas (port surveillance)
  C->>API: POST /api/v1/eclosions/{id}/cas {casId, justification}
  API->>G: RattacherCasCommande
  G->>R: charger(locataire, eclosion)
  alt absente ou hors portée eclosion.gerer
    G-->>API: 404 eclosion.introuvable
  end
  G->>O: observes(locataire, {casId})
  alt cas absent ou hors portée
    G-->>API: 404 eclosion.cas.introuvable
  else
    G->>G: eclosion.rattacher(cas, justification, signature)
    G->>R: mettreAJour (verrou, version)
    API-->>C: 204
  end
```

```mermaid
sequenceDiagram
  actor C as Conseillère PCI
  participant API as EclosionController
  participant G as CloturerEclosionGestionnaire
  participant O as ObservationCas
  C->>API: POST /api/v1/eclosions/{id}/cloture {fin}
  API->>G: CloturerEclosionCommande
  G->>O: observes(locataire, cas rattachés)
  G->>G: eclosion.cloturer(fin, dernier début)
  alt fin < dernier cas
    G-->>API: 422 eclosion.cloture.anterieure-dernier-cas
  else
    API-->>C: 204
  end
```
