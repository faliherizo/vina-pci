# Dossier d'analyse et de conception — SQO-2627-034-L

**Projet :** Acquisition d'une solution informatique en prévention et contrôle des infections (PCI)  
**Organisme :** Santé Québec Outaouais  
**Référence :** SQO-2627-034-L  
**Date de référence documentaire :** 4 novembre 2026 (date d'émission indiquée dans la Régie et le Devis)

## Contenu
- `00_sources/` : transcription du Devis, de la Régie et des facteurs de rendement ; extraits structurants du Contrat et du Formulaire ;
  bordereau de prix, grille de conformité et critères d'évaluation (reçus le 19 novembre 2026).
- `reponses/` : addenda du client et analyses (addenda 01, pièces reçues, réponses proposées à la grille de conformité).
- `01_analyse/` : synthèse du besoin métier, périmètre, acteurs, hypothèses, risques et glossaire.
- `02_exigences/` : exigences fonctionnelles, non fonctionnelles, applicatives/techniques, exigences du soumissionnaire et traçabilité.
- `03_architecture/` : architecture cible proposée, diagrammes de contexte, composants, déploiement, MCD, séquences et BPMN 2.0.
- `04_roadmap/` : roadmap de réalisation, jalons, stratégie de tests et critères d'acceptation.
- `05_stories/` : backlog initial et dossiers individuels par story (analyse, ADR, MCD et séquence).
- `06_questions_client/` : questions ouvertes Q-01 à Q-14 à adresser au client (avant le 30 novembre 2026).

## Lecture importante — statut des informations
- **[SOURCE]** : élément explicitement présent dans les trois documents fournis.
- **[DÉDUCTION]** : besoin métier ou exigence dérivée logiquement du texte source, à faire confirmer.
- **[PROPOSITION]** : choix d'architecture ou de conception recommandé, non imposé explicitement par l'appel d'offres.
- **[À VALIDER]** : information absente, ambiguë ou contradictoire à clarifier avec Santé Québec Outaouais.

## Validation du 9 novembre 2026
Lire d'abord [`01_analyse/03_validation_appel_offres.md`](01_analyse/03_validation_appel_offres.md) : corpus réel (cinq PDF), faits
contractuels confirmés, obligations du Contrat ajoutées (ENF-021 à ENF-030), constats sur le Devis (GIC, Renal insight…),
corrections du dossier et position sur le NAS.

## Limite documentaire majeure
Les PDF transmis comprennent le Devis, la Régie et la grille/fiches d'évaluation du rendement. Le Devis renvoie à une **grille de conformité** contenant les exigences détaillées A et B, mais cette grille n'est pas fournie comme document distinct dans les pièces reçues. La fiche de rendement cite des identifiants tels que A.1.1 à A.7.7 et B.1.1 à B.14.1, sans en reproduire le libellé intégral. Le présent dossier ne prétend donc pas reconstituer ces critères numérotés manquants. Il liste les exigences explicites extraites des documents et identifie les éléments à obtenir.

## Références sources
1. `00_sources/01_devis_technique.md` — contexte, objectifs, périmètre fonctionnel, interfaces, implantation, soutien, environnements et annexes.
2. `00_sources/02_regie_appel_offres.md` — règles de soumission, admissibilité, conformité, évaluation, prix et durée contractuelle.
3. `00_sources/03_facteurs_evaluation_rendement.md` — facteurs de rendement et indicateurs de qualité attendue.


## Maquettes UI ajoutées

Le dossier `07_maquettes_UI/` contient 15 écrans web en SVG éditable, leurs rendus PNG, un aperçu global, la structure de menus et la matrice de correspondance des exigences EF-001 à EF-022. Voir `07_maquettes_UI/README_MAQUETTES_UI.md`.


## Décision structurante ajoutée — multi-tenant
La conception est désormais fondée sur une plateforme multi-tenant, avec isolation des données/configurations par `tenant_id` et administration dynamique des paramètres fonctionnels depuis la console de chaque tenant. Consulter `03_architecture/07_architecture_multitenant_parametrage.md`, `03_architecture/08_mcd_multitenant.md` et `07_maquettes_UI/README_MAQUETTES_UI.md`. Les paramètres cliniques et nomenclatures doivent être validés par les responsables PCI; aucun contenu de démonstration ne vaut règle de production.


## Écrans de création et manipulation des données

- Analyse détaillée : `07_maquettes_UI/ANALYSE_ECRANS_SAISIE_ET_MANIPULATION.md`
- Matrice des opérations par rôle : `02_exigences/03_matrice_operations_par_role.md`
- 30 écrans web : UI-01 à UI-30, dont 14 formulaires détaillés de création, édition, validation, configuration et export (UI-17 à UI-30).

- Journal des ajouts : `CHANGELOG_SAISIE_DETAILLEE.md`

## Architecture logicielle et code

- Architecture logicielle, guide des paquets, ADR, glossaire : [`docs/`](../README.md).
- Squelette exécutable conforme aux normes : `backend/` (Java), `frontend/` (React), `e2e/` (Playwright) à la racine du dépôt.
