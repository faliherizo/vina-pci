--liquibase formatted sql

--changeset pci:identite:demo-001-administrateur context:demo
-- Rôle d'administration complet et utilisateur « developpeur-local » (sujet des jetons de outils/jeton-dev.sh) pour les
-- tenants FICTIFS ; les permissions viennent désormais des rôles du tenant, plus du jeton (MT-07).
INSERT INTO identite.role (locataire_id, id, code, nom)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'administrateur-complet', 'Administrateur complet (fictif)'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id)
CROSS JOIN (VALUES ('patient.lire'), ('patient.creer'), ('patient.identifiant.demasquer'), ('referentiel.lire'),
                   ('referentiel.administrer'), ('organisation.lire'), ('organisation.administrer'), ('identite.lire'),
                   ('identite.administrer')) AS p(permission);
INSERT INTO identite.utilisateur (locataire_id, id, sujet, nom_affiche, est_actif)
SELECT t.id::uuid, md5(t.id || 'developpeur-local')::uuid, 'developpeur-local', 'Développeur local', true
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
INSERT INTO identite.attribution (locataire_id, id, utilisateur_id, role_id)
SELECT t.id::uuid, md5(t.id || 'attribution-administrateur')::uuid, md5(t.id || 'developpeur-local')::uuid,
       md5(t.id || 'role-administrateur')::uuid
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.attribution WHERE locataire_id IN (SELECT id::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id));

--changeset pci:identite:demo-002-integration context:demo
-- ST-01 : le rôle d'administration fictif reçoit les permissions des modules integration et parcours. La réception
-- (integration.recevoir) y figure pour les essais locaux ; en exploitation, elle n'est attribuée qu'au compte de service du
-- moteur d'interface du tenant.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id)
CROSS JOIN (VALUES ('integration.lire'), ('integration.administrer'), ('integration.recevoir'), ('parcours.lire')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission IN ('integration.lire', 'integration.administrer', 'integration.recevoir', 'parcours.lire') AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id));

--changeset pci:identite:demo-003-laboratoire context:demo
-- ST-01 bis : le rôle d'administration fictif reçoit les permissions du module laboratoire.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id)
CROSS JOIN (VALUES ('laboratoire.lire'), ('laboratoire.administrer')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission IN ('laboratoire.lire', 'laboratoire.administrer') AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id));

--changeset pci:identite:demo-004-precaution context:demo
-- ST-04 : le rôle d'administration fictif reçoit les permissions du module precaution.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id)
CROSS JOIN (VALUES ('precaution.lire'), ('precaution.gerer'), ('precaution.administrer')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission IN ('precaution.lire', 'precaution.gerer', 'precaution.administrer') AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id));

--changeset pci:identite:demo-005-surveillance context:demo
-- ST-03 : le rôle d'administration fictif reçoit les permissions du module surveillance. L'approbation d'une définition exige
-- en plus une autre personne que son auteur (règle du domaine) : un seul sujet ne peut pas publier son propre brouillon.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id)
CROSS JOIN (VALUES ('surveillance.lire'), ('surveillance.administrer'), ('surveillance.approuver')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission IN ('surveillance.lire', 'surveillance.administrer', 'surveillance.approuver') AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id));

