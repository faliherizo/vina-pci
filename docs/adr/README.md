# Registre des décisions d'architecture (ADR)

Format **MADR** : contexte, options considérées, décision, conséquences. Un ADR accepté n'est jamais réécrit : une décision
qui change produit un nouvel ADR qui **remplace** l'ancien (statut « Remplacé par ADR NNNN »).

| N° | Décision | Statut |
|---|---|---|
| [0001](0001-monolithe-modulaire.md) | Monolithe modulaire Java / React, un module par contexte métier | Accepté |
| [0002](0002-ddd-clean-architecture-paquets.md) | DDD + Clean Architecture ; une responsabilité = un paquet | Accepté |
| [0003](0003-cqrs-sans-event-sourcing.md) | CQRS sans event sourcing | Accepté |
| [0004](0004-multi-locataire-base-partagee-rls.md) | Multi-tenant : base partagée, schéma par module, RLS forcée | Accepté |
| [0005](0005-configuration-dynamique-par-catalogues.md) | Aucune référence fonctionnelle figée : catalogues et configurations versionnés par tenant | Accepté |
| [0006](0006-identifiants-patient-configurables.md) | Identifiants patient configurables (NAS, NAM, dossier) chiffrés, empreinte, démasquage audité | Accepté |
| [0007](0007-permissions-codees-roles-configurables.md) | Permissions définies par le code, rôles et portées définis par le tenant | Accepté |
| [0008](0008-persistance-jdbc-liquibase.md) | Persistance `JdbcClient` + Liquibase, sans ORM | Accepté |
| [0009](0009-spring-data-jpa-pour-les-nouveaux-adaptateurs.md) | Spring Data JPA (Hibernate 7) pour les adaptateurs des nouvelles stories (entités `…Jpa`, dépôts `…Depot`) | Accepté |
| [0010](0010-images-conteneurs.md) | Images de conteneur : API, client (production / démo), E2E, performance | Accepté |
| [0011](0011-portee-plateforme-et-registre-des-tenants.md) | Portée « plateforme », registre des tenants sous RLS forcée, contrôle du tenant actif | Accepté |
| [0012](0012-unite-de-travail-pour-les-commandes-inter-modules.md) | Unité de travail (port d'application) pour une commande qui écrit dans plusieurs modules | Accepté |
| [0013](0013-journal-de-configuration-par-interception.md) | Journal de configuration : annotation des commandes, aspect transactionnel, chaîne d'empreintes par tenant | Accepté |
| [0014](0014-notifications-par-boite-d-envoi.md) | Notifications courriel : boîte d'envoi préparée dans la transaction de l'événement, expédition planifiée verrouillée, SMTP de l'exploitation | Accepté |
| [0015](0015-purge-par-fonction-de-base-a-liste-blanche.md) | Rétention : purge par fonction `SECURITY DEFINER` à liste blanche, registre des purges en ajout seul | Accepté |
| [0016](0016-export-de-portabilite-par-catalogue.md) | Export de portabilité : lecture générique du catalogue sous la RLS du tenant, identifiants en clair par le module patient | Accepté |
| [0017](0017-destruction-d-un-tenant-par-fonction-de-plateforme.md) | Destruction d'un tenant : fonction de plateforme à double validation, attestation, sauvegardes en rotation bornée (Q-48) | Accepté |
| [0018](0018-connexion-de-demonstration-en-profil-local.md) | Connexion de démonstration en profil local (profils configurés), garde de session côté client | Accepté |
| [0019](0019-modules-activables-par-tenant.md) | Modules activables par tenant : permissions du module retirées à la résolution | Accepté |
| [0020](0020-catalogue-commercial-de-la-plateforme.md) | Catalogue commercial de la plateforme : schéma `plateforme`, offres, licences nommées | Accepté |
| [0021](0021-prefacturation-des-tenants.md) | Préfacturation des tenants : utilisation relevée au calcul, pièce conservée hors des données du tenant | Accepté |
| [0022](0022-canal-si-spin-provisoire.md) | Canal SI-SPIN provisoire : document JSON et accusé synchrone derrière le port du canal (à réviser avec Q-07) | Accepté |
| [0023](0023-lots-de-migration-hl7.md) | Migration des données historiques par lots HL7 rejoués dans la réception courante (à réviser avec Q-05) | Accepté |
| [0024](0024-modes-d-installation.md) | Deux modes d'installation ; installation dédiée sur les serveurs de l'organisme retenue pour l'offre (B.5.1, B.6.1) | Accepté |
| [0025](0025-contacts-suivis-comme-portages.md) | Contacts suivis comme portages ; acquisition du cas calculée à sa création | Accepté |
| [0026](0026-authentification-par-annuaire-ldap.md) | Authentification par l'annuaire Active Directory via Keycloak fédéré en LDAP (OIDC) | Accepté (Q-65) ; CAPTCHA précisé par l'ADR 0055 |
| [0027](0027-contexte-clinique-du-sejour-et-rattachement-des-cas.md) | Contexte clinique du séjour en codes source traduits à la lecture ; cas rattaché à son séjour pour les taux ventilés (ST-16) | Accepté |
| [0028](0028-bibliotheque-pdf-pdfbox.md) | Export PDF balisé (PDF/UA visé) produit par Apache PDFBox 3.0.8, police Noto Sans incorporée (ST-08 bis) | Accepté |
| [0029](0029-aide-contextuelle-contenu-editeur-et-complement-du-tenant.md) | Aide contextuelle : contenu de l'éditeur dans les ressources du client, complément du tenant en configuration (MT-11) | Accepté |
| [0030](0030-reception-hl7-par-mllp.md) | Réception HL7 par MLLP : un écouteur par connecteur, tenant fixé par l'exploitant, accusés en mode original (ST-15) | Accepté |
| [0031](0031-archivage-dans-un-schema-dedie.md) | Archivage des données échues dans un schéma dédié, disposition clinique approuvée (MT-08 c) | Accepté |
| [0032](0032-profil-demographique-du-sejour.md) | Profil démographique du séjour figé à l'admission : code de sexe reçu et âge, jamais la naissance (ST-20) | Accepté |
| [0033](0033-ventilation-par-intervention.md) | Ventilation des taux par intervention : chirurgien et type saisis, cas attribué à l'intervention des 30 jours précédents (ST-21) | Accepté |
| [0034](0034-module-mortalite.md) | Décès du patient dans un module `mortalite` ; rapport croisant portages et cas des 30 jours par ports publiés (ST-22) | Accepté |
| [0035](0035-alerte-sur-complication.md) | Alerte sur complication : formulaires désignés, événement de domaine et boîte d'envoi (ST-23) | Accepté |
| [0036](0036-fournisseur-identite-par-tenant.md) | Fournisseur d'identité OIDC par tenant, tenant déduit de l'émetteur (MT-12) | Accepté |
| [0037](0037-attribution-par-une-autre-personne.md) | Un rôle est attribué par une autre personne, sauf au démarrage du tenant (E-01) | Accepté |
| [0038](0038-statut-porteur-vers-l-admission.md) | Statut de porteur renvoyé au système d'admission par la boîte d'envoi (A.4.3) | Accepté |
| [0039](0039-persistance-portable-entre-sgbd.md) | Persistance portable : PostgreSQL au dépôt, SQL Server ou Oracle après adjudication (D-4) | Accepté |
| [0040](0040-nom-du-patient-chiffre.md) | Nom du patient chiffré, recherche par empreinte du nom complet (D-5) | Accepté |
| [0041](0041-fusion-de-dossiers-sans-deplacement.md) | Fusion de dossiers patient appliquée automatiquement, par chaînage et sans déplacement | Accepté |
| [0042](0042-journalisation-vers-le-siem.md) | Journalisation acheminée vers le SIEM par le collecteur de l'hébergement | Accepté |
| 0043 | Numéro non attribué (réservé puis abandonné ; aucune décision ne le porte) | — |
| [0044](0044-deces-recu-de-l-adt-et-priorite-sur-la-saisie.md) | Décès reçu de l'ADT (PID-29, PID-30, PV1-36) : l'ADT fait foi pour la date, la saisie pour la cause, provenance tracée (ST-34) | Accepté |
| [0045](0045-jeu-de-definitions-de-reference.md) | Jeu de définitions de référence livré par l'éditeur, importé en brouillons | Accepté |
| [0046](0046-chirurgien-designe-par-le-referentiel.md) | Chirurgien d'une intervention désigné par une valeur du référentiel du tenant (rôle exposition.chirurgien), nom lu à la lecture, jamais conservé ni exporté (ST-37) | Accepté |
| [0047](0047-vue-consolidee-par-port-d-equivalences.md) | Vue consolidée d'un dossier survivant par un port publié d'équivalences de dossiers (patient), lu par chaque module ; dossier d'origine porté par chaque élément (ST-38 b) | Accepté |
| 0048 | Numéro réservé : les normes Vina d'origine citent « ADR 0048 » pour la journalisation (voir la note ci-dessous) | — |
| [0049](0049-extraction-excel-par-api-plutot-qu-odbc.md) | B.2.5 : extraction vers Excel et Power BI par un flux de l'API et une clé personnelle journalisée, plutôt que par un lien ODBC sur la base (ST-43, ST-45) | Accepté (sous réserve de Q-95) |
| [0050](0050-reprise-du-systeme-maison-par-gabarit.md) | Reprise du système maison par gabarit CSV ou description des colonnes, dans `integration` ; écriture par le port publié du module propriétaire (`alerte.RepriseDePortages`), idempotence métier, profondeur de deux ans (ST-47) | Accepté (sous réserve de Q-104, Q-105) |
| [0051](0051-actes-recus-par-pr1-en-expositions.md) | Actes reçus par interface (`BAR^P12`, segment `PR1`) traduits en expositions par les correspondances du tenant (ST-46, C-52, C-79) | Accepté (sous réserve de Q-101 et Q-102) |
| [0052](0052-services-auxiliaires-des-gestionnaires.md) | Services auxiliaires des gestionnaires rangés dans `commande/gestionnaire`, réservés aux gestionnaires (règle ArchUnit) | Accepté |
| [0053](0053-origine-reprise-du-cas-de-surveillance.md) | Origine « reprise » du cas de surveillance : cas repris dans son état historique, sans décision, sans événement, ni alerte ni transmission, non corrigeable (ST-49) | Accepté (sous réserve de Q-104, Q-105) |
| [0054](0054-rendez-vous-siu-dans-le-parcours.md) | Rendez-vous eRDV (HL7 SIU) tenus par `parcours`, à signaler décidé par `integration` (portage ou précaution), un avis par version (ST-51) | Accepté (sous réserve de Q-116) |
| [0055](0055-defi-anti-robot-a-la-connexion.md) | B.10.19 : défi anti-robot par preuve de travail sur le formulaire de connexion Keycloak (authentificateur et thème « pci » maison, sans service tiers, sans casse-tête — WCAG 2.2, 3.3.8) ; précise l'ADR 0026 pour le CAPTCHA (ST-55) | Accepté (sous réserve de Q-65) |
| [0056](0056-compression-des-seules-ressources-statiques.md) | Réseau étendu (B.11.1) : compression nginx des seules ressources statiques (pas de l'API ni du fournisseur d'identité, BREACH), budget d'écran mesuré sous lien simulé (150 ms, 10 Mb/s) | Accepté |
| [0057](0057-chaine-de-livraison-par-paliers.md) | Chaîne de livraison : orchestrateur GitHub Actions, une étape par fichier, images par empreinte, dev sur OVH (retour arrière automatique), preprod et prod sur Azure (reportés) | Accepté |
| [0058](0058-palier-de-demonstration-ovh.md) | Palier de démonstration OVH : royaumes Keycloak versionnés (console, organisation fictive) aux mots de passe tirés sur le serveur, amorçage idempotent, sous-domaine qui choisit le fournisseur | Accepté |
| [0059](0059-deconnexion-du-fournisseur-identite.md) | Déconnexion du fournisseur d'identité (RP-Initiated Logout par POST) à toute fermeture de la session de l'application ; CSP `form-action` alignée sur `connect-src` | Accepté |
| [0060](0060-billets-de-soutien-envoyes-a-l-editeur.md) | Billets de soutien envoyés à l'éditeur avec consentement : portée plateforme ouverte aux seules tables du module `soutien`, capture chiffrée par tenant, consultation consignée et visible du demandeur | Accepté |
| [0061](0061-import-partiel-des-royaumes-a-chaque-deploiement.md) | Royaumes de démonstration importés en partie à chaque déploiement, sans écraser l'existant ; secrets manquants ajoutés au `.env` ; rôles nouveaux rendus aux comptes existants (amende l'ADR 0058) | Accepté |
| [0062](0062-redefinition-des-roles-par-une-autre-personne.md) | Un rôle est redéfini ou retiré par une personne qui ne le détient pas ; retrait seulement sans attribution (ST-69) | Accepté |
| [0063](0063-sql-server-moteur-de-livraison.md) | SQL Server 2022 moteur de livraison (addenda 05, E-121) ; édition Developer en conteneur pour l'éditeur ; révise l'ADR 0039 (ST-70) | Accepté (moteur) |
| [0064](0064-acces-odbc-schema-de-rapports-desidentifie.md) | Accès ODBC en lecture à un schéma de rapports dé-identifié, compte par tenant (B.2.5, E-118, E-119) ; révise l'ADR 0049 (ST-74) | Accepté |
| [0065](0065-second-facteur-obligatoire-a-la-connexion.md) | Second facteur (TOTP) obligatoire dans le flux de connexion Keycloak (E-143, ST-73) | Accepté |
| [0066](0066-socle-de-l-image-keycloak-reconstruit.md) | Socle de l'image du fournisseur d'identité reconstruit sur UBI 9 à jour (glibc corrigée) plutôt qu'exempter la porte Trivy ; distribution Keycloak officielle épinglée | Accepté |
| [0067](0067-schema-et-isolation-sur-sql-server.md) | Changelog SQL Server distinct (état atteint par module), correspondance des types (tableau → XML Hibernate), politiques de sécurité par module, comptes propriétaire et application, effacement du contexte à l'emprunt | Accepté |
| [0068](0068-rejeu-des-victimes-d-interblocage.md) | Rejeu de toute commande, requête et authentification victime d'un interblocage ou d'une première écriture simultanée (unicité), à la frontière extérieure, tant qu'aucune écriture de la tentative n'est validée (5 tentatives) | Accepté |
| [0069](0069-verrouillage-optimiste-par-version-de-ligne.md) | Verrouillage optimiste par version de ligne (`@Version`) tenue par l'infrastructure : la version lue au début du geste est comparée à l'écriture ; la perdante est rejouée, sinon 409 `commun.concurrence.modification-concurrente` | Accepté |
| [0070](0070-configuration-spring-declarative-hors-mutation.md) | Classes de configuration Spring purement déclaratives (aucun mutant tué, câblage vérifié au démarrage du contexte) exclues de PIT nommément ; les onze classes à logique restent mutées | Accepté |

**Correspondance avec les normes de l'équipe.** Les [normes de développement](../normes/04-normes-de-developpement.md) sont communes
aux produits Vina et citent des ADR de la plateforme d'origine : « ADR 0025 » (une responsabilité = un paquet) correspond ici à
l'[ADR 0002](0002-ddd-clean-architecture-paquets.md) ; « ADR 0048 » (journalisation) et « ADR 0011 » (journal d'audit) sont
appliqués tels que décrits dans les normes §3.4 et dans l'[architecture logicielle §8](../architecture/02-architecture-logicielle.md#8-journalisation-audit-et-erreurs).
