# ST-03 — MCD local

Extrait du [MCD global validé](../../03_architecture/03_mcd_global.md) limité à ce récit. `locataire_id` est présent sur chaque
entité (omis du diagramme) ; tout attribut de type, catégorie ou motif référence une valeur de catalogue du tenant.

```mermaid
erDiagram
  DEFINITION_SURVEILLANCE ||--o{ VERSION_DEFINITION : versionne
  VERSION_DEFINITION ||--o{ EVALUATION : "est appliquee"
  EVALUATION |o--o| CAS : "produit"
  VALEUR_CATALOGUE ||--o{ DEFINITION_SURVEILLANCE : programme
  VALEUR_CATALOGUE ||--o{ VERSION_DEFINITION : denominateur
  PATIENT ||--o{ EXPOSITION : "expose a"
```
