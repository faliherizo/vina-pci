--liquibase formatted sql

--changeset pci:locataire:sqlserver-demo-001 context:demo
-- ST-70 c : état final des données FICTIVES de démonstration du module (changesets PostgreSQL demo du module, appliqués
-- dans l'ordre puis relus), pour le profil local sur SQL Server. Aucune donnée client.
EXEC sp_set_session_context @key = N'app.portee', @value = N'plateforme';
INSERT INTO locataire.locataire (locataire_id, code, nom, langues_actives, fuseau_horaire, administrateur_initial, motif_suspension, cree_le, modifie_le, destruction, modules_inactifs, offre_id, fournisseur_identite) VALUES (N'0f3c2b1a-0000-4000-8000-00000000d3a0', N'demo', N'Organisation de démonstration', N'fr-CA,en-CA', N'America/Toronto', N'developpeur-local', NULL, N'2026-12-14T13:36:26.951189+00:00', N'2026-12-14T13:36:26.951189+00:00', NULL, '<Collection/>', NULL, NULL);
INSERT INTO locataire.locataire (locataire_id, code, nom, langues_actives, fuseau_horaire, administrateur_initial, motif_suspension, cree_le, modifie_le, destruction, modules_inactifs, offre_id, fournisseur_identite) VALUES (N'0f3c2b1a-0000-4000-8000-00000000e2e9', N'demo-voisin', N'Organisation voisine (isolation)', N'fr-CA', N'America/Toronto', N'developpeur-local', NULL, N'2026-12-14T13:36:26.951189+00:00', N'2026-12-14T13:36:26.951189+00:00', NULL, '<Collection/>', NULL, NULL);
EXEC sp_set_session_context @key = N'app.portee', @value = NULL;
EXEC sp_set_session_context @key = N'app.locataire_id', @value = NULL;
--rollback EXEC sp_set_session_context @key = N'app.portee', @value = N'plateforme';
--rollback DELETE FROM locataire.locataire WHERE locataire_id = N'0f3c2b1a-0000-4000-8000-00000000e2e9';
--rollback EXEC sp_set_session_context @key = N'app.portee', @value = NULL;
--rollback EXEC sp_set_session_context @key = N'app.locataire_id', @value = NULL;
--rollback EXEC sp_set_session_context @key = N'app.portee', @value = N'plateforme';
--rollback DELETE FROM locataire.locataire WHERE locataire_id = N'0f3c2b1a-0000-4000-8000-00000000d3a0';
--rollback EXEC sp_set_session_context @key = N'app.portee', @value = NULL;
--rollback EXEC sp_set_session_context @key = N'app.locataire_id', @value = NULL;
