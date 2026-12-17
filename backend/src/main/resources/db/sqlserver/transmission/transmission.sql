--liquibase formatted sql

--changeset pci:transmission:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : boîte d'envoi des transmissions externes (charge minimisée, aucune donnée du patient) et déclencheur désigné
-- par le tenant, état atteint sur PostgreSQL par pci:transmission:001 à 003.
CREATE SCHEMA transmission;
--rollback DROP SCHEMA transmission;

--changeset pci:transmission:sqlserver-002-tables
CREATE TABLE transmission.transmission (
    locataire_id   UNIQUEIDENTIFIER  NOT NULL,
    id             UNIQUEIDENTIFIER  NOT NULL,
    destination    VARCHAR(30)       NOT NULL,
    charge         NVARCHAR(MAX)     NOT NULL CONSTRAINT transmission_charge_ck CHECK (ISJSON(charge, OBJECT) = 1),
    preparee_le    DATETIMEOFFSET(6) NOT NULL,
    statut         VARCHAR(20)       NOT NULL,
    tentatives     INT               NOT NULL,
    prochain_essai DATETIMEOFFSET(6) NOT NULL,
    motif          VARCHAR(200),
    transmise_le   DATETIMEOFFSET(6),
    saisie_par     VARCHAR(200),
    CONSTRAINT transmission_pk PRIMARY KEY (locataire_id, id)
);
CREATE INDEX transmission_recentes_ix ON transmission.transmission (locataire_id, preparee_le DESC);
-- File par statut (ST-76) et réservation du lot échu (UPDLOCK, READPAST) : SQL Server verrouille chaque ligne lue. Ordonné comme le
-- lot et portant l'échéance, cet index fait lire au TOP n ses seules lignes échues, sans tri ; il remplace l'index filtré de
-- PostgreSQL (le statut y arrive en paramètre).
CREATE INDEX transmission_statut_ix ON transmission.transmission (locataire_id, statut, preparee_le, id) INCLUDE (prochain_essai);
CREATE TABLE transmission.designation (
    locataire_id           UNIQUEIDENTIFIER NOT NULL,
    etat_declencheur       UNIQUEIDENTIFIER,
    programmes             NVARCHAR(MAX)    NOT NULL CONSTRAINT designation_programmes_df DEFAULT '[]'
        CONSTRAINT designation_programmes_ck CHECK (ISJSON(programmes, ARRAY) = 1),
    portages_admission     BIT              NOT NULL CONSTRAINT designation_portages_admission_df DEFAULT 0,
    declarations_manuelles BIT              NOT NULL CONSTRAINT designation_declarations_manuelles_df DEFAULT 0,
    CONSTRAINT designation_pk PRIMARY KEY (locataire_id)
);
--rollback DROP TABLE transmission.designation;
--rollback DROP TABLE transmission.transmission;

--changeset pci:transmission:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY transmission.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON transmission.transmission,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON transmission.transmission AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON transmission.transmission AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON transmission.designation,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON transmission.designation AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON transmission.designation AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY transmission.isolation;

--changeset pci:transmission:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : rien ne se supprime.
GRANT SELECT, INSERT, UPDATE ON transmission.transmission TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON transmission.designation TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::transmission.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::transmission.isolation FROM ${role_application};
--rollback REVOKE ALL ON transmission.designation FROM ${role_application};
--rollback REVOKE ALL ON transmission.transmission FROM ${role_application};

--changeset pci:transmission:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE transmission.designation ADD version_ligne BIGINT NOT NULL CONSTRAINT df_designation_version_ligne DEFAULT 0;
--rollback ALTER TABLE transmission.designation DROP CONSTRAINT df_designation_version_ligne; ALTER TABLE transmission.designation DROP COLUMN version_ligne;
