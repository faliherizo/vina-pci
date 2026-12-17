--liquibase formatted sql

--changeset pci:configuration:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : tableau de bord, formulaires d'événement et compléments d'aide du tenant, état atteint sur PostgreSQL par
-- pci:configuration:001 à 003. Documents en JSON contrôlé par ISJSON, validés par le domaine.
CREATE SCHEMA configuration;
--rollback DROP SCHEMA configuration;

--changeset pci:configuration:sqlserver-002-tables
CREATE TABLE configuration.tableau_de_bord (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    indicateurs  NVARCHAR(MAX)    NOT NULL CONSTRAINT tableau_de_bord_indicateurs_df DEFAULT '[]'
        CONSTRAINT tableau_de_bord_indicateurs_ck CHECK (ISJSON(indicateurs) = 1),
    CONSTRAINT tableau_de_bord_pk PRIMARY KEY (locataire_id)
);
-- Une version publiée n'est jamais réécrite par l'application (seule la dernière, brouillon, est remplacée).
CREATE TABLE configuration.formulaire (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    id           UNIQUEIDENTIFIER NOT NULL,
    code         VARCHAR(40)      NOT NULL,
    libelles     NVARCHAR(MAX)    NOT NULL CONSTRAINT formulaire_libelles_ck CHECK (ISJSON(libelles) = 1),
    versions     NVARCHAR(MAX)    NOT NULL CONSTRAINT formulaire_versions_ck CHECK (ISJSON(versions) = 1),
    CONSTRAINT formulaire_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT formulaire_code_uk UNIQUE (locataire_id, code)
);
CREATE TABLE configuration.complement_aide (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    cle_ecran    VARCHAR(60)      NOT NULL,
    blocs        NVARCHAR(MAX)    NOT NULL CONSTRAINT complement_aide_blocs_ck CHECK (ISJSON(blocs) = 1),
    CONSTRAINT complement_aide_pk PRIMARY KEY (locataire_id, cle_ecran)
);
--rollback DROP TABLE configuration.complement_aide;
--rollback DROP TABLE configuration.formulaire;
--rollback DROP TABLE configuration.tableau_de_bord;

--changeset pci:configuration:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY configuration.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON configuration.tableau_de_bord,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON configuration.tableau_de_bord AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON configuration.tableau_de_bord AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON configuration.formulaire,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON configuration.formulaire AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON configuration.formulaire AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON configuration.complement_aide,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON configuration.complement_aide AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON configuration.complement_aide AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY configuration.isolation;

--changeset pci:configuration:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : un complément d'aide se retire (DELETE permis : donnée de configuration journalisée, non une
-- trace) ; tableau de bord et formulaires se remplacent (UPDATE).
GRANT SELECT, INSERT, UPDATE ON configuration.tableau_de_bord TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON configuration.formulaire TO ${role_application};
GRANT SELECT, INSERT, UPDATE, DELETE ON configuration.complement_aide TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::configuration.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::configuration.isolation FROM ${role_application};
--rollback REVOKE ALL ON configuration.complement_aide FROM ${role_application};
--rollback REVOKE ALL ON configuration.formulaire FROM ${role_application};
--rollback REVOKE ALL ON configuration.tableau_de_bord FROM ${role_application};

--changeset pci:configuration:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE configuration.formulaire ADD version_ligne BIGINT NOT NULL CONSTRAINT df_formulaire_version_ligne DEFAULT 0;
ALTER TABLE configuration.tableau_de_bord ADD version_ligne BIGINT NOT NULL CONSTRAINT df_tableau_de_bord_version_ligne DEFAULT 0;
--rollback ALTER TABLE configuration.tableau_de_bord DROP CONSTRAINT df_tableau_de_bord_version_ligne; ALTER TABLE configuration.tableau_de_bord DROP COLUMN version_ligne;
--rollback ALTER TABLE configuration.formulaire DROP CONSTRAINT df_formulaire_version_ligne; ALTER TABLE configuration.formulaire DROP COLUMN version_ligne;
