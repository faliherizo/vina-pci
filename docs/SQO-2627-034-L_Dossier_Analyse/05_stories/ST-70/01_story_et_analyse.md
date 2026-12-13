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
| CA-3 | `ContexteSessionSqlServer` déclare le tenant pour la transaction ; une lecture hors transaction ou d'un autre tenant ne voit rien ; contrat identique à PostgreSQL. | `ContexteSessionSqlServerTest` (suite `ContexteSessionContrat`, Testcontainers) |

## Statut
À réaliser. La portée démontrée au dépôt du 22 décembre est une décision de la direction (ADR 0063, Conséquences).
