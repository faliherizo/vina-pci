# Analyse détaillée des écrans de création, modification et manipulation des données

## 1. Objet et statut

Ce document complète les maquettes de consultation par des écrans opérationnels permettant aux utilisateurs autorisés de créer, modifier, vérifier, valider, transmettre et exporter les données de la plateforme PCI.

**Distinction de provenance :**
- **[SOURCE]** : capacité explicitement mentionnée dans le devis ou les exigences déjà extraites (surveillance, cas, procédures, isolements, transferts, éclosions, suivi des porteurs, échanges, rapports, exports, création/modification/validation par rôles PCI).
- **[CONCEPTION]** : champs, formulaires, validations, états, écrans et workflows proposés pour rendre ces capacités réalisables. Ils doivent être confirmés par les ateliers métier PCI, microbiologie, établissements, sécurité et protection des renseignements personnels.
- **[À CONFIRMER]** : détail non déterminé par les documents d'appel d'offres fournis, notamment les critères cliniques détaillés, dictionnaires de valeurs, règles de calcul, délais, champs obligatoires et niveaux d'approbation.

Les identifiants patients, événements, installations, unités, connecteurs et valeurs montrés dans les maquettes sont fictifs. Les maquettes ne contiennent aucun `tenant_id` réel. Le contexte tenant est résolu et autorisé côté serveur.

## 2. Principes de conception des formulaires

1. Un même moteur de formulaire sert tous les tenants. Le formulaire, les champs, les listes, les validations et les transitions sont chargés depuis une configuration publiée du tenant.
2. Les champs peuvent être configurés : code stable, libellé, aide, type, ordre, visibilité par rôle, obligatoire/conditionnel, valeur autorisée, validation, source de données, règles de dépendance et date d'effet.
3. Aucune valeur métier variable ne doit être codée en dur : pathogènes, types de surveillance, installations, unités, statuts, seuils, catégories, motifs, règles et destinataires.
4. Les champs importés depuis un système source sont identifiés comme tels; leur provenance et leur identifiant source sont conservés. Une correction locale ne doit pas écraser silencieusement la donnée source.
5. Toute création ou modification est contrôlée côté serveur selon tenant, rôle, permission, périmètre organisationnel et état du workflow.
6. Les champs sensibles sont masqués ou pseudonymisés selon les habilitations; l'affichage d'une donnée patient est lui-même audité.
7. Une donnée candidate n'est jamais assimilée automatiquement à un cas confirmé.
8. Les opérations de validation, fusion, exclusion, clôture, rejeu ou export demandent une confirmation contextualisée et un motif lorsque requis.
9. Toute modification conserve l'avant/après, l'auteur, l'horodatage, la source, le motif et la version de configuration applicable.
10. Les règles cliniques sont déclaratives, versionnées, testées et approuvées; aucun code arbitraire n'est exécuté depuis l'admin.

## 3. Profils d'utilisateurs et données manipulables

Les profils ci-dessous sont une proposition de conception basée sur les rôles cités ou déduits du devis. Les permissions finales sont à confirmer avec Santé Québec Outaouais.

| Profil | Consultation | Création / modification | Validation / administration |
|---|---|---|---|
| Conseillère PCI | Cas, patients autorisés, résultats, isolements, transferts, éclosions, rapports | Brouillon de cas, événement PCI, mesure, lien cas-éclosion, commentaire, suivi | Confirmer/exclure selon délégation, valider mesures et données assignées |
| Gestionnaire PCI | Vues régionales et dossiers de son périmètre | Affectations, commentaires, suivis, demandes de correction | Approbation des règles cliniques, clôture/validation selon délégation, rapports |
| Microbiologiste / laboratoire | Résultats et correspondances autorisés | Annotation ou demande de clarification si le processus le permet | Validation microbiologique selon rôle; ne remplace pas la validation PCI |
| Gestionnaire de données / intégration | Flux, messages, erreurs, mappings | Corriger mapping, classer exception, rejouer un message | Résoudre/rejeter une exception selon habilitation |
| Administrateur fonctionnel du tenant | Configuration du tenant | Référentiels, formulaires, workflows, menus, rapports, notifications | Soumettre et publier selon séparation des tâches |
| Administrateur des accès du tenant | Comptes et affectations de son tenant | Invitations/affectations, rôles, périmètres, délégations | Activer/révoquer accès selon politique |
| Administrateur plateforme | Métadonnées de tenant et cycle de vie | Provisionner/suspendre/configurer le tenant technique | Opérations plateforme; aucun accès clinique implicite |
| Support technique autorisé | Métadonnées techniques minimales | Diagnostic sous accès JIT approuvé | Aucune validation clinique; accès temporaire justifié et audité |

