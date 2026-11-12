--liquibase formatted sql

--changeset pci:surveillance:001-definitions
-- Définitions de surveillance versionnées, évaluations et cas candidats (ST-03). Persistance Spring Data JPA / Hibernate
-- (ADR 0009). Les critères sont du JSON typé (types fermés du code) ; références logiques aux autres modules, sans clé étrangère.
CREATE SCHEMA IF NOT EXISTS surveillance;
CREATE TABLE surveillance.parametres (
    locataire_id            UUID NOT NULL,
    catalogue_programmes_id UUID,
    CONSTRAINT parametres_pk PRIMARY KEY (locataire_id)
);
CREATE TABLE surveillance.definition (
    locataire_id UUID        NOT NULL,
    id           UUID        NOT NULL,
    code         VARCHAR(40) NOT NULL,
    libelles     JSONB       NOT NULL,
    programme_id UUID        NOT NULL,
    est_publiee  BOOLEAN     NOT NULL,
    CONSTRAINT definition_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT definition_code_uk UNIQUE (locataire_id, code)
);
CREATE TABLE surveillance.version_definition (
    locataire_id  UUID         NOT NULL,
    definition_id UUID         NOT NULL,
    rang          INTEGER      NOT NULL,
    numero        INTEGER      NOT NULL CONSTRAINT version_numero_ck CHECK (numero >= 1),
    criteres      JSONB        NOT NULL,
    auteur        VARCHAR(255) NOT NULL,
    effet_du      DATE,
    approbateur   VARCHAR(255),
    CONSTRAINT version_definition_pk PRIMARY KEY (locataire_id, definition_id, rang),
    CONSTRAINT version_definition_fk FOREIGN KEY (locataire_id, definition_id)
        REFERENCES surveillance.definition (locataire_id, id),
    CONSTRAINT version_publication_ck CHECK ((effet_du IS NULL) = (approbateur IS NULL)),
    CONSTRAINT version_approbateur_ck CHECK (approbateur IS NULL OR approbateur <> auteur)
);
CREATE TABLE surveillance.evaluation (
    locataire_id        UUID        NOT NULL,
    id                  UUID        NOT NULL,
    definition_id       UUID        NOT NULL,
    numero_version      INTEGER     NOT NULL,
    resultat_id         UUID        NOT NULL,
    est_satisfaite      BOOLEAN     NOT NULL,
    criteres_satisfaits TEXT[]      NOT NULL,
    evalue_le           TIMESTAMPTZ NOT NULL,
    CONSTRAINT evaluation_pk PRIMARY KEY (locataire_id, id)
);
CREATE INDEX evaluation_resultat_ix ON surveillance.evaluation (locataire_id, resultat_id);
CREATE TABLE surveillance.cas (
    locataire_id    UUID        NOT NULL,
    id              UUID        NOT NULL,
    patient_id      UUID        NOT NULL,
    installation_id UUID,
    definition_id   UUID        NOT NULL,
    numero_version  INTEGER     NOT NULL,
    resultat_id     UUID        NOT NULL,
    detecte_le      TIMESTAMPTZ NOT NULL,
    CONSTRAINT cas_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT cas_resultat_uk UNIQUE (locataire_id, definition_id, resultat_id),
    CONSTRAINT cas_definition_fk FOREIGN KEY (locataire_id, definition_id) REFERENCES surveillance.definition (locataire_id, id)
);
CREATE INDEX cas_detection_ix ON surveillance.cas (locataire_id, detecte_le DESC);
--rollback DROP TABLE surveillance.cas;
--rollback DROP TABLE surveillance.evaluation;
--rollback DROP TABLE surveillance.version_definition;
--rollback DROP TABLE surveillance.definition;
--rollback DROP TABLE surveillance.parametres;
--rollback DROP SCHEMA surveillance;

--changeset pci:surveillance:002-isolation
ALTER TABLE surveillance.parametres ENABLE ROW LEVEL SECURITY;
ALTER TABLE surveillance.parametres FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON surveillance.parametres
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE surveillance.definition ENABLE ROW LEVEL SECURITY;
ALTER TABLE surveillance.definition FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON surveillance.definition
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE surveillance.version_definition ENABLE ROW LEVEL SECURITY;
ALTER TABLE surveillance.version_definition FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON surveillance.version_definition
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE surveillance.evaluation ENABLE ROW LEVEL SECURITY;
ALTER TABLE surveillance.evaluation FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON surveillance.evaluation
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE surveillance.cas ENABLE ROW LEVEL SECURITY;
ALTER TABLE surveillance.cas FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON surveillance.cas
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT USAGE ON SCHEMA surveillance TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON surveillance.parametres, surveillance.definition TO ${role_application};
-- Les versions sont une collection ordonnée que Hibernate réécrit ; évaluations et cas sont en ajout seul.
GRANT SELECT, INSERT, UPDATE, DELETE ON surveillance.version_definition TO ${role_application};
GRANT SELECT, INSERT ON surveillance.evaluation, surveillance.cas TO ${role_application};
--rollback REVOKE ALL ON surveillance.parametres, surveillance.definition, surveillance.version_definition, surveillance.evaluation, surveillance.cas FROM ${role_application};
--rollback REVOKE USAGE ON SCHEMA surveillance FROM ${role_application};