--changeset pci:identite:demo-006-approbateur-surveillance context:demo
-- ST-03 : une définition est publiée par une autre personne que son auteur. Utilisateur FICTIF « approbateur-surveillance »
-- (sujet des jetons SUJET=approbateur-surveillance outils/jeton-dev.sh) doté d'un rôle d'approbation, pour les essais.
INSERT INTO identite.role (locataire_id, id, code, nom)
SELECT t.id::uuid, md5(t.id || 'role-approbation-surveillance')::uuid, 'approbation-surveillance', 'Approbation des définitions (fictif)'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-approbation-surveillance')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id)
CROSS JOIN (VALUES ('surveillance.lire'), ('surveillance.approuver')) AS p(permission);
INSERT INTO identite.utilisateur (locataire_id, id, sujet, nom_affiche, est_actif)
SELECT t.id::uuid, md5(t.id || 'approbateur-surveillance')::uuid, 'approbateur-surveillance', 'Approbateur (fictif)', true
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
INSERT INTO identite.attribution (locataire_id, id, utilisateur_id, role_id)
SELECT t.id::uuid, md5(t.id || 'attribution-approbation')::uuid, md5(t.id || 'approbateur-surveillance')::uuid,
       md5(t.id || 'role-approbation-surveillance')::uuid
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.attribution WHERE id IN (SELECT md5(t.id || 'attribution-approbation')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id));
--rollback DELETE FROM identite.utilisateur WHERE id IN (SELECT md5(t.id || 'approbateur-surveillance')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id));
--rollback DELETE FROM identite.permission_role WHERE role_id IN (SELECT md5(t.id || 'role-approbation-surveillance')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id));
--rollback DELETE FROM identite.role WHERE id IN (SELECT md5(t.id || 'role-approbation-surveillance')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id));

--changeset pci:identite:demo-007-validation-des-cas context:demo
-- ST-02 : le rôle d'administration fictif déclare et décide les cas de surveillance (permissions distinctes de la lecture).
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id)
CROSS JOIN (VALUES ('surveillance.declarer'), ('surveillance.valider')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission IN ('surveillance.declarer', 'surveillance.valider') AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id));

--changeset pci:identite:demo-008-alertes context:demo
-- ST-05 : le rôle d'administration fictif reçoit les permissions du module alerte.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id)
CROSS JOIN (VALUES ('alerte.lire'), ('alerte.accuser'), ('alerte.gerer'), ('alerte.administrer')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission LIKE 'alerte.%' AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id));

--changeset pci:identite:demo-009-eclosions context:demo
-- ST-06 : le rôle d'administration fictif reçoit les permissions du module eclosion.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id)
CROSS JOIN (VALUES ('eclosion.lire'), ('eclosion.gerer'), ('eclosion.administrer')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission LIKE 'eclosion.%' AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id));

--changeset pci:identite:demo-010-expositions context:demo
-- ST-03 bis : le rôle d'administration fictif reçoit les permissions du module exposition.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id)
CROSS JOIN (VALUES ('exposition.lire'), ('exposition.gerer'), ('exposition.administrer')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission LIKE 'exposition.%' AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id));

--changeset pci:identite:demo-011-analytique context:demo
-- ST-08 : le rôle d'administration fictif reçoit les permissions du module analytique, export nominatif compris.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id)
CROSS JOIN (VALUES ('analytique.lire'), ('analytique.administrer'), ('analytique.exporter-nominatif')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission LIKE 'analytique.%' AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id));

--changeset pci:identite:demo-012-journal-configuration context:demo
-- MT-05 : le rôle d'administration fictif consulte, vérifie et exporte le journal de configuration.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id)
CROSS JOIN (VALUES ('audit.configuration.lire'), ('audit.configuration.exporter')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission LIKE 'audit.configuration.%' AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id));

--changeset pci:identite:demo-013-configuration context:demo
-- MT-06 a : le rôle d'administration fictif compose le tableau de bord du tenant.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'configuration.administrer'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'configuration.administrer';

--changeset pci:identite:demo-014-formulaires-evenements context:demo
-- MT-06 b : le rôle d'administration fictif publie les formulaires, consulte et saisit les événements de la fiche ; l'approbateur
-- fictif (ST-03) publie aussi les formulaires rédigés par un autre (séparation des tâches).
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id)
CROSS JOIN (VALUES ('configuration.formulaire.publier'), ('evenement.lire'), ('evenement.saisir')) AS p(permission);
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-approbation-surveillance')::uuid, 'configuration.formulaire.publier'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission IN ('configuration.formulaire.publier', 'evenement.lire', 'evenement.saisir');

--changeset pci:identite:demo-015-notifications context:demo
-- MT-08 a : le rôle d'administration fictif désigne les destinataires des notifications et consulte la boîte d'envoi.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'notification.administrer'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'notification.administrer';

