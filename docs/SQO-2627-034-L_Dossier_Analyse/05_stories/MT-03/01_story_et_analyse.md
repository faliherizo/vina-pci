# MT-03 — Administrer les installations et les unités du tenant

| Épopée | Modules | Exigences |
|---|---|---|
| Fondation multi-tenant | `organisation` (nouveau), `patient` (vérification de portée) | EF-007, EF-017, C-09, ST-13 (écart) |

## Récit
En tant qu'administrateur du tenant, je veux enregistrer les installations de mon organisation et leurs unités de soins, et
fermer une installation à une date, afin que les données PCI (identifiants, séjours, cas, indicateurs) se rattachent à une
structure à jour — sans qu'aucune installation ne soit codée dans le logiciel (C-09 : la liste du Devis est une donnée).

## Analyse
- Sources : le Devis énumère 22 installations en deux phases (DV-p.4–5, p.10) et exige le suivi « par installation, secteur et
  unité » (EF-007). La liste change (nouvelles installations, DV-p.2) : elle est **administrée**, jamais codée.
- Existant : ST-13 accepte un `installationId` pour un identifiant de portée « installation » **sans le vérifier**.
- Hors périmètre (story suivante MT-04) : le **type** d'installation (hôpital, CHSLD, MDAA) est une valeur de catalogue ; il
  sera ajouté quand les catalogues existeront. Les secteurs (niveau intermédiaire) sont reportés : aucune source ne les décrit.

## Règles métier vérifiables
1. Le code d'une installation est unique dans le tenant (`[A-Z0-9][A-Z0-9_-]{0,29}`, 1 à 30 caractères ; l'interface met la saisie en majuscules) ; le nom compte 2 à 150 caractères.
2. Une installation est **active** du jour de sa création (ou de la date `activeDu` fournie) jusqu'à sa date de fermeture exclue.
3. Fermer une installation exige une date ≥ `activeDu` ; une installation fermée ne se ferme pas deux fois (422).
4. Une unité appartient à une installation **du même tenant** (clé composite) ; son code est unique dans l'installation.
5. On n'ajoute pas d'unité à une installation fermée (422).
6. Un identifiant patient de portée « installation » doit désigner une installation **existante et active** du tenant (ST-13).
7. Les listes sont des référentiels bornés (≤ 200 installations ; ≤ 200 unités par installation).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un administrateur, **lorsqu'il** crée l'installation « HGAT — Hôpital de Gatineau », **alors** elle apparaît active dans la liste. |
| CA-2 | **Étant donné** le code « HGAT » déjà utilisé dans le tenant, **lorsqu'il** le réutilise, **alors** la réponse est 409 `organisation.installation.code-deja-utilise`. |
| CA-3 | **Étant donné** une installation, **lorsqu'il** y ajoute l'unité « 4E — Médecine 4e est », **alors** elle apparaît dans les unités de l'installation. |
| CA-4 | **Étant donné** une installation fermée, **lorsqu'il** y ajoute une unité, **alors** la réponse est 422 `organisation.installation.fermee`. |
| CA-5 | **Étant donné** un type d'identifiant de portée « installation », **lorsque** je crée un patient avec une installation inconnue ou fermée, **alors** la réponse est 400 sur `identifiants[i].installation` (`patient.identifiant.installation-inconnue`). |
| CA-6 | **Étant donné** une installation du tenant A, **lorsqu'un** utilisateur de B la lit ou y ajoute une unité, **alors** la réponse est 404. |
| CA-7 | **Étant donné** un utilisateur sans `organisation.administrer`, **lorsqu'il** crée une installation, **alors** la réponse est 403. |

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 objet | Applicable | Tenant du jeton, RLS, clé composite unité → installation, 404 | CA-6 |
| API3 propriétés | Applicable | DTO explicites | Tests de contrôleur |
| API4 ressources | Applicable | Listes bornées à 200, longueurs bornées | Tests de valeurs |
| API5 fonction | Applicable | `organisation.lire` / `organisation.administrer`, refus par défaut | CA-7 |
| Injection | Applicable | SQL paramétré | Revue, tests d'intégration |
| API6, API7, API10 | Non applicable | Aucun flux sensible, aucun appel sortant | — |

## Plan de tests
| Critère | Unitaire | Intégration | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-3 | `OrganisationDomaineTest`, `CommandesOrganisationTest`, `PageInstallations.test.tsx` | `InstallationControllerTest` | `mt03-installations.spec.ts` (`donnees/mt03-installations.json`) | `plans/mt03.jmx` : création, listes (`donnees/mt03-installations.csv`) |
| CA-2 | contrat `InstallationRepositoryContrat` (doublure **et** PostgreSQL) | idem | idem | — |
| CA-4 | `OrganisationDomaineTest` | idem | idem | fermeture |
| CA-5 | `CreerPatientTest` | `PatientControllerTest` (inconnue, fermée, active) | — | — |
| CA-6 | contrat (autre tenant → vide) | `InstallationControllerTest` (lecture, unités, ajout, fermeture) | idem (API) | — |
| CA-7 | — | `InstallationControllerTest` (403 création et lecture) | — | — |

Écran : `PageInstallations` (modales `ModaleNouvelleInstallation`, `ModaleUnites`, `ModaleFermetureInstallation`), maquette
[UI-26](../../07_maquettes_UI/svg/UI-26_gestion_des_installations_et_unit_s.svg), entrée dans `e2e/donnees/ecrans.json`.

## Portée tenant
Exécutée dans le tenant du jeton ; aucune installation n'est définie par le logiciel ([source unique](../../03_architecture/07_architecture_multitenant_parametrage.md)).
