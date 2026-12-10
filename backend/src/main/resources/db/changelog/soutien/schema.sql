--liquibase formatted sql

--changeset pci:soutien:001-billets
-- Billets de soutien envoyés à l'éditeur (ST-68, ADR 0060). Persistance Spring Data JPA / Hibernate (ADR 0009). Le demandeur
-- est le sujet stable de son jeton, jamais son nom ; la capture est chiffrée (AES-256-GCM, clé par tenant) ; chaque consultation
-- de la capture par l'éditeur est consignée. Rien ne se supprime : un billet se ferme.
CREATE SCHEMA IF NOT EXISTS soutien;
CREATE TABLE soutien.billet (
    locataire_id             UUID          NOT NULL,
    id                       UUID          NOT NULL,
    demandeur                VARCHAR(255)  NOT NULL,
    titre                    VARCHAR(120)  NOT NULL,
    description              VARCHAR(4000) NOT NULL,
    ecran                    VARCHAR(300)  NOT NULL,
    a_capture                BOOLEAN       NOT NULL,
    cree_le                  TIMESTAMPTZ   NOT NULL,
    priorite                 VARCHAR(2)    NOT NULL CONSTRAINT billet_priorite_ck CHECK (priorite IN ('P1', 'P2', 'P3', 'P4')),
    statut                   VARCHAR(20)   NOT NULL CONSTRAINT billet_statut_ck
        CHECK (statut IN ('NOUVEAU', 'PRIS_EN_CHARGE', 'EN_ATTENTE_DEMANDEUR', 'RESOLU', 'FERME')),
    echeance_prise_en_charge TIMESTAMPTZ   NOT NULL,
    echeance_resolution      TIMESTAMPTZ   NOT NULL,
    pris_en_charge_le        TIMESTAMPTZ,
    resolu_le                TIMESTAMPTZ,
    CONSTRAINT billet_pk PRIMARY KEY (locataire_id, id)
);
CREATE INDEX billet_demandeur_ix ON soutien.billet (locataire_id, demandeur, cree_le DESC);
CREATE INDEX billet_file_ix ON soutien.billet (statut, priorite);
CREATE TABLE soutien.message_billet (
    locataire_id UUID          NOT NULL,
    id           UUID          NOT NULL,
    billet_id    UUID          NOT NULL,
    auteur       VARCHAR(20)   NOT NULL CONSTRAINT message_billet_auteur_ck CHECK (auteur IN ('DEMANDEUR', 'EDITEUR')),
    texte        VARCHAR(4000) NOT NULL,
    envoye_le    TIMESTAMPTZ   NOT NULL,
    CONSTRAINT message_billet_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT message_billet_billet_fk FOREIGN KEY (locataire_id, billet_id) REFERENCES soutien.billet (locataire_id, id)
);
CREATE INDEX message_billet_fil_ix ON soutien.message_billet (locataire_id, billet_id, envoye_le);
CREATE TABLE soutien.capture_billet (
    locataire_id UUID        NOT NULL,
    billet_id    UUID        NOT NULL,
    type_capture VARCHAR(10) NOT NULL CONSTRAINT capture_billet_type_ck CHECK (type_capture IN ('PNG', 'JPEG')),
    contenu      BYTEA       NOT NULL,
    CONSTRAINT capture_billet_pk PRIMARY KEY (locataire_id, billet_id),
    CONSTRAINT capture_billet_billet_fk FOREIGN KEY (locataire_id, billet_id) REFERENCES soutien.billet (locataire_id, id)
);
CREATE TABLE soutien.consultation_capture (
    locataire_id UUID         NOT NULL,
    id           UUID         NOT NULL,
    billet_id    UUID         NOT NULL,
    operateur    VARCHAR(255) NOT NULL,
    consultee_le TIMESTAMPTZ  NOT NULL,
    CONSTRAINT consultation_capture_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT consultation_capture_billet_fk FOREIGN KEY (locataire_id, billet_id) REFERENCES soutien.billet (locataire_id, id)
);
CREATE INDEX consultation_capture_billet_ix ON soutien.consultation_capture (locataire_id, billet_id, consultee_le);
--rollback DROP TABLE soutien.consultation_capture;
--rollback DROP TABLE soutien.capture_billet;
--rollback DROP TABLE soutien.message_billet;
--rollback DROP TABLE soutien.billet;
--rollback DROP SCHEMA soutien;

