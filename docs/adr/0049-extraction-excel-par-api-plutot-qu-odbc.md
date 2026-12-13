# ADR 0049 — B.2.5 : extraction vers Excel et Power BI par un flux de l'API, plutôt que par un lien ODBC sur la base

- **Statut :** Accepté (5 décembre 2026), sous réserve de la réponse à Q-95 · **Stories :** [ST-43](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-43/01_story_et_analyse.md), réalisation [ST-45](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-45/01_story_et_analyse.md)
  (questionnaire), ST-45 (réalisation)
- **Tranche :** la décision D-2 de [decisions-en-attente.md](../decisions-en-attente.md)
- **S'appuie sur :** [ADR 0004](0004-multi-locataire-base-partagee-rls.md) (RLS), [ADR 0006](0006-identifiants-patient-configurables.md) et
  [ADR 0040](0040-nom-du-patient-chiffre.md) (chiffrement), [ADR 0007](0007-permissions-codees-roles-configurables.md) (permissions)


> **Révisé par l'[ADR 0064](0064-acces-odbc-schema-de-rapports-desidentifie.md)** (13 décembre 2026) : B.2.5 demeure applicable (addenda 05, E-118).
## Contexte
B.2.5 (souhaitable, évaluée au dépôt) demande de « configurer aisément un lien ODBC à partir d'un fichier Excel ou autres sur la base
de données, afin d'extraire des données directement à partir des tables ».

Plusieurs exigences **obligatoires** s'y opposent si on l'applique à la lettre :
- **B.10.10** et la réponse C-63 : le nom et le NAM sont chiffrés, et les administrateurs de base de données ne doivent ni les lire
  ni les déchiffrer. Une lecture des tables ne rend que des valeurs chiffrées, à moins de déchiffrer dans la base.
- **B.9.1** et **B.10.14** : toute lecture de données est identifiée et consignée. Une requête SQL échappe au journal des
  consultations.
- **B.8** et [ADR 0007](0007-permissions-codees-roles-configurables.md) : les permissions sont celles du rôle de la personne,
  résolues à chaque requête. Un compte de base porte des droits SQL.
- [ADR 0004](0004-multi-locataire-base-partagee-rls.md) : l'isolation des organisations repose sur le tenant de la session. Un client
  SQL qui le déclarerait lui-même romprait l'isolation.
- **B.10.11** : il faudrait ouvrir le port du SGBD aux postes de travail.

L'intention de B.2.5 reste légitime : extraire des données dans Excel sans programmer, et les rafraîchir.

## Options
1. **Lien ODBC direct sur les tables.** Écartée : contraire à B.10.10, B.9.1 et à l'isolation des tenants.
2. **Vues de rapport dé-identifiées et rôle ODBC par tenant**, dans la base de production. Écartée pour le dépôt :
   - politiques RLS dédiées sur chaque table exposée, comptes de base par organisation ;
   - port du SGBD ouvert aux postes ;
   - journalisation au niveau de la base seulement ;
   - coût élevé, réversibilité faible.
3. **Entrepôt de rapport dé-identifié** répliqué chaque nuit dans une base séparée, ouvert en ODBC en lecture seule. Retenue comme
   **option chiffrée après adjudication** (Q-96) : aucune donnée personnelle, aucun accès à la production, mais une infrastructure
   à exploiter.
4. **Flux d'extraction de l'API**, lisible par Excel (Power Query, « À partir du Web ») et Power BI. Retenue :
   - tables à plat, en CSV et JSON, paginées ;
   - accès par une **clé d'extraction personnelle** : limitée aux permissions de la personne et à son organisation, durée bornée,
     révocable, chaque lecture journalisée ;
   - données **dé-identifiées** par défaut.

## Décision
Option 4 pour l'offre, complétée par les exports Excel et CSV déjà livrés (B.2.4). Option 3 proposée en option chiffrée, si
l'organisme tient à l'ODBC (Q-96). La réponse B.2.5 de l'offre explique ce choix, en citant les exigences obligatoires ci-dessus.

- **Module `extraction`** (ST-45). Il ne lit que les ports publiés des autres modules (règle 5), par exemple les cas, expositions,
  portages, séjours et taux. Il n'accède à aucune table.
- **Clé d'extraction**, de format `pci_ext_<identifiant>.<secret>` :
  - seule l'**empreinte** du secret est conservée ;
  - la clé est rattachée à la personne, à son tenant et à une date d'expiration (au plus 90 jours) ;
  - le serveur la convertit en session de la personne, et les permissions de son rôle sont résolues **à chaque requête** (MT-07) ;
  - la révoquer prend effet immédiatement.
- **Dé-identification par défaut** : le flux expose l'identifiant interne opaque du patient, jamais son nom, son NAM ni son numéro
  de dossier. Aucun flux nominatif n'est offert avant une décision distincte (permission, motif et consignation, comme pour le
  démasquage).
