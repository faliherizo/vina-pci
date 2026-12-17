--liquibase formatted sql

--changeset pci:configuration:version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE configuration.formulaire ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE configuration.tableau_de_bord ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
--rollback ALTER TABLE configuration.tableau_de_bord DROP COLUMN version_ligne;
--rollback ALTER TABLE configuration.formulaire DROP COLUMN version_ligne;
