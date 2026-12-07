--liquibase formatted sql

--changeset pci:alerte:003-origine-reprise
-- ST-54 : notes complémentaires et prélèvement d'origine d'une donnée reprise du système maison (D-99) ; vides pour une saisie.
ALTER TABLE alerte.portage ADD COLUMN origine_notes VARCHAR(4000);
ALTER TABLE alerte.portage ADD COLUMN origine_prelevement_le DATE;
ALTER TABLE alerte.portage ADD COLUMN origine_resultat VARCHAR(100);
--rollback ALTER TABLE alerte.portage DROP COLUMN origine_resultat;
--rollback ALTER TABLE alerte.portage DROP COLUMN origine_prelevement_le;
--rollback ALTER TABLE alerte.portage DROP COLUMN origine_notes;
