# ST-69 — Gestion des rôles : droits par fonctionnalité, redéfinition et retrait

| Épopée | Modules | Exigences |
|---|---|---|
| Administration du tenant | `identite` (serveur et client) | MT-07, MT-05, ADR 0007, ADR 0013, ADR 0037, ADR 0062 |

## Récit
En tant qu'administrateur des accès d'une organisation, je veux voir les droits de chaque rôle, regroupés par fonctionnalité et
libellés en clair, puis les modifier. Je veux aussi retirer un rôle devenu inutile. Je peux ainsi adapter les profils
(conseillère, gestionnaire, pilote…) aux besoins d'accès de mon organisation, sans intervention de l'éditeur.

## Validation au regard du besoin
- Demande du 10 décembre 2026 : « dans l'espace admin, on peut changer les accès / gérer les rôles, administrer quelles
  fonctionnalités un rôle/profil a accès dans le projet. »
- État avant ce récit (MT-07) : la page « Accès et rôles » permet de créer un rôle en cochant des **codes bruts**
  (`surveillance.lire`), puis de l'attribuer. Un rôle ne peut ensuite ni être modifié ni être retiré.
- Les rôles sont des **données du tenant** et les permissions sont **définies par le logiciel** (ADR 0007). Ce récit ne change
  pas ce partage. Il ajoute la redéfinition et le retrait d'un rôle, et la présentation des permissions par fonctionnalité.
- La gestion des modules offerts à un tenant relève de la console de l'éditeur (ST-65), pas de ce récit.
- Vocabulaire : « redéfinir » (domaine, ADR, glossaire) et « modifier » (commande, route, écran) désignent le même geste. Le
  libellé « Modifier » est celui que l'utilisateur comprend.

## Critères d'acceptation
| # | Critère | Test |
|---|---|---|
| CA-1 | Les permissions proposées sont regroupées par fonctionnalité (module) et libellées en clair, en français et en anglais. Le code reste affiché et décrit la case | `regroupementPermissions.test.ts` ; `PageAcces.test.tsx` (« regroupe les permissions par fonctionnalité… ») ; E2E `st69-gestion-roles.spec.ts` (« chaque permission proposée porte un libellé en clair… ») |
| CA-2 | L'administrateur modifie le nom et les permissions d'un rôle. Le code est immuable. L'effet est immédiat pour les détenteurs, les permissions étant résolues à chaque requête (MT-07) : un droit ajouté est accordé et un droit ôté est refusé | `GestionRolesTest` ; `AccesControllerTest` (`doitRedefinirLeNomEtLesPermissionsDUnRole`, `doitAppliquerLesDroitsRedefinisALaRequeteSuivanteDuDetenteur`, `doitRetirerAuDetenteurLesDroitsOtesDuRole`) ; `PageAcces.test.tsx` ; E2E |
| CA-3 | Un administrateur ne modifie pas un rôle qu'il détient lui-même (séparation des pouvoirs, ADR 0062) : 422 `identite.role.detenu-par-le-demandeur` | `PolitiqueRedefinitionRoleTest` ; `GestionRolesTest` ; `AccesControllerTest` (`doitRefuserQueLeDetenteurRedefinisseSonPropreRole`) ; `PageAcces.test.tsx` |
| CA-4 | Un rôle encore attribué ne se retire pas : 409 `identite.role.encore-attribue`. Un rôle sans attribution se retire, après confirmation | `GestionRolesTest` ; contrat `IdentiteRepositoryContrat` ; `AccesControllerTest` ; `PageAcces.test.tsx` ; E2E |
| CA-5 | Les règles de champ de la création s'appliquent à la modification : nom valide, au moins une permission, aucune permission `plateforme.*`, permission connue du logiciel | `GestionRolesTest` (règles partagées par `ChampsRoleValidator`) |
| CA-6 | Rôle d'un autre tenant ou inexistant : 404 `identite.role.introuvable`, en redéfinition comme en retrait. Sans `identite.administrer` : 403 | `AccesControllerTest` (`doitRefuserDeRedefinirUnRoleDUnAutreTenant`, `doitRefuserDeRetirerUnRoleDUnAutreTenant`, `doitRefuserLeRetraitDUnRoleInconnu`, `doitRefuserUneRedefinitionSansPermissionDAdministrer`) ; `IdentiteAdaptateursTest` |
| CA-7 | Chaque redéfinition et chaque retrait sont consignés au journal de configuration (MT-05, ADR 0013), dans la même transaction | `GestionRolesTest` (`doitConsignerLaModification…`, `doitConsignerLeRetrait…`) |
| CA-8 | L'écran est accessible : axe-core à 0 dans chaque état (liste, modale de modification, confirmation de retrait, erreur). Aucun débordement aux quatre largeurs, cibles ≥ 44 px | `PageAcces.test.tsx` (`violations`) ; E2E `st69-gestion-roles.spec.ts` et `ecrans.spec.ts`, aux quatre largeurs |

