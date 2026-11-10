--liquibase formatted sql

--changeset pci:referentiel:001-type-identifiant
-- Types d'identifiant patient définis par chaque tenant (ADR 0006). Aucune valeur de référence n'est versionnée ici.
CREATE SCHEMA IF NOT EXISTS referentiel;
CREATE TABLE referentiel.type_identifiant (
    locataire_id             UUID         NOT NULL,
    id                       UUID         NOT NULL,
    code                     VARCHAR(30)  NOT NULL,
    libelles                 JSONB        NOT NULL,
    portee                   VARCHAR(20)  NOT NULL CONSTRAINT type_identifiant_portee_ck CHECK (portee IN ('LOCATAIRE', 'INSTALLATION')),
    algorithme_validation    VARCHAR(30)  NOT NULL,
    parametre_validation     VARCHAR(120),
    sensibilite              VARCHAR(10)  NOT NULL CONSTRAINT type_identifiant_sensibilite_ck CHECK (sensibilite IN ('FAIBLE', 'MODEREE', 'ELEVEE')),
    caracteres_visibles      SMALLINT     NOT NULL CONSTRAINT type_identifiant_visibles_ck CHECK (caracteres_visibles BETWEEN 0 AND 4),
    est_unique               BOOLEAN      NOT NULL,
    exige_motif_demasquage   BOOLEAN      NOT NULL,
    est_actif                BOOLEAN      NOT NULL,
    justification_activation VARCHAR(500),
    cree_le                  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT type_identifiant_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT type_identifiant_code_uk UNIQUE (locataire_id, code),
    -- Principe de nécessité (EF-027) : un type de sensibilité élevée n'est actif qu'avec une justification.
    CONSTRAINT type_identifiant_justification_ck CHECK (sensibilite <> 'ELEVEE' OR NOT est_actif OR justification_activation IS NOT NULL)
);
--rollback DROP TABLE referentiel.type_identifiant;
--rollback DROP SCHEMA referentiel;

--changeset pci:referentiel:002-isolation-locataire
ALTER TABLE referentiel.type_identifiant ENABLE ROW LEVEL SECURITY;
ALTER TABLE referentiel.type_identifiant FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON referentiel.type_identifiant
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
--rollback DROP POLICY isolation_locataire ON referentiel.type_identifiant;
--rollback ALTER TABLE referentiel.type_identifiant NO FORCE ROW LEVEL SECURITY;
--rollback ALTER TABLE referentiel.type_identifiant DISABLE ROW LEVEL SECURITY;

--changeset pci:referentiel:003-droits-application
GRANT USAGE ON SCHEMA referentiel TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON referentiel.type_identifiant TO ${role_application};
--rollback REVOKE ALL ON referentiel.type_identifiant FROM ${role_application};
--rollback REVOKE USAGE ON SCHEMA referentiel FROM ${role_application};
