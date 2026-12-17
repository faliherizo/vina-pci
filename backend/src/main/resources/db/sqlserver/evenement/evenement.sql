--liquibase formatted sql

--changeset pci:evenement:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : événements de la fiche patient (MT-06 b, ajout seul, EF-018) et formulaires déclencheurs d'une alerte de
-- complication (ST-23, ADR 0035), état atteint sur PostgreSQL par pci:evenement:001 à 003.
CREATE SCHEMA evenement;
--rollback DROP SCHEMA evenement;

--changeset pci:evenement:sqlserver-002-tables
-- Valeurs saisies = objet JSON (champ → valeur) ; la liste des formulaires déclencheurs = tableau JSON (ISJSON … OBJECT / ARRAY,
-- SQL Server 2022), contrôle que PostgreSQL obtient du type JSONB.
CREATE TABLE evenement.evenement (
    locataire_id       UNIQUEIDENTIFIER  NOT NULL,
    id                 UNIQUEIDENTIFIER  NOT NULL,
    patient_id         UNIQUEIDENTIFIER  NOT NULL,
    formulaire_id      UNIQUEIDENTIFIER  NOT NULL,
    formulaire_version INT               NOT NULL,
    installation_id    UNIQUEIDENTIFIER  NOT NULL,
    moment             DATETIME2(6)      NOT NULL,
    valeurs            NVARCHAR(MAX)     NOT NULL CONSTRAINT evenement_valeurs_ck CHECK (ISJSON(valeurs, OBJECT) = 1),
    declare_par        VARCHAR(255)      NOT NULL,
    declare_le         DATETIMEOFFSET(6) NOT NULL,
    CONSTRAINT evenement_pk PRIMARY KEY (locataire_id, id)
);
CREATE INDEX evenement_patient_ix ON evenement.evenement (locataire_id, patient_id, moment DESC);
CREATE INDEX evenement_rapport_ix ON evenement.evenement (locataire_id, formulaire_id, installation_id, moment DESC);
CREATE TABLE evenement.alertes_complication (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    formulaires  NVARCHAR(MAX)    NOT NULL CONSTRAINT alertes_complication_formulaires_df DEFAULT '[]'
        CONSTRAINT alertes_complication_formulaires_ck CHECK (ISJSON(formulaires, ARRAY) = 1),
    CONSTRAINT alertes_complication_pk PRIMARY KEY (locataire_id)
);
--rollback DROP TABLE evenement.alertes_complication;
--rollback DROP TABLE evenement.evenement;

--changeset pci:evenement:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY evenement.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON evenement.evenement,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON evenement.evenement AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON evenement.evenement AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON evenement.alertes_complication,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON evenement.alertes_complication AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON evenement.alertes_complication AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY evenement.isolation;

--changeset pci:evenement:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : un événement ne se modifie ni ne se supprime (EF-018) ; la liste des déclencheurs se redéfinit.
GRANT SELECT, INSERT ON evenement.evenement TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON evenement.alertes_complication TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::evenement.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::evenement.isolation FROM ${role_application};
--rollback REVOKE ALL ON evenement.alertes_complication FROM ${role_application};
--rollback REVOKE ALL ON evenement.evenement FROM ${role_application};

--changeset pci:evenement:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE evenement.alertes_complication ADD version_ligne BIGINT NOT NULL CONSTRAINT df_alertes_complication_version_ligne DEFAULT 0;
ALTER TABLE evenement.evenement ADD version_ligne BIGINT NOT NULL CONSTRAINT df_evenement_version_ligne DEFAULT 0;
--rollback ALTER TABLE evenement.evenement DROP CONSTRAINT df_evenement_version_ligne; ALTER TABLE evenement.evenement DROP COLUMN version_ligne;
--rollback ALTER TABLE evenement.alertes_complication DROP CONSTRAINT df_alertes_complication_version_ligne; ALTER TABLE evenement.alertes_complication DROP COLUMN version_ligne;
