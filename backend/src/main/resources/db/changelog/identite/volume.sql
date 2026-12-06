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

--changeset pci:identite:volume-005-surveillance context:volume
-- ST-03 : le rôle d'administration fictif reçoit les permissions du module surveillance. L'approbation d'une définition exige
-- en plus une autre personne que son auteur (règle du domaine) : un seul sujet ne peut pas publier son propre brouillon.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id)
CROSS JOIN (VALUES ('surveillance.lire'), ('surveillance.administrer'), ('surveillance.approuver')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission IN ('surveillance.lire', 'surveillance.administrer', 'surveillance.approuver') AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id));

--changeset pci:identite:volume-006-approbateur-surveillance context:volume
-- ST-03 : une définition est publiée par une autre personne que son auteur. Utilisateur FICTIF « approbateur-surveillance »
-- (sujet des jetons SUJET=approbateur-surveillance outils/jeton-dev.sh) doté d'un rôle d'approbation, pour les essais.
INSERT INTO identite.role (locataire_id, id, code, nom)
SELECT t.id::uuid, md5(t.id || 'role-approbation-surveillance')::uuid, 'approbation-surveillance', 'Approbation des définitions (fictif)'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-approbation-surveillance')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id)
CROSS JOIN (VALUES ('surveillance.lire'), ('surveillance.approuver')) AS p(permission);
INSERT INTO identite.utilisateur (locataire_id, id, sujet, nom_affiche, est_actif)
SELECT t.id::uuid, md5(t.id || 'approbateur-surveillance')::uuid, 'approbateur-surveillance', 'Approbateur (fictif)', true
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
INSERT INTO identite.attribution (locataire_id, id, utilisateur_id, role_id)
SELECT t.id::uuid, md5(t.id || 'attribution-approbation')::uuid, md5(t.id || 'approbateur-surveillance')::uuid,
       md5(t.id || 'role-approbation-surveillance')::uuid
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
--rollback DELETE FROM identite.attribution WHERE id IN (SELECT md5(t.id || 'attribution-approbation')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id));
--rollback DELETE FROM identite.utilisateur WHERE id IN (SELECT md5(t.id || 'approbateur-surveillance')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id));
--rollback DELETE FROM identite.permission_role WHERE role_id IN (SELECT md5(t.id || 'role-approbation-surveillance')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id));
--rollback DELETE FROM identite.role WHERE id IN (SELECT md5(t.id || 'role-approbation-surveillance')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id));

--changeset pci:identite:volume-007-validation-des-cas context:volume
-- ST-02 : le rôle d'administration fictif déclare et décide les cas de surveillance (permissions distinctes de la lecture).
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id)
CROSS JOIN (VALUES ('surveillance.declarer'), ('surveillance.valider')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission IN ('surveillance.declarer', 'surveillance.valider') AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id));

--changeset pci:identite:volume-008-alertes context:volume
-- ST-05 : le rôle d'administration fictif reçoit les permissions du module alerte.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id)
CROSS JOIN (VALUES ('alerte.lire'), ('alerte.accuser'), ('alerte.gerer'), ('alerte.administrer')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission LIKE 'alerte.%' AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id));

--changeset pci:identite:volume-009-eclosions context:volume
-- ST-06 : le rôle d'administration fictif reçoit les permissions du module eclosion.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id)
CROSS JOIN (VALUES ('eclosion.lire'), ('eclosion.gerer'), ('eclosion.administrer')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission LIKE 'eclosion.%' AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id));

--changeset pci:identite:volume-010-expositions context:volume
-- ST-03 bis : le rôle d'administration fictif reçoit les permissions du module exposition.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id)
CROSS JOIN (VALUES ('exposition.lire'), ('exposition.gerer'), ('exposition.administrer')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission LIKE 'exposition.%' AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id));

--changeset pci:identite:volume-011-analytique context:volume
-- ST-08 : le rôle d'administration fictif reçoit les permissions du module analytique, export nominatif compris.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id)
CROSS JOIN (VALUES ('analytique.lire'), ('analytique.administrer'), ('analytique.exporter-nominatif')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission LIKE 'analytique.%' AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id));

