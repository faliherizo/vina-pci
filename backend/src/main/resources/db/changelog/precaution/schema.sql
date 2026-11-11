--liquibase formatted sql

--changeset pci:precaution:001-precaution
-- Paramètres des précautions du tenant et précautions additionnelles des patients (ST-04). Persistance Spring Data JPA /
-- Hibernate (ADR 0009) ; références logiques au patient, à l'installation et aux valeurs de catalogue (aucune clé étrangère vers
-- un autre module).
CREATE SCHEMA IF NOT EXISTS precaution;
CREATE TABLE precaution.parametres (
    locataire_id              UUID NOT NULL,
    catalogue_types_id        UUID,
    catalogue_motifs_id       UUID,
    catalogue_motifs_levee_id UUID,
    CONSTRAINT parametres_pk PRIMARY KEY (locataire_id)
);
CREATE TABLE precaution.precaution (
    locataire_id    UUID      NOT NULL,
    id              UUID      NOT NULL,
    patient_id      UUID      NOT NULL,
    installation_id UUID      NOT NULL,
    type_id         UUID      NOT NULL,
    motif_id        UUID      NOT NULL,
    debut           TIMESTAMP NOT NULL,
    fin             TIMESTAMP,
    motif_levee_id  UUID,
    CONSTRAINT precaution_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT precaution_periode_ck CHECK (fin IS NULL OR fin >= debut),
    CONSTRAINT precaution_levee_ck CHECK ((fin IS NULL) = (motif_levee_id IS NULL))
);
CREATE INDEX precaution_patient_ix ON precaution.precaution (locataire_id, patient_id, debut DESC);
--rollback DROP TABLE precaution.precaution;
--rollback DROP TABLE precaution.parametres;
--rollback DROP SCHEMA precaution;

--changeset pci:precaution:002-isolation
ALTER TABLE precaution.parametres ENABLE ROW LEVEL SECURITY;
ALTER TABLE precaution.parametres FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON precaution.parametres
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE precaution.precaution ENABLE ROW LEVEL SECURITY;
ALTER TABLE precaution.precaution FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON precaution.precaution
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT USAGE ON SCHEMA precaution TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON precaution.parametres, precaution.precaution TO ${role_application};
--rollback REVOKE ALL ON precaution.parametres, precaution.precaution FROM ${role_application};
--rollback REVOKE USAGE ON SCHEMA precaution FROM ${role_application};
