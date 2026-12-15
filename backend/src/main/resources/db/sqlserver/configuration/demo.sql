--liquibase formatted sql

--changeset pci:configuration:sqlserver-demo-001 context:demo
-- ST-70 d : état final des données FICTIVES de démonstration du module (pci:configuration:demo-001-complement-aide), pour le profil
-- local sur SQL Server : complément d'aide du registre des cas pour les deux tenants fictifs. Aucune donnée client.
EXEC sp_set_session_context @key = N'app.portee', @value = NULL;
EXEC sp_set_session_context @key = N'app.locataire_id', @value = N'0f3c2b1a-0000-4000-8000-00000000d3a0';
INSERT INTO configuration.complement_aide (locataire_id, cle_ecran, blocs) VALUES (N'0f3c2b1a-0000-4000-8000-00000000d3a0', N'cas', N'{"fr-CA": [{"type": "PARAGRAPHE", "texte": "Joindre l''équipe PCI au poste 1234 avant de confirmer un cas de C. difficile."}, {"type": "LIEN", "libelle": "Guide de surveillance de l''organisation", "adresse": "/aide"}], "en-CA": [{"type": "PARAGRAPHE", "texte": "Call the IPC team at extension 1234 before confirming a C. difficile case."}]}');
EXEC sp_set_session_context @key = N'app.locataire_id', @value = N'0f3c2b1a-0000-4000-8000-00000000e2e9';
INSERT INTO configuration.complement_aide (locataire_id, cle_ecran, blocs) VALUES (N'0f3c2b1a-0000-4000-8000-00000000e2e9', N'cas', N'{"fr-CA": [{"type": "PARAGRAPHE", "texte": "Joindre l''équipe PCI au poste 1234 avant de confirmer un cas de C. difficile."}, {"type": "LIEN", "libelle": "Guide de surveillance de l''organisation", "adresse": "/aide"}], "en-CA": [{"type": "PARAGRAPHE", "texte": "Call the IPC team at extension 1234 before confirming a C. difficile case."}]}');
EXEC sp_set_session_context @key = N'app.locataire_id', @value = NULL;
--rollback EXEC sp_set_session_context @key = N'app.locataire_id', @value = N'0f3c2b1a-0000-4000-8000-00000000d3a0';
--rollback DELETE FROM configuration.complement_aide WHERE locataire_id = N'0f3c2b1a-0000-4000-8000-00000000d3a0';
--rollback EXEC sp_set_session_context @key = N'app.locataire_id', @value = N'0f3c2b1a-0000-4000-8000-00000000e2e9';
--rollback DELETE FROM configuration.complement_aide WHERE locataire_id = N'0f3c2b1a-0000-4000-8000-00000000e2e9';
--rollback EXEC sp_set_session_context @key = N'app.locataire_id', @value = NULL;
