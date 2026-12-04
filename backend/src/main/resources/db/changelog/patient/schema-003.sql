--liquibase formatted sql

--changeset pci:patient:006-nom-chiffre
-- ST-39 (addenda 03, réponse 63 ; ADR 0040) : le nom et le prénom deviennent illisibles pour les administrateurs de la base.
-- Valeurs chiffrées (AES-GCM, clé du tenant, liées au patient) et empreinte HMAC du nom normalisé pour la recherche exacte.
-- Les colonnes en clair deviennent facultatives : le chiffrement planifié des noms existants les vide (ChiffrementNomsPlanifie) ;
-- leur suppression suivra dans un changeset ultérieur, une fois toutes les installations migrées.
ALTER TABLE patient.patient ADD COLUMN nom_chiffre BYTEA;
ALTER TABLE patient.patient ADD COLUMN prenom_chiffre BYTEA;
ALTER TABLE patient.patient ADD COLUMN empreinte_nom BYTEA;
ALTER TABLE patient.patient ALTER COLUMN nom DROP NOT NULL;
ALTER TABLE patient.patient ALTER COLUMN prenom DROP NOT NULL;
ALTER TABLE patient.patient ALTER COLUMN nom_normalise DROP NOT NULL;
ALTER TABLE patient.patient ADD CONSTRAINT patient_nom_protege_ck
    CHECK ((nom_chiffre IS NULL) = (prenom_chiffre IS NULL) AND (nom_chiffre IS NULL) = (empreinte_nom IS NULL)
           AND (nom_chiffre IS NOT NULL OR nom IS NOT NULL));
DROP INDEX patient.patient_nom_idx;
CREATE INDEX patient_empreinte_nom_idx ON patient.patient (locataire_id, empreinte_nom, id);
CREATE INDEX patient_cree_le_idx ON patient.patient (locataire_id, cree_le, id);
--rollback DROP INDEX patient.patient_cree_le_idx; DROP INDEX patient.patient_empreinte_nom_idx; CREATE INDEX patient_nom_idx ON patient.patient (locataire_id, nom_normalise text_pattern_ops, prenom, id); ALTER TABLE patient.patient DROP CONSTRAINT patient_nom_protege_ck; ALTER TABLE patient.patient DROP COLUMN empreinte_nom; ALTER TABLE patient.patient DROP COLUMN prenom_chiffre; ALTER TABLE patient.patient DROP COLUMN nom_chiffre;
