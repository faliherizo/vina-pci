--liquibase formatted sql

--changeset pci:organisation:sqlserver-001-schema splitStatements:false
-- ST-70 b (ADR 0067) : installations, unités et paramètres de structure du tenant, état atteint sur PostgreSQL par
-- pci:organisation:001 à 006. Références vers referentiel logiques, sans clé étrangère (isolation des modules).
CREATE SCHEMA organisation;
--rollback DROP SCHEMA organisation;

--changeset pci:organisation:sqlserver-002-tables
CREATE TABLE organisation.installation (
    locataire_id         UNIQUEIDENTIFIER  NOT NULL,
    id                   UNIQUEIDENTIFIER  NOT NULL,
    code                 VARCHAR(30)       NOT NULL,
    nom                  VARCHAR(150)      NOT NULL,
    active_du            DATE              NOT NULL,
    active_au            DATE,
    type_installation_id UNIQUEIDENTIFIER,
    cree_le              DATETIMEOFFSET(6) NOT NULL CONSTRAINT installation_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT installation_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT installation_code_uk UNIQUE (locataire_id, code),
    CONSTRAINT installation_periode_ck CHECK (active_au IS NULL OR active_au >= active_du)
);
CREATE TABLE organisation.unite (
    locataire_id    UNIQUEIDENTIFIER  NOT NULL,
    id              UNIQUEIDENTIFIER  NOT NULL,
    installation_id UNIQUEIDENTIFIER  NOT NULL,
    code            VARCHAR(30)       NOT NULL,
    nom             VARCHAR(150)      NOT NULL,
    clientele_id    UNIQUEIDENTIFIER,
    cree_le         DATETIMEOFFSET(6) NOT NULL CONSTRAINT unite_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT unite_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT unite_code_uk UNIQUE (locataire_id, installation_id, code),
    CONSTRAINT unite_installation_fk FOREIGN KEY (locataire_id, installation_id)
        REFERENCES organisation.installation (locataire_id, id)
);
CREATE TABLE organisation.parametre_organisation (
    locataire_id                    UNIQUEIDENTIFIER  NOT NULL,
    catalogue_types_installation_id UNIQUEIDENTIFIER,
    catalogue_clienteles_id         UNIQUEIDENTIFIER,
    modifie_le                      DATETIMEOFFSET(6) NOT NULL CONSTRAINT parametre_organisation_modifie_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT parametre_organisation_pk PRIMARY KEY (locataire_id)
);
--rollback DROP TABLE organisation.parametre_organisation;
--rollback DROP TABLE organisation.unite;
--rollback DROP TABLE organisation.installation;

--changeset pci:organisation:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY organisation.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON organisation.installation,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON organisation.installation AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON organisation.installation AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON organisation.unite,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON organisation.unite AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON organisation.unite AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON organisation.parametre_organisation,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON organisation.parametre_organisation AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON organisation.parametre_organisation AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY organisation.isolation;

--changeset pci:organisation:sqlserver-004-droits
GRANT SELECT, INSERT, UPDATE ON organisation.installation TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON organisation.unite TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON organisation.parametre_organisation TO ${role_application};
--rollback REVOKE ALL ON organisation.parametre_organisation FROM ${role_application};
--rollback REVOKE ALL ON organisation.unite FROM ${role_application};
--rollback REVOKE ALL ON organisation.installation FROM ${role_application};

--changeset pci:organisation:sqlserver-005-attestation-isolement
-- ST-70 c (MT-09 c, règle 2) : le login applicatif lit la politique pour attester l'isolement, comme pg_policy sur PostgreSQL.
-- VIEW DEFINITION ne permet ni de la modifier ni de la désactiver (ALTER ANY SECURITY POLICY reste refusé).
GRANT VIEW DEFINITION ON OBJECT::organisation.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::organisation.isolation FROM ${role_application};

--changeset pci:organisation:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE organisation.parametre_organisation ADD version_ligne BIGINT NOT NULL CONSTRAINT df_parametre_organisation_version_ligne DEFAULT 0;
--rollback ALTER TABLE organisation.parametre_organisation DROP CONSTRAINT df_parametre_organisation_version_ligne; ALTER TABLE organisation.parametre_organisation DROP COLUMN version_ligne;
