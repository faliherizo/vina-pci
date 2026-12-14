--liquibase formatted sql

--changeset pci:locataire:009-avis-arret
-- ST-41 (addenda 03, gabarit SQ-EXI02 X-7.6) : avis d'arrêt planifié publié par l'éditeur, affiché aux tenants visés au moins
-- 24 h avant l'arrêt et jusqu'à sa fin. Données de l'éditeur (schéma plateforme, aucune colonne locataire_id) ; la cible désigne
-- un tenant inscrit par locataire_vise. Types SQL portables (ADR 0039).
CREATE TABLE plateforme.avis_arret (
    avis_arret_id   UUID                     NOT NULL,
    debut           TIMESTAMP WITH TIME ZONE NOT NULL,
    fin             TIMESTAMP WITH TIME ZONE NOT NULL,
    message_fr      VARCHAR(500)             NOT NULL,
    message_en      VARCHAR(500)             NOT NULL,
    tous_locataires BOOLEAN                  NOT NULL,
    publie_le       TIMESTAMP WITH TIME ZONE NOT NULL,
    retire_le       TIMESTAMP WITH TIME ZONE,
    CONSTRAINT avis_arret_pk PRIMARY KEY (avis_arret_id),
    CONSTRAINT avis_arret_periode_ck CHECK (fin > debut)
);
CREATE INDEX avis_arret_fin_idx ON plateforme.avis_arret (fin);
CREATE TABLE plateforme.avis_arret_cible (
    avis_arret_id  UUID NOT NULL,
    locataire_vise UUID NOT NULL,
    CONSTRAINT avis_arret_cible_pk PRIMARY KEY (avis_arret_id, locataire_vise),
    CONSTRAINT avis_arret_cible_avis_fk FOREIGN KEY (avis_arret_id) REFERENCES plateforme.avis_arret (avis_arret_id),
    CONSTRAINT avis_arret_cible_locataire_fk FOREIGN KEY (locataire_vise) REFERENCES locataire.locataire (locataire_id)
);
--rollback DROP TABLE plateforme.avis_arret_cible;
--rollback DROP TABLE plateforme.avis_arret;

--changeset pci:locataire:010-avis-arret-isolation
-- Écriture en portée plateforme seulement. Lecture du tenant par la RLS, comme plateforme.offre : le registre des tenants ne lui
-- montre que sa ligne, donc une cible n'est visible que du tenant qu'elle désigne, et un avis que s'il vise ce tenant ou tous les
-- tenants. Une session sans tenant ni portée ne voit rien.
ALTER TABLE plateforme.avis_arret ENABLE ROW LEVEL SECURITY;
ALTER TABLE plateforme.avis_arret FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_plateforme ON plateforme.avis_arret
    USING (current_setting('app.portee', true) = 'plateforme'
           OR (tous_locataires AND EXISTS (SELECT 1 FROM locataire.locataire l))
           OR avis_arret_id IN (SELECT c.avis_arret_id FROM plateforme.avis_arret_cible c))
    WITH CHECK (current_setting('app.portee', true) = 'plateforme');
ALTER TABLE plateforme.avis_arret_cible ENABLE ROW LEVEL SECURITY;
ALTER TABLE plateforme.avis_arret_cible FORCE ROW LEVEL SECURITY;
CREATE POLICY isolation_plateforme ON plateforme.avis_arret_cible
    USING (current_setting('app.portee', true) = 'plateforme'
           OR locataire_vise IN (SELECT l.locataire_id FROM locataire.locataire l))
    WITH CHECK (current_setting('app.portee', true) = 'plateforme');
GRANT SELECT, INSERT, UPDATE ON plateforme.avis_arret TO ${role_application};
GRANT SELECT, INSERT ON plateforme.avis_arret_cible TO ${role_application};
--rollback REVOKE ALL ON plateforme.avis_arret_cible FROM ${role_application};
--rollback REVOKE ALL ON plateforme.avis_arret FROM ${role_application};
--rollback DROP POLICY isolation_plateforme ON plateforme.avis_arret_cible;
--rollback DROP POLICY isolation_plateforme ON plateforme.avis_arret;

--changeset pci:locataire:011-fournisseur-colonnes-generees
-- Le fournisseur d'identité reste un document JSON, seule source de vérité ; ses trois critères de recherche en sont dérivés par la
-- base pour que les requêtes restent en JPQL portable, sans fonction JSON propre à un moteur (ADR 0039, ST-70 c). Même procédé que
-- la colonne calculée cle_emetteur de SQL Server.
ALTER TABLE locataire.locataire
    ADD COLUMN emetteur VARCHAR(500) GENERATED ALWAYS AS (fournisseur_identite ->> 'emetteur') STORED,
    ADD COLUMN fournisseur_actif BOOLEAN GENERATED ALWAYS AS
        (COALESCE(CAST(fournisseur_identite ->> 'estActif' AS BOOLEAN), false)) STORED,
    ADD COLUMN visible_au_choix BOOLEAN GENERATED ALWAYS AS
        (COALESCE(CAST(fournisseur_identite ->> 'estVisibleAuChoix' AS BOOLEAN), false)) STORED;
--rollback ALTER TABLE locataire.locataire DROP COLUMN visible_au_choix, DROP COLUMN fournisseur_actif, DROP COLUMN emetteur;
