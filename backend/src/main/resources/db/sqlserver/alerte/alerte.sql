--liquibase formatted sql

--changeset pci:alerte:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : portages (statut porteur du patient) et alertes émises à ses mouvements, état atteint sur PostgreSQL par
-- pci:alerte:001 à 003. Références logiques au patient, au séjour, à l'installation, au cas et aux valeurs de catalogue (aucune clé
-- étrangère vers un autre module). Une alerte au plus par portage et par mouvement (message ADT rejoué).
CREATE SCHEMA alerte;
--rollback DROP SCHEMA alerte;

--changeset pci:alerte:sqlserver-002-tables
CREATE TABLE alerte.parametres (
    locataire_id            UNIQUEIDENTIFIER NOT NULL,
    catalogue_agents_id     UNIQUEIDENTIFIER,
    catalogue_motifs_fin_id UNIQUEIDENTIFIER,
    CONSTRAINT parametres_pk PRIMARY KEY (locataire_id)
);
-- Levée complète ou absente : fin, motif, auteur et instant de la levée sont tous renseignés ou tous vides.
CREATE TABLE alerte.portage (
    locataire_id           UNIQUEIDENTIFIER  NOT NULL,
    id                     UNIQUEIDENTIFIER  NOT NULL,
    patient_id             UNIQUEIDENTIFIER  NOT NULL,
    agent_id               UNIQUEIDENTIFIER  NOT NULL,
    debut                  DATE              NOT NULL,
    cas_id                 UNIQUEIDENTIFIER,
    declare_par            VARCHAR(255)      NOT NULL,
    declare_le             DATETIMEOFFSET(6) NOT NULL,
    fin                    DATE,
    motif_fin_id           UNIQUEIDENTIFIER,
    leve_par               VARCHAR(255),
    leve_le                DATETIMEOFFSET(6),
    origine_notes          VARCHAR(4000),
    origine_prelevement_le DATE,
    origine_resultat       VARCHAR(100),
    CONSTRAINT portage_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT portage_periode_ck CHECK (fin IS NULL OR fin >= debut),
    CONSTRAINT portage_levee_ck CHECK (
        (fin IS NULL AND motif_fin_id IS NULL AND leve_par IS NULL AND leve_le IS NULL)
        OR (fin IS NOT NULL AND motif_fin_id IS NOT NULL AND leve_par IS NOT NULL AND leve_le IS NOT NULL))
);
CREATE INDEX portage_patient_ix ON alerte.portage (locataire_id, patient_id, debut DESC);
CREATE TABLE alerte.alerte (
    locataire_id    UNIQUEIDENTIFIER  NOT NULL,
    id              UNIQUEIDENTIFIER  NOT NULL,
    portage_id      UNIQUEIDENTIFIER  NOT NULL,
    patient_id      UNIQUEIDENTIFIER  NOT NULL,
    agent_id        UNIQUEIDENTIFIER  NOT NULL,
    sejour_id       UNIQUEIDENTIFIER  NOT NULL,
    installation_id UNIQUEIDENTIFIER  NOT NULL,
    nature          VARCHAR(20)       NOT NULL,
    moment          DATETIME2(6)      NOT NULL,
    emise_le        DATETIMEOFFSET(6) NOT NULL,
    accuse_par      VARCHAR(255),
    accuse_le       DATETIMEOFFSET(6),
    CONSTRAINT alerte_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT alerte_portage_fk FOREIGN KEY (locataire_id, portage_id) REFERENCES alerte.portage (locataire_id, id),
    CONSTRAINT alerte_mouvement_uk UNIQUE (locataire_id, portage_id, sejour_id, moment),
    CONSTRAINT alerte_accuse_ck CHECK ((accuse_par IS NULL AND accuse_le IS NULL) OR (accuse_par IS NOT NULL AND accuse_le IS NOT NULL))
);
CREATE INDEX alerte_file_ix ON alerte.alerte (locataire_id, installation_id, emise_le DESC);
--rollback DROP TABLE alerte.alerte;
--rollback DROP TABLE alerte.portage;
--rollback DROP TABLE alerte.parametres;

--changeset pci:alerte:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY alerte.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON alerte.parametres,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON alerte.parametres AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON alerte.parametres AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON alerte.portage,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON alerte.portage AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON alerte.portage AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON alerte.alerte,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON alerte.alerte AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON alerte.alerte AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY alerte.isolation;

--changeset pci:alerte:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : un portage se lève (UPDATE), une alerte s'accuse (UPDATE) ; rien ne se supprime (EF-018).
GRANT SELECT, INSERT, UPDATE ON alerte.parametres TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON alerte.portage TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON alerte.alerte TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::alerte.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::alerte.isolation FROM ${role_application};
--rollback REVOKE ALL ON alerte.alerte FROM ${role_application};
--rollback REVOKE ALL ON alerte.portage FROM ${role_application};
--rollback REVOKE ALL ON alerte.parametres FROM ${role_application};

--changeset pci:alerte:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE alerte.alerte ADD version_ligne BIGINT NOT NULL CONSTRAINT df_alerte_version_ligne DEFAULT 0;
ALTER TABLE alerte.parametres ADD version_ligne BIGINT NOT NULL CONSTRAINT df_parametres_version_ligne DEFAULT 0;
ALTER TABLE alerte.portage ADD version_ligne BIGINT NOT NULL CONSTRAINT df_portage_version_ligne DEFAULT 0;
--rollback ALTER TABLE alerte.portage DROP CONSTRAINT df_portage_version_ligne; ALTER TABLE alerte.portage DROP COLUMN version_ligne;
--rollback ALTER TABLE alerte.parametres DROP CONSTRAINT df_parametres_version_ligne; ALTER TABLE alerte.parametres DROP COLUMN version_ligne;
--rollback ALTER TABLE alerte.alerte DROP CONSTRAINT df_alerte_version_ligne; ALTER TABLE alerte.alerte DROP COLUMN version_ligne;
