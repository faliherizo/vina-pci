# ST-42 — Persistance portable (PostgreSQL au dépôt, SQL Server ou Oracle après adjudication)

| Épopée | Modules | Exigences |
|---|---|---|
| Socle technique | `commun` (infrastructure : propriétés, isolation, dialecte), tests de conventions | B.6.2, B.6.3 ; addenda 03, réponse 54 ; décision D-4 |

## Récit
En tant qu'éditeur, je veux que la plateforme fonctionne sur PostgreSQL au dépôt et puisse être portée sur SQL Server 2022+ ou
Oracle 19c+ si Santé Québec l'exige après adjudication, sans réécrire le code métier, afin de répondre à B.6.3 sans retarder l'offre.

## Validation au regard du besoin
- **Réponse 54 (addenda 03)** : Santé Québec « préconise » SQL Server 2022+ ou Oracle 19c+.
- **D-4 (utilisateur, 4 décembre 2026)** : PostgreSQL au dépôt, migration si le contrat est gagné ; Spring Data et Liquibase ;
  configuration du SGBD adaptable à l'un des trois moteurs.

## Règles vérifiables
| ID | Règle | Test |
|---|---|---|
| R-1 | Le moteur est choisi par `pci.sgbd.moteur` (PostgreSQL par défaut). | `CoherenceSgbdTest.doitRetenirPostgresqlParDefaut` |
| R-2 | Un moteur déclaré qui ne correspond pas à l'URL de connexion empêche le démarrage. | `CoherenceSgbdTest.doitRefuserUnMoteurQuiNeCorrespondPasALUrl`, `doitAccepterLUrlDuMoteurDeclare`, `doitRefuserUneUrlAbsente` |
| R-3 | Les variables d'isolation sont déclarées par le port `ContexteSession`, visibles dans la transaction et oubliées après. | `ContexteSessionContrat` (exécuté par `ContexteSessionPostgresqlTest`), `PorteeLocataireTest` |
| R-4 | Aucun nouveau fichier ne contient de SQL propre à PostgreSQL ni de `JdbcClient` hors du paquet du dialecte ; un fichier migré sort de la dette. | `PortabiliteSgbdTest` |
| R-5 | Le changelog Liquibase est désigné par configuration (`PCI_LIQUIBASE_CHANGELOG`). | Configuration (`application.yml`) |

## Hors périmètre (après adjudication, ADR 0039)
Changelog et politiques d'isolation de SQL Server ou d'Oracle, implémentation de `ContexteSession` pour ces moteurs, migration des
34 fichiers de SQL natif et des 40 adaptateurs `JdbcClient` recensés (stories techniques par module).

## Statut
Livrée le 4 décembre 2026 (socle) ; la migration des modules livrés suit, module par module.
