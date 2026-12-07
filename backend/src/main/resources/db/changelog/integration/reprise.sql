--liquibase formatted sql

--changeset pci:integration:reprise-001
-- ST-47 (ADR 0050) : rapport de chaque reprise du système maison (« Service de protection des infections ») : volumes, et chaque ligne
-- rejetée par son numéro et le code de son motif. Aucune valeur du fichier n'est conservée. Types portables (ADR 0039).
CREATE TABLE integration.reprise (
    locataire_id    UUID                     NOT NULL,
    id              UUID                     NOT NULL,
    nature          VARCHAR(20)              NOT NULL CONSTRAINT reprise_nature_ck CHECK (nature IN ('PORTAGE')),
    charge_le       TIMESTAMP WITH TIME ZONE NOT NULL,
    charge_par      VARCHAR(255)             NOT NULL,
    reprises        INTEGER                  NOT NULL,
    hors_profondeur INTEGER                  NOT NULL,
    doublons        INTEGER                  NOT NULL,
    rejetees        INTEGER                  NOT NULL,
    CONSTRAINT reprise_pk PRIMARY KEY (locataire_id, id)
);
CREATE INDEX reprise_recente_ix ON integration.reprise (locataire_id, charge_le DESC);
CREATE TABLE integration.reprise_rejet (
    locataire_id UUID         NOT NULL,
    reprise_id   UUID         NOT NULL,
    ligne        INTEGER      NOT NULL,
    cause        VARCHAR(100) NOT NULL,
    CONSTRAINT reprise_rejet_pk PRIMARY KEY (locataire_id, reprise_id, ligne),
    CONSTRAINT reprise_rejet_reprise_fk FOREIGN KEY (locataire_id, reprise_id) REFERENCES integration.reprise (locataire_id, id)
);
ALTER TABLE integration.reprise ENABLE ROW LEVEL SECURITY;
ALTER TABLE integration.reprise FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON integration.reprise
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
ALTER TABLE integration.reprise_rejet ENABLE ROW LEVEL SECURITY;
ALTER TABLE integration.reprise_rejet FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON integration.reprise_rejet
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT SELECT, INSERT ON integration.reprise, integration.reprise_rejet TO ${role_application};
--rollback DROP TABLE integration.reprise_rejet;
--rollback DROP TABLE integration.reprise;

--changeset pci:integration:reprise-002
-- ST-48 (ADR 0050) : la reprise du système maison accueille les précautions additionnelles (isolements). Seule la contrainte de la
-- nature change ; le rapport reste le même pour toutes les natures. SQL portable (ADR 0039).
ALTER TABLE integration.reprise DROP CONSTRAINT reprise_nature_ck;
ALTER TABLE integration.reprise ADD CONSTRAINT reprise_nature_ck CHECK (nature IN ('PORTAGE', 'PRECAUTION'));
--rollback DELETE FROM integration.reprise_rejet WHERE reprise_id IN (SELECT id FROM integration.reprise WHERE nature = 'PRECAUTION');
--rollback DELETE FROM integration.reprise WHERE nature = 'PRECAUTION';
--rollback ALTER TABLE integration.reprise DROP CONSTRAINT reprise_nature_ck;
--rollback ALTER TABLE integration.reprise ADD CONSTRAINT reprise_nature_ck CHECK (nature IN ('PORTAGE'));

--changeset pci:integration:reprise-003
-- ST-49 (ADR 0050, ADR 0053) : la reprise du système maison accueille les cas de surveillance. Seule la contrainte de la nature
-- change ; le rapport reste le même pour toutes les natures. SQL portable (ADR 0039).
ALTER TABLE integration.reprise DROP CONSTRAINT reprise_nature_ck;
ALTER TABLE integration.reprise ADD CONSTRAINT reprise_nature_ck CHECK (nature IN ('PORTAGE', 'PRECAUTION', 'CAS'));
--rollback DELETE FROM integration.reprise_rejet WHERE reprise_id IN (SELECT id FROM integration.reprise WHERE nature = 'CAS');
--rollback DELETE FROM integration.reprise WHERE nature = 'CAS';
--rollback ALTER TABLE integration.reprise DROP CONSTRAINT reprise_nature_ck;
--rollback ALTER TABLE integration.reprise ADD CONSTRAINT reprise_nature_ck CHECK (nature IN ('PORTAGE', 'PRECAUTION'));

--changeset pci:integration:reprise-004
-- ST-50 (ADR 0050, complément ST-50) : la reprise du système maison accueille les éclosions. Seule la contrainte de la nature
-- change ; le rapport reste le même pour toutes les natures. SQL portable (ADR 0039).
ALTER TABLE integration.reprise DROP CONSTRAINT reprise_nature_ck;
ALTER TABLE integration.reprise ADD CONSTRAINT reprise_nature_ck CHECK (nature IN ('PORTAGE', 'PRECAUTION', 'CAS', 'ECLOSION'));
--rollback DELETE FROM integration.reprise_rejet WHERE reprise_id IN (SELECT id FROM integration.reprise WHERE nature = 'ECLOSION');
--rollback DELETE FROM integration.reprise WHERE nature = 'ECLOSION';
--rollback ALTER TABLE integration.reprise DROP CONSTRAINT reprise_nature_ck;
--rollback ALTER TABLE integration.reprise ADD CONSTRAINT reprise_nature_ck CHECK (nature IN ('PORTAGE', 'PRECAUTION', 'CAS'));

--changeset pci:integration:reprise-005
-- ST-52 (réponse D-99) : le rapport consigne la portée choisie par le pilote — date à partir de laquelle les données sont reprises et
-- codes d'agent retenus (séparés par un saut de ligne ; vide : tous). Colonnes facultatives : une reprise antérieure n'a pas de portée
-- consignée (2 ans implicites). SQL portable (ADR 0039).
ALTER TABLE integration.reprise ADD COLUMN depuis DATE;
ALTER TABLE integration.reprise ADD COLUMN agents VARCHAR(5100);
--rollback ALTER TABLE integration.reprise DROP COLUMN agents;
--rollback ALTER TABLE integration.reprise DROP COLUMN depuis;
