# Périmètre, acteurs et processus

## Inclus
- Gestion des patients/usagers (identifiants typés et configurables, champs complémentaires configurables), épisodes/séjours, installations et unités.
- Import et rapprochement des données provenant des systèmes sources.
- Cas de surveillance, critères, validation clinique et statut.
- Isolements, transferts, portage BMR et historique régional.
- Détection et suivi d'éclosions.
- Alertes, notifications, tableaux de bord et rapports.
- Transmission/échange de données avec les systèmes externes retenus.
- Administration, audit, environnements de test et production.

## Hors périmètre explicite ou non établi
- Remplacement des systèmes ADT, laboratoire, imagerie ou dossier clinique.
- Prescription, diagnostic médical ou décision clinique automatisée.
- Gestion des soins au chevet.
- Application mobile native dédiée (le Devis demande accès web et mentionne téléphones/tablettes dans l'environnement client, mais ne prescrit pas explicitement une application native).
- Envoi SI-SPIN selon un protocole technique précis : l'objectif d'interopérabilité est explicite, le contrat d'interface reste à définir.

## Processus métier candidats
1. Importer/actualiser un patient et ses mouvements ; rapprocher et fusionner les identités.
2. Recevoir et traiter un résultat microbiologique.
3. Détecter un cas candidat.
4. Qualifier/valider un cas de surveillance.
5. Gérer une alerte de porteur BMR.
6. Gérer un isolement et les transferts.
7. Détecter et piloter une éclosion.
8. Calculer et publier les indicateurs.
9. Exporter/transmettre les données requises.
10. Administrer les accès, les référentiels et les types d'identifiant ; auditer les opérations et les consultations sensibles.
11. Traiter un incident de service.

## Matrice RACI initiale [PROPOSITION]
| Activité | Conseillère PCI | Gestionnaire PCI | Pilote | TI/DTBI | Fournisseur |
|---|---|---|---|---|---|
| Valider un cas | R | A | C | I | I |
| Définir règles PCI | R | A | C | I | C |
| Administrer rôles | C | A | R | C | C |
| Gérer interfaces | C | I | C | A/R | R |
| Accepter livrable | C | A | C | C | R |
| Support applicatif L1 | R | I | A | C | C |
| Support contractuel | I | I | C | C | A/R |

R = réalise; A = imputable; C = consulté; I = informé. À confirmer avec le client.

## Multi-tenant et paramétrage

Les règles transverses (isolation par tenant, aucune référence fonctionnelle figée, administration par tenant, critères d'acceptation MT-CA-1 à MT-CA-8) sont définies **une seule fois** dans [`07_architecture_multitenant_parametrage.md`](../03_architecture/07_architecture_multitenant_parametrage.md). Ce document s'y conforme et ne les répète pas.
