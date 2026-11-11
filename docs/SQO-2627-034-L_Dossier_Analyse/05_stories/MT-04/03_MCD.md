# MT-04 — MCD local

Extrait du [MCD global](../../03_architecture/03_mcd_global.md) §2 ; `locataire_id` sur chaque entité et dans chaque clé étrangère.

```mermaid
erDiagram
  CATALOGUE ||--o{ VALEUR_CATALOGUE : contient
  VALEUR_CATALOGUE ||--o{ CORRESPONDANCE_CODE : "est la cible"
  VALEUR_CATALOGUE |o--o{ INSTALLATION : "type d'installation (module organisation)"
  CATALOGUE |o--o| PARAMETRE_ORGANISATION : "designe comme catalogue des types (module organisation)"
  CATALOGUE {
    uuid id PK
    string code "unique par tenant : type-installation, pathogene..."
    json libelles "fr-CA, en-CA"
  }
  VALEUR_CATALOGUE {
    uuid id PK
    uuid catalogue_id FK "meme tenant"
    string code "unique par catalogue"
    json libelles
    int ordre
    date effet_du
    date effet_au "retrait, exclue"
  }
  CORRESPONDANCE_CODE {
    uuid id PK
    uuid catalogue_id FK
    string systeme_source "SIL-P... ; connecteur a ST-01"
    string code_source
    uuid valeur_catalogue_id FK "meme catalogue"
    date effet_du
    date effet_au "remplacement, exclue"
  }
```

`PARAMETRE_ORGANISATION` : une ligne par tenant (`locataire_id` clé primaire), `catalogue_types_installation_id` facultatif,
référence logique sans clé étrangère vers le module referentiel.

Contrainte : index unique partiel `(locataire_id, systeme_source, catalogue_id, code_source) WHERE effet_au IS NULL`.
