# ST-02 — MCD local

Extrait du [MCD global validé](../../03_architecture/03_mcd_global.md) limité à ce récit. `locataire_id` est présent sur chaque
entité (omis du diagramme) ; tout attribut de type, catégorie ou motif référence une valeur de catalogue du tenant.

```mermaid
erDiagram
  PATIENT ||--o{ CAS : concerne
  VERSION_DEFINITION ||--o{ CAS : qualifie
  CAS ||--o{ DECISION_CAS : recoit
  CAS }o--o{ RESULTAT_LABO : "s'appuie sur"
  VALEUR_CATALOGUE ||--o{ DECISION_CAS : "decision configuree"
  VERSION_CONFIGURATION ||--o{ CAS : "workflow applique"
```
