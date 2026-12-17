--liquibase formatted sql

--changeset pci:exposition:version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE exposition.exposition ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE exposition.parametres ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
--rollback ALTER TABLE exposition.parametres DROP COLUMN version_ligne;
--rollback ALTER TABLE exposition.exposition DROP COLUMN version_ligne;