--changeset pci:identite:demo-016-retention context:demo
-- MT-08 b : le rôle d'administration fictif fixe les durées de conservation et consulte le registre des purges.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'retention.administrer'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'retention.administrer';

--changeset pci:identite:demo-017-portabilite context:demo
-- MT-09 a : le rôle d'administration fictif demande l'export complet du tenant et consulte le registre des exports.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'portabilite.exporter'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'portabilite.exporter';

--changeset pci:identite:demo-018-preuves context:demo
-- MT-09 c : le rôle d'administration fictif consulte le journal des consultations sensibles et produit le dossier de preuves.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id)
CROSS JOIN (VALUES ('audit.consultations.lire'), ('audit.preuves.exporter')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission IN ('audit.consultations.lire', 'audit.preuves.exporter');

--changeset pci:identite:demo-019-securite context:demo
-- ST-12 a : le rôle d'administration fictif fixe les seuils de détection et gère les événements de sécurité.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'securite.evenements.gerer'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'securite.evenements.gerer';

--changeset pci:identite:demo-020-transmissions context:demo
-- ST-07 a : le rôle d'administration fictif désigne le déclencheur des transmissions et consulte leur file.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'transmission.administrer'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'transmission.administrer';

--changeset pci:identite:demo-021-migration context:demo
-- ST-10 : le rôle d'administration fictif charge les lots de migration et consulte leurs rapports.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'integration.migrer'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'integration.migrer';

--changeset pci:identite:demo-022-parametres-patient context:demo
-- ST-13 bis : le rôle d'administration fictif désigne le catalogue des sexes.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'patient.administrer'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'patient.administrer';

--changeset pci:identite:demo-023-retrait-parametres-patient context:demo
-- ST-13 bis : la désignation du catalogue des sexes relève de referentiel.administrer ; la permission patient.administrer n'existe plus.
DELETE FROM identite.permission_role WHERE permission = 'patient.administrer';
--rollback SELECT 1;

--changeset pci:identite:demo-024-ventilation-medecin context:demo
-- ST-16 b : le rôle d'administration fictif ventile les taux par médecin (taux nominatif, permission distincte).
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'analytique.ventiler-medecin'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'analytique.ventiler-medecin';

--changeset pci:identite:demo-025-archives context:demo
-- MT-08 c : le rôle d'administration fictif consulte l'archive (permission distincte, ADR 0031).
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'retention.archives.lire'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'retention.archives.lire';

--changeset pci:identite:demo-026-mortalite context:demo
-- ST-22 : le rôle d'administration fictif déclare les décès et consulte le rapport de mortalité.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, p.permission
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id)
CROSS JOIN (VALUES ('mortalite.lire'), ('mortalite.declarer')) AS p(permission);
--rollback DELETE FROM identite.permission_role WHERE permission LIKE 'mortalite.%';

--changeset pci:identite:demo-027-alertes-complication context:demo
-- ST-23 : le rôle d'administration fictif désigne les formulaires d'alerte de complication.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'evenement.administrer'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'evenement.administrer';

--changeset pci:identite:demo-028-fusions-dossiers context:demo
-- ST-38 : le rôle d'administration fictif (pilote) défait une fusion de dossiers erronée.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'patient.fusion.defaire'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'patient.fusion.defaire';

--changeset pci:identite:demo-029-cles-extraction context:demo
-- ST-45 (ADR 0049) : le rôle d'administration fictif émet ses clés d'extraction pour Excel et Power BI.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'extraction.utiliser'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'extraction.utiliser';

