--liquibase formatted sql

--changeset pci:identite:001-acces
-- Rôles, utilisateurs et attributions du tenant (MT-07, ADR 0007) ; aucun n'est versionné ici. Persistance Spring Data JPA /
-- Hibernate (ADR 0009) : chaque table garde la clé composite (locataire_id, …) et la RLS forcée.
CREATE SCHEMA IF NOT EXISTS identite;
CREATE TABLE identite.role (
    locataire_id UUID         NOT NULL,
    id           UUID         NOT NULL,
    code         VARCHAR(40)  NOT NULL,
    nom          VARCHAR(100) NOT NULL,
    cree_le      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT role_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT role_code_uk UNIQUE (locataire_id, code)
);
CREATE TABLE identite.permission_role (
    locataire_id UUID        NOT NULL,
    role_id      UUID        NOT NULL,
    permission   VARCHAR(80) NOT NULL,
    CONSTRAINT permission_role_pk PRIMARY KEY (locataire_id, role_id, permission),
    CONSTRAINT permission_role_role_fk FOREIGN KEY (locataire_id, role_id) REFERENCES identite.role (locataire_id, id),
    CONSTRAINT permission_role_hors_plateforme_ck CHECK (permission NOT LIKE 'plateforme.%')
);
CREATE TABLE identite.utilisateur (
    locataire_id UUID         NOT NULL,
    id           UUID         NOT NULL,
    sujet        VARCHAR(200) NOT NULL,
    nom_affiche  VARCHAR(150) NOT NULL,
    est_actif    BOOLEAN      NOT NULL,
    cree_le      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT utilisateur_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT utilisateur_sujet_uk UNIQUE (locataire_id, sujet)
);
CREATE TABLE identite.attribution (
    locataire_id    UUID        NOT NULL,
    id              UUID        NOT NULL,
    utilisateur_id  UUID        NOT NULL,
    role_id         UUID        NOT NULL,
    installation_id UUID,
    cree_le         TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT attribution_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT attribution_utilisateur_fk FOREIGN KEY (locataire_id, utilisateur_id)
        REFERENCES identite.utilisateur (locataire_id, id),
    CONSTRAINT attribution_role_fk FOREIGN KEY (locataire_id, role_id) REFERENCES identite.role (locataire_id, id)
);
-- Une même attribution (utilisateur, rôle, portée) n'existe qu'une fois ; la portée « tout le tenant » est un NULL.
CREATE UNIQUE INDEX attribution_unique_uk ON identite.attribution (locataire_id, utilisateur_id, role_id,
    COALESCE(installation_id, '00000000-0000-0000-0000-000000000000'::uuid));
CREATE INDEX attribution_utilisateur_ix ON identite.attribution (locataire_id, utilisateur_id);
--rollback DROP TABLE identite.attribution;
--rollback DROP TABLE identite.utilisateur;
--rollback DROP TABLE identite.permission_role;
--rollback DROP TABLE identite.role;
--rollback DROP SCHEMA identite;

--changeset pci:identite:002-isolation
ALTER TABLE identite.role ENABLE ROW LEVEL SECURITY;
ALTER TABLE identite.role FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON identite.role
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE identite.permission_role ENABLE ROW LEVEL SECURITY;
ALTER TABLE identite.permission_role FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON identite.permission_role
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE identite.utilisateur ENABLE ROW LEVEL SECURITY;
ALTER TABLE identite.utilisateur FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON identite.utilisateur
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE identite.attribution ENABLE ROW LEVEL SECURITY;
ALTER TABLE identite.attribution FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON identite.attribution
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT USAGE ON SCHEMA identite TO ${role_application};
GRANT SELECT, INSERT ON identite.role, identite.permission_role TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON identite.utilisateur TO ${role_application};
GRANT SELECT, INSERT, DELETE ON identite.attribution TO ${role_application};
--rollback REVOKE ALL ON identite.role, identite.permission_role, identite.utilisateur, identite.attribution FROM ${role_application};
--rollback REVOKE USAGE ON SCHEMA identite FROM ${role_application};
