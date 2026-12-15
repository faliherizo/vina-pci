# Backlog initial — epics et user stories

Les stories ci-dessous sont dérivées du Devis; elles ne remplacent pas la grille officielle A/B.

| ID | Epic | Story | Priorité |
|---|---|---|---|
| ST-01 | Socle & intégration | En tant que plateforme, je veux recevoir les données patient/séjour/résultat des systèmes sources afin de constituer un référentiel régional. | Must |
| ST-02 | Surveillance | En tant que conseillère PCI, je veux consulter les cas candidats générés à partir des résultats et événements afin de valider les surveillances. | Must |
| ST-03 | Surveillance | En tant que conseillère PCI, je veux appliquer les définitions de surveillance aux infections nosocomiales et associées aux procédures afin de suivre les programmes requis. | Must |
| ST-04 | Parcours patient | En tant que conseillère PCI, je veux visualiser les séjours, transferts et isolements régionaux d'un patient afin d'assurer la continuité du suivi. | Must |
| ST-05 | BMR | En tant que conseillère PCI, je veux identifier un patient porteur et recevoir une alerte lors d'un mouvement afin de maintenir les précautions nécessaires. | Must |
| ST-06 | Éclosions | En tant que conseillère PCI, je veux regrouper et suivre des cas potentiellement liés afin d'investiguer une éclosion. | Must |
| ST-07 | Interopérabilité | En tant que responsable PCI, je veux transmettre les données requises vers SI-SPIN et échanger via ESV2 afin de réduire les doubles saisies. | Must |
| ST-08 | Analytique | En tant que gestionnaire PCI, je veux consulter des indicateurs et exporter les rapports afin de piloter les programmes. | Must |
| ST-09 | Sécurité | En tant que pilote, je veux gérer les utilisateurs, rôles et périmètres afin de protéger les renseignements personnels. | Must |
| ST-10 | Migration | En tant que pilote, je veux migrer les données historiques pertinentes afin de préserver la continuité de suivi. | Must |
| ST-11 | Formation | En tant que pilote, je veux former les utilisateurs et accéder aux guides afin de favoriser l'autonomie. | Must |
| ST-13 | Patients | En tant qu'administrateur du tenant, je veux définir les types d'identifiant patient (NAM, numéro de dossier, NAS…), et en tant que conseillère PCI les enregistrer, rechercher et démasquer de façon contrôlée. | Must |
| ST-12 | Exploitation | En tant que gestionnaire de service, je veux suivre les incidents et SLA afin de maintenir le service. | Must |

## Ordonnancement

> Ordre détaillé, état d'avancement et validation au regard du besoin du client : **[planificateur](02_planificateur.md)** (source à jour).

- **Squelette livré** (novembre 2026) : fondation multi-tenant (MT-02), référentiel des types d'identifiant et module patient de ST-13 — voir `backend/`, `frontend/`.
- MVP transversal : MT-01 à MT-04, ST-13, ST-01, ST-09, ST-02, ST-03, ST-04.
- Capacité PCI complète : ST-05, ST-06, ST-08.
- Interopérabilité externe : ST-07.
- Préparation déploiement : ST-10, ST-11, ST-12.

Chaque dossier `ST-xx/` contient l'analyse (règles et critères vérifiables), la décision, le MCD local et la séquence propres au récit.

Découpages : ST-01 = flux ADT ([fiche](ST-01/01_story_et_analyse.md), implantée le 11 novembre 2026) ; **ST-01 bis** = résultats de laboratoire ORU^R01 ([fiche](ST-01-bis/01_story_et_analyse.md), implantée le 11 novembre 2026).
ST-04 — parcours et précautions ([fiche](ST-04/01_story_et_analyse.md), implantée le 11 novembre 2026).
## Épopée transverse à ajouter au backlog — Fondation multi-tenant et administration
- MT-01 — Provisionner et gérer un tenant (console plateforme) — [fiche](MT-01/01_story_et_analyse.md) (implantée le 11 novembre 2026 ; écran de la console : MT-01 bis).
- MT-02 — Résoudre le contexte tenant et appliquer l'isolation sur toutes les opérations.
- MT-03 — Administrer les installations et unités par tenant — [fiche](MT-03/01_story_et_analyse.md) (terminée, 10 novembre 2026).
- MT-04 — Administrer les catalogues et les correspondances de codes par tenant — [fiche](MT-04/01_story_et_analyse.md) (implantée le 10 novembre 2026).
- MT-04 bis — Données de référence administrables par le tenant : modifier un catalogue, suspendre et réactiver une valeur — [fiche](MT-04-bis/01_story_et_analyse.md) (implantée le 24 novembre 2026, hypothèses en attente de Q-82).
- MT-05 — Créer, tester, approuver, publier et versionner les règles de surveillance.
- MT-06 — Paramétrer les formulaires, workflows, menus et tableaux de bord par tenant.
- MT-07 — Gérer utilisateurs, rôles, permissions et affectations multi-tenant — [fiche](MT-07/01_story_et_analyse.md) (implantée le 11 novembre 2026, fusionnée avec ST-09).
- MT-08 — Configurer connecteurs, notifications, rapports et politiques de conservation.
- MT-09 — Auditer, exporter, suspendre et clôturer un tenant.
- PERF-01 — Créer le projet de performance `perf/` (JMeter, CSV, jeu de volume, verdict SLO) et mesurer chaque opération.
- MT-02 bis — `ContexteJournal` (MDC) et intercepteur de journalisation des commandes (normes §3.4).
Ces stories sont des prérequis transverses; les 12 stories métier existantes doivent être exécutées dans le contexte tenant et ne doivent pas être considérées comme exemptées de l'isolation.

