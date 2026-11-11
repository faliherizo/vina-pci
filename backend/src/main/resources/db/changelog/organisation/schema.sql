--liquibase formatted sql

--changeset pci:organisation:001-installation-unite
-- Installations et unités du tenant (MT-03) : aucune n'est versionnée ici, la liste du Devis est une donnée (C-09).
CREATE SCHEMA IF NOT EXISTS organisation;
CREATE TABLE organisation.installation (
    locataire_id UUID         NOT NULL,
    id           UUID         NOT NULL,
    code         VARCHAR(30)  NOT NULL,
    nom          VARCHAR(150) NOT NULL,
    active_du    DATE         NOT NULL,
    active_au    DATE,
    cree_le      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT installation_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT installation_code_uk UNIQUE (locataire_id, code),
    CONSTRAINT installation_periode_ck CHECK (active_au IS NULL OR active_au >= active_du)
);
CREATE TABLE organisation.unite (
    locataire_id    UUID         NOT NULL,
    id              UUID         NOT NULL,
    installation_id UUID         NOT NULL,
    code            VARCHAR(30)  NOT NULL,
    nom             VARCHAR(150) NOT NULL,
    cree_le         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT unite_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT unite_code_uk UNIQUE (locataire_id, installation_id, code),
    CONSTRAINT unite_installation_fk FOREIGN KEY (locataire_id, installation_id)
        REFERENCES organisation.installation (locataire_id, id)
);
--rollback DROP TABLE organisation.unite;
--rollback DROP TABLE organisation.installation;
--rollback DROP SCHEMA organisation;

--changeset pci:organisation:002-isolation-locataire
ALTER TABLE organisation.installation ENABLE ROW LEVEL SECURITY;
ALTER TABLE organisation.installation FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON organisation.installation
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE organisation.unite ENABLE ROW LEVEL SECURITY;
ALTER TABLE organisation.unite FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON organisation.unite
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
--rollback DROP POLICY isolation_locataire ON organisation.unite;
--rollback DROP POLICY isolation_locataire ON organisation.installation;

--changeset pci:organisation:003-droits-application
GRANT USAGE ON SCHEMA organisation TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON organisation.installation TO ${role_application};
GRANT SELECT, INSERT ON organisation.unite TO ${role_application};
--rollback REVOKE ALL ON organisation.unite FROM ${role_application};
--rollback REVOKE ALL ON organisation.installation FROM ${role_application};
--rollback REVOKE USAGE ON SCHEMA organisation FROM ${role_application};

--changeset pci:organisation:004-type-installation
-- Type d'installation (MT-04) : valeur du catalogue « type-installation » du module referentiel. Aucune clé étrangère vers un
-- autre module (isolation) : l'application vérifie le type par le port publié de referentiel.
ALTER TABLE organisation.installation ADD COLUMN type_installation_id UUID;
--rollback ALTER TABLE organisation.installation DROP COLUMN type_installation_id;
