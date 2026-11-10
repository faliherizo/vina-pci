# MT-03 — MCD local

Extrait du [MCD global](../../03_architecture/03_mcd_global.md) §1 ; `locataire_id` sur chaque entité.

```mermaid
erDiagram
  INSTALLATION ||--o{ UNITE : contient
  INSTALLATION |o--o{ IDENTIFIANT_PATIENT : "emet (reference logique, module patient)"
  INSTALLATION {
    uuid id PK
    string code "unique par tenant"
    string nom
    date active_du
    date active_au "fermeture, exclue"
  }
  UNITE {
    uuid id PK
    uuid installation_id FK "meme tenant"
    string code "unique par installation"
    string nom
  }
```
