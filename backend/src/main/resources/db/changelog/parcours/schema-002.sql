--liquibase formatted sql

--changeset pci:parcours:007-type-admission
-- ST-33 (addenda 03, C-64) : type d'admission reçu (PV1-4) en code du système source, traduit à la lecture par la correspondance du
-- tenant (ADR 0027) ; une réadmission dont l'admission est programmée n'est pas comptée. Colonnes facultatives : jamais devinées.
ALTER TABLE parcours.sejour ADD type_admission_systeme VARCHAR(30);
ALTER TABLE parcours.sejour ADD type_admission_code VARCHAR(20);
--rollback ALTER TABLE parcours.sejour DROP COLUMN type_admission_code;
--rollback ALTER TABLE parcours.sejour DROP COLUMN type_admission_systeme;