### Matrice de contrôle obligatoire

Chaque action doit être autorisée par combinaison :
`tenant actif + appartenance utilisateur + permission + portée installation/unité + état métier + éventuelle approbation`.

La présence d'un bouton dans l'interface ne constitue jamais une autorisation. L'API revalide les droits. Les exports, recherches, pièces jointes, notifications et traitements asynchrones appliquent la même règle.

## 4. Inventaire des écrans de saisie et manipulation

Les écrans UI-01 à UI-16 restent les vues de consultation, de pilotage et d'administration générale. Les écrans UI-17 à UI-30 ajoutent les formulaires détaillés de création et d'édition.

| Écran | Opération | Usagers principaux | Données saisies / manipulées | Source / validation |
|---|---|---|---|---|
| UI-17 Cas PCI | Créer, modifier, confirmer, exclure | Conseillère PCI, gestionnaire | Patient, séjour, installation, unité, surveillance, pathogène, dates, critères, classification, statut, assignation, justification, pièces liées | EF-001, EF-002, EF-014; critères détaillés à confirmer |
| UI-18 Événement patient | Ajouter / corriger un événement au parcours | Conseillère PCI autorisée | Identifiants source, rapprochement, séjour, catégorie, date, unité, résultat, mesure, provenance, lien vers cas | EF-006, EF-018, EF-020; détail de l'événement à confirmer |
| UI-19 Isolement | Créer, modifier, lever, annuler | Conseillère PCI, personnel habilité | Patient, séjour, emplacement, motif, précaution, début/fin, statut, consignes, responsable, motif de levée | EF-004, EF-006; nomenclatures à confirmer |
| UI-20 Transfert | Créer / mettre à jour un mouvement | Conseillère PCI, personnel habilité | Départ/arrivée, unité, chambre/lit si disponible, dates prévues/réelles, alertes à transmettre, destinataire, accusé de réception | EF-004, EF-006; champs ADT à confirmer |
| UI-21 Infection procédure | Créer / examiner / classer | Conseillère PCI | Patient, séjour, procédure/dispositif, dates, infection, laboratoire, définition/version, critères, dénominateur, décision | EF-003, EF-016; définition clinique à confirmer |
| UI-22 Éclosion | Créer / associer cas / suivre / clôturer | Conseillère PCI, gestionnaire | Nom, catégorie, agent/syndrome, sites, dates, statut, responsable, cas liés, justification, mesures, communications, clôture | EF-005, EF-021; seuils et critères à confirmer |
| UI-23 Exception de données | Corriger / rejeter / rejouer | Gestionnaire données/intégration, PCI selon cas | Source, message, tenant routé, identifiants, payload résumé, erreur, correspondances, décision, motif, assignation, rejeu | EF-011 à EF-013; règles de traitement à confirmer |
| UI-24 Résultat microbiologique | Consulter / annoter / rapprocher | Microbiologiste, conseillère PCI | Patient, spécimen, laboratoire, dates, organisme, codes, résultat, statut, référentiel, lien surveillance, décision de revue | EF-002, EF-006, EF-010 à EF-012; détail antibiogramme selon flux disponible |
| UI-25 Règle de surveillance | Configurer / simuler / publier | Admin fonctionnel, approbateur PCI | Domaine, critères déclaratifs, fenêtres, seuils, dénominateurs, sources, portée, versions, tests, approbation | EF-016, EF-019; règles cliniques à faire approuver |
| UI-26 Structure organisationnelle | Créer / modifier / désactiver | Admin tenant | Installation, type, codes, adresse, dates d'activité, secteurs, unités, chambres/lits si nécessaires, mappings sources | Structure du tenant; référentiels et nomenclatures à confirmer |
| UI-27 Utilisateur et accès | Inviter / affecter / modifier / révoquer | Admin accès tenant | Identité fédérée, statut, affectations tenant, équipe, rôles, permissions, portée, délégation, MFA, justification | EF-014, EF-017, exigences sécurité |
| UI-28 Formulaire et workflow | Construire / versionner / publier | Admin fonctionnel | Formulaires, sections, champs, types, libellés, obligatoire, listes, validations, dépendances, rôles, transitions, versions | Conception multi-tenant |
| UI-29 Connecteur et mapping | Configurer / tester / activer | Admin intégration | Système, flux, installation, protocole, endpoint, secret référencé, cadence, mapping, transformation, idempotence, test | EF-010 à EF-013; spécifications ESV2 à confirmer |
| UI-30 Extraction | Préparer / approuver / générer | Conseillère PCI, gestionnaire | Modèle, période, périmètre, cohortes, filtres, champs, masquage, format, finalité, destinataire, planification | EF-008, EF-009, EF-017; politique d'export à confirmer |

