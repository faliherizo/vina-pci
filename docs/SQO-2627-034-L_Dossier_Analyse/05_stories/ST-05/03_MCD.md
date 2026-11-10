# ST-05 — MCD local

Extrait du [MCD global validé](../../03_architecture/03_mcd_global.md) limité à ce récit. `locataire_id` est présent sur chaque
entité (omis du diagramme) ; tout attribut de type, catégorie ou motif référence une valeur de catalogue du tenant.

```mermaid
erDiagram
  PATIENT ||--o{ PORTAGE : "est porteur"
  VALEUR_CATALOGUE ||--o{ PORTAGE : agent
  PORTAGE ||--o{ ALERTE : declenche
  MOUVEMENT ||--o{ ALERTE : "a l'origine"
  INSTALLATION ||--o{ ALERTE : destinataire
```
