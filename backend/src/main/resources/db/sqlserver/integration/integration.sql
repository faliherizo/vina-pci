--liquibase formatted sql

--changeset pci:integration:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : connecteurs, trace des messages reçus, lots de migration et reprises du système maison, état atteint sur
-- PostgreSQL par pci:integration:001 à 004 et reprise-001 à 005. La trace ne contient jamais le contenu d'un message (ENF-021).
-- Références logiques à l'installation (aucune clé étrangère vers un autre module) ; instants de la plateforme en DATETIMEOFFSET.
CREATE SCHEMA integration;
--rollback DROP SCHEMA integration;

--changeset pci:integration:sqlserver-002-tables
CREATE TABLE integration.connecteur (
    locataire_id             UNIQUEIDENTIFIER  NOT NULL,
    id                       UNIQUEIDENTIFIER  NOT NULL,
    code                     VARCHAR(40)       NOT NULL,
    nom                      VARCHAR(120)      NOT NULL,
    systeme_source           VARCHAR(30)       NOT NULL,
    installation_id          UNIQUEIDENTIFIER  NOT NULL,
    type_dossier             VARCHAR(30)       NOT NULL,
    type_provincial          VARCHAR(30),
    actif                    BIT               NOT NULL,
    cree_le                  DATETIMEOFFSET(6) NOT NULL CONSTRAINT connecteur_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    installation_par_message BIT               NOT NULL CONSTRAINT connecteur_installation_par_message_df DEFAULT 0,
    CONSTRAINT connecteur_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT connecteur_code_uk UNIQUE (locataire_id, code)
);
CREATE TABLE integration.message (
    locataire_id  UNIQUEIDENTIFIER  NOT NULL,
    id            UNIQUEIDENTIFIER  NOT NULL,
    connecteur_id UNIQUEIDENTIFIER  NOT NULL,
    controle      VARCHAR(50)       NOT NULL,
    evenement     VARCHAR(10)       NOT NULL,
    statut        VARCHAR(20)       NOT NULL,
    motif         VARCHAR(100),
    recu_le       DATETIMEOFFSET(6) NOT NULL,
    CONSTRAINT message_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT message_controle_uk UNIQUE (locataire_id, connecteur_id, controle),
    CONSTRAINT message_statut_ck CHECK (statut IN ('TRAITE', 'SANS_EFFET', 'EXCEPTION')),
    CONSTRAINT message_connecteur_fk FOREIGN KEY (locataire_id, connecteur_id) REFERENCES integration.connecteur (locataire_id, id)
);
CREATE INDEX message_exception_ix ON integration.message (locataire_id, statut, recu_le DESC);
-- Rapport de réconciliation d'un lot de migration (ST-10, ADR 0023) : volumes et causes de rejet en JSON, aucun contenu de message.
CREATE TABLE integration.lot_migration (
    locataire_id UNIQUEIDENTIFIER  NOT NULL,
    id           UNIQUEIDENTIFIER  NOT NULL,
    connecteur   VARCHAR(40)       NOT NULL,
    charge_le    DATETIMEOFFSET(6) NOT NULL,
    traites      INT               NOT NULL,
    sans_effet   INT               NOT NULL,
    doublons     INT               NOT NULL,
    rejetes      INT               NOT NULL,
    causes       NVARCHAR(MAX)     NOT NULL,
    CONSTRAINT lot_migration_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT lot_migration_causes_ck CHECK (ISJSON(causes) = 1)
);
CREATE INDEX lot_migration_recent_ix ON integration.lot_migration (locataire_id, charge_le DESC);
-- Rapport d'une reprise du système maison (ST-47 à ST-52, ADR 0050) : volumes, portée choisie, lignes rejetées par numéro et motif.
CREATE TABLE integration.reprise (
    locataire_id    UNIQUEIDENTIFIER  NOT NULL,
    id              UNIQUEIDENTIFIER  NOT NULL,
    nature          VARCHAR(20)       NOT NULL,
    charge_le       DATETIMEOFFSET(6) NOT NULL,
    charge_par      VARCHAR(255)      NOT NULL,
    reprises        INT               NOT NULL,
    hors_profondeur INT               NOT NULL,
    doublons        INT               NOT NULL,
    rejetees        INT               NOT NULL,
    depuis          DATE,
    agents          VARCHAR(5100),
    CONSTRAINT reprise_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT reprise_nature_ck CHECK (nature IN ('PORTAGE', 'PRECAUTION', 'CAS', 'ECLOSION'))
);
CREATE INDEX reprise_recente_ix ON integration.reprise (locataire_id, charge_le DESC);
CREATE TABLE integration.reprise_rejet (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    reprise_id   UNIQUEIDENTIFIER NOT NULL,
    ligne        INT              NOT NULL,
    cause        VARCHAR(100)     NOT NULL,
    CONSTRAINT reprise_rejet_pk PRIMARY KEY (locataire_id, reprise_id, ligne),
    CONSTRAINT reprise_rejet_reprise_fk FOREIGN KEY (locataire_id, reprise_id) REFERENCES integration.reprise (locataire_id, id)
);
--rollback DROP TABLE integration.reprise_rejet;
--rollback DROP TABLE integration.reprise;
--rollback DROP TABLE integration.lot_migration;
--rollback DROP TABLE integration.message;
--rollback DROP TABLE integration.connecteur;

--changeset pci:integration:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY integration.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON integration.connecteur,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON integration.connecteur AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON integration.connecteur AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON integration.message,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON integration.message AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON integration.message AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON integration.lot_migration,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON integration.lot_migration AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON integration.lot_migration AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON integration.reprise,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON integration.reprise AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON integration.reprise AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON integration.reprise_rejet,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON integration.reprise_rejet AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON integration.reprise_rejet AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY integration.isolation;

--changeset pci:integration:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : connecteurs et trace se mettent à jour ; lots et reprises ne s'écrivent qu'une fois.
GRANT SELECT, INSERT, UPDATE ON integration.connecteur TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON integration.message TO ${role_application};
GRANT SELECT, INSERT ON integration.lot_migration TO ${role_application};
GRANT SELECT, INSERT ON integration.reprise TO ${role_application};
GRANT SELECT, INSERT ON integration.reprise_rejet TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::integration.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::integration.isolation FROM ${role_application};
--rollback REVOKE ALL ON integration.reprise_rejet FROM ${role_application};
--rollback REVOKE ALL ON integration.reprise FROM ${role_application};
--rollback REVOKE ALL ON integration.lot_migration FROM ${role_application};
--rollback REVOKE ALL ON integration.message FROM ${role_application};
--rollback REVOKE ALL ON integration.connecteur FROM ${role_application};

--changeset pci:integration:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE integration.connecteur ADD version_ligne BIGINT NOT NULL CONSTRAINT df_connecteur_version_ligne DEFAULT 0;
ALTER TABLE integration.lot_migration ADD version_ligne BIGINT NOT NULL CONSTRAINT df_lot_migration_version_ligne DEFAULT 0;
ALTER TABLE integration.message ADD version_ligne BIGINT NOT NULL CONSTRAINT df_message_version_ligne DEFAULT 0;
--rollback ALTER TABLE integration.message DROP CONSTRAINT df_message_version_ligne; ALTER TABLE integration.message DROP COLUMN version_ligne;
--rollback ALTER TABLE integration.lot_migration DROP CONSTRAINT df_lot_migration_version_ligne; ALTER TABLE integration.lot_migration DROP COLUMN version_ligne;
--rollback ALTER TABLE integration.connecteur DROP CONSTRAINT df_connecteur_version_ligne; ALTER TABLE integration.connecteur DROP COLUMN version_ligne;
