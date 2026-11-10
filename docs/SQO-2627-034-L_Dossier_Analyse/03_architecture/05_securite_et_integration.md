# Architecture de sécurité et d'intégration

## Sécurité — contrôles proposés
- Authentification institutionnelle (AD/LDAP ou fédération approuvée).
- RBAC pour les rôles et ABAC pour installation/unité/périmètre patient.
- MFA selon politique institutionnelle et profil de risque [À VALIDER].
- TLS pour tous les flux; chiffrement au repos pour bases, sauvegardes et journaux sensibles.
- Secrets et certificats dans un coffre sécurisé.
- Journal d'audit inviolable/à accès restreint pour consultations, exports, modifications, validations, changements de règles et accès administratifs.
- Segregation des environnements et données de test synthétiques ou désidentifiées.
- Revue périodique des accès et révocation rapide.
- Analyse de vulnérabilités, correctifs, tests d'intrusion et processus de divulgation.
- Sauvegarde, restauration testée, plan de continuité et reprise après sinistre.
- Minimisation des données exposées dans les notifications.

## Intégration — modèle canonique
Entités échangées : patient, séjour, admission, transfert, congé, unité, installation, rendez-vous, résultat de laboratoire, observation microbiologique, événement d'imagerie (si utile), cas PCI, statut porteur.

Chaque message doit porter :
- identifiant message unique;
- système et identifiant source;
- horodatage événement et réception;
- identifiant patient source et identifiant maître rapproché;
- type d'événement/version de schéma;
- contenu métier;
- statut de traitement, erreurs et compteur de rejeu.

## Politique de traitement
1. Réception authentifiée.
2. Validation schéma et sécurité.
3. Contrôle idempotence.
4. Normalisation et mapping.
5. Rapprochement patient/séjour.
6. Enregistrement avec provenance.
7. Publication vers services PCI.
8. Accusé technique et suivi de rejet.

## Protection des identifiants patient (ADR 0006)

| Mesure | Mise en œuvre |
|---|---|
| Chiffrement par champ | AES-256-GCM ; clé du tenant dérivée (HKDF) d'une clé maîtresse hors base (coffre) ; `locataire_id` + type en données associées (une valeur copiée vers un autre tenant ne se déchiffre pas). |
| Recherche sans déchiffrer | Empreinte HMAC-SHA-256 de la valeur **normalisée**, clé distincte de la clé de chiffrement. |
| Affichage | Masque calculé côté serveur (`•••••-890`) selon `caracteres_visibles` du type ; la valeur en clair ne quitte le serveur que par l'opération de démasquage. |
| Démasquage | Permission `patient.identifiant.demasquer` + motif (si le type l'exige) + écriture au journal de consultation **dans la même transaction** ; réponse `Cache-Control: no-store`. |
| Journalisation applicative | Jamais la valeur, ni l'empreinte, ni le motif ; seulement identifiants techniques et codes (Loi 25, normes §3.4). |
| Rotation | Clé versionnée ; ré-chiffrement par tâche planifiée par tenant ; empreintes recalculées. |

## Événements de sécurité (Contrat 10.15.04)

1. Détection : accès refusés répétés, démasquages anormaux (volume par utilisateur), accès de support, échecs de RLS.
2. Signalement immédiat à l'organisme avec les six rubriques contractuelles ; enquête ; rapport post-événement.
3. Preuve : journaux d'audit en ajout seul, horodatés, corrélés (`X-Request-Id`), conservés selon la rétention convenue.

## Multi-tenant et paramétrage

Les règles transverses (isolation par tenant, aucune référence fonctionnelle figée, administration par tenant, critères d'acceptation MT-CA-1 à MT-CA-8) sont définies **une seule fois** dans [`07_architecture_multitenant_parametrage.md`](07_architecture_multitenant_parametrage.md). Ce document s'y conforme et ne les répète pas.

## Isolation multi-tenant des intégrations et accès
Chaque connecteur est rattaché à un tenant et à un périmètre d'installations explicitement autorisé. Le routage source→tenant est administrable, contrôlé et audité; aucune correspondance client n'est inscrite en dur. Un message sans tenant valide, avec tenant incohérent ou hors périmètre est rejeté/quarantainé. Les secrets sont référencés dans un coffre sécurisé. Les recherches, exports, caches, files, pièces jointes, journaux et traitements différés appliquent la même frontière tenant.
