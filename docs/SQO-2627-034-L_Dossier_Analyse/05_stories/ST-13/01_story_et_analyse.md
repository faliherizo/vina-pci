# ST-13 — Identifiants patient configurables (NAS, NAM, numéro de dossier)

| Épopée | Modules | Exigences |
|---|---|---|
| Patients | `referentiel`, `patient`, `audit` | EF-023 à EF-027, ENF-021, ENF-022 |

## Récit
En tant qu'administrateur du tenant, je veux définir les types d'identifiant patient (NAM, numéro de dossier, NAS…) et, en tant que conseillère PCI, je veux enregistrer, rechercher et afficher de façon contrôlée les identifiants d'un patient, afin de reconnaître le patient d'une installation à l'autre sans exposer inutilement ses renseignements.

## Règles métier vérifiables
1. Un type d'identifiant est une donnée du tenant : code unique, libellés par langue, portée (tenant ou installation), algorithme de validation (`AUCUNE`, `MOTIF`, `LUHN`), sensibilité, caractères visibles, unicité, motif de démasquage exigé, actif.
2. Un type de sensibilité `ELEVEE` (ex. NAS) est créé **inactif** ; il ne peut être actif qu'avec une justification non vide.
3. La valeur est normalisée (espaces et tirets retirés), validée par la stratégie du type, chiffrée avec la clé du tenant et indexée par empreinte.
4. Un identifiant d'un type unique ne peut appartenir qu'à un seul patient du tenant.
5. L'API ne renvoie que la valeur **masquée** ; le démasquage exige `patient.identifiant.demasquer`, un motif si le type l'impose, et écrit au journal de consultation dans la même transaction.
6. La recherche par identifiant se fait par empreinte : la valeur saisie n'est jamais comparée en clair en base.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un type `NAS` de sensibilité élevée, **lorsque** l'administrateur l'active sans justification, **alors** la réponse est 400 avec l'erreur `justification`. |
| CA-2 | **Étant donné** un type `NAS` actif avec validation `LUHN`, **lorsque** je crée un patient avec un NAS dont le chiffre de contrôle est faux, **alors** la réponse est 400 `referentiel.identifiant.valeur-invalide` sur le champ de l'identifiant. |
| CA-3 | **Étant donné** un patient créé avec le NAS `046 454 286`, **lorsque** je consulte sa fiche, **alors** l'identifiant est affiché `••••••286` et la réponse ne contient pas la valeur. |
| CA-4 | **Étant donné** le même NAS déjà attribué à un autre patient du tenant, **lorsque** je crée un patient avec ce NAS, **alors** la réponse est 409 `patient.identifiant.deja-attribue`. |
| CA-5 | **Étant donné** une permission de démasquage et un motif, **lorsque** je démasque le NAS, **alors** la valeur est renvoyée avec `Cache-Control: no-store` et une entrée `DEMASQUAGE_IDENTIFIANT` est journalisée. |
| CA-6 | **Étant donné** aucune permission de démasquage, **lorsque** je demande le démasquage, **alors** la réponse est 403 et rien n'est journalisé comme consultation. |
| CA-7 | **Étant donné** le NAS d'un patient du tenant A, **lorsque** un utilisateur de B recherche cette valeur, **alors** aucun résultat (empreinte et RLS propres au tenant). |
| CA-T | **Étant donné** un second tenant configuré différemment, **lorsque** les scénarios ci-dessus y sont rejoués, **alors** aucune donnée ni configuration n'est partagée (MT-CA-1, MT-CA-2). |

