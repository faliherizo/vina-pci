# Matrice des opérations par rôle et objet de données

> Matrice de conception à valider. Les droits effectifs doivent être administrés par tenant et évalués côté serveur.

| Objet | Conseillère PCI | Gestionnaire PCI | Microbiologiste | Gestionnaire intégration | Admin fonctionnel tenant | Admin accès tenant | Admin plateforme |
|---|---|---|---|---|---|---|---|
| Cas PCI | Créer/modifier/valider selon délégation | Consulter/approuver selon délégation | Lecture ciblée | Lecture technique limitée | Configure formulaire/règles | Aucun | Aucun |
| Patient/parcours | Lire selon portée; ajouter événements PCI | Lire selon portée | Lire résultats liés | Rapprochement technique limité | Aucun | Aucun | Aucun |
| Identifiant patient | Voir masqué ; ajouter ; démasquer **avec motif** si permission | Voir masqué ; démasquer avec motif | Voir masqué | Aucun | Aucun | Aucun | Aucun |
| Types d'identifiant | Consulter | Consulter | Aucun | Mapper codes source | Créer/paramétrer/activer (sensibilité élevée : justification obligatoire) | Aucun | Aucun |
| Isolement | Créer/modifier/lever selon droits | Consulter/superviser | Lecture si nécessaire | Lecture flux | Configure listes/workflow | Aucun | Aucun |
| Transfert | Créer/corriger selon source et droits | Superviser | Lecture si nécessaire | Traiter flux ADT | Configure mapping/workflow | Aucun | Aucun |
| Infection procédure | Créer/revoir/classer | Superviser/valider | Lecture ciblée | Lecture flux | Configure définition/champs | Aucun | Aucun |
| Éclosion | Créer/associer/suivre | Approuver/clôturer selon délégation | Consultation ciblée | Aucun | Configure workflow | Aucun | Aucun |
| Résultat labo | Consulter/interpréter PCI | Consulter | Annoter/valider labo selon rôle | Corriger flux/mapping | Configure nomenclature | Aucun | Aucun |
| Exception intégration | Consulter exception métier | Superviser | Aucun ou lecture ciblée | Corriger/rejouer/rejeter | Configure règles de mapping | Aucun | Aucun |
| Référentiels | Consulter | Consulter/approuver selon délégation | Consulter | Mapper codes | Créer/versionner/publier | Aucun | Référentiels techniques globaux seulement |
| Utilisateurs/accès | Aucun | Consulter affectations selon besoin | Aucun | Aucun | Aucun | Inviter/affecter/révoquer | Provisionner comptes plateforme uniquement |
| Connecteurs | Aucun | Consulter statut | Aucun | Configurer/tester | Approuver paramètres métier | Aucun | Gestion technique de plateforme |
| Rapports/exports | Préparer/générer selon droits | Préparer/approuver selon politique | Export limité | Rapport qualité flux | Configurer modèles | Aucun | Métriques plateforme agrégées |
| Tenant | Aucun | Aucun | Aucun | Aucun | Paramètres métier tenant | Paramètres d'accès tenant | Provisionner/suspendre/clôturer |
| Audit | Historique des dossiers autorisés | Audit du périmètre | Audit ciblé | Audit flux | Audit config tenant | Audit accès tenant | Audit opérations plateforme |

## Règles d'application

- `Créer`, `modifier`, `valider`, `publier`, `exporter`, `fusionner`, `rejouer`, `révoquer` sont des permissions distinctes.
- Les portées `tenant`, `installation`, `secteur`, `unité`, `dossier assigné` sont configurables; aucune portée implicite ne doit élargir les accès.
- Les rôles sont des modèles. Les permissions effectives résultent de l'attribution et des portées du tenant.
- Une séparation des tâches peut imposer qu'un auteur ne puisse pas approuver sa propre configuration ou règle clinique.
- Les permissions de support/plateforme ne donnent jamais un accès clinique implicite.
- Les opérations sensibles demandent une justification, une approbation ou une authentification renforcée selon politique.
- Les **permissions** sont des capacités définies par le logiciel (ex. `patient.lire`, `patient.creer`, `patient.identifiant.demasquer`, `referentiel.administrer`) ; les **rôles** de ce tableau sont des **modèles d'amorçage** que chaque tenant modifie ([ADR 0007](../../adr/0007-permissions-codees-roles-configurables.md)).