- **Journal** : chaque lecture d'un flux est consignée (personne, clé, flux, période, nombre de lignes).
- **Pagination** bornée côté serveur, comme toute liste (normes §5).

## Conséquences
- (+) Même facilité pour l'utilisateur : une adresse et une clé dans Excel, puis « Actualiser ».
- (+) Aucune exigence obligatoire n'est affaiblie, et l'isolation des tenants est inchangée.
- (+) Le flux est indépendant du SGBD : il suit la portabilité PostgreSQL, SQL Server et Oracle (ADR 0039).
- (−) B.2.5 n'est pas satisfaite à la lettre ; la conformité dépend de l'évaluation (Q-95).
- (−) Une nouvelle forme d'authentification, la clé d'extraction, doit passer les tests de pénétration : vol de clé, clé expirée,
  clé révoquée, autre tenant.
- (−) Les classeurs Excel des utilisateurs restent des copies hors de la solution. La dé-identification par défaut en limite la
  portée.

## Réalisation (ST-45, 5 décembre 2026)
Écarts assumés par rapport à la décision ci-dessus, chacun pour un motif :
- **Format de la clé** `pci_ext_<tenant>_<clé>.<secret>` : le tenant y figure pour chercher la clé sous la RLS de son tenant
  (ADR 0004), sans table hors tenant. Il n'accorde rien seul : le secret (256 bits) est vérifié par son empreinte SHA-256, à temps
  constant, puis le tenant doit être inscrit et actif.
- **Les flux vivent dans le module `analytique`** (`GET /api/v1/analytique/flux/cas` et `/flux/indicateurs/{id}`), qui détient déjà
  l'export dé-identifié des cas et des résultats. Le module `extraction` ne gère que les clés. Aucun module n'accède aux tables d'un
  autre.
- **CSV seulement**, et non CSV et JSON : Power Query et Power BI lisent le CSV sans transformation. Le flux des cas reprend la borne
  de l'export (1 000 cas, période d'au plus un an) au lieu d'une pagination, qu'Excel ne sait pas suivre sans programmation.
- **Patient pseudonymisé par extraction**, comme l'export des cas (ST-08) : deux actualisations donnent deux pseudonymes. Un
  identifiant opaque stable permettrait de recouper les extractions dans le temps ; il relève de la décision distincte sur les flux
  nominatifs.
- **Journal** : chaque lecture **servie** (statut inférieur à 400, donc après l'autorisation) est un fait SIEM `extraction-lue`
  (tenant, personne, clé, route sans paramètre ; ST-40). Une lecture refusée ou invalide n'en produit pas. La dernière utilisation
  s'affiche aussi dans la liste des clés. La période et le nombre de lignes ne sont pas consignés.
- **Portée de la clé** : seules les lectures (GET) sous `/api/v1/analytique/flux/` sont admises (403 ailleurs, `FiltrePorteeExtraction`).
  Les permissions de la personne sont résolues à chaque requête puis réduites à `analytique.lire` (`PorteeExtraction`). Une clé
  inconnue, révoquée, expirée ou falsifiée est refusée en 401, sans dire pourquoi.
- **Droit aux clés résolu à chaque requête** (revue, B-2) : si la personne perd `extraction.utiliser`, ou si le tenant désactive le
  module `extraction` (ADR 0019), ses clés n'exercent plus aucune permission (403) dès la requête suivante, sans attendre leur
  échéance. Il n'existe pas encore de révocation des clés d'une autre personne par un administrateur : le retrait de la permission
  en tient lieu (départ d'un employé).
- **Concurrence** (revue, B-1) : Power BI lance des requêtes en parallèle. La dernière utilisation et la révocation s'écrivent par
  deux mises à jour ciblées et conditionnelles (`… WHERE revoquee_le IS NULL`), jamais en réécrivant l'agrégat : une utilisation
  concurrente n'annule pas une révocation, et de deux révocations la première l'emporte (la seconde reçoit 422).
- **Ressources** : au plus 10 clés actives par personne (422 `extraction.plafond-cles`, OWASP API4).
- **CQRS** : la vérification d'une clé et l'émission sont des commandes qui rendent une vue. C'est assumé : la vérification a un
  effet (dernière utilisation), et le secret ne peut être rendu qu'au moment où il est tiré.
- **Constantes du socle** : `commun` ne dépend d'aucun module ; `PorteeExtraction` recopie donc la racine des flux, le préfixe des
  clés et la permission des clés. `PorteeExtractionTest` vérifie qu'elles restent égales à celles des modules `analytique` et
  `extraction`.

## Révision
À réviser si la réponse à Q-95 est négative (l'ODBC est exigé), ou si Q-96 retient l'entrepôt dé-identifié : un nouvel ADR décrira
alors la réplication et la dé-identification.
