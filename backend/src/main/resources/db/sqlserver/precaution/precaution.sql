--liquibase formatted sql

--changeset pci:precaution:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : paramètres des précautions du tenant, précautions additionnelles des patients et origine des précautions
-- reprises du système maison, état atteint sur PostgreSQL par pci:precaution:001 à 003. Références logiques au patient, à
-- l'installation et aux valeurs de catalogue (aucune clé étrangère vers un autre module).
CREATE SCHEMA precaution;
--rollback DROP SCHEMA precaution;

--changeset pci:precaution:sqlserver-002-tables
CREATE TABLE precaution.parametres (
    locataire_id              UNIQUEIDENTIFIER NOT NULL,
    catalogue_types_id        UNIQUEIDENTIFIER,
    catalogue_motifs_id       UNIQUEIDENTIFIER,
    catalogue_motifs_levee_id UNIQUEIDENTIFIER,
    CONSTRAINT parametres_pk PRIMARY KEY (locataire_id)
);
CREATE TABLE precaution.precaution (
    locataire_id    UNIQUEIDENTIFIER NOT NULL,
    id              UNIQUEIDENTIFIER NOT NULL,
    patient_id      UNIQUEIDENTIFIER NOT NULL,
    installation_id UNIQUEIDENTIFIER NOT NULL,
    type_id         UNIQUEIDENTIFIER NOT NULL,
    motif_id        UNIQUEIDENTIFIER NOT NULL,
    debut           DATETIME2(6)     NOT NULL,
    fin             DATETIME2(6),
    motif_levee_id  UNIQUEIDENTIFIER,
    CONSTRAINT precaution_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT precaution_periode_ck CHECK (fin IS NULL OR fin >= debut),
    CONSTRAINT precaution_levee_ck CHECK ((fin IS NULL AND motif_levee_id IS NULL) OR (fin IS NOT NULL AND motif_levee_id IS NOT NULL))
);
CREATE INDEX precaution_patient_ix ON precaution.precaution (locataire_id, patient_id, debut DESC);
-- Table distincte (ST-54) : la mise à jour d'une précaution réécrit sa ligne entière, l'origine ne doit pas en dépendre.
CREATE TABLE precaution.origine_reprise (
    locataire_id   UNIQUEIDENTIFIER NOT NULL,
    id             UNIQUEIDENTIFIER NOT NULL,
    notes          VARCHAR(4000),
    prelevement_le DATE,
    resultat       VARCHAR(100),
    CONSTRAINT origine_reprise_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT origine_reprise_precaution_fk FOREIGN KEY (locataire_id, id) REFERENCES precaution.precaution (locataire_id, id)
);
--rollback DROP TABLE precaution.origine_reprise;
--rollback DROP TABLE precaution.precaution;
--rollback DROP TABLE precaution.parametres;

--changeset pci:precaution:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY precaution.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON precaution.parametres,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON precaution.parametres AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON precaution.parametres AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON precaution.precaution,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON precaution.precaution AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON precaution.precaution AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON precaution.origine_reprise,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON precaution.origine_reprise AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON precaution.origine_reprise AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY precaution.isolation;

--changeset pci:precaution:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : l'origine d'une reprise ne s'écrit qu'une fois.
GRANT SELECT, INSERT, UPDATE ON precaution.parametres TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON precaution.precaution TO ${role_application};
GRANT SELECT, INSERT ON precaution.origine_reprise TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::precaution.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::precaution.isolation FROM ${role_application};
--rollback REVOKE ALL ON precaution.origine_reprise FROM ${role_application};
--rollback REVOKE ALL ON precaution.precaution FROM ${role_application};
--rollback REVOKE ALL ON precaution.parametres FROM ${role_application};

--changeset pci:precaution:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE precaution.origine_reprise ADD version_ligne BIGINT NOT NULL CONSTRAINT df_origine_reprise_version_ligne DEFAULT 0;
ALTER TABLE precaution.parametres ADD version_ligne BIGINT NOT NULL CONSTRAINT df_parametres_version_ligne DEFAULT 0;
ALTER TABLE precaution.precaution ADD version_ligne BIGINT NOT NULL CONSTRAINT df_precaution_version_ligne DEFAULT 0;
--rollback ALTER TABLE precaution.precaution DROP CONSTRAINT df_precaution_version_ligne; ALTER TABLE precaution.precaution DROP COLUMN version_ligne;
--rollback ALTER TABLE precaution.parametres DROP CONSTRAINT df_parametres_version_ligne; ALTER TABLE precaution.parametres DROP COLUMN version_ligne;
--rollback ALTER TABLE precaution.origine_reprise DROP CONSTRAINT df_origine_reprise_version_ligne; ALTER TABLE precaution.origine_reprise DROP COLUMN version_ligne;
