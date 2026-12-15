--liquibase formatted sql

--changeset pci:extraction:002-roles-rapports splitStatements:false
-- ST-74 (ADR 0064, B.2.5, E-118, E-119) : accès ODBC en lecture à un schéma de rapports dé-identifié.
-- pci_rapports possède les vues : sans connexion, sans BYPASSRLS ; les politiques « rapports_* » ci-dessous lui ouvrent les seules
-- rangées du tenant du compte ODBC connecté (session_user). pci_odbc regroupe les comptes ODBC : lecture des vues, rien d'autre.
-- Les rôles sont communs à la grappe : créés seulement s'ils manquent. Le rôle qui migre doit pouvoir créer des rôles (CREATEROLE).
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'pci_rapports') THEN
        CREATE ROLE pci_rapports NOLOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOBYPASSRLS;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'pci_odbc') THEN
        CREATE ROLE pci_odbc NOLOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOBYPASSRLS;
    END IF;
END
$$;
--rollback SELECT 1;

--changeset pci:extraction:003-comptes-odbc
-- Comptes ODBC des tenants et sel de pseudonymisation de chaque tenant. Écrits seulement par les fonctions de gestion ci-dessous ;
-- l'API lit la liste des comptes de son tenant (RLS).
CREATE SCHEMA IF NOT EXISTS rapports_interne;
CREATE TABLE rapports_interne.compte_odbc (
    locataire_id UUID        NOT NULL,
    nom_role     VARCHAR(63) NOT NULL,
    libelle      VARCHAR(80) NOT NULL,
    cree_par     VARCHAR(255) NOT NULL,
    cree_le      TIMESTAMPTZ NOT NULL,
    renouvele_le TIMESTAMPTZ,
    revoque_le   TIMESTAMPTZ,
    CONSTRAINT compte_odbc_pk PRIMARY KEY (locataire_id, nom_role),
    CONSTRAINT compte_odbc_role_uk UNIQUE (nom_role),
    CONSTRAINT compte_odbc_nom_ck CHECK (nom_role ~ '^odbc_[0-9a-f]{16}$')
);
CREATE TABLE rapports_interne.sel_locataire (
    locataire_id UUID  NOT NULL,
    sel          BYTEA NOT NULL,
    CONSTRAINT sel_locataire_pk PRIMARY KEY (locataire_id),
    CONSTRAINT sel_locataire_longueur_ck CHECK (length(sel) = 32)
);
ALTER TABLE rapports_interne.compte_odbc ENABLE ROW LEVEL SECURITY;
ALTER TABLE rapports_interne.compte_odbc FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON rapports_interne.compte_odbc
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
-- Le propriétaire des vues retrouve le seul compte de la session ODBC en cours, s'il n'est pas révoqué.
CREATE POLICY rapports_session ON rapports_interne.compte_odbc FOR SELECT TO pci_rapports
    USING (nom_role = session_user AND revoque_le IS NULL);
ALTER TABLE rapports_interne.sel_locataire ENABLE ROW LEVEL SECURITY;
ALTER TABLE rapports_interne.sel_locataire FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON rapports_interne.sel_locataire
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
REVOKE ALL ON SCHEMA rapports_interne FROM PUBLIC;
GRANT USAGE ON SCHEMA rapports_interne TO pci_rapports;
GRANT USAGE ON SCHEMA rapports_interne TO ${role_application};
GRANT SELECT ON rapports_interne.compte_odbc TO pci_rapports;
GRANT SELECT ON rapports_interne.sel_locataire TO pci_rapports;
-- L'API liste les comptes de son tenant ; elle ne lit jamais le sel et n'écrit que par les fonctions de gestion.
GRANT SELECT ON rapports_interne.compte_odbc TO ${role_application};
--rollback DROP SCHEMA rapports_interne CASCADE;

--changeset pci:extraction:004-tenant-du-compte splitStatements:false
-- Tenant du compte ODBC de la session : jamais un paramètre fourni par le client (ADR 0064). NULL hors session ODBC : rien n'est lu.
-- Une fonction appelée dans une vue s'exécute sous l'identité de l'appelant, pas du propriétaire de la vue : SECURITY DEFINER au
-- nom de pci_rapports, seul rôle à lire compte_odbc par la politique rapports_session.
CREATE FUNCTION rapports_interne.locataire_du_compte() RETURNS UUID
    LANGUAGE sql STABLE SECURITY DEFINER
    SET search_path = pg_catalog, pg_temp
AS $$
    SELECT c.locataire_id FROM rapports_interne.compte_odbc c WHERE c.nom_role = session_user AND c.revoque_le IS NULL
