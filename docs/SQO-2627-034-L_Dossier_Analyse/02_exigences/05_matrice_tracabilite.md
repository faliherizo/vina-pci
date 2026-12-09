# Matrice de traçabilité

## État de conformité du catalogue de travail — 9 décembre 2026

Les 35 exigences du [catalogue](01_exigences_fonctionnelles.md) (EF-001 à EF-027, EFT-001 à EFT-008) sont **toutes livrées**. Chacune
est prouvée par au moins une spécification Playwright qui la cite. Ce lien est contrôlé à chaque exécution par
`a00-exigences-fonctionnelles.spec.ts`, d'après la matrice [`e2e/donnees/exigences-catalogue.json`](../../../e2e/donnees/exigences-catalogue.json).
Une exigence ajoutée au catalogue sans preuve fait échouer la suite.

**Conformité.** Elle est entière pour 31 exigences. Quatre exigences sont conformes **sous réserve** d'une réponse du client : leur
fonction est livrée et testée sur des simulateurs, mais le raccordement aux systèmes réels attend des informations encore absentes.

Scénarios ajoutés : [exigences-catalogue.md](../../../e2e/scenarios/exigences-catalogue.md). Exécution par exigence :
`outils/tests.sh e2e:exigences EF-022 EFT-007`.

| ID | Exigence | Preuves E2E (`e2e/tests/<nom>.spec.ts`) | Statut |
|---|---|---|---|
| EF-001 | La solution doit permettre la surveillance prospective et en temps réel des infections nosocomiales… | `ef001-surveillance-refus`, `st03-surveillance` | ✅ |
| EF-002 | Couvrir au minimum DACD/C. diff., SARM, ERV, EPC, bactériémies, influenza, gastroentérite et surveillance… | `ef002-programmes` | ✅ |
| EF-003 | Permettre la surveillance des infections associées aux procédures de soins, dont pneumonies sous… | `ef003-procedures`, `ef003-actes` | ✅ |
| EF-004 | Suivre les isolements en centre hospitalier et les transferts en temps réel à l'échelle régionale. | `ef004-parcours-refus` | ✅ |
| EF-005 | Aider à la gestion des éclosions en soins de courte et longue durée. | `st06-eclosions` | ✅ |
| EF-006 | Suivre les patients porteurs de germes multirésistants pendant tout leur parcours dans Santé Québec… | `ef006-statut-porteur` | ✅ |
| EF-007 | Répartir et consulter les infections par installation, secteur et unité de soins. | `ef007-pathogene` | ✅ |
| EF-008 | Produire des rapports à jour : courbes épidémiologiques, lignes du temps, taux d'infection par secteur et… | `ef008-rapports-refus`, `ef007-pathogene` | ✅ |
| EF-009 | Permettre l'extraction vers Word, Excel, PowerPoint ou formats compatibles de la suite Microsoft. | `ef009-formats`, `st08-indicateurs` | ✅ |
| EF-010 | Réduire la double saisie par interopérabilité avec SI-SPIN/INSPQ. | `st07a-transmissions`, `st44-simulateurs` | ✅ sous réserve : Format SI-SPIN provisoire (HL7 v2, ADR 0022) éprouvé sur le simulateur ST-44 ; format et accès réels à confirmer (Q-07). |
| EF-011 | Interagir avec les applications de l'établissement via ESV2. | `st15-mllp`, `st01-adt` | ✅ sous réserve : HL7 v2 par HTTP et MLLP prêts pour ESV2 ; raccordement à l'engin d'interface réel à la période de tests. |
| EF-012 | Recevoir/consommer les données pertinentes des systèmes eClinibase, ERDV, Clinibase CI, Clinibase MDAA,… | `ef012-sources`, `ef012-flux-consolide`, `ef012-referentiels-refus` | ✅ sous réserve : Connecteurs génériques ADT, ORU, actes et rendez-vous ; liste et format des flux réels à confirmer (Q-04), GIC (Q-60). |
| EF-013 | Permettre le chargement initial des données de l'outil maison « Service de protection des infections »,… | `st47-reprise`, `st48-reprise-precautions`, `st49-reprise-cas`, `st50-reprise-eclosions` | ✅ sous réserve : Reprise par gabarits CSV du système maison ; volumes et extractions à confirmer (Q-05). |
| EF-014 | Permettre la création, modification et validation par les rôles PCI selon les droits accordés. | `ef014-droits` | ✅ |
| EF-015 | Fournir une interface conviviale, intuitive et ergonomique. | `ecrans`, `collisions` | ✅ |
| EF-016 | Supporter les pratiques uniformisées de surveillance PCI. | `ef012-referentiels-refus`, `st31-jeu-reference` | ✅ |
| EF-017 | Permettre la consultation régionale des données par les utilisateurs autorisés. | `ef017-portee-installation` | ✅ |
| EF-018 | Conserver l'historique des mouvements, cas, validations, alertes et actions pour assurer la traçabilité. | `ef008-rapports-refus`, `mt05-journal` | ✅ |
| EF-019 | Permettre la configuration et l'évolution des règles de surveillance. | `ef019-regles` | ✅ |
| EF-020 | Permettre la recherche d'un patient et l'accès à sa chronologie régionale selon les habilitations. | `ef020-recherche` | ✅ |
| EF-021 | Permettre l'analyse des cas potentiellement liés et la constitution d'une éclosion. | `ef001-surveillance-refus`, `st06-eclosions`, `st17-contacts` | ✅ |
| EF-022 | Fournir des vues adaptées aux conseillères, gestionnaires, pilotes et microbiologistes. | `ef014-droits`, `mt06-tableau-de-bord` | ✅ |
| EF-023 | Gérer une fiche patient régionale unique par tenant (nom, prénom, date de naissance, état d'identité)… | `ef023-patient-refus` | ✅ |
| EF-024 | Associer à un patient plusieurs identifiants typés ; les types d'identifiant (NAM, numéro de dossier par… | `st13-identifiants` | ✅ |
| EF-025 | Rechercher un patient par nom (préfixe), date de naissance ou valeur exacte d'un identifiant sans… | `ef025-recherche-identifiant`, `ef020-recherche` | ✅ |
| EF-026 | Afficher les identifiants masqués par défaut ; le démasquage exige une permission distincte, un motif si… | `ef023-patient-refus` | ✅ |
| EF-027 | Un type d'identifiant de sensibilité élevée (ex. NAS) est inactif par défaut et ne peut être activé… | `ef027-activation`, `ef027-sensibilite` | ✅ |
| EFT-001 | La solution doit isoler les données, configurations, utilisateurs, intégrations, rapports et journaux par… | `eft006-multi-tenant`, `eft007-contexte-tenant` | ✅ |
| EFT-002 | La solution doit résoudre le tenant autorisé côté serveur à partir de l'identité et des affectations, sans… | `mt01-locataires`, `eft006-multi-tenant` | ✅ |
| EFT-003 | Un administrateur tenant doit pouvoir gérer les référentiels, règles, seuils, périodes, formulaires,… | `mt04-catalogues`, `mt07-acces`, `mt06b-formulaires` | ✅ |
| EFT-004 | Toute configuration fonctionnelle doit être versionnée, datée, auditée, testable avant publication et… | `ef019-regles`, `a52-revision-definition` | ✅ |
| EFT-005 | Les paramètres publiés doivent être appliqués sans recompilation ni redéploiement, avec invalidation… | `a77-nouvel-agent`, `a51-surveillance-programmes` | ✅ |
| EFT-006 | La solution doit permettre l'affectation d'un utilisateur à un ou plusieurs tenants avec permissions et… | `eft006-multi-tenant` | ✅ |
| EFT-007 | Les traitements asynchrones, connecteurs, fichiers, exports, recherches et notifications doivent préserver… | `eft007-contexte-tenant` | ✅ |
| EFT-008 | La plateforme doit offrir une console opérateur séparée pour provisionner/suspendre les tenants sans accès… | `mt01-locataires`, `mt01bis-console` | ✅ |

Le tableau initial ci-dessous reste comme historique de la proposition.

## Matrice initiale (proposition)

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

La grille officielle est désormais disponible : [annexe 7.00](../00_sources/07_criteres_de_conformite.md). La traçabilité critère par
critère est tenue dans les grilles de scénarios :
- [grille A, fonctionnelle](../04_roadmap/04_scenarios_exigences/01_grille_A_fonctionnelle.md), dont les 49 critères sont contrôlés
  par `e2e/donnees/exigences-fonctionnelles.json` ;
- [grille B, technique](../04_roadmap/04_scenarios_exigences/02_grille_B_technique.md).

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

Ces exigences sont livrées. Leur preuve figure à l'état de conformité du catalogue, en tête de ce document.
