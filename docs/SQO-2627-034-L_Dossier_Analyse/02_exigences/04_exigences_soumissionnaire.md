# Exigences relatives au soumissionnaire

> Synthèse des obligations visibles dans la Régie et le Devis. Ce document n'est pas un avis juridique; les formulaires officiels et addendas prévalent.

## 1. Admissibilité et règles de participation
- Respecter les conditions d'admissibilité de la Régie (section 1.10) et les motifs de rejet (1.11–1.12).
- Déposer une soumission en français et respecter les formulaires et règles de signature.
- Déposer avant le **22 décembre 2026 à 10 h** (date initiale : 7 décembre ; reportée par l'[addenda 02](../reponses/ADDENDA_02_REPONSES_AUX_QUESTIONS_SQO-2627-034-L.md)).
- Soumission électronique selon les modalités de l'appel d'offres.
- Fournir la grille des exigences de conformité complétée; toute case non répondue est considérée non conforme selon le Devis.
- Fournir les preuves et informations additionnelles requises pour chaque exigence.
- Répondre aux addendas et confirmer leur prise en compte.
- Fournir les déclarations et attestations prévues par la Régie (intégrité, lobbyisme, langue française, Revenu Québec ou déclaration d'absence d'établissement selon le cas).
- Le soumissionnaire doit joindre l'engagement du soumissionnaire et accepter les conditions du dossier.

## 2. Structure contractuelle
- L'organisme souhaite traiter avec un seul fournisseur.
- Aucun consortium non juridiquement organisé n'est autorisé.
- Aucun sous-contrat n'est autorisé selon la clause 1.06.24 de la Régie. Faire confirmer au client la portée pratique de cette clause vis-à-vis des services d'hébergement, licences tierces et fournisseurs de plateformes.

## 3. Contenu technique attendu
- Démontrer que les exigences obligatoires A et B de la grille de conformité sont fonctionnelles selon les échéances.
- Fournir les schémas d'architecture et de configuration matérielle de tous les environnements.
- Décrire les interfaces et responsabilités financières associées.
- Décrire licences nommées/concurrentes, quantités et prix de paliers additionnels.
- Fournir un plan de projet et les ressources associées.
- Fournir les documents nécessaires à l'installation dès le dépôt de la soumission.
- Inclure les coûts d'installation fonctionnelle, configuration, mise en marche et tests finaux.
- Prévoir une période de test de 30 jours avant acceptation provisoire selon le Devis.
- Prévoir production et test.
- Prévoir la migration des données historiques indiquées et en démontrer la faisabilité.

## 4. Ressources et implantation
- Inclure un gestionnaire de projet expérimenté côté fournisseur.
- Prévoir accompagnement sur place minimal : 10 jours pour l'ensemble des hôpitaux et 7 jours pour l'ensemble des milieux de vie, 8h–16h30 en semaine, et soutien téléphonique/courriel après cette période.
- Déployer selon deux phases, avec période maximale de 3 mois entre phases; première phase visée pour l'hiver 2027. La séquence peut être réévaluée.
- Former au moins 2 pilotes pendant au moins 2 jours.
- Proposer un plan de formation en français pour environ 20 utilisateurs, avec matériel didactique adapté et approbation du client.
- Formation technique optionnelle pour 2 membres des opérations si demandée.

## 5. Support et maintenance
- Contrat de service complet : 3 ans fermes + 2 années optionnelles.
- Inclure main-d'œuvre, déplacements, support téléphonique, mises à jour, rehaussements, entretiens particuliers et préventifs serveur/base de données.
- Couverture 8h–16h30 du lundi au vendredi; 8h–16h les fins de semaine et jours fériés.
- Service en français; pas de limite au nombre d'appels.
- Respecter les SLA P1 à P4.
- Maintenir modules, bases de connaissance et thésaurus nécessaires au moins 10 ans.
- Proposer taux horaires de services professionnels et techniques pour évolutions réglementaires.

## 6. Évaluation et adjudication
- Les soumissions conformes peuvent être invitées à une démonstration : PCI 45 min + 20 min de questions; technique 30 min + 15 min de questions.
- La Régie prévoit un comité de sélection et des critères/grille d'évaluation en annexe 1.13.03.
- Le Devis indique une adjudication au prix ajusté le plus bas, conditionnelle à la réussite de tests et validations.
- Les critères et pondérations exacts doivent être repris des annexes/formulaires officiels complets avant de finaliser la réponse.

## 7. Prix et licences
- Tous les coûts à la charge du soumissionnaire doivent être inclus au bordereau.
- Détailler les licences nécessaires, leur nature et les prix par paliers additionnels.
- Distinguer coûts initiaux, récurrents, interfaces, implantation, migration, formation, soutien et options.
- Le Devis répartit les paiements : adjudication/bon de commande 15 %, phase 1 hôpitaux 30 %, phase 2 milieux de vie 30 %, acceptation finale 25 %.

## 8. Points d'attention contractuels
- **Confirmé** (Contrat 15.01–15.02) : 3 ans à compter de l'entrée en vigueur + 2 options de renouvellement d'un an chacune, avis 30 jours avant l'échéance ; transition de 6 mois au plus (Contrat 2.04).
- Formulaire de soumission analysé ([extraits](../00_sources/05_formulaire_soumission_extraits.md)) : la grille de conformité, les critères d'évaluation et le bordereau de prix détaillé sont des fichiers séparés **non reçus** (Q-01 à Q-03).
- Obligations de sécurité et de protection des renseignements du Contrat (10.15) : voir ENF-021 à ENF-030 et la [validation de l'appel d'offres](../01_analyse/03_validation_appel_offres.md) §3.
- Interdiction de sous-contrat (Régie 1.06.24, Contrat 10.04.01) : portée vis-à-vis de l'hébergeur à faire préciser (Q-14).

## Multi-tenant et paramétrage

Les règles transverses (isolation par tenant, aucune référence fonctionnelle figée, administration par tenant, critères d'acceptation MT-CA-1 à MT-CA-8) sont définies **une seule fois** dans [`07_architecture_multitenant_parametrage.md`](../03_architecture/07_architecture_multitenant_parametrage.md). Ce document s'y conforme et ne les répète pas.
