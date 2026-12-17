# Scénarios — grille de conformité B (exigences techniques, d'exploitation et contractuelles)

> Une ligne par critère B.* de la [grille de conformité](../../00_sources/07_criteres_de_conformite.md). Un critère que l'application
> peut démontrer a un scénario automatisé (BDD, E2E, intégration, performance) ; un engagement contractuel, organisationnel ou un
> livrable documentaire est vérifié par sa pièce (📄) ou par la direction (🤝). Légende et exécution : [README](README.md).

## B.1 — Interface, environnements, administration

| Critère | Exigence (résumé) | Scénario / vérification | Mode | Statut |
|---|---|---|---|---|
| B.1.1 | Interface et documentation en français de qualité | Chaque écran s'ouvre en fr-CA ; parité fr/en des ressources vérifiée ; aide en français. | E2E `ecrans` ; tests de parité i18n | ✅ |
| B.1.2 | Multi-installations, rapports et requêtes par installation | Deux installations · statistiques et taux filtrés par installation. | BDD `02-indicateurs` « Ventilation par installation » | ✅ |
| B.1.3 | Certification Santé Québec (souhaitable) | Démarche de certification. | 🤝 | 📄 |
| B.1.4 | Appareils mobiles (souhaitable) | Chaque écran à 390 et 768 px sans débordement ni superposition, cibles ≥ 44 px. | E2E `ecrans` (4 largeurs) | ✅ |
| B.1.5 | Navigateur Web, notamment Edge | Application Web standard (Chromium) ; aucun composant natif. | E2E (Chromium = moteur d'Edge) | ✅ |
| B.1.6 | Mode client local avec fonctionnalités complémentaires | Client Web servi localement ; aucune installation de poste. | 📄 architecture | 📄 |
| B.1.7 | Windows 11 | Client Web, indépendant du système. | 📄 | 📄 |
| B.1.8 | MS Office 2016 et plus | Exports OOXML (XLSX, DOCX, PPTX) ouverts par Office 2016. | BDD `02-indicateurs` « Exports par format » ; E2E `ef009-formats` | ✅ |
| B.1.9 | Résolution d'écran optimale | 1280 × 800 et plus ; adaptée de 390 à 1680 px. | E2E `ecrans` ; 📄 | ✅ |
| B.1.10 | Plusieurs utilisateurs concurrents en temps réel | Tirs JMeter multi-utilisateurs ; décisions concurrentes refusées (409). | PERF `perf/plans/*` ; E2E `st02-cas` | ✅ |
| B.1.11 | Profil personnalisé selon le rôle (souhaitable) | Tableau de bord composé par le tenant, filtré par les permissions du rôle. | BDD `08-configuration-multitenant` « Tableau de bord par rôle » ; E2E `mt06-tableau-de-bord` | ✅ |
| B.1.12 | Pilote et super-utilisateur autonomes (rôles, catalogues, règles…) | La pilote crée un rôle, l'attribue, paramètre catalogues et règles sans l'éditeur. | BDD `07-droits-securite` « Un rôle attribué par la pilote… », `08-configuration-multitenant` (correspondances, tableau de bord, aide) ; E2E `mt07-acces` | ✅ |
| B.1.13 | Environnement de production robuste | Installation dédiée (ADR 0024), conteneurs, sondes de santé. | 📄 guide d'installation | 📄 |
| B.1.14 | Environnement de test isolé | Base distincte par environnement (`PCI_BASE`), tenant de démonstration. | 📄 ; pile `docker compose` | 📄 |
| B.1.15 | Environnement de formation (données fictives) | Contexte Liquibase `demo`, profils de démonstration. | 📄 `connexion-demonstration.md` | 📄 |
| B.1.16 | Aide contextuelle en français | Aide de chaque écran, ouverte en modale ; consignes du tenant. | BDD `08-configuration-multitenant` « Aide de l'organisation » ; E2E `mt11-aide`, `ecrans` | ✅ |

## B.2 — Rapports et représentations

| Critère | Exigence (résumé) | Scénario / vérification | Mode | Statut |
|---|---|---|---|---|
| B.2.1 | Histogrammes, courbes, nuages de points | Courbe épidémiologique (points par période) ; indicateurs du tableau de bord. | BDD `02-indicateurs` « Courbe épidémiologique » ; E2E `st08-indicateurs` | ✅ |
| B.2.2 | Comparer des courbes de tendances (souhaitable) | Deux courbes de programmes sur une même période. | BDD `02-indicateurs` « Comparaison de courbes » | ✅ |
| B.2.3 | Gabarits de rapports prêts à l'emploi | Indicateurs d'exemple du tenant de démonstration ; rapports par indicateur. | BDD `02-indicateurs` « Indicateur personnalisé » | ✅ |
| B.2.4 | Export en fichiers utilisables et modifiables | Exports XLSX, DOCX, PPTX, CSV, PDF/UA. | BDD `02-indicateurs` « Exports par format » | ✅ |
| B.2.5 | Lien ODBC (souhaitable) | Compte ODBC par tenant (mot de passe ou identité Entra ID) en lecture sur un schéma de rapports dé-identifié, révocable et journalisé ([ADR 0064](../../../adr/0064-acces-odbc-schema-de-rapports-desidentifie.md), ST-74, ST-77) ; flux Power Query dé-identifiés en complément (ST-45). | E2E `st77-comptes-odbc`, `st45-extraction` | ✅ |
| B.2.6 | Autonomie de manipulation, archivage, forage (souhaitable) | Exports personnels ; ventilation (forage) par axe, puis par axe et par période (ST-27). | BDD `02-indicateurs` ; E2E `st27-ventilation-par-periode` | ✅ forage axe × période (hypothèse Q-84) |

## B.3 et B.4 — Formation et documentation

| Critère | Exigence (résumé) | Scénario / vérification | Mode | Statut |
|---|---|---|---|---|
| B.3.1 à B.3.6 | Formations en français (pilotes, utilisateurs, mises à niveau, technique) | Plan et curriculum de formation. | 📄 🤝 | 📄 |
| B.4.1 | Manuels et guides en français | Guide d'utilisation, aide intégrée (MT-11). | 📄 ; E2E `mt11-aide` | 📄 |

## B.5 et B.6 — Hébergement et base de données

| Critère | Exigence (résumé) | Scénario / vérification | Mode | Statut |
|---|---|---|---|---|
| B.5.1 à B.5.3 | Hébergement sur les serveurs de l'organisme, virtualisation | Conteneurs (Docker), installation dédiée (ADR 0024). | 📄 | 📄 |
| B.6.1 | Base hébergée chez l'organisme | SQL Server dans l'installation dédiée, ou Azure SQL (ADR 0063, ADR 0067). | 📄 | 📄 |
| B.6.2 | SGBD récent et reconnu (moins de 2 ans) | SQL Server 2022 vérifié (Testcontainers et pile conteneurisée) ; SQL Server 2025, seule version de moins de 2 ans au dépôt, à essayer. | INT (Testcontainers SQL Server 2022) | ◐ essai SQL Server 2025 à mener |
| B.6.3 | Licences SQL Server, compatibilité 2022+ / 2025 / Oracle | SQL Server 2022 moteur de livraison ; licences au cœur (Standard), sans CAL ; Azure SQL en mode hébergé (ADR 0063). | INT (SQL Server 2022) ; E2E sur la pile SQL Server ; 📄 | ✅ |
| B.6.4 | Plan de maintenance de la base | Procédure d'exploitation. | 📄 | 📄 |
| B.6.5 | Données propriété de l'organisme, extraction sur demande | L'organisme demande l'export complet de son tenant · archive téléchargée, demande consignée. | BDD `07-droits-securite` « Portabilité » ; E2E `mt09-export` | ✅ |
| B.6.6 | Procédure d'archivage | Durées d'archivage par famille ; données archivées consultables ; disposition approuvée par une autre personne. | BDD `07-droits-securite` « Conservation et archivage » ; E2E `mt08c-archivage` | ✅ |
| B.6.7 | Épuration ou archivage des journaux | Durée de conservation des traces techniques ; purge consignée. | BDD `07-droits-securite` « Conservation et archivage » ; E2E `mt08b-retention` | ✅ |
| B.6.8 | Procédure de restauration | Procédure de sauvegarde et restauration. | 📄 | 📄 |
| B.6.9 | Perte maximale de données et remise en production (RPO/RTO) | Engagements SLA. | 📄 `docs/performance/sli-slo-sla.md` | 📄 |
| B.6.10 | Chargement initial index patient et ADT | Lot de migration (HL7, ou CSV décrit par le tenant et converti dans la plateforme, ST-29) rejoué par la réception courante · rapport de réconciliation. | BDD `06-interoperabilite` « Lot de migration » ; E2E `st10-migration` (HL7 et CSV) | ✅ |

## B.7 — Interfaces

| Critère | Exigence (résumé) | Scénario / vérification | Mode | Statut |
|---|---|---|---|---|
| B.7.1 | HL7 v2.3 et plus ; MLLP sur TCP/IP privilégié | ADT^A01 v2.5 reçu par HTTPS · séjour créé ; même message par MLLP · accusé AA. | BDD `06-interoperabilite` « Réception ADT » ; INT `ReceptionMllpIntegrationTest` ; E2E `st15-mllp` | ✅ |
| B.7.2 | Interface directe source ↔ ESV2 ↔ solution | Écouteurs MLLP déclarés par l'exploitant. | INT ; E2E `st15-mllp` ; 📄 ADR 0030 | ✅ réception MLLP (ST-15) ; topologie ESV2 à confirmer (Q-51) |
| B.7.3 | Interface SI-SPIN (transfert automatisé) | Transmission préparée à la décision du cas. | BDD `06-interoperabilite` « Transmission SI-SPIN » ; E2E `st44-simulateurs` | ✅ sur simulateur SI-SPIN (ST-44) ; format officiel : Q-98, Q-99 |
| B.7.4 | Intégration en temps réel | Message reçu · appliqué dans la même requête (accusé synchrone). | BDD `06-interoperabilite` « Réception ADT » | ✅ |
| B.7.5 | Interface eClinibase (index patient, ADT) | Connecteur Clinibase · ADT reçu. | BDD `06-interoperabilite` ; E2E `ef012-sources` | ✅ connecteur Clinibase (ADT) ; flux exact : Q-04 |
| B.7.6 | Synchronisation des tables de pilotage | Correspondances de codes source ↔ catalogue du tenant. | BDD `08-configuration-multitenant` « Correspondances » ; E2E `mt04-catalogues` | ✅ |
| B.7.7 | Chargement initial complet (index, ADT) | Voir B.6.10. | BDD `06-interoperabilite` « Lot de migration » | ✅ |
| B.7.8 | Surveillance des interfaces et alerte à l'arrêt | Message en exception → notification préparée ; métriques MLLP. | BDD `06-interoperabilite` « Exceptions » ; E2E `mt08-notifications` | ✅ |
| B.7.9 | Architecture des interfaces documentée | ADR 0022, 0023, 0030 ; OpenAPI. | 📄 | 📄 |
| B.7.10 | Interfaces pour chaque installation listée | Un connecteur par installation (Hull, Gatineau…). | BDD `00-socle` (tenant de référence) ; E2E `ef012-sources` | ✅ |
| B.7.11 | Historique ADT 2 ans | Lot de migration ADT ; extraction CSV d'eClinibase chargée telle quelle (B-27, ST-29). | BDD `06-interoperabilite` « Lot de migration » ; E2E `st10-migration` (CSV) | ✅ lots ADT et CSV eClinibase (ST-10, ST-29) ; volumes Q-56, colonnes Q-86 |
| B.7.12 | Historique SIL-P 2 ans | Lot de migration ORU. | BDD `06-interoperabilite` « Lot de migration » | ✅ lots ORU rejoués (ST-10) ; volumes Q-05 |
| B.7.13 | Collaboration avec les autres fournisseurs | Engagement. | 🤝 | 📄 |
| B.7.14 | Interopérer avec tous les systèmes requis | Connecteurs configurables par système source ; flux d'admission consolidé (eClinibase) accepté, installation lue dans chaque message (ST-30, B-22). | BDD `06-interoperabilite` | ✅ connecteurs par système source (hypothèse Q-04) |
| B.7.15 | Intégrer l'information dans le bon dossier patient | ADT d'un patient connu par son dossier · rattaché au même patient ; identité ambiguë → exception. | BDD `06-interoperabilite` « Rapprochement du patient » | ✅ |
| B.7.16 | Transit par l'engin organisationnel | Réception HTTPS et MLLP depuis l'engin. | 📄 ADR 0030 | 📄 |
| B.7.17 | Traitement en temps réel, pas en lot (sauf chargement initial) | Chaque message traité à sa réception ; seuls les lots de migration sont en lot. | BDD `06-interoperabilite` « Réception ADT » | ✅ |
| B.7.18 | Rapport des transactions HL7 en échec | Message à l'unité inconnue · listé dans la file des exceptions avec son motif. | BDD `06-interoperabilite` « Exceptions » ; E2E `st01-adt` | ✅ |
| B.7.19, B.7.21, B.7.23, B.7.24, B.7.25 | Spécifications, diagrammes, pilotage, tolérance aux pannes des interfaces | Documentation des interfaces. | 📄 | 📄 |
| B.7.20 | Tests des interfaces en environnement TEST | Pile de test isolée, scénarios E2E sur base neuve. | 📄 ; E2E | 📄 |
| B.7.26, B.7.28 | Interfaces avec des solutions futures, ajout d'interfaces | Nouveau connecteur créé par la pilote sans redéploiement. | BDD `06-interoperabilite` « Nouveau connecteur » | ✅ |
| B.7.27 | Coûts des interfaces | Bordereau de prix. | 🤝 | 📄 |

## B.8 et B.9 — Accès et journalisation

| Critère | Exigence (résumé) | Scénario / vérification | Mode | Statut |
|---|---|---|---|---|
| B.8.1 | Single Sign-On (souhaitable) | Authentification OIDC fédérée. | INT ; E2E `st14-authentification` | ✅ |
| B.8.2 | Restriction des droits selon le profil | Chaque profil n'accède qu'à ce que son rôle permet (403 sinon). | BDD `07-droits-securite` « Droits par profil » ; E2E `ef014-droits` | ✅ |
| B.8.3 | Fin de session après inactivité paramétrable | Délai du tenant (5 à 480 min) et du fournisseur, le plus court appliqué. | INT `ParametresSessionControllerTest` ; client `SectionSession`, `PageRetourOrganisation` ; E2E `st14-authentification` | ✅ ST-25 (hypothèses H-1 à H-4) |
| B.8.4 | Réseau RITM pour le soutien | Engagement. | 🤝 | 📄 |
| B.8.5 | LDAP / Active Directory | Annuaire fédéré par le fournisseur d'identité. | E2E `st14-authentification` (OpenLDAP de démonstration) ; 📄 ADR 0026 | ✅ Keycloak fédéré à l'annuaire en LDAP (ST-14, ADR 0026) |
| B.8.6 | Prévenir les essais répétitifs de mots de passe | Démasquages répétés au-delà du seuil → événement de sécurité ; verrouillage côté fournisseur d'identité. | BDD `07-droits-securite` « Événements de sécurité » ; E2E `st12a-securite` | ✅ |
| B.8.7 | Aucune élévation de privilèges | Une permission absente du rôle est refusée, même revendiquée dans le jeton. | BDD `07-droits-securite` « Permissions résolues côté serveur » | ✅ |
| B.8.8 | Réviser, suspendre, révoquer les privilèges | Rôle retiré · accès refusé à la requête suivante ; utilisateur désactivé. | BDD `07-droits-securite` « Révocation » ; E2E `mt07-acces` | ✅ |
| B.9.1 | Identifier toute activité d'accès, lecture, modification, destruction | Démasquage et export nominatif consignés au journal des consultations avec l'acteur. | BDD `07-droits-securite` « Journal des consultations » ; E2E `mt09c-preuves` | ✅ |
| B.9.2 | Journal des opérations (date, heure, utilisateur, opération) | Modification de configuration · entrée au journal (acteur, domaine, version), chaîne intègre. | BDD `07-droits-securite` « Journal de configuration » ; E2E `mt05-journal` | ✅ |
| B.9.3 | 12 mois de journaux, archivage 5 ans | Durées de conservation par catégorie ; archives. | BDD `07-droits-securite` « Conservation et archivage » | ✅ |

## B.10 — Sécurité

| Critère | Exigence (résumé) | Scénario / vérification | Mode | Statut |
|---|---|---|---|---|
| B.10.1, B.10.4, B.10.8 | Rustines de sécurité | Images conteneur reconstruites ; dépendances auditées. | 📄 🤝 | 📄 |
| B.10.2 | Certification ISO 27001 / SOC2 | Engagement de l'entreprise. | 🤝 | 📄 |
| B.10.3 | Balayage de vulnérabilités (Tenable) | Image et dépendances analysables. | 📄 | 📄 |
| B.10.5 | Chiffrement au repos | Valeurs d'identifiant chiffrées AES-GCM, recherche par empreinte. | BDD `04-parcours-patients` « Identifiants chiffrés » ; INT | ✅ |
| B.10.6, B.10.17 | Compatibilité Defender, antivirus, HIPS | Exclusions documentées. | 📄 | 📄 |
| B.10.7, B.10.9, B.10.15, B.10.16 | Communication des vulnérabilités et incidents, délais | Registre des incidents de sécurité, délai de notification. | BDD `07-droits-securite` « Des démasquages répétés… ouvrent un événement de sécurité » ; 🤝 | ✅ |
| B.10.10 | Renseignements personnels chiffrés sur le serveur | Identifiant stocké chiffré (illisible en base), affiché masqué. | BDD `04-parcours-patients` « Identifiants chiffrés » | ✅ |
| B.10.11 | Communication Web chiffrée | HTTPS ; MLLP en TLS. | INT `EcouteurMllpAdaptateurTest` ; 📄 | ✅ |
| B.10.12 | SPI / SDI | Infrastructure de l'organisme ; événements de sécurité applicatifs. | BDD `07-droits-securite` « Des démasquages répétés au-delà du seuil ouvrent un événement de sécurité » ; `RefusAccesSiemTest`, `JournalSiemTest`, `CommandesIncidentTest` ; règles `pci-securite` (rafales 401, 403, 404) vérifiées par `AlertesPrometheusTest` ; 📄 infrastructure | ✅ applicatif : refus 401/403 au SIEM (ST-40), accès anormaux détectés en événement de sécurité, force brute (Keycloak) ; 📄 SPI/SDI réseau de l'organisme |
| B.10.13, B.10.14 | Gestion et enregistrement des incidents de sécurité | Événement de sécurité détecté · consigné, gravité, traitement. | BDD `07-droits-securite` « Événements de sécurité » ; E2E `st12a-securite` | ✅ |
| B.10.18 | Tests d'intrusion, performance, montée en charge | Tirs JMeter ; revue de sécurité. | `pentest/` (rapport `docs/securite/rapport-tests-penetration.md`) ; PERF `perf/plans/*` | ✅ tests d'intrusion rejoués le 6 décembre 2026 (rapport) ; ◐ performance : 35 routes mesurées sur 236, campagne complète de nuit |
| B.10.19 | CAPTCHA des services externes | Hypothèse Q-65 : l'écran de connexion. Défi anti-robot par preuve de travail, résolu sans action par le navigateur (WCAG 2.2, 3.3.8), vérifié par Keycloak avant le mot de passe, usage unique, échéance ; sans service tiers (ST-55, [ADR 0055](../../../adr/0055-defi-anti-robot-a-la-connexion.md)). | `identite-oidc` : 103 tests JUnit et ArchUnit verts (169/169 lignes, 49/49 branches ; domaine 100 %), MSI 100 % sur le domaine, 21 tests Node du script (100 %) ; intégration Keycloak réelle `DefiAntiRobotKeycloakIT` 5/5 ; E2E `st14-authentification` 16/16 aux 4 largeurs (pile conteneurisée) | ✅ |

## B.11 à B.15 — Réseau, données, soutien, Loi 25, développement durable

| Critère | Exigence (résumé) | Scénario / vérification | Mode | Statut |
|---|---|---|---|---|
| B.11.1 | Fonctionnel sur WAN (latence) | Lien émulé 150 ms, 10 Mbit/s : premier chargement compressé dans ses budgets, chaque écran prêt en 2 s ; ressources statiques seules compressées (ST-56, ADR 0056). | E2E `b111-reseau-etendu` (pile conteneurisée) ; PERF ; 📄 SLO | ✅ |
| B.11.2 | Normes réseau Ethernet TCP/IP | HTTPS, MLLP sur TCP/IP. | INT | ✅ |
| B.11.3 | Réseaux filaires et sans fil du RITM | Infrastructure. | 📄 | 📄 |
| B.12.1 | Aucune extraction sans consentement | Export nominatif exige un motif consigné ; export complet exige la permission dédiée. | BDD `07-droits-securite` « Export nominatif motivé » ; E2E `st08-indicateurs` | ✅ |
| B.12.2 | Sous-traitance autorisée | Engagement. | 🤝 | 📄 |
| B.12.3 | Essais du plan de relève | Engagement annuel. | 🤝 | 📄 |
| B.12.4 | Surveillance préventive des anomalies | Règles d'alerte (erreurs, latence, pool, mémoire, disque, MLLP, journal) sur les métriques exposées. | INT `AlertesPrometheusTest` ; 📄 `docs/exploitation/surveillance-preventive.md` | ✅ ST-26 (seuils à confirmer, Q-17) |
| B.13.1 à B.13.17 | Projet, installation, soutien en français, SLA, temps de réponse 2 s, maintenance, vulnérabilités | Plan de projet, procédures, SLA ; budgets de temps vérifiés par les tirs JMeter (B.13.11). | 📄 🤝 ; PERF (B.13.11) | 📄 |
| B.14.1 | Loi 25 : collecte, utilisation, conservation, communication, destruction | Consultations consignées ; conservation par catégorie ; destruction d'un tenant avec attestation. | BDD `04-parcours-patients` (démasquage consigné), BDD `07-droits-securite` (conservation, portabilité) ; E2E `mt09b-destruction` | ✅ |
| B.15.1 | Développement durable | Engagement. | 🤝 | 📄 |
