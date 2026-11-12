--liquibase formatted sql

--changeset pci:alerte:001-portages-et-alertes
-- Portages (statut porteur du patient) et alertes émises à ses mouvements (ST-05). Persistance Spring Data JPA / Hibernate
-- (ADR 0009) ; références logiques au patient, au séjour, à l'installation, au cas et aux valeurs de catalogue (aucune clé
-- étrangère vers un autre module). Une alerte au plus par portage et par mouvement (message ADT rejoué).
CREATE SCHEMA IF NOT EXISTS alerte;
CREATE TABLE alerte.parametres (
    locataire_id            UUID NOT NULL,
    catalogue_agents_id     UUID,
    catalogue_motifs_fin_id UUID,
    CONSTRAINT parametres_pk PRIMARY KEY (locataire_id)
);
CREATE TABLE alerte.portage (
    locataire_id UUID         NOT NULL,
    id           UUID         NOT NULL,
    patient_id   UUID         NOT NULL,
    agent_id     UUID         NOT NULL,
    debut        DATE         NOT NULL,
    cas_id       UUID,
    declare_par  VARCHAR(255) NOT NULL,
    declare_le   TIMESTAMPTZ  NOT NULL,
    fin          DATE,
    motif_fin_id UUID,
    leve_par     VARCHAR(255),
    leve_le      TIMESTAMPTZ,
    CONSTRAINT portage_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT portage_periode_ck CHECK (fin IS NULL OR fin >= debut),
    CONSTRAINT portage_levee_ck CHECK ((fin IS NULL) = (motif_fin_id IS NULL) AND (fin IS NULL) = (leve_par IS NULL)
        AND (fin IS NULL) = (leve_le IS NULL))
);
CREATE INDEX portage_patient_ix ON alerte.portage (locataire_id, patient_id, debut DESC);
CREATE TABLE alerte.alerte (
    locataire_id    UUID         NOT NULL,
    id              UUID         NOT NULL,
    portage_id      UUID         NOT NULL,
    patient_id      UUID         NOT NULL,
    agent_id        UUID         NOT NULL,
    sejour_id       UUID         NOT NULL,
    installation_id UUID         NOT NULL,
    nature          VARCHAR(20)  NOT NULL,
    moment          TIMESTAMP    NOT NULL,
    emise_le        TIMESTAMPTZ  NOT NULL,
    accuse_par      VARCHAR(255),
    accuse_le       TIMESTAMPTZ,
    CONSTRAINT alerte_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT alerte_portage_fk FOREIGN KEY (locataire_id, portage_id) REFERENCES alerte.portage (locataire_id, id),
    CONSTRAINT alerte_mouvement_uk UNIQUE (locataire_id, portage_id, sejour_id, moment),
    CONSTRAINT alerte_accuse_ck CHECK ((accuse_par IS NULL) = (accuse_le IS NULL))
);
CREATE INDEX alerte_file_ix ON alerte.alerte (locataire_id, installation_id, emise_le DESC);
--rollback DROP TABLE alerte.alerte;
--rollback DROP TABLE alerte.portage;
--rollback DROP TABLE alerte.parametres;
--rollback DROP SCHEMA alerte;

--changeset pci:alerte:002-isolation
ALTER TABLE alerte.parametres ENABLE ROW LEVEL SECURITY;
ALTER TABLE alerte.parametres FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON alerte.parametres
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE alerte.portage ENABLE ROW LEVEL SECURITY;
ALTER TABLE alerte.portage FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON alerte.portage
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE alerte.alerte ENABLE ROW LEVEL SECURITY;
ALTER TABLE alerte.alerte FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON alerte.alerte
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT USAGE ON SCHEMA alerte TO ${role_application};
-- Un portage se lève (UPDATE), une alerte s'accuse (UPDATE) ; rien ne se supprime (EF-018).
GRANT SELECT, INSERT, UPDATE ON alerte.parametres, alerte.portage, alerte.alerte TO ${role_application};
--rollback REVOKE ALL ON alerte.parametres, alerte.portage, alerte.alerte FROM ${role_application};
--rollback REVOKE USAGE ON SCHEMA alerte FROM ${role_application};
