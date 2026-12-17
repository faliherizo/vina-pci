--liquibase formatted sql

--changeset pci:retention:sqlserver-001-schemas splitStatements:false
-- ST-70 d (ADR 0067) : conservation (MT-08 b, ADR 0015) et archive (MT-08 c, ADR 0031), état atteint sur PostgreSQL par
-- pci:retention:001 à 004. Seules les procédures de ce fichier détruisent, archivent et disposent ; le rôle applicatif n'a aucun DELETE.
CREATE SCHEMA retention;
--rollback DROP SCHEMA retention;

--changeset pci:retention:sqlserver-002-schema-archive splitStatements:false
CREATE SCHEMA archive;
--rollback DROP SCHEMA archive;

--changeset pci:retention:sqlserver-003-tables
CREATE TABLE retention.politique (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    durees       NVARCHAR(MAX)    NOT NULL CONSTRAINT politique_durees_df DEFAULT '{}'
        CONSTRAINT politique_durees_ck CHECK (ISJSON(durees, OBJECT) = 1),
    archivages   NVARCHAR(MAX)    NOT NULL CONSTRAINT politique_archivages_df DEFAULT '{}'
        CONSTRAINT politique_archivages_ck CHECK (ISJSON(archivages, OBJECT) = 1),
    CONSTRAINT politique_pk PRIMARY KEY (locataire_id)
);
CREATE TABLE retention.purge (
    locataire_id UNIQUEIDENTIFIER  NOT NULL,
    id           UNIQUEIDENTIFIER  NOT NULL,
    categorie    VARCHAR(40)       NOT NULL,
    avant        DATETIMEOFFSET(6) NOT NULL,
    detruites    INT               NOT NULL CONSTRAINT purge_detruites_ck CHECK (detruites > 0),
    executee_le  DATETIMEOFFSET(6) NOT NULL,
    operation    VARCHAR(20)       NOT NULL CONSTRAINT purge_operation_df DEFAULT 'DESTRUCTION'
        CONSTRAINT purge_operation_ck CHECK (operation IN ('ARCHIVAGE', 'DESTRUCTION', 'DISPOSITION')),
    acteur       VARCHAR(255)      NOT NULL CONSTRAINT purge_acteur_df DEFAULT 'tache-planifiee',
    CONSTRAINT purge_pk PRIMARY KEY (locataire_id, id)
);
CREATE INDEX purge_recentes_ix ON retention.purge (locataire_id, executee_le DESC);
-- L'égalité de nullité de PostgreSQL ((approuvee_par IS NULL) = (approuvee_le IS NULL)) est réécrite en disjonction.
CREATE TABLE retention.disposition (
    locataire_id  UNIQUEIDENTIFIER  NOT NULL,
    id            UNIQUEIDENTIFIER  NOT NULL,
    categorie     VARCHAR(40)       NOT NULL,
    demandee_par  VARCHAR(255)      NOT NULL,
    demandee_le   DATETIMEOFFSET(6) NOT NULL,
    approuvee_par VARCHAR(255),
    approuvee_le  DATETIMEOFFSET(6),
    volume        INT,
    CONSTRAINT disposition_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT disposition_approbation_ck CHECK ((approuvee_par IS NULL AND approuvee_le IS NULL)
        OR (approuvee_par IS NOT NULL AND approuvee_le IS NOT NULL AND approuvee_par <> demandee_par))
);
CREATE INDEX disposition_recentes_ix ON retention.disposition (locataire_id, demandee_le DESC);
CREATE TABLE archive.document (
    locataire_id UNIQUEIDENTIFIER  NOT NULL,
    id           UNIQUEIDENTIFIER  NOT NULL CONSTRAINT document_id_df DEFAULT NEWID(),
    famille      VARCHAR(20)       NOT NULL
        CONSTRAINT document_famille_ck CHECK (famille IN ('CLINIQUE', 'SURVEILLANCE', 'ADMINISTRATIVE', 'AUDIT')),
    categorie    VARCHAR(40)       NOT NULL,
    source_id    UNIQUEIDENTIFIER  NOT NULL,
    reference_le DATETIMEOFFSET(6) NOT NULL,
    archive_le   DATETIMEOFFSET(6) NOT NULL,
    contenu      NVARCHAR(MAX)     NOT NULL CONSTRAINT document_contenu_ck CHECK (ISJSON(contenu, OBJECT) = 1),
    CONSTRAINT document_pk PRIMARY KEY (locataire_id, id)
);
CREATE INDEX document_categorie_ix ON archive.document (locataire_id, categorie, archive_le);
--rollback DROP TABLE archive.document;
--rollback DROP TABLE retention.disposition;
--rollback DROP TABLE retention.purge;
--rollback DROP TABLE retention.politique;

