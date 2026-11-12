--liquibase formatted sql

--changeset pci:retention:001-politique-et-registre
-- MT-08 b : durées de conservation fixées par le tenant (aucune par défaut) et registre des purges, en ajout seul (ADR 0015).
CREATE SCHEMA IF NOT EXISTS retention;
CREATE TABLE retention.politique (
    locataire_id UUID  NOT NULL,
    durees       JSONB NOT NULL DEFAULT '{}'::jsonb,
    CONSTRAINT politique_pk PRIMARY KEY (locataire_id)
);
CREATE TABLE retention.purge (
    locataire_id UUID        NOT NULL,
    id           UUID        NOT NULL,
    categorie    VARCHAR(40) NOT NULL,
    avant        TIMESTAMPTZ NOT NULL,
    detruites    INTEGER     NOT NULL CONSTRAINT purge_detruites_ck CHECK (detruites > 0),
    executee_le  TIMESTAMPTZ NOT NULL,
    CONSTRAINT purge_pk PRIMARY KEY (locataire_id, id)
);
CREATE INDEX purge_recentes_ix ON retention.purge (locataire_id, executee_le DESC);
ALTER TABLE retention.politique ENABLE ROW LEVEL SECURITY;
ALTER TABLE retention.politique FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON retention.politique
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE retention.purge ENABLE ROW LEVEL SECURITY;
ALTER TABLE retention.purge FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON retention.purge
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT USAGE ON SCHEMA retention TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON retention.politique TO ${role_application};
GRANT SELECT, INSERT ON retention.purge TO ${role_application};
--rollback DROP TABLE retention.purge;
--rollback DROP TABLE retention.politique;
--rollback DROP SCHEMA retention;

--changeset pci:retention:002-fonction-purge splitStatements:false
-- ADR 0015 : seule cette fonction détruit. Liste blanche des catégories (aucun SQL dynamique), tenant de la transaction exigé ;
-- la RLS forcée s'applique aussi au propriétaire : seules les lignes du tenant sont visibles. États terminés seulement.
CREATE FUNCTION retention.purger(p_categorie TEXT, p_locataire UUID, p_avant TIMESTAMPTZ, p_limite INTEGER) RETURNS INTEGER
    LANGUAGE plpgsql SECURITY DEFINER SET search_path = pg_catalog, pg_temp AS $$
DECLARE
    v_detruites INTEGER;
BEGIN
    IF p_locataire IS NULL OR p_locataire IS DISTINCT FROM NULLIF(current_setting('app.locataire_id', true), '')::uuid THEN
        RAISE EXCEPTION 'retention.purger : tenant différent de celui de la transaction' USING ERRCODE = '42501';
    END IF;
    IF p_avant IS NULL OR p_limite IS NULL OR p_limite < 1 OR p_limite > 5000 THEN
        RAISE EXCEPTION 'retention.purger : date limite absente ou lot hors 1-5000' USING ERRCODE = '22023';
    END IF;
    IF p_categorie = 'TRACES_MESSAGES' THEN
        DELETE FROM integration.message WHERE ctid IN (SELECT ctid FROM integration.message WHERE locataire_id = p_locataire
            AND statut IN ('TRAITE', 'SANS_EFFET') AND recu_le < p_avant ORDER BY recu_le LIMIT p_limite);
    ELSIF p_categorie = 'NOTIFICATIONS' THEN
        DELETE FROM notification.notification WHERE ctid IN (SELECT ctid FROM notification.notification
            WHERE locataire_id = p_locataire AND statut IN ('ENVOYEE', 'ECHEC') AND preparee < p_avant ORDER BY preparee LIMIT p_limite);
    ELSIF p_categorie = 'CONSULTATIONS_SENSIBLES' THEN
        DELETE FROM audit.consultation_sensible WHERE ctid IN (SELECT ctid FROM audit.consultation_sensible
            WHERE locataire_id = p_locataire AND horodatage < p_avant ORDER BY horodatage LIMIT p_limite);
    ELSE
        RAISE EXCEPTION 'retention.purger : catégorie inconnue' USING ERRCODE = '22023';
    END IF;
    GET DIAGNOSTICS v_detruites = ROW_COUNT;
    RETURN v_detruites;
END;
$$;
REVOKE ALL ON FUNCTION retention.purger(TEXT, UUID, TIMESTAMPTZ, INTEGER) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION retention.purger(TEXT, UUID, TIMESTAMPTZ, INTEGER) TO ${role_application};
--rollback DROP FUNCTION retention.purger(TEXT, UUID, TIMESTAMPTZ, INTEGER);
