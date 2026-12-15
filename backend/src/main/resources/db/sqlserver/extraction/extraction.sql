--liquibase formatted sql

--changeset pci:extraction:sqlserver-001-schema-extraction splitStatements:false
-- ST-70 d (ADR 0067, ADR 0064) : clés d'extraction (ST-45) et accès ODBC en lecture à un schéma de rapports dé-identifié (ST-74),
-- état atteint sur PostgreSQL par pci:extraction:001 à 008. Sur SQL Server, un compte ODBC est un utilisateur contenu de la base
-- (base partiellement contenue, ADR 0064) membre du rôle pci_odbc : il ne lit que les vues du schéma rapports.
CREATE SCHEMA extraction;
--rollback DROP SCHEMA extraction;

--changeset pci:extraction:sqlserver-002-schema-rapports-interne splitStatements:false
CREATE SCHEMA rapports_interne;
--rollback DROP SCHEMA rapports_interne;

--changeset pci:extraction:sqlserver-003-schema-rapports splitStatements:false
CREATE SCHEMA rapports;
--rollback DROP SCHEMA rapports;

--changeset pci:extraction:sqlserver-004-role-odbc
-- Rôle de base des comptes ODBC : lecture des vues, rien d'autre.
CREATE ROLE pci_odbc;
--rollback DROP ROLE pci_odbc;

--changeset pci:extraction:sqlserver-005-tables
CREATE TABLE extraction.cle_extraction (
    locataire_id         UNIQUEIDENTIFIER  NOT NULL,
    id                   UNIQUEIDENTIFIER  NOT NULL,
    proprietaire         VARCHAR(255)      NOT NULL,
    libelle              VARCHAR(80)       NOT NULL,
    empreinte            VARCHAR(64)       NOT NULL,
    emise_le             DATETIMEOFFSET(6) NOT NULL,
    expire_le            DATETIMEOFFSET(6) NOT NULL,
    revoquee_le          DATETIMEOFFSET(6),
    derniere_utilisation DATETIMEOFFSET(6),
    CONSTRAINT cle_extraction_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT cle_extraction_validite_ck CHECK (expire_le > emise_le)
);
CREATE INDEX cle_extraction_proprietaire_ix ON extraction.cle_extraction (locataire_id, proprietaire, emise_le DESC);
-- Comptes ODBC et sel de pseudonymisation de chaque tenant, écrits seulement par les procédures de gestion ci-dessous.
-- Deux modes (ADR 0064) : MOT_DE_PASSE, utilisateur contenu nommé odbc_<16 hexadécimaux> ; ENTRA, identité Entra ID existante
-- rattachée par son nom d'utilisateur principal (sans mot de passe géré par la plateforme, MFA et révocation par Entra).
CREATE TABLE rapports_interne.compte_odbc (
    locataire_id UNIQUEIDENTIFIER  NOT NULL,
    nom_role     VARCHAR(128)      NOT NULL,
    libelle      VARCHAR(80)       NOT NULL,
    cree_par     VARCHAR(255)      NOT NULL,
    cree_le      DATETIMEOFFSET(6) NOT NULL,
    renouvele_le DATETIMEOFFSET(6),
    revoque_le   DATETIMEOFFSET(6),
    mode         VARCHAR(20)       NOT NULL CONSTRAINT compte_odbc_mode_df DEFAULT 'MOT_DE_PASSE',
    CONSTRAINT compte_odbc_pk PRIMARY KEY (locataire_id, nom_role),
    CONSTRAINT compte_odbc_role_uk UNIQUE (nom_role),
    CONSTRAINT compte_odbc_nom_ck CHECK ((mode = 'MOT_DE_PASSE' AND LEN(nom_role) = 21 AND nom_role LIKE 'odbc_[0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f]')
        OR (mode = 'ENTRA' AND nom_role LIKE '_%@_%._%' AND nom_role NOT LIKE '%[^A-Za-z0-9.@_-]%'))
);
CREATE TABLE rapports_interne.sel_locataire (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    sel          VARBINARY(32)    NOT NULL,
    CONSTRAINT sel_locataire_pk PRIMARY KEY (locataire_id),
    CONSTRAINT sel_locataire_longueur_ck CHECK (DATALENGTH(sel) = 32)
);
--rollback DROP TABLE rapports_interne.sel_locataire;
--rollback DROP TABLE rapports_interne.compte_odbc;
--rollback DROP TABLE extraction.cle_extraction;