--changeset pci:retention:sqlserver-004-isolation splitStatements:false
CREATE SECURITY POLICY retention.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON retention.politique,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON retention.politique AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON retention.politique AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON retention.purge,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON retention.purge AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON retention.purge AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON retention.disposition,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON retention.disposition AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON retention.disposition AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON archive.document,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON archive.document AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON archive.document AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY retention.isolation;

--changeset pci:retention:sqlserver-005-procedure-purger splitStatements:false
-- ADR 0015 : seule cette procédure détruit. Liste blanche des catégories (aucun SQL dynamique), tenant du contexte de session exigé ;
-- la politique d'isolation s'applique aussi au propriétaire : seules les lignes du tenant sont visibles. États terminés seulement.
-- Le volume détruit est rendu en jeu de résultats (lu comme le résultat de la fonction PostgreSQL) et en code de retour.
CREATE PROCEDURE retention.purger @p_categorie VARCHAR(40), @p_locataire UNIQUEIDENTIFIER, @p_avant DATETIMEOFFSET(6), @p_limite INT
WITH EXECUTE AS OWNER
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    IF @p_locataire IS NULL OR NOT EXISTS (SELECT 1 FROM securite.predicat_locataire(@p_locataire))
        THROW 50111, N'retention.purger : tenant différent de celui de la transaction', 1;
    IF @p_avant IS NULL OR @p_limite IS NULL OR @p_limite < 1 OR @p_limite > 5000
        THROW 50112, N'retention.purger : date limite absente ou lot hors 1-5000', 1;
    IF @p_categorie = 'TRACES_MESSAGES'
        WITH cibles AS (SELECT TOP (@p_limite) * FROM integration.message WHERE locataire_id = @p_locataire
            AND statut IN ('TRAITE', 'SANS_EFFET') AND recu_le < @p_avant ORDER BY recu_le)
        DELETE FROM cibles;
    ELSE IF @p_categorie = 'NOTIFICATIONS'
        WITH cibles AS (SELECT TOP (@p_limite) * FROM notification.notification WHERE locataire_id = @p_locataire
            AND statut IN ('ENVOYEE', 'ECHEC') AND preparee < @p_avant ORDER BY preparee)
        DELETE FROM cibles;
    ELSE IF @p_categorie = 'CONSULTATIONS_SENSIBLES'
        WITH cibles AS (SELECT TOP (@p_limite) * FROM audit.consultation_sensible WHERE locataire_id = @p_locataire
            AND horodatage < @p_avant ORDER BY horodatage)
        DELETE FROM cibles;
    ELSE
        THROW 50113, N'retention.purger : catégorie inconnue', 1;
    DECLARE @volume INT = @@ROWCOUNT;
    SELECT @volume AS volume;
    RETURN @volume;
END;
--rollback DROP PROCEDURE retention.purger;

