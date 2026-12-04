--liquibase formatted sql

--changeset pci:patient:007-fusion
-- ST-38 (addenda 03, réponse 76 ; ADR 0041) : fusions de dossiers appliquées automatiquement (A40), sans déplacement de données ;
-- le dossier absorbé est rattaché au survivant tant que la fusion est active ; la défusion par le pilote est tracée.
CREATE TABLE patient.fusion (
    locataire_id   UUID                     NOT NULL,
    id             UUID                     NOT NULL,
    survivant_id   UUID                     NOT NULL,
    absorbe_id     UUID                     NOT NULL,
    origine        VARCHAR(120)             NOT NULL,
    appliquee_le   TIMESTAMP WITH TIME ZONE NOT NULL,
    defaite_par    VARCHAR(200),
    defaite_le     TIMESTAMP WITH TIME ZONE,
    motif_defusion VARCHAR(500),
    CONSTRAINT fusion_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT fusion_survivant_fk FOREIGN KEY (locataire_id, survivant_id) REFERENCES patient.patient (locataire_id, id),
    CONSTRAINT fusion_absorbe_fk FOREIGN KEY (locataire_id, absorbe_id) REFERENCES patient.patient (locataire_id, id),
    CONSTRAINT fusion_dossiers_distincts_ck CHECK (survivant_id <> absorbe_id),
    CONSTRAINT fusion_defusion_complete_ck CHECK ((defaite_le IS NULL AND defaite_par IS NULL AND motif_defusion IS NULL)
        OR (defaite_le IS NOT NULL AND defaite_par IS NOT NULL AND motif_defusion IS NOT NULL))
);
CREATE INDEX fusion_absorbe_idx ON patient.fusion (locataire_id, absorbe_id);
CREATE INDEX fusion_survivant_idx ON patient.fusion (locataire_id, survivant_id);
ALTER TABLE patient.fusion ENABLE ROW LEVEL SECURITY;
ALTER TABLE patient.fusion FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON patient.fusion
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT SELECT, INSERT, UPDATE ON patient.fusion TO ${role_application};
--rollback DROP TABLE patient.fusion;
