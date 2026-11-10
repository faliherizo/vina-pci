# ST-10 — MCD local

Extrait du [MCD global validé](../../03_architecture/03_mcd_global.md) limité à ce récit. `locataire_id` est présent sur chaque
entité (omis du diagramme) ; tout attribut de type, catégorie ou motif référence une valeur de catalogue du tenant.

```mermaid
erDiagram
  LOT_MIGRATION ||--o{ ENREGISTREMENT_SOURCE : contient
  ENREGISTREMENT_SOURCE |o--o| MESSAGE_ENTRANT : "rejoue comme"
  LOT_MIGRATION ||--o{ ECART_MIGRATION : produit
```
