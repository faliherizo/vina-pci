--liquibase formatted sql

--changeset pci:evenement:version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE evenement.alertes_complication ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE evenement.evenement ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
--rollback ALTER TABLE evenement.evenement DROP COLUMN version_ligne;
--rollback ALTER TABLE evenement.alertes_complication DROP COLUMN version_ligne;