--changeset pci:identite:demo-030-profils-metier context:demo
-- ST-67 : un rôle et un utilisateur FICTIFS par profil d'acteur de l'analyse (01_synthese_besoins_metier.md § 5), au moindre
-- privilège, pour le seul tenant de démonstration. Ce ne sont que des données : le code ne fige aucun profil (ADR 0007). Les
-- droits du microbiologiste, du pilote et du super-utilisateur sont à confirmer avec le client (C-07, Q-08). Aucun profil ne
-- reçoit integration.recevoir, réservée au compte de service du moteur d'interface.
INSERT INTO identite.role (locataire_id, id, code, nom)
SELECT '0f3c2b1a-0000-4000-8000-00000000d3a0'::uuid, md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'role-' || r.code)::uuid,
       r.code, r.nom
FROM (VALUES ('conseillere-pci', 'Conseillère PCI (fictif)'), ('gestionnaire-pci', 'Gestionnaire PCI (fictif)'),
             ('pilote-applicatif', 'Pilote applicatif (fictif)'), ('microbiologiste', 'Microbiologiste (fictif)'),
             ('super-utilisateur', 'Super-utilisateur (fictif)'), ('technicien-ti', 'Technicien TI / DTBI (fictif)')) AS r(code, nom);
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
WITH conseillere(permission) AS (
    VALUES ('patient.lire'), ('patient.creer'), ('patient.identifiant.demasquer'), ('parcours.lire'), ('laboratoire.lire'),
           ('surveillance.lire'), ('surveillance.declarer'), ('surveillance.valider'), ('surveillance.administrer'),
           ('precaution.lire'), ('precaution.gerer'), ('alerte.lire'), ('alerte.accuser'), ('alerte.gerer'), ('eclosion.lire'),
           ('eclosion.gerer'), ('exposition.lire'), ('exposition.gerer'), ('evenement.lire'), ('evenement.saisir'),
           ('mortalite.lire'), ('mortalite.declarer'), ('analytique.lire'), ('referentiel.lire'), ('organisation.lire')),
profils(code, permission) AS (
    SELECT 'conseillere-pci', permission FROM conseillere
    UNION ALL SELECT 'super-utilisateur', permission FROM conseillere
    UNION ALL SELECT 'super-utilisateur', 'identite.lire'
    UNION ALL SELECT 'gestionnaire-pci', permission FROM conseillere
    UNION ALL SELECT 'gestionnaire-pci', p.permission
    FROM (VALUES ('surveillance.approuver'), ('alerte.administrer'), ('precaution.administrer'), ('eclosion.administrer'),
                 ('exposition.administrer'), ('analytique.administrer'), ('analytique.exporter-nominatif'),
                 ('analytique.ventiler-medecin'), ('audit.consultations.lire'), ('identite.lire')) AS p(permission)
    UNION ALL SELECT 'pilote-applicatif', p.permission
    FROM (VALUES ('referentiel.lire'), ('referentiel.administrer'), ('organisation.lire'), ('organisation.administrer'),
                 ('identite.lire'), ('identite.administrer'), ('configuration.administrer'), ('configuration.formulaire.publier'),
                 ('notification.administrer'), ('laboratoire.administrer'), ('evenement.administrer'), ('integration.lire'),
                 ('audit.configuration.lire')) AS p(permission)
    UNION ALL SELECT 'microbiologiste', p.permission
    FROM (VALUES ('patient.lire'), ('parcours.lire'), ('laboratoire.lire'), ('surveillance.lire'), ('precaution.lire'),
                 ('alerte.lire'), ('eclosion.lire'), ('exposition.lire'), ('analytique.lire'), ('referentiel.lire'),
                 ('organisation.lire')) AS p(permission)
    UNION ALL SELECT 'technicien-ti', p.permission
    FROM (VALUES ('integration.lire'), ('integration.administrer'), ('transmission.administrer'), ('securite.evenements.gerer'),
                 ('audit.configuration.lire'), ('organisation.lire'), ('referentiel.lire')) AS p(permission))
SELECT '0f3c2b1a-0000-4000-8000-00000000d3a0'::uuid, md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'role-' || code)::uuid, permission
FROM profils;
INSERT INTO identite.utilisateur (locataire_id, id, sujet, nom_affiche, est_actif)
SELECT '0f3c2b1a-0000-4000-8000-00000000d3a0'::uuid, md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || u.sujet)::uuid, u.sujet, u.nom,
       true
