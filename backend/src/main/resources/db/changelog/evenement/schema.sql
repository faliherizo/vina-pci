--liquibase formatted sql

--changeset pci:evenement:001-evenements
-- MT-06 b : événements de la fiche patient saisis avec un formulaire publié et sa version ; ajout seul (EF-018).
CREATE SCHEMA IF NOT EXISTS evenement;
CREATE TABLE evenement.evenement (
    locataire_id       UUID         NOT NULL,
    id                 UUID         NOT NULL,
    patient_id         UUID         NOT NULL,
    formulaire_id      UUID         NOT NULL,
    formulaire_version INTEGER      NOT NULL,
    installation_id    UUID         NOT NULL,
    moment             TIMESTAMP    NOT NULL,
    valeurs            JSONB        NOT NULL,
    declare_par        VARCHAR(255) NOT NULL,
    declare_le         TIMESTAMPTZ  NOT NULL,
    CONSTRAINT evenement_pk PRIMARY KEY (locataire_id, id)
);
CREATE INDEX evenement_patient_ix ON evenement.evenement (locataire_id, patient_id, moment DESC);
ALTER TABLE evenement.evenement ENABLE ROW LEVEL SECURITY;
ALTER TABLE evenement.evenement FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON evenement.evenement
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT USAGE ON SCHEMA evenement TO ${role_application};
GRANT SELECT, INSERT ON evenement.evenement TO ${role_application};
--rollback DROP TABLE evenement.evenement;
--rollback DROP SCHEMA evenement;

--changeset pci:evenement:002-index-rapport
-- ST-19 : événements d'un formulaire, d'une installation et d'une période, du plus récent au plus ancien.
CREATE INDEX evenement_rapport_ix ON evenement.evenement (locataire_id, formulaire_id, installation_id, moment DESC);
--rollback DROP INDEX evenement.evenement_rapport_ix;

--changeset pci:evenement:003-alertes-complication
-- ST-23 (ADR 0035) : formulaires dont la saisie déclenche une alerte de complication, désignés par le tenant (aucun par défaut).
CREATE TABLE evenement.alertes_complication (
    locataire_id UUID  NOT NULL,
    formulaires  JSONB NOT NULL DEFAULT '[]'::jsonb,
    CONSTRAINT alertes_complication_pk PRIMARY KEY (locataire_id)
);
ALTER TABLE evenement.alertes_complication ENABLE ROW LEVEL SECURITY;
ALTER TABLE evenement.alertes_complication FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON evenement.alertes_complication
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT SELECT, INSERT, UPDATE ON evenement.alertes_complication TO ${role_application};
--rollback DROP TABLE evenement.alertes_complication;
