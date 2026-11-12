# ST-08 — Diagramme de séquence (export nominatif)

```mermaid
sequenceDiagram
  actor G as Gestionnaire PCI
  participant API as ExportController
  participant H as ExporterCasGestionnaire
  participant S as StatistiquesCas (surveillance)
  participant P as IdentitesPatients (patient)
  participant J as audit (ExportNominatifEcouteur)
  G->>API: POST /api/v1/analytique/exports/cas {format, nominatif, motif}
  API->>H: commande (permission exporter-nominatif, motif)
  H->>S: liste des cas (portée, ≤ 1 000)
  alt nominatif
    H->>P: identités des patients
    H->>J: ExportNominatifProduit (synchrone, une entrée par patient)
  else dé-identifié
    H->>H: pseudonymes propres à l'export
  end
  H-->>API: tableau → FormatExport (CSV, XLSX, DOCX, PPTX)
  API-->>G: fichier
```
