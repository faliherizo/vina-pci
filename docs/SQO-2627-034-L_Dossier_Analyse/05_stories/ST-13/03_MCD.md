# ST-13 — MCD local

Extrait du [MCD global validé](../../03_architecture/03_mcd_global.md) limité à ce récit. `locataire_id` est présent sur chaque
entité (omis du diagramme) ; tout attribut de type, catégorie ou motif référence une valeur de catalogue du tenant.

```mermaid
erDiagram
  TYPE_IDENTIFIANT ||--o{ IDENTIFIANT_PATIENT : type
  PATIENT ||--o{ IDENTIFIANT_PATIENT : "est identifie par"
  INSTALLATION |o--o{ IDENTIFIANT_PATIENT : "emet (portee installation)"
  PATIENT ||--o{ CONSULTATION_SENSIBLE : "fait l'objet"
  TYPE_IDENTIFIANT {
    string code
    string portee
    string algorithme_validation
    string sensibilite
    int caracteres_visibles
    boolean est_unique
    boolean exige_motif_demasquage
    boolean est_actif
    string justification_activation
  }
  IDENTIFIANT_PATIENT {
    bytes valeur_chiffree
    bytes empreinte
    string suffixe_visible
  }
```
