# ST-01 bis — Recevoir les résultats de laboratoire (ORU^R01)

| Épopée | Modules | Exigences |
|---|---|---|
| Socle & intégration | `integration` (réception, rapprochement), `laboratoire` (résultats, paramètres), `referentiel` (correspondances), `parcours` (séjour) | EF-011, EF-012, EF-018, ENF-021, C-06, Q-34 |

## Récit
En tant que plateforme, je veux recevoir les résultats de laboratoire des systèmes sources (SIL) et les traduire dans les
valeurs du tenant (type de spécimen, organisme), afin que la surveillance (ST-03) évalue des résultats normalisés sans saisie.

## Analyse (11 novembre 2026)
- Découpée de [ST-01](../ST-01/01_story_et_analyse.md) (« ST-01 bis = résultats ORU^R01, module `laboratoire` »), prérequis
  de ST-03. Le Devis ne fixe aucun standard (C-06) : HL7 v2 ORU^R01 par défaut, derrière la même route de réception que l'ADT.
- **Réutilisé de ST-01** : connecteur (tenant du jeton, `integration.recevoir`), idempotence par MSH-10, trace sans contenu,
  file des exceptions (UI-23), rapprochement d'identité (dossier puis provincial, ambiguïté → exception), unité de travail
  atomique ([ADR 0012](../../../adr/0012-unite-de-travail-pour-les-commandes-inter-modules.md)).
- **Rien de figé** ([ADR 0005](../../../adr/0005-configuration-dynamique-par-catalogues.md), MT-04) : le tenant **désigne** le
  catalogue de ses types de spécimen et celui de ses organismes, et liste les **codes d'observation** (OBX-3.1, ex. LOINC
  11475-1 ou un code local) qui portent un organisme. Les codes reçus sont traduits par les **correspondances** du système
  source du connecteur (MT-04). Les seules constantes sont celles du **protocole** (segments, table HL7 0123 des statuts).
- Structure retenue (HL7 v2.3 à v2.5.1, Q-34 ouvert) : `PID` (identité), `PV1-19` facultatif (séjour), puis un **groupe par
  `OBR`** : OBR-3.1 identifiant du résultat chez la source, OBR-7 moment du prélèvement, OBR-25 statut (`P`, `F`, `C`),
  type de spécimen `SPM-4.1` (v2.5) ou, à défaut, `OBR-15.1` (v2.3) ; les `OBX` du groupe dont OBX-3.1 est un code
  d'observation d'organisme donnent les organismes (OBX-5.1). Les autres `OBX` (antibiogramme, valeurs numériques) sont hors
  périmètre et ignorés.
- **Versions** (règle 5 de ST-01) : chaque réception acceptée ajoute une version au résultat ; les versions antérieures restent
  consultables. Aucun contenu brut n'est conservé (ENF-021).