--changeset pci:identite:volume-012-journal-configuration context:volume
-- MT-05 : le rôle d'administration fictif consulte, vérifie et exporte le journal de configuration.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id)
CROSS JOIN (VALUES ('audit.configuration.lire'), ('audit.configuration.exporter')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission LIKE 'audit.configuration.%' AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id));

--changeset pci:identite:volume-013-configuration context:volume
-- MT-06 a : le rôle d'administration fictif compose le tableau de bord du tenant.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'configuration.administrer'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'configuration.administrer';

--changeset pci:identite:volume-014-formulaires-evenements context:volume
-- MT-06 b : le rôle d'administration fictif publie les formulaires, consulte et saisit les événements de la fiche.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id)
CROSS JOIN (VALUES ('configuration.formulaire.publier'), ('evenement.lire'), ('evenement.saisir')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission IN ('configuration.formulaire.publier', 'evenement.lire', 'evenement.saisir');

--changeset pci:identite:volume-015-notifications context:volume
-- MT-08 a : le rôle d'administration fictif désigne les destinataires des notifications et consulte la boîte d'envoi.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'notification.administrer'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'notification.administrer';

--changeset pci:identite:volume-016-retention context:volume
-- MT-08 b : le rôle d'administration fictif fixe les durées de conservation et consulte le registre des purges.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'retention.administrer'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'retention.administrer';

--changeset pci:identite:volume-017-portabilite context:volume
-- MT-09 a : le rôle d'administration fictif demande l'export complet du tenant et consulte le registre des exports.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'portabilite.exporter'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'portabilite.exporter';

--changeset pci:identite:volume-018-preuves context:volume
-- MT-09 c : le rôle d'administration fictif consulte le journal des consultations sensibles et produit le dossier de preuves.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id)
CROSS JOIN (VALUES ('audit.consultations.lire'), ('audit.preuves.exporter')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission IN ('audit.consultations.lire', 'audit.preuves.exporter');

--changeset pci:identite:volume-019-securite context:volume
-- ST-12 a : le rôle d'administration fictif fixe les seuils de détection et gère les événements de sécurité.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'securite.evenements.gerer'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'securite.evenements.gerer';

--changeset pci:identite:volume-020-transmissions context:volume
-- ST-07 a : le rôle d'administration fictif désigne le déclencheur des transmissions et consulte leur file.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'transmission.administrer'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'transmission.administrer';

--changeset pci:identite:volume-021-ventilation-medecin context:volume
-- ST-16 b : le rôle d'administration fictif ventile les taux par médecin (tir JMeter st16).
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'analytique.ventiler-medecin'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'analytique.ventiler-medecin';

--changeset pci:identite:volume-022-archives context:volume
-- MT-08 c : le rôle d'administration fictif consulte l'archive (permission distincte, ADR 0031).
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'retention.archives.lire'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'retention.archives.lire';

--changeset pci:identite:volume-023-mortalite context:volume
-- ST-22 : le rôle d'administration fictif déclare les décès et consulte le rapport de mortalité.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id)
CROSS JOIN (VALUES ('mortalite.lire'), ('mortalite.declarer')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission LIKE 'mortalite.%';

--changeset pci:identite:volume-024-alertes-complication context:volume
-- ST-23 : le rôle d'administration fictif désigne les formulaires d'alerte de complication.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'evenement.administrer'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'evenement.administrer';

--changeset pci:identite:volume-025-cles-extraction context:volume
-- ST-45 (ADR 0049) : le rôle d'administration fictif émet ses clés d'extraction.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'extraction.utiliser'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'extraction.utiliser';

--changeset pci:identite:volume-026-reprise context:volume
-- ST-47 à ST-50 (ADR 0050) : le rôle d'administration fictif pilote la reprise du système maison, pour que les plans de mesure
-- st47 à st50 exercent les routes de reprise au lieu d'en recevoir un refus.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'integration.migrer'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-0000000001f0'), ('0f3c2b1a-0000-4000-8000-0000000001f1'), ('0f3c2b1a-0000-4000-8000-0000000001f2')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'integration.migrer';
