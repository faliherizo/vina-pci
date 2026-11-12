# ST-03 bis — Expositions et dénominateurs

| Épopée | Modules | Exigences |
|---|---|---|
| Surveillance | `exposition` (nouveau), `surveillance`, `parcours` | EF-003, EF-008 (taux : dénominateurs), EF-007, EF-018 ; C-01, C-02 (Q-04) |

## Récit
En tant que conseillère PCI, je veux consigner les expositions des patients (dispositifs, interventions, séances) et obtenir les
dénominateurs d'une installation sur une période afin de surveiller les infections associées aux procédures de soins et d'en
calculer les taux.

## Origine
Créée par la validation du 11 novembre 2026 ([planificateur §3](../02_planificateur.md#3-validation-des-analyses-restantes-au-regard-du-besoin-du-client-11-novembre-2026)) :
**EF-003** (pneumonies sous ventilateur, bactériémies sur cathéter d'hémodialyse, infections urinaires sur sonde, infections de
sites opératoires) exige des **expositions** qu'aucune story ne collectait, et ST-03 avait reporté sa règle 4 (« les dénominateurs
sont alimentés par les expositions »). GIC (interventions) et Renal insight (hémodialyse) restent la question **Q-04** : les
expositions sont donc **saisies** ; une interface les alimentera plus tard par le même agrégat (provenance).

## Règles métier vérifiables
1. Une exposition est portée par le **patient** : type (valeur en vigueur du catalogue **désigné par le tenant** : ventilateur,
   cathéter central, sonde urinaire, intervention, séance d'hémodialyse…), installation du tenant dans la portée
   `exposition.gerer`, début (non futur), provenance (`SAISIE` ; `INTERFACE` réservée à Q-04), signature.
2. Le retrait fixe une fin (≥ début, non future) une seule fois (422 `exposition.deja-retiree`) ; rien ne se supprime (EF-018).
3. Le tenant associe à chaque type un **mode de dénombrement** : `JOURS` (jours-exposition : ventilateur, cathéter, sonde) ou
   `EVENEMENTS` (nombre d'expositions : interventions, séances). Aucun type ni mode n'est figé dans le code (ADR 0005).
4. **Dénominateurs** d'une installation sur une période (≤ 366 jours) : **patients-jours** calculés depuis les séjours de
   `parcours` ; pour chaque type désigné, **jours-exposition** ou **nombre d'expositions** selon son mode. Convention de
   dénombrement (identique pour les patients-jours et les jours-exposition) : le jour de début est compté, le jour de fin ne l'est
   pas ; une exposition ou un séjour en cours compte jusqu'au dernier jour de la période inclus. Une exposition « événement » est
   comptée si son début tombe dans la période.
5. **Critère d'exposition** (ST-03, règle 1) : type de critère `EXPOSITION` du code, paramètres du tenant : types d'exposition
   admis, durée minimale d'exposition avant le prélèvement (heures), délai maximal depuis le retrait (heures). Il est satisfait si
   une exposition du patient d'un type admis a commencé au moins la durée minimale avant le prélèvement et était en place, ou
   retirée depuis au plus le délai maximal, au moment du prélèvement.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un catalogue des types d'exposition désigné, **lorsque** je déclare dans la fiche patient une ventilation mécanique à Hull depuis le 1er mars, **alors** elle est listée « en cours », avec auteur et provenance `SAISIE`. |
| CA-2 | **Étant donné** une exposition retirée, **lorsque** je la retire de nouveau, **alors** la réponse est 422 `exposition.deja-retiree`. |
| CA-3 | **Étant donné** deux séjours et une ventilation de 3 jours à Hull en mars, **lorsque** je demande les dénominateurs de mars, **alors** les patients-jours et les jours-ventilateur respectent la convention de la règle 4. |
| CA-4 | **Étant donné** une définition PAV publiée avec un critère « ventilateur ≥ 48 h », **lorsque** un résultat est prélevé 3 jours après le début de la ventilation, **alors** un cas candidat est créé ; prélevé 1 jour après, aucun cas. |
| CA-5 | **Étant donné** une conseillère limitée à Hull, **lorsqu'elle** demande les dénominateurs de Gatineau ou y déclare une exposition, **alors** la réponse est 404 (dénominateurs) ou 400 `installationId` (déclaration). |
| CA-T | **Étant donné** un second tenant, **lorsque** les scénarios sont rejoués, **alors** aucune donnée ni configuration n'est partagée (MT-CA-1, MT-CA-2). |

## Portée tenant
Exécutée dans le tenant établi par le jeton ; types et modes proviennent de la configuration du tenant
([source unique](../../03_architecture/07_architecture_multitenant_parametrage.md)).

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 objet | Applicable | Tenant du jeton, RLS forcée ; installation dans la portée (déclaration, dénominateurs) ; autre tenant → 404 | CA-5, CA-T |
| API3 propriétés | Applicable | DTO explicites ; ni tenant, ni auteur, ni provenance acceptés du client | Contrôleurs |
| API4 ressources | Applicable | Expositions paginées ≤ 100 ; période ≤ 366 jours ; expositions lues pour un critère : 200 au plus | Contrôleurs |
| API5 fonction | Applicable | `exposition.lire`, `exposition.gerer`, `exposition.administrer` ; refus par défaut | Contrôleurs (403) |
| Renseignements de santé | Applicable | Aucun nom : les dénominateurs sont agrégés ; les expositions ne sont listées que dans la fiche patient | Revue, tests |

## Plan de tests
| Critère | Unitaire | Intégration (PostgreSQL réel) | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-2, règles 1 à 3 | `ExpositionDomaineTest`, `CommandesExpositionTest`, `PageExpositionsPatient.test.tsx` | `ExpositionControllerTest` | `st03bis-expositions.spec.ts` (`donnees/st03bis-expositions.json`) | `plans/st03bis.jmx` : déclaration, retrait (`donnees/st03bis-expositions.csv`) |
| CA-3, règle 4 | `ExpositionDomaineTest` (`CalculDenominateurs`), `PresenceSejoursAdaptateurTest` | `ExpositionControllerTest` | `st03bis-expositions.spec.ts` | dénominateurs (L2) |
| CA-4, règle 5 | `CritereExpositionTest`, `CommandesSurveillanceTest` | `ExpositionControllerTest` (évaluation ORU) | — | — |
| CA-5, CA-T | contrat `ExpositionRepositoryContrat` (doublure **et** PostgreSQL) | `ExpositionControllerTest` | — | — |

Écrans : section « Expositions » de la fiche patient (déclaration et retrait en modales `<dialog>`), `PageDenominateurs`
(`/surveillance/denominateurs`), `PageParametresExposition` (`/administration/expositions`), critère « Exposition » de la modale
de rédaction d'une version. Maquette [UI-41](../../07_maquettes_UI/svg/UI-41_expositions_et_denominateurs.svg) (UI-05 et UI-21
pour la cible).
Tests réels : `ExpositionDomaineTest`, `CommandesExpositionTest`, contrat `ExpositionRepositoryContrat` (`ExpositionMemoireTest`,
`ExpositionAdaptateursTest`), `PresenceSejoursAdaptateurTest`, `CriteresTest` et `EvaluerResultatTest` (critère, CA-4),
`ExpositionControllerTest` ; client `PageExpositionsPatient.test.tsx`, `PageDenominateurs.test.tsx`,
`PageParametresExposition.test.tsx`, `ExpositionGatewayHttp.test.ts`, `PageSurveillance.test.tsx` (critère) ; E2E
`st03bis-expositions.spec.ts` (`donnees/st03bis-expositions.json`) ; plan `perf/plans/st03bis.jmx` (`donnees/st03bis-expositions.csv`).
