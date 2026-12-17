--liquibase formatted sql

--changeset pci:surveillance:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : définitions versionnées, évaluations, cas et décisions, état atteint sur PostgreSQL par pci:surveillance:001
-- à 007. Critères et libellés en JSON (NVARCHAR(MAX) contrôlé par ISJSON), critères satisfaits en XML au format des tableaux
-- Hibernate. Références logiques aux autres modules, sans clé étrangère.
CREATE SCHEMA surveillance;
--rollback DROP SCHEMA surveillance;

--changeset pci:surveillance:sqlserver-002-tables
CREATE TABLE surveillance.parametres (
    locataire_id            UNIQUEIDENTIFIER NOT NULL,
    catalogue_programmes_id UNIQUEIDENTIFIER,
    catalogue_etats_id      UNIQUEIDENTIFIER,
    catalogue_motifs_id     UNIQUEIDENTIFIER,
    regles_workflow         NVARCHAR(MAX)    CONSTRAINT parametres_regles_workflow_ck CHECK (ISJSON(regles_workflow) = 1),
    seuil_nosocomial_heures INT              CONSTRAINT parametres_seuil_ck CHECK (seuil_nosocomial_heures BETWEEN 1 AND 720),
    CONSTRAINT parametres_pk PRIMARY KEY (locataire_id)
);
CREATE TABLE surveillance.definition (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    id           UNIQUEIDENTIFIER NOT NULL,
    code         VARCHAR(40)      NOT NULL,
    libelles     NVARCHAR(MAX)    NOT NULL CONSTRAINT definition_libelles_ck CHECK (ISJSON(libelles) = 1),
    programme_id UNIQUEIDENTIFIER NOT NULL,
    est_publiee  BIT              NOT NULL,
    CONSTRAINT definition_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT definition_code_uk UNIQUE (locataire_id, code)
);
CREATE TABLE surveillance.version_definition (
    locataire_id  UNIQUEIDENTIFIER NOT NULL,
    definition_id UNIQUEIDENTIFIER NOT NULL,
    rang          INT              NOT NULL,
    numero        INT              NOT NULL CONSTRAINT version_numero_ck CHECK (numero >= 1),
    criteres      NVARCHAR(MAX)    NOT NULL CONSTRAINT version_criteres_ck CHECK (ISJSON(criteres) = 1),
    auteur        VARCHAR(255)     NOT NULL,
    effet_du      DATE,
    approbateur   VARCHAR(255),
    CONSTRAINT version_definition_pk PRIMARY KEY (locataire_id, definition_id, rang),
    CONSTRAINT version_definition_fk FOREIGN KEY (locataire_id, definition_id) REFERENCES surveillance.definition (locataire_id, id),
    CONSTRAINT version_publication_ck CHECK ((effet_du IS NULL AND approbateur IS NULL) OR (effet_du IS NOT NULL AND approbateur IS NOT NULL)),
    CONSTRAINT version_approbateur_ck CHECK (approbateur IS NULL OR approbateur <> auteur)
);
CREATE TABLE surveillance.evaluation (
    locataire_id        UNIQUEIDENTIFIER  NOT NULL,
    id                  UNIQUEIDENTIFIER  NOT NULL,
    definition_id       UNIQUEIDENTIFIER  NOT NULL,
    numero_version      INT               NOT NULL,
    resultat_id         UNIQUEIDENTIFIER  NOT NULL,
    est_satisfaite      BIT               NOT NULL,
    criteres_satisfaits XML               NOT NULL,
    evalue_le           DATETIMEOFFSET(6) NOT NULL,
    CONSTRAINT evaluation_pk PRIMARY KEY (locataire_id, id)
);
CREATE INDEX evaluation_resultat_ix ON surveillance.evaluation (locataire_id, resultat_id);
-- Un cas est détecté (définition, version et résultat), déclaré ou repris (auteur, sans définition) ; état vide : état initial du
-- workflow en vigueur ; version pour le verrou optimiste.
CREATE TABLE surveillance.cas (
    locataire_id    UNIQUEIDENTIFIER  NOT NULL,
    id              UNIQUEIDENTIFIER  NOT NULL,
    patient_id      UNIQUEIDENTIFIER  NOT NULL,
    installation_id UNIQUEIDENTIFIER,
    definition_id   UNIQUEIDENTIFIER,
    numero_version  INT,
    resultat_id     UNIQUEIDENTIFIER,
    signale_le      DATETIMEOFFSET(6) NOT NULL,
    programme_id    UNIQUEIDENTIFIER  NOT NULL,
    debut           DATE              NOT NULL,
    declare_par     VARCHAR(255),
    etat_id         UNIQUEIDENTIFIER,
    version         INT               NOT NULL CONSTRAINT cas_version_df DEFAULT 0 CONSTRAINT cas_version_ck CHECK (version >= 0),
    acquisition     VARCHAR(20)       NOT NULL CONSTRAINT cas_acquisition_df DEFAULT 'INDETERMINEE'
        CONSTRAINT cas_acquisition_ck CHECK (acquisition IN ('NOSOCOMIALE', 'COMMUNAUTAIRE', 'INDETERMINEE')),
    sejour_id       UNIQUEIDENTIFIER,
    repris_de       VARCHAR(30),
    CONSTRAINT cas_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT cas_definition_fk FOREIGN KEY (locataire_id, definition_id) REFERENCES surveillance.definition (locataire_id, id),
    CONSTRAINT cas_origine_ck CHECK (
        (declare_par IS NULL AND repris_de IS NULL AND definition_id IS NOT NULL AND numero_version IS NOT NULL AND resultat_id IS NOT NULL)
        OR (declare_par IS NOT NULL AND definition_id IS NULL AND numero_version IS NULL AND resultat_id IS NULL))
);
-- Unicité d'une détection par définition et résultat. Index filtré : SQL Server tient deux NULL pour égaux dans une contrainte
-- UNIQUE, ce qui refuserait le deuxième cas déclaré d'un tenant ; PostgreSQL les tient pour distincts.
CREATE UNIQUE INDEX cas_resultat_uk ON surveillance.cas (locataire_id, definition_id, resultat_id)
    WHERE definition_id IS NOT NULL AND resultat_id IS NOT NULL;
