--liquibase formatted sql

--changeset pci:analytique:001-indicateurs
-- Indicateurs du tenant (ST-08) : formules = données (Q-01) ; numérateurs et dénominateurs sont calculés à la lecture par les
-- ports publiés des autres modules (aucune donnée dupliquée). Références logiques aux valeurs de catalogue.
CREATE SCHEMA IF NOT EXISTS analytique;
CREATE TABLE analytique.indicateur (
    locataire_id        UUID         NOT NULL,
    id                  UUID         NOT NULL,
    code                VARCHAR(40)  NOT NULL,
    libelles            JSONB        NOT NULL,
    programme_id        UUID         NOT NULL,
    etats               JSONB        NOT NULL DEFAULT '[]'::jsonb,
    denominateur        VARCHAR(20)  NOT NULL,
    type_exposition_id  UUID,
    multiplicateur      INTEGER      NOT NULL,
    version             INTEGER      NOT NULL,
    signe_par           VARCHAR(255) NOT NULL,
    signe_le            TIMESTAMPTZ  NOT NULL,
    CONSTRAINT indicateur_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT indicateur_code_uk UNIQUE (locataire_id, code),
    CONSTRAINT indicateur_denominateur_ck CHECK ((denominateur = 'PATIENTS_JOURS' AND type_exposition_id IS NULL)
        OR (denominateur = 'EXPOSITION' AND type_exposition_id IS NOT NULL)),
    CONSTRAINT indicateur_multiplicateur_ck CHECK (multiplicateur BETWEEN 1 AND 100000)
);
--rollback DROP TABLE analytique.indicateur;
--rollback DROP SCHEMA analytique;

--changeset pci:analytique:002-isolation
ALTER TABLE analytique.indicateur ENABLE ROW LEVEL SECURITY;
ALTER TABLE analytique.indicateur FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON analytique.indicateur
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT USAGE ON SCHEMA analytique TO ${role_application};
-- Un indicateur se révise (UPDATE) ; rien ne se supprime (EF-018).
GRANT SELECT, INSERT, UPDATE ON analytique.indicateur TO ${role_application};
--rollback REVOKE ALL ON analytique.indicateur FROM ${role_application};
--rollback REVOKE USAGE ON SCHEMA analytique FROM ${role_application};

--changeset pci:analytique:003-calendrier-financier
-- ST-16 b (règle 11) : exercices financiers du tenant, périodes contiguës en JSON (invariants vérifiés par le domaine) ; un exercice se
-- redéfinit (UPDATE), rien ne se supprime.
CREATE TABLE analytique.exercice_financier (
    locataire_id UUID        NOT NULL,
    id           UUID        NOT NULL,
    nom          VARCHAR(40) NOT NULL,
    periodes     JSONB       NOT NULL,
    CONSTRAINT exercice_financier_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT exercice_financier_nom_uk UNIQUE (locataire_id, nom),
    CONSTRAINT exercice_financier_periodes_ck CHECK (jsonb_typeof(periodes) = 'array' AND jsonb_array_length(periodes) BETWEEN 1 AND 53)
);
ALTER TABLE analytique.exercice_financier ENABLE ROW LEVEL SECURITY;
ALTER TABLE analytique.exercice_financier FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON analytique.exercice_financier
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT SELECT, INSERT, UPDATE ON analytique.exercice_financier TO ${role_application};
--rollback REVOKE ALL ON analytique.exercice_financier FROM ${role_application};
--rollback DROP TABLE analytique.exercice_financier;

--changeset pci:analytique:004-tranches-age
-- ST-36 b (C-68, Q-76) : bornes inférieures des tranches d'âge définies par le tenant (aucune borne figée dans le code), entiers
-- strictement croissants séparés par des virgules ; une ligne par tenant, remplacée à chaque définition.
CREATE TABLE analytique.parametre_ventilation (
    locataire_id UUID        NOT NULL,
    bornes_age   VARCHAR(80) NOT NULL,
    CONSTRAINT parametre_ventilation_pk PRIMARY KEY (locataire_id)
);
ALTER TABLE analytique.parametre_ventilation ENABLE ROW LEVEL SECURITY;
ALTER TABLE analytique.parametre_ventilation FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON analytique.parametre_ventilation
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT SELECT, INSERT, UPDATE ON analytique.parametre_ventilation TO ${role_application};
--rollback REVOKE ALL ON analytique.parametre_ventilation FROM ${role_application};
--rollback DROP TABLE analytique.parametre_ventilation;
