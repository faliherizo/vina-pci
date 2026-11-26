# MT-04 — Administrer les catalogues et les correspondances de codes du tenant

| Épopée | Modules | Exigences |
|---|---|---|
| Fondation multi-tenant | `referentiel` (catalogues, correspondances), `organisation` (type d'installation) | EF-016, EF-019, C-09, ADR 0005, MT-CA-2, Q-34 |

## Récit
En tant qu'administrateur du tenant, je veux tenir les **listes de valeurs** de mon organisation (types d'installation, types de
précaution, pathogènes, motifs…) et les **correspondances** entre les codes reçus des systèmes sources et ces valeurs, afin que
les surveillances (ST-01, ST-03, ST-04) consomment des valeurs du tenant — sans qu'aucune liste ne soit codée dans le logiciel.

## Analyse
- Sources : le Devis exige des pratiques uniformisées (EF-016) qui évoluent (EF-019, DV-p.13) ; les systèmes sources (EF-012)
  emploient leurs propres codes (Q-34 : codes locaux, LOINC, SNOMED CT ?). Le MCD prévoit `CATALOGUE`, `VALEUR_CATALOGUE`,
  `CORRESPONDANCE_CODE` ([MCD §2](../../03_architecture/03_mcd_global.md)) et l'[ADR 0005](../../../adr/0005-configuration-dynamique-par-catalogues.md)
  le catalogue générique.
- Existant : `referentiel` porte le seul référentiel typé (types d'identifiant). MT-03 a reporté le **type d'installation** ici.
- Écarts tranchés pour cette story :
  - Le **connecteur** (MCD : `connecteur_id`) n'existe pas avant ST-01 : la correspondance porte un **code de système source**
    (`SIL-P`, `ECLINIBASE`…), qui deviendra une référence au connecteur à ST-01 sans changer la règle de collision.
  - Le **cycle d'approbation** (brouillon → publication) relève de MT-05. Les catalogues sont ici de **faible criticité** :
    publication directe ([source unique §6](../../03_architecture/07_architecture_multitenant_parametrage.md)). Les valeurs
    cliniques (pathogènes, définitions) passeront par MT-05.
  - **Aucun nom de catalogue n'est figé** : le tenant **désigne** lequel de ses catalogues fournit les types d'installation
    (paramètre de structure, décision de l'utilisateur du 10 novembre 2026). Le logiciel ne connaît que la notion de « catalogue
    des types d'installation du tenant ». Le gabarit d'amorçage (MT-01) proposera une désignation ; le contexte `demo` la simule.
- Hors périmètre : import en masse de correspondances (ST-01), héritage plateforme → tenant (MT-01), journal des modifications
  de configuration (MT-05), alias multiples d'une valeur.

## Règles métier vérifiables
1. Un catalogue a un code unique dans le tenant (`[a-z0-9][a-z0-9-]{0,39}`) et des libellés : fr-CA obligatoire, autres langues
   actives facultatives (1 à 120 caractères chacun, règle commune aux libellés du référentiel).
2. Une valeur a un code unique **dans son catalogue** (`[A-Z0-9][A-Z0-9_.-]{0,39}`), des libellés (même règle), un ordre
   d'affichage (0 à 9 999) et une période d'effet `[effetDu, effetAu[` ; `effetDu` vaut la date du jour si omise.
3. Une valeur n'est **jamais supprimée** (les résultats calculés la référencent) : on la **retire** à une date ≥ `effetDu` ;
   une valeur retirée ne se retire pas une seconde fois (422 `referentiel.valeur.retiree`).
4. Les libellés et l'ordre d'une valeur se modifient sans changer son code ni son identifiant.
5. Une correspondance relie (système source, catalogue, code source) à une valeur **du même catalogue, en vigueur** ; il n'existe
   au plus qu'une correspondance en vigueur par triplet (409 `referentiel.correspondance.collision`).
6. Remplacer une correspondance la **ferme** et en crée une nouvelle : l'historique reste consultable (date d'effet).
7. La **résolution** d'un code source à une date rend la valeur cible, ou « sans correspondance » (jamais d'erreur) : ST-01
   placera le message en exception (UI-23).
8. Le tenant **désigne** (ou retire) le catalogue de ses types d'installation : un catalogue d'un autre tenant ou inconnu est
   refusé (400 sur `catalogueTypesInstallationId`). Une installation peut porter un **type** : une valeur en vigueur du catalogue
   désigné, sinon 400 sur `typeId` ; sans désignation, aucun type n'est proposé.
