# MT-01 — MCD local

Extrait du [MCD global](../../03_architecture/03_mcd_global.md) §1.

```mermaid
erDiagram
  LOCATAIRE {
    uuid locataire_id PK "identifiant du tenant (revendication du jeton)"
    string code UK "unique plateforme"
    string nom
    string statut "ACTIF, SUSPENDU (CLOS : MT-09)"
    json langues_actives "fr-CA obligatoire"
    string fuseau_horaire "IANA"
    string administrateur_initial "sujet du fournisseur d'identité"
    string motif_suspension
  }
```

RLS : `locataire_id = app.locataire_id` **ou** `app.portee = 'plateforme'` (posée par le seul module `locataire`).
