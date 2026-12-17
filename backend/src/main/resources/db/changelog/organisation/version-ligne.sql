--liquibase formatted sql

--changeset pci:organisation:version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE organisation.parametre_organisation ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
--rollback ALTER TABLE organisation.parametre_organisation DROP COLUMN version_ligne;
