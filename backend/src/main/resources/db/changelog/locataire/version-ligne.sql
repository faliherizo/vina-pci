--liquibase formatted sql

--changeset pci:locataire:version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE plateforme.avis_arret ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE locataire.locataire ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE plateforme.offre ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE plateforme.prefacture ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE plateforme.taxe ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
--rollback ALTER TABLE plateforme.taxe DROP COLUMN version_ligne;
--rollback ALTER TABLE plateforme.prefacture DROP COLUMN version_ligne;
--rollback ALTER TABLE plateforme.offre DROP COLUMN version_ligne;
--rollback ALTER TABLE locataire.locataire DROP COLUMN version_ligne;
--rollback ALTER TABLE plateforme.avis_arret DROP COLUMN version_ligne;
