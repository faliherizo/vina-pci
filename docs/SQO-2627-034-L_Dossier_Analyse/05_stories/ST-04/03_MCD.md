# ST-04 — MCD local

Extrait du [MCD global validé](../../03_architecture/03_mcd_global.md) limité à ce récit. `locataire_id` est présent sur chaque
entité (omis du diagramme) ; tout attribut de type, catégorie ou motif référence une valeur de catalogue du tenant.

```mermaid
erDiagram
  PATIENT ||--o{ SEJOUR : effectue
  INSTALLATION ||--o{ SEJOUR : accueille
  SEJOUR ||--o{ MOUVEMENT : comprend
  UNITE ||--o{ MOUVEMENT : localise
  PATIENT ||--o{ PRECAUTION : "fait l'objet"
  SEJOUR |o--o{ PRECAUTION : contexte
  VALEUR_CATALOGUE ||--o{ PRECAUTION : "type, motif, levee"
```