## Contrat d'API
Les deux routes exigent `identite.administrer` (`ReglesAccesIdentite`). Le tenant est celui du jeton.

| Route | Corps | Réponses |
|---|---|---|
| `PUT /api/v1/acces/roles/{id}` | `{ "nom": "Pilote applicatif", "permissions": ["organisation.lire", "referentiel.lire"] }` | **204** ; **400** `commun.validation.invalide` avec `erreurs[]` (`nom` : `identite.role.nom-invalide` ; `permissions` : `identite.role.permissions-invalides` ou `identite.role.permission-inconnue`) ; **403** sans la permission ; **404** `identite.role.introuvable` ; **422** `identite.role.detenu-par-le-demandeur` |
| `POST /api/v1/acces/roles/{id}/retrait` | `{}` | **204** ; **403** ; **404** `identite.role.introuvable` ; **409** `identite.role.encore-attribue` |

Les erreurs suivent la RFC 9457 avec un `code` stable. `GET /api/v1/acces/permissions` est inchangé : les libellés et le
regroupement relèvent du client.

## Conception
- **Domaine** : `Role.redefinir(nom, permissions)` rend un nouveau rôle (record immuable, code et tenant conservés).
  `PolitiqueRedefinitionRole` refuse la modification d'un rôle détenu par le demandeur. Le retrait exige qu'aucune
  attribution ne désigne le rôle, donc que personne ne le détienne. Exceptions : `RoleIntrouvable` (404),
  `RoleDetenuParLeDemandeur` (422), `RoleEncoreAttribue` (409).
- **Application** : `ModifierRoleGestionnaire` (via `ModifierRoleValidator`) et `RetirerRoleGestionnaire`, annotés
  `@ModificationConfiguration` (`identite.role.modifier`, `identite.role.retirer`, objet `role`). `ChampsRoleValidator` porte les règles
  de champ communes à `CreerRoleValidator` et `ModifierRoleValidator`.
- **Ports** : `RoleRepository.mettreAJour` (404 si absent) et `retirer` (409 si encore attribué) ;
  `AttributionRepository.estAttribue(locataire, role)` et `estDetenuPar(locataire, role, SujetUtilisateur)`. La suite de
  contrat `IdentiteRepositoryContrat` s'exécute contre la doublure `IdentiteMemoire` et contre les adaptateurs JPA.
- **Persistance** : JPQL standard (`CASE WHEN COUNT…`, jointure par deux variables), `PorteeLocataire` avant chaque appel.
  `RoleJpa.redefinir` réécrit le nom et la collection des permissions sur l'entité suivie. Au retrait, une attribution
  concurrente est tranchée par la clé étrangère `attribution_role_fk`. `ViolationCleEtrangere` (module `commun`) la reconnaît
  sur PostgreSQL, SQL Server et Oracle, et l'adaptateur la traduit en 409.
