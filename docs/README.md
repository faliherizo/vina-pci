# Documentation — plateforme PCI (SQO-2627-034-L)

| Besoin | Document |
|---|---|
| **Se connecter à l'application en local** (utilisateurs de démonstration, session, dépannage) | [connexion-demonstration.md](connexion-demonstration.md) |
| **Chaîne de livraison et palier OVH** : étapes, réglages GitHub, préparation du serveur, DNS, certificat, retour arrière | [exploitation/chaine-de-livraison.md](exploitation/chaine-de-livraison.md) |
| Défi anti-robot de la page de connexion (B.10.19) : activation dans un royaume, réglages, surveillance, dépannage | [exploitation/defi-anti-robot.md](exploitation/defi-anti-robot.md) |
| Ce que demande l'appel d'offres, ce qui est validé, ce qui manque | [Validation de l'appel d'offres](SQO-2627-034-L_Dossier_Analyse/01_analyse/03_validation_appel_offres.md) |
| Dossier d'analyse complet (sources, exigences, architecture de solution, MCD, stories, maquettes) | [SQO-2627-034-L_Dossier_Analyse/](SQO-2627-034-L_Dossier_Analyse/README.md) |
| **Décisions en attente** (tirs lourds, lien ODBC B.2.5, hypothèses à faire confirmer) et méthode pour trancher | [decisions-en-attente.md](decisions-en-attente.md) |
| Questions à poser au client avant le 30 novembre 2026 | [Questions ouvertes](SQO-2627-034-L_Dossier_Analyse/06_questions_client/01_questions_ouvertes.md) · [questions à impact fonctionnel](SQO-2627-034-L_Dossier_Analyse/06_questions_client/02_questions_impact_fonctionnel.md) |
| Règles multi-tenant et configuration dynamique (source unique) | [Multi-tenant et paramétrage](SQO-2627-034-L_Dossier_Analyse/03_architecture/07_architecture_multitenant_parametrage.md) |
| Modèle de données validé | [MCD global](SQO-2627-034-L_Dossier_Analyse/03_architecture/03_mcd_global.md) · [modèle physique](SQO-2627-034-L_Dossier_Analyse/03_architecture/08_mcd_multitenant.md) |
| Architecture logicielle (modules, paquets, règles exécutables, API, portes) | [architecture/02-architecture-logicielle.md](architecture/02-architecture-logicielle.md) |
| Où va chaque classe | [architecture/06-guide-ddd-clean-cqrs.md](architecture/06-guide-ddd-clean-cqrs.md) |
| Décisions | [adr/](adr/README.md) |
| Normes de développement | [normes/04-normes-de-developpement.md](normes/04-normes-de-developpement.md) |
| Méthode de réalisation d'un récit | [recits/README.md](recits/README.md) |
| **Scénarios par exigence du client** (grilles A et B, EF/EFT, ENF ; BDD et E2E) | [04_roadmap/04_scenarios_exigences/](SQO-2627-034-L_Dossier_Analyse/04_roadmap/04_scenarios_exigences/README.md) |
| Scénarios BDD exécutables (Gherkin en Markdown, Cucumber-JVM) | [backend/src/bdd/](../backend/src/bdd/README.md) |
| Scénarios E2E par exigence fonctionnelle (matrice, statuts, écarts) | [04_roadmap/03_scenarios_e2e_exigences.md](SQO-2627-034-L_Dossier_Analyse/04_roadmap/03_scenarios_e2e_exigences.md) |
| Performance | [performance/sli-slo-sla.md](performance/sli-slo-sla.md) |
| **Sécurité : tests de pénétration** (chaque route, ZAP, Trivy ; constats, correctifs, justification) | [securite/rapport-tests-penetration.md](securite/rapport-tests-penetration.md) · [projet `pentest/`](../pentest/README.md) |
| Contrat d'API | [api/openapi.json](api/openapi.json) |
| Vocabulaire | [glossaire.md](glossaire.md) |

Le dossier [`SQO-2627-034-L_Dossier_Analyse_Complet_SVG/`](SQO-2627-034-L_Dossier_Analyse_Complet_SVG/README.md) est **remplacé** :
son apport (identifiants patient, NAS) est intégré au dossier principal.