## 5. Données manipulées par domaine

### 5.1 Cas et surveillance
- Identifiants : identifiant patient régional, identifiants source, identifiant séjour, identifiant cas.
- Contexte : tenant résolu, installation, secteur, unité, séjour, dates de présence.
- Surveillance : domaine, type, pathogène/syndrome, version de définition, critères évalués, fenêtre temporelle.
- Résultat : candidat, à valider, confirmé, exclu, doublon potentiel (statuts configurables).
- Gouvernance : assignation, décision, motif, validateur, date/heure, pièces/références, historique.
- **À confirmer** : champs cliniques précis et critères de confirmation de chaque surveillance.

### 5.2 Patient et parcours
- Identifiants et rapprochements multi-sources; événements horodatés; séjours et mouvements; résultats reliés; mesures PCI; liens vers cas et éclosions.
- La fiche n'est pas un dossier clinique généraliste : seuls les éléments nécessaires aux objectifs PCI et autorisés sont exposés.
- **À confirmer** : règles de fusion patient, niveau de confiance et données démographiques autorisées.

### 5.3 Isolements et transferts
- Mesure de précaution, motif, emplacement, début/fin, état, consignes, responsable et levée.
- Mouvement de départ/arrivée, horodatage prévu/réel, transmission de l'alerte et accusé de réception.
- **À confirmer** : nomenclature des précautions, responsabilités opérationnelles et événements ADT disponibles.

### 5.4 Procédures et dénominateurs
- Type de procédure/dispositif, période d'exposition, dates de pose/retrait ou d'intervention, événement infectieux, définition/version, critères et dénominateur.
- **À confirmer** : calculs, dénominateurs, unités d'exposition, exclusions et définitions officielles applicables.

### 5.5 Éclosions
- Dossier, catégorie, agent/syndrome, établissements/unités, période, cas associés, lien épidémiologique, mesures, communications, responsable, statut et clôture.
- Les associations automatiques sont des suggestions à examiner; la décision de rattacher un cas est tracée.
- **À confirmer** : seuils d'ouverture, critères de regroupement et d'arrêt.

### 5.6 Intégrations et exceptions
- Message source, connecteur, identifiant source, horodatages, statut de routage tenant, validation de schéma, mapping, résultat de rapprochement, erreur, action de résolution et identifiant de rejeu.
- Les payloads complets sensibles ne sont affichés qu'aux rôles nécessaires; l'écran privilégie un résumé masqué.
- **À confirmer** : contrat technique des interfaces et dictionnaire de données de chaque système.

### 5.7 Configuration tenant
- Paramètres de tenant, structure, catalogues, règles, formulaires, workflow, accès, connecteurs, notifications, rapports, rétention et audit.
- Chaque valeur comporte : clé, valeur typée, portée, provenance/héritage, version, état, date d'effet, auteur, approbateur et motif.
- Les secrets restent dans un coffre externe; l'interface ne permet que de sélectionner une référence de secret.

## 6. Contrat générique d'un champ configurable

| Propriété | Description |
|---|---|
| `field_key` | Identifiant technique stable dans le tenant, non lié à un libellé |
| `label` / `help_text` | Libellé et aide multilingues |
| `data_type` | Texte, nombre, date, date-heure, booléen, choix simple/multiple, référence, fichier, groupe répétable |
| `value_source` | Saisie, référentiel tenant, système source, calcul dérivé |
| `required_rule` | Obligatoire, conditionnel ou facultatif |
| `visibility_rule` | Affichage selon rôle, statut, type de dossier ou portée |
| `validation_rule` | Format, intervalle, unicité, cohérence temporelle ou règle déclarative |
| `options_ref` | Référence à une liste de valeurs administrable et versionnée |
| `source_mapping` | Correspondance avec un champ externe, si applicable |
| `effective_from/to` | Période de validité |
| `version` | Version immuable de la définition |
| `audit_policy` | Sensibilité, masquage, journalisation et conservation |

