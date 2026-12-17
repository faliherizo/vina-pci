--liquibase formatted sql

--changeset pci:soutien:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : billets de soutien envoyés à l'éditeur (ST-68, ADR 0060), état atteint sur PostgreSQL par pci:soutien:001 à
-- 003. Le demandeur est le sujet stable de son jeton ; la capture est chiffrée (clé par tenant) ; rien ne se supprime.
CREATE SCHEMA soutien;
--rollback DROP SCHEMA soutien;

--changeset pci:soutien:sqlserver-002-tables
-- L'index de la file de l'éditeur porte sur l'échéance de l'étape en cours : PostgreSQL l'indexe comme expression, SQL Server par une
-- colonne calculée persistée de même expression (non lue par l'API).
CREATE TABLE soutien.billet (
    locataire_id             UNIQUEIDENTIFIER  NOT NULL,
    id                       UNIQUEIDENTIFIER  NOT NULL,
    demandeur                VARCHAR(255)      NOT NULL,
    titre                    VARCHAR(120)      NOT NULL,
    description              VARCHAR(4000)     NOT NULL,
    ecran                    VARCHAR(300)      NOT NULL,
    a_capture                BIT               NOT NULL,
    cree_le                  DATETIMEOFFSET(6) NOT NULL,
    priorite                 VARCHAR(2)        NOT NULL CONSTRAINT billet_priorite_ck CHECK (priorite IN ('P1', 'P2', 'P3', 'P4')),
    statut                   VARCHAR(20)       NOT NULL CONSTRAINT billet_statut_ck
        CHECK (statut IN ('NOUVEAU', 'PRIS_EN_CHARGE', 'EN_ATTENTE_DEMANDEUR', 'RESOLU', 'FERME')),
    echeance_prise_en_charge DATETIMEOFFSET(6) NOT NULL,
    echeance_resolution      DATETIMEOFFSET(6) NOT NULL,
    pris_en_charge_le        DATETIMEOFFSET(6),
    resolu_le                DATETIMEOFFSET(6),
    echeance_courante        AS (CASE WHEN pris_en_charge_le IS NULL THEN echeance_prise_en_charge ELSE echeance_resolution END) PERSISTED,
    CONSTRAINT billet_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT billet_id_uk UNIQUE (id)
);
CREATE INDEX billet_demandeur_ix ON soutien.billet (locataire_id, demandeur, cree_le DESC);
CREATE INDEX billet_echeance_courante_ix ON soutien.billet (echeance_courante, id);
CREATE TABLE soutien.message_billet (
    locataire_id UNIQUEIDENTIFIER  NOT NULL,
    id           UNIQUEIDENTIFIER  NOT NULL,
    billet_id    UNIQUEIDENTIFIER  NOT NULL,
    auteur       VARCHAR(20)       NOT NULL CONSTRAINT message_billet_auteur_ck CHECK (auteur IN ('DEMANDEUR', 'EDITEUR')),
    texte        VARCHAR(4000)     NOT NULL,
    envoye_le    DATETIMEOFFSET(6) NOT NULL,
    CONSTRAINT message_billet_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT message_billet_billet_fk FOREIGN KEY (locataire_id, billet_id) REFERENCES soutien.billet (locataire_id, id)
);
CREATE INDEX message_billet_fil_ix ON soutien.message_billet (locataire_id, billet_id, envoye_le);
CREATE TABLE soutien.capture_billet (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    billet_id    UNIQUEIDENTIFIER NOT NULL,
    type_capture VARCHAR(10)      NOT NULL CONSTRAINT capture_billet_type_ck CHECK (type_capture IN ('PNG', 'JPEG')),
    contenu      VARBINARY(MAX)   NOT NULL,
    CONSTRAINT capture_billet_pk PRIMARY KEY (locataire_id, billet_id),
    CONSTRAINT capture_billet_billet_fk FOREIGN KEY (locataire_id, billet_id) REFERENCES soutien.billet (locataire_id, id)
);
CREATE TABLE soutien.consultation_capture (
    locataire_id UNIQUEIDENTIFIER  NOT NULL,
    id           UNIQUEIDENTIFIER  NOT NULL,
    billet_id    UNIQUEIDENTIFIER  NOT NULL,
    operateur    VARCHAR(255)      NOT NULL,
    consultee_le DATETIMEOFFSET(6) NOT NULL,
    CONSTRAINT consultation_capture_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT consultation_capture_billet_fk FOREIGN KEY (locataire_id, billet_id) REFERENCES soutien.billet (locataire_id, id)
);
CREATE INDEX consultation_capture_billet_ix ON soutien.consultation_capture (locataire_id, billet_id, consultee_le);
--rollback DROP TABLE soutien.consultation_capture;
--rollback DROP TABLE soutien.capture_billet;
--rollback DROP TABLE soutien.message_billet;
--rollback DROP TABLE soutien.billet;

--changeset pci:soutien:sqlserver-003-isolation splitStatements:false
-- Mêmes règles que les politiques PostgreSQL (ADR 0060) : lecture par le tenant ou la portée plateforme (predicat_registre) ;
-- un billet et sa capture ne s'insèrent que dans le tenant (predicat_locataire) ; le suivi et les messages s'écrivent par l'un ou
-- l'autre ; une consultation de capture n'est consignée que par l'éditeur (predicat_plateforme).
CREATE SECURITY POLICY soutien.isolation
    ADD FILTER PREDICATE securite.predicat_registre(locataire_id) ON soutien.billet,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON soutien.billet AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_registre(locataire_id) ON soutien.billet AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_registre(locataire_id) ON soutien.message_billet,
    ADD BLOCK PREDICATE securite.predicat_registre(locataire_id) ON soutien.message_billet AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_registre(locataire_id) ON soutien.message_billet AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_registre(locataire_id) ON soutien.capture_billet,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON soutien.capture_billet AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON soutien.capture_billet AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_registre(locataire_id) ON soutien.consultation_capture,
    ADD BLOCK PREDICATE securite.predicat_plateforme(locataire_id) ON soutien.consultation_capture AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_plateforme(locataire_id) ON soutien.consultation_capture AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY soutien.isolation;

--changeset pci:soutien:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : le suivi d'un billet change ; messages, capture et consultations ne font que s'ajouter.
GRANT SELECT, INSERT, UPDATE ON soutien.billet TO ${role_application};
GRANT SELECT, INSERT ON soutien.message_billet TO ${role_application};
GRANT SELECT, INSERT ON soutien.capture_billet TO ${role_application};
GRANT SELECT, INSERT ON soutien.consultation_capture TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::soutien.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::soutien.isolation FROM ${role_application};
--rollback REVOKE ALL ON soutien.consultation_capture FROM ${role_application};
--rollback REVOKE ALL ON soutien.capture_billet FROM ${role_application};
--rollback REVOKE ALL ON soutien.message_billet FROM ${role_application};
--rollback REVOKE ALL ON soutien.billet FROM ${role_application};

--changeset pci:soutien:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE soutien.billet ADD version_ligne BIGINT NOT NULL CONSTRAINT df_billet_version_ligne DEFAULT 0;
ALTER TABLE soutien.capture_billet ADD version_ligne BIGINT NOT NULL CONSTRAINT df_capture_billet_version_ligne DEFAULT 0;
ALTER TABLE soutien.consultation_capture ADD version_ligne BIGINT NOT NULL CONSTRAINT df_consultation_capture_version_ligne DEFAULT 0;
ALTER TABLE soutien.message_billet ADD version_ligne BIGINT NOT NULL CONSTRAINT df_message_billet_version_ligne DEFAULT 0;
--rollback ALTER TABLE soutien.message_billet DROP CONSTRAINT df_message_billet_version_ligne; ALTER TABLE soutien.message_billet DROP COLUMN version_ligne;
--rollback ALTER TABLE soutien.consultation_capture DROP CONSTRAINT df_consultation_capture_version_ligne; ALTER TABLE soutien.consultation_capture DROP COLUMN version_ligne;
--rollback ALTER TABLE soutien.capture_billet DROP CONSTRAINT df_capture_billet_version_ligne; ALTER TABLE soutien.capture_billet DROP COLUMN version_ligne;
--rollback ALTER TABLE soutien.billet DROP CONSTRAINT df_billet_version_ligne; ALTER TABLE soutien.billet DROP COLUMN version_ligne;
