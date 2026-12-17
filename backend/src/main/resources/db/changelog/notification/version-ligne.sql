--liquibase formatted sql

--changeset pci:notification:version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE notification.destinataires ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE notification.parametres ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
--rollback ALTER TABLE notification.parametres DROP COLUMN version_ligne;
--rollback ALTER TABLE notification.destinataires DROP COLUMN version_ligne;
