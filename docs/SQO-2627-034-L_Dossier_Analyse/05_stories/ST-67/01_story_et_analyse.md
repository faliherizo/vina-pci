# ST-67 — Comptes de démonstration par profil métier (application, Keycloak, palier OVH)

| Épopée | Modules | Exigences |
|---|---|---|
| Démonstration et déploiement | `identite` (données de démonstration), configuration locale, royaume `pci-demo`, chaîne OVH | MT-07, ADR 0007, ADR 0018, ADR 0058, ST-64 ; acteurs de `01_analyse/01_synthese_besoins_metier.md` § 5 |

## Récit
En tant qu'éditeur qui présente la plateforme, je veux un compte de démonstration par profil d'utilisateur du client. Chaque
compte n'a que les droits de son profil. Je veux ainsi montrer ce que voit et peut faire une conseillère, une gestionnaire, un
pilote, un microbiologiste, un super-utilisateur ou un technicien, sur le palier OVH comme en local.

## Validation au regard du besoin
- Demande du 8 décembre 2026 : « Crée des utilisateurs demo par chaque profil utilisateur et déploie la version finale sur
  OVH. » Le 9 décembre, le constat est le suivant : trois comptes seulement (opérateur, approbatrice, administratrice), et un seul
  rôle dans le tenant `demo`. L'utilisateur confirme la prise en charge.
- Les profils sont ceux des acteurs de l'analyse (§ 5) et de la matrice RACI (`02_perimetre_acteurs_processus.md`). Les rôles
  restent des **données du tenant** (ADR 0007) : le code ne fige aucun profil, ces rôles ne sont que des données fictives du
  contexte `demo`.
- Les droits du microbiologiste, du pilote et du super-utilisateur ne sont pas précisés par le devis (C-07, Q-08). Le choix
  retenu est le **moindre privilège**, à confirmer avec le client.

## Profils
| Profil (rôle) | Compte | Droits | Fondement |
|---|---|---|---|
| Conseillère PCI (`conseillere-pci`) | `conseillere-demo` | Patients (lecture, création, démasquage motivé), parcours, laboratoire (lecture) ; surveillance : lecture, déclaration, validation, rédaction des définitions (publiées seulement après approbation) et paramètres de surveillance (cycle de traitement, acquisition, import du jeu de référence, appliqués sans approbation) ; précautions, alertes, éclosions, expositions, événements, décès (lecture et gestion) ; indicateurs (lecture) | « création, modification, validation des données de surveillance ; suivi des cas, isolements et éclosions » ; R sur « Valider un cas » et « Définir règles PCI » |
| Gestionnaire PCI (`gestionnaire-pci`) | `gestionnaire-demo` | Conseillère + approbation des définitions, paramètres des alertes, précautions, éclosions et expositions, indicateurs (administration, exportation nominative, ventilation par médecin), journal des consultations, lecture des accès | « supervision » ; A sur « Valider un cas », « Définir règles PCI » et « Administrer rôles » |
| Pilote applicatif (`pilote-applicatif`) | `pilote-demo` | Paramétrage : référentiels, organisation, accès et rôles, configuration et formulaires, avis, aides, laboratoire, événements ; lecture des intégrations et du journal de configuration ; **aucune lecture directe de donnée de patient** (voir Limites : l'administration des accès permet d'en accorder à un autre compte) | « paramétrage et pilotage ; processus d'accès » ; R sur « Administrer rôles » |
| Microbiologiste (`microbiologiste`) | `microbiologiste-demo` | **Lecture seule** : patients, parcours, résultats de laboratoire, surveillance, précautions, alertes, éclosions, expositions, indicateurs | « droits détaillés à préciser » (C-07) |
| Super-utilisateur (`super-utilisateur`) | `superutilisateur-demo` | Conseillère + lecture des accès (qui a quel rôle) | « promotion de l'utilisation et soutien aux utilisateurs » |
| TI / DTBI (`technicien-ti`) | `ti-demo` | Intégrations (lecture, administration), transmissions, événements de sécurité, journal de configuration, lecture de l'organisation et des référentiels ; **aucune donnée de patient** ; jamais `integration.recevoir`, réservée au compte de service du moteur d'interface | « collaboration technique » ; A/R sur « Gérer interfaces » |