- **API** : `RedefinitionRoleController` (`/api/v1/acces/roles/{id}`) et `RoleRedefiniDemande` (`nom`, `permissions` ; le code
  n'est pas modifiable).
- **Client** : la règle `regrouperParFonctionnalite` (domaine client) groupe par préfixe de code. `ChoixPermissions` affiche un
  `<fieldset>` par fonctionnalité dans le groupe « Permissions accordées » ; chaque case est nommée par son libellé et décrite
  par son code (`aria-describedby`). `ModaleNouveauRole` et `ModaleModifierRole` partagent ce composant. `ModaleRetirerRole`
  confirme le retrait. `ListeRoles` montre, pour chaque rôle, le nom, le code, le nombre de droits et de fonctionnalités, et les
  boutons « Modifier le rôle … » et « Retirer le rôle … ». Libellés : `identite.fonctionnalites.*` et
  `identite.permissions.*` (fr-CA, en-CA).

## Séquences

**Nominale — redéfinition :**
```mermaid
sequenceDiagram
  actor A as Administrateur des accès
  participant C as Client (PageAcces)
  participant R as RedefinitionRoleController
  participant G as ModifierRoleGestionnaire
  participant V as ModifierRoleValidator
  participant B as Base (RLS forcée)
  participant J as Journal de configuration
  A->>C: « Modifier le rôle … » (cases cochées d'après le rôle)
  A->>C: nom, permissions, « Enregistrer les modifications »
  C->>R: PUT /api/v1/acces/roles/{id}
  R->>G: ModifierRoleCommande (tenant et sujet du jeton)
  G->>V: valider
  V->>B: charger le rôle (PorteeLocataire) ; estDetenuPar(sujet)
  V->>V: PolitiqueRedefinitionRole ; ChampsRoleValidator (nom, permissions connues)
  G->>B: mettreAJour (UPDATE nom ; permissions réécrites)
  G->>J: identite.role.modifier (même transaction)
  R-->>C: 204 ; les rôles du tenant sont relus
  Note over B: requête suivante d'un détenteur : permissions résolues à nouveau (MT-07)
```

**Nominale — retrait :** « Retirer le rôle … », puis confirmation dans la modale. Ensuite `POST …/retrait`, contrôle
`estAttribue`, suppression du rôle et de ses permissions, entrée `identite.role.retirer` au journal, et réponse 204.

**Erreurs :**
| Cas | Réponse | Affichage |
|---|---|---|
| Le demandeur détient le rôle | 422 `identite.role.detenu-par-le-demandeur` | Alerte dans la modale : « Vous détenez ce rôle : une autre personne doit le modifier. » |
| Aucune case cochée, permission inconnue | 400, champ `permissions` | Message sous le groupe, relié par `aria-describedby` |
| Rôle encore attribué | 409 `identite.role.encore-attribue` | Alerte dans la modale de confirmation |
| Attribution concurrente au retrait | Violation de `attribution_role_fk`, traduite en 409 | Même alerte |
| Rôle d'un autre tenant ou retiré entre-temps | 404 `identite.role.introuvable` | Alerte |
| Lecture des permissions en échec | — | Alerte dans la modale ; bouton d'enregistrement désactivé |

## Modèle de données local
Aucune table nouvelle (MCD global : `ROLE`, `PERMISSION_ROLE`, `ATTRIBUTION`). Le changeset `pci:identite:005-redefinition-role` :
- accorde au rôle applicatif `UPDATE (nom)` sur `identite.role`. Le code et le tenant restent immuables, en base comme dans
  l'entité (`updatable = false`) ;
- accorde `DELETE` sur `identite.role` et `identite.permission_role` ;
- crée l'index `attribution_role_ix (locataire_id, role_id)`. Il sert « ce rôle est-il attribué ? », « le demandeur le
  détient-il ? » et la vérification de la clé étrangère au retrait.

La RLS forcée du changeset 002 couvre ces nouvelles commandes.

## Grille OWASP API Top 10 (2023)
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 Autorisation au niveau de l'objet | Applicable | Rôle chargé dans le tenant du jeton (`PorteeLocataire`, RLS forcée) ; autre tenant → 404 | `AccesControllerTest`, `IdentiteAdaptateursTest` |
| API2 Authentification | Applicable | Jeton de tenant inscrit et actif ; aucune route anonyme | Chaîne de sécurité commune ; `pentest/donnees/matrice-acces.json` |
| API3 Autorisation au niveau des propriétés | Applicable | Le corps ne porte que `nom` et `permissions` ; le code n'est pas modifiable (DTO et `GRANT UPDATE (nom)`) | `AccesControllerTest`, `GestionRolesTest` |
| API4 Consommation de ressources | Applicable | Permissions bornées au catalogue du logiciel ; nom borné à 100 caractères ; index sur les attributions | `GestionRolesTest` ; plan `perf/plans/mt07.jmx` |
| API5 Autorisation au niveau des fonctions | Applicable | Routes déclarées dans `ReglesAccesIdentite` avec `identite.administrer` ; le reste est `denyAll` | `AccesControllerTest` (403) ; `pentest/tests/09-privileges.test.ts` |
| Élévation de privilège | Applicable | Pas de modification d'un rôle détenu (ADR 0062) ; aucune permission `plateforme.*` (objet valeur et contrainte de base) | `PolitiqueRedefinitionRoleTest`, `AccesControllerTest` |
| API6 Flux métier sensibles | Applicable | Retrait refusé tant qu'une attribution existe ; journalisation de chaque geste | `GestionRolesTest`, `IdentiteRepositoryContrat` |
| API7 SSRF | Non applicable | Aucun appel sortant | — |
| API8 Configuration de sécurité | Applicable | Erreurs RFC 9457 à code stable, sans renseignement personnel | `AccesControllerTest` |
| API9 Inventaire | Applicable | OpenAPI régénérée ; matrice d'accès du pentest à jour | `ContratApiDocumentationTest` ; `pentest/donnees/matrice-acces.json` |
| API10 Consommation d'API tierces | Non applicable | Aucune API tierce | — |
| Injection | Applicable | JPQL paramétré ; aucune concaténation | `IdentiteAdaptateursTest` |

## Plan de tests
| Niveau | Essai |
|---|---|
| Domaine (100 %) | `PolitiqueRedefinitionRoleTest` (politique et `Role.redefinir`) |
| Application | `GestionRolesTest`, `CommandesIdentiteTest` (création, règles partagées), sur la doublure `IdentiteMemoire` |
| **Contrats de port** | `IdentiteRepositoryContrat` exécuté contre `IdentiteMemoire` (`IdentiteMemoireTest`) **et** les adaptateurs JPA (`IdentiteAdaptateursTest`) |
| Infrastructure | `ViolationCleEtrangereTest` (PostgreSQL, SQL Server, Oracle, autres erreurs) |
| Intégration (Testcontainers, rôle applicatif) | `IdentiteAdaptateursTest`, `AccesControllerTest` |
| Architecture | `ArchitectureTest`, `ResidenceTest`, `ConventionsTestsTest` |
| Client | `regroupementPermissions.test.ts`, `AccesGatewayHttp.test.ts`, `PageAcces.test.tsx` (avec axe-core) |
| E2E | `st69-gestion-roles.spec.ts`, `mt07-acces.spec.ts` (libellé de case), `ecrans.spec.ts`, aux quatre largeurs |
| Performance | `perf/plans/mt07.jmx` : `PUT …/roles/{id}` et `POST …/retrait` ajoutés ; tir en fin de semaine |

## Limites
- Deux administrateurs qui détiennent chacun un rôle d'administration différent peuvent modifier le rôle de l'autre. La
  séparation des pouvoirs vise l'auto-élévation, pas la collusion ; le journal de configuration en garde la preuve.
- Un rôle encore attribué ne se retire pas : il faut d'abord retirer ses attributions, utilisateur par utilisateur.
- Les permissions proposées sont celles de tout le logiciel, et non celles des seuls modules offerts au tenant (ST-65).
- Une permission ajoutée au logiciel sans libellé s'affiche par son code ; le test de bout en bout le signale.
- Deux administrateurs qui modifient le même rôle en même temps : la dernière écriture l'emporte, et les deux sont journalisées.
- La reconnaissance des violations de clé étrangère sur SQL Server et Oracle est vérifiée par test unitaire (codes 547, 2291,
  2292), pas encore sur un moteur réel (ADR 0039).
- La maquette UI-14 ne montre pas encore les modales de modification et de retrait.

## Statut
Livré le 2026-12-10, fusionné dans `develop`.

- Serveur : 5 132 tests, dont 2 échecs de convention corrigés puis relancés en ciblé (`ResidenceTest`,
  `JournalConfigurationArchitectureTest`) ; portes JaCoCo vertes (agrégé 99,83 % lignes, 97,86 % branches ; chaque classe ≥ 96 %).
- Client : 1 423 tests, couverture 99,95 % lignes.
- E2E ciblés (`st69-gestion-roles`, `mt07-acces`, `ecrans`) : 220 tests réussis aux 4 largeurs.
- Non exécutés (cadence de nuit) : suite E2E complète, PIT, Stryker, tir JMeter `mt07`.
- Limite : maquette UI-14 sans les modales de modification et de retrait.