$$;
ALTER FUNCTION rapports_interne.locataire_du_compte() OWNER TO pci_rapports;
REVOKE ALL ON FUNCTION rapports_interne.locataire_du_compte() FROM PUBLIC;
GRANT EXECUTE ON FUNCTION rapports_interne.locataire_du_compte() TO pci_rapports;
GRANT EXECUTE ON FUNCTION rapports_interne.locataire_du_compte() TO pci_odbc;
--rollback DROP FUNCTION rapports_interne.locataire_du_compte();

--changeset pci:extraction:005-politiques-rapports splitStatements:false
-- Sur chaque table lue par les vues : une politique permissive ouvre au propriétaire des vues les rangées du tenant du compte, une
-- politique restrictive l'y limite. Sans elle, un compte ODBC qui positionnerait lui-même app.locataire_id lirait un autre tenant
-- par la politique isolation_locataire.
DO $$
DECLARE
    t TEXT;
BEGIN
    FOREACH t IN ARRAY ARRAY['surveillance.cas', 'surveillance.definition', 'alerte.portage', 'precaution.precaution',
            'eclosion.eclosion', 'exposition.exposition', 'parcours.sejour', 'organisation.installation',
            'referentiel.valeur_catalogue', 'rapports_interne.sel_locataire'] LOOP
        EXECUTE format('CREATE POLICY rapports_lecture ON %s FOR SELECT TO pci_rapports '
            || 'USING (locataire_id = (SELECT rapports_interne.locataire_du_compte()))', t);
        EXECUTE format('CREATE POLICY rapports_restriction ON %s AS RESTRICTIVE FOR SELECT TO pci_rapports '
            || 'USING (locataire_id = (SELECT rapports_interne.locataire_du_compte()))', t);
        EXECUTE format('GRANT SELECT ON %s TO pci_rapports', t);
    END LOOP;
END
$$;
GRANT USAGE ON SCHEMA surveillance, alerte, precaution, eclosion, exposition, parcours, organisation, referentiel TO pci_rapports;
--rollback SELECT 1;

--changeset pci:extraction:006-vues-rapports
-- Vues dé-identifiées (E-119) : ni nom, ni NAM, ni identifiant d'usager, ni date de naissance, ni texte libre, ni auteur. L'usager est
-- un pseudonyme stable par tenant : SHA-256 de l'identifiant interne précédé d'un sel secret de 32 octets propre au tenant, que les
-- comptes ODBC ne lisent pas. Ces vues sont un contrat de données : une colonne retirée est un changement cassant (ADR 0064).
CREATE SCHEMA IF NOT EXISTS rapports;
CREATE VIEW rapports.cas WITH (security_barrier = true) AS
SELECT c.id AS cas_id,
       encode(sha256(s.sel || convert_to(c.patient_id::text, 'UTF8')), 'hex') AS usager,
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

CREATE VIEW rapports.portages WITH (security_barrier = true) AS
SELECT p.id AS portage_id,
       encode(sha256(s.sel || convert_to(p.patient_id::text, 'UTF8')), 'hex') AS usager,
       a.code AS agent,
       p.debut,
       p.fin,
       m.code AS motif_fin,
       p.cas_id
FROM alerte.portage p
JOIN rapports_interne.sel_locataire s ON s.locataire_id = p.locataire_id
LEFT JOIN referentiel.valeur_catalogue a ON a.locataire_id = p.locataire_id AND a.id = p.agent_id
LEFT JOIN referentiel.valeur_catalogue m ON m.locataire_id = p.locataire_id AND m.id = p.motif_fin_id;

CREATE VIEW rapports.precautions WITH (security_barrier = true) AS
SELECT p.id AS precaution_id,
       encode(sha256(s.sel || convert_to(p.patient_id::text, 'UTF8')), 'hex') AS usager,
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

CREATE VIEW rapports.eclosions WITH (security_barrier = true) AS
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

CREATE VIEW rapports.expositions WITH (security_barrier = true) AS
SELECT x.id AS exposition_id,
       encode(sha256(s.sel || convert_to(x.patient_id::text, 'UTF8')), 'hex') AS usager,
       t.code AS type,
       i.code AS installation,
       x.debut,
       x.fin,
       x.provenance
FROM exposition.exposition x
JOIN rapports_interne.sel_locataire s ON s.locataire_id = x.locataire_id
LEFT JOIN referentiel.valeur_catalogue t ON t.locataire_id = x.locataire_id AND t.id = x.type_id
LEFT JOIN organisation.installation i ON i.locataire_id = x.locataire_id AND i.id = x.installation_id;

-- Dénominateurs : séjours (jours-présence, admissions) sans numéro de visite.
CREATE VIEW rapports.sejours WITH (security_barrier = true) AS
SELECT j.id AS sejour_id,
       encode(sha256(s.sel || convert_to(j.patient_id::text, 'UTF8')), 'hex') AS usager,
       i.code AS installation,
       j.type_admission_code AS type_admission,
       j.admis_le,
       j.sorti_le
