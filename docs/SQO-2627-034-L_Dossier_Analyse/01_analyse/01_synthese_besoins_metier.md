# Synthèse des besoins métier

## 1. Contexte et problème
[SOURCE] Le service PCI couvre les installations de Santé Québec Outaouais. Le logiciel maison, créé en 2005, est désuet, non modifiable et hébergé sur un serveur qui n'est plus supporté. Certaines installations ne peuvent pas être ajoutées à l'application; leur suivi se fait manuellement. Les ressaisies locales et provinciales mobilisent du temps et augmentent le risque d'erreur.

## 2. Vision métier
Mettre à disposition une plateforme régionale unique de prévention et contrôle des infections, permettant de collecter et consolider les données utiles, détecter les situations à risque, soutenir les interventions PCI et produire rapidement des indicateurs fiables pour les équipes cliniques et la direction.

## 3. Résultats attendus
- Augmenter le nombre de surveillances réalisées et réduire les compilations manuelles.
- Réduire les doubles saisies, améliorer validité, fiabilité et traçabilité des données.
- Détecter rapidement les cas liés à des pathogènes transmissibles et les signaux d'éclosion.
- Suivre un patient porteur tout au long de son parcours régional.
- Donner aux équipes et gestionnaires une visibilité à jour sur les infections par unité/secteur.
- Faciliter les déclarations et transmissions vers SI-SPIN, lorsque l'interface est confirmée.
- Uniformiser les pratiques PCI et soutenir l'amélioration continue.

## 4. Périmètre fonctionnel
1. Surveillance prospective et temps réel des infections nosocomiales panhospitalières : DACD/C. diff., SARM, ERV, EPC, bactériémies, influenza, gastroentérite et surveillance syndromique.
2. Surveillance des infections associées aux procédures : pneumonies sous ventilateur, bactériémies sur cathéter en hémodialyse, infections urinaires sur cathéter, infections de sites opératoires, etc.
3. Suivi régional des isolements et transferts en cours d'hospitalisation.
4. Gestion et aide à la gestion des éclosions en soins de courte et longue durée.
5. Alertes de porteurs BMR et continuité du suivi entre installations.
6. Interopérabilité avec systèmes cliniques, ADT, laboratoire, imagerie, ESV2 et SI-SPIN.
7. Rapports temps réel : courbes épidémiologiques, lignes du temps, taux par secteur et exports Microsoft.
8. Administration, habilitations, audit, formation, soutien et maintenance.

## 5. Acteurs et responsabilités
| Acteur | Responsabilités mentionnées ou déduites |
|---|---|
| Conseillère PCI | Création, modification, validation des données de surveillance; suivi des cas, isolements et éclosions. |
| Gestionnaire PCI | Supervision de l'activité et accès création/modification/validation. |
| Pilote applicatif | Paramétrage et pilotage; processus d'accès, soutien, documentation, sécurité; formation nouveaux employés; soutien de première ligne. |
| Super-utilisateur | Promotion de l'utilisation et soutien aux utilisateurs. |
| Chargé de projet clinique | Pilotage global côté clinique et approbation des livrables. |
| Chargé de projet TI | Coordination des travaux TI. |
| DTBI / administrateur poste | Collaboration technique, accès, mises à jour poste si nécessaire. |
| Microbiologiste | Utilisateur mentionné dans le Devis; droits détaillés à préciser. |
| Fournisseur | Implantation, interfaces à sa charge, formation, support, maintenance et gestion de projet. |

## 6. Parcours métier cible (vue synthétique)
1. Un événement clinique ou un résultat de laboratoire est reçu ou saisi.
2. La solution rapproche le patient, son séjour, son installation et les résultats.
3. Les règles de surveillance applicables sont évaluées.
4. Un cas potentiel est présenté à la conseillère PCI pour validation.
5. La conseillère documente classification, statut, précautions et suivi.
6. Le moteur identifie les alertes et les liens potentiels avec d'autres cas/lieux.
7. L'équipe PCI déclenche les actions appropriées : isolement, suivi, enquête, gestion d'éclosion ou transfert d'information.
8. Les tableaux de bord et rapports sont actualisés; les données provinciales sont transmises selon le mécanisme approuvé.

## 7. Indicateurs métier proposés [À VALIDER]
- Délai entre réception d'un résultat et apparition d'un cas potentiel.
- Délai entre détection et validation PCI.
- Nombre de cas par pathogène, installation, unité et période.
- Taux d'infection selon dénominateurs officiels.
- Nombre d'alertes, alertes confirmées et faux positifs.
- Délai de prise en charge des incidents et des demandes.
- Taux de complétude des données et nombre de ressaisies évitées.

## 8. Identité du patient et identifiants

La surveillance régionale exige de reconnaître le même patient d'une installation à l'autre (EF-006, EF-020). La fiche patient
porte le nom, le prénom, la date de naissance et l'état d'identité ; les autres renseignements sont des **champs configurables**
par le tenant. Les identifiants (numéro de dossier par installation, NAM, NAS, identifiant source) sont des **types
d'identifiant administrés par le tenant**, chiffrés, masqués et dont le démasquage est journalisé (EF-023 à EF-027). Le NAS
n'est pas demandé par l'appel d'offres : il reste inactif tant que sa nécessité n'est pas confirmée (Q-12). Détail :
[validation §6](03_validation_appel_offres.md#6-ajustement--informations-du-patient--nas-et-autres-identifiants).

## 9. Hypothèses et limites
- [À VALIDER] Les définitions provinciales et règles de surveillance seront fournies par le client ou une autorité désignée.
- [À VALIDER] Le système proposé est SaaS/infonuagique ; l'hébergeur, la région et les contrôles doivent être autorisés par l'organisme (ENF-026) et compatibles avec l'interdiction de sous-contrat (Q-14).
- [À VALIDER] Les rôles métier détaillés, les droits par installation et les délégations ne sont pas complètement spécifiés.
- [À VALIDER] La disponibilité réelle, les objectifs RTO/RPO et les volumes ne sont pas quantifiés dans les extraits fournis.

## Multi-tenant et paramétrage

Les règles transverses (isolation par tenant, aucune référence fonctionnelle figée, administration par tenant, critères d'acceptation MT-CA-1 à MT-CA-8) sont définies **une seule fois** dans [`07_architecture_multitenant_parametrage.md`](../03_architecture/07_architecture_multitenant_parametrage.md). Ce document s'y conforme et ne les répète pas.