--changeset pci:soutien:002-isolation
-- Le tenant voit ses billets ; le soutien de l'éditeur, en portée plateforme, voit ceux de tous les tenants (ADR 0060).
ALTER TABLE soutien.billet ENABLE ROW LEVEL SECURITY;
ALTER TABLE soutien.billet FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON soutien.billet
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid
        OR current_setting('app.portee', true) = 'plateforme')
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid
        OR current_setting('app.portee', true) = 'plateforme');
ALTER TABLE soutien.message_billet ENABLE ROW LEVEL SECURITY;
ALTER TABLE soutien.message_billet FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON soutien.message_billet
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid
        OR current_setting('app.portee', true) = 'plateforme')
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid
        OR current_setting('app.portee', true) = 'plateforme');
ALTER TABLE soutien.capture_billet ENABLE ROW LEVEL SECURITY;
ALTER TABLE soutien.capture_billet FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON soutien.capture_billet
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid
        OR current_setting('app.portee', true) = 'plateforme')
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE soutien.consultation_capture ENABLE ROW LEVEL SECURITY;
ALTER TABLE soutien.consultation_capture FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON soutien.consultation_capture
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid
        OR current_setting('app.portee', true) = 'plateforme')
    WITH CHECK (current_setting('app.portee', true) = 'plateforme');
GRANT USAGE ON SCHEMA soutien TO ${role_application};
-- Le suivi d'un billet change (UPDATE) ; messages, capture et consultations ne font que s'ajouter ; rien ne se supprime.
GRANT SELECT, INSERT, UPDATE ON soutien.billet TO ${role_application};
GRANT SELECT, INSERT ON soutien.message_billet, soutien.capture_billet, soutien.consultation_capture TO ${role_application};
--rollback REVOKE ALL ON soutien.billet, soutien.message_billet, soutien.capture_billet, soutien.consultation_capture FROM ${role_application};
--rollback REVOKE USAGE ON SCHEMA soutien FROM ${role_application};

--changeset pci:soutien:003-insertion-par-le-tenant
-- Seul le tenant ouvre un billet : la portée plateforme lit et met à jour (suivi), elle n'insère jamais dans un tenant. Un
-- identifiant de billet est unique toutes organisations confondues, ce qui rend sûre la lecture par identifiant de la console.
DROP POLICY isolation_locataire ON soutien.billet;
CREATE POLICY isolation_locataire ON soutien.billet FOR SELECT
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid
        OR current_setting('app.portee', true) = 'plateforme');
CREATE POLICY insertion_locataire ON soutien.billet FOR INSERT
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
CREATE POLICY suivi_locataire ON soutien.billet FOR UPDATE
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid
        OR current_setting('app.portee', true) = 'plateforme')
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid
        OR current_setting('app.portee', true) = 'plateforme');
CREATE UNIQUE INDEX billet_id_uk ON soutien.billet (id);
-- La file de l'éditeur se trie par échéance de l'étape en cours (prise en charge, puis résolution).
DROP INDEX soutien.billet_file_ix;
CREATE INDEX billet_echeance_courante_ix ON soutien.billet
    ((CASE WHEN pris_en_charge_le IS NULL THEN echeance_prise_en_charge ELSE echeance_resolution END), id);
--rollback DROP INDEX soutien.billet_echeance_courante_ix;
--rollback CREATE INDEX billet_file_ix ON soutien.billet (statut, priorite);
--rollback DROP INDEX soutien.billet_id_uk;
--rollback DROP POLICY suivi_locataire ON soutien.billet;
--rollback DROP POLICY insertion_locataire ON soutien.billet;
--rollback DROP POLICY isolation_locataire ON soutien.billet;
--rollback CREATE POLICY isolation_locataire ON soutien.billet USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid OR current_setting('app.portee', true) = 'plateforme') WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid OR current_setting('app.portee', true) = 'plateforme');
