--liquibase formatted sql

--changeset pci:referentiel:demo-001-types-identifiant context:demo
-- Gabarit d'amorçage de DÉMONSTRATION (profil local) pour le tenant fictif « demo ». En production, ces valeurs viennent du
-- gabarit appliqué à la création du tenant et restent modifiables par son administrateur (ADR 0005). Le NAS est inactif.
SELECT set_config('app.locataire_id', '0f3c2b1a-0000-4000-8000-00000000d3a0', true);
INSERT INTO referentiel.type_identifiant (locataire_id, id, code, libelles, portee, algorithme_validation,
                                         parametre_validation, sensibilite, caracteres_visibles, est_unique,
                                         exige_motif_demasquage, est_actif, justification_activation)
VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0', '6a1d0c51-0000-4000-8000-0000000000a1', 'NAM',
        '{"fr-CA": "Numéro d''assurance maladie", "en-CA": "Health insurance number"}', 'LOCATAIRE', 'MOTIF',
        '[A-Z]{4}[0-9]{8}', 'MODEREE', 3, true, false, true, NULL),
       ('0f3c2b1a-0000-4000-8000-00000000d3a0', '6a1d0c51-0000-4000-8000-0000000000a2', 'DOSSIER',
        '{"fr-CA": "Numéro de dossier de l''installation", "en-CA": "Facility record number"}', 'INSTALLATION', 'AUCUNE',
        NULL, 'MODEREE', 3, true, false, true, NULL),
       ('0f3c2b1a-0000-4000-8000-00000000d3a0', '6a1d0c51-0000-4000-8000-0000000000a3', 'NAS',
        '{"fr-CA": "Numéro d''assurance sociale", "en-CA": "Social insurance number"}', 'LOCATAIRE', 'LUHN',
        NULL, 'ELEVEE', 3, true, true, false, NULL);
--rollback DELETE FROM referentiel.type_identifiant WHERE locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0';

--changeset pci:referentiel:demo-002-catalogues context:demo
-- Catalogues de DÉMONSTRATION (profil local) : exemples génériques, modifiables par l'administrateur du tenant fictif. En
-- production, ils viennent du gabarit d'amorçage du tenant (MT-01) ; aucune liste n'est figée dans le code (ADR 0005).
SELECT set_config('app.locataire_id', '0f3c2b1a-0000-4000-8000-00000000d3a0', true);
INSERT INTO referentiel.catalogue (locataire_id, id, code, libelles)
VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0', '7c3f1e8d-0000-4000-8000-0000000000c1', 'type-installation',
        '{"fr-CA": "Types d''installation", "en-CA": "Facility types"}'),
       ('0f3c2b1a-0000-4000-8000-00000000d3a0', '7c3f1e8d-0000-4000-8000-0000000000c2', 'pathogene',
        '{"fr-CA": "Pathogènes", "en-CA": "Pathogens"}'),
       ('0f3c2b1a-0000-4000-8000-00000000d3a0', '7c3f1e8d-0000-4000-8000-0000000000c3', 'type-precaution',
        '{"fr-CA": "Types de précaution", "en-CA": "Precaution types"}');
INSERT INTO referentiel.valeur_catalogue (locataire_id, id, catalogue_id, code, libelles, ordre, effet_du)
SELECT '0f3c2b1a-0000-4000-8000-00000000d3a0'::uuid, v.id::uuid, v.catalogue::uuid, v.code, v.libelles::jsonb, v.ordre,
       DATE '2020-01-01'
FROM (VALUES ('7c3f1e8d-0000-4000-8000-000000000d01', '7c3f1e8d-0000-4000-8000-0000000000c1', 'CH',
              '{"fr-CA": "Centre hospitalier", "en-CA": "Hospital"}', 1),
             ('7c3f1e8d-0000-4000-8000-000000000d02', '7c3f1e8d-0000-4000-8000-0000000000c1', 'CHSLD',
              '{"fr-CA": "Centre d''hébergement de soins de longue durée", "en-CA": "Long-term care centre"}', 2),
             ('7c3f1e8d-0000-4000-8000-000000000d03', '7c3f1e8d-0000-4000-8000-0000000000c1', 'MDAA',
              '{"fr-CA": "Maison des aînés et maison alternative", "en-CA": "Seniors'' and alternative home"}', 3),
             ('7c3f1e8d-0000-4000-8000-000000000d11', '7c3f1e8d-0000-4000-8000-0000000000c2', 'SARM',
              '{"fr-CA": "Staphylococcus aureus résistant à la méthicilline", "en-CA": "Methicillin-resistant Staphylococcus aureus"}', 1),
             ('7c3f1e8d-0000-4000-8000-000000000d12', '7c3f1e8d-0000-4000-8000-0000000000c2', 'ERV',
              '{"fr-CA": "Entérocoque résistant à la vancomycine", "en-CA": "Vancomycin-resistant Enterococcus"}', 2),
             ('7c3f1e8d-0000-4000-8000-000000000d13', '7c3f1e8d-0000-4000-8000-0000000000c2', 'EPC',
              '{"fr-CA": "Entérobactérie productrice de carbapénémase", "en-CA": "Carbapenemase-producing Enterobacterales"}', 3),
             ('7c3f1e8d-0000-4000-8000-000000000d14', '7c3f1e8d-0000-4000-8000-0000000000c2', 'CDIFF',
              '{"fr-CA": "Clostridioides difficile", "en-CA": "Clostridioides difficile"}', 4),
             ('7c3f1e8d-0000-4000-8000-000000000d21', '7c3f1e8d-0000-4000-8000-0000000000c3', 'CONTACT',
              '{"fr-CA": "Précautions contact", "en-CA": "Contact precautions"}', 1),
             ('7c3f1e8d-0000-4000-8000-000000000d22', '7c3f1e8d-0000-4000-8000-0000000000c3', 'GOUTTELETTES',
              '{"fr-CA": "Précautions gouttelettes", "en-CA": "Droplet precautions"}', 2),
             ('7c3f1e8d-0000-4000-8000-000000000d23', '7c3f1e8d-0000-4000-8000-0000000000c3', 'AERIENNES',
              '{"fr-CA": "Précautions aériennes", "en-CA": "Airborne precautions"}', 3))
     AS v(id, catalogue, code, libelles, ordre);
INSERT INTO referentiel.correspondance_code (locataire_id, id, catalogue_id, systeme_source, code_source, valeur_catalogue_id,
                                             effet_du)
SELECT '0f3c2b1a-0000-4000-8000-00000000d3a0'::uuid, c.id::uuid, '7c3f1e8d-0000-4000-8000-0000000000c2'::uuid, 'SIL-P', c.code,
       c.valeur::uuid, DATE '2020-01-01'
FROM (VALUES ('7c3f1e8d-0000-4000-8000-000000000e01', 'MRSA', '7c3f1e8d-0000-4000-8000-000000000d11'),
             ('7c3f1e8d-0000-4000-8000-000000000e02', 'VRE', '7c3f1e8d-0000-4000-8000-000000000d12'),
             ('7c3f1e8d-0000-4000-8000-000000000e03', 'CPE', '7c3f1e8d-0000-4000-8000-000000000d13'),
             ('7c3f1e8d-0000-4000-8000-000000000e04', 'C.DIFF', '7c3f1e8d-0000-4000-8000-000000000d14')) AS c(id, code, valeur);
--rollback DELETE FROM referentiel.correspondance_code WHERE locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0';
--rollback DELETE FROM referentiel.valeur_catalogue WHERE locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0';
--rollback DELETE FROM referentiel.catalogue WHERE locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0';