--changeset pci:extraction:sqlserver-006-predicat-compte splitStatements:false
-- Un compte ODBC retrouve sa seule ligne de compte (par son nom d'utilisateur) ; toute autre session, celles du tenant. Le tenant
-- de session d'un compte ODBC est ignoré : il pourrait le déclarer lui-même (sp_set_session_context). Dans une base contenue, les
-- noms du catalogue (USER_NAME) ont la collation du catalogue : la comparaison se fait dans celle de la base.
CREATE FUNCTION securite.predicat_compte_odbc(@locataire_id UNIQUEIDENTIFIER, @nom_role VARCHAR(128))
RETURNS TABLE
WITH SCHEMABINDING
AS
RETURN SELECT 1 AS admis
       WHERE (IS_ROLEMEMBER(N'pci_odbc') = 0 AND @locataire_id = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id'))))
          OR (IS_ROLEMEMBER(N'pci_odbc') = 1 AND @nom_role = USER_NAME() COLLATE DATABASE_DEFAULT);
--rollback DROP FUNCTION securite.predicat_compte_odbc;

--changeset pci:extraction:sqlserver-007-predicat-rapports splitStatements:false
-- Tables lues par les vues de rapports : une session ordinaire voit son tenant de session ; un compte ODBC, le tenant de son compte
-- non révoqué, jamais celui qu'il déclarerait (équivalent des politiques rapports_lecture et rapports_restriction de PostgreSQL).
CREATE FUNCTION securite.predicat_rapports(@locataire_id UNIQUEIDENTIFIER)
RETURNS TABLE
WITH SCHEMABINDING
AS
RETURN SELECT 1 AS admis
       WHERE (IS_ROLEMEMBER(N'pci_odbc') = 0 AND @locataire_id = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id'))))
          OR (IS_ROLEMEMBER(N'pci_odbc') = 1 AND EXISTS (SELECT 1 FROM rapports_interne.compte_odbc c
              WHERE c.nom_role = USER_NAME() COLLATE DATABASE_DEFAULT AND c.revoque_le IS NULL AND c.locataire_id = @locataire_id));
--rollback DROP FUNCTION securite.predicat_rapports;

--changeset pci:extraction:sqlserver-008-isolation splitStatements:false
CREATE SECURITY POLICY extraction.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON extraction.cle_extraction,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON extraction.cle_extraction AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON extraction.cle_extraction AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_compte_odbc(locataire_id, nom_role) ON rapports_interne.compte_odbc,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON rapports_interne.compte_odbc AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON rapports_interne.compte_odbc AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_rapports(locataire_id) ON rapports_interne.sel_locataire,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON rapports_interne.sel_locataire AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON rapports_interne.sel_locataire AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY extraction.isolation;

--changeset pci:extraction:sqlserver-009-rapports-surveillance-cas
ALTER SECURITY POLICY surveillance.isolation ALTER FILTER PREDICATE securite.predicat_rapports(locataire_id) ON surveillance.cas;
--rollback ALTER SECURITY POLICY surveillance.isolation ALTER FILTER PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.cas;

--changeset pci:extraction:sqlserver-010-rapports-surveillance-definition
ALTER SECURITY POLICY surveillance.isolation ALTER FILTER PREDICATE securite.predicat_rapports(locataire_id) ON surveillance.definition;
--rollback ALTER SECURITY POLICY surveillance.isolation ALTER FILTER PREDICATE securite.predicat_locataire(locataire_id) ON surveillance.definition;

--changeset pci:extraction:sqlserver-011-rapports-alerte-portage
ALTER SECURITY POLICY alerte.isolation ALTER FILTER PREDICATE securite.predicat_rapports(locataire_id) ON alerte.portage;
--rollback ALTER SECURITY POLICY alerte.isolation ALTER FILTER PREDICATE securite.predicat_locataire(locataire_id) ON alerte.portage;

--changeset pci:extraction:sqlserver-012-rapports-precaution-precaution
ALTER SECURITY POLICY precaution.isolation ALTER FILTER PREDICATE securite.predicat_rapports(locataire_id) ON precaution.precaution;
--rollback ALTER SECURITY POLICY precaution.isolation ALTER FILTER PREDICATE securite.predicat_locataire(locataire_id) ON precaution.precaution;

--changeset pci:extraction:sqlserver-013-rapports-eclosion-eclosion
ALTER SECURITY POLICY eclosion.isolation ALTER FILTER PREDICATE securite.predicat_rapports(locataire_id) ON eclosion.eclosion;
--rollback ALTER SECURITY POLICY eclosion.isolation ALTER FILTER PREDICATE securite.predicat_locataire(locataire_id) ON eclosion.eclosion;

--changeset pci:extraction:sqlserver-014-rapports-exposition-exposition
ALTER SECURITY POLICY exposition.isolation ALTER FILTER PREDICATE securite.predicat_rapports(locataire_id) ON exposition.exposition;
--rollback ALTER SECURITY POLICY exposition.isolation ALTER FILTER PREDICATE securite.predicat_locataire(locataire_id) ON exposition.exposition;

--changeset pci:extraction:sqlserver-015-rapports-parcours-sejour
ALTER SECURITY POLICY parcours.isolation ALTER FILTER PREDICATE securite.predicat_rapports(locataire_id) ON parcours.sejour;
--rollback ALTER SECURITY POLICY parcours.isolation ALTER FILTER PREDICATE securite.predicat_locataire(locataire_id) ON parcours.sejour;

--changeset pci:extraction:sqlserver-016-rapports-organisation-installation
ALTER SECURITY POLICY organisation.isolation ALTER FILTER PREDICATE securite.predicat_rapports(locataire_id) ON organisation.installation;
--rollback ALTER SECURITY POLICY organisation.isolation ALTER FILTER PREDICATE securite.predicat_locataire(locataire_id) ON organisation.installation;

--changeset pci:extraction:sqlserver-017-rapports-referentiel-valeur_catalogue
ALTER SECURITY POLICY referentiel.isolation ALTER FILTER PREDICATE securite.predicat_rapports(locataire_id) ON referentiel.valeur_catalogue;
--rollback ALTER SECURITY POLICY referentiel.isolation ALTER FILTER PREDICATE securite.predicat_locataire(locataire_id) ON referentiel.valeur_catalogue;

--changeset pci:extraction:sqlserver-018-commentaire-vues
-- Vues dé-identifiées (E-119) : ni nom, ni NAM, ni identifiant d'usager, ni date de naissance, ni texte libre, ni auteur. L'usager est
-- un pseudonyme stable par tenant : SHA-256 du sel secret du tenant suivi de l'identifiant interne en texte (minuscules, UTF-8), la
-- même valeur que sur PostgreSQL. Les vues appartiennent au propriétaire des tables (chaînage de propriété) ; les prédicats de
-- sécurité s'y appliquent avec l'identité du compte ODBC. Contrat de données : une colonne retirée est un changement cassant.
SELECT 1;
--rollback SELECT 1;

--changeset pci:extraction:sqlserver-019-vue-cas splitStatements:false
CREATE VIEW rapports.cas AS
SELECT c.id AS cas_id,
       LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', s.sel + CONVERT(VARBINARY(36), LOWER(CONVERT(VARCHAR(36), c.patient_id)))), 2)) AS usager,
       i.code AS installation,
       d.code AS definition,
       e.code AS etat,
       c.acquisition,
       c.debut,
       c.signale_le,
       c.sejour_id
FROM surveillance.cas c
JOIN rapports_interne.sel_locataire s ON s.locataire_id = c.locataire_id
LEFT JOIN organisation.installation i ON i.locataire_id = c.locataire_id AND i.id = c.installation_id
LEFT JOIN surveillance.definition d ON d.locataire_id = c.locataire_id AND d.id = c.definition_id
LEFT JOIN referentiel.valeur_catalogue e ON e.locataire_id = c.locataire_id AND e.id = c.etat_id;
--rollback DROP VIEW rapports.cas;

--changeset pci:extraction:sqlserver-020-vue-portages splitStatements:false
CREATE VIEW rapports.portages AS
SELECT p.id AS portage_id,
       LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', s.sel + CONVERT(VARBINARY(36), LOWER(CONVERT(VARCHAR(36), p.patient_id)))), 2)) AS usager,
       a.code AS agent,
       p.debut,
       p.fin,
       m.code AS motif_fin,
       p.cas_id
FROM alerte.portage p
JOIN rapports_interne.sel_locataire s ON s.locataire_id = p.locataire_id
LEFT JOIN referentiel.valeur_catalogue a ON a.locataire_id = p.locataire_id AND a.id = p.agent_id
LEFT JOIN referentiel.valeur_catalogue m ON m.locataire_id = p.locataire_id AND m.id = p.motif_fin_id;
--rollback DROP VIEW rapports.portages;

--changeset pci:extraction:sqlserver-021-vue-precautions splitStatements:false
CREATE VIEW rapports.precautions AS
SELECT p.id AS precaution_id,
       LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', s.sel + CONVERT(VARBINARY(36), LOWER(CONVERT(VARCHAR(36), p.patient_id)))), 2)) AS usager,
       i.code AS installation,
       t.code AS type,
       m.code AS motif,
       p.debut,
       p.fin,
       l.code AS motif_levee
FROM precaution.precaution p
JOIN rapports_interne.sel_locataire s ON s.locataire_id = p.locataire_id
LEFT JOIN organisation.installation i ON i.locataire_id = p.locataire_id AND i.id = p.installation_id
LEFT JOIN referentiel.valeur_catalogue t ON t.locataire_id = p.locataire_id AND t.id = p.type_id
LEFT JOIN referentiel.valeur_catalogue m ON m.locataire_id = p.locataire_id AND m.id = p.motif_id
LEFT JOIN referentiel.valeur_catalogue l ON l.locataire_id = p.locataire_id AND l.id = p.motif_levee_id;
--rollback DROP VIEW rapports.precautions;

--changeset pci:extraction:sqlserver-022-vue-eclosions splitStatements:false
CREATE VIEW rapports.eclosions AS
SELECT e.id AS eclosion_id,
       e.numero,
       c.code AS categorie,
       a.code AS agent,
       e.debut,
       e.fin
FROM eclosion.eclosion e
JOIN rapports_interne.sel_locataire s ON s.locataire_id = e.locataire_id
LEFT JOIN referentiel.valeur_catalogue c ON c.locataire_id = e.locataire_id AND c.id = e.categorie_id
LEFT JOIN referentiel.valeur_catalogue a ON a.locataire_id = e.locataire_id AND a.id = e.agent_id;
--rollback DROP VIEW rapports.eclosions;

--changeset pci:extraction:sqlserver-023-vue-expositions splitStatements:false
CREATE VIEW rapports.expositions AS
SELECT x.id AS exposition_id,
       LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', s.sel + CONVERT(VARBINARY(36), LOWER(CONVERT(VARCHAR(36), x.patient_id)))), 2)) AS usager,
       t.code AS type,
       i.code AS installation,
       x.debut,
       x.fin,
       x.provenance
FROM exposition.exposition x
JOIN rapports_interne.sel_locataire s ON s.locataire_id = x.locataire_id
LEFT JOIN referentiel.valeur_catalogue t ON t.locataire_id = x.locataire_id AND t.id = x.type_id
LEFT JOIN organisation.installation i ON i.locataire_id = x.locataire_id AND i.id = x.installation_id;
--rollback DROP VIEW rapports.expositions;

--changeset pci:extraction:sqlserver-024-vue-sejours splitStatements:false
-- Dénominateurs : séjours (jours-présence, admissions) sans numéro de visite.
CREATE VIEW rapports.sejours AS
SELECT j.id AS sejour_id,
       LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', s.sel + CONVERT(VARBINARY(36), LOWER(CONVERT(VARCHAR(36), j.patient_id)))), 2)) AS usager,
       i.code AS installation,
       j.type_admission_code AS type_admission,
       j.admis_le,
       j.sorti_le
FROM parcours.sejour j
JOIN rapports_interne.sel_locataire s ON s.locataire_id = j.locataire_id
LEFT JOIN organisation.installation i ON i.locataire_id = j.locataire_id AND i.id = j.installation_id;
--rollback DROP VIEW rapports.sejours;

--changeset pci:extraction:sqlserver-025-procedure-creer-compte splitStatements:false
-- Gestion des comptes par l'API (rôle applicatif sans droit sur les utilisateurs) au moyen de procédures EXECUTE AS OWNER bornées :
-- le tenant est celui de la session de l'API, jamais un paramètre ; le nom suit un motif fixe ; le mot de passe, généré par la
-- plateforme (Base64 URL), est validé puis remis une seule fois à SQL Server, qui n'en garde que le hachage et le masque dans ses
-- traces (ADR 0064) ; le compte créé ne reçoit que l'appartenance à pci_odbc. Chaque procédure s'exécute dans sa propre
-- transaction, annulée entière à la moindre erreur : en validation automatique, une erreur de compilation de l'instruction dynamique
-- (que XACT_ABORT n'annule pas) laisserait sinon un compte consigné sans utilisateur, ou l'inverse.
CREATE PROCEDURE rapports_interne.creer_compte @p_nom VARCHAR(128), @p_libelle VARCHAR(80), @p_cree_par VARCHAR(255),
    @p_mot_de_passe VARCHAR(128)
WITH EXECUTE AS OWNER
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    BEGIN TRY
        BEGIN TRANSACTION;
        DECLARE @tenant UNIQUEIDENTIFIER = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id')));
        IF @tenant IS NULL
            THROW 50201, N'tenant de la session absent', 1;
        IF @p_nom IS NULL OR LEN(@p_nom) <> 21 OR @p_nom NOT LIKE 'odbc_[0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f]'
            THROW 50202, N'nom de compte ODBC invalide', 1;
        IF @p_mot_de_passe IS NULL OR LEN(@p_mot_de_passe) < 32 OR @p_mot_de_passe LIKE '%[^A-Za-z0-9_-]%'
            THROW 50203, N'mot de passe de compte ODBC invalide', 1;
        DECLARE @sql NVARCHAR(MAX) = N'CREATE USER ' + QUOTENAME(@p_nom) + N' WITH PASSWORD = ' + QUOTENAME(@p_mot_de_passe, N'''')
            + N', DEFAULT_SCHEMA = rapports';
        EXEC sp_executesql @sql;
        SET @sql = N'ALTER ROLE pci_odbc ADD MEMBER ' + QUOTENAME(@p_nom);
        EXEC sp_executesql @sql;
        INSERT INTO rapports_interne.compte_odbc (locataire_id, nom_role, libelle, cree_par, cree_le)
        VALUES (@tenant, @p_nom, @p_libelle, @p_cree_par, SYSDATETIMEOFFSET());
        IF NOT EXISTS (SELECT 1 FROM rapports_interne.sel_locataire WHERE locataire_id = @tenant)
            INSERT INTO rapports_interne.sel_locataire (locataire_id, sel) VALUES (@tenant, CRYPT_GEN_RANDOM(32));
        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0
            ROLLBACK TRANSACTION;
        THROW;
    END CATCH;
END;
--rollback DROP PROCEDURE rapports_interne.creer_compte;

--changeset pci:extraction:sqlserver-026-procedure-renouveler-compte splitStatements:false
CREATE PROCEDURE rapports_interne.renouveler_compte @p_nom VARCHAR(128), @p_mot_de_passe VARCHAR(128)
WITH EXECUTE AS OWNER
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    BEGIN TRY
        BEGIN TRANSACTION;
        DECLARE @tenant UNIQUEIDENTIFIER = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id')));
        IF @tenant IS NULL
            THROW 50201, N'tenant de la session absent', 1;
        IF @p_mot_de_passe IS NULL OR LEN(@p_mot_de_passe) < 32 OR @p_mot_de_passe LIKE '%[^A-Za-z0-9_-]%'
            THROW 50203, N'mot de passe de compte ODBC invalide', 1;
        UPDATE rapports_interne.compte_odbc SET renouvele_le = SYSDATETIMEOFFSET()
        WHERE locataire_id = @tenant AND nom_role = @p_nom AND revoque_le IS NULL AND mode = 'MOT_DE_PASSE';
        IF @@ROWCOUNT = 0
            THROW 50204, N'compte ODBC introuvable', 1;
        DECLARE @sql NVARCHAR(MAX) = N'ALTER USER ' + QUOTENAME(@p_nom) + N' WITH PASSWORD = ' + QUOTENAME(@p_mot_de_passe, N'''');
        EXEC sp_executesql @sql;
        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0
            ROLLBACK TRANSACTION;
        THROW;
    END CATCH;
END;
--rollback DROP PROCEDURE rapports_interne.renouveler_compte;

--changeset pci:extraction:sqlserver-027-procedure-revoquer-compte splitStatements:false
-- L'utilisateur est supprimé ; une session déjà ouverte ne lit plus rien, le prédicat exigeant un compte non révoqué.
CREATE PROCEDURE rapports_interne.revoquer_compte @p_nom VARCHAR(128)
WITH EXECUTE AS OWNER
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    BEGIN TRY
        BEGIN TRANSACTION;
        DECLARE @tenant UNIQUEIDENTIFIER = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id')));
        IF @tenant IS NULL
            THROW 50201, N'tenant de la session absent', 1;
        UPDATE rapports_interne.compte_odbc SET revoque_le = SYSDATETIMEOFFSET()
        WHERE locataire_id = @tenant AND nom_role = @p_nom AND revoque_le IS NULL;
        IF @@ROWCOUNT = 0
            THROW 50204, N'compte ODBC introuvable', 1;
        DECLARE @sql NVARCHAR(MAX) = N'DROP USER ' + QUOTENAME(@p_nom);
        EXEC sp_executesql @sql;
        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0
            ROLLBACK TRANSACTION;
        THROW;
    END CATCH;
END;
--rollback DROP PROCEDURE rapports_interne.revoquer_compte;

--changeset pci:extraction:sqlserver-028-procedure-rattacher-identite splitStatements:false
-- Mode ENTRA (ADR 0064) : rattache au tenant une identité Entra ID existante (FROM EXTERNAL PROVIDER, Azure SQL seulement) ; elle ne
-- reçoit que l'appartenance à pci_odbc. Aucun secret ne transite par la plateforme. Ailleurs (SQL Server sans Entra), la création de
-- l'utilisateur échoue et la transaction est annulée : aucun compte n'est consigné.
CREATE PROCEDURE rapports_interne.rattacher_identite @p_nom VARCHAR(128), @p_libelle VARCHAR(80), @p_cree_par VARCHAR(255)
WITH EXECUTE AS OWNER
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    BEGIN TRY
        BEGIN TRANSACTION;
        DECLARE @tenant UNIQUEIDENTIFIER = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id')));
        IF @tenant IS NULL
            THROW 50201, N'tenant de la session absent', 1;
        IF @p_nom IS NULL OR LEN(@p_nom) > 128 OR @p_nom NOT LIKE '_%@_%._%' OR @p_nom LIKE '%[^A-Za-z0-9.@_-]%'
            THROW 50205, N'identité Entra invalide', 1;
        INSERT INTO rapports_interne.compte_odbc (locataire_id, nom_role, libelle, cree_par, cree_le, mode)
        VALUES (@tenant, @p_nom, @p_libelle, @p_cree_par, SYSDATETIMEOFFSET(), 'ENTRA');
        IF NOT EXISTS (SELECT 1 FROM rapports_interne.sel_locataire WHERE locataire_id = @tenant)
            INSERT INTO rapports_interne.sel_locataire (locataire_id, sel) VALUES (@tenant, CRYPT_GEN_RANDOM(32));
        DECLARE @sql NVARCHAR(MAX) = N'CREATE USER ' + QUOTENAME(@p_nom) + N' FROM EXTERNAL PROVIDER WITH DEFAULT_SCHEMA = rapports';
        EXEC sp_executesql @sql;
        SET @sql = N'ALTER ROLE pci_odbc ADD MEMBER ' + QUOTENAME(@p_nom);
        EXEC sp_executesql @sql;
        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0
            ROLLBACK TRANSACTION;
        THROW;
    END CATCH;
END;
--rollback DROP PROCEDURE rapports_interne.rattacher_identite;

--changeset pci:extraction:sqlserver-029-utilisateur-supprime-avec-le-compte splitStatements:false
-- La destruction d'un tenant (locataire.detruire_tenant, ADR 0017) efface les lignes de compte_odbc sans connaître les utilisateurs de
-- la base : sans ce déclencheur, chaque compte encore actif laisserait un utilisateur orphelin, mot de passe compris.
CREATE TRIGGER rapports_interne.utilisateur_supprime_avec_le_compte ON rapports_interne.compte_odbc
WITH EXECUTE AS OWNER
AFTER DELETE
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @nom VARCHAR(128), @sql NVARCHAR(MAX);
    DECLARE comptes CURSOR LOCAL FAST_FORWARD FOR SELECT nom_role FROM deleted WHERE revoque_le IS NULL;
    OPEN comptes;
    FETCH NEXT FROM comptes INTO @nom;
    WHILE @@FETCH_STATUS = 0
    BEGIN
        SET @sql = N'DROP USER IF EXISTS ' + QUOTENAME(@nom);
        EXEC sp_executesql @sql;
        FETCH NEXT FROM comptes INTO @nom;
    END;
    CLOSE comptes;
    DEALLOCATE comptes;
END;
--rollback DROP TRIGGER rapports_interne.utilisateur_supprime_avec_le_compte;

--changeset pci:extraction:sqlserver-030-droits
-- Mêmes droits que sur PostgreSQL : l'API gère ses clés, liste les comptes de son tenant (jamais le sel) et n'écrit les comptes que par
-- les procédures ; pci_odbc lit les vues et rien d'autre.
GRANT SELECT, INSERT, UPDATE ON extraction.cle_extraction TO ${role_application};
GRANT SELECT ON rapports_interne.compte_odbc TO ${role_application};
GRANT EXECUTE ON rapports_interne.creer_compte TO ${role_application};
GRANT EXECUTE ON rapports_interne.renouveler_compte TO ${role_application};
GRANT EXECUTE ON rapports_interne.revoquer_compte TO ${role_application};
GRANT EXECUTE ON rapports_interne.rattacher_identite TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::extraction.isolation TO ${role_application};
GRANT SELECT ON SCHEMA::rapports TO pci_odbc;
--rollback REVOKE SELECT ON SCHEMA::rapports FROM pci_odbc;
--rollback REVOKE VIEW DEFINITION ON OBJECT::extraction.isolation FROM ${role_application};
--rollback REVOKE EXECUTE ON rapports_interne.rattacher_identite FROM ${role_application};
--rollback REVOKE EXECUTE ON rapports_interne.revoquer_compte FROM ${role_application};
--rollback REVOKE EXECUTE ON rapports_interne.renouveler_compte FROM ${role_application};
--rollback REVOKE EXECUTE ON rapports_interne.creer_compte FROM ${role_application};
--rollback REVOKE ALL ON rapports_interne.compte_odbc FROM ${role_application};
--rollback REVOKE ALL ON extraction.cle_extraction FROM ${role_application};

--changeset pci:extraction:sqlserver-031-creer-compte-serialisee splitStatements:false
-- creer_compte : verrou applicatif et victime désignée des interblocages (ST-77, ComptesOdbcConcurrenceSqlServerTest).
CREATE OR ALTER PROCEDURE rapports_interne.creer_compte @p_nom VARCHAR(128), @p_libelle VARCHAR(80), @p_cree_par VARCHAR(255),
    @p_mot_de_passe VARCHAR(128)
WITH EXECUTE AS OWNER
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    -- Victime désignée d'un interblocage sur le cache de sécurité, plutôt qu'une requête clinique : le geste est rejoué par l'API.
    SET DEADLOCK_PRIORITY LOW;
    BEGIN TRY
        BEGIN TRANSACTION;
        -- Gestes sérialisés (ST-77) : CREATE, ALTER et DROP USER concurrents s'interbloquaient sur les verrous du catalogue des
        -- principaux. Verrou de transaction, libéré à la validation de la transaction de l'API.
        DECLARE @verrou INT;
        EXEC @verrou = sp_getapplock @Resource = N'rapports_interne.comptes_odbc', @LockMode = N'Exclusive', @LockOwner = N'Transaction',
            @LockTimeout = 30000;
        IF @verrou < 0
            THROW 50206, N'gestion des comptes ODBC occupée', 1;
        DECLARE @tenant UNIQUEIDENTIFIER = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id')));
        IF @tenant IS NULL
            THROW 50201, N'tenant de la session absent', 1;
        IF @p_nom IS NULL OR LEN(@p_nom) <> 21 OR @p_nom NOT LIKE 'odbc_[0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f]'
            THROW 50202, N'nom de compte ODBC invalide', 1;
        IF @p_mot_de_passe IS NULL OR LEN(@p_mot_de_passe) < 32 OR @p_mot_de_passe LIKE '%[^A-Za-z0-9_-]%'
            THROW 50203, N'mot de passe de compte ODBC invalide', 1;
        DECLARE @sql NVARCHAR(MAX) = N'CREATE USER ' + QUOTENAME(@p_nom) + N' WITH PASSWORD = ' + QUOTENAME(@p_mot_de_passe, N'''')
            + N', DEFAULT_SCHEMA = rapports';
        EXEC sp_executesql @sql;
        SET @sql = N'ALTER ROLE pci_odbc ADD MEMBER ' + QUOTENAME(@p_nom);
        EXEC sp_executesql @sql;
        INSERT INTO rapports_interne.compte_odbc (locataire_id, nom_role, libelle, cree_par, cree_le)
        VALUES (@tenant, @p_nom, @p_libelle, @p_cree_par, SYSDATETIMEOFFSET());
        IF NOT EXISTS (SELECT 1 FROM rapports_interne.sel_locataire WHERE locataire_id = @tenant)
            INSERT INTO rapports_interne.sel_locataire (locataire_id, sel) VALUES (@tenant, CRYPT_GEN_RANDOM(32));
        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0
            ROLLBACK TRANSACTION;
        THROW;
    END CATCH;
END;
--rollback CREATE OR ALTER PROCEDURE rapports_interne.creer_compte @p_nom VARCHAR(128), @p_libelle VARCHAR(80), @p_cree_par VARCHAR(255),
--rollback     @p_mot_de_passe VARCHAR(128)
--rollback WITH EXECUTE AS OWNER
--rollback AS
--rollback BEGIN
--rollback     SET NOCOUNT ON;
--rollback     SET XACT_ABORT ON;
--rollback     BEGIN TRY
--rollback         BEGIN TRANSACTION;
--rollback         DECLARE @tenant UNIQUEIDENTIFIER = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id')));
--rollback         IF @tenant IS NULL
--rollback             THROW 50201, N'tenant de la session absent', 1;
--rollback         IF @p_nom IS NULL OR LEN(@p_nom) <> 21 OR @p_nom NOT LIKE 'odbc_[0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f][0-9a-f]'
--rollback             THROW 50202, N'nom de compte ODBC invalide', 1;
--rollback         IF @p_mot_de_passe IS NULL OR LEN(@p_mot_de_passe) < 32 OR @p_mot_de_passe LIKE '%[^A-Za-z0-9_-]%'
--rollback             THROW 50203, N'mot de passe de compte ODBC invalide', 1;
--rollback         DECLARE @sql NVARCHAR(MAX) = N'CREATE USER ' + QUOTENAME(@p_nom) + N' WITH PASSWORD = ' + QUOTENAME(@p_mot_de_passe, N'''')
--rollback             + N', DEFAULT_SCHEMA = rapports';
--rollback         EXEC sp_executesql @sql;
--rollback         SET @sql = N'ALTER ROLE pci_odbc ADD MEMBER ' + QUOTENAME(@p_nom);
--rollback         EXEC sp_executesql @sql;
--rollback         INSERT INTO rapports_interne.compte_odbc (locataire_id, nom_role, libelle, cree_par, cree_le)
--rollback         VALUES (@tenant, @p_nom, @p_libelle, @p_cree_par, SYSDATETIMEOFFSET());
--rollback         IF NOT EXISTS (SELECT 1 FROM rapports_interne.sel_locataire WHERE locataire_id = @tenant)
--rollback             INSERT INTO rapports_interne.sel_locataire (locataire_id, sel) VALUES (@tenant, CRYPT_GEN_RANDOM(32));
--rollback         COMMIT TRANSACTION;
--rollback     END TRY
--rollback     BEGIN CATCH
--rollback         IF @@TRANCOUNT > 0
--rollback             ROLLBACK TRANSACTION;
--rollback         THROW;
--rollback     END CATCH;
--rollback END;

--changeset pci:extraction:sqlserver-032-renouveler-compte-serialisee splitStatements:false
-- renouveler_compte : verrou applicatif et victime désignée des interblocages (ST-77, ComptesOdbcConcurrenceSqlServerTest).
CREATE OR ALTER PROCEDURE rapports_interne.renouveler_compte @p_nom VARCHAR(128), @p_mot_de_passe VARCHAR(128)
WITH EXECUTE AS OWNER
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    -- Victime désignée d'un interblocage sur le cache de sécurité, plutôt qu'une requête clinique : le geste est rejoué par l'API.
    SET DEADLOCK_PRIORITY LOW;
    BEGIN TRY
        BEGIN TRANSACTION;
        -- Gestes sérialisés (ST-77) : CREATE, ALTER et DROP USER concurrents s'interbloquaient sur les verrous du catalogue des
        -- principaux. Verrou de transaction, libéré à la validation de la transaction de l'API.
        DECLARE @verrou INT;
        EXEC @verrou = sp_getapplock @Resource = N'rapports_interne.comptes_odbc', @LockMode = N'Exclusive', @LockOwner = N'Transaction',
            @LockTimeout = 30000;
        IF @verrou < 0
            THROW 50206, N'gestion des comptes ODBC occupée', 1;
        DECLARE @tenant UNIQUEIDENTIFIER = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id')));
        IF @tenant IS NULL
            THROW 50201, N'tenant de la session absent', 1;
        IF @p_mot_de_passe IS NULL OR LEN(@p_mot_de_passe) < 32 OR @p_mot_de_passe LIKE '%[^A-Za-z0-9_-]%'
            THROW 50203, N'mot de passe de compte ODBC invalide', 1;
        UPDATE rapports_interne.compte_odbc SET renouvele_le = SYSDATETIMEOFFSET()
        WHERE locataire_id = @tenant AND nom_role = @p_nom AND revoque_le IS NULL AND mode = 'MOT_DE_PASSE';
        IF @@ROWCOUNT = 0
            THROW 50204, N'compte ODBC introuvable', 1;
        DECLARE @sql NVARCHAR(MAX) = N'ALTER USER ' + QUOTENAME(@p_nom) + N' WITH PASSWORD = ' + QUOTENAME(@p_mot_de_passe, N'''');
        EXEC sp_executesql @sql;
        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0
            ROLLBACK TRANSACTION;
        THROW;
    END CATCH;
END;
--rollback CREATE OR ALTER PROCEDURE rapports_interne.renouveler_compte @p_nom VARCHAR(128), @p_mot_de_passe VARCHAR(128)
--rollback WITH EXECUTE AS OWNER
--rollback AS
--rollback BEGIN
--rollback     SET NOCOUNT ON;
--rollback     SET XACT_ABORT ON;
--rollback     BEGIN TRY
--rollback         BEGIN TRANSACTION;
--rollback         DECLARE @tenant UNIQUEIDENTIFIER = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id')));
--rollback         IF @tenant IS NULL
--rollback             THROW 50201, N'tenant de la session absent', 1;
--rollback         IF @p_mot_de_passe IS NULL OR LEN(@p_mot_de_passe) < 32 OR @p_mot_de_passe LIKE '%[^A-Za-z0-9_-]%'
--rollback             THROW 50203, N'mot de passe de compte ODBC invalide', 1;
--rollback         UPDATE rapports_interne.compte_odbc SET renouvele_le = SYSDATETIMEOFFSET()
--rollback         WHERE locataire_id = @tenant AND nom_role = @p_nom AND revoque_le IS NULL AND mode = 'MOT_DE_PASSE';
--rollback         IF @@ROWCOUNT = 0
--rollback             THROW 50204, N'compte ODBC introuvable', 1;
--rollback         DECLARE @sql NVARCHAR(MAX) = N'ALTER USER ' + QUOTENAME(@p_nom) + N' WITH PASSWORD = ' + QUOTENAME(@p_mot_de_passe, N'''');
--rollback         EXEC sp_executesql @sql;
--rollback         COMMIT TRANSACTION;
--rollback     END TRY
--rollback     BEGIN CATCH
--rollback         IF @@TRANCOUNT > 0
--rollback             ROLLBACK TRANSACTION;
--rollback         THROW;
--rollback     END CATCH;
--rollback END;

--changeset pci:extraction:sqlserver-033-revoquer-compte-serialisee splitStatements:false
-- revoquer_compte : verrou applicatif et victime désignée des interblocages (ST-77, ComptesOdbcConcurrenceSqlServerTest).
CREATE OR ALTER PROCEDURE rapports_interne.revoquer_compte @p_nom VARCHAR(128)
WITH EXECUTE AS OWNER
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    -- Victime désignée d'un interblocage sur le cache de sécurité, plutôt qu'une requête clinique : le geste est rejoué par l'API.
    SET DEADLOCK_PRIORITY LOW;
    BEGIN TRY
        BEGIN TRANSACTION;
        -- Gestes sérialisés (ST-77) : CREATE, ALTER et DROP USER concurrents s'interbloquaient sur les verrous du catalogue des
        -- principaux. Verrou de transaction, libéré à la validation de la transaction de l'API.
        DECLARE @verrou INT;
        EXEC @verrou = sp_getapplock @Resource = N'rapports_interne.comptes_odbc', @LockMode = N'Exclusive', @LockOwner = N'Transaction',
            @LockTimeout = 30000;
        IF @verrou < 0
            THROW 50206, N'gestion des comptes ODBC occupée', 1;
        DECLARE @tenant UNIQUEIDENTIFIER = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id')));
        IF @tenant IS NULL
            THROW 50201, N'tenant de la session absent', 1;
        UPDATE rapports_interne.compte_odbc SET revoque_le = SYSDATETIMEOFFSET()
        WHERE locataire_id = @tenant AND nom_role = @p_nom AND revoque_le IS NULL;
        IF @@ROWCOUNT = 0
            THROW 50204, N'compte ODBC introuvable', 1;
        DECLARE @sql NVARCHAR(MAX) = N'DROP USER ' + QUOTENAME(@p_nom);
        EXEC sp_executesql @sql;
        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0
            ROLLBACK TRANSACTION;
        THROW;
    END CATCH;
END;
--rollback CREATE OR ALTER PROCEDURE rapports_interne.revoquer_compte @p_nom VARCHAR(128)
--rollback WITH EXECUTE AS OWNER
--rollback AS
--rollback BEGIN
--rollback     SET NOCOUNT ON;
--rollback     SET XACT_ABORT ON;
--rollback     BEGIN TRY
--rollback         BEGIN TRANSACTION;
--rollback         DECLARE @tenant UNIQUEIDENTIFIER = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id')));
--rollback         IF @tenant IS NULL
--rollback             THROW 50201, N'tenant de la session absent', 1;
--rollback         UPDATE rapports_interne.compte_odbc SET revoque_le = SYSDATETIMEOFFSET()
--rollback         WHERE locataire_id = @tenant AND nom_role = @p_nom AND revoque_le IS NULL;
--rollback         IF @@ROWCOUNT = 0
--rollback             THROW 50204, N'compte ODBC introuvable', 1;
--rollback         DECLARE @sql NVARCHAR(MAX) = N'DROP USER ' + QUOTENAME(@p_nom);
--rollback         EXEC sp_executesql @sql;
--rollback         COMMIT TRANSACTION;
--rollback     END TRY
--rollback     BEGIN CATCH
--rollback         IF @@TRANCOUNT > 0
--rollback             ROLLBACK TRANSACTION;
--rollback         THROW;
--rollback     END CATCH;
--rollback END;

--changeset pci:extraction:sqlserver-034-rattacher-identite-serialisee splitStatements:false
-- rattacher_identite : verrou applicatif et victime désignée des interblocages (ST-77, ComptesOdbcConcurrenceSqlServerTest).
CREATE OR ALTER PROCEDURE rapports_interne.rattacher_identite @p_nom VARCHAR(128), @p_libelle VARCHAR(80), @p_cree_par VARCHAR(255)
WITH EXECUTE AS OWNER
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    -- Victime désignée d'un interblocage sur le cache de sécurité, plutôt qu'une requête clinique : le geste est rejoué par l'API.
    SET DEADLOCK_PRIORITY LOW;
    BEGIN TRY
        BEGIN TRANSACTION;
        -- Gestes sérialisés (ST-77) : CREATE, ALTER et DROP USER concurrents s'interbloquaient sur les verrous du catalogue des
        -- principaux. Verrou de transaction, libéré à la validation de la transaction de l'API.
        DECLARE @verrou INT;
        EXEC @verrou = sp_getapplock @Resource = N'rapports_interne.comptes_odbc', @LockMode = N'Exclusive', @LockOwner = N'Transaction',
            @LockTimeout = 30000;
        IF @verrou < 0
            THROW 50206, N'gestion des comptes ODBC occupée', 1;
        DECLARE @tenant UNIQUEIDENTIFIER = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id')));
        IF @tenant IS NULL
            THROW 50201, N'tenant de la session absent', 1;
        IF @p_nom IS NULL OR LEN(@p_nom) > 128 OR @p_nom NOT LIKE '_%@_%._%' OR @p_nom LIKE '%[^A-Za-z0-9.@_-]%'
            THROW 50205, N'identité Entra invalide', 1;
        INSERT INTO rapports_interne.compte_odbc (locataire_id, nom_role, libelle, cree_par, cree_le, mode)
        VALUES (@tenant, @p_nom, @p_libelle, @p_cree_par, SYSDATETIMEOFFSET(), 'ENTRA');
        IF NOT EXISTS (SELECT 1 FROM rapports_interne.sel_locataire WHERE locataire_id = @tenant)
            INSERT INTO rapports_interne.sel_locataire (locataire_id, sel) VALUES (@tenant, CRYPT_GEN_RANDOM(32));
        DECLARE @sql NVARCHAR(MAX) = N'CREATE USER ' + QUOTENAME(@p_nom) + N' FROM EXTERNAL PROVIDER WITH DEFAULT_SCHEMA = rapports';
        EXEC sp_executesql @sql;
        SET @sql = N'ALTER ROLE pci_odbc ADD MEMBER ' + QUOTENAME(@p_nom);
        EXEC sp_executesql @sql;
        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0
            ROLLBACK TRANSACTION;
        THROW;
    END CATCH;
END;
--rollback CREATE OR ALTER PROCEDURE rapports_interne.rattacher_identite @p_nom VARCHAR(128), @p_libelle VARCHAR(80), @p_cree_par VARCHAR(255)
--rollback WITH EXECUTE AS OWNER
--rollback AS
--rollback BEGIN
--rollback     SET NOCOUNT ON;
--rollback     SET XACT_ABORT ON;
--rollback     BEGIN TRY
--rollback         BEGIN TRANSACTION;
--rollback         DECLARE @tenant UNIQUEIDENTIFIER = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id')));
--rollback         IF @tenant IS NULL
--rollback             THROW 50201, N'tenant de la session absent', 1;
--rollback         IF @p_nom IS NULL OR LEN(@p_nom) > 128 OR @p_nom NOT LIKE '_%@_%._%' OR @p_nom LIKE '%[^A-Za-z0-9.@_-]%'
--rollback             THROW 50205, N'identité Entra invalide', 1;
--rollback         INSERT INTO rapports_interne.compte_odbc (locataire_id, nom_role, libelle, cree_par, cree_le, mode)
--rollback         VALUES (@tenant, @p_nom, @p_libelle, @p_cree_par, SYSDATETIMEOFFSET(), 'ENTRA');
--rollback         IF NOT EXISTS (SELECT 1 FROM rapports_interne.sel_locataire WHERE locataire_id = @tenant)
--rollback             INSERT INTO rapports_interne.sel_locataire (locataire_id, sel) VALUES (@tenant, CRYPT_GEN_RANDOM(32));
--rollback         DECLARE @sql NVARCHAR(MAX) = N'CREATE USER ' + QUOTENAME(@p_nom) + N' FROM EXTERNAL PROVIDER WITH DEFAULT_SCHEMA = rapports';
--rollback         EXEC sp_executesql @sql;
--rollback         SET @sql = N'ALTER ROLE pci_odbc ADD MEMBER ' + QUOTENAME(@p_nom);
--rollback         EXEC sp_executesql @sql;
--rollback         COMMIT TRANSACTION;
--rollback     END TRY
--rollback     BEGIN CATCH
--rollback         IF @@TRANCOUNT > 0
--rollback             ROLLBACK TRANSACTION;
--rollback         THROW;
--rollback     END CATCH;
--rollback END;
