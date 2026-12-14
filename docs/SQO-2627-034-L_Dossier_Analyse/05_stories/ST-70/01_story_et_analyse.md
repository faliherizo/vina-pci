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
| **ST-70 b** | Changelog SQL Server du socle (`commun`, `referentiel`, `locataire`, `identite`, `audit`, `organisation`) avec prédicats de sécurité ; démarrage de l'API sur SQL Server ; connexion et console. | Intégration de ces modules sur SQL Server ; `ResidenceTest` |
| **ST-70 c…** | Un lot par groupe de modules : adaptateurs `JdbcClient` et SQL natif migrés vers des **dépôts Spring Data JPA** (méthodes dérivées, JPQL, `Pageable` ; exigence de l'utilisateur du 13 décembre 2026), changelog et prédicats ; la dette diminue à chaque lot. | Intégration du module sur SQL Server ; cliquet |
| **ST-70 z** | Pile conteneurisée et E2E sur SQL Server ; démonstration ; réponse B.6.3. | E2E complets sur SQL Server (de nuit) |

## Critères d'acceptation (ST-70 a)
| ID | Critère | Test |
|---|---|---|
| CA-1 | `docker compose --profile sqlserver up -d sqlserver` démarre SQL Server 2022 édition Developer sur un port local réservé ; le mot de passe `sa` vient de `.env`, jamais du dépôt. | Vérification manuelle documentée |
| CA-2 | `pci.sgbd.moteur=sqlserver` avec une URL `jdbc:sqlserver:` démarre ; une URL d'un autre moteur fait échouer le démarrage. | `CoherenceSgbdTest` |
| CA-3 | `ContexteSessionSqlServer` déclare le tenant pour la transaction réelle et l'efface avant sa fin (validation, annulation, erreur SQL, transaction imbriquée) ; aucune déclaration sans transaction réelle ; contrat identique à PostgreSQL. La clause « un autre tenant ne voit rien » exige les prédicats de sécurité : **reportée à ST-70 b**. | `ContexteSessionSqlServerTest` (suite `ContexteSessionContrat`, Testcontainers, pools Hikari réels) |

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
- **ST-70 b et suivants à réaliser** : changelog SQL Server et prédicats de sécurité, démarrage de l'API, migration des adaptateurs
  `JdbcClient` vers Spring Data JPA par lots. La portée démontrée au dépôt du 22 décembre est une décision de la direction (ADR 0063,
  Conséquences).
