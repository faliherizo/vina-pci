--liquibase formatted sql

--changeset pci:mortalite:002-provenance
-- ST-34 (addenda 03, C-66, ADR 0044) : décès reçu de l'ADT (PID-29, PID-30, PV1-36, PDA-1). La cause devient facultative (un décès
-- reçu sans PDA est à compléter) ; la provenance de la date et de la cause, la date saisie remplacée par l'ADT et la dernière
-- modification sont tracées. Les décès existants ont été saisis (ST-22).
ALTER TABLE mortalite.deces ALTER COLUMN cause DROP NOT NULL;
ALTER TABLE mortalite.deces ADD origine_date VARCHAR(20) DEFAULT 'SAISIE' NOT NULL;
ALTER TABLE mortalite.deces ADD origine_cause VARCHAR(20);
ALTER TABLE mortalite.deces ADD date_saisie_remplacee DATE;
ALTER TABLE mortalite.deces ADD modifie_par VARCHAR(255);
ALTER TABLE mortalite.deces ADD modifie_le TIMESTAMPTZ;
UPDATE mortalite.deces SET origine_cause = 'SAISIE' WHERE cause IS NOT NULL;
ALTER TABLE mortalite.deces ADD CONSTRAINT deces_origine_date_ck CHECK (origine_date IN ('SAISIE', 'INTERFACE'));
ALTER TABLE mortalite.deces ADD CONSTRAINT deces_origine_cause_ck
    CHECK ((cause IS NULL AND origine_cause IS NULL) OR (cause IS NOT NULL AND origine_cause IN ('SAISIE', 'INTERFACE')));
ALTER TABLE mortalite.deces ADD CONSTRAINT deces_modification_ck CHECK ((modifie_par IS NULL) = (modifie_le IS NULL));
--rollback ALTER TABLE mortalite.deces DROP CONSTRAINT deces_modification_ck;
--rollback ALTER TABLE mortalite.deces DROP CONSTRAINT deces_origine_cause_ck;
--rollback ALTER TABLE mortalite.deces DROP CONSTRAINT deces_origine_date_ck;
--rollback ALTER TABLE mortalite.deces DROP COLUMN modifie_le;
--rollback ALTER TABLE mortalite.deces DROP COLUMN modifie_par;
--rollback ALTER TABLE mortalite.deces DROP COLUMN date_saisie_remplacee;
--rollback ALTER TABLE mortalite.deces DROP COLUMN origine_cause;
--rollback ALTER TABLE mortalite.deces DROP COLUMN origine_date;
--rollback ALTER TABLE mortalite.deces ALTER COLUMN cause SET NOT NULL;
