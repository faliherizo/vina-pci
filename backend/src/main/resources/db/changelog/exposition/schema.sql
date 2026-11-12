--liquibase formatted sql

--changeset pci:exposition:001-expositions
-- Expositions des patients (dispositifs, interventions, séances) et paramètres du tenant (ST-03 bis). Persistance Spring Data JPA /
-- Hibernate (ADR 0009) ; références logiques au patient, à l'installation et aux valeurs de catalogue (aucune clé étrangère vers
-- un autre module).
CREATE SCHEMA IF NOT EXISTS exposition;
CREATE TABLE exposition.parametres (
    locataire_id         UUID  NOT NULL,
    catalogue_types_id   UUID,
    denombrements        JSONB NOT NULL DEFAULT '{}'::jsonb,
    CONSTRAINT parametres_pk PRIMARY KEY (locataire_id)
);
CREATE TABLE exposition.exposition (
    locataire_id    UUID         NOT NULL,
    id              UUID         NOT NULL,
    patient_id      UUID         NOT NULL,
    type_id         UUID         NOT NULL,
    installation_id UUID         NOT NULL,
    debut           TIMESTAMP    NOT NULL,
    provenance      VARCHAR(20)  NOT NULL,
    declare_par     VARCHAR(255) NOT NULL,
    declare_le      TIMESTAMPTZ  NOT NULL,
    fin             TIMESTAMP,
    retire_par      VARCHAR(255),
    retire_le       TIMESTAMPTZ,
    CONSTRAINT exposition_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT exposition_periode_ck CHECK (fin IS NULL OR fin >= debut),
    CONSTRAINT exposition_provenance_ck CHECK (provenance IN ('SAISIE', 'INTERFACE')),
    CONSTRAINT exposition_retrait_ck CHECK ((fin IS NULL) = (retire_par IS NULL) AND (fin IS NULL) = (retire_le IS NULL))
);
CREATE INDEX exposition_patient_ix ON exposition.exposition (locataire_id, patient_id, debut DESC);
CREATE INDEX exposition_installation_ix ON exposition.exposition (locataire_id, installation_id, debut);
--rollback DROP TABLE exposition.exposition;
--rollback DROP TABLE exposition.parametres;
--rollback DROP SCHEMA exposition;

--changeset pci:exposition:002-isolation
ALTER TABLE exposition.parametres ENABLE ROW LEVEL SECURITY;
ALTER TABLE exposition.parametres FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON exposition.parametres
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE exposition.exposition ENABLE ROW LEVEL SECURITY;
ALTER TABLE exposition.exposition FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON exposition.exposition
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT USAGE ON SCHEMA exposition TO ${role_application};
-- Une exposition se retire (UPDATE) ; rien ne se supprime (EF-018).
GRANT SELECT, INSERT, UPDATE ON exposition.parametres, exposition.exposition TO ${role_application};
--rollback REVOKE ALL ON exposition.parametres, exposition.exposition FROM ${role_application};
--rollback REVOKE USAGE ON SCHEMA exposition FROM ${role_application};