L'administratrice (`administratrice-demo`, rôle d'administration complet) et l'approbateur des définitions restent inchangés.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Le contexte `demo` crée, pour le tenant de démonstration, les six rôles et leurs utilisateurs fictifs, chacun titulaire de son seul rôle. Chaque permission accordée existe au catalogue des permissions du code. | `ProfilsDemonstrationTest` (Testcontainers) |
| CA-2 | Les permissions résolues côté serveur (MT-07) respectent le tableau : chaque profil reçoit **exactement** sa liste ; le microbiologiste n'a aucune permission d'écriture ; ni le pilote ni le technicien n'ont une permission qui ouvre une donnée de patient ; seule la gestionnaire approuve une définition ; aucun profil n'a `integration.recevoir`. | `ProfilsDemonstrationTest` |
| CA-3 | En local, la page `/connexion` propose les six profils (libellés fr-CA et en-CA) ; le microbiologiste lit le registre des cas, le pilote s'y voit refuser les données. | `ProfilsDemonstrationTest` (libellés des deux langues), `st67-profils-demonstration.spec.ts`, `ecrans.spec.ts` (écran Connexion, inchangé, rejoué aux 4 largeurs) |
| CA-4 | Le royaume `pci-demo` déclare les six comptes, chacun avec un identifiant (`sub`) fixe et un mot de passe en variable `PCI_DEMO_MDP_*`. Aucun mot de passe n'est versionné. | `ovh.test.mjs` (« une seule liste » : royaumes ↔ préparation ↔ composition) |
| CA-5 | Un palier neuf tire les six mots de passe à sa préparation. Sur un palier existant, chaque déploiement ajoute au `.env` les seuls mots de passe manquants, sans modifier une ligne existante ni afficher une valeur. | `preparer-le-palier.test.mjs`, `ovh.test.mjs` (exécution dans `sh` sur un `.env` temporaire) |
| CA-6 | Chaque déploiement importe partiellement les deux royaumes (`ifResourceExists=SKIP`). Les comptes et rôles absents sont créés, sans toucher aux existants : un mot de passe changé à la console reste. Un compte **supprimé** à la console est recréé : on révoque un compte de démonstration en le **désactivant**. Les rôles `plateforme.soutien.*` (ST-68) sont rendus à l'opérateur. Aucun gabarit `${…}` ne reste dans ce qui part vers Keycloak, et aucun mot de passe n'apparaît dans le journal du déploiement. | `ovh.test.mjs` (faux `docker` qui capture l'entrée) |
| CA-7 | L'amorçage rattache chaque compte du royaume (`sub`) à son utilisateur du tenant ; il reste idempotent. | `AmorcageDemonstrationTest` |
| CA-8 | La documentation publique (`docs/connexion-demonstration.md`) décrit les profils et leurs comptes, sans aucun mot de passe. | relecture |

## Conception
- **Données** : changeset `pci:identite:demo-030-profils-metier` (contexte `demo`, jamais modifié une fois publié) ; identifiants
  dérivés `md5(tenant || clé)` comme les changesets précédents.
- **Local** : six profils ajoutés à `pci.developpement.connexion.profils` (`application-local.yml`).
- **Royaume** : six utilisateurs dans `deploiement/ovh/keycloak/pci-demo-realm.json`, identifiants `5c1f0e10-0000-4000-8000-0000000067c1`
  à `…67c6`.
- **Chaîne OVH** (`deploiement/pipeline/ovh.mjs`) :
  - étape « secrets de démonstration complétés », juste après « palier préparé » : elle passe avant toute commande Compose, dont les
    variables `:?` échoueraient ;
  - étape « comptes de démonstration », après la bascule : gabarits substitués sur l'hôte dans un fichier temporaire privé
    (`umask 077`, effacé en sortie), puis `kcadm.sh create partialImport` dans le conteneur Keycloak, par l'entrée standard ;
  - `kcadm` s'authentifie avec l'administrateur d'amorçage, déjà présent dans l'environnement du conteneur (ADR 0057).
- **Amorçage** : `deploiement/ovh/amorcage/demonstration.sql` ajoute les six rattachements.
- **MCD, contrat d'API** : sans objet (aucune table, aucune route).

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| A01 Contrôle d'accès | Applicable | Moindre privilège par profil ; permissions résolues côté serveur ; aucun compte de démonstration avec `integration.recevoir` | `ProfilsDemonstrationTest` |
| A02 / A07 Secrets et authentification | Applicable | Mots de passe tirés sur le serveur (`openssl`), jamais versionnés ni affichés ; protection contre la force brute du royaume conservée | `preparer-le-palier.test.mjs`, `ovh.test.mjs` |
| A05 Mauvaise configuration | Applicable | Import partiel en `SKIP` : aucun écrasement d'un compte ou d'un réglage existant | `ovh.test.mjs` |
| A03, A04, A06, A08 à A10 ; API1 à API10 | Non applicable | Aucune route ni règle d'autorisation nouvelle | — |

## Limites
- **Pas de second facteur** sur ces comptes (voir le récit MFA à venir).
- **Droits à confirmer** avec le client pour le microbiologiste, le pilote et le super-utilisateur (Q-08).
- Le fichier privé des mots de passe (hors dépôt) est à mettre à jour par l'éditeur après le déploiement :
  `grep '^PCI_DEMO_MDP_' ~/pci-dev/.env`.
- **Pilote et administration des accès** : `identite.administrer` (R sur « Administrer rôles ») permet de créer un rôle de
  n'importe quelles permissions et de l'attribuer à **un autre** compte ; seule l'auto-attribution est interdite (ADR 0037). Le pilote
  ne lit aucune donnée de patient lui-même, mais peut en ouvrir l'accès à autrui : à confirmer avec le client (Q-08).
- **Conseillère et paramètres de surveillance** : `surveillance.administrer` couvre aussi les paramètres (cycle de traitement,
  acquisition, jeu de référence), appliqués sans approbation ; seules les définitions passent par la gestionnaire. À confirmer (Q-08).
- **Compte supprimé recréé** : l'import partiel recrée au déploiement suivant un compte supprimé à la console, et `ROLES_RATTRAPES`
  rend les rôles retirés à la main. Révoquer = désactiver le compte (`enabled=false`, conservé), jamais le supprimer (ADR 0061).
- `kcadm` reçoit le mot de passe de l'administrateur d'amorçage en argument : il est visible dans la liste des processus **du
  conteneur** le temps de la connexion, comme dans l'environnement de ce même conteneur (ADR 0057). La variable `KC_CLI_PASSWORD`
  de kcadm l'éviterait ; elle n'a pas été vérifiée sur Keycloak 26.8.2.

## Statut
Livré le 2026-12-09 (`fonction/st67-comptes-demo`, fusionné dans `develop`).

| Porte | Résultat |
|---|---|
| `./mvnw verify` (Checkstyle, ArchUnit, tests, JaCoCo) | 5076 tests, 0 échec ; lignes 99,96 %, branches 97,90 % ; portes par classe atteintes |
| `ProfilsDemonstrationTest` · `AmorcageDemonstrationTest` | 10/10 · 8/8, dans les deux ordres |
| `deploiement/pipeline` (`node --test`) | 106/106 ; `ovh.mjs` à 100 % ; shellcheck sans avertissement |
| E2E `st67-profils-demonstration.spec.ts` | 12/12 aux quatre largeurs ; `ecrans.spec.ts` « Connexion » 6/6 |
| Essai Keycloak 26.8.2 réel (projet jetable) | import partiel, rejeu sans effet, mot de passe modifié conservé |

Non exécutés (fin de semaine ou nuit) : suite E2E complète, PIT, Stryker.
