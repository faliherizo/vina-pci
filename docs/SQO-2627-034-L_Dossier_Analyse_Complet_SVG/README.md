# Dossier remplacé — ne plus modifier

Ce dossier proposait d'ajouter le **NAS** à la fiche patient. Son apport a été intégré au dossier principal le 9 novembre 2026,
avec des corrections :

| Proposition de ce dossier | Ce qui est retenu | Où |
|---|---|---|
| NAS, champ fixe de l'entité Patient | Types d'identifiant **configurables par le tenant** ; NAS = un type parmi d'autres, inactif par défaut, activé avec justification | [Validation §6](../SQO-2627-034-L_Dossier_Analyse/01_analyse/03_validation_appel_offres.md#6-ajustement--informations-du-patient--nas-et-autres-identifiants), [ADR 0006](../adr/0006-identifiants-patient-configurables.md) |
| Chiffrement AES-256 et démasquage audité | Retenus : AES-256-GCM, empreinte HMAC, masque, permission + motif, journal de consultation | [MCD §6](../SQO-2627-034-L_Dossier_Analyse/03_architecture/03_mcd_global.md#6-dictionnaire-des-données-sensibles), code `backend/…/patient` |
| « Tenant » = établissement (CIUSSS, centre hospitalier) | Tenant = organisation cliente ; installations = sous-périmètres | [Multi-tenant §1](../SQO-2627-034-L_Dossier_Analyse/03_architecture/07_architecture_multitenant_parametrage.md) |
| Maquettes avec « CIUSSS Capitale-Nationale », « Tenant ID: 104 » | Maquettes UI-31 à UI-33 refaites (données fictives, aucun identifiant de tenant affiché) | `../SQO-2627-034-L_Dossier_Analyse/07_maquettes_UI/svg/UI-3*.svg` |
| Consentement de partage inter-tenant | Hors périmètre : aucun partage de données entre tenants | — |

Les fichiers d'origine sont conservés pour l'historique.
