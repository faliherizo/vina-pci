# ST-02 — MCD local

Extrait du [MCD global validé](../../03_architecture/03_mcd_global.md) limité à ce récit. `locataire_id` est présent sur chaque
entité (omis du diagramme) ; tout attribut de type, catégorie ou motif référence une valeur de catalogue du tenant.

```mermaid
erDiagram
  PATIENT ||--o{ CAS : concerne
  VERSION_DEFINITION |o--o{ CAS : "qualifie (cas détecté)"
  RESULTAT_LABO |o--o{ CAS : "s'appuie sur (cas détecté)"
  VALEUR_CATALOGUE ||--o{ CAS : "programme, état courant"
  CAS ||--o{ DECISION_CAS : recoit
  VALEUR_CATALOGUE ||--o{ DECISION_CAS : "états de départ et d'arrivée, motif"
  PARAMETRES_SURVEILLANCE ||--|| WORKFLOW_CAS : "état initial, transitions"
```

| Entité | Attributs propres |
|---|---|
| CAS | programme, installation (facultative), date de début, origine (définition + version + résultat, ou auteur de la déclaration), signalé le, état (vide : état initial), version |
| DECISION_CAS | état de départ, état d'arrivée, motif, auteur, décidé le, version de définition appliquée (cas détecté) |
| WORKFLOW_CAS | catalogue des états, catalogue des motifs, état initial, transitions (départ, arrivée) |
