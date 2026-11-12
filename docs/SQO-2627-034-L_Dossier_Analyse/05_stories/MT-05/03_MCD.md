# MT-05 — Modèle de données

```mermaid
erDiagram
    TETE_JOURNAL_CONFIGURATION ||--o{ ENTREE_JOURNAL_CONFIGURATION : "dernier rang"
    TETE_JOURNAL_CONFIGURATION {
        uuid locataire_id PK
        bigint rang "dernier rang écrit"
        varchar empreinte "SHA-256 hexadécimal"
    }
    ENTREE_JOURNAL_CONFIGURATION {
        uuid locataire_id PK
        bigint rang PK "1, 2, … sans trou"
        timestamptz horodatage
        varchar acteur "sujet du jeton"
        varchar domaine "p. ex. referentiel.catalogue.creer"
        varchar famille "p. ex. referentiel.catalogue"
        varchar objet "identifiant de l'objet configuré"
        int version "par famille et objet"
        jsonb contenu "commande soumise, ≤ 64 Kio"
        varchar empreinte_precedente
        varchar empreinte
    }
```

- Schéma `audit` ; RLS **forcée** sur les deux tables ; le rôle applicatif a `SELECT, INSERT` sur `entree_journal_configuration`
  et `SELECT, INSERT, UPDATE` sur `tete_journal_configuration` (la tête avance ; elle ne prouve rien seule, la chaîne fait foi).
- Index : `(locataire_id, famille, objet, version)` unique ; `(locataire_id, horodatage)` ; `(locataire_id, acteur, horodatage)`.
- La tête est verrouillée (`SELECT … FOR UPDATE`) le temps d'écrire une entrée : rangs sans trou ni doublon par tenant.
