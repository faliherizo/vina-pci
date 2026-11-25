--liquibase formatted sql

--changeset pci:mortalite:001-deces
-- ST-22 (ADR 0034) : décès des patients. Persistance Spring Data JPA / Hibernate (ADR 0009) ; références logiques au patient et à
-- l'installation (aucune clé étrangère vers un autre module). Un patient n'a qu'un décès actif (H-2) ; un retrait est conservé.
CREATE SCHEMA IF NOT EXISTS mortalite;
CREATE TABLE mortalite.deces (
    locataire_id    UUID         NOT NULL,
    id              UUID         NOT NULL,
    patient_id      UUID         NOT NULL,
    installation_id UUID         NOT NULL,
    date_deces      DATE         NOT NULL,
    cause           VARCHAR(250) NOT NULL,
    imputabilite    VARCHAR(20)  NOT NULL,
    declare_par     VARCHAR(255) NOT NULL,
    declare_le      TIMESTAMPTZ  NOT NULL,
    retire_par      VARCHAR(255),
    retire_le       TIMESTAMPTZ,
    CONSTRAINT deces_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT deces_imputabilite_ck CHECK (imputabilite IN ('ATTRIBUABLE', 'CONTRIBUTIVE', 'NON_LIEE', 'INDETERMINEE')),
    CONSTRAINT deces_retrait_ck CHECK ((retire_par IS NULL) = (retire_le IS NULL))
);
CREATE UNIQUE INDEX deces_actif_uk ON mortalite.deces (locataire_id, patient_id) WHERE retire_le IS NULL;
CREATE INDEX deces_periode_ix ON mortalite.deces (locataire_id, date_deces DESC) WHERE retire_le IS NULL;
ALTER TABLE mortalite.deces ENABLE ROW LEVEL SECURITY;
ALTER TABLE mortalite.deces FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON mortalite.deces
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT USAGE ON SCHEMA mortalite TO ${role_application};
-- Un décès se retire (UPDATE) ; rien ne se supprime (EF-018).
GRANT SELECT, INSERT, UPDATE ON mortalite.deces TO ${role_application};
--rollback REVOKE ALL ON mortalite.deces FROM ${role_application};
--rollback REVOKE USAGE ON SCHEMA mortalite FROM ${role_application};
--rollback DROP TABLE mortalite.deces;
--rollback DROP SCHEMA mortalite;
