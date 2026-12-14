# Décisions en attente — 4 décembre 2026

> Ce qui reste à faire sur la plateforme PCI ne dépend plus du code : chaque point attend une **décision**, de notre côté ou de
> celui de Santé Québec Outaouais. Ce document dit, pour chacun, ce qui est en jeu, les options, la recommandation, et comment
> trancher puis consigner la décision. Dépôt de l'offre : **22 décembre 2026, 10 h** (reporté par l'addenda 02) ; questions au client : avant le 14 décembre.

| # | Décision | Qui décide | Échéance | Recommandation |
|---|---|---|---|---|
| [D-1](#d-1--lancer-les-tirs-lourds) | Lancer les tirs lourds (E2E complets, mutation, ZAP, Trivy, JMeter) | Responsable du projet | Avant le gel de l'offre (18 décembre) | Les lancer cette nuit, un à la fois |
| [D-2](#d-2--b25-lien-odbc) | B.2.5 : offrir ou non un lien ODBC direct sur la base | Responsable du projet, avec la sécurité | **Décidée le 5 décembre 2026** | Pas d'ODBC direct : flux d'extraction de l'API et clé personnelle journalisée ([ADR 0049](adr/0049-extraction-excel-par-api-plutot-qu-odbc.md), ST-45) ; entrepôt dé-identifié en option ; Q-95 posée ; **révisée le 14 décembre 2026** après l'addenda 05 (E-118, E-119) : comptes ODBC par tenant sur un schéma de rapports dé-identifié ([ADR 0064](adr/0064-acces-odbc-schema-de-rapports-desidentifie.md), ST-74) |
| [D-3](#d-3--questions-au-client) | Hypothèses livrées à faire confirmer (après l'addenda 04 : 33 questions sans réponse, 21 partielles, dont Q-116 à Q-123 issues de l'[analyse de l'addenda 04](SQO-2627-034-L_Dossier_Analyse/reponses/07_analyse_addenda_04.md)) | Santé Québec Outaouais | 14 décembre 2026 | Envoyer les [questions sans réponse](SQO-2627-034-L_Dossier_Analyse/06_questions_client/03_questions_sans_reponse.md) (version [PDF](SQO-2627-034-L_Dossier_Analyse/06_questions_client/03_questions_sans_reponse.pdf)) |
| [D-4](#d-4--sgbd--postgresql-ou-sql-server) | SGBD : l'addenda 03 (réponse 54) « préconise » SQL Server 2022+ ou Oracle 19c+ | Responsable du projet | **Décidée le 4 décembre 2026** | PostgreSQL au dépôt, persistance portable, migration si le contrat est gagné ([ADR 0039](adr/0039-persistance-portable-entre-sgbd.md), ST-42) |
| [D-5](#d-5--nom-du-patient-illisible-par-les-administrateurs) | B.10.10 : le nom du patient doit être illisible par les administrateurs (addenda 03, réponse 63) | Responsable du projet, avec la sécurité | **Décidée le 4 décembre 2026** | Option B retenue : nom chiffré, recherche sur nom complet et date de naissance (ST-39) |

---

## Comment prendre une décision

La même méthode vaut pour chaque point ; elle tient en une heure pour une décision de ce type.

1. **Énoncer la question en une phrase**, avec ce qui est bloqué tant qu'elle n'est pas tranchée.
2. **Lister trois ou quatre options réelles**, y compris « ne rien faire » ou « reporter » : une option écartée sans avoir été
   écrite revient toujours plus tard.
3. **Fixer les critères avant de noter les options**, et leur poids. Pour ce projet, l'ordre habituel est :
   conformité à l'appel d'offres (l'exigence est-elle obligatoire ou souhaitable, quand est-elle évaluée) ·
   sécurité et vie privée (renseignements de santé, isolation des tenants) · coût et délai avant le dépôt · réversibilité.
4. **Noter chaque option sur chaque critère** (tableau de décision ci-dessous). Une option qui échoue à un critère éliminatoire,
   par exemple une fuite possible entre tenants, est écartée quel que soit son total.
5. **Préférer la décision réversible** à score voisin : on peut ajouter une capacité après le dépôt, rarement en retirer une
   promise.
6. **Décider, puis consigner au même endroit que le reste** :
   - décision d'architecture → un ADR au format MADR dans [adr/](adr/README.md) (options écartées et conséquences comprises) ;
   - réponse du client → la question passe en « répondue » dans le
     [registre des questions](SQO-2627-034-L_Dossier_Analyse/06_questions_client/01_questions_ouvertes.md), et l'hypothèse de la
     fiche de story est remplacée par la réponse ;
   - effet sur la couverture → la ligne de la grille d'exigences
     ([grille A](SQO-2627-034-L_Dossier_Analyse/04_roadmap/04_scenarios_exigences/01_grille_A_fonctionnelle.md),
     [grille B](SQO-2627-034-L_Dossier_Analyse/04_roadmap/04_scenarios_exigences/02_grille_B_technique.md)) change de statut.
7. **Dire ce qui déclencherait une révision** (une réponse du client, un résultat de tir) : la décision n'est pas figée, mais son
   réexamen a une raison.

Gabarit de tableau de décision :

| Critère (poids) | Option A | Option B | Option C |
|---|---|---|---|
| Conformité (×3) | 0 à 3 | | |
| Sécurité, vie privée (×3, éliminatoire si 0) | | | |
| Coût et délai (×2) | | | |
| Réversibilité (×1) | | | |
| **Total pondéré** | | | |

---

## D-1 — Lancer les tirs lourds

**Question.** Lancer maintenant les vérifications longues que le dépôt réserve à la nuit ou à la fin de semaine.

**Pourquoi c'est bloquant.** Les portes ordinaires sont vertes (serveur : 3 639 tests ; client : 1 034 tests ; E2E ciblés :
504 tests aux 4 largeurs ; pénétration : 4 597 sur 4 597). Restent **non exécutés depuis les dernières stories** :

| Tir | Commande | Durée indicative | Ce qu'il prouve |
|---|---|---|---|
| Suite E2E complète (toutes les spécifications × 4 largeurs) | `PCI_BASE=pci_e2e_st28 docker compose --profile e2e run --rm e2e` | 1 à 2 h | Aucune régression d'interface entre stories |
| Mutation serveur (PIT) | `cd backend && ./mvnw -Ppitest verify` | 2 à 4 h | MSI ≥ 80 % global, ≥ 90 % domaine : les tests détectent les défauts |
| Mutation client (Stryker) | `cd frontend && npm run mutation` | 1 à 2 h | Même seuil côté client |
| ZAP et Trivy | `cd pentest && npm run zap && npm run trivy` | 30 à 60 min | Constats dynamiques et vulnérabilités des images |
| JMeter | voir `CLAUDE.md` (profil `perf`) | 30 min par scénario | Budgets de temps de réponse (ENF-017, ENF-031, B.11.1) |

**Options.**
- **A. Les lancer cette nuit, un à la fois**, dans l'ordre du tableau, et lire les résultats au matin.
- **B. Les reporter à la fin de semaine** (29-30 novembre).
- **C. Ne lancer que la suite E2E complète**, et garder mutation et JMeter pour après le dépôt.

**Critères.** Les chiffres de mutation et de performance sont cités dans l'offre (B.10.18, ENF-017, ENF-031) : un chiffre non
mesuré ne peut pas y figurer. Le poste est partagé : deux tirs simultanés ont déjà fait échouer une vérification (machine saturée,
jetons de test expirés, disque plein le 26 novembre).

**Recommandation : A.** Elle laisse le temps de corriger avant le gel de l'offre si un tir échoue ; un tir à la fois évite les
faux échecs dus à la charge. B reste acceptable ; C laisse l'offre sans chiffre de mutation ni de performance.

**Comment l'autoriser.** Ces tirs ne sont pas lancés sans accord explicite. Deux façons :
1. les lancer soi-même avec les commandes ci-dessus ;
2. ou ajouter une règle de permission à Claude Code pour ces commandes, puis demander « lance les tirs de nuit ».

**À vérifier avant de lancer.** Docker Desktop répond (`docker ps`) ; plus de 30 Go libres (`df -h`) ; la pile tourne sur la base
`pci_e2e_st28` avec le profil `entra` ; aucun autre projet ne fait de tir lourd en même temps.

---

## D-2 — B.2.5, lien ODBC

**Exigence (souhaitable, évaluée au dépôt).** « La SOLUTION permet de configurer aisément un lien ODBC à partir d'un fichier
Excel ou autres sur la base de données, et ce afin d'extraire des données directement à partir des tables. »

**Ce qui pose problème.** Un lien ODBC donne un accès **direct aux tables**. Il contourne trois protections de la plateforme :
- l'**autorisation** est résolue à chaque requête par l'API (permissions du rôle, portée d'installation) ; une connexion SQL ne
  passe pas par là ;
- toute consultation de renseignements de santé est inscrite au **journal de consultation** ; une requête SQL ne l'est pas ;
- les identifiants du patient sont **chiffrés et masqués** ; leur démasquage exige un motif.
L'isolation entre tenants repose sur la sécurité au niveau des lignes (RLS) avec le tenant de la session : un client ODBC qui
choisirait lui-même son tenant romprait l'isolation.

**Options.**

| Option | Description | Conformité B.2.5 | Sécurité | Coût avant dépôt |
|---|---|---|---|---|
| **A. Exports, API et Power Query** | Excel lit directement l'API (Power Query, « À partir du Web » ou flux JSON) avec le jeton de la personne ; exports XLSX/CSV existants (B.2.4). | Partielle : Excel se connecte « aisément », mais pas par ODBC | Intacte : autorisation, journal, masquage | Nul (documentation seulement) |
| **B. Vues de rapport dé-identifiées par tenant, rôle ODBC dédié** | Schéma `rapport` de vues en lecture seule, sans identifiant ni nom ; un rôle PostgreSQL par tenant, rattaché à son tenant par une table de correspondance ; politiques RLS dédiées. | Complète | Acceptable si dé-identifié et testé (tests de pénétration et d'architecture à écrire) ; consultation journalisée au niveau base seulement | Élevé : ADR, migration, politiques sur chaque table exposée, tests d'isolation |
| **C. Entrepôt dé-identifié répliqué** | Copie périodique, dé-identifiée, par tenant, vers une base séparée ouverte en ODBC. | Complète | Bonne (aucun accès à la base de production) | Très élevé (infrastructure, délai de réplication) |
| **D. Ne rien proposer** | Répondre « non conforme ». | Nulle | — | Nul |

**Tableau de décision** (méthode ci-dessus ; 0 à 3) :

| Critère (poids) | A | B | C | D |
|---|---|---|---|---|
| Conformité (×3) | 2 | 3 | 3 | 0 |
| Sécurité, vie privée (×3) | 3 | 2 | 3 | 3 |
| Coût et délai (×2) | 3 | 1 | 0 | 3 |
| Réversibilité (×1) | 3 | 1 | 1 | 3 |
| **Total** | **24** | 18 | 18 | 18 |

> **Décision (5 décembre 2026)** : pas de lien ODBC sur la base de production. Flux d'extraction de l'API lisible par Excel et Power BI,
> clé d'extraction personnelle journalisée, données dé-identifiées par défaut ([ADR 0049](adr/0049-extraction-excel-par-api-plutot-qu-odbc.md),
> ST-45) ; entrepôt dé-identifié répliqué (option C) proposé en option chiffrée ; Q-95 et Q-96 posées au client.

**Recommandation : A pour l'offre, B en option chiffrée.** L'exigence est souhaitable ; A répond à l'intention (extraire dans
Excel sans programmer) sans affaiblir la protection des renseignements de santé, ce que l'évaluation de la sécurité valorise aussi.
B se propose comme option à réaliser après adjudication, si l'organisme tient à l'ODBC : elle exige une décision d'architecture
(ADR) et des tests d'isolation dédiés.

**Ce qu'il faut faire selon la décision.**
- **A** : rédiger la réponse B.2.5 (Power Query sur l'API, exports) et un court guide « Extraire dans Excel » ; la grille B passe
  de ◐ à « couvert autrement ». Aucun code.
- **B** : écrire l'ADR (options ci-dessus, conséquences), puis une story : vues, rôles, politiques RLS, tests d'isolation et de
  pénétration. Compter plusieurs jours.
- **Révision** : si le client répond que l'ODBC direct est attendu et valorisé (question à poser, voir D-3).

---

## D-3 — Questions au client

Les stories suivantes sont **livrées sous hypothèses** : une réponse différente change du code, pas l'architecture. Pour chaque
question, la décision appartient à l'organisme ; la nôtre est de **l'envoyer avant le 14 décembre**, formulée pour obtenir une
réponse utilisable.

| Question | Story | Hypothèse livrée | Ce qu'une autre réponse changerait |
|---|---|---|---|
| **Q-81** Renvoi du statut de porteur au système d'admission (addenda 03 : « souhaitable » ; format non précisé) | ST-28 (ADR 0038) | HL7 `ADT^A08`, segment `OBX` « PORTEUR », dossier de l'installation du séjour en cours, activé par le tenant | Le format et le transport du canal d'admission ; le traitement des patients sans séjour en cours |
| **Q-84** Croisements de deux dimensions | ST-27 | Chaque axe croisé avec les périodes financières ; pas de croisement de deux axes cliniques | Un croisement clinique (ex. spécialité × pathogène) exigerait une règle de dénominateur fournie par l'organisme |
| **Q-51** SI-SPIN et ESV2 — **répondue** (addenda 03, réponse 43 : hors ESV2, avec l'INSPQ) | ST-07 c (ADR 0022) | HL7 v2.5 `ORU^R01` par HTTPS, accusé `MSA` | ADR 0022 à réviser ; format et transport à convenir avec l'INSPQ |
| **Q-60** Interfaces souhaitables — **répondue** (addenda 03, réponse 52 : valorisées, phase 2) | — | Expositions saisies à la main | Connecteurs GIC, Renal insight, Medurge à chiffrer pour la phase 2 |
| **Q-86** CSV des admissions (B-27 : format CSV confirmé) | ST-29 | Une ligne par mouvement, colonnes décrites par le tenant, UTF-8 | Encodage, découpage par séjour : la description des colonnes s'ajuste sans code |
| **Q-85** Système maison en CSV (B-28) | — | Aucune : colonnes inconnues | Une story de reprise des données PCI |
| **Q-87** Flux d'admission consolidé (B-22) | ST-30 | Établissement lu en `PV1-3.4`, rapproché du code de l'installation | Le champ lu, configurable par connecteur |
| **Nouvelle : B.2.5** | — | Accès par Power Query et exports (D-2, option A) | Un ODBC direct attendu et valorisé : option B de D-2 |
| **Q-95 à Q-106** ([questionnaire](SQO-2627-034-L_Dossier_Analyse/06_questions_client/04_questionnaire_dependances_externes.md)) | ST-43 à ST-47 | ODBC remplacé par un flux d'extraction ; SI-SPIN, GIC, Renal insight démontrés contre des simulateurs ; reprise par gabarit CSV | Voir chaque question : l'hypothèse retenue y est écrite |
| **Q-107 à Q-115** (reprise et indicateurs) | ST-35, ST-49, ST-50 | Courbes : 6 installations au plus ; cas repris à l'état final, acquisition recalculée ; éclosions reprises sans relance de mise à jour | Voir chaque question : l'hypothèse retenue y est écrite |
| **Q-116 à Q-123** (addenda 04 : eRDV en `SIU`, système maison depuis 2011) | ST-51 à ST-54 proposées | Alerte « porteur attendu en clinique » ; porteurs de BMR depuis 2011, dossier créé sans adresse ni téléphone ; Q-108 à Q-115 sans objet probable | [Analyse de l'addenda 04](SQO-2627-034-L_Dossier_Analyse/reponses/07_analyse_addenda_04.md), section 5 |

**Comment décider de l'envoi.** Regrouper ces questions dans un seul envoi au client, chacune avec l'hypothèse retenue
(« sans réponse, nous retenons… ») : une question fermée obtient une réponse plus vite qu'une question ouverte, et l'hypothèse
devient la réponse par défaut si le client ne répond pas avant le dépôt.

**À la réception d'une réponse.** Marquer la question « répondue » dans le registre, remplacer l'hypothèse dans la fiche de la story
(section « Hypothèses »), ouvrir une story de correction si le code doit changer, et mettre à jour la grille d'exigences.

---

## D-4 — SGBD : PostgreSQL ou SQL Server

**Ce qui est répondu.** Addenda 03, réponse 54 (notre Q-62) : « Santé Québec **préconise** Microsoft SQL Server 2022 ou ultérieur,
Oracle Database 19c ou ultérieur ». La grille B.6.3 cite ces mêmes SGBD ; B.6.2 exige un SGBD reconnu de moins de 2 ans, ce que
PostgreSQL 17 respecte. « Préconise » n'est pas « impose » : la conformité de PostgreSQL reste incertaine.

**Ce qui est en jeu.** La plateforme repose sur PostgreSQL : isolation des tenants par RLS forcée (ADR 0004), Liquibase, JSONB
(charges de la boîte d'envoi), tests d'intégration Testcontainers sur PostgreSQL 17, rôle applicatif soumis à la RLS.

**Options.**

| Option | Description | Conformité B.6.3 | Coût avant dépôt | Risque |
|---|---|---|---|---|
| **A. PostgreSQL justifié** | Répondre B.6.3 en expliquant PostgreSQL (aucune licence, administré par nous, B.6.1), poser Q-88. | Incertaine | Nul | Note réduite ou non-conformité si B.6.3 est lue comme obligatoire |
| **B. SQL Server 2022 supporté en plus** | Adaptateurs et changelogs compatibles, isolation par **prédicats de sécurité** SQL Server (équivalent RLS), tests de contrat exécutés sur les deux SGBD. | Complète | Très élevé (plusieurs semaines : SQL natif, JSONB, RLS, CI double) | Délai incompatible avec le dépôt du 22 décembre ; à livrer après adjudication |
| **C. Migration complète vers SQL Server** | Abandon de PostgreSQL. | Complète | Prohibitif | Perte de l'acquis (RLS, tests) |

> **Décision (4 décembre 2026)** : PostgreSQL au dépôt ; migration vers SQL Server ou Oracle si le contrat est gagné ; Spring Data et
> Liquibase, moteur configurable ([ADR 0039](adr/0039-persistance-portable-entre-sgbd.md), story ST-42).

**Recommandation : A pour le dépôt, B proposée comme engagement post-adjudication chiffré.** Envoyer Q-88 avant le 14 décembre :
si l'organisme répond que PostgreSQL est non conforme, B devient un engagement de la phase 1, avec ADR.

**Ce qu'il faut faire selon la décision.** A : rédiger la réponse B.6.3, envoyer Q-88. B : ADR (portabilité SGBD), inventaire du SQL
natif (`JdbcClient`, fonctions JSONB, politiques RLS), estimation, puis story.

---

## D-5 — Nom du patient illisible par les administrateurs

**Ce qui est répondu.** Addenda 03, réponse 63 (notre Q-71) : l'information personnelle illisible par les administrateurs (B.10.10)
vise le **nom et le NAM**. Le NAM est déjà chiffré (AES-GCM, clé par tenant, ADR 0006) ; le **nom est en clair** pour permettre la
recherche partielle et le tri.

**Options.**

| Option | Recherche par nom | Tri par nom | Conformité B.10.10 | Coût |
|---|---|---|---|---|
| **A. Statu quo** | Partielle (`LIKE`) | Oui | Non conforme | Nul |
| **B. Nom chiffré, empreinte du nom normalisé** | Égalité exacte sur nom (+ prénom, + date de naissance), sans accents ni casse | Non en base (tri en mémoire sur une page bornée) | Conforme | Moyen : migration de chiffrement, empreintes HMAC, recherche à adapter |
| **C. Nom chiffré, index aveugle de préfixes** | Préfixes de 3 caractères et plus | Non | Conforme ; fuite statistique faible | Élevé |
| **D. Chiffrement au niveau du stockage seulement** | Partielle | Oui | Non conforme : l'administrateur de la base lit toujours le nom | Faible |

> **Décision (4 décembre 2026)** : option B, nom et NAM chiffrés (story ST-39).

**Recommandation : B.** Elle reprend le mécanisme déjà éprouvé pour les identifiants (chiffrement par tenant, empreinte HMAC) ; la
recherche d'un patient en PCI se fait par NAM, dossier ou nom complet, rarement par fragment. La gestion de clé par l'organisme
(BYOK) reste une question ouverte (Q-25, Q-71).

**Ce qu'il faut faire selon la décision.** B : ADR (révision de l'ADR 0006), puis story ST-39 : migration chiffrant les noms
existants, recherche par empreinte, exports et portabilité qui déchiffrent, journal inchangé ; mise à jour de la grille B.10.10.