9. Listes : catalogues bornés (≤ 200) ; valeurs et correspondances **paginées côté serveur** (taille ≤ 100).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un administrateur, **lorsqu'il** crée le catalogue « type-precaution » puis la valeur « CONTACT — Précautions contact », **alors** elle apparaît en vigueur dans les valeurs du catalogue. |
| CA-2 | **Étant donné** la valeur « CONTACT » déjà présente dans le catalogue, **lorsqu'il** la recrée, **alors** la réponse est 409 `referentiel.valeur.code-deja-utilise` ; le même code dans un autre catalogue est accepté. |
| CA-3 | **Étant donné** une valeur retirée au 2026-01-01, **lorsqu'on** liste les valeurs en vigueur le 2026-06-01, **alors** elle n'y figure pas, mais elle figure dans l'historique ; la retirer à nouveau donne 422. |
| CA-4 | **Étant donné** la correspondance (SIL-P, pathogene, « MRSA ») → SARM, **lorsqu'on** résout « MRSA » de SIL-P, **alors** on obtient SARM ; un code inconnu donne « sans correspondance ». |
| CA-5 | **Étant donné** une correspondance en vigueur pour (SIL-P, pathogene, « MRSA »), **lorsqu'il** en crée une seconde, **alors** la réponse est 409 `referentiel.correspondance.collision` ; après remplacement, la résolution rend la nouvelle cible et l'ancienne reste dans l'historique. |
| CA-6 | **Étant donné** une valeur d'un autre catalogue ou retirée, **lorsqu'il** en fait la cible d'une correspondance, **alors** la réponse est 400 sur `valeurId`. |
| CA-7 | **Étant donné** un catalogue de nom quelconque que l'administrateur a désigné comme catalogue des types d'installation, **lorsqu'il** crée une installation avec un type en vigueur, **alors** le type apparaît dans la liste ; un type inconnu ou retiré donne 400 sur `typeId` (`organisation.installation.type-inconnu`) ; désigner le catalogue d'un autre tenant donne 400 (`organisation.parametres.catalogue-inconnu`). |
| CA-8 | **Étant donné** un catalogue du tenant A, **lorsqu'un** utilisateur de B le lit, y ajoute une valeur ou résout un code, **alors** la réponse est 404 (ou « sans correspondance » pour la résolution). |
| CA-9 | **Étant donné** un utilisateur sans `referentiel.administrer`, **lorsqu'il** crée un catalogue, une valeur ou une correspondance, **alors** la réponse est 403. |

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 objet | Applicable | Tenant du jeton, RLS, clés composites valeur → catalogue, correspondance → valeur, 404 | CA-8 |
| API3 propriétés | Applicable | DTO explicites, aucun champ `locataireId` accepté | Tests de contrôleur |
| API4 ressources | Applicable | Pagination ≤ 100, catalogues ≤ 200, longueurs bornées | Tests de valeurs, de contrôleur |
| API5 fonction | Applicable | `referentiel.lire` / `referentiel.administrer`, refus par défaut | CA-9 |
| Injection | Applicable | SQL paramétré ; libellés en JSONB construits par Jackson, jamais concaténés | Tests d'intégration |
| API6, API7, API10 | Non applicable | Aucun flux sensible, aucun appel sortant | — |

## Plan de tests
| Critère | Unitaire | Intégration | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-2 | `ValeursCatalogueTest`, `CommandesCatalogueTest`, `PageCatalogues.test.tsx` | `CatalogueControllerTest` | `mt04-catalogues.spec.ts` (`donnees/mt04-catalogues.json`) | `plans/mt04.jmx` : catalogues, valeurs (`donnees/mt04-cibles.csv`), résolutions (`donnees/mt04-resolutions.csv`) |
| CA-2, CA-5 | contrat `CataloguesContrat` (doublure **et** PostgreSQL) | idem | idem | — |
| CA-3 | `CataloguesEntitesTest`, `ValeursCatalogueTest` (période d'effet) | `CatalogueControllerTest` | idem | retrait |
| CA-4, CA-5, CA-6 | `CommandesCatalogueTest`, `CataloguesEntitesTest` | `CorrespondanceControllerTest` | idem | résolution (chemin chaud de ST-01), création, remplacement |
| CA-7 | `CommandesOrganisationTest`, `ParametresOrganisationTest`, `OrganisationDomaineTest`, contrat `ParametresOrganisationContrat`, `PageInstallations.test.tsx` | `InstallationControllerTest` (désignation, autre tenant, retrait) | `mt04-catalogues.spec.ts` (type) | `GET /installations/types`, `GET`/`POST /installations/parametres` |
| CA-8 | contrats (autre tenant → vide) | contrôleurs (lecture, ajout, résolution) | idem (API) | — |
| CA-9 | — | contrôleurs (403) | — | — |

Écrans : `PageCatalogues` (modales `ModaleNouveauCatalogue`, `ModaleValeurs`, `ModaleRetraitValeur`, `ModaleCorrespondances`)
et liste « Type d'installation » de `ModaleNouvelleInstallation` ; maquette
[UI-34](../../07_maquettes_UI/svg/UI-34_catalogues_et_correspondances.svg) (déclinaison de
[UI-13](../../07_maquettes_UI/svg/UI-13_13_regles_et_referentiels.svg) et
[UI-29](../../07_maquettes_UI/svg/UI-29_configuration_d_un_connecteur_et_des_mappings.svg)), entrée dans `e2e/donnees/ecrans.json`.
La modification des libellés (règle 4) et le **remplacement** d'une correspondance (règle 6) sont livrés par l'API seulement
(comme l'activation des types d'identifiant de UI-33) ; la modification des libellés a son écran depuis [MT-04 bis](../MT-04-bis/01_story_et_analyse.md) (UI-76).

## Portée tenant
Exécutée dans le tenant du jeton ; aucun catalogue, aucune valeur ni aucun **nom** de catalogue n'est défini par le logiciel :
le rôle d'un catalogue (types d'installation) est une désignation du tenant ([source unique](../../03_architecture/07_architecture_multitenant_parametrage.md)).