--changeset pci:retention:sqlserver-006-procedure-archiver splitStatements:false
-- ADR 0031 : seule cette procédure archive. Mêmes garanties que retention.purger ; une ligne archivée est copiée (JSON de la ligne,
-- colonnes nulles comprises, comme to_jsonb sur PostgreSQL) puis retirée dans la même transaction. Un séjour emporte ses mouvements.
-- La sortie d'un séjour (DATETIME2) se compare à la date limite ramenée en UTC.
CREATE PROCEDURE retention.archiver @p_categorie VARCHAR(40), @p_locataire UNIQUEIDENTIFIER, @p_avant DATETIMEOFFSET(6), @p_limite INT
WITH EXECUTE AS OWNER
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    IF @p_locataire IS NULL OR NOT EXISTS (SELECT 1 FROM securite.predicat_locataire(@p_locataire))
        THROW 50121, N'retention.archiver : tenant différent de celui de la transaction', 1;
    IF @p_avant IS NULL OR @p_limite IS NULL OR @p_limite < 1 OR @p_limite > 5000
        THROW 50122, N'retention.archiver : date limite absente ou lot hors 1-5000', 1;
    DECLARE @cibles TABLE (id UNIQUEIDENTIFIER PRIMARY KEY, reference_le DATETIMEOFFSET(6) NOT NULL);
    DECLARE @maintenant DATETIMEOFFSET(6) = SYSDATETIMEOFFSET();
    IF @p_categorie = 'SEJOURS_CLOS'
    BEGIN
        INSERT INTO @cibles (id, reference_le)
        SELECT TOP (@p_limite) s.id, TODATETIMEOFFSET(s.sorti_le, '+00:00') FROM parcours.sejour s
        WHERE s.locataire_id = @p_locataire AND s.sorti_le IS NOT NULL
            AND s.sorti_le < CONVERT(DATETIME2(6), SWITCHOFFSET(@p_avant, '+00:00'))
        ORDER BY s.sorti_le;
        INSERT INTO archive.document (locataire_id, famille, categorie, source_id, reference_le, archive_le, contenu)
        SELECT @p_locataire, 'CLINIQUE', @p_categorie, c.id, c.reference_le, @maintenant,
            (SELECT JSON_QUERY((SELECT s.* FROM parcours.sejour s WHERE s.locataire_id = @p_locataire AND s.id = c.id
                        FOR JSON PATH, INCLUDE_NULL_VALUES, WITHOUT_ARRAY_WRAPPER)) AS sejour,
                    JSON_QUERY(ISNULL((SELECT m.* FROM parcours.mouvement m WHERE m.locataire_id = @p_locataire AND m.sejour_id = c.id
                        ORDER BY m.rang FOR JSON PATH, INCLUDE_NULL_VALUES), '[]')) AS mouvements
             FOR JSON PATH, WITHOUT_ARRAY_WRAPPER)
        FROM @cibles c;
        DELETE m FROM parcours.mouvement m JOIN @cibles c ON m.sejour_id = c.id WHERE m.locataire_id = @p_locataire;
        DELETE s FROM parcours.sejour s JOIN @cibles c ON s.id = c.id WHERE s.locataire_id = @p_locataire;
    END
    ELSE IF @p_categorie = 'TRACES_MESSAGES'
    BEGIN
        INSERT INTO @cibles (id, reference_le)
        SELECT TOP (@p_limite) m.id, m.recu_le FROM integration.message m WHERE m.locataire_id = @p_locataire
            AND m.statut IN ('TRAITE', 'SANS_EFFET') AND m.recu_le < @p_avant ORDER BY m.recu_le;
        INSERT INTO archive.document (locataire_id, famille, categorie, source_id, reference_le, archive_le, contenu)
        SELECT @p_locataire, 'ADMINISTRATIVE', @p_categorie, c.id, c.reference_le, @maintenant,
            (SELECT m.* FROM integration.message m WHERE m.locataire_id = @p_locataire AND m.id = c.id
             FOR JSON PATH, INCLUDE_NULL_VALUES, WITHOUT_ARRAY_WRAPPER)
        FROM @cibles c;
        DELETE m FROM integration.message m JOIN @cibles c ON m.id = c.id WHERE m.locataire_id = @p_locataire;
    END
    ELSE IF @p_categorie = 'NOTIFICATIONS'
    BEGIN
        INSERT INTO @cibles (id, reference_le)
        SELECT TOP (@p_limite) n.id, n.preparee FROM notification.notification n WHERE n.locataire_id = @p_locataire
            AND n.statut IN ('ENVOYEE', 'ECHEC') AND n.preparee < @p_avant ORDER BY n.preparee;
        INSERT INTO archive.document (locataire_id, famille, categorie, source_id, reference_le, archive_le, contenu)
        SELECT @p_locataire, 'ADMINISTRATIVE', @p_categorie, c.id, c.reference_le, @maintenant,
            (SELECT n.* FROM notification.notification n WHERE n.locataire_id = @p_locataire AND n.id = c.id
             FOR JSON PATH, INCLUDE_NULL_VALUES, WITHOUT_ARRAY_WRAPPER)
        FROM @cibles c;
        DELETE n FROM notification.notification n JOIN @cibles c ON n.id = c.id WHERE n.locataire_id = @p_locataire;
    END
    ELSE IF @p_categorie = 'CONSULTATIONS_SENSIBLES'
    BEGIN
        INSERT INTO @cibles (id, reference_le)
        SELECT TOP (@p_limite) c.id, c.horodatage FROM audit.consultation_sensible c WHERE c.locataire_id = @p_locataire
            AND c.horodatage < @p_avant ORDER BY c.horodatage;
        INSERT INTO archive.document (locataire_id, famille, categorie, source_id, reference_le, archive_le, contenu)
        SELECT @p_locataire, 'AUDIT', @p_categorie, k.id, k.reference_le, @maintenant,
            (SELECT c.* FROM audit.consultation_sensible c WHERE c.locataire_id = @p_locataire AND c.id = k.id
             FOR JSON PATH, INCLUDE_NULL_VALUES, WITHOUT_ARRAY_WRAPPER)
        FROM @cibles k;
        DELETE c FROM audit.consultation_sensible c JOIN @cibles k ON c.id = k.id WHERE c.locataire_id = @p_locataire;
    END
    ELSE
        THROW 50123, N'retention.archiver : catégorie inconnue', 1;
    DECLARE @volume INT = (SELECT COUNT(*) FROM @cibles);
    SELECT @volume AS volume;
    RETURN @volume;
