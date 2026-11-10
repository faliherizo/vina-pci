# ST-08 — MCD local

Extrait du [MCD global validé](../../03_architecture/03_mcd_global.md) limité à ce récit. `locataire_id` est présent sur chaque
entité (omis du diagramme) ; tout attribut de type, catégorie ou motif référence une valeur de catalogue du tenant.

```mermaid
erDiagram
  DEFINITION_INDICATEUR ||--o{ VALEUR_INDICATEUR : calcule
  MODELE_RAPPORT ||--o{ EXPORT : produit
  EXPORT ||--o| CONSULTATION_SENSIBLE : "si nominatif"
```
