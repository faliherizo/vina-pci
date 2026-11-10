# Exigences applicatives et techniques

## 1. Architecture et hébergement
- Application web sécurisée; orientation infonuagique souhaitée/attendue.
- Fournir les schémas d'architecture et de configuration matérielle pour tous les environnements.
- Respecter la topologie réseau de l'établissement (annexe 2 du Devis; le schéma doit être consulté dans le PDF original).
- Décrire la responsabilité de l'hébergement, exploitation, surveillance et gestion des changements.
- Fournir deux environnements au minimum : production et test.

## 2. Environnement technologique décrit par le client
- Réseau TCP/IP LAN multi-site Layer 3, Ethernet 100/1000 Mbps; Internet via RITM.
- Wi-Fi privé interne IEEE 802.1x / WPA2.
- Gestion des postes Windows : SCCM.
- Authentification/autorisation : Active Directory avec LDAP.
- Navigateurs : Microsoft Edge ou Chrome.
- Messagerie : Outlook / Microsoft 365.
- Antivirus : Windows Defender pour serveurs et postes.
- Serveur minimal si hébergement local : Windows Server 2022 64 bits ou plus.
- Infrastructure hyperconvergée; hyperviseurs VMware vSphere ou Nutanix Acropolis.
- Postes : Windows 11; compatibilité obligatoire.
- Aucun accès administrateur local aux postes; stratégies de groupe de sécurité.
- La solution doit tenir compte des appareils de bureau, portables, tablettes et téléphones intelligents listés dans le Devis.

## 3. Identité, accès et autorisation
- Décrire l'intégration AD/LDAP et le cycle de vie des comptes.
- Modéliser rôles, permissions et périmètres installation/unité.
- Distinguer création, modification, validation, consultation, administration et export.
- Préciser le mode d'authentification (SSO/MFA) et les exigences d'accès distant [À VALIDER].
- Toute élévation de privilège et modification de règles doit être auditée [PROPOSITION].

## 4. Interopérabilité
Systèmes cités :
- eClinibase / ERDV.
- Clinibase CI (ADT hospitalier).
- Clinibase ADT hébergement MDAA.
- SICHELD (ADT CHSLD).
- SIL-P (résultats laboratoire).
- Radimage (imagerie).
- SI-SPIN / INSPQ.
- ESV2.
- Système maison « Service de protection des infections » (migration/faisabilité).
- Annexe 4 cite aussi GESPHARx8, MedUrge et GIC; le statut exact de chaque interface doit être confirmé.

Exigences de conception :
- Contrats d'interface documentés (source, événement, format, fréquence, accusé de réception, reprise).
- Normalisation des identifiants patients, installations, unités, pathogènes, tests et résultats.
- Gestion idempotente des messages, doublons, erreurs et rejeux.
- Monitoring des files d'attente et rapprochement des données.
- Tests de bout en bout avec DTBI et fournisseurs concernés.
- Les frais d'interfaces de réception sont à la charge du soumissionnaire; ceux des interfaces d'envoi sont à la charge de Santé Québec Outaouais selon le Devis.

## 5. Données, sauvegarde et continuité
- Chargement des comptes, gabarits et données de base.
- Chargement et validation des données historiques prévues à la grille de conformité.
- Définir sauvegarde/restauration des données et récupération applicative.
- Définir chiffrement en transit et au repos, clés, rétention et destruction [À VALIDER].
- Définir RTO/RPO et procédure de reprise [À VALIDER].

## 6. Exploitation et support
- Outils de diagnostic de la solution.
- Procédures d'installation, mise à jour, rollback, maintenance et communication.
- Support français, couverture et SLA du Devis.
- Appels de service non limités.
- Support téléphonique aux questions cliniques et informatiques.
- Contrat de soutien : 3 ans fermes + 2 années en option selon Devis.

## Multi-tenant et paramétrage

Les règles transverses (isolation par tenant, aucune référence fonctionnelle figée, administration par tenant, critères d'acceptation MT-CA-1 à MT-CA-8) sont définies **une seule fois** dans [`07_architecture_multitenant_parametrage.md`](../03_architecture/07_architecture_multitenant_parametrage.md). Ce document s'y conforme et ne les répète pas.
