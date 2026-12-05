--liquibase formatted sql

--changeset pci:extraction:001-cles
-- ST-45 (ADR 0049, B.2.5) : clés d'extraction personnelles lues par Excel (Power Query) et Power BI. Seule l'empreinte SHA-256 du
-- secret est conservée ; une clé révoquée est gardée (traçabilité, B.9.1). Persistance Spring Data JPA (ADR 0009).
CREATE SCHEMA IF NOT EXISTS extraction;
CREATE TABLE extraction.cle_extraction (
    locataire_id         UUID         NOT NULL,
    id                   UUID         NOT NULL,
    proprietaire         VARCHAR(255) NOT NULL,
    libelle              VARCHAR(80)  NOT NULL,
    empreinte            VARCHAR(64)  NOT NULL,
    emise_le             TIMESTAMPTZ  NOT NULL,
    expire_le            TIMESTAMPTZ  NOT NULL,
    revoquee_le          TIMESTAMPTZ,
    derniere_utilisation TIMESTAMPTZ,
    CONSTRAINT cle_extraction_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT cle_extraction_validite_ck CHECK (expire_le > emise_le)
);
CREATE INDEX cle_extraction_proprietaire_ix ON extraction.cle_extraction (locataire_id, proprietaire, emise_le DESC);
ALTER TABLE extraction.cle_extraction ENABLE ROW LEVEL SECURITY;
ALTER TABLE extraction.cle_extraction FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON extraction.cle_extraction
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT USAGE ON SCHEMA extraction TO ${role_application};
-- Une clé se révoque et consigne sa dernière utilisation (UPDATE) ; rien ne se supprime.
GRANT SELECT, INSERT, UPDATE ON extraction.cle_extraction TO ${role_application};
--rollback REVOKE ALL ON extraction.cle_extraction FROM ${role_application};
--rollback REVOKE USAGE ON SCHEMA extraction FROM ${role_application};
--rollback DROP TABLE extraction.cle_extraction;
--rollback DROP SCHEMA extraction;
