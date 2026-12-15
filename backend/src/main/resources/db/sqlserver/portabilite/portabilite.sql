--liquibase formatted sql

--changeset pci:portabilite:sqlserver-001-schema splitStatements:false
-- ST-70 d (ADR 0067) : registre des exports complets (MT-09 a, ADR 0016), consignés avant la divulgation, en ajout seul ; état
-- atteint sur PostgreSQL par pci:portabilite:001.
CREATE SCHEMA portabilite;
--rollback DROP SCHEMA portabilite;

--changeset pci:portabilite:sqlserver-002-tables
CREATE TABLE portabilite.export (
    locataire_id UNIQUEIDENTIFIER  NOT NULL,
    id           UNIQUEIDENTIFIER  NOT NULL,
    acteur       VARCHAR(255)      NOT NULL,
    motif        VARCHAR(500)      NOT NULL,
    demandee_le  DATETIMEOFFSET(6) NOT NULL,
    CONSTRAINT export_pk PRIMARY KEY (locataire_id, id)
);
CREATE INDEX export_recents_ix ON portabilite.export (locataire_id, demandee_le DESC);
--rollback DROP TABLE portabilite.export;

--changeset pci:portabilite:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY portabilite.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON portabilite.export,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON portabilite.export AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON portabilite.export AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY portabilite.isolation;

--changeset pci:portabilite:sqlserver-004-droits
-- Mêmes droits que sur PostgreSQL : une demande d'export ne se modifie ni ne se supprime.
GRANT SELECT, INSERT ON portabilite.export TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::portabilite.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::portabilite.isolation FROM ${role_application};
--rollback REVOKE ALL ON portabilite.export FROM ${role_application};
