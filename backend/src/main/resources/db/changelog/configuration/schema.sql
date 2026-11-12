--liquibase formatted sql

--changeset pci:configuration:001-tableau-de-bord
-- MT-06 a : composition du tableau de bord du tenant (indicateurs du code, dans l'ordre choisi) ; une ligne par tenant.
CREATE SCHEMA IF NOT EXISTS configuration;
CREATE TABLE configuration.tableau_de_bord (
    locataire_id UUID  NOT NULL,
    indicateurs  JSONB NOT NULL DEFAULT '[]'::jsonb,
    CONSTRAINT tableau_de_bord_pk PRIMARY KEY (locataire_id)
);
ALTER TABLE configuration.tableau_de_bord ENABLE ROW LEVEL SECURITY;
ALTER TABLE configuration.tableau_de_bord FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON configuration.tableau_de_bord
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT USAGE ON SCHEMA configuration TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON configuration.tableau_de_bord TO ${role_application};
--rollback DROP TABLE configuration.tableau_de_bord;
--rollback DROP SCHEMA configuration;

--changeset pci:configuration:002-formulaires
-- MT-06 b : formulaires d'événement du tenant ; versions (champs, rédaction, publication) en JSON, une version publiée n'est
-- jamais réécrite par l'application (seule la dernière, brouillon, est remplacée).
CREATE TABLE configuration.formulaire (
    locataire_id UUID        NOT NULL,
    id           UUID        NOT NULL,
    code         VARCHAR(40) NOT NULL,
    libelles     JSONB       NOT NULL,
    versions     JSONB       NOT NULL,
    CONSTRAINT formulaire_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT formulaire_code_uk UNIQUE (locataire_id, code)
);
ALTER TABLE configuration.formulaire ENABLE ROW LEVEL SECURITY;
ALTER TABLE configuration.formulaire FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON configuration.formulaire
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT SELECT, INSERT, UPDATE ON configuration.formulaire TO ${role_application};
--rollback DROP TABLE configuration.formulaire;
