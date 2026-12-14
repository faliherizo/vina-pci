# ST-70 — SQL Server 2022, moteur de livraison

| Épopée | Modules | Exigences |
|---|---|---|
| Plateforme technique | `commun` (dialecte, `ContexteSession`), tous les modules (changelogs, dette de portabilité) | Réponse **E-121** (addenda 05) ; B.6.1, B.6.3 ; [ADR 0063](../../../adr/0063-sql-server-moteur-de-livraison.md) |

## Récit
En tant que Santé Québec Outaouais, je veux que la plateforme fonctionne sur SQL Server, seul moteur (avec Oracle) admis par
l'établissement, afin d'héberger et d'exploiter la base sur mes serveurs avec mes licences.

## Validation au regard du besoin
- **E-121** : « Seuls les SGBD SQL Serveur et Oracle sont acceptés. » B.6.3 est obligatoire. L'ADR 0039 (PostgreSQL au dépôt) est
  révisé par l'ADR 0063.
- Environnements de l'éditeur : SQL Server 2022 **édition Developer** en conteneur (demande de l'utilisateur, 13 décembre 2026) ;
  production chez l'organisme sur sa licence Standard.

## Découpage
| Lot | Contenu | Preuve |
|---|---|---|
| **ST-70 a** | Service `sqlserver` (édition Developer) dans `docker-compose.yml` ; pilote `mssql-jdbc` ; `CoherenceSgbd` accepte `jdbc:sqlserver:` ; `ContexteSessionSqlServer` (`sp_set_session_context`) ; suite `ContexteSessionContrat` sur SQL Server (Testcontainers) ; profil Maven `sqlserver`. | Contrat vert sur les deux moteurs |
| **ST-70 b** | Changelog SQL Server du socle (`locataire`/`plateforme`, `organisation`, `identite`, `referentiel`, `audit`) avec politiques de sécurité ; base et connexions (`pci_proprietaire`, `pci_application`) ; effacement du contexte à l'emprunt ; entités JPA du socle validées contre ce schéma ([ADR 0067](../../../adr/0067-schema-et-isolation-sur-sql-server.md)). | `SchemaSocleSqlServerTest`, `EntitesJpaSqlServerTest`, `SourceEffacantLeContexteTest` |
| **ST-70 c** | Module `locataire` : adaptateurs `JdbcClient` migrés vers Spring Data JPA ; données `demo` du socle ; **démarrage de l'API sur SQL Server**, connexion et console. | Contrats des adaptateurs sur les deux moteurs ; démarrage |
| **ST-70 d…** | Un lot par groupe de modules : adaptateurs `JdbcClient` et SQL natif migrés vers des **dépôts Spring Data JPA** (méthodes dérivées, JPQL, `Pageable` ; exigence de l'utilisateur du 13 décembre 2026), changelog et prédicats ; la dette diminue à chaque lot. | Intégration du module sur SQL Server ; cliquet |
| **ST-70 z** | Pile conteneurisée et E2E sur SQL Server ; démonstration ; réponse B.6.3. | E2E complets sur SQL Server (de nuit) |

## Critères d'acceptation (ST-70 a)
| ID | Critère | Test |
|---|---|---|
| CA-1 | `docker compose --profile sqlserver up -d sqlserver` démarre SQL Server 2022 édition Developer sur un port local réservé ; le mot de passe `sa` vient de `.env`, jamais du dépôt. | Vérification manuelle documentée |
| CA-2 | `pci.sgbd.moteur=sqlserver` avec une URL `jdbc:sqlserver:` démarre ; une URL d'un autre moteur fait échouer le démarrage. | `CoherenceSgbdTest` |
| CA-3 | `ContexteSessionSqlServer` déclare le tenant pour la transaction réelle et l'efface avant sa fin (validation, annulation, erreur SQL, transaction imbriquée) ; aucune déclaration sans transaction réelle ; contrat identique à PostgreSQL. La clause « un autre tenant ne voit rien » exige les prédicats de sécurité : **reportée à ST-70 b**. | `ContexteSessionSqlServerTest` (suite `ContexteSessionContrat`, Testcontainers, pools Hikari réels) |

## Critères d'acceptation (ST-70 b)
| ID | Critère | Test |
|---|---|---|
| CA-4 | Liquibase applique le changelog SQL Server du socle avec `pci_proprietaire`, sur une base créée par `docker/sqlserver/initialisation.sql` (idempotent). | `BaseSqlServer` (préparation de chaque essai), vérification Compose documentée |
| CA-5 | Toute table de SQL Server porte un filtre de sécurité actif ; toute table portant `locataire_id`, en plus, un blocage à l'insertion et à la mise à jour. | `SchemaSocleSqlServerTest` (inspection du catalogue) |
| CA-6 | Un tenant ne voit ni n'écrit les lignes d'un autre ; sans tenant déclaré, rien n'est visible ; le registre, l'offre et la portée plateforme se comportent comme sur PostgreSQL (reprend la clause de CA-3). | `SchemaSocleSqlServerTest` |
| CA-7 | `pci_application` ne peut ni désactiver une politique ni effacer la preuve des consultations. | `SchemaSocleSqlServerTest` |
| CA-8 | La destruction d'un tenant exige la portée plateforme et un tenant suspendu, détruit ses données selon les clés étrangères, épargne les autres tenants, renvoie le décompte. | `SchemaSocleSqlServerTest` |
| CA-9 | Une connexion rendue au pool avec un contexte en ressort sans lui ; un effacement en échec rend la connexion et propage l'erreur. | `SourceEffacantLeContexteTest`, `ContexteEffaceALEmpruntTest` |
| CA-10 | Les entités JPA de `locataire`, `identite`, `referentiel` et `audit` sont validées par Hibernate contre le schéma SQL Server. | `EntitesJpaSqlServerTest` |

## Conception (ST-70 a)
- **Service `sqlserver`** (profil Compose `sqlserver`, conteneur `pci-sqlserver`) : SQL Server 2022 16.0.4315.2 épinglé par empreinte
  (même image que le test), `MSSQL_PID=Developer`, port **127.0.0.1:14333** (1433 et 49875 sont pris par d'autres projets du poste),
  volume `pci-sqlserver-donnees`, contrôle de santé par `sqlcmd` (mot de passe par `SQLCMDPASSWORD`, jamais en argument). Mot de passe
  `sa` : `PCI_SQLSERVER_MDP_SA` dans `.env` (ignoré par git) ; sans lui, SQL Server refuse de démarrer. Comme pour Keycloak, il n'est lu
  qu'au **premier** démarrage : le changer ensuite exige `ALTER LOGIN` ou un volume neuf.
- **Pilote** `com.microsoft.sqlserver:mssql-jdbc` (version gérée par Spring Boot, portée `runtime`) ; Testcontainers
  `testcontainers-mssqlserver` pour les essais.
- **`ContexteSessionSqlServer`** (`commun.infrastructure.sgbd.sqlserver`, actif si `pci.sgbd.moteur=sqlserver`) :
  `sp_set_session_context` sous les clés `app.locataire_id` et `app.portee`, lues par les prédicats de sécurité (`SESSION_CONTEXT`).
  Le contexte SQL Server vit autant que la **connexion**, pas que la transaction : les deux clés sont effacées avant la fin de la
  transaction (une synchronisation `beforeCompletion` par transaction, validation comme annulation), et toute déclaration sans
  transaction **réelle** est refusée (sous `SUPPORTS`, la connexion serait rendue au pool avant l'effacement). Sans cela, une connexion
  rendue au pool porterait le tenant précédent.
- **Limite connue, à lever en ST-70 b** : Spring journalise sans la propager une exception levée dans `beforeCompletion` ; un effacement
  en échec laisserait le tenant sur la connexion. Seconde défense prévue : effacer les deux clés **à l'emprunt** de chaque connexion
  (`DelegatingDataSource` du dialecte SQL Server), en plus de l'effacement en fin de transaction.
- **Cliquet de portabilité** : l'inventaire du SQL natif exempte désormais le paquet de dialecte de **chaque moteur connu**
  (`commun/infrastructure/sgbd/{postgresql,sqlserver,oracle}/`, liste tirée de `ProprietesSgbd.Moteur`), conformément à la règle 6 ter ;
  aucun autre sous-paquet de `sgbd` n'est exempté.
- `CoherenceSgbd` acceptait déjà `jdbc:sqlserver:` (CA-2, `CoherenceSgbdTest`) ; le démarrage réel du contexte Spring sur SQL Server
  est démontré en ST-70 b (changelog requis).
- Pas de profil Maven `sqlserver` : le contrat SQL Server tourne dans la construction ordinaire (≈ 10 s de démarrage du conteneur), ce qui
  garde `ContexteSessionSqlServer` sous la porte de couverture par classe. Le profil viendra avec le démarrage de l'API sur SQL Server
  (ST-70 b).

## Statut
- **ST-70 a réalisé** (13 décembre 2026) :
  - CA-1 vérifié : `docker compose --profile sqlserver up -d --wait sqlserver` → conteneur sain, « Developer Edition (64-bit) »,
    16.0.4315.2, sur 127.0.0.1:14333, mot de passe tiré au hasard hors du dépôt.
  - CA-2 : `CoherenceSgbdTest` 4/4.
  - CA-3 (hors clause « autre tenant », reportée) : `ContexteSessionSqlServerTest` 8/8 contre SQL Server 2022 réel. Le contrat
    `ContexteSessionContrat`, partagé avec PostgreSQL, tourne sur un pool Hikari d'une connexion, reprise d'une transaction à l'autre.
    S'y ajoutent :
    - l'annulation volontaire ;
    - la transaction condamnée par une erreur SQL sous `XACT_ABORT` ;
    - plusieurs déclarations dans une même transaction ;
    - `REQUIRES_NEW` sur un pool de deux connexions, toutes deux lues après coup ;
    - le refus sous `SUPPORTS` et hors transaction.
  - Revue `gardien-architecture` : points corrigés (garde de transaction réelle, effacement unique des deux clés, exemption fermée, image
    épinglée, mot de passe hors de la ligne de commande, CA-3 reformulé).
- **Pour ST-70 b** :
  - l'API se connecte par un login applicatif dédié, jamais `sa`, sans droit sur les politiques de sécurité (équivalent du rôle
    `pci_application` soumis à la RLS) ;
  - `mssql-jdbc` entre dans l'artefact de production : à suivre dans l'inventaire des dépendances (SBOM, Trivy).
- **ST-70 b réalisé** (13 décembre 2026, [ADR 0067](../../../adr/0067-schema-et-isolation-sur-sql-server.md)) :
  - changelog `db/sqlserver/` (schéma `securite` des prédicats, puis `locataire`/`plateforme`, `organisation`, `identite`,
    `referentiel`, `audit`) : 29 changesets, 5 politiques, 72 prédicats ;
  - `docker/sqlserver/initialisation.sql` et service Compose `sqlserver-initialisation` (vérifié dans un projet Compose jetable,
    sortie 0, rejoué sans erreur) ;
  - `ContexteEffaceALEmprunt` / `SourceEffacantLeContexte` : la seconde défense annoncée en ST-70 a ;
  - essais sur SQL Server 2022 réel, conteneur partagé (`BaseSqlServer`) : `SchemaSocleSqlServerTest` 22,
    `EntitesJpaSqlServerTest` 4, `SourceEffacantLeContexteTest` 4, `ContexteEffaceALEmpruntTest` 3, `ContexteSessionSqlServerTest` 8 ;
  - écarts au schéma PostgreSQL consignés dans l'ADR 0067 (tableaux en XML, colonne calculée pour les index sur expression, clé
    « émetteur sinon tenant », `CHAR` → `VARCHAR` contrôlé).
- **ST-70 c, première partie, réalisée** (14 décembre 2026) :
  - les 9 adaptateurs `JdbcClient` du module `locataire` passent en Spring Data JPA : entité `LocataireJpa`, dépôt `LocataireDepot`
    en JPQL et méthodes dérivées ; `LocataireSql` supprimé, requêtes natives d'`OffreDepot` réécrites en JPQL ; la dette de
    portabilité perd 10 entrées ;
  - colonnes dérivées du fournisseur d'identité (changesets `locataire:011` et `sqlserver-010`) ; `ViolationUnicite` reconnaît
    SQL Server ; `ContexteSessionSqlServer` écrit les entités en attente avant d'effacer le contexte ([ADR 0067](../../../adr/0067-schema-et-isolation-sur-sql-server.md), Conséquences) ;
  - **l'API complète démarre sur SQL Server** (`IntegrationSqlServer` : rôle applicatif, politiques de sécurité, adresse JDBC de
    production) et les contrats du module y passent : registre, console (recherche, filtre, pagination), accès fonctionnel,
    destruction, fournisseur d'identité, lectures dans la portée du tenant, soit 25 essais, en plus des mêmes contrats sur PostgreSQL.
