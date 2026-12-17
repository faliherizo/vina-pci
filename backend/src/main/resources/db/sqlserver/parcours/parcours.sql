--liquibase formatted sql

--changeset pci:parcours:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : séjours, mouvements et rendez-vous, état atteint sur PostgreSQL par pci:parcours:001 à 008. Références
-- logiques au patient, à l'installation et à l'unité (aucune clé étrangère vers un autre module). Instants locaux du système
-- source en DATETIME2 (TIMESTAMP sans fuseau), instants de la plateforme en DATETIMEOFFSET.
CREATE SCHEMA parcours;
--rollback DROP SCHEMA parcours;

--changeset pci:parcours:sqlserver-002-tables
CREATE TABLE parcours.sejour (
    locataire_id           UNIQUEIDENTIFIER  NOT NULL,
    id                     UNIQUEIDENTIFIER  NOT NULL,
    patient_id             UNIQUEIDENTIFIER  NOT NULL,
    installation_id        UNIQUEIDENTIFIER  NOT NULL,
    numero_visite          VARCHAR(30)       NOT NULL,
    admis_le               DATETIME2(6)      NOT NULL,
    sorti_le               DATETIME2(6),
    cree_le                DATETIMEOFFSET(6) NOT NULL CONSTRAINT sejour_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    medecin_systeme        VARCHAR(30),
    medecin_code           VARCHAR(20),
    medecin_nom            VARCHAR(250),
    specialite_systeme     VARCHAR(30),
    specialite_code        VARCHAR(20),
    raison_systeme         VARCHAR(30),
    raison_code            VARCHAR(20),
    diagnostic_code        VARCHAR(20),
    diagnostic_libelle     VARCHAR(250),
    diagnostic_systeme     VARCHAR(20),
    sexe_systeme           VARCHAR(30),
    sexe_code              VARCHAR(20),
    -- INT plutôt que SMALLINT : l'entité porte un Integer, et la contrainte borne la valeur comme sur PostgreSQL.
    age_admission          INT,
    type_admission_systeme VARCHAR(30),
    type_admission_code    VARCHAR(20),
    CONSTRAINT sejour_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT sejour_visite_uk UNIQUE (locataire_id, installation_id, numero_visite),
    CONSTRAINT sejour_periode_ck CHECK (sorti_le IS NULL OR sorti_le >= admis_le),
    CONSTRAINT sejour_age_admission_ck CHECK (age_admission BETWEEN 0 AND 150)
);
CREATE INDEX sejour_patient_ix ON parcours.sejour (locataire_id, patient_id, admis_le DESC);
CREATE INDEX sejour_specialite_ix ON parcours.sejour (locataire_id, installation_id, specialite_code);
CREATE INDEX sejour_medecin_ix ON parcours.sejour (locataire_id, installation_id, medecin_code);
-- Séjours index d'une installation sortis dans une période (ST-18).
CREATE INDEX sejour_sortie_ix ON parcours.sejour (locataire_id, installation_id, sorti_le) WHERE sorti_le IS NOT NULL;
CREATE INDEX sejour_profil_ix ON parcours.sejour (locataire_id, installation_id, age_admission);

CREATE TABLE parcours.mouvement (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    sejour_id    UNIQUEIDENTIFIER NOT NULL,
    rang         INT              NOT NULL,
    unite_id     UNIQUEIDENTIFIER NOT NULL,
    debut        DATETIME2(6)     NOT NULL,
    nature       VARCHAR(20)      NOT NULL,
    annule_le    DATETIME2(6),
    CONSTRAINT mouvement_pk PRIMARY KEY (locataire_id, sejour_id, rang),
    CONSTRAINT mouvement_nature_ck CHECK (nature IN ('ADMISSION', 'TRANSFERT', 'SORTIE')),
    CONSTRAINT mouvement_sejour_fk FOREIGN KEY (locataire_id, sejour_id) REFERENCES parcours.sejour (locataire_id, id)
);

CREATE TABLE parcours.rendez_vous (
    locataire_id       UNIQUEIDENTIFIER NOT NULL,
    id                 UNIQUEIDENTIFIER NOT NULL,
    patient_id         UNIQUEIDENTIFIER NOT NULL,
    systeme_source     VARCHAR(30)      NOT NULL,
    identifiant_source VARCHAR(50)      NOT NULL,
    installation_id    UNIQUEIDENTIFIER NOT NULL,
    debut              DATETIME2(6)     NOT NULL,
    clinique           VARCHAR(20),
    statut             VARCHAR(10)      NOT NULL,
    version            INT              NOT NULL,
    version_signalee   INT,
    CONSTRAINT rendez_vous_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT rendez_vous_source_uk UNIQUE (locataire_id, systeme_source, identifiant_source),
    CONSTRAINT rendez_vous_statut_ck CHECK (statut IN ('PREVU', 'ANNULE')),
    CONSTRAINT rendez_vous_version_ck CHECK (version >= 1),
    CONSTRAINT rendez_vous_signal_ck CHECK (version_signalee IS NULL OR version_signalee BETWEEN 1 AND version)
);
CREATE INDEX rendez_vous_attendus_ix ON parcours.rendez_vous (locataire_id, debut);
--rollback DROP TABLE parcours.rendez_vous;
--rollback DROP TABLE parcours.mouvement;
--rollback DROP TABLE parcours.sejour;

--changeset pci:parcours:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY parcours.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON parcours.sejour,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON parcours.sejour AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON parcours.sejour AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON parcours.mouvement,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON parcours.mouvement AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON parcours.mouvement AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON parcours.rendez_vous,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON parcours.rendez_vous AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON parcours.rendez_vous AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY parcours.isolation;

--changeset pci:parcours:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : Hibernate réécrit la collection ordonnée des mouvements (suppression permise sur cette seule
-- table enfant) ; un rendez-vous se déplace ou s'annule, rien ne se supprime.
GRANT SELECT, INSERT, UPDATE ON parcours.sejour TO ${role_application};
GRANT SELECT, INSERT, UPDATE, DELETE ON parcours.mouvement TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON parcours.rendez_vous TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::parcours.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::parcours.isolation FROM ${role_application};
--rollback REVOKE ALL ON parcours.rendez_vous FROM ${role_application};
--rollback REVOKE ALL ON parcours.mouvement FROM ${role_application};
--rollback REVOKE ALL ON parcours.sejour FROM ${role_application};

--changeset pci:parcours:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE parcours.rendez_vous ADD version_ligne BIGINT NOT NULL CONSTRAINT df_rendez_vous_version_ligne DEFAULT 0;
ALTER TABLE parcours.sejour ADD version_ligne BIGINT NOT NULL CONSTRAINT df_sejour_version_ligne DEFAULT 0;
--rollback ALTER TABLE parcours.sejour DROP CONSTRAINT df_sejour_version_ligne; ALTER TABLE parcours.sejour DROP COLUMN version_ligne;
--rollback ALTER TABLE parcours.rendez_vous DROP CONSTRAINT df_rendez_vous_version_ligne; ALTER TABLE parcours.rendez_vous DROP COLUMN version_ligne;