FROM (VALUES ('conseillere-demo', 'Conseillère PCI (fictive)'), ('gestionnaire-demo', 'Gestionnaire PCI (fictive)'),
             ('pilote-demo', 'Pilote applicatif (fictif)'), ('microbiologiste-demo', 'Microbiologiste (fictive)'),
             ('superutilisateur-demo', 'Super-utilisateur (fictif)'), ('ti-demo', 'Technicien TI (fictif)')) AS u(sujet, nom);
INSERT INTO identite.attribution (locataire_id, id, utilisateur_id, role_id)
SELECT '0f3c2b1a-0000-4000-8000-00000000d3a0'::uuid, md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'attribution-' || a.sujet)::uuid,
       md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || a.sujet)::uuid,
       md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'role-' || a.role)::uuid
FROM (VALUES ('conseillere-demo', 'conseillere-pci'), ('gestionnaire-demo', 'gestionnaire-pci'), ('pilote-demo', 'pilote-applicatif'),
             ('microbiologiste-demo', 'microbiologiste'), ('superutilisateur-demo', 'super-utilisateur'),
             ('ti-demo', 'technicien-ti')) AS a(sujet, role);
--rollback DELETE FROM identite.attribution WHERE locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0' AND id IN (SELECT md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'attribution-' || s)::uuid FROM (VALUES ('conseillere-demo'), ('gestionnaire-demo'), ('pilote-demo'), ('microbiologiste-demo'), ('superutilisateur-demo'), ('ti-demo')) AS v(s));
--rollback DELETE FROM identite.utilisateur WHERE locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0' AND sujet IN ('conseillere-demo', 'gestionnaire-demo', 'pilote-demo', 'microbiologiste-demo', 'superutilisateur-demo', 'ti-demo');
--rollback DELETE FROM identite.permission_role WHERE locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0' AND role_id IN (SELECT md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'role-' || c)::uuid FROM (VALUES ('conseillere-pci'), ('gestionnaire-pci'), ('pilote-applicatif'), ('microbiologiste'), ('super-utilisateur'), ('technicien-ti')) AS v(c));
--rollback DELETE FROM identite.role WHERE locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0' AND code IN ('conseillere-pci', 'gestionnaire-pci', 'pilote-applicatif', 'microbiologiste', 'super-utilisateur', 'technicien-ti');

--changeset pci:identite:demo-031-detenteur-information context:demo
-- ST-75 (addenda 05, réponse E-144) : le journal d'audit et le journal des consultations sont consultables par le pilote
-- d'application et par le détenteur de l'information. Le pilote détient déjà audit.configuration.lire ; ce rôle FICTIF représente le
-- détenteur de l'information, sans aucune permission clinique, et il est attribué au profil Gestionnaire PCI, gestionnaire responsable
-- de la direction. Ce ne sont que des données du tenant de démonstration (ADR 0007).
INSERT INTO identite.role (locataire_id, id, code, nom)
VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'::uuid,
        md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'role-detenteur-information')::uuid, 'detenteur-information',
        'Détenteur de l''information (fictif)');
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT '0f3c2b1a-0000-4000-8000-00000000d3a0'::uuid,
       md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'role-detenteur-information')::uuid, p.permission
FROM (VALUES ('audit.configuration.lire'), ('audit.consultations.lire')) AS p(permission);
INSERT INTO identite.attribution (locataire_id, id, utilisateur_id, role_id)
VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'::uuid,
        md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'attribution-gestionnaire-demo-detenteur-information')::uuid,
        md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'gestionnaire-demo')::uuid,
        md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'role-detenteur-information')::uuid);
--rollback DELETE FROM identite.attribution WHERE locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0' AND id = md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'attribution-gestionnaire-demo-detenteur-information')::uuid;
--rollback DELETE FROM identite.permission_role WHERE locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0' AND role_id = md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'role-detenteur-information')::uuid;
--rollback DELETE FROM identite.role WHERE locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0' AND code = 'detenteur-information';

