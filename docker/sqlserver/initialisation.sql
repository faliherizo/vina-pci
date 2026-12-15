-- ST-70 b (ADR 0063, ADR 0067) : base et connexions de la plateforme sur SQL Server, l'équivalent de
-- docker/postgres/initdb/01-roles-applicatifs.sql. Exécuté par sqlcmd (service sqlserver-initialisation) avec le compte sa ; les mots
-- de passe viennent des variables d'environnement PCI_DB_PROPRIETAIRE_MOT_DE_PASSE et PCI_DB_MOT_DE_PASSE (variables de script
-- sqlcmd), jamais du dépôt. Idempotent : chaque objet n'est créé que s'il manque.
--
-- - pci_proprietaire : membre de db_owner, seul à migrer (Liquibase) et à poser les politiques de sécurité ;
-- - pci_application : l'API, sans autre droit que ceux que les changesets lui accordent objet par objet ; il ne peut ni modifier
--   ni désactiver une politique de sécurité (équivalent du rôle PostgreSQL non propriétaire soumis à la RLS forcée).
--
-- Collation sensible à la casse et aux accents, en UTF-8 : mêmes comparaisons et mêmes contraintes d'unicité que PostgreSQL
-- (un code « ABC » diffère de « abc »), texte multilingue en VARCHAR. Lecture validée par instantané (READ_COMMITTED_SNAPSHOT) :
-- une lecture n'attend pas une écriture, comme sous le MVCC de PostgreSQL. Isolation SNAPSHOT permise (ST-70 d) : l'export de
-- portabilité lit toute la base dans un même instantané, l'équivalent du REPEATABLE READ de PostgreSQL (InstantaneLectureSqlServer).
IF DB_ID(N'pci') IS NULL
    CREATE DATABASE pci COLLATE French_100_CS_AS_SC_UTF8;
GO
ALTER DATABASE pci SET READ_COMMITTED_SNAPSHOT ON WITH ROLLBACK IMMEDIATE;
GO
ALTER DATABASE pci SET ALLOW_SNAPSHOT_ISOLATION ON;
GO
-- Base partiellement contenue (ST-70 d, ADR 0064) : un compte ODBC en mode MOT_DE_PASSE est un utilisateur de la base, sans
-- connexion au niveau de l'instance ; il n'atteint que cette base. Azure SQL Database l'admet d'office ; le mode ENTRA n'en a pas
-- besoin.
EXEC sp_configure N'contained database authentication', 1;
RECONFIGURE;
GO
IF (SELECT containment FROM sys.databases WHERE name = N'pci') = 0
    ALTER DATABASE pci SET CONTAINMENT = PARTIAL WITH ROLLBACK IMMEDIATE;
GO
IF SUSER_ID(N'pci_proprietaire') IS NULL
    CREATE LOGIN pci_proprietaire WITH PASSWORD = N'$(PCI_DB_PROPRIETAIRE_MOT_DE_PASSE)', DEFAULT_DATABASE = pci;
IF SUSER_ID(N'pci_application') IS NULL
    CREATE LOGIN pci_application WITH PASSWORD = N'$(PCI_DB_MOT_DE_PASSE)', DEFAULT_DATABASE = pci;
GO
USE pci;
GO
IF USER_ID(N'pci_proprietaire') IS NULL
    CREATE USER pci_proprietaire FOR LOGIN pci_proprietaire;
IF IS_ROLEMEMBER(N'db_owner', N'pci_proprietaire') = 0
    ALTER ROLE db_owner ADD MEMBER pci_proprietaire;
IF USER_ID(N'pci_application') IS NULL
    CREATE USER pci_application FOR LOGIN pci_application;
GO
