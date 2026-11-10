# ST-09 — MCD local

Extrait du [MCD global validé](../../03_architecture/03_mcd_global.md) limité à ce récit. `locataire_id` est présent sur chaque
entité (omis du diagramme) ; tout attribut de type, catégorie ou motif référence une valeur de catalogue du tenant.

```mermaid
erDiagram
  UTILISATEUR ||--o{ AFFECTATION : "est affecte"
  LOCATAIRE ||--o{ AFFECTATION : autorise
  LOCATAIRE ||--o{ ROLE : definit
  ROLE ||--o{ PERMISSION_ROLE : accorde
  AFFECTATION ||--o{ ATTRIBUTION_ROLE : recoit
  INSTALLATION |o--o{ ATTRIBUTION_ROLE : portee
```
