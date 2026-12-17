--liquibase formatted sql

--changeset pci:audit:sqlserver-001-schema splitStatements:false
-- ST-70 b (ADR 0067) : journal de consultation et journal de configuration chaîné, état atteint sur PostgreSQL par
-- pci:audit:001 à 004. Ajout seul : ni UPDATE ni DELETE sur les entrées pour pci_application (inaltérabilité de la preuve).
CREATE SCHEMA audit;
--rollback DROP SCHEMA audit;

--changeset pci:audit:sqlserver-002-tables
CREATE TABLE audit.consultation_sensible (
    locataire_id UNIQUEIDENTIFIER  NOT NULL,
    id           UNIQUEIDENTIFIER  NOT NULL,
    acteur       VARCHAR(255)      NOT NULL,
    nature       VARCHAR(40)       NOT NULL,
    patient_id   UNIQUEIDENTIFIER  NOT NULL,
    element_id   UNIQUEIDENTIFIER  NOT NULL,
    motif        VARCHAR(500),
    horodatage   DATETIMEOFFSET(6) NOT NULL,
    CONSTRAINT consultation_sensible_pk PRIMARY KEY (locataire_id, id)
);
CREATE INDEX consultation_sensible_patient_idx ON audit.consultation_sensible (locataire_id, patient_id, horodatage);
CREATE INDEX consultation_sensible_acteur_idx ON audit.consultation_sensible (locataire_id, acteur, horodatage);
CREATE TABLE audit.tete_journal_configuration (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    rang         BIGINT           NOT NULL,
    empreinte    VARCHAR(64)      NOT NULL,
    CONSTRAINT tete_journal_configuration_pk PRIMARY KEY (locataire_id)
);
CREATE TABLE audit.entree_journal_configuration (
    locataire_id         UNIQUEIDENTIFIER  NOT NULL,
    rang                 BIGINT            NOT NULL,
    horodatage           DATETIMEOFFSET(6) NOT NULL,
    acteur               VARCHAR(255)      NOT NULL,
    domaine              VARCHAR(120)      NOT NULL,
    famille              VARCHAR(120)      NOT NULL,
    objet                VARCHAR(100)      NOT NULL,
    version              INT               NOT NULL,
    contenu              NVARCHAR(MAX)     NOT NULL,
    empreinte_precedente VARCHAR(64)       NOT NULL,
    empreinte            VARCHAR(64)       NOT NULL,
    CONSTRAINT entree_journal_configuration_pk PRIMARY KEY (locataire_id, rang),
    CONSTRAINT entree_journal_configuration_version_uk UNIQUE (locataire_id, famille, objet, version),
    CONSTRAINT entree_journal_configuration_contenu_ck CHECK (ISJSON(contenu) = 1)
);
CREATE INDEX entree_journal_configuration_horodatage_ix ON audit.entree_journal_configuration (locataire_id, horodatage);
CREATE INDEX entree_journal_configuration_acteur_ix ON audit.entree_journal_configuration (locataire_id, acteur, horodatage);
--rollback DROP TABLE audit.entree_journal_configuration;
--rollback DROP TABLE audit.tete_journal_configuration;
--rollback DROP TABLE audit.consultation_sensible;

--changeset pci:audit:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY audit.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON audit.consultation_sensible,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON audit.consultation_sensible AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON audit.consultation_sensible AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON audit.tete_journal_configuration,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON audit.tete_journal_configuration AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON audit.tete_journal_configuration AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON audit.entree_journal_configuration,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON audit.entree_journal_configuration AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON audit.entree_journal_configuration AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY audit.isolation;

--changeset pci:audit:sqlserver-004-droits
GRANT SELECT, INSERT ON audit.consultation_sensible TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON audit.tete_journal_configuration TO ${role_application};
GRANT SELECT, INSERT ON audit.entree_journal_configuration TO ${role_application};
--rollback REVOKE ALL ON audit.entree_journal_configuration FROM ${role_application};
--rollback REVOKE ALL ON audit.tete_journal_configuration FROM ${role_application};
--rollback REVOKE ALL ON audit.consultation_sensible FROM ${role_application};

--changeset pci:audit:sqlserver-005-attestation-isolement
-- ST-70 c (MT-09 c, règle 2) : le login applicatif lit la politique pour attester l'isolement, comme pg_policy sur PostgreSQL.
-- VIEW DEFINITION ne permet ni de la modifier ni de la désactiver (ALTER ANY SECURITY POLICY reste refusé).
GRANT VIEW DEFINITION ON OBJECT::audit.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::audit.isolation FROM ${role_application};

--changeset pci:audit:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE audit.tete_journal_configuration ADD version_ligne BIGINT NOT NULL CONSTRAINT df_tete_journal_configuration_version_ligne DEFAULT 0;
--rollback ALTER TABLE audit.tete_journal_configuration DROP CONSTRAINT df_tete_journal_configuration_version_ligne; ALTER TABLE audit.tete_journal_configuration DROP COLUMN version_ligne;
