--liquibase formatted sql

--changeset pci:eclosion:001-eclosions
-- Éclosions, lieux, mesures, rattachements de cas et paramètres du tenant (ST-06). Persistance Spring Data JPA / Hibernate
-- (ADR 0009) ; références logiques aux installations, aux cas et aux valeurs de catalogue (aucune clé étrangère vers un autre
-- module). Numéro unique par tenant ; un cas au plus une fois par éclosion.
CREATE SCHEMA IF NOT EXISTS eclosion;
CREATE TABLE eclosion.parametres (
    locataire_id              UUID NOT NULL,
    catalogue_categories_id   UUID,
    catalogue_agents_id       UUID,
    catalogue_mesures_id      UUID,
    catalogue_programmes_id   UUID,
    regles_signal             JSONB NOT NULL DEFAULT '[]'::jsonb,
    CONSTRAINT parametres_pk PRIMARY KEY (locataire_id)
);
CREATE TABLE eclosion.eclosion (
    locataire_id  UUID         NOT NULL,
    id            UUID         NOT NULL,
    numero        VARCHAR(30)  NOT NULL,
    categorie_id  UUID         NOT NULL,
    agent_id      UUID,
    debut         DATE         NOT NULL,
    ouverte_par   VARCHAR(255) NOT NULL,
    ouverte_le    TIMESTAMPTZ  NOT NULL,
    fin           DATE,
    cloturee_par  VARCHAR(255),
    cloturee_le   TIMESTAMPTZ,
    version       INTEGER      NOT NULL,
    CONSTRAINT eclosion_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT eclosion_numero_uk UNIQUE (locataire_id, numero),
    CONSTRAINT eclosion_periode_ck CHECK (fin IS NULL OR fin >= debut),
    CONSTRAINT eclosion_cloture_ck CHECK ((fin IS NULL) = (cloturee_par IS NULL) AND (fin IS NULL) = (cloturee_le IS NULL))
);
CREATE INDEX eclosion_registre_ix ON eclosion.eclosion (locataire_id, debut DESC);
CREATE TABLE eclosion.lieu (
    locataire_id    UUID NOT NULL,
    eclosion_id     UUID NOT NULL,
    installation_id UUID NOT NULL,
    CONSTRAINT lieu_pk PRIMARY KEY (locataire_id, eclosion_id, installation_id),
    CONSTRAINT lieu_eclosion_fk FOREIGN KEY (locataire_id, eclosion_id) REFERENCES eclosion.eclosion (locataire_id, id)
);
CREATE INDEX lieu_installation_ix ON eclosion.lieu (locataire_id, installation_id);
CREATE TABLE eclosion.mesure (
    locataire_id UUID NOT NULL,
    eclosion_id  UUID NOT NULL,
    mesure_id    UUID NOT NULL,
    CONSTRAINT mesure_pk PRIMARY KEY (locataire_id, eclosion_id, mesure_id),
    CONSTRAINT mesure_eclosion_fk FOREIGN KEY (locataire_id, eclosion_id) REFERENCES eclosion.eclosion (locataire_id, id)
);
CREATE TABLE eclosion.rattachement (
    locataire_id  UUID          NOT NULL,
    eclosion_id   UUID          NOT NULL,
    cas_id        UUID          NOT NULL,
    justification VARCHAR(500)  NOT NULL,
    rattache_par  VARCHAR(255)  NOT NULL,
    rattache_le   TIMESTAMPTZ   NOT NULL,
    CONSTRAINT rattachement_pk PRIMARY KEY (locataire_id, eclosion_id, cas_id),
    CONSTRAINT rattachement_eclosion_fk FOREIGN KEY (locataire_id, eclosion_id) REFERENCES eclosion.eclosion (locataire_id, id)
);
CREATE INDEX rattachement_cas_ix ON eclosion.rattachement (locataire_id, cas_id);
--rollback DROP TABLE eclosion.rattachement;
--rollback DROP TABLE eclosion.mesure;
--rollback DROP TABLE eclosion.lieu;
--rollback DROP TABLE eclosion.eclosion;
--rollback DROP TABLE eclosion.parametres;
--rollback DROP SCHEMA eclosion;

--changeset pci:eclosion:002-isolation
ALTER TABLE eclosion.parametres ENABLE ROW LEVEL SECURITY;
ALTER TABLE eclosion.parametres FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON eclosion.parametres
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE eclosion.eclosion ENABLE ROW LEVEL SECURITY;
ALTER TABLE eclosion.eclosion FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON eclosion.eclosion
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE eclosion.lieu ENABLE ROW LEVEL SECURITY;
ALTER TABLE eclosion.lieu FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON eclosion.lieu
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE eclosion.mesure ENABLE ROW LEVEL SECURITY;
ALTER TABLE eclosion.mesure FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON eclosion.mesure
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE eclosion.rattachement ENABLE ROW LEVEL SECURITY;
ALTER TABLE eclosion.rattachement FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON eclosion.rattachement
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT USAGE ON SCHEMA eclosion TO ${role_application};
-- Une éclosion s'ajuste et se clôture (UPDATE) ; lieux et mesures s'ajustent (DELETE) ; un rattachement ne se retire pas (EF-018).
GRANT SELECT, INSERT, UPDATE ON eclosion.parametres, eclosion.eclosion TO ${role_application};
GRANT SELECT, INSERT, DELETE ON eclosion.lieu, eclosion.mesure TO ${role_application};
GRANT SELECT, INSERT ON eclosion.rattachement TO ${role_application};
--rollback REVOKE ALL ON eclosion.parametres, eclosion.eclosion, eclosion.lieu, eclosion.mesure, eclosion.rattachement FROM ${role_application};
--rollback REVOKE USAGE ON SCHEMA eclosion FROM ${role_application};

--changeset pci:eclosion:003-eclosion-reprise
-- ST-50 (ADR 0050, complément ST-50) : une éclosion peut être reprise d'un système source (système maison). Elle porte ce système
-- (repris_de), son ouverture et sa clôture éventuelle signées du pilote, aucun rattachement. Nulle pour une éclosion ouverte dans
-- la plateforme. Type portable (VARCHAR) ; la syntaxe ADD COLUMN est celle de PostgreSQL (SQL Server et Oracle écrivent ADD) : le
-- changelog d'un autre moteur, généré depuis le modèle après adjudication, la reprend dans son dialecte (ADR 0039).
ALTER TABLE eclosion.eclosion ADD COLUMN repris_de VARCHAR(30);
--rollback ALTER TABLE eclosion.eclosion DROP COLUMN repris_de;
