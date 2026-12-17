--liquibase formatted sql

--changeset pci:identite:sqlserver-001-schema splitStatements:false
-- ST-70 b (ADR 0067) : rôles, utilisateurs, attributions, identités externes, invitations et paramètres de session du tenant, état
-- atteint sur PostgreSQL par pci:identite:001 à 005.
CREATE SCHEMA identite;
--rollback DROP SCHEMA identite;

--changeset pci:identite:sqlserver-002-tables
CREATE TABLE identite.role (
    locataire_id UNIQUEIDENTIFIER  NOT NULL,
    id           UNIQUEIDENTIFIER  NOT NULL,
    code         VARCHAR(40)       NOT NULL,
    nom          VARCHAR(100)      NOT NULL,
    cree_le      DATETIMEOFFSET(6) NOT NULL CONSTRAINT role_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT role_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT role_code_uk UNIQUE (locataire_id, code)
);
CREATE TABLE identite.permission_role (
    locataire_id UNIQUEIDENTIFIER NOT NULL,
    role_id      UNIQUEIDENTIFIER NOT NULL,
    permission   VARCHAR(80)      NOT NULL,
    CONSTRAINT permission_role_pk PRIMARY KEY (locataire_id, role_id, permission),
    CONSTRAINT permission_role_role_fk FOREIGN KEY (locataire_id, role_id) REFERENCES identite.role (locataire_id, id),
    CONSTRAINT permission_role_hors_plateforme_ck CHECK (permission NOT LIKE 'plateforme.%')
);
CREATE TABLE identite.utilisateur (
    locataire_id UNIQUEIDENTIFIER  NOT NULL,
    id           UNIQUEIDENTIFIER  NOT NULL,
    sujet        VARCHAR(200)      NOT NULL,
    nom_affiche  VARCHAR(150)      NOT NULL,
    est_actif    BIT               NOT NULL,
    cree_le      DATETIMEOFFSET(6) NOT NULL CONSTRAINT utilisateur_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT utilisateur_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT utilisateur_sujet_uk UNIQUE (locataire_id, sujet)
);
CREATE TABLE identite.attribution (
    locataire_id    UNIQUEIDENTIFIER  NOT NULL,
    id              UNIQUEIDENTIFIER  NOT NULL,
    utilisateur_id  UNIQUEIDENTIFIER  NOT NULL,
    role_id         UNIQUEIDENTIFIER  NOT NULL,
    installation_id UNIQUEIDENTIFIER,
    -- La portée « tout le tenant » est un NULL : colonne calculée pour l'unicité (index sur expression de PostgreSQL).
    portee_unicite AS ISNULL(installation_id, CONVERT(UNIQUEIDENTIFIER, '00000000-0000-0000-0000-000000000000')) PERSISTED,
    cree_le         DATETIMEOFFSET(6) NOT NULL CONSTRAINT attribution_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT attribution_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT attribution_utilisateur_fk FOREIGN KEY (locataire_id, utilisateur_id)
        REFERENCES identite.utilisateur (locataire_id, id),
    CONSTRAINT attribution_role_fk FOREIGN KEY (locataire_id, role_id) REFERENCES identite.role (locataire_id, id)
);
CREATE UNIQUE INDEX attribution_unique_uk ON identite.attribution (locataire_id, utilisateur_id, role_id, portee_unicite);
CREATE INDEX attribution_utilisateur_ix ON identite.attribution (locataire_id, utilisateur_id);
CREATE INDEX attribution_role_ix ON identite.attribution (locataire_id, role_id);
CREATE TABLE identite.identite_externe (
    locataire_id   UNIQUEIDENTIFIER  NOT NULL,
    id             UNIQUEIDENTIFIER  NOT NULL,
    utilisateur_id UNIQUEIDENTIFIER  NOT NULL,
    emetteur       VARCHAR(500)      NOT NULL,
    sujet_externe  VARCHAR(200)      NOT NULL,
    cree_le        DATETIMEOFFSET(6) NOT NULL CONSTRAINT identite_externe_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT identite_externe_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT identite_externe_uk UNIQUE (locataire_id, emetteur, sujet_externe),
    CONSTRAINT identite_externe_utilisateur_fk FOREIGN KEY (locataire_id, utilisateur_id)
        REFERENCES identite.utilisateur (locataire_id, id)
);
CREATE INDEX identite_externe_utilisateur_ix ON identite.identite_externe (locataire_id, utilisateur_id);
CREATE TABLE identite.invitation (
    locataire_id   UNIQUEIDENTIFIER  NOT NULL,
    empreinte      VARCHAR(64)       NOT NULL,
    utilisateur_id UNIQUEIDENTIFIER  NOT NULL,
    expire_le      DATETIMEOFFSET(6) NOT NULL,
    cree_le        DATETIMEOFFSET(6) NOT NULL CONSTRAINT invitation_cree_le_df DEFAULT SYSDATETIMEOFFSET(),
    CONSTRAINT invitation_pk PRIMARY KEY (locataire_id, empreinte),
    CONSTRAINT invitation_utilisateur_uk UNIQUE (locataire_id, utilisateur_id),
    -- Empreinte SHA-256 en hexadécimal (CHAR(64) sur PostgreSQL).
    CONSTRAINT invitation_empreinte_ck CHECK (LEN(empreinte) = 64),
    CONSTRAINT invitation_utilisateur_fk FOREIGN KEY (locataire_id, utilisateur_id) REFERENCES identite.utilisateur (locataire_id, id)
);
CREATE TABLE identite.parametres_session (
    locataire_id       UNIQUEIDENTIFIER NOT NULL,
    inactivite_minutes INT              NOT NULL,
    CONSTRAINT parametres_session_pk PRIMARY KEY (locataire_id),
    CONSTRAINT parametres_session_inactivite_ck CHECK (inactivite_minutes BETWEEN 5 AND 480)
);
--rollback DROP TABLE identite.parametres_session;
--rollback DROP TABLE identite.invitation;
--rollback DROP TABLE identite.identite_externe;
--rollback DROP TABLE identite.attribution;
--rollback DROP TABLE identite.utilisateur;
--rollback DROP TABLE identite.permission_role;
--rollback DROP TABLE identite.role;

