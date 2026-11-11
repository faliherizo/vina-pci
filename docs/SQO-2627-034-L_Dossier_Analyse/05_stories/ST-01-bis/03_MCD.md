# ST-01 bis — MCD local

Précise `RESULTAT_LABO` du [MCD global](../../03_architecture/03_mcd_global.md) : les attributs qui changent d'une réception à
l'autre (statut, spécimen, organismes, séjour) vivent dans la version. `locataire_id` est présent sur chaque table, dans chaque
clé primaire, avec RLS forcée.

```mermaid
erDiagram
  PARAMETRES_LABORATOIRE {
    uuid locataire_id PK
    uuid catalogue_specimens_id "catalogue designe, facultatif"
    uuid catalogue_organismes_id "catalogue designe, facultatif"
    string codes_observation_organisme "0 a 20 codes OBX-3"
  }
  RESULTAT_LABO ||--|{ VERSION_RESULTAT : "versionne"
  RESULTAT_LABO {
    uuid id PK
    uuid patient_id "patient, port publie"
    string systeme_source UK "avec identifiant_source"
    string identifiant_source UK "OBR-3.1"
  }
  VERSION_RESULTAT {
    int rang PK
    string statut "PRELIMINAIRE, FINAL, CORRIGE"
    uuid sejour_id "facultatif"
    uuid type_specimen_id "valeur de catalogue"
    uuid_array organismes "valeurs de catalogue"
    datetime preleve_le
    datetime recu_le
  }
```
