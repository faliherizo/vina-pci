--liquibase formatted sql

--changeset pci:surveillance:001-definitions
-- Définitions de surveillance versionnées, évaluations et cas candidats (ST-03). Persistance Spring Data JPA / Hibernate
-- (ADR 0009). Les critères sont du JSON typé (types fermés du code) ; références logiques aux autres modules, sans clé étrangère.
CREATE SCHEMA IF NOT EXISTS surveillance;
CREATE TABLE surveillance.parametres (
    locataire_id            UUID NOT NULL,
    catalogue_programmes_id UUID,
    CONSTRAINT parametres_pk PRIMARY KEY (locataire_id)
);
CREATE TABLE surveillance.definition (
    locataire_id UUID        NOT NULL,
    id           UUID        NOT NULL,
    code         VARCHAR(40) NOT NULL,
    libelles     JSONB       NOT NULL,
    programme_id UUID        NOT NULL,
    est_publiee  BOOLEAN     NOT NULL,
    CONSTRAINT definition_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT definition_code_uk UNIQUE (locataire_id, code)
);
CREATE TABLE surveillance.version_definition (
    locataire_id  UUID         NOT NULL,
    definition_id UUID         NOT NULL,
    rang          INTEGER      NOT NULL,
    numero        INTEGER      NOT NULL CONSTRAINT version_numero_ck CHECK (numero >= 1),
    criteres      JSONB        NOT NULL,
    auteur        VARCHAR(255) NOT NULL,
    effet_du      DATE,
    approbateur   VARCHAR(255),
    CONSTRAINT version_definition_pk PRIMARY KEY (locataire_id, definition_id, rang),
    CONSTRAINT version_definition_fk FOREIGN KEY (locataire_id, definition_id)
        REFERENCES surveillance.definition (locataire_id, id),
    CONSTRAINT version_publication_ck CHECK ((effet_du IS NULL) = (approbateur IS NULL)),
    CONSTRAINT version_approbateur_ck CHECK (approbateur IS NULL OR approbateur <> auteur)
);
CREATE TABLE surveillance.evaluation (
    locataire_id        UUID        NOT NULL,
    id                  UUID        NOT NULL,
    definition_id       UUID        NOT NULL,
    numero_version      INTEGER     NOT NULL,
    resultat_id         UUID        NOT NULL,
    est_satisfaite      BOOLEAN     NOT NULL,
    criteres_satisfaits TEXT[]      NOT NULL,
    evalue_le           TIMESTAMPTZ NOT NULL,
    CONSTRAINT evaluation_pk PRIMARY KEY (locataire_id, id)
);
CREATE INDEX evaluation_resultat_ix ON surveillance.evaluation (locataire_id, resultat_id);
CREATE TABLE surveillance.cas (
    locataire_id    UUID        NOT NULL,
    id              UUID        NOT NULL,
    patient_id      UUID        NOT NULL,
    installation_id UUID,
    definition_id   UUID        NOT NULL,
    numero_version  INTEGER     NOT NULL,
    resultat_id     UUID        NOT NULL,
    detecte_le      TIMESTAMPTZ NOT NULL,
    CONSTRAINT cas_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT cas_resultat_uk UNIQUE (locataire_id, definition_id, resultat_id),
    CONSTRAINT cas_definition_fk FOREIGN KEY (locataire_id, definition_id) REFERENCES surveillance.definition (locataire_id, id)
);
CREATE INDEX cas_detection_ix ON surveillance.cas (locataire_id, detecte_le DESC);
--rollback DROP TABLE surveillance.cas;
--rollback DROP TABLE surveillance.evaluation;
--rollback DROP TABLE surveillance.version_definition;
--rollback DROP TABLE surveillance.definition;
--rollback DROP TABLE surveillance.parametres;
--rollback DROP SCHEMA surveillance;

--changeset pci:surveillance:002-isolation
ALTER TABLE surveillance.parametres ENABLE ROW LEVEL SECURITY;
ALTER TABLE surveillance.parametres FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON surveillance.parametres
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE surveillance.definition ENABLE ROW LEVEL SECURITY;
ALTER TABLE surveillance.definition FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON surveillance.definition
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE surveillance.version_definition ENABLE ROW LEVEL SECURITY;
ALTER TABLE surveillance.version_definition FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON surveillance.version_definition
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE surveillance.evaluation ENABLE ROW LEVEL SECURITY;
ALTER TABLE surveillance.evaluation FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON surveillance.evaluation
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE surveillance.cas ENABLE ROW LEVEL SECURITY;
ALTER TABLE surveillance.cas FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON surveillance.cas
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT USAGE ON SCHEMA surveillance TO ${role_application};
GRANT SELECT, INSERT, UPDATE ON surveillance.parametres, surveillance.definition TO ${role_application};
-- Les versions sont une collection ordonnée que Hibernate réécrit ; évaluations et cas sont en ajout seul.
GRANT SELECT, INSERT, UPDATE, DELETE ON surveillance.version_definition TO ${role_application};
GRANT SELECT, INSERT ON surveillance.evaluation, surveillance.cas TO ${role_application};
--rollback REVOKE ALL ON surveillance.parametres, surveillance.definition, surveillance.version_definition, surveillance.evaluation, surveillance.cas FROM ${role_application};
--rollback REVOKE USAGE ON SCHEMA surveillance FROM ${role_application};