--changeset pci:identite:sqlserver-003-isolation splitStatements:false
CREATE SECURITY POLICY identite.isolation
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON identite.role,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON identite.role AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON identite.role AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON identite.permission_role,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON identite.permission_role AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON identite.permission_role AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON identite.utilisateur,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON identite.utilisateur AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON identite.utilisateur AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON identite.attribution,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON identite.attribution AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON identite.attribution AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON identite.identite_externe,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON identite.identite_externe AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON identite.identite_externe AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON identite.invitation,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON identite.invitation AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON identite.invitation AFTER UPDATE,
    ADD FILTER PREDICATE securite.predicat_locataire(locataire_id) ON identite.parametres_session,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON identite.parametres_session AFTER INSERT,
    ADD BLOCK PREDICATE securite.predicat_locataire(locataire_id) ON identite.parametres_session AFTER UPDATE
WITH (STATE = ON, SCHEMABINDING = ON);
--rollback DROP SECURITY POLICY identite.isolation;

--changeset pci:identite:sqlserver-004-droits
-- Le code et le tenant d'un rôle sont immuables : seul le nom se modifie (ST-69, ADR 0062).
GRANT SELECT, INSERT, DELETE ON identite.role TO ${role_application};
GRANT UPDATE ON identite.role (nom) TO ${role_application};
GRANT SELECT, INSERT, DELETE ON identite.permission_role TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON identite.utilisateur TO ${role_application};
GRANT SELECT, INSERT, DELETE ON identite.attribution TO ${role_application};
GRANT SELECT, INSERT, DELETE ON identite.identite_externe TO ${role_application};
GRANT SELECT, INSERT, DELETE ON identite.invitation TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON identite.parametres_session TO ${role_application};
--rollback REVOKE ALL ON identite.parametres_session FROM ${role_application};
--rollback REVOKE ALL ON identite.invitation FROM ${role_application};
--rollback REVOKE ALL ON identite.identite_externe FROM ${role_application};
--rollback REVOKE ALL ON identite.attribution FROM ${role_application};
--rollback REVOKE ALL ON identite.utilisateur FROM ${role_application};
--rollback REVOKE ALL ON identite.permission_role FROM ${role_application};
--rollback REVOKE ALL ON identite.role FROM ${role_application};