CREATE INDEX cas_signalement_ix ON surveillance.cas (locataire_id, signale_le DESC);
CREATE INDEX cas_patient_ix ON surveillance.cas (locataire_id, patient_id);
CREATE INDEX cas_programme_debut_ix ON surveillance.cas (locataire_id, programme_id, debut DESC);
CREATE INDEX cas_acquisition_ix ON surveillance.cas (locataire_id, acquisition, signale_le DESC);
CREATE TABLE surveillance.decision_cas (
    locataire_id   UNIQUEIDENTIFIER  NOT NULL,
    id             UNIQUEIDENTIFIER  NOT NULL,
    cas_id         UNIQUEIDENTIFIER  NOT NULL,
    etat_depart    UNIQUEIDENTIFIER  NOT NULL,
    etat_arrivee   UNIQUEIDENTIFIER  NOT NULL,
    motif_id       UNIQUEIDENTIFIER  NOT NULL,
    auteur         VARCHAR(255)      NOT NULL,
    decide_le      DATETIMEOFFSET(6) NOT NULL,
    definition_id  UNIQUEIDENTIFIER,
    numero_version INT,
    CONSTRAINT decision_cas_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT decision_cas_fk FOREIGN KEY (locataire_id, cas_id) REFERENCES surveillance.cas (locataire_id, id),
    CONSTRAINT decision_cas_transition_ck CHECK (etat_depart <> etat_arrivee)
);
CREATE INDEX decision_cas_ix ON surveillance.decision_cas (locataire_id, cas_id, decide_le);
--rollback DROP TABLE surveillance.decision_cas;
--rollback DROP TABLE surveillance.cas;
--rollback DROP TABLE surveillance.evaluation;
--rollback DROP TABLE surveillance.version_definition;
--rollback DROP TABLE surveillance.definition;
--rollback DROP TABLE surveillance.parametres;

--changeset pci:surveillance:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY surveillance.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.parametres,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.parametres AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.parametres AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.definition,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.definition AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.definition AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.version_definition,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.version_definition AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.version_definition AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.evaluation,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.evaluation AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.evaluation AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.cas,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.cas AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.cas AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.decision_cas,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.decision_cas AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.decision_cas AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY surveillance.isolation;

--changeset pci:surveillance:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : les versions sont une collection ordonnée que Hibernate réécrit ; un cas se corrige et se
-- décide ; évaluations et décisions sont en ajout seul (EF-018).
GRANT SELECT, INSERT, UPDATE ON surveillance.parametres TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON surveillance.definition TO ${role_application};
GRANT SELECT, INSERT, UPDATE, DELETE ON surveillance.version_definition TO ${role_application};
GRANT SELECT, INSERT ON surveillance.evaluation TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON surveillance.cas TO ${role_application};
GRANT SELECT, INSERT ON surveillance.decision_cas TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::surveillance.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::surveillance.isolation FROM ${role_application};
--rollback REVOKE ALL ON surveillance.decision_cas FROM ${role_application};
--rollback REVOKE ALL ON surveillance.cas FROM ${role_application};
--rollback REVOKE ALL ON surveillance.evaluation FROM ${role_application};
--rollback REVOKE ALL ON surveillance.version_definition FROM ${role_application};
--rollback REVOKE ALL ON surveillance.definition FROM ${role_application};
--rollback REVOKE ALL ON surveillance.parametres FROM ${role_application};

--changeset pci:surveillance:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE surveillance.cas ADD version_ligne BIGINT NOT NULL CONSTRAINT df_cas_version_ligne DEFAULT 0;
ALTER TABLE surveillance.decision_cas ADD version_ligne BIGINT NOT NULL CONSTRAINT df_decision_cas_version_ligne DEFAULT 0;
ALTER TABLE surveillance.definition ADD version_ligne BIGINT NOT NULL CONSTRAINT df_definition_version_ligne DEFAULT 0;
ALTER TABLE surveillance.evaluation ADD version_ligne BIGINT NOT NULL CONSTRAINT df_evaluation_version_ligne DEFAULT 0;
ALTER TABLE surveillance.parametres ADD version_ligne BIGINT NOT NULL CONSTRAINT df_parametres_version_ligne DEFAULT 0;
--rollback ALTER TABLE surveillance.parametres DROP CONSTRAINT df_parametres_version_ligne; ALTER TABLE surveillance.parametres DROP COLUMN version_ligne;
--rollback ALTER TABLE surveillance.evaluation DROP CONSTRAINT df_evaluation_version_ligne; ALTER TABLE surveillance.evaluation DROP COLUMN version_ligne;
--rollback ALTER TABLE surveillance.definition DROP CONSTRAINT df_definition_version_ligne; ALTER TABLE surveillance.definition DROP COLUMN version_ligne;
--rollback ALTER TABLE surveillance.decision_cas DROP CONSTRAINT df_decision_cas_version_ligne; ALTER TABLE surveillance.decision_cas DROP COLUMN version_ligne;
--rollback ALTER TABLE surveillance.cas DROP CONSTRAINT df_cas_version_ligne; ALTER TABLE surveillance.cas DROP COLUMN version_ligne;