FROM parcours.sejour j
JOIN rapports_interne.sel_locataire s ON s.locataire_id = j.locataire_id
LEFT JOIN organisation.installation i ON i.locataire_id = j.locataire_id AND i.id = j.installation_id;

ALTER VIEW rapports.cas OWNER TO pci_rapports;
ALTER VIEW rapports.portages OWNER TO pci_rapports;
ALTER VIEW rapports.precautions OWNER TO pci_rapports;
ALTER VIEW rapports.eclosions OWNER TO pci_rapports;
ALTER VIEW rapports.expositions OWNER TO pci_rapports;
ALTER VIEW rapports.sejours OWNER TO pci_rapports;
REVOKE ALL ON SCHEMA rapports FROM PUBLIC;
GRANT USAGE ON SCHEMA rapports TO pci_odbc;
GRANT SELECT ON ALL TABLES IN SCHEMA rapports TO pci_odbc;
--rollback DROP SCHEMA rapports CASCADE;

--changeset pci:extraction:007-gestion-comptes-odbc splitStatements:false
-- Gestion des comptes par l'API (rôle applicatif, sans CREATEROLE) au moyen de procédures SECURITY DEFINER bornées, appelées en
-- procédures stockées JPA (CALL) :
-- - le tenant est celui de la session de l'API (app.locataire_id), jamais un paramètre ;
-- - le nom du rôle suit un motif fixe, le mot de passe n'arrive qu'en vérificateur SCRAM-SHA-256 (jamais en clair, pas même dans un
--   journal du SGBD) ;
-- - le compte créé ne reçoit que l'appartenance à pci_odbc.
CREATE FUNCTION rapports_interne.tenant_de_la_session() RETURNS UUID
    LANGUAGE plpgsql STABLE
    SET search_path = pg_catalog, pg_temp
AS $$
DECLARE
    tenant UUID := NULLIF(current_setting('app.locataire_id', true), '')::uuid;
BEGIN
    IF tenant IS NULL THEN
        RAISE EXCEPTION 'tenant de la session absent' USING ERRCODE = '42501';
    END IF;
    RETURN tenant;
END
$$;

CREATE FUNCTION rapports_interne.verifier_verificateur(p_verificateur TEXT) RETURNS VOID
    LANGUAGE plpgsql IMMUTABLE
    SET search_path = pg_catalog, pg_temp
AS $$
BEGIN
    IF p_verificateur IS NULL
            OR p_verificateur !~ '^SCRAM-SHA-256\$4096:[A-Za-z0-9+/]+=*\$[A-Za-z0-9+/]+=*:[A-Za-z0-9+/]+=*$' THEN
        RAISE EXCEPTION 'vérificateur SCRAM-SHA-256 attendu' USING ERRCODE = '22023';
    END IF;
END
$$;

CREATE PROCEDURE rapports_interne.creer_compte(p_nom TEXT, p_libelle TEXT, p_cree_par TEXT, p_verificateur TEXT)
    LANGUAGE plpgsql SECURITY DEFINER
    SET search_path = pg_catalog, pg_temp
AS $$
DECLARE
    tenant UUID := rapports_interne.tenant_de_la_session();
BEGIN
    IF p_nom IS NULL OR p_nom !~ '^odbc_[0-9a-f]{16}$' THEN
        RAISE EXCEPTION 'nom de compte ODBC invalide' USING ERRCODE = '22023';
    END IF;
    PERFORM rapports_interne.verifier_verificateur(p_verificateur);
    EXECUTE format('CREATE ROLE %I LOGIN INHERIT NOSUPERUSER NOCREATEDB NOCREATEROLE NOBYPASSRLS NOREPLICATION '
        || 'CONNECTION LIMIT 5 PASSWORD %L IN ROLE pci_odbc', p_nom, p_verificateur);
    INSERT INTO rapports_interne.compte_odbc (locataire_id, nom_role, libelle, cree_par, cree_le)
    VALUES (tenant, p_nom, p_libelle, p_cree_par, clock_timestamp());
    INSERT INTO rapports_interne.sel_locataire (locataire_id, sel)
    VALUES (tenant, decode(replace(gen_random_uuid()::text || gen_random_uuid()::text, '-', ''), 'hex'))
    ON CONFLICT (locataire_id) DO NOTHING;
END
$$;

CREATE PROCEDURE rapports_interne.renouveler_compte(p_nom TEXT, p_verificateur TEXT)
    LANGUAGE plpgsql SECURITY DEFINER
    SET search_path = pg_catalog, pg_temp
AS $$
DECLARE
    tenant UUID := rapports_interne.tenant_de_la_session();