## 7. Cycle de vie commun des données

`Brouillon → Soumis → En validation → Validé / Rejeté / À corriger → Archivé`

Ce cycle est un modèle proposé. Chaque objet métier peut utiliser un workflow tenant-specific avec transitions permises, rôles autorisés, champs requis, motif et délais. Un statut terminal ne peut être modifié que par une transition explicitement configurée.

### Actions transverses
- Créer : attribuer identifiant non prédictible, tenant côté serveur, provenance et version de formulaire.
- Modifier : vérifier version concurrente, droits et état; afficher diff avant sauvegarde si changement sensible.
- Valider : exiger permission, périmètre, justification si paramétrée, puis enregistrer approbateur.
- Fusionner / rattacher : afficher les objets concernés, expliquer les impacts et conserver la filiation.
- Supprimer : privilégier désactivation/annulation logique; suppression physique selon politique légale et rétention.
- Exporter : appliquer filtre, masquage, contrôle d'accès, motif, approbation et journal.
- Importer / rejouer : idempotence, provenance, détection doublon, quarantaine en cas d'ambiguïté.

## 8. Contrôles et validations d'interface

| Domaine | Contrôle de conception |
|---|---|
| Identité patient | Recherche autorisée; rapprochement ambigu en revue manuelle; aucune fusion silencieuse |
| Dates | Cohérence début/fin; dates futures contrôlées; fuseau tenant explicite |
| Installation/unité | Unité appartenant à l'installation; période d'activité valide |
| Pathogène / surveillance | Valeur issue du référentiel actif et versionné du tenant |
| Critères | Afficher définition/version; critères évalués et non évalués traçables |
| Transfert | Départ différent de destination; séquence et accusé réception suivis |
| Isolement | Début/fin et transition d'état cohérents; motif de levée |
| Éclosion | Cas liés accessibles; justification de rattachement; approbation de clôture |
| Intégration | Contrôle de tenant, schéma, mapping, doublon, idempotence et rejeu |
| Configuration | Simulation, approbation, publication, date d'effet et rollback |
| Accès | Autorisation côté API, portée et contrôle inter-tenant |
| Export | Prévisualisation des champs et volumes; masquage et finalité documentés |

## 9. Comportements UX à prévoir pour chaque écran

- États : chargement, vide, erreur, accès refusé, lecture seule, brouillon non sauvegardé, conflit de version, validation en cours.
- Aide : provenance du champ, définition, unité, format, caractère obligatoire, source et date d'effet.
- Actions : enregistrer brouillon, soumettre, valider, rejeter, demander correction, annuler, historique.
- Les actions non autorisées sont masquées ou désactivées avec explication; l'API reste la source d'autorité.
- Les formulaires longs utilisent sections repliables, sauvegarde de brouillon et indicateur de progression.
- Les écrans de données patient sont conçus pour minimiser l'exposition et limiter la copie/export.

## 10. Points à confirmer avec le client

1. Dictionnaires officiels des surveillances, pathogènes, syndromes, précautions, statuts et motifs.
2. Définitions de cas et critères cliniques applicables pour chaque surveillance.
3. Champs disponibles et qualité des flux eClinibase, ERDV, Clinibase CI, Clinibase MDAA, SICHELD, SIL-P, Radimage et ESV2.
4. Identifiant maître patient, règles de rapprochement et gestion des doublons inter-établissements.
5. Données nominatives autorisées dans chaque profil et règles d'accès en contexte d'urgence.
6. Rôles qui peuvent confirmer, exclure, corriger, fusionner, clôturer et exporter.
7. Données de dénominateur et modalités de calcul pour chaque infection associée aux procédures.
8. Workflow d'ouverture, de suivi et de clôture des éclosions.
9. Politique de conservation, d'archivage, de suppression et de rétention des pièces jointes.
10. Grilles officielles de conformité A/B et exigences complémentaires non incluses dans les trois documents analysés.

## 11. Références des maquettes détaillées

- UI-17 à UI-24 : écrans opérationnels PCI et données cliniques.
- UI-25 à UI-29 : écrans de paramétrage administrateur par tenant.
- UI-30 : extraction et contrôle de diffusion.
- Fichiers SVG éditables dans `svg/`; aperçus PNG dans `png/`.
