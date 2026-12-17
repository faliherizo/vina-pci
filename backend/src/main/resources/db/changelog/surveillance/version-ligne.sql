--liquibase formatted sql

--changeset pci:surveillance:version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE surveillance.cas ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE surveillance.decision_cas ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE surveillance.definition ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE surveillance.evaluation ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE surveillance.parametres ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
--rollback ALTER TABLE surveillance.parametres DROP COLUMN version_ligne;
--rollback ALTER TABLE surveillance.evaluation DROP COLUMN version_ligne;
--rollback ALTER TABLE surveillance.definition DROP COLUMN version_ligne;
--rollback ALTER TABLE surveillance.decision_cas DROP COLUMN version_ligne;
--rollback ALTER TABLE surveillance.cas DROP COLUMN version_ligne;
