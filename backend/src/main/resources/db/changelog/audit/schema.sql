--liquibase formatted sql

--changeset pci:audit:001-consultation-sensible
-- Journal de consultation (preuve, Contrat 10.15.04) : ajout seul. Ne contient jamais la valeur consultée.
CREATE SCHEMA IF NOT EXISTS audit;
CREATE TABLE audit.consultation_sensible (
    locataire_id UUID         NOT NULL,
    id           UUID         NOT NULL,
    acteur       VARCHAR(255) NOT NULL,
    nature       VARCHAR(40)  NOT NULL,
    patient_id   UUID         NOT NULL,
    element_id   UUID         NOT NULL,
    motif        VARCHAR(500),
    horodatage   TIMESTAMPTZ  NOT NULL,
    CONSTRAINT consultation_sensible_pk PRIMARY KEY (locataire_id, id)
);
-- Consultations d'un patient et d'un acteur, par ordre chronologique (vérification, enquête d'incident).
CREATE INDEX consultation_sensible_patient_idx ON audit.consultation_sensible (locataire_id, patient_id, horodatage);
CREATE INDEX consultation_sensible_acteur_idx ON audit.consultation_sensible (locataire_id, acteur, horodatage);
--rollback DROP TABLE audit.consultation_sensible;
--rollback DROP SCHEMA audit;

--changeset pci:audit:002-isolation-locataire
ALTER TABLE audit.consultation_sensible ENABLE ROW LEVEL SECURITY;
ALTER TABLE audit.consultation_sensible FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON audit.consultation_sensible
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
--rollback DROP POLICY isolation_locataire ON audit.consultation_sensible;

--changeset pci:audit:003-droits-application
-- Ajout seul : ni UPDATE ni DELETE pour le rôle applicatif (inaltérabilité de la preuve).
GRANT USAGE ON SCHEMA audit TO ${role_application};
GRANT SELECT, INSERT ON audit.consultation_sensible TO ${role_application};
--rollback REVOKE ALL ON audit.consultation_sensible FROM ${role_application};
--rollback REVOKE USAGE ON SCHEMA audit FROM ${role_application};
