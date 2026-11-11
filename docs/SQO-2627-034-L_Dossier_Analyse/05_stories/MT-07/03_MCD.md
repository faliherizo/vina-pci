# MT-07 — MCD local

```mermaid
erDiagram
  ROLE ||--o{ PERMISSION_ROLE : accorde
  UTILISATEUR ||--o{ ATTRIBUTION : recoit
  ROLE ||--o{ ATTRIBUTION : "est attribue"
  INSTALLATION |o--o{ ATTRIBUTION : "restreint la portee (reference logique)"
  ROLE { uuid id PK "avec locataire_id" string code "unique par tenant" string nom }
  PERMISSION_ROLE { uuid role_id FK string permission "connue du logiciel" }
  UTILISATEUR { uuid id PK string sujet "unique par tenant" string nom_affiche boolean est_actif }
  ATTRIBUTION { uuid id PK uuid utilisateur_id FK uuid role_id FK uuid installation_id "null = tout le tenant" }
```
