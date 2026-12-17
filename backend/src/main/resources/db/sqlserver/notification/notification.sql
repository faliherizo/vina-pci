--liquibase formatted sql

--changeset pci:notification:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : destinataires et boîte d'envoi (MT-08 a), avis dans l'application, lectures et paramètres du tenant (ST-32),
-- état atteint sur PostgreSQL par pci:notification:001 et 002. Type et destinataire seulement : aucune donnée de l'événement.
CREATE SCHEMA notification;
--rollback DROP SCHEMA notification;

--changeset pci:notification:sqlserver-002-tables
CREATE TABLE notification.destinataires (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    par_type     NVARCHAR(MAX)    NOT NULL CONSTRAINT destinataires_par_type_df DEFAULT '{}'
        CONSTRAINT destinataires_par_type_ck CHECK (ISJSON(par_type, OBJECT) = 1),
    CONSTRAINT destinataires_pk PRIMARY KEY (locataire_id)
);
CREATE TABLE notification.notification (
    locataire_id UNIQUEIDENTIFIER  NOT NULL,
    id           UNIQUEIDENTIFIER  NOT NULL,
    type         VARCHAR(40)       NOT NULL,
    destinataire VARCHAR(254)      NOT NULL,
    statut       VARCHAR(20)       NOT NULL,
    tentatives   INT               NOT NULL,
    motif        VARCHAR(40),
    preparee     DATETIMEOFFSET(6) NOT NULL,
    traitee      DATETIMEOFFSET(6),
    CONSTRAINT notification_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT notification_tentatives_ck CHECK (tentatives BETWEEN 0 AND 3)
);
-- Réservation du lot (UPDLOCK, READPAST) : SQL Server verrouille chaque ligne lue, pas seulement chaque ligne rendue. Cet index
-- ordonné et couvrant fait lire au TOP n ses seules n lignes, sans tri ; sans lui, la première instance verrouillerait toute la file
-- du tenant et l'autre n'aurait rien à expédier. L'index filtré de PostgreSQL ne sert pas ici : le statut arrive en paramètre.
CREATE INDEX notification_attente_ix ON notification.notification (locataire_id, statut, preparee, id)
    INCLUDE (type, destinataire, tentatives, motif, traitee);
CREATE INDEX notification_recentes_ix ON notification.notification (locataire_id, preparee DESC);
CREATE TABLE notification.avis (
    locataire_id UNIQUEIDENTIFIER  NOT NULL,
    id           UNIQUEIDENTIFIER  NOT NULL,
    type         VARCHAR(40)       NOT NULL,
    emis_le      DATETIMEOFFSET(6) NOT NULL,
    CONSTRAINT avis_pk PRIMARY KEY (locataire_id, id)
);
CREATE INDEX avis_recents_ix ON notification.avis (locataire_id, emis_le DESC);
CREATE TABLE notification.avis_lecture (
    locataire_id UNIQUEIDENTIFIER  NOT NULL,
    avis_id      UNIQUEIDENTIFIER  NOT NULL,
    sujet        VARCHAR(255)      NOT NULL,
    lu_le        DATETIMEOFFSET(6) NOT NULL,
    CONSTRAINT avis_lecture_pk PRIMARY KEY (locataire_id, avis_id, sujet),
    CONSTRAINT avis_lecture_avis_fk FOREIGN KEY (locataire_id, avis_id) REFERENCES notification.avis (locataire_id, id)
);
CREATE TABLE notification.repere_lecture (
    locataire_id UNIQUEIDENTIFIER  NOT NULL,
    sujet        VARCHAR(255)      NOT NULL,
    lu_jusqua    DATETIMEOFFSET(6) NOT NULL,
    CONSTRAINT repere_lecture_pk PRIMARY KEY (locataire_id, sujet)
);
CREATE TABLE notification.parametres (
    locataire_id   UNIQUEIDENTIFIER NOT NULL,
    courriel_actif BIT              NOT NULL,
    CONSTRAINT parametres_notification_pk PRIMARY KEY (locataire_id)
);
--rollback DROP TABLE notification.parametres;
--rollback DROP TABLE notification.repere_lecture;
--rollback DROP TABLE notification.avis_lecture;
--rollback DROP TABLE notification.avis;
--rollback DROP TABLE notification.notification;
--rollback DROP TABLE notification.destinataires;

--changeset pci:notification:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY notification.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON notification.destinataires,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON notification.destinataires AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON notification.destinataires AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON notification.notification,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON notification.notification AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON notification.notification AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON notification.avis,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON notification.avis AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON notification.avis AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON notification.avis_lecture,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON notification.avis_lecture AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON notification.avis_lecture AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON notification.repere_lecture,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON notification.repere_lecture AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON notification.repere_lecture AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON notification.parametres,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON notification.parametres AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON notification.parametres AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY notification.isolation;

--changeset pci:notification:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : un avis et sa lecture ne se modifient pas ; rien ne se supprime (EF-018).
GRANT SELECT, INSERT, UPDATE ON notification.destinataires TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON notification.notification TO ${role_application};
GRANT SELECT, INSERT ON notification.avis TO ${role_application};
GRANT SELECT, INSERT ON notification.avis_lecture TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON notification.repere_lecture TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON notification.parametres TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::notification.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::notification.isolation FROM ${role_application};
--rollback REVOKE ALL ON notification.parametres FROM ${role_application};
--rollback REVOKE ALL ON notification.repere_lecture FROM ${role_application};
--rollback REVOKE ALL ON notification.avis_lecture FROM ${role_application};
--rollback REVOKE ALL ON notification.avis FROM ${role_application};
--rollback REVOKE ALL ON notification.notification FROM ${role_application};
--rollback REVOKE ALL ON notification.destinataires FROM ${role_application};

--changeset pci:notification:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE notification.destinataires ADD version_ligne BIGINT NOT NULL CONSTRAINT df_destinataires_version_ligne DEFAULT 0;
ALTER TABLE notification.parametres ADD version_ligne BIGINT NOT NULL CONSTRAINT df_parametres_version_ligne DEFAULT 0;
--rollback ALTER TABLE notification.parametres DROP CONSTRAINT df_parametres_version_ligne; ALTER TABLE notification.parametres DROP COLUMN version_ligne;
--rollback ALTER TABLE notification.destinataires DROP CONSTRAINT df_destinataires_version_ligne; ALTER TABLE notification.destinataires DROP COLUMN version_ligne;
