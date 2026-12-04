--liquibase formatted sql

--changeset pci:notification:002-avis-dans-l-application
-- ST-32 : avis dans l'application (type et moment seulement, aucune donnée de l'événement), lectures propres à chaque utilisateur
-- (sujet stable du fournisseur d'identité, jamais son nom), repère « tout marquer comme lu », paramètres du tenant (canal courriel).
CREATE TABLE notification.avis (
    locataire_id UUID        NOT NULL,
    id           UUID        NOT NULL,
    type         VARCHAR(40) NOT NULL,
    emis_le      TIMESTAMPTZ NOT NULL,
    CONSTRAINT avis_pk PRIMARY KEY (locataire_id, id)
);
CREATE INDEX avis_recents_ix ON notification.avis (locataire_id, emis_le DESC);
CREATE TABLE notification.avis_lecture (
    locataire_id UUID         NOT NULL,
    avis_id      UUID         NOT NULL,
    sujet        VARCHAR(255) NOT NULL,
    lu_le        TIMESTAMPTZ  NOT NULL,
    CONSTRAINT avis_lecture_pk PRIMARY KEY (locataire_id, avis_id, sujet),
    CONSTRAINT avis_lecture_avis_fk FOREIGN KEY (locataire_id, avis_id) REFERENCES notification.avis (locataire_id, id)
);
CREATE TABLE notification.repere_lecture (
    locataire_id UUID         NOT NULL,
    sujet        VARCHAR(255) NOT NULL,
    lu_jusqua    TIMESTAMPTZ  NOT NULL,
    CONSTRAINT repere_lecture_pk PRIMARY KEY (locataire_id, sujet)
);
CREATE TABLE notification.parametres (
    locataire_id   UUID    NOT NULL,
    courriel_actif BOOLEAN NOT NULL,
    CONSTRAINT parametres_notification_pk PRIMARY KEY (locataire_id)
);
ALTER TABLE notification.avis ENABLE ROW LEVEL SECURITY;
ALTER TABLE notification.avis FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON notification.avis
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE notification.avis_lecture ENABLE ROW LEVEL SECURITY;
ALTER TABLE notification.avis_lecture FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON notification.avis_lecture
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE notification.repere_lecture ENABLE ROW LEVEL SECURITY;
ALTER TABLE notification.repere_lecture FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON notification.repere_lecture
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE notification.parametres ENABLE ROW LEVEL SECURITY;
ALTER TABLE notification.parametres FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON notification.parametres
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT SELECT, INSERT ON notification.avis TO ${role_application};
GRANT SELECT, INSERT ON notification.avis_lecture TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON notification.repere_lecture TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON notification.parametres TO ${role_application};
--rollback DROP TABLE notification.parametres;
--rollback DROP TABLE notification.repere_lecture;
--rollback DROP TABLE notification.avis_lecture;
--rollback DROP TABLE notification.avis;
