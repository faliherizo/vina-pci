# ST-03 bis — MCD local

```mermaid
erDiagram
  PATIENT ||--o{ EXPOSITION : "expose a"
  VALEUR_CATALOGUE ||--o{ EXPOSITION : "type"
  PARAMETRES_EXPOSITION ||--o{ DENOMBREMENT : "associe un mode"
  SEJOUR }o--|| INSTALLATION : "patients-jours"
  EXPOSITION {
    uuid id
    uuid patient_id "reference logique (patient)"
    uuid type_id "valeur du catalogue designe"
    uuid installation_id
    timestamp debut
    timestamp fin "au retrait"
    string provenance "SAISIE, INTERFACE"
  }
  DENOMBREMENT {
    uuid type_id
    string mode "JOURS, EVENEMENTS"
  }
```

Tables : `exposition.exposition`, `exposition.parametres` (catalogue désigné, modes en JSON typé). `locataire_id` sur chaque table,
RLS forcée.
