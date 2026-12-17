--liquibase formatted sql

--changeset pci:mortalite:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : décès des patients (ST-22, ADR 0034) et leur provenance (ST-34, ADR 0044), état atteint sur PostgreSQL par
-- pci:mortalite:001 et 002. Références logiques au patient et à l'installation ; un patient n'a qu'un décès actif, un retrait est
-- conservé.
CREATE SCHEMA mortalite;
--rollback DROP SCHEMA mortalite;

--changeset pci:mortalite:sqlserver-002-tables
-- Les égalités de nullité de PostgreSQL ((a IS NULL) = (b IS NULL)) sont réécrites en disjonctions ; l'unicité du décès actif est un
-- index unique filtré, comme sur PostgreSQL.
CREATE TABLE mortalite.deces (
    locataire_id          UNIQUEIDENTIFIER  NOT NULL,
    id                    UNIQUEIDENTIFIER  NOT NULL,
    patient_id            UNIQUEIDENTIFIER  NOT NULL,
    installation_id       UNIQUEIDENTIFIER  NOT NULL,
    date_deces            DATE              NOT NULL,
    cause                 VARCHAR(250),
    imputabilite          VARCHAR(20)       NOT NULL,
    declare_par           VARCHAR(255)      NOT NULL,
    declare_le            DATETIMEOFFSET(6) NOT NULL,
    retire_par            VARCHAR(255),
    retire_le             DATETIMEOFFSET(6),
    origine_date          VARCHAR(20)       NOT NULL CONSTRAINT deces_origine_date_df DEFAULT 'SAISIE',
    origine_cause         VARCHAR(20),
    date_saisie_remplacee DATE,
    modifie_par           VARCHAR(255),
    modifie_le            DATETIMEOFFSET(6),
    CONSTRAINT deces_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT deces_imputabilite_ck CHECK (imputabilite IN ('ATTRIBUABLE', 'CONTRIBUTIVE', 'NON_LIEE', 'INDETERMINEE')),
    CONSTRAINT deces_retrait_ck CHECK ((retire_par IS NULL AND retire_le IS NULL) OR (retire_par IS NOT NULL AND retire_le IS NOT NULL)),
    CONSTRAINT deces_origine_date_ck CHECK (origine_date IN ('SAISIE', 'INTERFACE')),
    CONSTRAINT deces_origine_cause_ck
        CHECK ((cause IS NULL AND origine_cause IS NULL) OR (cause IS NOT NULL AND origine_cause IN ('SAISIE', 'INTERFACE'))),
    CONSTRAINT deces_modification_ck
        CHECK ((modifie_par IS NULL AND modifie_le IS NULL) OR (modifie_par IS NOT NULL AND modifie_le IS NOT NULL))
);
CREATE UNIQUE INDEX deces_actif_uk ON mortalite.deces (locataire_id, patient_id) WHERE retire_le IS NULL;
CREATE INDEX deces_periode_ix ON mortalite.deces (locataire_id, date_deces DESC) WHERE retire_le IS NULL;
--rollback DROP TABLE mortalite.deces;

--changeset pci:mortalite:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY mortalite.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON mortalite.deces,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON mortalite.deces AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON mortalite.deces AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY mortalite.isolation;

--changeset pci:mortalite:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : un décès se retire (UPDATE) ; rien ne se supprime (EF-018).
GRANT SELECT, INSERT, UPDATE ON mortalite.deces TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::mortalite.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::mortalite.isolation FROM ${role_application};
--rollback REVOKE ALL ON mortalite.deces FROM ${role_application};

--changeset pci:mortalite:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE mortalite.deces ADD version_ligne BIGINT NOT NULL CONSTRAINT df_deces_version_ligne DEFAULT 0;
--rollback ALTER TABLE mortalite.deces DROP CONSTRAINT df_deces_version_ligne; ALTER TABLE mortalite.deces DROP COLUMN version_ligne;