--changeset pci:identite:sqlserver-005-attestation-isolement
-- ST-70 c (MT-09 c, règle 2) : le login applicatif lit la politique pour attester l'isolement, comme pg_policy sur PostgreSQL.
-- VIEW DEFINITION ne permet ni de la modifier ni de la désactiver (ALTER ANY SECURITY POLICY reste refusé).
GRANT VIEW DEFINITION ON OBJECT::identite.isolation TO ${role_application};
--rollback REVOKE VIEW DEFINITION ON OBJECT::identite.isolation FROM ${role_application};

--changeset pci:identite:sqlserver-version-ligne
-- ADR 0069 : version technique de chaque ligne d'agrégat à identifiant simple, comparée à l'écriture (verrouillage optimiste) ;
-- distincte de toute version métier. Les lignes existantes partent de 0.
ALTER TABLE identite.attribution ADD version_ligne BIGINT NOT NULL CONSTRAINT df_attribution_version_ligne DEFAULT 0;
ALTER TABLE identite.identite_externe ADD version_ligne BIGINT NOT NULL CONSTRAINT df_identite_externe_version_ligne DEFAULT 0;
ALTER TABLE identite.invitation ADD version_ligne BIGINT NOT NULL CONSTRAINT df_invitation_version_ligne DEFAULT 0;
ALTER TABLE identite.parametres_session ADD version_ligne BIGINT NOT NULL CONSTRAINT df_parametres_session_version_ligne DEFAULT 0;
ALTER TABLE identite.role ADD version_ligne BIGINT NOT NULL CONSTRAINT df_role_version_ligne DEFAULT 0;
ALTER TABLE identite.utilisateur ADD version_ligne BIGINT NOT NULL CONSTRAINT df_utilisateur_version_ligne DEFAULT 0;
--rollback ALTER TABLE identite.utilisateur DROP CONSTRAINT df_utilisateur_version_ligne; ALTER TABLE identite.utilisateur DROP COLUMN version_ligne;
--rollback ALTER TABLE identite.role DROP CONSTRAINT df_role_version_ligne; ALTER TABLE identite.role DROP COLUMN version_ligne;
--rollback ALTER TABLE identite.parametres_session DROP CONSTRAINT df_parametres_session_version_ligne; ALTER TABLE identite.parametres_session DROP COLUMN version_ligne;
--rollback ALTER TABLE identite.invitation DROP CONSTRAINT df_invitation_version_ligne; ALTER TABLE identite.invitation DROP COLUMN version_ligne;
--rollback ALTER TABLE identite.identite_externe DROP CONSTRAINT df_identite_externe_version_ligne; ALTER TABLE identite.identite_externe DROP COLUMN version_ligne;
--rollback ALTER TABLE identite.attribution DROP CONSTRAINT df_attribution_version_ligne; ALTER TABLE identite.attribution DROP COLUMN version_ligne;

--changeset pci:identite:sqlserver-version-ligne-droits
-- ADR 0069 : le rôle applicatif ne modifie que le nom d'un rôle (sqlserver-004-droits) ; Hibernate incrémente aussi sa version.
GRANT UPDATE ON identite.role (version_ligne) TO ${role_application};
--rollback REVOKE UPDATE ON identite.role (version_ligne) FROM ${role_application};
