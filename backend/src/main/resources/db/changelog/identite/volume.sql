--liquibase formatted sql

--changeset pci:identite:volume-001-administrateur context:volume
-- Rôle d'administration complet et utilisateur « developpeur-local » (sujet des jetons de outils/jeton-dev.sh) pour les
-- tenants FICTIFS ; les permissions viennent désormais des rôles du tenant, plus du jeton (MT-07).
INSERT INTO identite.role (locataire_id, id, code, nom)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'administrateur-complet', 'Administrateur complet (fictif)'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id)
CROSS JOIN (VALUES ('patient.lire'), ('patient.creer'), ('patient.identifiant.demasquer'), ('referentiel.lire'),
                   ('referentiel.administrer'), ('organisation.lire'), ('organisation.administrer'), ('identite.lire'),
                   ('identite.administrer')) AS p(permission);
INSERT INTO identite.utilisateur (locataire_id, id, sujet, nom_affiche, est_actif)
SELECT t.id::uuid, md5(t.id || 'developpeur-local')::uuid, 'developpeur-local', 'Développeur local', true
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
INSERT INTO identite.attribution (locataire_id, id, utilisateur_id, role_id)
SELECT t.id::uuid, md5(t.id || 'attribution-administrateur')::uuid, md5(t.id || 'developpeur-local')::uuid,
       md5(t.id || 'role-administrateur')::uuid
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
--rollback DELETE FROM identite.attribution WHERE locataire_id IN (SELECT id::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id));

--changeset pci:identite:volume-002-integration context:volume
-- ST-01 : le rôle d'administration fictif reçoit les permissions des modules integration et parcours. La réception
-- (integration.recevoir) y figure pour les essais locaux ; en exploitation, elle n'est attribuée qu'au compte de service du
-- moteur d'interface du tenant.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id)
CROSS JOIN (VALUES ('integration.lire'), ('integration.administrer'), ('integration.recevoir'), ('parcours.lire')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission IN ('integration.lire', 'integration.administrer', 'integration.recevoir', 'parcours.lire') AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id));

--changeset pci:identite:volume-003-laboratoire context:volume
-- ST-01 bis : le rôle d'administration fictif reçoit les permissions du module laboratoire.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id)
CROSS JOIN (VALUES ('laboratoire.lire'), ('laboratoire.administrer')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission IN ('laboratoire.lire', 'laboratoire.administrer') AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id));

--changeset pci:identite:volume-004-precaution context:volume
-- ST-04 : le rôle d'administration fictif reçoit les permissions du module precaution.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id)
CROSS JOIN (VALUES ('precaution.lire'), ('precaution.gerer'), ('precaution.administrer')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission IN ('precaution.lire', 'precaution.gerer', 'precaution.administrer') AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id));