--changeset pci:identite:demo-032-saisie-si-spin context:demo
-- ST-76 (addenda 05, réponses E-115 et E-117) : si l'interface SI-SPIN n'est pas en service, les déclarations se saisissent à la main.
-- La conseillère, et les profils qui en héritent, marque une déclaration saisie.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT '0f3c2b1a-0000-4000-8000-00000000d3a0'::uuid, md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'role-' || r.code)::uuid,
       'transmission.saisir'
FROM (VALUES ('conseillere-pci'), ('gestionnaire-pci'), ('super-utilisateur')) AS r(code);
--rollback DELETE FROM identite.permission_role WHERE locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0' AND permission = 'transmission.saisir' AND role_id IN (SELECT md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'role-' || c)::uuid FROM (VALUES ('conseillere-pci'), ('gestionnaire-pci'), ('super-utilisateur')) AS r(c));

--changeset pci:identite:demo-033-saisie-si-spin-administration context:demo
-- ST-76 : le rôle d'administration fictif marque aussi une déclaration saisie (sessions des E2E).
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'transmission.saisir'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
--rollback DELETE FROM identite.permission_role WHERE permission = 'transmission.saisir' AND role_id IN (SELECT md5(t.id || 'role-administrateur')::uuid FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id));

--changeset pci:identite:demo-034-comptes-odbc context:demo
-- ST-74 (ADR 0064) : le rôle d'administration fictif et le pilote gèrent les comptes ODBC du tenant.
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
SELECT t.id::uuid, md5(t.id || 'role-administrateur')::uuid, 'extraction.odbc.gerer'
FROM (VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'), ('0f3c2b1a-0000-4000-8000-00000000e2e9')) AS t(id);
INSERT INTO identite.permission_role (locataire_id, role_id, permission)
VALUES ('0f3c2b1a-0000-4000-8000-00000000d3a0'::uuid, md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'role-pilote-applicatif')::uuid,
        'extraction.odbc.gerer');
--rollback DELETE FROM identite.permission_role WHERE permission = 'extraction.odbc.gerer';

--changeset pci:identite:demo-035-comptes-evaluation context:demo
-- Appel d'offres SQO-2627-034-L : trois comptes FICTIFS du comité d'évaluation, au rôle d'administration complet du tenant de
-- démonstration, pour que chaque évaluateur parcoure toute la SOLUTION avec son propre compte et son propre second facteur.
INSERT INTO identite.utilisateur (locataire_id, id, sujet, nom_affiche, est_actif)
SELECT '0f3c2b1a-0000-4000-8000-00000000d3a0'::uuid, md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || u.sujet)::uuid, u.sujet, u.nom,
       true
FROM (VALUES ('evaluation-a-demo', 'Comité d''évaluation A (fictif)'), ('evaluation-b-demo', 'Comité d''évaluation B (fictif)'),
             ('evaluation-c-demo', 'Comité d''évaluation C (fictif)')) AS u(sujet, nom);
INSERT INTO identite.attribution (locataire_id, id, utilisateur_id, role_id)
SELECT '0f3c2b1a-0000-4000-8000-00000000d3a0'::uuid, md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'attribution-' || a.sujet)::uuid,
       md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || a.sujet)::uuid,
       md5('0f3c2b1a-0000-4000-8000-00000000d3a0' || 'role-administrateur')::uuid
FROM (VALUES ('evaluation-a-demo'), ('evaluation-b-demo'), ('evaluation-c-demo')) AS a(sujet);
--rollback DELETE FROM identite.attribution WHERE locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0'::uuid AND utilisateur_id IN (SELECT id FROM identite.utilisateur WHERE sujet LIKE 'evaluation-_-demo');
--rollback DELETE FROM identite.utilisateur WHERE locataire_id = '0f3c2b1a-0000-4000-8000-00000000d3a0'::uuid AND sujet LIKE 'evaluation-_-demo';
