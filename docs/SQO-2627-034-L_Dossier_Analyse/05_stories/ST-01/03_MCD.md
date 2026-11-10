# ST-01 — MCD local

Extrait du [MCD global validé](../../03_architecture/03_mcd_global.md) limité à ce récit. `locataire_id` est présent sur chaque
entité (omis du diagramme) ; tout attribut de type, catégorie ou motif référence une valeur de catalogue du tenant.

```mermaid
erDiagram
  CONNECTEUR ||--o{ MESSAGE_ENTRANT : recoit
  MESSAGE_ENTRANT ||--o| EXCEPTION_INTEGRATION : produit
  CONNECTEUR ||--o{ CORRESPONDANCE_CODE : traduit
  CORRESPONDANCE_CODE }o--|| VALEUR_CATALOGUE : cible
  MESSAGE_ENTRANT ||--o{ SEJOUR : "cree ou met a jour"
  SEJOUR ||--o{ MOUVEMENT : comprend
  MESSAGE_ENTRANT ||--o{ RESULTAT_LABO : "cree ou corrige"
  PATIENT ||--o{ IDENTIFIANT_PATIENT : "rapproche par empreinte"
  PATIENT ||--o{ SEJOUR : effectue
```
