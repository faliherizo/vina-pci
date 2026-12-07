--liquibase formatted sql

--changeset pci:precaution:003-origine-reprise
-- ST-54 : notes complémentaires et prélèvement d'origine d'une précaution reprise du système maison (D-99). Table distincte : la
-- mise à jour d'une précaution réécrit sa ligne entière, l'origine ne doit pas en dépendre.
CREATE TABLE precaution.origine_reprise (
    locataire_id   UUID NOT NULL,
    id             UUID NOT NULL,
    notes          VARCHAR(4000),
    prelevement_le DATE,
    resultat       VARCHAR(100),
    CONSTRAINT origine_reprise_pk PRIMARY KEY (locataire_id, id),
    CONSTRAINT origine_reprise_precaution_fk FOREIGN KEY (locataire_id, id) REFERENCES precaution.precaution (locataire_id, id)
);
ALTER TABLE precaution.origine_reprise ENABLE ROW LEVEL SECURITY;
ALTER TABLE precaution.origine_reprise FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_locataire ON precaution.origine_reprise
    USING (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid)
    WITH CHECK (locataire_id = NULLIF(current_setting('app.locataire_id', true), '')::uuid);
GRANT SELECT, INSERT ON precaution.origine_reprise TO ${role_application};
--rollback REVOKE ALL ON precaution.origine_reprise FROM ${role_application};
--rollback DROP TABLE precaution.origine_reprise;
