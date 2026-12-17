--liquibase formatted sql

--changeset pci:analytique:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : indicateurs du tenant, exercices financiers et tranches d'âge, état atteint sur PostgreSQL par
-- pci:analytique:001 à 007 (les bornes vivent dans borne_tranche_age, la liste texte de parametre_ventilation a disparu).
-- Formules = données (Q-01) ; numérateurs et dénominateurs sont calculés à la lecture par les ports publiés des autres modules.
CREATE SCHEMA analytique;
--rollback DROP SCHEMA analytique;

--changeset pci:analytique:sqlserver-002-tables
CREATE TABLE analytique.indicateur (
    locataire_id       UNIQUEIDENTIFIER  NOT NULL,
    id                 UNIQUEIDENTIFIER  NOT NULL,
    code               VARCHAR(40)       NOT NULL,
    libelles           NVARCHAR(MAX)     NOT NULL CONSTRAINT indicateur_libelles_ck CHECK (ISJSON(libelles) = 1),
    programme_id       UNIQUEIDENTIFIER  NOT NULL,
    etats              NVARCHAR(MAX)     NOT NULL CONSTRAINT indicateur_etats_df DEFAULT '[]'
        CONSTRAINT indicateur_etats_ck CHECK (ISJSON(etats) = 1),
    denominateur       VARCHAR(20)       NOT NULL,
    type_exposition_id UNIQUEIDENTIFIER,
    multiplicateur     INT               NOT NULL,
    version            INT               NOT NULL,
    signe_par          VARCHAR(255)      NOT NULL,
    signe_le           DATETIMEOFFSET(6) NOT NULL,
    CONSTRAINT indicateur_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT indicateur_code_uk UNIQUE (locataire_id, code),
    CONSTRAINT indicateur_denominateur_ck CHECK ((denominateur = 'PATIENTS_JOURS' AND type_exposition_id IS NULL)
        OR (denominateur = 'EXPOSITION' AND type_exposition_id IS NOT NULL)),
    CONSTRAINT indicateur_multiplicateur_ck CHECK (multiplicateur BETWEEN 1 AND 100000)
);
-- Périodes contiguës en JSON : la base vérifie un tableau JSON (ISJSON … ARRAY, SQL Server 2022) ; le nombre de périodes (1 à 53),
-- contrôlé par CHECK sur PostgreSQL, repose sur ExerciceFinancier (PERIODES_MAXIMALES) : SQL Server ne compte pas les éléments
-- d'un tableau JSON dans une contrainte CHECK.
CREATE TABLE analytique.exercice_financier (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    id           UNIQUEIDENTIFIER NOT NULL,
    nom          VARCHAR(40)      NOT NULL,
    periodes     NVARCHAR(MAX)    NOT NULL CONSTRAINT exercice_financier_periodes_ck CHECK (ISJSON(periodes, ARRAY) = 1),
    CONSTRAINT exercice_financier_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT exercice_financier_nom_uk UNIQUE (locataire_id, nom)
);
CREATE TABLE analytique.parametre_ventilation (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    CONSTRAINT parametre_ventilation_pk PRIMARY KEY (locataire_id)
);
CREATE TABLE analytique.borne_tranche_age (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    rang         INT              NOT NULL,
    borne        INT              NOT NULL,
    CONSTRAINT borne_tranche_age_pk PRIMARY KEY (locataire_id, rang),
    CONSTRAINT borne_tranche_age_borne_uk UNIQUE (locataire_id, borne),
    CONSTRAINT borne_tranche_age_parametre_fk FOREIGN KEY (locataire_id) REFERENCES analytique.parametre_ventilation (locataire_id),
    CONSTRAINT borne_tranche_age_rang_ck CHECK (rang BETWEEN 1 AND 12),
    CONSTRAINT borne_tranche_age_borne_ck CHECK (borne BETWEEN 0 AND 150)
);
--rollback DROP TABLE analytique.borne_tranche_age;
--rollback DROP TABLE analytique.parametre_ventilation;
--rollback DROP TABLE analytique.exercice_financier;
--rollback DROP TABLE analytique.indicateur;

--changeset pci:analytique:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY analytique.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON analytique.indicateur,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON analytique.indicateur AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON analytique.indicateur AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON analytique.exercice_financier,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON analytique.exercice_financier AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON analytique.exercice_financier AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON analytique.parametre_ventilation,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON analytique.parametre_ventilation AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON analytique.parametre_ventilation AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON analytique.borne_tranche_age,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON analytique.borne_tranche_age AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON analytique.borne_tranche_age AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY analytique.isolation;

--changeset pci:analytique:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : un indicateur se révise et un exercice se redéfinit (UPDATE) ; Hibernate réécrit la collection
-- ordonnée des bornes (DELETE permis sur cette seule table enfant) ; rien d'autre ne se supprime (EF-018).
GRANT SELECT, INSERT, UPDATE ON analytique.indicateur TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON analytique.exercice_financier TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON analytique.parametre_ventilation TO ${role_application};
GRANT SELECT, INSERT, UPDATE, DELETE ON analytique.borne_tranche_age TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::analytique.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::analytique.isolation FROM ${role_application};
--rollback REVOKE ALL ON analytique.borne_tranche_age FROM ${role_application};
--rollback REVOKE ALL ON analytique.parametre_ventilation FROM ${role_application};
--rollback REVOKE ALL ON analytique.exercice_financier FROM ${role_application};
--rollback REVOKE ALL ON analytique.indicateur FROM ${role_application};

--changeset pci:analytique:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE analytique.exercice_financier ADD version_ligne BIGINT NOT NULL CONSTRAINT df_exercice_financier_version_ligne DEFAULT 0;
ALTER TABLE analytique.indicateur ADD version_ligne BIGINT NOT NULL CONSTRAINT df_indicateur_version_ligne DEFAULT 0;
ALTER TABLE analytique.parametre_ventilation ADD version_ligne BIGINT NOT NULL CONSTRAINT df_parametre_ventilation_version_ligne DEFAULT 0;
--rollback ALTER TABLE analytique.parametre_ventilation DROP CONSTRAINT df_parametre_ventilation_version_ligne; ALTER TABLE analytique.parametre_ventilation DROP COLUMN version_ligne;
--rollback ALTER TABLE analytique.indicateur DROP CONSTRAINT df_indicateur_version_ligne; ALTER TABLE analytique.indicateur DROP COLUMN version_ligne;
--rollback ALTER TABLE analytique.exercice_financier DROP CONSTRAINT df_exercice_financier_version_ligne; ALTER TABLE analytique.exercice_financier DROP COLUMN version_ligne;
