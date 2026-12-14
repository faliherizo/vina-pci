--liquibase formatted sql

--changeset pci:referentiel:sqlserver-001-schema splitStatements:false
-- ST-70 b (ADR 0067) : types d'identifiant, catalogues, valeurs, correspondances et désignations du tenant, état atteint sur
-- PostgreSQL par pci:referentiel:001 à 008. Libellés multilingues en JSON (NVARCHAR(MAX) contrôlé par ISJSON).
CREATE SCHEMA referentiel;
--rollback DROP SCHEMA referentiel;

--changeset pci:referentiel:sqlserver-002-tables
CREATE TABLE referentiel.type_identifiant (
    locataire_id             UNIQUEIDENTIFIER  NOT NULL,
    id                       UNIQUEIDENTIFIER  NOT NULL,
    code                     VARCHAR(30)       NOT NULL,
    libelles                 NVARCHAR(MAX)     NOT NULL,
    portee                   VARCHAR(20)       NOT NULL,
    algorithme_validation    VARCHAR(30)       NOT NULL,
    parametre_validation     VARCHAR(120),
    sensibilite              VARCHAR(10)       NOT NULL,
    caracteres_visibles      SMALLINT          NOT NULL,
    est_unique               BIT               NOT NULL,
    exige_motif_demasquage   BIT               NOT NULL,
    est_actif                BIT               NOT NULL,
    justification_activation VARCHAR(500),
    cree_le                  DATETIMEOFFSET(6) NOT NULL CONSTRAINT type_identifiant_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT type_identifiant_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT type_identifiant_code_uk UNIQUE (locataire_id, code),
    CONSTRAINT type_identifiant_libelles_ck CHECK (ISJSON(libelles) = 1),
    CONSTRAINT type_identifiant_portee_ck CHECK (portee IN ('LOCATAIRE', 'INSTALLATION')),
    CONSTRAINT type_identifiant_sensibilite_ck CHECK (sensibilite IN ('FAIBLE', 'MODEREE', 'ELEVEE')),
    CONSTRAINT type_identifiant_visibles_ck CHECK (caracteres_visibles BETWEEN 0 AND 4),
    -- Principe de nécessité (EF-027) : un type de sensibilité élevée n'est actif qu'avec une justification.
    CONSTRAINT type_identifiant_justification_ck CHECK (sensibilite <> 'ELEVEE' OR est_actif = 0 OR justification_activation IS NOT NULL)
);
CREATE TABLE referentiel.catalogue (
    locataire_id UNIQUEIDENTIFIER  NOT NULL,
    id           UNIQUEIDENTIFIER  NOT NULL,
    code         VARCHAR(40)       NOT NULL,
    libelles     NVARCHAR(MAX)     NOT NULL,
    cree_le      DATETIMEOFFSET(6) NOT NULL CONSTRAINT catalogue_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT catalogue_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT catalogue_code_uk UNIQUE (locataire_id, code),
    CONSTRAINT catalogue_libelles_ck CHECK (ISJSON(libelles) = 1)
);
CREATE TABLE referentiel.valeur_catalogue (
    locataire_id  UNIQUEIDENTIFIER  NOT NULL,
    id            UNIQUEIDENTIFIER  NOT NULL,
    catalogue_id  UNIQUEIDENTIFIER  NOT NULL,
    code          VARCHAR(40)       NOT NULL,
    libelles      NVARCHAR(MAX)     NOT NULL,
    ordre         INT               NOT NULL,
    effet_du      DATE              NOT NULL,
    effet_au      DATE,
    est_suspendue BIT               NOT NULL CONSTRAINT valeur_catalogue_est_suspendue_df DEFAULT 0,
    cree_le       DATETIMEOFFSET(6) NOT NULL CONSTRAINT valeur_catalogue_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT valeur_catalogue_pk PRIMARY KEY (locataire_id, id),
    -- Clé composite : une valeur ne peut appartenir au catalogue d'un autre tenant.
    CONSTRAINT valeur_catalogue_catalogue_fk FOREIGN KEY (locataire_id, catalogue_id)
        REFERENCES referentiel.catalogue (locataire_id, id),
    CONSTRAINT valeur_catalogue_code_uk UNIQUE (locataire_id, catalogue_id, code),
    CONSTRAINT valeur_catalogue_ordre_ck CHECK (ordre BETWEEN 0 AND 9999),
    CONSTRAINT valeur_catalogue_periode_ck CHECK (effet_au IS NULL OR effet_au >= effet_du),
    CONSTRAINT valeur_catalogue_libelles_ck CHECK (ISJSON(libelles) = 1),
    -- Cible des clés composites (catalogue, valeur) des correspondances.
    CONSTRAINT valeur_catalogue_cible_uk UNIQUE (locataire_id, catalogue_id, id)
);
CREATE INDEX valeur_catalogue_liste_ix ON referentiel.valeur_catalogue (locataire_id, catalogue_id, ordre, code);
CREATE TABLE referentiel.correspondance_code (
    locataire_id        UNIQUEIDENTIFIER  NOT NULL,
    id                  UNIQUEIDENTIFIER  NOT NULL,
    catalogue_id        UNIQUEIDENTIFIER  NOT NULL,
    systeme_source      VARCHAR(30)       NOT NULL,
    code_source         VARCHAR(100)      NOT NULL,
    valeur_catalogue_id UNIQUEIDENTIFIER  NOT NULL,
    effet_du            DATE              NOT NULL,
    effet_au            DATE,
    cree_le             DATETIMEOFFSET(6) NOT NULL CONSTRAINT correspondance_code_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT correspondance_code_pk PRIMARY KEY (locataire_id, id),
    -- La cible appartient au même tenant ET au même catalogue que la correspondance.
    CONSTRAINT correspondance_code_cible_fk FOREIGN KEY (locataire_id, catalogue_id, valeur_catalogue_id)
        REFERENCES referentiel.valeur_catalogue (locataire_id, catalogue_id, id),
    CONSTRAINT correspondance_code_periode_ck CHECK (effet_au IS NULL OR effet_au >= effet_du)
);
-- Règle 5 : une seule correspondance non fermée par origine (index unique filtré, équivalent de l'index partiel de PostgreSQL).
CREATE UNIQUE INDEX correspondance_code_en_vigueur_uk ON referentiel.correspondance_code
    (locataire_id, catalogue_id, systeme_source, code_source) WHERE effet_au IS NULL;
CREATE INDEX correspondance_code_resolution_ix ON referentiel.correspondance_code
    (locataire_id, catalogue_id, systeme_source, code_source, effet_du);
CREATE TABLE referentiel.designation_catalogue (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    role         VARCHAR(70)      NOT NULL,
    catalogue_id UNIQUEIDENTIFIER NOT NULL,
    CONSTRAINT designation_catalogue_pk PRIMARY KEY (locataire_id, role),
    CONSTRAINT designation_catalogue_catalogue_fk FOREIGN KEY (locataire_id, catalogue_id)
        REFERENCES referentiel.catalogue (locataire_id, id)
);
--rollback DROP TABLE referentiel.designation_catalogue;
--rollback DROP TABLE referentiel.correspondance_code;
--rollback DROP TABLE referentiel.valeur_catalogue;
--rollback DROP TABLE referentiel.catalogue;
--rollback DROP TABLE referentiel.type_identifiant;

--changeset pci:referentiel:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY referentiel.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON referentiel.type_identifiant,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON referentiel.type_identifiant AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON referentiel.type_identifiant AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON referentiel.catalogue,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON referentiel.catalogue AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON referentiel.catalogue AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON referentiel.valeur_catalogue,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON referentiel.valeur_catalogue AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON referentiel.valeur_catalogue AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON referentiel.correspondance_code,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON referentiel.correspondance_code AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON referentiel.correspondance_code AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON referentiel.designation_catalogue,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON referentiel.designation_catalogue AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON referentiel.designation_catalogue AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY referentiel.isolation;

--changeset pci:referentiel:sqlserver-004-droits
-- Aucune suppression : une valeur se retire, une correspondance se ferme. Le code d'un catalogue ne change jamais (libellés seuls).
GRANT SELECT, INSERT, UPDATE ON referentiel.type_identifiant TO ${role_application};
GRANT SELECT, INSERT ON referentiel.catalogue TO ${role_application};
GRANT UPDATE ON referentiel.catalogue (libelles) TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON referentiel.valeur_catalogue TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON referentiel.correspondance_code TO ${role_application};
GRANT SELECT, INSERT, UPDATE, DELETE ON referentiel.designation_catalogue TO ${role_application};
--rollback REVOKE ALL ON referentiel.designation_catalogue FROM ${role_application};
--rollback REVOKE ALL ON referentiel.correspondance_code FROM ${role_application};
--rollback REVOKE ALL ON referentiel.valeur_catalogue FROM ${role_application};
--rollback REVOKE ALL ON referentiel.catalogue FROM ${role_application};
--rollback REVOKE ALL ON referentiel.type_identifiant FROM ${role_application};

--changeset pci:referentiel:sqlserver-005-attestation-isolement
-- ST-70 c (MT-09 c, règle 2) : le login applicatif lit la politique pour attester l'isolement, comme pg_policy sur PostgreSQL.
-- VIEW DEFINITION ne permet ni de la modifier ni de la désactiver (ALTER ANY SECURITY POLICY reste refusé).
GRANT VIEW DEFINITION ON OBJECT::referentiel.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::referentiel.isolation FROM ${role_application};