--changeset pci:surveillance:003-validation-des-cas
-- ST-02 : un cas est détecté (ST-03) ou déclaré ; il porte son programme, sa date de début, son état (vide : état initial du
-- workflow en vigueur) et une version pour le verrou optimiste. Les décisions sont en ajout seul. Le workflow minimal du tenant
-- (catalogues désignés, état initial, transitions) est stocké dans ses paramètres. Les cas existants reçoivent le programme de
-- leur définition et, à défaut de date de prélèvement conservée, la date de leur détection comme date de début.
ALTER TABLE surveillance.cas RENAME COLUMN detecte_le TO signale_le;
ALTER TABLE surveillance.cas ADD COLUMN programme_id UUID;
ALTER TABLE surveillance.cas ADD COLUMN debut DATE;
ALTER TABLE surveillance.cas ADD COLUMN declare_par VARCHAR(255);
ALTER TABLE surveillance.cas ADD COLUMN etat_id UUID;
ALTER TABLE surveillance.cas ADD COLUMN version INTEGER NOT NULL DEFAULT 0;
UPDATE surveillance.cas c SET programme_id = d.programme_id, debut = c.signale_le::date
FROM surveillance.definition d WHERE d.locataire_id = c.locataire_id AND d.id = c.definition_id;
ALTER TABLE surveillance.cas ALTER COLUMN programme_id SET NOT NULL;
ALTER TABLE surveillance.cas ALTER COLUMN debut SET NOT NULL;
ALTER TABLE surveillance.cas ALTER COLUMN definition_id DROP NOT NULL;
ALTER TABLE surveillance.cas ALTER COLUMN numero_version DROP NOT NULL;
ALTER TABLE surveillance.cas ALTER COLUMN resultat_id DROP NOT NULL;
ALTER TABLE surveillance.cas ADD CONSTRAINT cas_origine_ck CHECK (
    (declare_par IS NULL AND definition_id IS NOT NULL AND numero_version IS NOT NULL AND resultat_id IS NOT NULL)
    OR (declare_par IS NOT NULL AND definition_id IS NULL AND numero_version IS NULL AND resultat_id IS NULL));
ALTER TABLE surveillance.cas ADD CONSTRAINT cas_version_ck CHECK (version >= 0);
DROP INDEX surveillance.cas_detection_ix;
CREATE INDEX cas_signalement_ix ON surveillance.cas (locataire_id, signale_le DESC);
CREATE INDEX cas_patient_ix ON surveillance.cas (locataire_id, patient_id);
CREATE TABLE surveillance.decision_cas (
    locataire_id   UUID         NOT NULL,
    id             UUID         NOT NULL,
    cas_id         UUID         NOT NULL,
    etat_depart    UUID         NOT NULL,
    etat_arrivee   UUID         NOT NULL,
    motif_id       UUID         NOT NULL,
    auteur         VARCHAR(255) NOT NULL,
    decide_le      TIMESTAMPTZ  NOT NULL,
    definition_id  UUID,
    numero_version INTEGER,
    CONSTRAINT decision_cas_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT decision_cas_fk FOREIGN KEY (locataire_id, cas_id) REFERENCES surveillance.cas (locataire_id, id),
    CONSTRAINT decision_cas_transition_ck CHECK (etat_depart <> etat_arrivee)
);
CREATE INDEX decision_cas_ix ON surveillance.decision_cas (locataire_id, cas_id, decide_le);
ALTER TABLE surveillance.decision_cas ENABLE ROW LEVEL SECURITY;
ALTER TABLE surveillance.decision_cas FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON surveillance.decision_cas
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE surveillance.parametres ADD COLUMN catalogue_etats_id UUID;
ALTER TABLE surveillance.parametres ADD COLUMN catalogue_motifs_id UUID;
ALTER TABLE surveillance.parametres ADD COLUMN regles_workflow JSONB;
-- Un cas se corrige et se décide (UPDATE) ; ses décisions sont en ajout seul (EF-018).
GRANT UPDATE ON surveillance.cas TO ${role_application};
GRANT SELECT, INSERT ON surveillance.decision_cas TO ${role_application};
--rollback REVOKE ALL ON surveillance.decision_cas FROM ${role_application};
--rollback REVOKE UPDATE ON surveillance.cas FROM ${role_application};
--rollback ALTER TABLE surveillance.parametres DROP COLUMN regles_workflow;
--rollback ALTER TABLE surveillance.parametres DROP COLUMN catalogue_motifs_id;
--rollback ALTER TABLE surveillance.parametres DROP COLUMN catalogue_etats_id;
--rollback DROP TABLE surveillance.decision_cas;
--rollback DROP INDEX surveillance.cas_patient_ix;
--rollback DROP INDEX surveillance.cas_signalement_ix;
--rollback CREATE INDEX cas_detection_ix ON surveillance.cas (locataire_id, signale_le DESC);
--rollback ALTER TABLE surveillance.cas DROP CONSTRAINT cas_version_ck;
--rollback ALTER TABLE surveillance.cas DROP CONSTRAINT cas_origine_ck;
--rollback DELETE FROM surveillance.cas WHERE declare_par IS NOT NULL;
--rollback ALTER TABLE surveillance.cas ALTER COLUMN resultat_id SET NOT NULL;
--rollback ALTER TABLE surveillance.cas ALTER COLUMN numero_version SET NOT NULL;
--rollback ALTER TABLE surveillance.cas ALTER COLUMN definition_id SET NOT NULL;
--rollback ALTER TABLE surveillance.cas DROP COLUMN version;
--rollback ALTER TABLE surveillance.cas DROP COLUMN etat_id;
--rollback ALTER TABLE surveillance.cas DROP COLUMN declare_par;
--rollback ALTER TABLE surveillance.cas DROP COLUMN debut;
--rollback ALTER TABLE surveillance.cas DROP COLUMN programme_id;
--rollback ALTER TABLE surveillance.cas RENAME COLUMN signale_le TO detecte_le;

