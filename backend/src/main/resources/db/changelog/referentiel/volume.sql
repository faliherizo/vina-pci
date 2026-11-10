--liquibase formatted sql

--changeset pci:referentiel:volume-001-types context:volume
-- Jeu « volume » (mesure de performance seulement) : tenant fictif principal et deux tenants « voisins » qui partagent les
-- tables, pour mesurer avec la RLS et des index réellement partagés. Identifiant des types = md5(tenant || code), que le jeu
-- « volume » du module patient recalcule sans lire ce module.
INSERT INTO referentiel.type_identifiant (locataire_id, id, code, libelles, portee, algorithme_validation,
                                         parametre_validation, sensibilite, caracteres_visibles, est_unique,
                                         exige_motif_demasquage, est_actif, justification_activation)
SELECT locataire::uuid, md5(locataire || code)::uuid, code, libelles::jsonb, portee, algorithme, parametre, sensibilite, 3, true,
       motif, true, NULL
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'),
             ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS l(locataire)
CROSS JOIN (VALUES ('NAM', '{"fr-CA": "Numéro d''assurance maladie"}', 'LOCATAIRE', 'MOTIF', '[A-Z]{4}[0-9]{8}', 'MODEREE', false),
                   ('DOSSIER', '{"fr-CA": "Numéro de dossier"}', 'INSTALLATION', 'AUCUNE', NULL, 'MODEREE', false))
     AS t(code, libelles, portee, algorithme, parametre, sensibilite, motif);
--rollback DELETE FROM referentiel.type_identifiant WHERE locataire_id::text LIKE '0f3c2b1a-0000-4000-8000-0000000001f%';
