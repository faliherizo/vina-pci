--liquibase formatted sql

--changeset pci:referentiel:demo-st34-dispositions-deces context:demo
-- ST-34 : catalogue FICTIF des dispositions de sortie qui désignent un décès, correspondance du code CLINIBASE « 20 » (PV1-36, table
-- HL7 0112 « Expired »), désigné pour le tenant fictif (rôle mortalite.disposition-deces) : une sortie « 20 » enregistre le décès.
-- Aucune valeur figée dans le code.
SELECT set_config('app.locataire_id', '0f3c2b1a-0000-4000-8000-00000000d3a0', true);
INSERT INTO referentiel.catalogue (locataire_id, id, code, libelles)
VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0', '7c3f1e8d-0000-4000-8000-0000000034d0', 'disposition-deces',
        '{"fr-CA": "Dispositions de sortie : décès", "en-CA": "Discharge dispositions: death"}');
INSERT INTO referentiel.valeur_catalogue (locataire_id, id, catalogue_id, code, libelles, ordre, effet_du)
VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0', '7c3f1e8d-0000-4000-8000-0000000034d1', '7c3f1e8d-0000-4000-8000-0000000034d0',
        'DECEDE', '{"fr-CA": "Décédé", "en-CA": "Deceased"}', 1, DATE '2020-01-01');
INSERT INTO referentiel.correspondance_code (locataire_id, id, catalogue_id, systeme_source, code_source, valeur_catalogue_id, effet_du)
VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0', '7c3f1e8d-0000-4000-8000-0000000034d2', '7c3f1e8d-0000-4000-8000-0000000034d0',
        'CLINIBASE', '20', '7c3f1e8d-0000-4000-8000-0000000034d1', DATE '2020-01-01');
INSERT INTO referentiel.designation_catalogue (locataire_id, role, catalogue_id)
VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0', 'mortalite.disposition-deces', '7c3f1e8d-0000-4000-8000-0000000034d0');
--rollback DELETE FROM referentiel.designation_catalogue WHERE role = 'mortalite.disposition-deces';
--rollback DELETE FROM referentiel.correspondance_code WHERE catalogue_id = '7c3f1e8d-0000-4000-8000-0000000034d0';
--rollback DELETE FROM referentiel.valeur_catalogue WHERE catalogue_id = '7c3f1e8d-0000-4000-8000-0000000034d0';
--rollback DELETE FROM referentiel.catalogue WHERE id = '7c3f1e8d-0000-4000-8000-0000000034d0';