## Dépendances externes et accès aux données (5 décembre 2026)

Stories ST-31 à ST-42 : voir l'[analyse de l'addenda 03](../reponses/06_analyse_addenda_03.md) et leurs fiches (livrées).
- ST-43 — Questionnaire au client : B.2.5 (ODBC déconseillé, flux d'extraction proposé), SI-SPIN, GIC, Renal insight, Medurge, reprise du système maison — [fiche](ST-43/01_story_et_analyse.md).
- ST-44 — Simulateurs des systèmes externes (SI-SPIN, systèmes sources HL7) pour démontrer les interfaces sans environnement d'essai (B.7.3, B.7.20).
- ST-45 — Extraction vers Excel et Power BI par un flux de l'API et une clé personnelle journalisée (B.2.5, ADR 0049) — [fiche](ST-45/01_story_et_analyse.md).
- ST-46 — Actes reçus par interface (`PR1`) : interventions (GIC) et séances de dialyse (Renal insight) en expositions (C-52, C-79, ADR 0051) — [fiche](ST-46/01_story_et_analyse.md).
- ST-47 — Reprise du système maison par gabarit CSV ou description des colonnes (C-28, Q-85, Q-104) — [fiche](ST-47/01_story_et_analyse.md) (portages implantés le 5 décembre 2026, ADR 0050 ; cas et éclosions à suivre).
- ST-48 — Reprise des précautions additionnelles (isolements) du système maison, au gabarit des précautions ou décrites par le pilote (C-28, Q-85, Q-104, ADR 0050) — [fiche](ST-48/01_story_et_analyse.md).
- ST-49 — Reprise des cas de surveillance du système maison, au gabarit des cas ou décrits par le pilote ; cas historiques d'origine « reprise », sans décision ni transmission (C-28, Q-85, Q-104, Q-105, ADR 0050, ADR 0053) — [fiche](ST-49/01_story_et_analyse.md).
- ST-50 — Reprise des éclosions du système maison, au gabarit des éclosions ou décrites par le pilote ; éclosions historiques d'origine « reprise », sans signal, alerte, notification ni transmission ; liaison des cas non reprise (C-28, Q-85, Q-104, Q-105, Q-108, Q-109, ADR 0050) — [fiche](ST-50/01_story_et_analyse.md).

## Addenda 04 (7 décembre 2026)

Analyse : [07_analyse_addenda_04.md](../reponses/07_analyse_addenda_04.md).
- ST-51 — Rendez-vous eRDV reçus en HL7 SIU (`S12` à `S15`) et avis « porteur attendu en clinique » pour un porteur ou un usager sous précautions ; liste UI-92 (D-101, Q-116, ADR 0054) — [fiche](ST-51/01_story_et_analyse.md).
- ST-52 — Portée de la reprise du système maison choisie par le pilote : date « Reprendre depuis » et agents retenus (D-99, Q-105, Q-119) — [fiche](ST-52/01_story_et_analyse.md).
- ST-53 — Création du patient par la reprise du système maison : nom, prénom et date de naissance désignables pour les portages et les précautions (D-99, Q-118) — [fiche](ST-53/01_story_et_analyse.md).
- ST-54 — Notes complémentaires et prélèvement d'origine des portages et précautions repris (D-99, Q-120, Q-121) — [fiche](ST-54/01_story_et_analyse.md).

## Audit de conformité (7 décembre 2026)

- ST-55 — Défi anti-robot accessible sur la page de connexion : preuve de travail résolue par le navigateur, vérifiée par Keycloak avant le mot de passe, sans service tiers ni casse-tête (B.10.19, Q-65, WCAG 2.2 3.3.8, ADR 0055) — [fiche](ST-55/01_story_et_analyse.md).
- ST-56 — Fonctionnement et performance sur un réseau étendu : compression des ressources statiques, écrans mesurés sous 150 ms et 10 Mb/s simulés (B.11.1, ADR 0056) — [fiche](ST-56/01_story_et_analyse.md).

## Web mobile (7 décembre 2026)
- ST-57 — Validation du web mobile sur téléphone Android (Galaxy S21 et S21 FE) : bandeau compact et tableaux défilants, focalisables et nommés sous 768 px — [fiche](ST-57/01_story_et_analyse.md).
- ST-58 — Pagination des tableaux pouvant dépasser dix lignes : 21 tableaux paginés côté client, règle vérifiée par un test de garde — [fiche](ST-58/01_story_et_analyse.md).
- ST-59 — Pagination accessible : navigation nommée d'après sa liste, focus conservé aux bornes, retour en première page quand la liste change — [fiche](ST-59/01_story_et_analyse.md).
- ST-60 — Espacement des boutons : aucun bouton collé à la boîte voisine, mesuré par chaque contrôle de conformité E2E ; listes de la console filtrables — [fiche](ST-60/01_story_et_analyse.md).
- ST-61 — Espacement partout : aucune commande, case, champ, lien, texte ni boîte collé à un autre élément du même plan, mesuré par chaque contrôle de conformité E2E — [fiche](ST-61/01_story_et_analyse.md).
- ST-62 — Couverture E2E de toutes les exigences fonctionnelles : huit écarts inventoriés (fonction livrée sans test Playwright), six spécifications à données JSON (actes PR1, flux consolidé, activation justifiée, simulation et date d'effet, taux par pathogène, statut de porteur renvoyé à l'admission), matrice des cas E2E à jour — [fiche](ST-62/01_story_et_analyse.md).
- ST-63 — Chaîne de livraison par paliers : orchestrateur GitHub Actions et une étape par fichier (construction, essais, CodeQL, gitleaks, Dependency-Check, Trivy, images par empreinte, signature cosign), palier dev sur OVH avec sauvegarde et retour arrière automatique, preprod et prod sur Azure reportés — [fiche](ST-63/01_story_et_analyse.md).
- ST-64 — Palier de démonstration OVH : royaumes Keycloak de la console et de l'organisation fictive (comptes tirés sur le serveur), amorçage du fournisseur et du rattachement, données de référence fictives, sous-domaine `<code>.pci` qui choisit le fournisseur, adresse réelle derrière le relais, mémoire réglable — [fiche](ST-64/01_story_et_analyse.md).
- ST-65 — Console de la plateforme : vue d'ensemble (tenants par statut, adoption de chaque module), gestion des modules par module (catalogue par famille, tenants paginés, bascule annonçant les dépendances), registre filtrable côté serveur — [fiche](ST-65/01_story_et_analyse.md).
- ST-66 — Page de connexion soignée : panneau de marque (nom, proposition de valeur, atouts, éditeur) et carte de connexion dès 1024 px, en-tête compact en deçà, avis de fermeture, profils de démonstration en grille de cartes, thèmes clair et sombre à contrastes calculés — [fiche](ST-66/01_story_et_analyse.md).
- ST-67 — Comptes de démonstration par profil métier : six rôles fictifs au moindre privilège (conseillère, gestionnaire, pilote, microbiologiste, super-utilisateur, TI), comptes Keycloak du royaume `pci-demo`, profils de connexion locale ; import partiel des royaumes et secrets manquants complétés à chaque déploiement OVH (ADR 0061) — [fiche](ST-67/01_story_et_analyse.md).
- ST-68 — Billetterie de soutien P1 à P4 : signalement depuis toute page avec capture d'écran automatique, consentie et chiffrée, fil de messages, échéances de l'annexe 5, file de l'éditeur dans la console plateforme, consultation de la capture consignée (ADR 0060) — [fiche](ST-68/01_story_et_analyse.md).
- ST-69 — Gestion des rôles par l'administrateur du tenant : permissions regroupées par fonctionnalité et libellées en clair, redéfinition (nom et permissions, code immuable) par une personne qui ne détient pas le rôle, retrait d'un rôle sans attribution (ADR 0062) — [fiche](ST-69/01_story_et_analyse.md).

## Addenda 05 (11 décembre 2026)
Analyse : [09_analyse_addenda_05.md](../reponses/09_analyse_addenda_05.md).
- ST-70 — SQL Server 2022 moteur de livraison (E-121, B.6.3) : édition Developer en conteneur, prédicats de sécurité, changelog et dette migrés par lots (ADR 0063) — [fiche](ST-70/01_story_et_analyse.md).
- ST-71 — Visites à l'urgence `ADT^A04` (Medurge par eClinibase, E-113) ; `A06` et `A07` en passages — [fiche](ST-71/01_story_et_analyse.md).
- ST-72 — Comparer tous les hôpitaux entre eux (E-133) : borne de 6 levée, petits multiples au-delà de 6 séries — [fiche](ST-72/01_story_et_analyse.md).
- ST-73 — Second facteur (TOTP) obligatoire à la connexion web (E-143, ADR 0065) — [fiche](ST-73/01_story_et_analyse.md).
- ST-74 — Accès ODBC à un schéma de rapports dé-identifié (B.2.5, E-118, E-119, ADR 0064) — [fiche](ST-74/01_story_et_analyse.md).
- ST-75 — Journaux consultables par le pilote et le détenteur de l'information (E-144) — [fiche](ST-75/01_story_et_analyse.md).
- ST-76 — Déclarations SI-SPIN en mode manuel (E-115, E-117) — [fiche](ST-76/01_story_et_analyse.md).
- ST-77 — Comptes ODBC en identité Entra ID (B.2.5, ADR 0064) : rattacher une identité Entra existante depuis UI-100, sans secret géré par la plateforme — **livré le 15 décembre 2026** — [fiche](ST-77/01_story_et_analyse.md).
