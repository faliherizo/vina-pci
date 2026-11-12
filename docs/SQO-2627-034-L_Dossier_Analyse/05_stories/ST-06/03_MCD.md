# ST-06 — MCD local

Extrait du [MCD global validé](../../03_architecture/03_mcd_global.md) limité à ce récit. `locataire_id` est présent sur chaque
entité (omis du diagramme) ; tout attribut de type, catégorie ou motif référence une valeur de catalogue du tenant.

```mermaid
erDiagram
  ECLOSION ||--o{ RATTACHEMENT : regroupe
  CAS ||--o{ RATTACHEMENT : "est rattache"
  ECLOSION ||--|{ LIEU_ECLOSION : touche
  ECLOSION ||--o{ MESURE_ECLOSION : prescrit
  VALEUR_CATALOGUE ||--o{ ECLOSION : "categorie, agent"
  PARAMETRES_ECLOSION ||--o{ REGLE_SIGNAL : definit
  ECLOSION {
    uuid id
    string numero "unique par tenant"
    uuid categorie_id
    uuid agent_id "facultatif"
    date debut
    date fin "a la cloture"
    int version
  }
  RATTACHEMENT {
    uuid cas_id "reference logique (surveillance)"
    string justification
    string rattache_par
    timestamptz rattache_le
  }
  REGLE_SIGNAL {
    uuid programme_id
    int seuil "2 a 50"
    int fenetre_jours "1 a 14"
  }
```

Tables : `eclosion.eclosion`, `eclosion.lieu`, `eclosion.mesure`, `eclosion.rattachement`, `eclosion.parametres` (règles de signal
en JSON typé). Aucune clé étrangère vers un autre module.
