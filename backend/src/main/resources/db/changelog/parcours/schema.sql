--liquibase formatted sql

--changeset pci:parcours:001-sejour
-- Séjours et mouvements (ST-01, ST-04), alimentés par les systèmes sources. Persistance Spring Data JPA / Hibernate (ADR 0009) ;
-- références logiques au patient, à l'installation et à l'unité (aucune clé étrangère vers un autre module).
CREATE SCHEMA IF NOT EXISTS parcours;
CREATE TABLE parcours.sejour (
    locataire_id    UUID        NOT NULL,
    id              UUID        NOT NULL,
    patient_id      UUID        NOT NULL,
    installation_id UUID        NOT NULL,
    numero_visite   VARCHAR(30) NOT NULL,
    admis_le        TIMESTAMP   NOT NULL,
    sorti_le        TIMESTAMP,
    cree_le         TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT sejour_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT sejour_visite_uk UNIQUE (locataire_id, installation_id, numero_visite),
    CONSTRAINT sejour_periode_ck CHECK (sorti_le IS NULL OR sorti_le >= admis_le)
);
CREATE INDEX sejour_patient_ix ON parcours.sejour (locataire_id, patient_id, admis_le DESC);
CREATE TABLE parcours.mouvement (
    locataire_id UUID        NOT NULL,
    sejour_id    UUID        NOT NULL,
    rang         INTEGER     NOT NULL,
    unite_id     UUID        NOT NULL,
    debut        TIMESTAMP   NOT NULL,
    nature       VARCHAR(20) NOT NULL CONSTRAINT mouvement_nature_ck CHECK (nature IN ('ADMISSION', 'TRANSFERT')),
    CONSTRAINT mouvement_pk PRIMARY KEY (locataire_id, sejour_id, rang),
    CONSTRAINT mouvement_sejour_fk FOREIGN KEY (locataire_id, sejour_id) REFERENCES parcours.sejour (locataire_id, id)
);
--rollback DROP TABLE parcours.mouvement;
--rollback DROP TABLE parcours.sejour;
--rollback DROP SCHEMA parcours;

--changeset pci:parcours:002-isolation
ALTER TABLE parcours.sejour ENABLE ROW LEVEL SECURITY;
ALTER TABLE parcours.sejour FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON parcours.sejour
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE parcours.mouvement ENABLE ROW LEVEL SECURITY;
ALTER TABLE parcours.mouvement FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON parcours.mouvement
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT USAGE ON SCHEMA parcours TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON parcours.sejour TO ${role_application};
-- Hibernate réécrit la collection ordonnée des mouvements : suppression permise sur cette seule table enfant.
GRANT SELECT, INSERT, UPDATE, DELETE ON parcours.mouvement TO ${role_application};
--rollback REVOKE ALL ON parcours.sejour, parcours.mouvement FROM ${role_application};
--rollback REVOKE USAGE ON SCHEMA parcours FROM ${role_application};