Chaque critère est couvert par un test automatisé au format AAA ([normes §6.2](../../../normes/04-normes-de-developpement.md#62-structure-aaa--obligatoire-pour-tout-test)).

## Portée tenant
Exécutée dans le tenant établi par le jeton ; listes, règles, rôles et paramètres proviennent de la configuration publiée du tenant
([source unique](../../03_architecture/07_architecture_multitenant_parametrage.md)).

## Dépendances
- Grille officielle de conformité A/B (Q-01) pour le rattachement aux énoncés.
- Référentiels et définitions PCI approuvés par le tenant.

## Plan de tests (critère ↔ tests)

| Critère | Unitaire / applicatif | Intégration (PostgreSQL réel) | E2E (données JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1 activation NAS sans justification | `TypeIdentifiantTest`, `GestionnairesTypeIdentifiantTest` | `TypeIdentifiantControllerTest.doitRefuserDActiverLeNasSansJustification` | `type NAS … inactif` (`st13-patients.json` → `typesAttendus`) | activation / désactivation (E1) |
| CA-2 NAS dont la clé de Luhn est fausse | `PolitiquesValidationTest`, `CreerPatientTest` | `PatientControllerTest.doitRefuserUnNasDontLaCleDeLuhnEstFausse` | — | — |
| CA-3 fiche masquée, valeur jamais renvoyée | `ValeursPatientTest` (masque) | `doitAfficherLaFicheAvecLeNasMasque…` | `… identifiant masqué sur la fiche (CA-3)` × cas JSON × 4 largeurs | `GET /api/v1/patients/{id}` (L1) |
| CA-4 valeur unique déjà attribuée | `PatientRepositoryContrat` (doublure) | `PatientRepositoryAdaptateurTest`, `doitRefuserUnNasDejaAttribue…` | — | création (E1, NAM unique au tir) |
| CA-5 démasquage motivé et consigné | `DemasquerIdentifiantTest` | `doitDemasquerAvecUnMotifEtConsignerLaConsultation` | `… démasqué avec un motif (CA-5)` | démasquage (L1) |
| CA-6 démasquage sans permission | — | `doitRefuserLeDemasquageSansLaPermissionEtNeRienConsigner` | — | — |
| CA-7 isolation de la recherche par identifiant | `RechercherPatientsTest` (empreinte) | `doitNeRienTrouverDuNasDUnAutreTenant`, `InspectionCatalogueTest` | `… autre tenant est introuvable (CA-7)` | recherche par NAM et par nom (L2) |
| CA-T second tenant | — | suites `doitIsoler…` | idem CA-7 | 2 tenants voisins dans le jeu « volume » |

## Statut (10 novembre 2026)

**Terminée, sous réserve du verdict de performance nominal** (à refaire sur poste dédié).

| Porte | Résultat |
|---|---|
| Backend `./mvnw verify` | 254 tests, couverture 100 % lignes ; ArchUnit, Checkstyle 0 |
| Frontend `npm run verifier` | 71 tests, 100 % lignes, 98,95 % branches |
| E2E `e2e/` | 40 / 40 (10 tests × 4 largeurs : parcours, axe-core, débordement, cibles ≥ 44 px) |
| Performance `perf/` | 1 utilisateur : 8 / 8 SLO tenus ; nominal 10 utilisateurs : non concluant (poste saturé) |

Défauts trouvés et corrigés par ces tests : recherche à 22 s en plan générique (JMeter → index utilisé, 0,3 ms) ;
`fetch` du navigateur invoqué avec le mauvais `this` (E2E → toute l'interface en erreur, invisible aux tests unitaires).
Écart restant : la portée « installation » ne vérifie pas l'existence de l'installation (traité par MT-03).

**Livrables.** E2E : `e2e/tests/st13-identifiants.spec.ts` (données `e2e/donnees/st13-patients.json`). Performance :
`perf/plans/st13.jmx` (données `perf/donnees/st13-*.csv`), verdicts dans `perf/rapports/`.

## Validation (10 novembre 2026)

| Élément | Résultat |
|---|---|
| Verdict | **Prête — implantée ; E2E et JMeter ajoutés le 10 novembre 2026** |
| Constats | La portée « installation » ne vérifie pas encore l'existence de l'installation (MT-03). |
| Tests E2E (données JSON) | `e2e/tests/st13-identifiants.spec.ts`, données `e2e/donnees/st13-patients.json`. |
| Tests de performance (JMeter, données CSV) | `perf/plans/st13.jmx`, données `perf/donnees/st13-*.csv`. |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).
