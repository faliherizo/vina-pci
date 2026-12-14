--liquibase formatted sql

--changeset pci:securite:sqlserver-001-schema
-- ST-70 b (ADR 0067) : équivalent SQL Server de la RLS forcée de PostgreSQL (ADR 0004). Les prédicats lisent le contexte de session
-- que pose ContexteSessionSqlServer (app.locataire_id, app.portee) ; un contexte absent ne laisse rien voir ni écrire (échec fermé).
-- Les politiques s'appliquent à tous les utilisateurs, propriétaire compris ; pci_application n'a aucun droit sur ce schéma.
CREATE SCHEMA securite;
--rollback DROP SCHEMA securite;

--changeset pci:securite:sqlserver-002-predicat-locataire splitStatements:false
-- Une ligne n'est visible et inscriptible que dans la session du tenant qui la porte.
CREATE FUNCTION securite.predicat_locataire(@locataire_id UNIQUEIDENTIFIER)
RETURNS TABLE
WITH SCHEMABINDING
AS
RETURN SELECT 1 AS admis
       WHERE @locataire_id = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id')));
--rollback DROP FUNCTION securite.predicat_locataire;

--changeset pci:securite:sqlserver-003-predicat-registre splitStatements:false
-- Registre des tenants : le tenant voit sa ligne, la portée plateforme voit tout le registre.
CREATE FUNCTION securite.predicat_registre(@locataire_id UNIQUEIDENTIFIER)
RETURNS TABLE
WITH SCHEMABINDING
AS
RETURN SELECT 1 AS admis
       WHERE @locataire_id = TRY_CONVERT(UNIQUEIDENTIFIER, CONVERT(NVARCHAR(36), SESSION_CONTEXT(N'app.locataire_id')))
          OR CONVERT(NVARCHAR(20), SESSION_CONTEXT(N'app.portee')) = N'plateforme';
--rollback DROP FUNCTION securite.predicat_registre;

--changeset pci:securite:sqlserver-004-predicat-plateforme splitStatements:false
-- Portée plateforme (ADR 0011) : console de l'éditeur, posée par le seul module locataire. SQL Server exige qu'un prédicat reçoive une
-- colonne de la table protégée : l'argument n'est pas lu.
CREATE FUNCTION securite.predicat_plateforme(@colonne SQL_VARIANT)
RETURNS TABLE
WITH SCHEMABINDING
AS
RETURN SELECT 1 AS admis
       WHERE CONVERT(NVARCHAR(20), SESSION_CONTEXT(N'app.portee')) = N'plateforme';
--rollback DROP FUNCTION securite.predicat_plateforme;