- **ST-70 c, deuxième partie, réalisée** (14 décembre 2026) : modules `organisation`, `referentiel` et `audit` en Spring Data JPA,
  sans `JdbcClient` ni SQL propre à PostgreSQL ; la dette de portabilité perd 22 entrées.
  - nouvelles suites de contrat, exécutées sur PostgreSQL **et** SQL Server : lecture des installations, lecture des catalogues
    (pagination, filtre de date, résolution d'un code source), lecture des types d'identifiant, consultations sensibles ; les
    contrats d'écriture existants (installations, paramètres, catalogues, types, désignations, journal) passent aussi sur SQL Server ;
  - tête du journal créée par la clause de conflit de Hibernate ; attestation d'isolement lue par dialecte, le login SQL Server
    recevant `VIEW DEFINITION` sur chaque politique ([ADR 0067](../../../adr/0067-schema-et-isolation-sur-sql-server.md), Conséquences) ;
  - l'essai de l'attestation sur SQL Server a révélé qu'elle aurait déclaré toutes les tables non isolées, faute de droit de lecture
    des politiques : corrigé avant toute démonstration.
- **ST-70 c, troisième partie, réalisée** (14 décembre 2026) : données FICTIVES de démonstration du socle sur SQL Server.
  - `db/sqlserver/<module>/demo.sql` (contexte `demo`) pour `locataire`, `organisation`, `identite` et `referentiel` : état final
    des changesets `demo` PostgreSQL des mêmes modules, appliqués sur une base jetable puis relus ; chaque insertion pose le contexte
    de session du tenant (ou la portée plateforme pour le registre), et chaque annulation aussi, faute de quoi les prédicats en échec
    fermé ne laisseraient rien supprimer ;
  - la base des essais SQL Server migre désormais avec le contexte `test`, comme PostgreSQL ; `DonneesDemonstrationSqlServerTest`
    applique le contexte `demo`, vérifie registre, accents, profils, catalogues et isolement entre les deux tenants, puis l'annule ;
  - vérifié à la main : API du profil local démarrée sur SQL Server 2022 (conteneur `sqlserver`, port 8095) ; session de
    démonstration ouverte, installations, types, paramètres, rôles, catalogues et console plateforme (registre des tenants)
    servis sans erreur.
- **ST-70 c, reste** : les écrans des modules non encore migrés échouent sur SQL Server (tables absentes) : le client complet sur
  SQL Server attend ST-70 d et suivants.
- **ST-70 d, premier lot, réalisé** (14 décembre 2026) : les 12 insertions natives à clause de conflit (ligne de paramètres
  d'un tenant de `alerte`, `configuration`, `eclosion`, `evenement`, `exposition`, `laboratoire`, `notification`, `precaution`,
  `retention`, `surveillance`, `transmission` ; seuils de `incident`) passent par la clause de conflit de Hibernate (Criteria) :
  `LigneDuTenant.creerSiAbsente` lit l'attribut identifiant dans le métamodèle ; les seuils sont remplacés par
  `onConflictDoUpdate`. Le contrat `LigneDuTenantContrat` s'exécute sur PostgreSQL et SQL Server ; la dette de portabilité perd
  12 entrées (reste : 14 fichiers de SQL natif, 15 adaptateurs `JdbcClient`).
- **ST-70 d, lots suivants** : un module ou un groupe de modules par lot, suivis dans la
  [feuille de route](02_feuille_de_route_st70d.md) ; lot 2 (`patient`) réalisé le 14 décembre 2026. La portée démontrée au dépôt du
  22 décembre est une décision de la direction (ADR 0063, Conséquences).
