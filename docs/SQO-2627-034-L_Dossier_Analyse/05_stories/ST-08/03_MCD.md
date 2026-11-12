# ST-08 — MCD local

```mermaid
erDiagram
  INDICATEUR }o--|| VALEUR_CATALOGUE : "programme"
  INDICATEUR }o--o{ VALEUR_CATALOGUE : "etats retenus"
  INDICATEUR }o--o| VALEUR_CATALOGUE : "type d'exposition (denominateur)"
  INDICATEUR {
    uuid id
    string code "unique par tenant"
    json libelles
    string denominateur "PATIENTS_JOURS, EXPOSITION"
    int multiplicateur
    int version
  }
```

Table : `analytique.indicateur` (états retenus en JSON typé). Le journal `EXPORT_NOMINATIF` est écrit dans
`audit.consultation_sensible` par le module `audit` (événement `ExportNominatifProduit`).
