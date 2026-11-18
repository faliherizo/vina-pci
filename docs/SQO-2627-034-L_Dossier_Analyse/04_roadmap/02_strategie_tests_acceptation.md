# Stratégie de tests et d'acceptation

## Niveaux de test
1. Tests unitaires des règles, calculs, services et validations.
2. Tests contractuels des API et schémas de messages.
3. Tests d'intégration par système source et par événement.
4. Tests de bout en bout de parcours PCI.
5. Tests de migration et réconciliation.
6. Tests de sécurité : authentification, autorisation, audit, vulnérabilités.
7. Tests de performance et charge sur volumes représentatifs.
8. Tests de reprise : restauration, indisponibilité d'une interface, rejeu.
9. Tests d'acceptation utilisateur (UAT) par PCI/DTBI.
10. Tests de formation et d'aptitude à l'exploitation.

## Scénarios métier minimum

> Matrice détaillée exigence → scénario → spécification Playwright et données JSON : [03_scenarios_e2e_exigences.md](03_scenarios_e2e_exigences.md).
- Résultat positif créant un cas candidat.
- Résultat corrigé ou annulé.
- Patient transféré vers une autre installation avec portage actif.
- Isolement créé, modifié et levé.
- Cas exclu après validation.
- Plusieurs cas regroupés dans une éclosion.
- Rapport par installation/unité/période et export Excel.
- Message source dupliqué, tardif ou incomplet.
- Perte de connexion interface puis reprise sans doublon.
- Utilisateur sans droit tentant de consulter ou exporter un dossier.

## Acceptation
- Critères obligatoires de la grille officielle tous satisfaits.
- Interfaces convenues validées par tests et responsables.
- Données migrées réconciliées avec les sources et anomalies documentées.
- Règles de surveillance approuvées par les responsables PCI.
- Formation réalisée selon plan approuvé.
- Sécurité et architecture approuvées par DTBI/instances compétentes.
- Tests finaux et période de test de 30 jours réalisés conformément au Devis.

## Multi-tenant et paramétrage

Les règles transverses (isolation par tenant, aucune référence fonctionnelle figée, administration par tenant, critères d'acceptation MT-CA-1 à MT-CA-8) sont définies **une seule fois** dans [`07_architecture_multitenant_parametrage.md`](../03_architecture/07_architecture_multitenant_parametrage.md). Ce document s'y conforme et ne les répète pas.

## Campagne de tests multi-tenant obligatoire
Préparer au minimum deux tenants de test ayant des référentiels, règles, unités, rôles et paramètres volontairement différents. Vérifier les accès positifs dans chaque tenant et les refus croisés pour API, UI, recherche, rapports, exports, fichiers, notifications, jobs asynchrones, connecteurs, caches et audit. Tester les changements de tenant, les sessions multi-tenant, l'expiration des droits, la publication/rollback de configuration et les messages sans tenant. Tout défaut de fuite inter-tenant est bloquant.
