# MT-04 bis — Données de référence administrables par le tenant (ajouter, modifier, suspendre)

| Épopée | Modules | Exigences |
|---|---|---|
| Fondation multi-tenant | `referentiel` (catalogues, valeurs), client (`referentiel`) | EF-016, EF-019, C-09, ADR 0005, MT-CA-2 ; demande de l'utilisateur du 24 novembre 2026 |

## Récit
En tant qu'administrateur du tenant, je veux **ajouter, modifier et suspendre** les données de référence de mon organisation
(catalogues et leurs valeurs, qui alimentent toutes les listes de choix de la plateforme) depuis l'espace d'administration, afin
de faire évoluer ces listes sans intervention de l'éditeur et sans perdre l'historique des données qui les référencent.

## Validation au regard du besoin
- Demande du 24 novembre 2026 : « Dans l'espace admin de chaque tenant, configurer les données de référence et tables de
  référence (select/dropdown, etc.) : ajouter, modifier, suspendre. »
- MT-04 livre la création des catalogues et des valeurs, le **retrait définitif daté** d'une valeur et les correspondances ; la
  modification des libellés d'une valeur n'existe que par l'API (règle 4 de MT-04, écran reporté).
- EF-019 / DV-p.13 : les pratiques évoluent ; une valeur doit pouvoir être **mise de côté temporairement** (ex. un motif ou un
  agent dont l'usage est suspendu le temps d'une révision) sans être retirée de façon définitive.
- ADR 0005 : toutes les listes de choix sont des catalogues du tenant ; une valeur suspendue doit donc disparaître de **toutes**
  les listes de choix de la plateforme (alertes, précautions, surveillance, éclosions, expositions, organisation, patient) sans
  modification de ces modules.

## Écarts relevés dans le code (24 novembre 2026)
| Écart | Traitement |
|---|---|
| Les libellés d'un **catalogue** ne se modifient pas (ni API ni écran) ; le rôle SQL n'a pas le droit `UPDATE` sur `referentiel.catalogue`. | Livré : `PUT /catalogues/{id}`, droit `UPDATE (libelles)` seulement (changeset 008). |
| Aucune **suspension** réversible d'une valeur. | Livré : `POST …/valeurs/{valeurId}/suspension` et `…/reactivation`. |
| La **modification** d'une valeur (libellés, ordre) n'a pas d'écran. | Livré : modale `ModaleModificationValeur`. |
| La liste des cibles d'une correspondance (`?enVigueurLe=`) filtre sur la seule période d'effet. | Livré : le client ne propose que les valeurs `estEnVigueur` (suspendues exclues). |
| Le **remplacement** d'une correspondance n'a pas d'écran (API seulement, MT-04). | Reste : hors « données de référence » au sens de la demande (traduction de codes), à livrer avec MT-05 ou ST-01. |
| La **suppression** d'un catalogue vide ou d'une valeur jamais employée. | Reste : non demandé ; la règle « jamais supprimée » de MT-04 s'applique (Q-82 ci-dessous). |
| Les **types d'identifiant** (UI-33) s'activent et se désactivent par l'API seulement. | Reste : déjà « actif / inactif » (équivalent d'une suspension) ; écran à prévoir si le client le demande. |

## Hypothèses (le client n'a pas répondu : Q-82)
| ID | Hypothèse |
|---|---|
| H-1 | Le **code** d'un catalogue ne change jamais (il sert aux correspondances et à la résolution, règle 7 de MT-04) ; seuls ses libellés se modifient. |
| H-2 | La **suspension** est un état courant, non daté et réversible, distinct du retrait (définitif et daté). Elle ne touche ni la période d'effet ni l'historique. |
| H-3 | Une valeur suspendue n'est plus **proposée** : `estEnVigueur` vaut `false` dans toutes les vues publiées (`ValeursCatalogue`), donc les modules consommateurs la retirent de leurs listes de choix et la refusent comme nouvelle saisie, sans modification de leur code. |
| H-4 | Les **données qui la référencent déjà** (cas, précautions, installations, patients…) restent intactes : aucun traitement rétroactif, la valeur garde ses libellés et reste affichée là où elle est employée. |
| H-5 | La **résolution** des correspondances existantes n'est **pas** modifiée : une correspondance vers une valeur suspendue continue de la rendre (flux entrants ST-01, laboratoire, ADT) ; seule la **création** ou le **remplacement** d'une correspondance vers une valeur suspendue est refusé. |
| H-6 | Le filtre `enVigueurLe` de l'historique reste fondé sur la seule **période d'effet** (la suspension n'étant pas datée, elle ne peut répondre à « en vigueur à telle date passée ») ; chaque élément porte `estSuspendue`. |
| H-7 | Une valeur **retirée** (y compris dont le retrait est programmé à une date future) ne se suspend ni ne se réactive (422 `referentiel.valeur.retiree`) ; une valeur suspendue peut être retirée et reste alors affichée « Hors vigueur », sans action de suspension ni de réactivation. |
| H-8 | Suspendre, réactiver et modifier relèvent de la permission `referentiel.administrer` et sont journalisés comme modifications de configuration (MT-05), sans cycle d'approbation (faible criticité, comme MT-04). |

## Règles vérifiables
1. `PUT /api/v1/referentiels/catalogues/{id}` remplace les libellés du catalogue (fr-CA obligatoire, 1 à 120 caractères chacun,
   règle 1 de MT-04) ; le code et l'identifiant sont inchangés ; catalogue inconnu ou d'un autre tenant → 404
   `referentiel.catalogue.introuvable`.
2. `POST …/catalogues/{id}/valeurs/{valeurId}/suspension` suspend une valeur active ; déjà suspendue → 422
   `referentiel.valeur.deja-suspendue` ; retirée → 422 `referentiel.valeur.retiree`.
3. `POST …/catalogues/{id}/valeurs/{valeurId}/reactivation` réactive une valeur suspendue ; non suspendue → 422
   `referentiel.valeur.non-suspendue` ; retirée → 422 `referentiel.valeur.retiree`.
4. Valeur inconnue, d'un autre catalogue ou d'un autre tenant → 404 `referentiel.valeur.introuvable`.
5. Vues : `estEnVigueur` = période en vigueur au jour **et** non suspendue ; `estSuspendue` exposé dans la liste des valeurs.
6. Une valeur suspendue n'est pas acceptée comme cible d'une nouvelle correspondance ou d'un remplacement (400 sur `valeurId`,
   `referentiel.correspondance.cible-invalide`) ; la résolution des correspondances existantes est inchangée (H-5).
