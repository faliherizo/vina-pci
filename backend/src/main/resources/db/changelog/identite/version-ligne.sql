--liquibase formatted sql

--changeset pci:identite:version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE identite.attribution ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE identite.identite_externe ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE identite.invitation ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE identite.parametres_session ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE identite.role ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
ALTER TABLE identite.utilisateur ADD COLUMN version_ligne BIGINT NOT NULL DEFAULT 0;
-- Le rôle applicatif ne modifie que le nom d'un rôle (droit par colonne) : il doit aussi avancer sa version.
GRANT UPDATE (version_ligne) ON identite.role TO ${role_application};
--rollback REVOKE UPDATE (version_ligne) ON identite.role FROM ${role_application};
--rollback ALTER TABLE identite.utilisateur DROP COLUMN version_ligne;
--rollback ALTER TABLE identite.role DROP COLUMN version_ligne;
--rollback ALTER TABLE identite.parametres_session DROP COLUMN version_ligne;
--rollback ALTER TABLE identite.invitation DROP COLUMN version_ligne;
--rollback ALTER TABLE identite.identite_externe DROP COLUMN version_ligne;
--rollback ALTER TABLE identite.attribution DROP COLUMN version_ligne;
