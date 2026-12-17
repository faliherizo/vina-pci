--liquibase formatted sql

--changeset pci:exposition:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : expositions des patients (dispositifs, interventions, séances) et paramètres du tenant, état atteint sur
-- PostgreSQL par pci:exposition:001 à 004. Références logiques au patient, à l'installation et aux valeurs de catalogue (aucune clé
-- étrangère vers un autre module) ; le nom d'un chirurgien n'est jamais conservé ici, il est lu dans le catalogue (ST-37).
CREATE SCHEMA exposition;
--rollback DROP SCHEMA exposition;

--changeset pci:exposition:sqlserver-002-tables
CREATE TABLE exposition.parametres (
    locataire_id       UNIQUEIDENTIFIER NOT NULL,
    catalogue_types_id UNIQUEIDENTIFIER,
    denombrements      NVARCHAR(MAX)    NOT NULL CONSTRAINT parametres_denombrements_df DEFAULT '{}'
        CONSTRAINT parametres_denombrements_ck CHECK (ISJSON(denombrements) = 1),
    CONSTRAINT parametres_pk PRIMARY KEY (locataire_id)
);
CREATE TABLE exposition.exposition (
    locataire_id        UNIQUEIDENTIFIER  NOT NULL,
    id                  UNIQUEIDENTIFIER  NOT NULL,
    patient_id          UNIQUEIDENTIFIER  NOT NULL,
    type_id             UNIQUEIDENTIFIER  NOT NULL,
    installation_id     UNIQUEIDENTIFIER  NOT NULL,
    debut               DATETIME2(6)      NOT NULL,
    provenance          VARCHAR(20)       NOT NULL,
    declare_par         VARCHAR(255)      NOT NULL,
    declare_le          DATETIMEOFFSET(6) NOT NULL,
    fin                 DATETIME2(6),
    retire_par          VARCHAR(255),
    retire_le           DATETIMEOFFSET(6),
    chirurgien_code     VARCHAR(40),
    type_chirurgie_code VARCHAR(20),
    CONSTRAINT exposition_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT exposition_periode_ck CHECK (fin IS NULL OR fin >= debut),
    CONSTRAINT exposition_provenance_ck CHECK (provenance IN ('SAISIE', 'INTERFACE')),
    CONSTRAINT exposition_retrait_ck CHECK ((fin IS NULL AND retire_par IS NULL AND retire_le IS NULL)
        OR (fin IS NOT NULL AND retire_par IS NOT NULL AND retire_le IS NOT NULL))
);
CREATE INDEX exposition_patient_ix ON exposition.exposition (locataire_id, patient_id, debut DESC);
CREATE INDEX exposition_installation_ix ON exposition.exposition (locataire_id, installation_id, debut);
CREATE INDEX exposition_attribution_ix ON exposition.exposition (locataire_id, type_id, patient_id, debut);
--rollback DROP TABLE exposition.exposition;
--rollback DROP TABLE exposition.parametres;

--changeset pci:exposition:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY exposition.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON exposition.parametres,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON exposition.parametres AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON exposition.parametres AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON exposition.exposition,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON exposition.exposition AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON exposition.exposition AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY exposition.isolation;

--changeset pci:exposition:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : une exposition se retire (UPDATE) ; rien ne se supprime (EF-018).
GRANT SELECT, INSERT, UPDATE ON exposition.parametres TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON exposition.exposition TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::exposition.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::exposition.isolation FROM ${role_application};
--rollback REVOKE ALL ON exposition.exposition FROM ${role_application};
--rollback REVOKE ALL ON exposition.parametres FROM ${role_application};

--changeset pci:exposition:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE exposition.exposition ADD version_ligne BIGINT NOT NULL CONSTRAINT df_exposition_version_ligne DEFAULT 0;
ALTER TABLE exposition.parametres ADD version_ligne BIGINT NOT NULL CONSTRAINT df_parametres_version_ligne DEFAULT 0;
--rollback ALTER TABLE exposition.parametres DROP CONSTRAINT df_parametres_version_ligne; ALTER TABLE exposition.parametres DROP COLUMN version_ligne;
--rollback ALTER TABLE exposition.exposition DROP CONSTRAINT df_exposition_version_ligne; ALTER TABLE exposition.exposition DROP COLUMN version_ligne;
