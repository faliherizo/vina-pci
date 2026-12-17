--liquibase formatted sql

--changeset pci:alerte:version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE alerte.alerte ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE alerte.parametres ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE alerte.portage ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
--rollback ALTER TABLE alerte.portage DROP COLUMN version_ligne;
--rollback ALTER TABLE alerte.parametres DROP COLUMN version_ligne;
--rollback ALTER TABLE alerte.alerte DROP COLUMN version_ligne;
