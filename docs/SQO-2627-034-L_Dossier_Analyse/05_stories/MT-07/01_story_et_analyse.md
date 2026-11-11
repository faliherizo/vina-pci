# MT-07 / ST-09 — Gérer utilisateurs, rôles, permissions et portées du tenant

| Épopée | Modules | Exigences |
|---|---|---|
| Fondation multi-tenant / Sécurité | `identite` (nouveau), `commun` (résolution des permissions), `organisation` (portée installation) | EF-014, EF-017, ENF-003, ENF-021, ADR 0007, ADR 0011 |

## Récit
En tant qu'administrateur des accès du tenant, je veux définir des rôles (ensembles de permissions), inscrire les utilisateurs
et leur attribuer des rôles pour tout le tenant ou une installation, afin que chacun n'accède qu'à ce que son travail exige —
les permissions ne venant plus du jeton mais de la configuration du tenant.

## Analyse (validation du 11 novembre 2026)
- ST-09 et MT-07 ont le même périmètre : **fusion** (fiche ST-09 renvoyée ici).
- Constats corrigés :
  - le CA-2 de ST-09 portait sur des « cas » (ST-02, pas encore livré) : il porte ici sur les **installations** (MT-03) ;
  - l'amorçage manquait : l'**administrateur initial** désigné à MT-01 reçoit les permissions d'administration des accès
    (`identite.*`) et **seulement** elles — il s'attribue ensuite des rôles cliniques s'il y a lieu (séparation des tâches).
- Les **permissions** sont définies par le code (chaque module les déclare avec ses règles d'accès) ; les **rôles** sont des
  données du tenant (ADR 0007). Le jeton n'apporte plus que l'identité (`sub`) et le tenant ; la revendication `permissions`
  d'un jeton de tenant est **ignorée** (elle reste celle d'un jeton de plateforme, ADR 0011).
- Persistance : **Spring Data JPA (Hibernate 7)** ([ADR 0009](../../../adr/0009-spring-data-jpa-pour-les-nouveaux-adaptateurs.md)).
- Hors périmètre : délégation temporaire, approbation des attributions, synchronisation avec l'annuaire (Q à poser), écran de
  l'historique d'accès (MT-09).

## Règles métier vérifiables
1. Un rôle a un code unique dans le tenant (`[a-z0-9][a-z0-9-]{1,39}`), un nom (2 à 100) et au moins une permission ; chaque
   permission est **connue du logiciel** et n'est jamais `plateforme.*` (400 sinon).
2. Un utilisateur est identifié par son **sujet** chez le fournisseur d'identité (unique dans le tenant) et porte un nom
   affiché (2 à 150) ; il est actif ou désactivé ; un utilisateur désactivé n'a **aucune** permission.
3. Une attribution relie un utilisateur à un rôle avec une **portée** : tout le tenant, ou une installation **active** du tenant
   (400 sinon) ; une même attribution n'existe qu'une fois (409).
4. Permissions effectives d'une requête = union des rôles attribués à l'utilisateur actif (toutes portées confondues) ; s'il
   est l'administrateur initial du tenant : plus `identite.lire` et `identite.administrer`. Révocation ou désactivation : effet
   à la **requête suivante** (aucun cache).
5. Une permission détenue **seulement** sur des installations limite les données d'installations : liste filtrée, unités et
   fermeture d'une autre installation → 404.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un rôle « Conseillère PCI » sans `patient.identifiant.demasquer`, **lorsqu'un** utilisateur de ce rôle demande un démasquage, **alors** la réponse est 403. |
| CA-2 | **Étant donné** une attribution de `organisation.lire` limitée à l'Hôpital de Hull, **lorsque** l'utilisateur liste les installations, **alors** seule Hull est retournée ; les unités de Gatineau répondent 404. |
| CA-3 | **Étant donné** un jeton du tenant A, **lorsqu'il** appelle une route avec l'identifiant d'un rôle de B, **alors** la réponse est 404. |
| CA-4 | **Étant donné** un administrateur des accès, **lorsqu'il** révoque une attribution (ou désactive l'utilisateur), **alors** la requête suivante de l'utilisateur est refusée (403). |
| CA-5 | **Étant donné** l'administrateur initial d'un tenant neuf, **lorsqu'il** crée un rôle et se l'attribue, **alors** il obtient ces permissions ; avant cela, il n'accède à aucune route clinique. |
| CA-6 | **Étant donné** un rôle portant une permission inconnue ou `plateforme.*`, **lorsqu'il** est créé, **alors** la réponse est 400 sur `permissions`. |
| CA-T | **Étant donné** un second tenant configuré différemment, **alors** aucun rôle, utilisateur ni attribution n'est partagé (MT-CA-1, MT-CA-2). |

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 objet | Applicable | Tenant du jeton, RLS forcée, requêtes dérivées filtrées par `locataireId`, autre tenant → 404 | CA-3, CA-T |
| API5 fonction | Applicable | Permissions résolues côté serveur ; refus par défaut ; `plateforme.*` interdit dans un rôle | CA-1, CA-6 |
| API2 authentification | Applicable | Utilisateur inconnu ou désactivé : aucune permission | CA-4 |
| API3 propriétés | Applicable | DTO explicites | Contrôleurs |
| API4 ressources | Applicable | Listes paginées (≤ 100) ou bornées (rôles ≤ 200) | Contrôleurs |

## Plan de tests
| Critère | Unitaire | Intégration | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-4, CA-5 | `IdentiteDomaineTest`, `CommandesIdentiteTest` | `AccesControllerTest` (révocation, désactivation, administrateur initial) | `mt07-acces.spec.ts` (`donnees/mt07-acces.json`) | `plans/mt07.jmx` (fin de semaine) : résolution des permissions par requête (L1) |
| CA-2 | `PorteeUtilisateurTest` | `InstallationControllerTest` (portée installation) | idem | — |
| CA-3, CA-T | contrat `IdentiteRepositoryContrat` (doublure **et** PostgreSQL) | `AccesControllerTest` | idem | — |
| CA-6 | `IdentiteDomaineTest` | `AccesControllerTest` | — | — |

Écran : `PageAcces` (rôles, utilisateurs, attributions en modales `<dialog>`), maquette
[UI-27](../../07_maquettes_UI/svg/UI-27_cr_ation_dition_d_un_utilisateur_et_ses_acc_s.svg) et [UI-14](../../07_maquettes_UI/svg/UI-14_14_utilisateurs_roles_acces.svg) (existantes), entrée dans `e2e/donnees/ecrans.json`.

## Portée tenant
Exécutée dans le tenant du jeton ; rôles, utilisateurs et attributions sont des données du tenant ; seules les permissions sont
définies par le logiciel.
