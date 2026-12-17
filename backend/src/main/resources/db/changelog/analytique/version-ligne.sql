--liquibase formatted sql

--changeset pci:analytique:version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE analytique.exercice_financier ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE analytique.indicateur ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE analytique.parametre_ventilation ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
--rollback ALTER TABLE analytique.parametre_ventilation DROP COLUMN version_ligne;
--rollback ALTER TABLE analytique.indicateur DROP COLUMN version_ligne;
--rollback ALTER TABLE analytique.exercice_financier DROP COLUMN version_ligne;