- Hors périmètre : antibiogramme (ST-03 si une définition l'exige), annulation `X` (exception « statut non pris en charge »),
  écran de consultation des résultats (vient avec la validation des cas, ST-02), import historique (ST-10).

## Règles métier vérifiables
1. Le tenant désigne (ou retire) le catalogue des **types de spécimen** et celui des **organismes** ; un catalogue inconnu du
   tenant est refusé (400 sur `catalogueSpecimensId` / `catalogueOrganismesId`, `laboratoire.parametres.catalogue-inconnu`).
2. Les **codes d'observation d'organisme** : 0 à 20 codes `[A-Za-z0-9._-]{1,40}`, sans doublon (400 sur
   `codesObservationOrganisme`).
3. Un ORU^R01 sans MSH-10, PID, OBR, OBR-3.1, OBR-7, OBR-25 ou type de spécimen est **illisible** ; au plus 20 groupes `OBR`.
4. Statut OBR-25 : `P` préliminaire, `F` final, `C` corrigé ; tout autre → exception `integration.resultat.statut-non-pris-en-charge`.
5. Le type de spécimen et chaque organisme sont traduits par une correspondance **en vigueur** (système source du connecteur,
   catalogue désigné) ; catalogue non désigné → `laboratoire.parametres.incomplets` ; code sans correspondance →
   `laboratoire.correspondance.specimen-absente` / `laboratoire.correspondance.organisme-absente`. Jamais de valeur par défaut.
6. Le résultat est identifié par (système source, OBR-3.1) dans le tenant. Une première réception `C` →
   `laboratoire.resultat.introuvable` ; après un `F` ou un `C`, seul un `C` est accepté (`laboratoire.resultat.correction-attendue`) ;
   un patient différent de celui du résultat → `laboratoire.resultat.patient-different`.
7. PV1-19 présent : le séjour de ce numéro dans l'installation du connecteur doit exister (`integration.sejour.inconnu`) et
   appartenir au patient rapproché (`integration.sejour.autre-patient`).
8. Tout refus annule l'ensemble du message (aucun patient inscrit, aucun résultat partiel) et le place en exception.
9. Lecture : résultats d'un patient, paginés côté serveur (taille ≤ 100), chacun avec toutes ses versions (≤ 50).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** des catalogues désignés et les correspondances de SIL-P (« BC » → HEMOC, « MRSA » → SARM), **lorsqu'un** ORU^R01 préliminaire est reçu, **alors** le résultat est créé (version 1, spécimen HEMOC, organisme SARM) et le message est `TRAITE`. |
| CA-2 | **Étant donné** ce résultat, **lorsqu'un** ORU corrigé (`C`) est reçu, **alors** le résultat a 2 versions et la version 1 reste consultable ; le même message renvoyé est acquitté comme doublon. |
| CA-3 | **Étant donné** un organisme « XYZ » sans correspondance, **lorsque** le message est reçu, **alors** il est en exception `laboratoire.correspondance.organisme-absente` et aucun patient ni résultat n'est enregistré. |
| CA-4 | **Étant donné** un résultat final, **lorsqu'un** préliminaire du même OBR-3 est reçu, **alors** il est en exception `laboratoire.resultat.correction-attendue`. |
| CA-5 | **Étant donné** un PV1-19 d'un séjour d'un autre patient, **lorsque** le message est reçu, **alors** il est en exception `integration.sejour.autre-patient`. |
| CA-6 | **Étant donné** un administrateur, **lorsqu'il** désigne les catalogues et les codes d'observation dans l'écran Laboratoire, **alors** ils sont enregistrés ; le catalogue d'un autre tenant donne 400. |
| CA-7 | **Étant donné** un résultat du tenant A, **lorsqu'un** utilisateur de B lit les résultats de ce patient, **alors** la liste est vide ; le même OBR-3 reçu dans B crée un résultat distinct (MT-CA-1). |
| CA-8 | **Étant donné** un utilisateur sans `laboratoire.lire` / `laboratoire.administrer`, **lorsqu'il** lit les résultats ou modifie les paramètres, **alors** la réponse est 403. |

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 objet | Applicable | Tenant du jeton, RLS forcée, autre tenant → liste vide | CA-7 |
| API3 propriétés | Applicable | DTO explicites ; aucun `locataireId` accepté | Tests de contrôleur |
| API4 ressources | Applicable | ≤ 20 OBR, ≤ 20 codes, pagination ≤ 100, ≤ 50 versions, longueurs bornées | `AnalyseurHl7Test`, contrôleurs |
| API5 fonction | Applicable | `laboratoire.lire`, `laboratoire.administrer`, `integration.recevoir`, refus par défaut | CA-8 |
| Renseignements de santé | Applicable | Aucun contenu brut ni valeur d'identifiant conservés ou journalisés ; `toString` masqués | `RecevoirResultatOruTest`, `AnalyseurHl7Test` (masquage) |
| Injection | Applicable | Requêtes dérivées Spring Data (paramétrées) | Tests d'intégration |

## Plan de tests
| Critère | Unitaire | Intégration (PostgreSQL réel) | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-2, règles 3–4 | `AnalyseurOruTest`, `RecevoirResultatOruTest`, `ResultatDomaineTest`, `CommandesLaboratoireTest` | `LaboratoireControllerTest` | `st01bis-oru.spec.ts` (`donnees/st01bis-resultats.json`) | `plans/st01bis.jmx` : ORU P puis C par fil (`donnees/st01bis-resultats.csv`) |
| CA-3, CA-4, CA-5, règle 8 | `RecevoirResultatOruTest`, `ResultatDomaineTest` | `LaboratoireControllerTest` (annulation complète) | `st01bis-oru.spec.ts` (exception visible) | — |
| CA-6, règles 1–2 | `CommandesLaboratoireTest`, `LaboratoireValeursTest`, `PageLaboratoire.test.tsx` | `LaboratoireControllerTest` | `st01bis-oru.spec.ts` (modale) | `GET /laboratoire/parametres` |
| CA-7 | contrat `LaboratoireRepositoryContrat` (doublure **et** PostgreSQL), `ValeursCatalogueAdaptateurTest` | `LaboratoireControllerTest` (second tenant) | — | — |
| CA-8 | — | `LaboratoireControllerTest` (403) | — | — |
| Écran | `PageLaboratoire.test.tsx`, `LaboratoireGatewayHttp.test.ts`, `mappeurLaboratoire.test.ts`, `codesObservation.test.ts` | — | `ecrans.spec.ts` (4 largeurs) | — |

Écran : `PageLaboratoire` (`/administration/laboratoire`) — paramètres et modale `<dialog>` de désignation ; maquette
[UI-35](../../07_maquettes_UI/svg/UI-35_parametres_laboratoire.svg), entrée dans `e2e/donnees/ecrans.json`.

## Portée tenant
Exécutée dans le tenant du jeton ; catalogues, correspondances et codes d'observation sont des données du tenant
([source unique](../../03_architecture/07_architecture_multitenant_parametrage.md)).
