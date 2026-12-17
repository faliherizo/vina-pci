--liquibase formatted sql

--changeset pci:integration:version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE integration.connecteur ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE integration.lot_migration ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE integration.message ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
--rollback ALTER TABLE integration.message DROP COLUMN version_ligne;
--rollback ALTER TABLE integration.lot_migration DROP COLUMN version_ligne;
--rollback ALTER TABLE integration.connecteur DROP COLUMN version_ligne;