BEGIN
    PERFORM rapports_interne.verifier_verificateur(p_verificateur);
    UPDATE rapports_interne.compte_odbc SET renouvele_le = clock_timestamp()
    WHERE locataire_id = tenant AND nom_role = p_nom AND revoque_le IS NULL;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'compte ODBC introuvable' USING ERRCODE = 'P0002';
    END IF;
    EXECUTE format('ALTER ROLE %I PASSWORD %L', p_nom, p_verificateur);
END
$$;

CREATE PROCEDURE rapports_interne.revoquer_compte(p_nom TEXT)
    LANGUAGE plpgsql SECURITY DEFINER
    SET search_path = pg_catalog, pg_temp
AS $$
DECLARE
    tenant UUID := rapports_interne.tenant_de_la_session();
BEGIN
    UPDATE rapports_interne.compte_odbc SET revoque_le = clock_timestamp()
    WHERE locataire_id = tenant AND nom_role = p_nom AND revoque_le IS NULL;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'compte ODBC introuvable' USING ERRCODE = 'P0002';
    END IF;
    -- Le rôle est supprimé ; une session déjà ouverte ne lit plus rien, la politique exigeant un compte non révoqué.
    EXECUTE format('DROP ROLE %I', p_nom);
END
$$;

REVOKE ALL ON FUNCTION rapports_interne.tenant_de_la_session() FROM PUBLIC;
REVOKE ALL ON FUNCTION rapports_interne.verifier_verificateur(TEXT) FROM PUBLIC;
REVOKE ALL ON PROCEDURE rapports_interne.creer_compte(TEXT, TEXT, TEXT, TEXT) FROM PUBLIC;
REVOKE ALL ON PROCEDURE rapports_interne.renouveler_compte(TEXT, TEXT) FROM PUBLIC;
REVOKE ALL ON PROCEDURE rapports_interne.revoquer_compte(TEXT) FROM PUBLIC;
GRANT EXECUTE ON PROCEDURE rapports_interne.creer_compte(TEXT, TEXT, TEXT, TEXT) TO ${role_application};
GRANT EXECUTE ON PROCEDURE rapports_interne.renouveler_compte(TEXT, TEXT) TO ${role_application};
GRANT EXECUTE ON PROCEDURE rapports_interne.revoquer_compte(TEXT) TO ${role_application};
--rollback DROP PROCEDURE rapports_interne.revoquer_compte(TEXT);
--rollback DROP PROCEDURE rapports_interne.renouveler_compte(TEXT, TEXT);
--rollback DROP PROCEDURE rapports_interne.creer_compte(TEXT, TEXT, TEXT, TEXT);
--rollback DROP FUNCTION rapports_interne.verifier_verificateur(TEXT);
--rollback DROP FUNCTION rapports_interne.tenant_de_la_session();

--changeset pci:extraction:008-role-supprime-avec-le-compte splitStatements:false
-- La destruction d'un tenant (locataire.detruire_tenant, ADR 0017) efface les lignes de compte_odbc sans connaître les rôles du
-- SGBD : sans ce déclencheur, chaque compte encore actif laisserait un rôle de connexion orphelin, mot de passe compris.
CREATE FUNCTION rapports_interne.supprimer_role_du_compte() RETURNS TRIGGER
    LANGUAGE plpgsql SECURITY DEFINER
    SET search_path = pg_catalog, pg_temp
AS $$
BEGIN
    EXECUTE format('DROP ROLE IF EXISTS %I', OLD.nom_role);
    RETURN OLD;
END
$$;

REVOKE ALL ON FUNCTION rapports_interne.supprimer_role_du_compte() FROM PUBLIC;

CREATE TRIGGER role_supprime_avec_le_compte
    AFTER DELETE ON rapports_interne.compte_odbc
    FOR EACH ROW WHEN (OLD.revoque_le IS NULL)
    EXECUTE FUNCTION rapports_interne.supprimer_role_du_compte();
--rollback DROP TRIGGER role_supprime_avec_le_compte ON rapports_interne.compte_odbc;
--rollback DROP FUNCTION rapports_interne.supprimer_role_du_compte();

--changeset pci:extraction:009-mode-du-compte
-- Mode du compte (ST-77, ADR 0064), colonne commune aux deux moteurs : PostgreSQL ne connaît que MOT_DE_PASSE (rôle à vérificateur
-- SCRAM) ; ENTRA, identité Entra ID rattachée, n'existe que sur Azure SQL.
ALTER TABLE rapports_interne.compte_odbc ADD COLUMN mode VARCHAR(20) NOT NULL DEFAULT 'MOT_DE_PASSE';
ALTER TABLE rapports_interne.compte_odbc ADD CONSTRAINT compte_odbc_mode_ck CHECK (mode = 'MOT_DE_PASSE');
--rollback ALTER TABLE rapports_interne.compte_odbc DROP CONSTRAINT compte_odbc_mode_ck;
--rollback ALTER TABLE rapports_interne.compte_odbc DROP COLUMN mode;
