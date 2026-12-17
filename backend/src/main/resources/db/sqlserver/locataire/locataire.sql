--liquibase formatted sql

--changeset pci:locataire:sqlserver-001-schemas splitStatements:false
-- ST-70 b (ADR 0067) : registre des tenants et données de la plateforme, état atteint sur PostgreSQL par pci:locataire:001 à 010.
-- Correspondance des types : UUID → UNIQUEIDENTIFIER, TIMESTAMPTZ → DATETIMEOFFSET(6), JSONB → NVARCHAR(MAX) contrôlé par ISJSON,
-- tableau → XML au format des tableaux Hibernate (<Collection><e>…</e></Collection>), BOOLEAN → BIT.
CREATE SCHEMA locataire;
--rollback DROP SCHEMA locataire;

--changeset pci:locataire:sqlserver-002-schema-plateforme splitStatements:false
CREATE SCHEMA plateforme;
--rollback DROP SCHEMA plateforme;

--changeset pci:locataire:sqlserver-003-tables
CREATE TABLE plateforme.offre (
    offre_id              UNIQUEIDENTIFIER  NOT NULL,
    code                  VARCHAR(40)       NOT NULL,
    nom                   VARCHAR(150)      NOT NULL,
    modules_inclus        XML               NOT NULL CONSTRAINT offre_modules_inclus_df DEFAULT '<Collection/>',
    modules_optionnels    XML               NOT NULL CONSTRAINT offre_modules_optionnels_df DEFAULT '<Collection/>',
    licences_incluses     INT               NOT NULL,
    plafond_licences      INT,
    prix_abonnement       NUMERIC(12, 2)    NOT NULL CONSTRAINT offre_prix_abonnement_df DEFAULT 0,
    prix_licence_sus      NUMERIC(12, 2)    NOT NULL CONSTRAINT offre_prix_licence_sus_df DEFAULT 0,
    prix_modules_codes    XML               NOT NULL CONSTRAINT offre_prix_modules_codes_df DEFAULT '<Collection/>',
    prix_modules_montants XML               NOT NULL CONSTRAINT offre_prix_modules_montants_df DEFAULT '<Collection/>',
    cree_le               DATETIMEOFFSET(6) NOT NULL CONSTRAINT offre_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT offre_pk PRIMARY KEY (offre_id),
    CONSTRAINT offre_code_uk UNIQUE (code),
    CONSTRAINT offre_licences_ck CHECK (licences_incluses >= 0
        AND (plafond_licences IS NULL OR plafond_licences >= licences_incluses)),
    -- L'égalité du nombre de codes et de montants (cardinality sur PostgreSQL) reste portée par le domaine : SQL Server n'admet pas
    -- les méthodes du type XML dans une contrainte CHECK.
    CONSTRAINT offre_prix_ck CHECK (prix_abonnement >= 0 AND prix_licence_sus >= 0)
);
CREATE TABLE locataire.locataire (
    locataire_id           UNIQUEIDENTIFIER  NOT NULL,
    code                   VARCHAR(40)       NOT NULL,
    nom                    VARCHAR(150)      NOT NULL,
    langues_actives        VARCHAR(100)      NOT NULL,
    fuseau_horaire         VARCHAR(64)       NOT NULL,
    administrateur_initial VARCHAR(200)      NOT NULL,
    motif_suspension       VARCHAR(500),
    destruction            NVARCHAR(MAX),
    modules_inactifs       XML               NOT NULL CONSTRAINT locataire_modules_inactifs_df DEFAULT '<Collection/>',
    offre_id               UNIQUEIDENTIFIER,
    fournisseur_identite   NVARCHAR(MAX),
    -- Un émetteur ne désigne qu'un tenant. PostgreSQL indexe l'expression et y admet plusieurs NULL ; SQL Server refuse un index
    -- filtré sur une colonne calculée : la clé vaut l'émetteur s'il existe, sinon le tenant lui-même (préfixes distincts).
    cle_emetteur AS ISNULL('e:' + CONVERT(VARCHAR(500), JSON_VALUE(fournisseur_identite, '$.emetteur')),
                           'l:' + CONVERT(VARCHAR(36), locataire_id)) PERSISTED,
    cree_le                DATETIMEOFFSET(6) NOT NULL CONSTRAINT locataire_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    modifie_le             DATETIMEOFFSET(6) NOT NULL CONSTRAINT locataire_modifie_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT locataire_pk PRIMARY KEY (locataire_id),
    CONSTRAINT locataire_code_uk UNIQUE (code),
    CONSTRAINT locataire_offre_fk FOREIGN KEY (offre_id) REFERENCES plateforme.offre (offre_id),
    CONSTRAINT locataire_destruction_json_ck CHECK (destruction IS NULL OR ISJSON(destruction) = 1),
    CONSTRAINT locataire_fournisseur_json_ck CHECK (fournisseur_identite IS NULL OR ISJSON(fournisseur_identite) = 1)
);
CREATE UNIQUE INDEX locataire_emetteur_uk ON locataire.locataire (cle_emetteur);
CREATE TABLE plateforme.taxe (
    taxe_id UNIQUEIDENTIFIER NOT NULL,
    code    VARCHAR(20)      NOT NULL,
    libelle VARCHAR(100)     NOT NULL,
    taux    NUMERIC(6, 3)    NOT NULL,
    ordre   INT              NOT NULL,
    active  BIT              NOT NULL,
    CONSTRAINT taxe_pk PRIMARY KEY (taxe_id),
    CONSTRAINT taxe_code_uk UNIQUE (code),
    CONSTRAINT taxe_taux_ck CHECK (taux >= 0 AND taux <= 100)
);
-- La préfacture désigne le tenant par locataire_facture (ni locataire_id ni clé étrangère) : pièce comptable de l'éditeur,
-- conservée après la destruction des données du tenant (ADR 0017, ADR 0021).
CREATE TABLE plateforme.prefacture (
    prefacture_id     UNIQUEIDENTIFIER  NOT NULL,
    periode           VARCHAR(7)        NOT NULL,
    locataire_facture UNIQUEIDENTIFIER  NOT NULL,
    code_locataire    VARCHAR(40)       NOT NULL,
    nom_locataire     VARCHAR(150)      NOT NULL,
    lignes            NVARCHAR(MAX)     NOT NULL,
    taxes             NVARCHAR(MAX)     NOT NULL,
    sous_total        NUMERIC(14, 2)    NOT NULL,
    total             NUMERIC(14, 2)    NOT NULL,
    validee_par       VARCHAR(200),
    validee_le        DATETIMEOFFSET(6),
    calculee_le       DATETIMEOFFSET(6) NOT NULL CONSTRAINT prefacture_calculee_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT prefacture_pk PRIMARY KEY (prefacture_id),
    CONSTRAINT prefacture_periode_uk UNIQUE (locataire_facture, periode),
    CONSTRAINT prefacture_json_ck CHECK (ISJSON(lignes) = 1 AND ISJSON(taxes) = 1),
    -- CHAR(7) sur PostgreSQL : VARCHAR de longueur fixe ici, type qu'attend l'entité (validée par Hibernate).
    CONSTRAINT prefacture_periode_ck CHECK (LEN(periode) = 7)
);
CREATE TABLE plateforme.avis_arret (
    avis_arret_id   UNIQUEIDENTIFIER  NOT NULL,
    debut           DATETIMEOFFSET(6) NOT NULL,
    fin             DATETIMEOFFSET(6) NOT NULL,
    message_fr      VARCHAR(500)      NOT NULL,
    message_en      VARCHAR(500)      NOT NULL,
    tous_locataires BIT               NOT NULL,
    publie_le       DATETIMEOFFSET(6) NOT NULL,
    retire_le       DATETIMEOFFSET(6),
    CONSTRAINT avis_arret_pk PRIMARY KEY (avis_arret_id),
    CONSTRAINT avis_arret_periode_ck CHECK (fin > debut)
);
CREATE INDEX avis_arret_fin_idx ON plateforme.avis_arret (fin);
CREATE TABLE plateforme.avis_arret_cible (
    avis_arret_id  UNIQUEIDENTIFIER NOT NULL,
    locataire_vise UNIQUEIDENTIFIER NOT NULL,
    CONSTRAINT avis_arret_cible_pk PRIMARY KEY (avis_arret_id, locataire_vise),
    CONSTRAINT avis_arret_cible_avis_fk FOREIGN KEY (avis_arret_id) REFERENCES plateforme.avis_arret (avis_arret_id),
    CONSTRAINT avis_arret_cible_locataire_fk FOREIGN KEY (locataire_vise) REFERENCES locataire.locataire (locataire_id)
);
--rollback DROP TABLE plateforme.avis_arret_cible;
--rollback DROP TABLE plateforme.avis_arret;
--rollback DROP TABLE plateforme.prefacture;
--rollback DROP TABLE plateforme.taxe;
--rollback DROP TABLE locataire.locataire;
--rollback DROP TABLE plateforme.offre;

