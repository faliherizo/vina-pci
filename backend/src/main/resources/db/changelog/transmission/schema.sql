--liquibase formatted sql

--changeset pci:transmission:001-boite-envoi-et-designation
-- ST-07 a : boîte d'envoi des transmissions externes (charge minimisée, aucune donnée du patient) et déclencheur désigné par le tenant.
CREATE SCHEMA IF NOT EXISTS transmission;
CREATE TABLE transmission.transmission (
    locataire_id   UUID         NOT NULL,
    id             UUID         NOT NULL,
    destination    VARCHAR(30)  NOT NULL,
    charge         JSONB        NOT NULL,
    preparee_le    TIMESTAMPTZ  NOT NULL,
    statut         VARCHAR(20)  NOT NULL,
    tentatives     INTEGER      NOT NULL,
    prochain_essai TIMESTAMPTZ  NOT NULL,
    motif          VARCHAR(200),
    transmise_le   TIMESTAMPTZ,
    CONSTRAINT transmission_pk PRIMARY KEY (locataire_id, id)
);
CREATE INDEX transmission_echues_ix ON transmission.transmission (locataire_id, prochain_essai) WHERE statut = 'EN_ATTENTE';
CREATE INDEX transmission_recentes_ix ON transmission.transmission (locataire_id, preparee_le DESC);
CREATE TABLE transmission.designation (
    locataire_id     UUID  NOT NULL,
    etat_declencheur UUID,
    programmes       JSONB NOT NULL DEFAULT '[]'::jsonb,
    CONSTRAINT designation_pk PRIMARY KEY (locataire_id)
);
ALTER TABLE transmission.transmission ENABLE ROW LEVEL SECURITY;
ALTER TABLE transmission.transmission FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON transmission.transmission
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE transmission.designation ENABLE ROW LEVEL SECURITY;
ALTER TABLE transmission.designation FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON transmission.designation
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT USAGE ON SCHEMA transmission TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON transmission.transmission, transmission.designation TO ${role_application};
--rollback DROP TABLE transmission.designation;
--rollback DROP TABLE transmission.transmission;
--rollback DROP SCHEMA transmission;

--changeset pci:transmission:002-portages-vers-admission
-- ST-28 (ADR 0038) : renvoi du statut de porteur au système d'admission, désactivé par défaut.
ALTER TABLE transmission.designation ADD COLUMN portages_admission boolean NOT NULL DEFAULT false;
--rollback ALTER TABLE transmission.designation DROP COLUMN portages_admission;

--changeset pci:transmission:003-declarations-manuelles
-- ST-76 (addenda 05, réponses E-115 et E-117) : déclarations SI-SPIN saisies à la main si l'interface n'est pas en service ; sujet de
-- la personne qui a saisi la déclaration (le moment est celui de la transmission).
ALTER TABLE transmission.designation ADD COLUMN declarations_manuelles boolean NOT NULL DEFAULT false;
ALTER TABLE transmission.transmission ADD COLUMN saisie_par VARCHAR(200);
CREATE INDEX transmission_statut_ix ON transmission.transmission (locataire_id, statut, preparee_le);
--rollback DROP INDEX transmission.transmission_statut_ix;
--rollback ALTER TABLE transmission.transmission DROP COLUMN saisie_par;
--rollback ALTER TABLE transmission.designation DROP COLUMN declarations_manuelles;
