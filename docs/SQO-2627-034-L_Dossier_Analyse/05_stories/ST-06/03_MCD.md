# ST-06 — MCD local

Extrait du [MCD global validé](../../03_architecture/03_mcd_global.md) limité à ce récit. `locataire_id` est présent sur chaque
entité (omis du diagramme) ; tout attribut de type, catégorie ou motif référence une valeur de catalogue du tenant.

```mermaid
erDiagram
  ECLOSION ||--o{ CAS_ECLOSION : regroupe
  CAS ||--o{ CAS_ECLOSION : "est rattache"
  ECLOSION ||--o{ LIEU_ECLOSION : touche
  ECLOSION ||--o{ MESURE_ECLOSION : prescrit
  VALEUR_CATALOGUE ||--o{ ECLOSION : "categorie, agent"
```
