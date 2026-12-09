# Exigences fonctionnelles — catalogue initial

> Les exigences ci-dessous sont extraites ou dérivées du Devis. Les identifiants `EF-*` sont des identifiants de travail et ne remplacent pas les identifiants officiels de la grille de conformité A.*.
>
> **État au 9 décembre 2026.** Les 35 exigences sont livrées et prouvées par des spécifications E2E. Quatre restent sous réserve d'une
> réponse du client : EF-010, EF-011, EF-012 et EF-013. Détail : [état de conformité](05_matrice_tracabilite.md). Matrice exécutable :
> `e2e/donnees/exigences-catalogue.json`. Toute exigence ajoutée ici doit y entrer, sinon `a00-exigences-fonctionnelles.spec.ts` échoue.

| ID | Exigence | Source/statut | Priorité proposée |
|---|---|---|---|
| EF-001 | La solution doit permettre la surveillance prospective et en temps réel des infections nosocomiales régionales. | [SOURCE] Devis, objectifs AO | Must |
| EF-002 | Couvrir au minimum DACD/C. diff., SARM, ERV, EPC, bactériémies, influenza, gastroentérite et surveillance syndromique. | [SOURCE] | Must |
| EF-003 | Permettre la surveillance des infections associées aux procédures de soins, dont pneumonies sous ventilateur, bactériémies sur cathéter d'hémodialyse, infections urinaires sur cathéter et infections de sites opératoires. | [SOURCE] | Must |
| EF-004 | Suivre les isolements en centre hospitalier et les transferts en temps réel à l'échelle régionale. | [SOURCE] | Must |
| EF-005 | Aider à la gestion des éclosions en soins de courte et longue durée. | [SOURCE] | Must |
| EF-006 | Suivre les patients porteurs de germes multirésistants pendant tout leur parcours dans Santé Québec Outaouais et déclencher une alerte porteur. | [SOURCE] | Must |
| EF-007 | Répartir et consulter les infections par installation, secteur et unité de soins. | [SOURCE] | Must |
| EF-008 | Produire des rapports à jour : courbes épidémiologiques, lignes du temps, taux d'infection par secteur et autres rapports. | [SOURCE] | Must |
| EF-009 | Permettre l'extraction vers Word, Excel, PowerPoint ou formats compatibles de la suite Microsoft. | [SOURCE] | Must |
| EF-010 | Réduire la double saisie par interopérabilité avec SI-SPIN/INSPQ. | [SOURCE] | Must |
| EF-011 | Interagir avec les applications de l'établissement via ESV2. | [SOURCE] | Must |
| EF-012 | Recevoir/consommer les données pertinentes des systèmes eClinibase, ERDV, Clinibase CI, Clinibase MDAA, SICHELD, SIL-P et Radimage selon les flux convenus ; candidats à confirmer pour les dénominateurs : GIC (interventions, ISO), Renal insight (hémodialyse), Medurge (urgences). | [SOURCE] + [DÉDUCTION] C-01 à C-03, Q-04 | Must |
| EF-013 | Permettre le chargement initial des données de l'outil maison « Service de protection des infections », sous réserve de faisabilité. | [SOURCE] | Must/à cadrer |
| EF-014 | Permettre la création, modification et validation par les rôles PCI selon les droits accordés. | [SOURCE] Devis, tableau licences | Must |
| EF-015 | Fournir une interface conviviale, intuitive et ergonomique. | [SOURCE] | Must |
| EF-016 | Supporter les pratiques uniformisées de surveillance PCI. | [SOURCE] | Must |
| EF-017 | Permettre la consultation régionale des données par les utilisateurs autorisés. | [DÉDUCTION] | Must |
| EF-018 | Conserver l'historique des mouvements, cas, validations, alertes et actions pour assurer la traçabilité. | [DÉDUCTION] | Must |
| EF-019 | Permettre la configuration et l'évolution des règles de surveillance. | [DÉDUCTION] appuyée par entretien/évolution des règles | Should |
| EF-020 | Permettre la recherche d'un patient et l'accès à sa chronologie régionale selon les habilitations. | [DÉDUCTION] | Must |
| EF-021 | Permettre l'analyse des cas potentiellement liés et la constitution d'une éclosion. | [DÉDUCTION] | Should |
| EF-022 | Fournir des vues adaptées aux conseillères, gestionnaires, pilotes et microbiologistes. | [DÉDUCTION] | Should |
| EF-023 | Gérer une **fiche patient** régionale unique par tenant (nom, prénom, date de naissance, état d'identité) complétée par des **champs configurables** activables par le tenant (sexe, langue, date de décès…). | [PROPOSITION] ajustement patient, Q-13 | Must |
| EF-024 | Associer à un patient **plusieurs identifiants typés** ; les **types d'identifiant** (NAM, numéro de dossier par installation, NAS, identifiant source…) sont **créés et paramétrés par l'administrateur du tenant** : portée, validation, sensibilité, masquage, unicité, motif de démasquage, activation. | [PROPOSITION] ajustement patient | Must |
| EF-025 | Rechercher un patient par nom (préfixe), date de naissance ou **valeur exacte d'un identifiant** sans déchiffrer la base (empreinte). | [DÉDUCTION] EF-020 | Must |
| EF-026 | Afficher les identifiants **masqués** par défaut ; le **démasquage** exige une permission distincte, un **motif** si le type l'impose, et produit une entrée au journal de consultation. | [DÉDUCTION] ENF-022, CT-10.15.03 | Must |
| EF-027 | Un type d'identifiant de sensibilité **élevée** (ex. NAS) est **inactif par défaut** et ne peut être activé qu'avec une justification enregistrée (finalité, approbateur). | [DÉDUCTION] principe de nécessité, Q-12 | Must |

## Critères d'acceptation transverses
- Toute donnée importée conserve sa provenance, son horodatage et son identifiant source.
- Une donnée rejetée ou ambiguë est mise en exception et ne crée pas silencieusement un doublon.
- Les cas candidats ne sont pas considérés confirmés sans la validation prévue par les règles métier.
- Les calculs sont reproductibles et affichent période, périmètre, définition et dénominateur.
- Les droits sont vérifiés côté serveur pour chaque consultation, export et modification.
- Les exports respectent les filtres et habilitations de l'utilisateur.

## Multi-tenant et paramétrage

Les règles transverses (isolation par tenant, aucune référence fonctionnelle figée, administration par tenant, critères d'acceptation MT-CA-1 à MT-CA-8) sont définies **une seule fois** dans [`07_architecture_multitenant_parametrage.md`](../03_architecture/07_architecture_multitenant_parametrage.md). Ce document s'y conforme et ne les répète pas.

## Exigences fonctionnelles transverses multi-tenant (à intégrer au backlog)

| ID proposé | Exigence | Priorité |
|---|---|---|
| EFT-001 | La solution doit isoler les données, configurations, utilisateurs, intégrations, rapports et journaux par tenant. | Must |
| EFT-002 | La solution doit résoudre le tenant autorisé côté serveur à partir de l'identité et des affectations, sans faire confiance au tenant fourni par le client. | Must |
| EFT-003 | Un administrateur tenant doit pouvoir gérer les référentiels, règles, seuils, périodes, formulaires, workflows, menus, tableaux de bord, rapports, rôles et paramètres d'intégration autorisés depuis sa console. | Must |
| EFT-004 | Toute configuration fonctionnelle doit être versionnée, datée, auditée, testable avant publication et soumise à approbation selon sa criticité. | Must |
| EFT-005 | Les paramètres publiés doivent être appliqués sans recompilation ni redéploiement, avec invalidation contrôlée des caches. | Must |
| EFT-006 | La solution doit permettre l'affectation d'un utilisateur à un ou plusieurs tenants avec permissions et périmètres distincts. | Must |
| EFT-007 | Les traitements asynchrones, connecteurs, fichiers, exports, recherches et notifications doivent préserver le contexte tenant. | Must |
| EFT-008 | La plateforme doit offrir une console opérateur séparée pour provisionner/suspendre les tenants sans accès clinique implicite. | Should |
