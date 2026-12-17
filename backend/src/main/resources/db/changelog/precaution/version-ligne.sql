--liquibase formatted sql

--changeset pci:precaution:version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE precaution.origine_reprise ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE precaution.parametres ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE precaution.precaution ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
--rollback ALTER TABLE precaution.precaution DROP COLUMN version_ligne;
--rollback ALTER TABLE precaution.parametres DROP COLUMN version_ligne;
--rollback ALTER TABLE precaution.origine_reprise DROP COLUMN version_ligne;
