--liquibase formatted sql

--changeset pci:parcours:008-rendez-vous
-- ST-51 (addenda 04, D-101 ; Q-116) : rendez-vous reçus d'eRDV en HL7 SIU (S12 à S15). Identité chez la source (système, SCH-2),
-- début, clinique (AIL-3.1), installation ; statut et version (un porteur attendu est signalé au plus une fois par version).
-- Ni motif, ni intervenant, ni note (minimisation). Persistance Spring Data JPA (ADR 0009) ; références logiques au patient et à
-- l'installation (aucune clé étrangère vers un autre module).
CREATE TABLE parcours.rendez_vous (
    locataire_id       UUID        NOT NULL,
    id                 UUID        NOT NULL,
    patient_id         UUID        NOT NULL,
    systeme_source     VARCHAR(30) NOT NULL,
    identifiant_source VARCHAR(50) NOT NULL,
    installation_id    UUID        NOT NULL,
    debut              TIMESTAMP   NOT NULL,
    clinique           VARCHAR(20),
    statut             VARCHAR(10) NOT NULL CONSTRAINT rendez_vous_statut_ck CHECK (statut IN ('PREVU', 'ANNULE')),
    version            INTEGER     NOT NULL CONSTRAINT rendez_vous_version_ck CHECK (version >= 1),
    version_signalee   INTEGER,
    CONSTRAINT rendez_vous_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT rendez_vous_source_uk UNIQUE (locataire_id, systeme_source, identifiant_source),
    CONSTRAINT rendez_vous_signal_ck CHECK (version_signalee IS NULL OR version_signalee BETWEEN 1 AND version)
);
CREATE INDEX rendez_vous_attendus_ix ON parcours.rendez_vous (locataire_id, debut);
ALTER TABLE parcours.rendez_vous ENABLE ROW LEVEL SECURITY;
ALTER TABLE parcours.rendez_vous FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON parcours.rendez_vous
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
-- Un rendez-vous se déplace ou s'annule (UPDATE) ; rien ne se supprime.
GRANT SELECT, INSERT, UPDATE ON parcours.rendez_vous TO ${role_application};
--rollback REVOKE ALL ON parcours.rendez_vous FROM ${role_application};
--rollback DROP TABLE parcours.rendez_vous;
