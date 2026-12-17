--liquibase formatted sql

--changeset pci:incident:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : événements de sécurité du tenant et seuils de détection (ST-12 a), état atteint sur PostgreSQL par
-- pci:incident:001. Aucun nom ni valeur d'identifiant : identifiants internes, nombres et textes d'enquête.
CREATE SCHEMA incident;
--rollback DROP SCHEMA incident;

--changeset pci:incident:sqlserver-002-tables
-- Rubriques et rapport en objets JSON ; l'égalité de nullité de PostgreSQL ((rapport IS NULL) = (clos_le IS NULL)) est réécrite
-- en disjonction. L'index des événements ouverts est filtré comme sur PostgreSQL (prédicat constant).
CREATE TABLE incident.evenement_securite (
    locataire_id    UNIQUEIDENTIFIER  NOT NULL,
    id              UNIQUEIDENTIFIER  NOT NULL,
    nature          VARCHAR(40)       NOT NULL,
    acteur_en_cause VARCHAR(255)      NOT NULL,
    signale_le      DATETIMEOFFSET(6) NOT NULL,
    rubriques       NVARCHAR(MAX)     NOT NULL CONSTRAINT evenement_securite_rubriques_ck CHECK (ISJSON(rubriques, OBJECT) = 1),
    rapport         NVARCHAR(MAX)     CONSTRAINT evenement_securite_rapport_ck CHECK (ISJSON(rapport, OBJECT) = 1),
    clos_le         DATETIMEOFFSET(6),
    CONSTRAINT evenement_securite_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT evenement_securite_cloture_ck CHECK ((rapport IS NULL AND clos_le IS NULL) OR (rapport IS NOT NULL AND clos_le IS NOT NULL))
);
CREATE INDEX evenement_securite_recents_ix ON incident.evenement_securite (locataire_id, signale_le DESC);
CREATE INDEX evenement_securite_ouverts_ix ON incident.evenement_securite (locataire_id, acteur_en_cause, signale_le)
    WHERE clos_le IS NULL;
CREATE TABLE incident.seuils_detection (
    locataire_id    UNIQUEIDENTIFIER NOT NULL,
    seuil           INT              NOT NULL CONSTRAINT seuils_detection_seuil_ck CHECK (seuil BETWEEN 1 AND 1000),
    fenetre_minutes INT              NOT NULL CONSTRAINT seuils_detection_fenetre_ck CHECK (fenetre_minutes BETWEEN 1 AND 1440),
    CONSTRAINT seuils_detection_pk PRIMARY KEY (locataire_id)
);
--rollback DROP TABLE incident.seuils_detection;
--rollback DROP TABLE incident.evenement_securite;

--changeset pci:incident:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY incident.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON incident.evenement_securite,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON incident.evenement_securite AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON incident.evenement_securite AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON incident.seuils_detection,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON incident.seuils_detection AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON incident.seuils_detection AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY incident.isolation;

--changeset pci:incident:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : un événement se clôt (UPDATE) mais ne se supprime pas.
GRANT SELECT, INSERT, UPDATE ON incident.evenement_securite TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON incident.seuils_detection TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::incident.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::incident.isolation FROM ${role_application};
--rollback REVOKE ALL ON incident.seuils_detection FROM ${role_application};
--rollback REVOKE ALL ON incident.evenement_securite FROM ${role_application};

--changeset pci:incident:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE incident.seuils_detection ADD version_ligne BIGINT NOT NULL CONSTRAINT df_seuils_detection_version_ligne DEFAULT 0;
--rollback ALTER TABLE incident.seuils_detection DROP CONSTRAINT df_seuils_detection_version_ligne; ALTER TABLE incident.seuils_detection DROP COLUMN version_ligne;
