--liquibase formatted sql

--changeset pci:eclosion:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : éclosions, lieux, mesures, rattachements de cas et paramètres du tenant, état atteint sur PostgreSQL par
-- pci:eclosion:001 à 003. Références logiques aux installations, aux cas et aux valeurs de catalogue (aucune clé étrangère vers un
-- autre module). Numéro unique par tenant ; un cas au plus une fois par éclosion. Règles du signal en JSON contrôlé par ISJSON.
CREATE SCHEMA eclosion;
--rollback DROP SCHEMA eclosion;

--changeset pci:eclosion:sqlserver-002-tables
CREATE TABLE eclosion.parametres (
    locataire_id            UNIQUEIDENTIFIER NOT NULL,
    catalogue_categories_id UNIQUEIDENTIFIER,
    catalogue_agents_id     UNIQUEIDENTIFIER,
    catalogue_mesures_id    UNIQUEIDENTIFIER,
    catalogue_programmes_id UNIQUEIDENTIFIER,
    regles_signal           NVARCHAR(MAX)    NOT NULL CONSTRAINT parametres_regles_signal_df DEFAULT '[]'
        CONSTRAINT parametres_regles_signal_ck CHECK (ISJSON(regles_signal) = 1),
    CONSTRAINT parametres_pk PRIMARY KEY (locataire_id)
);
CREATE TABLE eclosion.eclosion (
    locataire_id UNIQUEIDENTIFIER  NOT NULL,
    id           UNIQUEIDENTIFIER  NOT NULL,
    numero       VARCHAR(30)       NOT NULL,
    categorie_id UNIQUEIDENTIFIER  NOT NULL,
    agent_id     UNIQUEIDENTIFIER,
    debut        DATE              NOT NULL,
    ouverte_par  VARCHAR(255)      NOT NULL,
    ouverte_le   DATETIMEOFFSET(6) NOT NULL,
    fin          DATE,
    cloturee_par VARCHAR(255),
    cloturee_le  DATETIMEOFFSET(6),
    version      INT               NOT NULL,
    repris_de    VARCHAR(30),
    CONSTRAINT eclosion_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT eclosion_numero_uk UNIQUE (locataire_id, numero),
    CONSTRAINT eclosion_periode_ck CHECK (fin IS NULL OR fin >= debut),
    CONSTRAINT eclosion_cloture_ck CHECK ((fin IS NULL AND cloturee_par IS NULL AND cloturee_le IS NULL)
        OR (fin IS NOT NULL AND cloturee_par IS NOT NULL AND cloturee_le IS NOT NULL))
);
CREATE INDEX eclosion_registre_ix ON eclosion.eclosion (locataire_id, debut DESC);
CREATE TABLE eclosion.lieu (
    locataire_id    UNIQUEIDENTIFIER NOT NULL,
    eclosion_id     UNIQUEIDENTIFIER NOT NULL,
    installation_id UNIQUEIDENTIFIER NOT NULL,
    CONSTRAINT lieu_pk PRIMARY KEY (locataire_id, eclosion_id, installation_id),
    CONSTRAINT lieu_eclosion_fk FOREIGN KEY (locataire_id, eclosion_id) REFERENCES eclosion.eclosion (locataire_id, id)
);
CREATE INDEX lieu_installation_ix ON eclosion.lieu (locataire_id, installation_id);
CREATE TABLE eclosion.mesure (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    eclosion_id  UNIQUEIDENTIFIER NOT NULL,
    mesure_id    UNIQUEIDENTIFIER NOT NULL,
    CONSTRAINT mesure_pk PRIMARY KEY (locataire_id, eclosion_id, mesure_id),
    CONSTRAINT mesure_eclosion_fk FOREIGN KEY (locataire_id, eclosion_id) REFERENCES eclosion.eclosion (locataire_id, id)
);
CREATE TABLE eclosion.rattachement (
    locataire_id  UNIQUEIDENTIFIER  NOT NULL,
    eclosion_id   UNIQUEIDENTIFIER  NOT NULL,
    cas_id        UNIQUEIDENTIFIER  NOT NULL,
    justification VARCHAR(500)      NOT NULL,
    rattache_par  VARCHAR(255)      NOT NULL,
    rattache_le   DATETIMEOFFSET(6) NOT NULL,
    CONSTRAINT rattachement_pk PRIMARY KEY (locataire_id, eclosion_id, cas_id),
    CONSTRAINT rattachement_eclosion_fk FOREIGN KEY (locataire_id, eclosion_id) REFERENCES eclosion.eclosion (locataire_id, id)
);
CREATE INDEX rattachement_cas_ix ON eclosion.rattachement (locataire_id, cas_id);
--rollback DROP TABLE eclosion.rattachement;
--rollback DROP TABLE eclosion.mesure;
--rollback DROP TABLE eclosion.lieu;
--rollback DROP TABLE eclosion.eclosion;
--rollback DROP TABLE eclosion.parametres;

--changeset pci:eclosion:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY eclosion.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON eclosion.parametres,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON eclosion.parametres AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON eclosion.parametres AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON eclosion.eclosion,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON eclosion.eclosion AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON eclosion.eclosion AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON eclosion.lieu,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON eclosion.lieu AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON eclosion.lieu AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON eclosion.mesure,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON eclosion.mesure AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON eclosion.mesure AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON eclosion.rattachement,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON eclosion.rattachement AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON eclosion.rattachement AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY eclosion.isolation;

--changeset pci:eclosion:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : une éclosion s'ajuste et se clôture (UPDATE) ; lieux et mesures s'ajustent (DELETE) ; un
-- rattachement ne se retire pas (EF-018).
GRANT SELECT, INSERT, UPDATE ON eclosion.parametres TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON eclosion.eclosion TO ${role_application};
GRANT SELECT, INSERT, DELETE ON eclosion.lieu TO ${role_application};
GRANT SELECT, INSERT, DELETE ON eclosion.mesure TO ${role_application};
GRANT SELECT, INSERT ON eclosion.rattachement TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::eclosion.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::eclosion.isolation FROM ${role_application};
--rollback REVOKE ALL ON eclosion.rattachement FROM ${role_application};
--rollback REVOKE ALL ON eclosion.mesure FROM ${role_application};
--rollback REVOKE ALL ON eclosion.lieu FROM ${role_application};
--rollback REVOKE ALL ON eclosion.eclosion FROM ${role_application};
--rollback REVOKE ALL ON eclosion.parametres FROM ${role_application};

--changeset pci:eclosion:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE eclosion.eclosion ADD version_ligne BIGINT NOT NULL CONSTRAINT df_eclosion_version_ligne DEFAULT 0;
ALTER TABLE eclosion.parametres ADD version_ligne BIGINT NOT NULL CONSTRAINT df_parametres_version_ligne DEFAULT 0;
--rollback ALTER TABLE eclosion.parametres DROP CONSTRAINT df_parametres_version_ligne; ALTER TABLE eclosion.parametres DROP COLUMN version_ligne;
--rollback ALTER TABLE eclosion.eclosion DROP CONSTRAINT df_eclosion_version_ligne; ALTER TABLE eclosion.eclosion DROP COLUMN version_ligne;