7. Permissions : `referentiel.administrer` pour les trois opérations (refus par défaut, 403) ; tenant du jeton (RLS).
8. Journal de configuration : `referentiel.catalogue.modifier`, `referentiel.valeur.suspendre`, `referentiel.valeur.reactiver`.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** le catalogue « type-precaution », **lorsque** l'administrateur modifie ses libellés en « Précautions additionnelles », **alors** la liste des catalogues affiche le nouveau libellé et le code est inchangé. |
| CA-2 | **Étant donné** des libellés sans français, **lorsque** la modification est enregistrée, **alors** elle est refusée sur le champ `libelles` (400) et le refus est affiché sous le champ. |
| CA-3 | **Étant donné** la valeur « CONTACT » en vigueur, **lorsque** l'administrateur la suspend, **alors** elle est affichée « Suspendue », n'est plus proposée dans les listes de choix (`estEnVigueur = false`) et n'est plus acceptée comme cible d'une nouvelle correspondance (400 sur `valeurId`). |
| CA-4 | **Étant donné** une correspondance existante vers une valeur ensuite suspendue, **lorsqu'on** résout son code source, **alors** la valeur est toujours rendue. |
| CA-5 | **Étant donné** une valeur suspendue, **lorsque** l'administrateur la réactive, **alors** elle est de nouveau « En vigueur » et proposée. |
| CA-6 | **Étant donné** une valeur déjà suspendue (resp. active, resp. retirée), **lorsqu'on** la suspend (resp. la réactive, resp. la suspend), **alors** la réponse est 422 `referentiel.valeur.deja-suspendue` (resp. `non-suspendue`, `retiree`) et le refus est expliqué à l'écran. |
| CA-7 | **Étant donné** la valeur « CONTACT », **lorsque** l'administrateur modifie son libellé et son ordre dans la modale, **alors** la liste des valeurs les affiche ; le code est inchangé. |
| CA-8 | **Étant donné** un catalogue du tenant A, **lorsqu'un** administrateur de B le modifie ou suspend l'une de ses valeurs, **alors** la réponse est 404. |
| CA-9 | **Étant donné** un utilisateur sans `referentiel.administrer`, **lorsqu'il** modifie un catalogue, suspend ou réactive une valeur, **alors** la réponse est 403. |

## Conception
- Domaine : `Catalogue.renommer(Libelles)` (agrégat immuable, rend un nouveau catalogue) ; `ValeurCatalogue.suspendre()` /
  `reactiver()` sur l'objet valeur `Disponibilite` (`PROPOSEE`, `SUSPENDUE`) ; `correspondre` refuse une cible suspendue ;
  exceptions `ValeurDejaSuspendue`, `ValeurNonSuspendue` (422) ; `ValeurRetiree` réutilisée.
- Port : `CatalogueRepository.mettreAJour(Catalogue)` ; `ValeurCatalogueRepository.mettreAJour` persiste `est_suspendue`.
- Application : `ModifierCatalogueCommande` / `…Gestionnaire`, `SuspendreValeurCatalogueCommande` / `…Gestionnaire`,
  `ReactiverValeurCatalogueCommande` / `…Gestionnaire`, tous `@ModificationConfiguration`.
