--liquibase formatted sql

--changeset pci:laboratoire:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : paramètres du laboratoire du tenant et résultats reçus avec leurs versions, état atteint sur PostgreSQL par
-- pci:laboratoire:001 et 002. Aucun contenu de message n'est conservé (ENF-021). Tableaux au format XML des tableaux Hibernate
-- (<Collection><e>…</e></Collection>) ; le plafond de 20 codes d'observation, contrôlé par CHECK sur PostgreSQL, repose ici sur
-- l'objet valeur CodesObservation : SQL Server refuse les méthodes du type XML dans une contrainte CHECK.
CREATE SCHEMA laboratoire;
--rollback DROP SCHEMA laboratoire;

--changeset pci:laboratoire:sqlserver-002-tables
CREATE TABLE laboratoire.parametres (
    locataire_id            UNIQUEIDENTIFIER NOT NULL,
    catalogue_specimens_id  UNIQUEIDENTIFIER,
    catalogue_organismes_id UNIQUEIDENTIFIER,
    codes_observation       XML              NOT NULL CONSTRAINT parametres_codes_observation_df DEFAULT '<Collection/>',
    CONSTRAINT parametres_pk PRIMARY KEY (locataire_id)
);
CREATE TABLE laboratoire.resultat (
    locataire_id       UNIQUEIDENTIFIER  NOT NULL,
    id                 UNIQUEIDENTIFIER  NOT NULL,
    patient_id         UNIQUEIDENTIFIER  NOT NULL,
    systeme_source     VARCHAR(30)       NOT NULL,
    identifiant_source VARCHAR(50)       NOT NULL,
    recu_le            DATETIMEOFFSET(6) NOT NULL,
    CONSTRAINT resultat_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT resultat_origine_uk UNIQUE (locataire_id, systeme_source, identifiant_source)
);
CREATE INDEX resultat_patient_ix ON laboratoire.resultat (locataire_id, patient_id, recu_le DESC);
CREATE TABLE laboratoire.version_resultat (
    locataire_id     UNIQUEIDENTIFIER  NOT NULL,
    resultat_id      UNIQUEIDENTIFIER  NOT NULL,
    rang             INT               NOT NULL CONSTRAINT version_rang_ck CHECK (rang BETWEEN 0 AND 49),
    statut           VARCHAR(20)       NOT NULL CONSTRAINT version_statut_ck CHECK (statut IN ('PRELIMINAIRE', 'FINAL', 'CORRIGE')),
    sejour_id        UNIQUEIDENTIFIER,
    type_specimen_id UNIQUEIDENTIFIER  NOT NULL,
    organismes       XML               NOT NULL,
    preleve_le       DATETIME2(6)      NOT NULL,
    recu_le          DATETIMEOFFSET(6) NOT NULL,
    CONSTRAINT version_resultat_pk PRIMARY KEY (locataire_id, resultat_id, rang),
    CONSTRAINT version_resultat_fk FOREIGN KEY (locataire_id, resultat_id) REFERENCES laboratoire.resultat (locataire_id, id)
);
--rollback DROP TABLE laboratoire.version_resultat;
--rollback DROP TABLE laboratoire.resultat;
--rollback DROP TABLE laboratoire.parametres;

--changeset pci:laboratoire:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY laboratoire.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON laboratoire.parametres,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON laboratoire.parametres AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON laboratoire.parametres AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON laboratoire.resultat,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON laboratoire.resultat AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON laboratoire.resultat AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON laboratoire.version_resultat,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON laboratoire.version_resultat AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON laboratoire.version_resultat AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY laboratoire.isolation;

--changeset pci:laboratoire:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : les versions s'ajoutent ou se réécrivent par Hibernate (collection ordonnée), jamais de
-- suppression d'un résultat.
GRANT SELECT, INSERT, UPDATE ON laboratoire.parametres TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON laboratoire.resultat TO ${role_application};
GRANT SELECT, INSERT, UPDATE, DELETE ON laboratoire.version_resultat TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::laboratoire.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::laboratoire.isolation FROM ${role_application};
--rollback REVOKE ALL ON laboratoire.version_resultat FROM ${role_application};
--rollback REVOKE ALL ON laboratoire.resultat FROM ${role_application};
--rollback REVOKE ALL ON laboratoire.parametres FROM ${role_application};

--changeset pci:laboratoire:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE laboratoire.parametres ADD version_ligne BIGINT NOT NULL CONSTRAINT df_parametres_version_ligne DEFAULT 0;
ALTER TABLE laboratoire.resultat ADD version_ligne BIGINT NOT NULL CONSTRAINT df_resultat_version_ligne DEFAULT 0;
--rollback ALTER TABLE laboratoire.resultat DROP CONSTRAINT df_resultat_version_ligne; ALTER TABLE laboratoire.resultat DROP COLUMN version_ligne;
--rollback ALTER TABLE laboratoire.parametres DROP CONSTRAINT df_parametres_version_ligne; ALTER TABLE laboratoire.parametres DROP COLUMN version_ligne;