END;
--rollback DROP PROCEDURE retention.archiver;

--changeset pci:retention:sqlserver-007-procedure-disposer splitStatements:false
-- ADR 0031 : seule cette procédure détruit une archive échue, lot borné, catégories de la liste blanche seulement.
CREATE PROCEDURE retention.disposer @p_categorie VARCHAR(40), @p_locataire UNIQUEIDENTIFIER, @p_avant DATETIMEOFFSET(6), @p_limite INT
WITH EXECUTE AS OWNER
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    IF @p_locataire IS NULL OR NOT EXISTS (SELECT 1 FROM securite.predicat_locataire(@p_locataire))
        THROW 50131, N'retention.disposer : tenant différent de celui de la transaction', 1;
    IF @p_avant IS NULL OR @p_limite IS NULL OR @p_limite < 1 OR @p_limite > 5000
        THROW 50132, N'retention.disposer : date limite absente ou lot hors 1-5000', 1;
    IF @p_categorie IS NULL OR @p_categorie NOT IN ('SEJOURS_CLOS', 'TRACES_MESSAGES', 'NOTIFICATIONS', 'CONSULTATIONS_SENSIBLES')
        THROW 50133, N'retention.disposer : catégorie inconnue', 1;
    WITH cibles AS (SELECT TOP (@p_limite) * FROM archive.document WHERE locataire_id = @p_locataire
        AND categorie = @p_categorie AND archive_le < @p_avant ORDER BY archive_le)
    DELETE FROM cibles;
    DECLARE @volume INT = @@ROWCOUNT;
    SELECT @volume AS volume;
    RETURN @volume;
END;
--rollback DROP PROCEDURE retention.disposer;

--changeset pci:retention:sqlserver-008-droits
-- Mêmes droits que sur PostgreSQL : lecture seule de l'archive, registre des purges en ajout seul, exécution des seules procédures.
GRANT SELECT, INSERT, UPDATE ON retention.politique TO ${role_application};
GRANT SELECT, INSERT ON retention.purge TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON retention.disposition TO ${role_application};
GRANT SELECT ON archive.document TO ${role_application};
GRANT EXECUTE ON retention.purger TO ${role_application};
GRANT EXECUTE ON retention.archiver TO ${role_application};
GRANT EXECUTE ON retention.disposer TO ${role_application};
GRANT VIEW DEFINITION ON OBJECT::retention.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::retention.isolation FROM ${role_application};
--rollback REVOKE EXECUTE ON retention.disposer FROM ${role_application};
--rollback REVOKE EXECUTE ON retention.archiver FROM ${role_application};
--rollback REVOKE EXECUTE ON retention.purger FROM ${role_application};
--rollback REVOKE ALL ON archive.document FROM ${role_application};
--rollback REVOKE ALL ON retention.disposition FROM ${role_application};
--rollback REVOKE ALL ON retention.purge FROM ${role_application};
--rollback REVOKE ALL ON retention.politique FROM ${role_application};

--changeset pci:retention:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE retention.politique ADD version_ligne BIGINT NOT NULL CONSTRAINT df_politique_version_ligne DEFAULT 0;
--rollback ALTER TABLE retention.politique DROP CONSTRAINT df_politique_version_ligne; ALTER TABLE retention.politique DROP COLUMN version_ligne;
