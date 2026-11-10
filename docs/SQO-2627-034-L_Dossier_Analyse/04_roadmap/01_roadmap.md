# Roadmap de réalisation proposée

> Le Devis demande une implantation en deux phases, première phase visée pour l'hiver 2027, avec au maximum 3 mois entre phases. Les durées ci-dessous sont une proposition de planification et doivent être recalées après atelier de cadrage, disponibilité des systèmes sources et grille de conformité complète.

| Phase | Fenêtre indicative | Objectifs / livrables | Jalons |
|---|---|---|---|
| 0. Cadrage | Nov.–déc. 2026 | Clarification, inventaire données/interfaces, grille conformité, gouvernance, risques, critères d'acceptation | Cadrage approuvé |
| 1. Conception | Déc. 2026–janv. 2027 | Architecture, sécurité, MCD, règles PCI, UX, contrats d'interface, stratégie migration | Architecture et MCD approuvés |
| 1b. Squelette applicatif | Nov. 2026 (fait) | Monolithe modulaire Java/React, isolation RLS, portes de qualité, référentiel des types d'identifiant, module patient (ST-13) | Portes vertes |
| 2. Socle technique | Janv.–févr. 2027 | Environnements test/prod, identité, audit, CI/CD, observabilité | Socle prêt |
| 3. Produit minimal PCI | Févr.–mars 2027 | Patients/séjours, résultats, cas, validation, isolements, alertes, tableaux de bord de base | Tests intégrés |
| 4. Phase 1 — hôpitaux | Hiver 2027 (cible contractuelle) | Interfaces prioritaires, migration, formation, accompagnement sur site, validation | Mise en service hôpitaux |
| 5. Stabilisation | Après phase 1 | Hypercare, correction, mesure qualité, revue des SLA | PV de stabilisation |
| 6. Phase 2 — milieux de vie | Dans les 3 mois max après phase 1 | Déploiement MDAA/CHSLD, interfaces, migration, formation et support local | Mise en service milieux de vie |
| 7. Acceptation finale | Après tests/validation | Tests finaux, période de tests 30 jours selon Devis, dossier d'exploitation et transfert | Acceptation finale |
| 8. Exploitation | 3 ans fermes + 2 options soutien | Support, maintenance, mises à jour, évolution règles, formation continue | Revues de service |

## Dépendances critiques
- Réception de la grille de conformité A/B complète.
- Disponibilité des responsables PCI et DTBI.
- Accès aux environnements et documentation des systèmes.
- Contrats d'interface et autorisations des fournisseurs.
- Qualité des identifiants patient et référentiels.
- Définition des règles provinciales et dénominateurs statistiques.
- Décision hébergement, résidence et sécurité.
- Faisabilité de migration du système maison.

## Livrables par jalon
- Dossier d'architecture et sécurité approuvé.
- MCD et dictionnaire de données approuvés.
- Spécifications d'interface et matrice de mapping.
- Catalogue de règles de surveillance.
- Plan de migration et rapport de réconciliation.
- Plan de tests, résultats et anomalies.
- Matériel de formation et preuves de participation.
- Guide d'exploitation, sauvegarde/restauration, support et SLA.

## Multi-tenant et paramétrage

Les règles transverses (isolation par tenant, aucune référence fonctionnelle figée, administration par tenant, critères d'acceptation MT-CA-1 à MT-CA-8) sont définies **une seule fois** dans [`07_architecture_multitenant_parametrage.md`](../03_architecture/07_architecture_multitenant_parametrage.md). Ce document s'y conforme et ne les répète pas.

## Prérequis de réalisation multi-tenant
La fondation multi-tenant (résolution du tenant, isolation données, RBAC/ABAC tenant-scoped, service de configuration, audit et tests de non-régression inter-tenant) doit être livrée avant ou avec les premiers modules métier. Il est interdit de développer d'abord une version mono-tenant puis d'ajouter l'isolation après coup. La console d'administration tenant et le cycle de vie des configurations sont des livrables de première phase.
