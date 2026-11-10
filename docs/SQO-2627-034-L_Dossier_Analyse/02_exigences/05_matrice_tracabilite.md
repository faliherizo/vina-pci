# Matrice de traçabilité initiale

| Exigence de travail | Source documentaire | Story liée | Preuve/validation attendue |
|---|---|---|---|
| EF-001/002 Surveillance pathogènes | Devis, objectifs AO, p. 5 | ST-02, ST-03 | Scénarios de surveillance et jeux de données |
| EF-003 Infections associées aux procédures | Devis, p. 5 | ST-03 | Règles validées par PCI |
| EF-004 Isolements/transferts | Devis, p. 5 | ST-04 | Démonstration chronologie patient |
| EF-005 Éclosions | Devis, p. 5 | ST-06 | Scénarios courte/longue durée |
| EF-006 Porteurs BMR | Devis, p. 6 | ST-05 | Parcours multi-installations et alertes |
| EF-008/009 Rapports et exports | Devis, p. 6 | ST-08 | Comparaison calculs et exports |
| EF-010/011 SI-SPIN, ESV2 | Devis, p. 6 | ST-07 | Tests d'intégration et accusés |
| Interfaces sources | Devis, p. 7 et annexe 4 | ST-01, ST-07 | Contrats d'interface, tests E2E |
| Environnements et migration | Devis, p. 11–12 | ST-01, ST-10 | PV migration, tests de non-régression |
| Formation | Devis, p. 13 | ST-11 | Présences, évaluations, supports |
| SLA et soutien | Devis, p. 14 et annexe 5 | ST-12 | Rapport de tests SLA |
| Sécurité/technologie | Devis, annexes 1–2; grille B non fournie | ST-09 | Dossier sécurité approuvé |
| EF-023 à EF-027 Fiche patient, identifiants configurables, démasquage audité | Ajustement patient ; CT-10.15.03 | ST-13 | `PatientControllerTest`, `IdentifiantPatientTest`, `TypeIdentifiantTest`, suite d'isolation |
| ENF-021 à ENF-023, ENF-026 Renseignements de santé, minimisation, hébergement | Contrat 0.01.23–24, 10.15.02–03 | ST-09, ST-13 | Dictionnaire des données sensibles (MCD §6), revue PRP |
| ENF-027, ENF-029 Export et destruction par tenant | Contrat 10.15.03 d vi, 10.15.05 | MT-09 | MT-CA-7 |
| ENF-028 Événements de sécurité | Contrat 10.15.04 | ST-12 | Procédure d'incident testée, journal inaltérable |
| ENF-020 Accessibilité WCAG 2.2 AA / SGQRI 008 | Proposition | Toutes | axe-core par écran × état × thème (E2E) |

## Critères A.* et B.*
Le formulaire/grille de conformité intégral n'est pas présent parmi les pièces fournies. Les références suivantes apparaissent dans la fiche de rendement, mais leurs libellés ne sont pas disponibles ici :
- A.1.1 à A.1.8; A.2.1; A.3.1 à A.3.5; A.4.1 à A.4.13; A.5.1 à A.5.3; A.6.1 à A.6.2; A.7.1 à A.7.7.
- B.1.1 à B.1.16; B.2.1 à B.2.6; B.3.1 à B.3.6; B.4.1; B.5.1 à B.5.3; B.6.1 à B.6.10; B.7.1 à B.7.28; B.9.1 à B.9.3; B.10.1 à B.10.16; B.11.1 à B.11.3; B.12.1 à B.12.4; B.13.1 à B.13.17; B.14.1.
- Obtenir la grille officielle pour compléter cette matrice critère par critère et éviter toute omission de conformité.

## Multi-tenant et paramétrage

Les règles transverses (isolation par tenant, aucune référence fonctionnelle figée, administration par tenant, critères d'acceptation MT-CA-1 à MT-CA-8) sont définies **une seule fois** dans [`07_architecture_multitenant_parametrage.md`](../03_architecture/07_architecture_multitenant_parametrage.md). Ce document s'y conforme et ne les répète pas.

## Traçabilité des exigences transverses multi-tenant (proposition)

| ID | Conception / livrable | Vérification principale |
|---|---|---|
| EFT-001 | Architecture multi-tenant, MCD multi-tenant, sécurité | Tests d'isolation A/B sur toutes les surfaces |
| EFT-002 | Résolution contexte tenant côté serveur | Tenant falsifié ou absent rejeté |
| EFT-003 | Console d'administration tenant, catalogue de configuration | Paramètres modifiables sans changement de code |
| EFT-004 | Versionnement et workflow de publication | Audit, approbation, rollback et date d'effet |
| EFT-005 | Service de configuration et invalidation cache | Modification publiée sans redéploiement |
| EFT-006 | Affectations utilisateur-tenant et RBAC/ABAC | Utilisateur multi-tenant avec périmètres distincts |
| EFT-007 | Connecteurs, bus, jobs, stockage et exports tenant-aware | Messages/jobs sans tenant rejetés |
| EFT-008 | Console opérateur plateforme | Provisionnement/suspension sans accès clinique implicite |

Ces exigences sont des propositions de conception à valider et à rattacher aux identifiants officiels de conformité lorsque les grilles A/B seront disponibles.