--changeset pci:surveillance:004-observation-des-cas
-- ST-06 : le signal de regroupement lit les cas récents d'un programme (port publié ObservationCas).
CREATE INDEX cas_programme_debut_ix ON surveillance.cas (locataire_id, programme_id, debut DESC);
--rollback DROP INDEX surveillance.cas_programme_debut_ix;

--changeset pci:surveillance:005-acquisition
-- ST-17 (ADR 0025) : acquisition du cas fixée à sa création (nosocomiale, communautaire, indéterminée) et seuil du tenant en heures
-- (aucune valeur par défaut : sans seuil, l'acquisition est indéterminée). Les cas existants restent indéterminés.
ALTER TABLE surveillance.cas ADD COLUMN acquisition VARCHAR(20) NOT NULL DEFAULT 'INDETERMINEE'
    CONSTRAINT cas_acquisition_ck CHECK (acquisition IN ('NOSOCOMIALE', 'COMMUNAUTAIRE', 'INDETERMINEE'));
CREATE INDEX cas_acquisition_ix ON surveillance.cas (locataire_id, acquisition, signale_le DESC);
ALTER TABLE surveillance.parametres ADD COLUMN seuil_nosocomial_heures INTEGER
    CONSTRAINT parametres_seuil_ck CHECK (seuil_nosocomial_heures BETWEEN 1 AND 720);
--rollback ALTER TABLE surveillance.parametres DROP COLUMN seuil_nosocomial_heures;
--rollback DROP INDEX surveillance.cas_acquisition_ix;
--rollback ALTER TABLE surveillance.cas DROP COLUMN acquisition;

--changeset pci:surveillance:006-sejour-du-cas
-- ST-16 b (règle 8, ADR 0027) : séjour du parcours au cours duquel le cas a été constaté, fixé à sa création. Identifiant opaque,
-- sans clé étrangère vers parcours (isolation des modules) ; les cas antérieurs restent sans séjour (« Non attribué »).
ALTER TABLE surveillance.cas ADD COLUMN sejour_id UUID;
--rollback ALTER TABLE surveillance.cas DROP COLUMN sejour_id;

--changeset pci:surveillance:007-cas-repris
-- ST-49 (ADR 0053) : un cas peut être repris d'un système source (système maison). Il porte le pilote qui a signé la reprise
-- (declare_par) et le système source (repris_de), son état historique, aucune décision. Un cas détecté n'a ni auteur ni système
-- repris ; un cas déclaré ou repris n'a ni définition, ni version, ni résultat. SQL portable (ADR 0039).
ALTER TABLE surveillance.cas ADD COLUMN repris_de VARCHAR(30);
ALTER TABLE surveillance.cas DROP CONSTRAINT cas_origine_ck;
ALTER TABLE surveillance.cas ADD CONSTRAINT cas_origine_ck CHECK (
    (declare_par IS NULL AND repris_de IS NULL AND definition_id IS NOT NULL AND numero_version IS NOT NULL AND resultat_id IS NOT NULL)
    OR (declare_par IS NOT NULL AND definition_id IS NULL AND numero_version IS NULL AND resultat_id IS NULL));
--rollback ALTER TABLE surveillance.cas DROP CONSTRAINT cas_origine_ck;
--rollback ALTER TABLE surveillance.cas DROP COLUMN repris_de;
--rollback ALTER TABLE surveillance.cas ADD CONSTRAINT cas_origine_ck CHECK ((declare_par IS NULL AND definition_id IS NOT NULL AND numero_version IS NOT NULL AND resultat_id IS NOT NULL) OR (declare_par IS NOT NULL AND definition_id IS NULL AND numero_version IS NULL AND resultat_id IS NULL));
