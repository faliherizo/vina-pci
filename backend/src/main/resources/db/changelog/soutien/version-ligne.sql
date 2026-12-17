--liquibase formatted sql

--changeset pci:soutien:version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE soutien.billet ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE soutien.capture_billet ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE soutien.consultation_capture ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE soutien.message_billet ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
--rollback ALTER TABLE soutien.message_billet DROP COLUMN version_ligne;
--rollback ALTER TABLE soutien.consultation_capture DROP COLUMN version_ligne;
--rollback ALTER TABLE soutien.capture_billet DROP COLUMN version_ligne;
--rollback ALTER TABLE soutien.billet DROP COLUMN version_ligne;
