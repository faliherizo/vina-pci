# Modèle physique multi-tenant (PostgreSQL)

> Le modèle conceptuel (y compris les entités de tenant, d'accès et de configuration) est dans le
> [MCD global](03_mcd_global.md) §1–§2. Ce document fixe **comment** l'isolation est implantée en base.
> Décision : [ADR 0004](../../adr/0004-multi-locataire-base-partagee-rls.md).

## 1. Organisation physique

| Élément | Règle |
|---|---|
| Base | Une base PostgreSQL (≥ 16) partagée par les tenants d'une région d'hébergement. |
| Schémas | **Un schéma par module** (`locataire`, `referentiel`, `patient`, `audit`, …) ; aucun schéma par tenant. |
| Rôles | `pci_proprietaire` possède les schémas et exécute Liquibase ; `pci_application` (connexion de l'API) n'a que `USAGE` + `SELECT/INSERT/UPDATE` accordés **table par table**, n'est propriétaire d'aucune table et n'a pas `BYPASSRLS`. |
| Migrations | Liquibase, un changelog par module, changesets immuables, aucune donnée client ; données d'exemple uniquement dans le contexte `demo`. |
| Clés primaires | UUID générés par l'application (`GenerateurIdentifiant`), jamais séquentiels exposés. |

## 2. Gabarit d'une table métier

```sql
CREATE TABLE patient.identifiant_patient (
    id                  UUID        NOT NULL,
    locataire_id        UUID        NOT NULL,
    patient_id          UUID        NOT NULL,
    type_identifiant_id UUID        NOT NULL,          -- référence logique vers referentiel (autre module)
    installation_id     UUID,
    valeur_chiffree     BYTEA       NOT NULL,
    empreinte           BYTEA       NOT NULL,
    suffixe_visible     VARCHAR(8)  NOT NULL,
    CONSTRAINT identifiant_patient_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT identifiant_patient_patient_fk FOREIGN KEY (locataire_id, patient_id)
        REFERENCES patient.patient (locataire_id, id)  -- même tenant garanti par la clé composite
);
CREATE INDEX identifiant_patient_empreinte_idx ON patient.identifiant_patient (locataire_id, type_identifiant_id, empreinte);
ALTER TABLE patient.identifiant_patient ENABLE ROW LEVEL SECURITY;
ALTER TABLE patient.identifiant_patient FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON patient.identifiant_patient
    USING      (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
```

## 3. Portée de la transaction

Chaque adaptateur de persistance ouvre une transaction et appelle `PorteeLocataire.appliquer(locataireId)`, qui exécute
`SELECT set_config('app.locataire_id', :id, true)` : la valeur vit **le temps de la transaction**, rien ne fuit vers la requête
suivante qui réutilise la connexion du pool. Sans portée, `current_setting` renvoie vide, la politique compare à `NULL` et
**aucune ligne** n'est visible ni insérable : l'oubli échoue fermé.

## 4. Vérifications automatisées

| Test | Ce qu'il prouve |
|---|---|
| `InspectionCatalogueTest` | Chaque table des schémas métier a `locataire_id NOT NULL`, RLS activée **et forcée**, une politique `isolation_locataire`, une clé primaire commençant par `locataire_id`. |
| `RoleApplicationTest` | `pci_application` n'est propriétaire d'aucune table et n'a pas `BYPASSRLS`. |
| Suites d'isolation par adaptateur | Une ligne écrite pour A est invisible pour B, même en interrogeant directement par son identifiant. |

## 5. Tables hors tenant

Seul le **registre des tenants** (`locataire.locataire`) et le catalogue des **permissions** (défini par le code, non stocké) sont
globaux. Ils ne contiennent aucune donnée clinique. L'espace plateforme lit le registre via un rôle dédié, jamais les schémas métier.
