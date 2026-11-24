# ST-18 — Taux de réadmission

| Épopée | Modules | Exigences |
|---|---|---|
| Rapports et indicateurs | `parcours` (requête), client (`parcours`) | A.4.11 (souhaitable, « Au dépôt des soumissions ») ; FR critère 5 (navigation) |

## Récit
En tant que gestionnaire ou conseillère en PCI, je veux connaître, pour une installation et une période, la proportion des séjours
suivis d'une **réadmission dans les 30 jours** après le congé, avec la liste des réadmissions, afin de repérer les retours à
l'hôpital qui peuvent signaler une infection acquise lors du premier séjour.

## Validation au regard du besoin
- **A.4.11** : « La SOLUTION doit permettre le calcul des taux de réadmissions (moins de 30 jours après le congé). » Le calcul repose sur
  les séjours déjà reçus des systèmes d'admission (ST-04) : aucune donnée nouvelle n'est demandée au client.
- Vue **régionale** : une réadmission dans une autre installation du tenant compte (le patient est le même, fiche régionale unique).
- Le délai de 30 jours est celui de la grille ; il reste un **paramètre de la demande** (1 à 365 jours) pour d'autres usages
  (réadmission à 7 jours, à 90 jours), sans valeur fonctionnelle figée dans le code au-delà de la valeur par défaut.

## Hypothèses
| ID | Hypothèse |
|---|---|
| H-1 | Séjour **index** : séjour de l'installation choisie dont la **sortie** tombe dans la période. Un séjour en cours n'est pas un index. |
| H-2 | **Réadmission** : admission du même patient dans un autre séjour du tenant, **strictement après** la sortie de l'index et au plus N jours plus tard (N = 30 par défaut). Un index suivi de plusieurs admissions compte une fois (la première). |
| H-3 | Taux = index suivis d'une réadmission ÷ index, en pourcentage à deux décimales ; aucun index → taux absent (jamais 0 trompeur). |

## Règles vérifiables
1. Période de sortie bornée à 366 jours, début ≤ fin ; délai entre 1 et 365 jours, sinon refus par champ.
2. Installation hors de la portée de l'utilisateur : résultat vide (aucune fuite d'existence).
3. Lignes de détail paginées côté serveur ; chacune nomme le séjour index (visite, sortie), le séjour de réadmission (installation,
   admission) et l'écart en jours. Aucun nom de patient, aucun identifiant dans la réponse.
4. Permission `parcours.lire` ; tenant du jeton seulement (RLS).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** deux séjours index à Hull sortis en novembre, dont un suivi d'une réadmission à Gatineau 12 jours plus tard, **lorsque** le taux est demandé, **alors** il vaut 50,00 % avec 1 réadmission sur 2 séjours. |
| CA-2 | **Étant donné** une réadmission 45 jours après la sortie, **alors** elle ne compte pas à 30 jours mais compte à 60 jours. |
| CA-3 | **Étant donné** aucun séjour sorti dans la période, **alors** le taux est absent et les comptes sont nuls. |
| CA-4 | **Étant donné** un délai de 0 ou une période de 400 jours, **alors** la demande est refusée sur le champ fautif. |
| CA-T | Les séjours d'un autre tenant ne comptent jamais. |

## Conception
- Domaine : `parcours/domaine/valeur/DelaiReadmission` (1 à 365, 30 par défaut), `parcours/domaine/service/TauxReadmission`.
- Application : `CalculerReadmissionsRequete`, `CalculerReadmissionsGestionnaire` (validation, portée de l'installation index, lieu
  des réadmissions masqué hors portée), port de mesure `MesureReadmissions` (comptes agrégés et détail paginé, comme
  `VentilationSejours`), critère `CriteresReadmission`, vues `ReadmissionsVue`, `ReadmissionVue`.
- Infrastructure : `ReadmissionsSql` (index sortis dans la période, première admission ultérieure du même patient dans le délai, par
  `LATERAL`), `MesureReadmissionsAdaptateur` (JdbcClient, PorteeLocataire), `ReadmissionMappeur` ; index `sejour_sortie_ix`
  (changeset `parcours:005`), la réadmission étant trouvée par `sejour_patient_ix`.
- API : `GET /api/v1/parcours/readmissions?installationId&debut&fin&delaiJours&page&taille` (`parcours.lire`).
- Client : écran « Réadmissions » (`/parcours/readmissions`, groupe Patients et parcours), maquette UI-68, aide de l'écran.

## Séquence
1. Nominale : l'écran envoie installation, période de sortie et délai ; le gestionnaire valide (période ≤ 366 jours, délai 1–365),
   vérifie que l'installation index est dans la portée (MT-07), compte séjours index et réadmissions (RLS du tenant), calcule le taux,
   lit la page du détail et masque le lieu des réadmissions faites dans une installation hors portée.
2. Erreurs : période inversée ou trop longue → 400 `parcours.readmissions.periode-invalide` ; délai hors bornes → 400
   `parcours.readmissions.delai-invalide` ; sans `parcours.lire` → 403 ; installation hors portée ou d'un autre tenant → comptes nuls.

## Sécurité (OWASP API 2023)
- API1 (BOLA) : tenant du jeton, RLS forcée ; installation hors portée → rapport vide ; lieu de réadmission hors portée masqué.
- API3 (exposition excessive) : ni nom ni identifiant patient au sens de l'ADR 0006 ; seuls l'identifiant technique du patient et le
  numéro de visite figurent (identifiants de séjour, non chiffrés par conception).
- API4 (ressources) : période bornée à 366 jours, page bornée à 100 lignes. Tests de pénétration : `docs/securite/rapport-tests-penetration.md`.

## Tests
Domaine (délai, taux), application (validation, portée), intégration PostgreSQL (CA-1 à CA-3, CA-T), contrôleur, client (page,
passerelle), E2E `st18-readmissions` et `ecrans`, BDD `04-parcours-patients`.

## Bilan de livraison (21 novembre 2026)

- Serveur : domaine `DelaiReadmission` (1 à 365 jours, 30 par défaut) et `TauxReadmission` ; requête `CalculerReadmissions` (port
  de mesure `MesureReadmissions`, première réadmission du même patient dans toute installation du tenant) ; route
  `GET /api/v1/parcours/readmissions` sous `parcours.lire`.
- Client : écran UI-68 `/parcours/readmissions`, aide contextuelle, textes fr-CA et en-CA.
- Tests : domaine, application, intégration PostgreSQL (`ReadmissionsControllerTest`), client, E2E `st18-readmissions` et
  `ecrans`, BDD `04-parcours-patients` (2 scénarios). Plan JMeter `perf/plans/st18.jmx` ; ligne SLO.
