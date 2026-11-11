--liquibase formatted sql

--changeset pci:locataire:001-registre
-- Registre des tenants (MT-01, ADR 0011). Aucun tenant n'est versionné ici : l'éditeur les inscrit par la console plateforme.
CREATE SCHEMA IF NOT EXISTS locataire;
CREATE TABLE locataire.locataire (
    locataire_id           UUID         NOT NULL,
    code                   VARCHAR(40)  NOT NULL,
    nom                    VARCHAR(150) NOT NULL,
    langues_actives        VARCHAR(100) NOT NULL,
    fuseau_horaire         VARCHAR(64)  NOT NULL,
    administrateur_initial VARCHAR(200) NOT NULL,
    motif_suspension       VARCHAR(500),
    cree_le                TIMESTAMPTZ  NOT NULL DEFAULT now(),
    modifie_le             TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT locataire_pk PRIMARY KEY (locataire_id),
    CONSTRAINT locataire_code_uk UNIQUE (code)
);
--rollback DROP TABLE locataire.locataire;
--rollback DROP SCHEMA locataire;

--changeset pci:locataire:002-isolation
-- Un tenant ne voit que sa ligne (contrôle du tenant actif) ; la portée plateforme, posée par le seul module locataire, voit
-- tout le registre (console de l'éditeur). Aucune autre table ne reconnaît cette portée.
ALTER TABLE locataire.locataire ENABLE ROW LEVEL SECURITY;
ALTER TABLE locataire.locataire FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON locataire.locataire
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid
           OR current_setting('app.portee', true) = 'plateforme')
    WITH CHECK (current_setting('app.portee', true) = 'plateforme');
GRANT USAGE ON SCHEMA locataire TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON locataire.locataire TO ${role_application};
--rollback DROP POLICY isolation_locataire ON locataire.locataire;
--rollback REVOKE ALL ON locataire.locataire FROM ${role_application};
--rollback REVOKE USAGE ON SCHEMA locataire FROM ${role_application};
