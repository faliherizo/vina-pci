--liquibase formatted sql

--changeset pci:patient:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : patients, identifiants et fusions, état atteint sur PostgreSQL par pci:patient:001 à 007 (la table des
-- paramètres, supprimée par 005, n'existe pas ici). Aucune valeur d'identifiant ni nom en clair n'est écrit : valeurs chiffrées
-- (AES-GCM, clé du tenant) et empreintes HMAC pour la recherche exacte (ADR 0006, ADR 0040). Les colonnes du nom en clair ne
-- servent qu'aux lignes antérieures au chiffrement ; elles restent vides sur une installation neuve.
CREATE SCHEMA patient;
--rollback DROP SCHEMA patient;

--changeset pci:patient:sqlserver-002-tables
CREATE TABLE patient.patient (
    locataire_id   UNIQUEIDENTIFIER  NOT NULL,
    id             UNIQUEIDENTIFIER  NOT NULL,
    nom            VARCHAR(100),
    prenom         VARCHAR(100),
    nom_normalise  VARCHAR(100),
    nom_chiffre    VARBINARY(MAX),
    prenom_chiffre VARBINARY(MAX),
    empreinte_nom  VARBINARY(64),
    date_naissance DATE              NOT NULL,
    etat_identite  VARCHAR(12)       NOT NULL,
    sexe_id        UNIQUEIDENTIFIER,
    cree_le        DATETIMEOFFSET(6) NOT NULL CONSTRAINT patient_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT patient_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT patient_etat_ck CHECK (etat_identite IN ('PROVISOIRE', 'CONFIRMEE', 'FUSIONNEE')),
    CONSTRAINT patient_nom_protege_ck CHECK (
        (CASE WHEN nom_chiffre IS NULL THEN 1 ELSE 0 END) = (CASE WHEN prenom_chiffre IS NULL THEN 1 ELSE 0 END)
        AND (CASE WHEN nom_chiffre IS NULL THEN 1 ELSE 0 END) = (CASE WHEN empreinte_nom IS NULL THEN 1 ELSE 0 END)
        AND (nom_chiffre IS NOT NULL OR nom IS NOT NULL))
);
-- Recherche exacte par empreinte du nom, par date de naissance, et liste par date de création, toujours dans le tenant.
CREATE INDEX patient_empreinte_nom_idx ON patient.patient (locataire_id, empreinte_nom, id);
CREATE INDEX patient_naissance_idx ON patient.patient (locataire_id, date_naissance, id);
CREATE INDEX patient_cree_le_idx ON patient.patient (locataire_id, cree_le, id);

CREATE TABLE patient.identifiant_patient (
    locataire_id        UNIQUEIDENTIFIER  NOT NULL,
    id                  UNIQUEIDENTIFIER  NOT NULL,
    patient_id          UNIQUEIDENTIFIER  NOT NULL,
    type_identifiant_id UNIQUEIDENTIFIER  NOT NULL,
    installation_id     UNIQUEIDENTIFIER,
    valeur_chiffree     VARBINARY(MAX)    NOT NULL,
    empreinte           VARBINARY(64)     NOT NULL,
    longueur            SMALLINT          NOT NULL,
    suffixe_visible     VARCHAR(4)        NOT NULL,
    est_unique          BIT               NOT NULL,
    cree_le             DATETIMEOFFSET(6) NOT NULL CONSTRAINT identifiant_patient_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT identifiant_patient_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT identifiant_patient_longueur_ck CHECK (longueur BETWEEN 1 AND 64),
    CONSTRAINT identifiant_patient_patient_fk FOREIGN KEY (locataire_id, patient_id) REFERENCES patient.patient (locataire_id, id)
);
-- Une valeur d'un type unique n'appartient qu'à un patient du tenant (par installation pour un type de portée installation).
-- Un index unique de SQL Server tient deux NULL pour égaux : l'équivalent du NULLS NOT DISTINCT de PostgreSQL.
CREATE UNIQUE INDEX identifiant_patient_valeur_uk ON patient.identifiant_patient
    (locataire_id, type_identifiant_id, installation_id, empreinte) WHERE est_unique = 1;
-- Invariant de l'agrégat, aussi garanti en base : un identifiant par type et par portée pour un patient.
CREATE UNIQUE INDEX identifiant_patient_type_uk ON patient.identifiant_patient
    (locataire_id, patient_id, type_identifiant_id, installation_id);
CREATE INDEX identifiant_patient_recherche_idx ON patient.identifiant_patient (locataire_id, type_identifiant_id, empreinte);

CREATE TABLE patient.fusion (
    locataire_id   UNIQUEIDENTIFIER  NOT NULL,
    id             UNIQUEIDENTIFIER  NOT NULL,
    survivant_id   UNIQUEIDENTIFIER  NOT NULL,
    absorbe_id     UNIQUEIDENTIFIER  NOT NULL,
    origine        VARCHAR(120)      NOT NULL,
    appliquee_le   DATETIMEOFFSET(6) NOT NULL,
    defaite_par    VARCHAR(200),
    defaite_le     DATETIMEOFFSET(6),
    motif_defusion VARCHAR(500),
    CONSTRAINT fusion_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT fusion_survivant_fk FOREIGN KEY (locataire_id, survivant_id) REFERENCES patient.patient (locataire_id, id),
    CONSTRAINT fusion_absorbe_fk FOREIGN KEY (locataire_id, absorbe_id) REFERENCES patient.patient (locataire_id, id),
    CONSTRAINT fusion_dossiers_distincts_ck CHECK (survivant_id <> absorbe_id),
    CONSTRAINT fusion_defusion_complete_ck CHECK ((defaite_le IS NULL AND defaite_par IS NULL AND motif_defusion IS NULL)
        OR (defaite_le IS NOT NULL AND defaite_par IS NOT NULL AND motif_defusion IS NOT NULL))
);
CREATE INDEX fusion_absorbe_idx ON patient.fusion (locataire_id, absorbe_id);
CREATE INDEX fusion_survivant_idx ON patient.fusion (locataire_id, survivant_id);
--rollback DROP TABLE patient.fusion;
--rollback DROP TABLE patient.identifiant_patient;
--rollback DROP TABLE patient.patient;

--changeset pci:patient:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY patient.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON patient.patient,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON patient.patient AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON patient.patient AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON patient.identifiant_patient,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON patient.identifiant_patient AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON patient.identifiant_patient AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON patient.fusion,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON patient.fusion AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON patient.fusion AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY patient.isolation;

--changeset pci:patient:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : un identifiant n'est jamais modifié ni supprimé par l'API.
GRANT SELECT, INSERT, UPDATE ON patient.patient TO ${role_application};
GRANT SELECT, INSERT ON patient.identifiant_patient TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON patient.fusion TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::patient.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::patient.isolation FROM ${role_application};
--rollback REVOKE ALL ON patient.fusion FROM ${role_application};
--rollback REVOKE ALL ON patient.identifiant_patient FROM ${role_application};
--rollback REVOKE ALL ON patient.patient FROM ${role_application};
