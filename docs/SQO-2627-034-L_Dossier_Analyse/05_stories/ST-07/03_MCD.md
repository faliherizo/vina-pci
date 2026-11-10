# ST-07 — MCD local

Extrait du [MCD global validé](../../03_architecture/03_mcd_global.md) limité à ce récit. `locataire_id` est présent sur chaque
entité (omis du diagramme) ; tout attribut de type, catégorie ou motif référence une valeur de catalogue du tenant.

```mermaid
erDiagram
  CAS ||--o{ TRANSMISSION_SORTANTE : declare
  CONNECTEUR ||--o{ TRANSMISSION_SORTANTE : emet
  TRANSMISSION_SORTANTE ||--o| EXCEPTION_INTEGRATION : "peut produire"
```