- Vue : `ValeurCatalogueVue.estSuspendue` ; `estEnVigueur` calculé en SQL (`… AND NOT v.est_suspendue`).
- MCD : l'attribut `est_actif` prévu sur `VALEUR_CATALOGUE` ([MCD §2](../../03_architecture/03_mcd_global.md)) devient
  `est_suspendue` : la polarité « suspendue » permet une colonne `NOT NULL DEFAULT false` sans réécrire les valeurs existantes et
  évite la confusion avec la période d'effet (une valeur « inactive » pourrait être lue comme retirée). MCD mis à jour.
- Concurrence : suspension, réactivation et modification se font sans verrou optimiste (« dernier écrit gagne ») ; deux
  suspensions simultanées aboutissent au même état (la seconde, si elle lit l'état déjà écrit, est refusée en 422).
- Liquibase : changeset `pci:referentiel:008-suspension-valeur-libelles-catalogue` (colonne `est_suspendue NOT NULL DEFAULT
  false`, `GRANT UPDATE (libelles) ON referentiel.catalogue`) ; aucun changeset publié n'est modifié.
- API : `PUT /api/v1/referentiels/catalogues/{id}`, `POST …/valeurs/{valeurId}/suspension`, `POST …/valeurs/{valeurId}/reactivation`
  (204) ; `ValeurCatalogueReponse.estSuspendue`.
- Client : `ModaleModificationCatalogue`, `ModaleModificationValeur`, `ModaleDisponibiliteValeur` (confirmation de suspension ou de
  réactivation, refus expliqué) ; état « Suspendue » en texte dans le tableau des valeurs ; actions qui nomment le catalogue ou la
  valeur (noms accessibles distincts) ; maquette [UI-76](../../07_maquettes_UI/svg/UI-76_donnees_de_reference_administrables.svg).

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 objet | Applicable | Tenant du jeton, RLS, valeur filtrée par catalogue, 404 | CA-8 |
| API3 propriétés | Applicable | DTO explicites ; le code d'un catalogue n'est pas modifiable (droit SQL sur la seule colonne `libelles`) | `CatalogueControllerTest` |
| API5 fonction | Applicable | `referentiel.administrer`, refus par défaut | CA-9, `matrice-acces.json` |
| Injection | Applicable | SQL paramétré, libellés JSONB par Jackson | Tests d'intégration |
| API2 authentification | Applicable (inchangé) | Jeton du tenant inscrit et actif, permissions résolues côté serveur (MT-07) | Tests de contrôleur (jeton) |
| API8 configuration | Applicable | Routes déclarées dans `ReglesAccesReferentiel`, tout le reste `denyAll` ; droit SQL minimal (`UPDATE (libelles)`) | `matrice-acces.json`, `pentest` |
| API9 inventaire | Applicable | OpenAPI régénérée (3 opérations), matrice d'accès et SLO mis à jour | `ContratApiDocumentationTest` |
| A02 cryptographie | Non applicable | Aucune donnée de santé ni identifiant : libellés de configuration seulement | — |
| API4, API6, API7, API10 | Non applicable | Aucune liste nouvelle, aucun flux sensible, aucun appel sortant | — |

## Plan de tests
| Critère | Unitaire | Intégration | E2E |
|---|---|---|---|
| CA-1, CA-2 | `SuspensionValeurTest` (renommer), `CommandesDonneesReferenceTest`, `PageCatalogues.test.tsx` | `DonneesReferenceControllerTest`, contrat `CataloguesContrat` (doublure **et** PostgreSQL) | `mt04-catalogues.spec.ts` |
| CA-3, CA-5, CA-6 | `SuspensionValeurTest`, `CommandesDonneesReferenceTest`, `Catalogue.test.ts`, `PageCatalogues.test.tsx` | `DonneesReferenceControllerTest`, `CataloguesContrat`, `ValeursCatalogueAdaptateurTest` (vue publiée) | `mt04-catalogues.spec.ts` |
| CA-4 | — | `ValeursCatalogueAdaptateurTest` (résolution d'une cible suspendue) | `mt04-catalogues.spec.ts` |
| CA-7 | `mappeurCatalogue.test.ts`, `CataloguesGatewayHttp.test.ts`, `PageCatalogues.test.tsx` | `CatalogueControllerTest` (MT-04, `PUT` d'une valeur) | `mt04-catalogues.spec.ts` |
| CA-8, CA-9 | contrats (autre tenant) | `DonneesReferenceControllerTest` (404, 403) | `mt04-catalogues.spec.ts` (404) |

Performance : les trois opérations sont ajoutées à la table SLO (« à mesurer ») ; leur ajout au plan `perf/plans/mt04.jmx` et
le tir sont reportés au prochain tir de fin de semaine (non exécutés, machine partagée).

## Reste après réponse du client (Q-82)
- Suspension **datée** ou programmée, motif de suspension, suspension par installation.
- Suppression physique d'un catalogue vide ou d'une valeur jamais employée.
- Écran de remplacement d'une correspondance et écran d'activation des types d'identifiant.
- Cycle d'approbation (brouillon → publication) des valeurs cliniques (MT-05).
