--liquibase formatted sql

--changeset pci:organisation:sqlserver-demo-001 context:demo
-- ST-70 c : état final des données FICTIVES de démonstration du module (changesets PostgreSQL demo du module, appliqués
-- dans l'ordre puis relus), pour le profil local sur SQL Server. Aucune donnée client.
EXEC sp_set_session_context @key = N'app.portee', @value = NULL;
EXEC sp_set_session_context @key = N'app.locataire_id', @value = N'0f3c2b1a-0000-4000-8000-00000000d3a0';
INSERT INTO organisation.installation (locataire_id, id, code, nom, active_du, active_au, cree_le, type_installation_id) VALUES (N'0f3c2b1a-0000-4000-8000-00000000d3a0', N'6b2e0d7c-0000-4000-8000-0000000000b1', N'DEMO-H1', N'Hôpital de démonstration', N'2020-01-01', NULL, N'2026-12-14T13:36:27.184392+00:00', N'7c3f1e8d-0000-4000-8000-000000000d01');
INSERT INTO organisation.installation (locataire_id, id, code, nom, active_du, active_au, cree_le, type_installation_id) VALUES (N'0f3c2b1a-0000-4000-8000-00000000d3a0', N'6b2e0d7c-0000-4000-8000-0000000000b2', N'DEMO-C1', N'Centre d''hébergement de démonstration', N'2020-01-01', NULL, N'2026-12-14T13:36:27.184392+00:00', N'7c3f1e8d-0000-4000-8000-000000000d02');
INSERT INTO organisation.unite (locataire_id, id, installation_id, code, nom, cree_le, clientele_id) VALUES (N'0f3c2b1a-0000-4000-8000-00000000d3a0', N'6b2e0d7c-0000-4000-8000-0000000000c1', N'6b2e0d7c-0000-4000-8000-0000000000b1', N'MED-4E', N'Médecine 4e est', N'2026-12-14T13:36:27.184392+00:00', NULL);
INSERT INTO organisation.parametre_organisation (locataire_id, catalogue_types_installation_id, modifie_le, catalogue_clienteles_id) VALUES (N'0f3c2b1a-0000-4000-8000-00000000d3a0', N'7c3f1e8d-0000-4000-8000-0000000000c1', N'2026-12-14T13:36:27.220935+00:00', NULL);
EXEC sp_set_session_context @key = N'app.portee', @value = NULL;
EXEC sp_set_session_context @key = N'app.locataire_id', @value = NULL;
--rollback EXEC sp_set_session_context @key = N'app.locataire_id', @value = N'0f3c2b1a-0000-4000-8000-00000000d3a0';
--rollback DELETE FROM organisation.parametre_organisation WHERE locataire_id = N'0f3c2b1a-0000-4000-8000-00000000d3a0';
--rollback EXEC sp_set_session_context @key = N'app.portee', @value = NULL;
--rollback EXEC sp_set_session_context @key = N'app.locataire_id', @value = NULL;
--rollback EXEC sp_set_session_context @key = N'app.locataire_id', @value = N'0f3c2b1a-0000-4000-8000-00000000d3a0';
--rollback DELETE FROM organisation.unite WHERE locataire_id = N'0f3c2b1a-0000-4000-8000-00000000d3a0';
--rollback EXEC sp_set_session_context @key = N'app.portee', @value = NULL;
--rollback EXEC sp_set_session_context @key = N'app.locataire_id', @value = NULL;
--rollback EXEC sp_set_session_context @key = N'app.locataire_id', @value = N'0f3c2b1a-0000-4000-8000-00000000d3a0';
--rollback DELETE FROM organisation.installation WHERE locataire_id = N'0f3c2b1a-0000-4000-8000-00000000d3a0';
--rollback EXEC sp_set_session_context @key = N'app.portee', @value = NULL;
--rollback EXEC sp_set_session_context @key = N'app.locataire_id', @value = NULL;
