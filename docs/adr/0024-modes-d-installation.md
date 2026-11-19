# ADR 0024 — Deux modes d'installation : plateforme SaaS au Québec, ou installation dédiée dans l'infrastructure de l'organisme

- **Statut :** Accepté · **Date :** 2026-11-19

## Contexte
L'addenda 01 indique à la fois que la solution peut être hébergée **dans l'infrastructure interne** de Santé Québec Outaouais (A-1) et
qu'un modèle **SaaS** infonuagique est **privilégié**, avec des données au Canada et de préférence au Québec (A-16). La plateforme est
conçue multi-tenant (ADR 0004) et livrée en conteneurs (ADR 0010).

## Options
1. SaaS seulement : écarte l'hébergement interne qu'autorise A-1.
2. Base de code distincte pour l'installation interne : double maintenance, écarts de sécurité.
3. **Un seul logiciel, deux modes d'exploitation** : plateforme SaaS multi-tenant hébergée au Québec, ou installation dédiée chez
   l'organisme avec **un tenant** (plus le tenant de formation), mêmes images, mêmes règles (RLS forcée, portée plateforme réservée à
   l'éditeur ou à l'exploitant désigné).

## Décision proposée
Option 3. Le mode est une donnée d'exploitation (variables d'environnement, profils), jamais une condition dans le code métier. En
installation dédiée : console de la plateforme réservée à l'exploitant désigné par l'organisme, préfacturation (MT-10 c) inactive
(module désactivé), canal SI-SPIN et connecteurs configurés par l'équipe d'intégration de l'organisme (A-3).

## Conséquences
- (+) Répond à A-1 et A-16 sans fourche du code ; le tenant de formation (A-9) existe dans les deux modes.
- (−) L'exploitation de l'installation interne (sauvegardes, correctifs, supervision) doit être répartie par contrat (Q-49).
- (−) Les tests de performance doivent couvrir les deux dimensionnements (Q-56).

## Révision du 19 novembre 2026 (grille de conformité)
La grille rend **obligatoires** l'hébergement de la solution et de la base sur les **serveurs de l'organisme** (B.5.1, B.6.1), des
serveurs virtualisables (B.5.2), les sauvegardes NetWorker (B.13.9) et le balayage Tenable (B.10.3). L'**installation dédiée** devient
le mode de l'offre ; le mode SaaS reste une capacité de l'éditeur, non proposée pour cet appel d'offres. Q-49 demande confirmation.
