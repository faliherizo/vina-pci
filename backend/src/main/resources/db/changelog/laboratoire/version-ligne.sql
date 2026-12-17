--liquibase formatted sql

--changeset pci:laboratoire:version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE laboratoire.parametres ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE laboratoire.resultat ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
--rollback ALTER TABLE laboratoire.resultat DROP COLUMN version_ligne;
--rollback ALTER TABLE laboratoire.parametres DROP COLUMN version_ligne;
