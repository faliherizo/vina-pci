--liquibase formatted sql

--changeset pci:referentiel:demo-006-admissions-programmees context:demo
-- ST-33 : catalogue FICTIF des types d'admission programmée, correspondance du code CLINIBASE « E » (PV1-4, élective), désigné pour le
-- tenant fictif (rôle parcours.admission-programmee) : une réadmission élective n'est pas comptée. Aucune valeur figée dans le code.
SELECT set_config('app.locataire_id', '0f3c2b1a-0000-4000-8000-00000000d3a0', true);
INSERT INTO referentiel.catalogue (locataire_id, id, code, libelles)
VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0', '7c3f1e8d-0000-4000-8000-0000000006c0', 'admission-programmee',
        '{"fr-CA": "Types d''admission programmée", "en-CA": "Scheduled admission types"}');
INSERT INTO referentiel.valeur_catalogue (locataire_id, id, catalogue_id, code, libelles, ordre, effet_du)
VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0', '7c3f1e8d-0000-4000-8000-0000000006c1', '7c3f1e8d-0000-4000-8000-0000000006c0',
        'ELECTIVE', '{"fr-CA": "Élective", "en-CA": "Elective"}', 1, DATE '2020-01-01');
INSERT INTO referentiel.correspondance_code (locataire_id, id, catalogue_id, systeme_source, code_source, valeur_catalogue_id, effet_du)
VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0', '7c3f1e8d-0000-4000-8000-0000000006c2', '7c3f1e8d-0000-4000-8000-0000000006c0',
        'CLINIBASE', 'E', '7c3f1e8d-0000-4000-8000-0000000006c1', DATE '2020-01-01');
INSERT INTO referentiel.designation_catalogue (locataire_id, role, catalogue_id)
VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0', 'parcours.admission-programmee', '7c3f1e8d-0000-4000-8000-0000000006c0');
--rollback DELETE FROM referentiel.designation_catalogue WHERE role = 'parcours.admission-programmee';
--rollback DELETE FROM referentiel.correspondance_code WHERE catalogue_id = '7c3f1e8d-0000-4000-8000-0000000006c0';
--rollback DELETE FROM referentiel.valeur_catalogue WHERE catalogue_id = '7c3f1e8d-0000-4000-8000-0000000006c0';
--rollback DELETE FROM referentiel.catalogue WHERE id = '7c3f1e8d-0000-4000-8000-0000000006c0';