--changeset pci:locataire:sqlserver-004-predicat-offre splitStatements:false
-- Un tenant ne lit que l'offre que désigne sa ligne du registre ; la portée plateforme lit tout le catalogue.
CREATE FUNCTION securite.predicat_offre(@offre_id UNIQUEIDENTIFIER)
RETURNS TABLE
WITH SCHEMABINDING
AS
RETURN SELECT 1 AS admis
       WHERE CONVERT(NVARCHAR(20), SESSION_CONTEXT(N'app.portee')) = N'plateforme'
          OR EXISTS (SELECT 1 FROM locataire.locataire l
                     WHERE l.offre_id = @offre_id
                       AND l.locataire_id = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id'))));
--rollback DROP FUNCTION securite.predicat_offre;

--changeset pci:locataire:sqlserver-005-predicat-avis-arret splitStatements:false
-- Un avis se lit s'il vise tous les tenants (et que la session porte un tenant inscrit) ou le tenant de la session.
CREATE FUNCTION securite.predicat_avis_arret(@avis_arret_id UNIQUEIDENTIFIER, @tous_locataires BIT)
RETURNS TABLE
WITH SCHEMABINDING
AS
RETURN SELECT 1 AS admis
       WHERE CONVERT(NVARCHAR(20), SESSION_CONTEXT(N'app.portee')) = N'plateforme'
          OR (@tous_locataires = 1
              AND EXISTS (SELECT 1 FROM locataire.locataire l
                          WHERE l.locataire_id = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id')))))
          OR EXISTS (SELECT 1 FROM plateforme.avis_arret_cible c
                     WHERE c.avis_arret_id = @avis_arret_id
                       AND c.locataire_vise = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id'))));
--rollback DROP FUNCTION securite.predicat_avis_arret;

--changeset pci:locataire:sqlserver-006-isolation splitStatements:false
-- Registre et plateforme : lecture selon les prédicats ci-dessus, écriture en portée plateforme seulement (WITH CHECK de PostgreSQL).
CREATE SECURITY POLICY locataire.isolation
    ADD FILTER PREDICATE securite.predicat_registre(locataire_id) ON locataire.locataire,
    ADD BLOCK PREDICATE securite.predicat_plateforme(locataire_id) ON locataire.locataire AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_plateforme(locataire_id) ON locataire.locataire AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_offre(offre_id) ON plateforme.offre,
    ADD BLOCK PREDICATE securite.predicat_plateforme(offre_id) ON plateforme.offre AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_plateforme(offre_id) ON plateforme.offre AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_plateforme(taxe_id) ON plateforme.taxe,
    ADD BLOCK PREDICATE securite.predicat_plateforme(taxe_id) ON plateforme.taxe AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_plateforme(taxe_id) ON plateforme.taxe AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_plateforme(prefacture_id) ON plateforme.prefacture,
    ADD BLOCK PREDICATE securite.predicat_plateforme(prefacture_id) ON plateforme.prefacture AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_plateforme(prefacture_id) ON plateforme.prefacture AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_avis_arret(avis_arret_id, tous_locataires) ON plateforme.avis_arret,
    ADD BLOCK PREDICATE securite.predicat_plateforme(avis_arret_id) ON plateforme.avis_arret AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_plateforme(avis_arret_id) ON plateforme.avis_arret AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_registre(locataire_vise) ON plateforme.avis_arret_cible,
    ADD BLOCK PREDICATE securite.predicat_plateforme(locataire_vise) ON plateforme.avis_arret_cible AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_plateforme(locataire_vise) ON plateforme.avis_arret_cible AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY locataire.isolation;

--changeset pci:locataire:sqlserver-007-droits
GRANT SELECT, INSERT, UPDATE ON locataire.locataire TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON plateforme.offre TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON plateforme.taxe TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON plateforme.prefacture TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON plateforme.avis_arret TO ${role_application};
GRANT SELECT, INSERT ON plateforme.avis_arret_cible TO ${role_application};
--rollback REVOKE ALL ON plateforme.avis_arret_cible FROM ${role_application};
--rollback REVOKE ALL ON plateforme.avis_arret FROM ${role_application};
--rollback REVOKE ALL ON plateforme.prefacture FROM ${role_application};
--rollback REVOKE ALL ON plateforme.taxe FROM ${role_application};
--rollback REVOKE ALL ON plateforme.offre FROM ${role_application};
--rollback REVOKE ALL ON locataire.locataire FROM ${role_application};

--changeset pci:locataire:sqlserver-008-destruction splitStatements:false
-- ADR 0017 : seule cette procédure détruit les données d'un tenant (équivalent de la fonction SECURITY DEFINER de PostgreSQL).
-- Portée plateforme et tenant suspendu exigés ; toutes les tables portant locataire_id (hors registre), par passes successives pour
-- respecter les clés étrangères ; le tenant est posé dans la session pour que les prédicats laissent passer la suppression. Renvoie
-- le décompte par table en JSON ({"schema.table": n}). EXECUTE AS OWNER : pci_application n'a que le droit d'exécuter.
CREATE PROCEDURE locataire.detruire_tenant @p_locataire UNIQUEIDENTIFIER
WITH EXECUTE AS OWNER
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT OFF;
    DECLARE @restantes TABLE (nom NVARCHAR(300) PRIMARY KEY);
    DECLARE @bloquees TABLE (nom NVARCHAR(300) PRIMARY KEY);
    DECLARE @decompte TABLE (nom NVARCHAR(300) PRIMARY KEY, n BIGINT NOT NULL);
    DECLARE @table NVARCHAR(300), @sql NVARCHAR(MAX), @progres BIT, @json NVARCHAR(MAX), @n BIGINT;
    IF ISNULL(CONVERT(NVARCHAR(20), SESSION_CONTEXT(N'app.portee')), N'') <> N'plateforme'
        THROW 50001, N'locataire.detruire_tenant : portée plateforme exigée', 1;
    IF NOT EXISTS (SELECT 1 FROM locataire.locataire WHERE locataire_id = @p_locataire AND motif_suspension IS NOT NULL)
        THROW 50002, N'locataire.detruire_tenant : tenant inconnu ou actif', 1;
    DECLARE @tenant NVARCHAR(36) = CONVERT(NVARCHAR(36), @p_locataire);
    EXEC sp_set_session_context @key = N'app.locataire_id', @value = @tenant;
    INSERT INTO @restantes (nom)
    SELECT QUOTENAME(c.TABLE_SCHEMA) + N'.' + QUOTENAME(c.TABLE_NAME)
    FROM INFORMATION_SCHEMA.COLUMNS c
    JOIN INFORMATION_SCHEMA.TABLES t ON t.TABLE_SCHEMA = c.TABLE_SCHEMA AND t.TABLE_NAME = c.TABLE_NAME
    WHERE c.COLUMN_NAME = N'locataire_id' AND t.TABLE_TYPE = N'BASE TABLE'
      AND c.TABLE_SCHEMA NOT IN (N'locataire', N'dbo', N'sys', N'INFORMATION_SCHEMA');
    WHILE EXISTS (SELECT 1 FROM @restantes)
    BEGIN
        SET @progres = 0;
        DELETE FROM @bloquees;
        DECLARE tables_restantes CURSOR LOCAL FAST_FORWARD FOR SELECT nom FROM @restantes ORDER BY nom;
        OPEN tables_restantes;
        FETCH NEXT FROM tables_restantes INTO @table;
        WHILE @@FETCH_STATUS = 0
        BEGIN
            BEGIN TRY
                SET @sql = N'DELETE FROM ' + @table + N' WHERE locataire_id = @l; SET @n = @@ROWCOUNT;';
                EXEC sp_executesql @sql, N'@l UNIQUEIDENTIFIER, @n BIGINT OUTPUT', @l = @p_locataire, @n = @n OUTPUT;
                INSERT INTO @decompte (nom, n) VALUES (@table, @n);
                SET @progres = 1;
            END TRY
            BEGIN CATCH
                IF ERROR_NUMBER() <> 547 THROW;
                INSERT INTO @bloquees (nom) VALUES (@table);
            END CATCH;
            FETCH NEXT FROM tables_restantes INTO @table;
        END;
        CLOSE tables_restantes;
        DEALLOCATE tables_restantes;
        IF @progres = 0
            THROW 50003, N'locataire.detruire_tenant : dépendances circulaires entre tables', 1;
        DELETE FROM @restantes;
        INSERT INTO @restantes (nom) SELECT nom FROM @bloquees;
    END;
    EXEC sp_set_session_context @key = N'app.locataire_id', @value = NULL;
    UPDATE locataire.locataire SET motif_suspension = N'Données détruites (MT-09 b)', modifie_le = SYSDATETIMEOFFSET()
    WHERE locataire_id = @p_locataire;
    SELECT @json = N'{' + ISNULL(STRING_AGG(CONVERT(NVARCHAR(MAX), N'"'
                       + STRING_ESCAPE(REPLACE(REPLACE(nom, N'[', N''), N']', N''), 'json') + N'":' + CONVERT(NVARCHAR(20), n)), N',')
                       WITHIN GROUP (ORDER BY nom), N'') + N'}'
    FROM @decompte;
    SELECT @json AS decompte;
END;
--rollback DROP PROCEDURE locataire.detruire_tenant;

--changeset pci:locataire:sqlserver-009-destruction-droits
GRANT EXECUTE ON locataire.detruire_tenant TO ${role_application};
--rollback REVOKE EXECUTE ON locataire.detruire_tenant FROM ${role_application};

--changeset pci:locataire:sqlserver-010-fournisseur-colonnes-calculees
-- Critères de recherche du fournisseur d'identité dérivés du document JSON (voir le changeset PostgreSQL 011, ST-70 c).
ALTER TABLE locataire.locataire ADD
    emetteur AS CONVERT(VARCHAR(500), JSON_VALUE(fournisseur_identite, '$.emetteur')) PERSISTED,
    fournisseur_actif AS CONVERT(BIT, CASE WHEN JSON_VALUE(fournisseur_identite, '$.estActif') = 'true' THEN 1 ELSE 0 END) PERSISTED,
    visible_au_choix AS CONVERT(BIT, CASE WHEN JSON_VALUE(fournisseur_identite, '$.estVisibleAuChoix') = 'true' THEN 1 ELSE 0 END)
        PERSISTED;
--rollback ALTER TABLE locataire.locataire DROP COLUMN visible_au_choix, fournisseur_actif, emetteur;

--changeset pci:locataire:sqlserver-011-attestation-isolement
-- ST-70 c (MT-09 c, règle 2) : le login applicatif lit la politique pour attester l'isolement, comme pg_policy sur PostgreSQL.
-- VIEW DEFINITION ne permet ni de la modifier ni de la désactiver (ALTER ANY SECURITY POLICY reste refusé).
GRANT VIEW DEFINITION ON OBJECT::locataire.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::locataire.isolation FROM ${role_application};

--changeset pci:locataire:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE plateforme.avis_arret ADD version_ligne BIGINT NOT NULL CONSTRAINT df_avis_arret_version_ligne DEFAULT 0;
ALTER TABLE locataire.locataire ADD version_ligne BIGINT NOT NULL CONSTRAINT df_locataire_version_ligne DEFAULT 0;
ALTER TABLE plateforme.offre ADD version_ligne BIGINT NOT NULL CONSTRAINT df_offre_version_ligne DEFAULT 0;
ALTER TABLE plateforme.prefacture ADD version_ligne BIGINT NOT NULL CONSTRAINT df_prefacture_version_ligne DEFAULT 0;
ALTER TABLE plateforme.taxe ADD version_ligne BIGINT NOT NULL CONSTRAINT df_taxe_version_ligne DEFAULT 0;
--rollback ALTER TABLE plateforme.taxe DROP CONSTRAINT df_taxe_version_ligne; ALTER TABLE plateforme.taxe DROP COLUMN version_ligne;
--rollback ALTER TABLE plateforme.prefacture DROP CONSTRAINT df_prefacture_version_ligne; ALTER TABLE plateforme.prefacture DROP COLUMN version_ligne;
--rollback ALTER TABLE plateforme.offre DROP CONSTRAINT df_offre_version_ligne; ALTER TABLE plateforme.offre DROP COLUMN version_ligne;
--rollback ALTER TABLE locataire.locataire DROP CONSTRAINT df_locataire_version_ligne; ALTER TABLE locataire.locataire DROP COLUMN version_ligne;
--rollback ALTER TABLE plateforme.avis_arret DROP CONSTRAINT df_avis_arret_version_ligne; ALTER TABLE plateforme.avis_arret DROP COLUMN version_ligne;
