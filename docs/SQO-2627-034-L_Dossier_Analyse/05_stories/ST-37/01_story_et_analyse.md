# ST-37 — Chirurgien de l'intervention désigné par le référentiel

## Récit
En tant que **conseillère PCI**, je veux choisir le **chirurgien** d'une intervention dans une liste tenue par mon établissement,
et obtenir le taux d'infections de site opératoire **ventilé par chirurgien nommé**. Je ne retape ainsi jamais un nom, et deux
saisies du même chirurgien ne deviennent pas deux lignes du rapport.

## Validation au regard du besoin
- **Réponse C-71 / Q-79 (addenda 03)** : le chirurgien fait partie des données de l'intervention, et les taux d'ISO se ventilent
  par chirurgien. Les exigences A.1.7.3 (numérateurs et dénominateurs par chirurgien) et A.4.7 (taux d'ISO) passent de ◐ à ●.
- **Point de départ (ST-21, ADR 0033)** : le chirurgien était saisi en texte libre (code ≤ 20 et nom ≤ 250 caractères). L'axe
  « Chirurgien » existait déjà, mais n'était contrôlé que par le gestionnaire. Le texte libre produit des homonymes et des
  variantes d'orthographe, et il conserve un nom de professionnel que personne ne tient à jour.
- Contraintes de l'appel d'offres : aucune liste figée (ADR 0005), et un nom de professionnel exporté seulement selon les règles
  existantes (export nominatif ou dépersonnalisé).

## Conception ([ADR 0046](../../../adr/0046-chirurgien-designe-par-le-referentiel.md))
- **Désignation.** Le chirurgien est une **valeur d'un catalogue du référentiel du tenant**. Le tenant désigne ce catalogue pour le
  rôle `exposition.chirurgien`, par la route existante `POST /api/v1/referentiels/designations`. Cette route exige
  `referentiel.administrer` et la désignation est consignée au journal de configuration. **Aucune route nouvelle.**
  - Le code de la valeur identifie le chirurgien (par exemple son numéro de permis ou un matricule local).
  - Son libellé fr-CA donne son nom.
- **Saisie.** La déclaration reçoit `chirurgienId`, l'identifiant de la valeur. Seule une valeur **en vigueur** du catalogue désigné
  est acceptée. Sinon, l'API répond 400 sur le champ `chirurgienId` (code `exposition.chirurgien-inconnu`). Sans catalogue désigné,
  aucun chirurgien n'est proposé ni accepté.
- **Conservation.**
  - L'exposition ne conserve que le **code** (40 caractères, la longueur d'un code du référentiel).
  - Le changeset `pci:exposition:004-chirurgien-du-referentiel` élargit `chirurgien_code` et supprime `chirurgien_nom`. Ce SQL est
    portable, et un retour arrière est prévu.
  - Le nom n'est **jamais stocké**. Il est lu à la lecture dans le catalogue, valeurs retirées comprises, pour que l'historique
    reste nommé. À défaut de libellé, c'est le code qui est affiché.
- **Ventilation.**
  - L'adaptateur SQL ventile **par code**.
  - Le décorateur `NommageChirurgiensGestionnaire` (`@Primary` sur le port `VentilationInterventions`) nomme les lignes de l'axe
    CHIRURGIEN à partir du catalogue.
  - La règle HTTP de `ReglesAccesAnalytique` exige désormais `analytique.ventiler-medecin` pour les axes MEDECIN **et**
    CHIRURGIEN. Le gestionnaire applique aussi ce contrôle, en défense en profondeur.
- **Exports.** Aucun export de l'analytique ne dépend des chirurgiens. Une règle ArchUnit l'interdit
  (`ExportsSansChirurgienArchitectureTest`) : un export nominatif portant des chirurgiens demandera une story et ses règles.
- **Options écartées** (détail dans l'ADR) : conserver le texte libre ; reprendre les médecins vus dans les séjours ADT ; créer un
  module des professionnels.

## Règles vérifiables
| ID | Règle | Test |
|---|---|---|
| R-1 | Le chirurgien est désigné par une valeur **en vigueur** du catalogue désigné ; sinon 400 sur `chirurgienId`, code `exposition.chirurgien-inconnu`. | `CommandesExpositionTest`, `ChirurgiensTest`, `ExpositionControllerTest` |
| R-2 | Sans catalogue désigné, aucun chirurgien n'est proposé ni accepté ; le type de chirurgie reste saisissable seul. | `ChirurgiensTest`, `CommandesExpositionTest`, `PageExpositionsPatient.test.tsx`, `st21-interventions.spec.ts` |
| R-3 | Le nom n'est jamais conservé : seul le code l'est, et le nom est lu dans le catalogue (valeur retirée comprise, sinon le code). La colonne `chirurgien_nom` n'existe plus. | `ChirurgiensTest`, `ExpositionControllerTest` (`information_schema`), `PrecisionsInterventionTest` |
| R-4 | La ventilation compte par code et nomme chaque ligne d'après le catalogue ; les autres axes sont inchangés. | `VentilationInterventionsAnalytiqueTest`, `ChirurgiensTest`, contrat `VentilationInterventionsContrat` (doublure et adaptateur PostgreSQL) |
| R-5 | Ventiler par chirurgien exige `analytique.ventiler-medecin`, au niveau HTTP (403) comme dans le gestionnaire. | `AnalytiqueControllerTest` |
| R-6 | Aucun export ne porte de chirurgien. | `ExportsSansChirurgienArchitectureTest` |
| R-7 | Interface : liste « Chirurgien » (nom et code) dans la modale de déclaration ; catalogue des chirurgiens désigné en modale `<dialog>` depuis les paramètres des expositions ; WCAG 2.2 AA, cibles ≥ 44 px, 390 à 1680 px. | `PageExpositionsPatient.test.tsx`, `PageParametresExposition.test.tsx`, `st37-chirurgien.spec.ts`, `ecrans.spec.ts` |

Aucune valeur nominative n'est écrite au journal ou dans un `toString()` : le nom n'est jamais lu par la couche de persistance, et
le code ne transite que dans les vues et réponses.

## Interface
Maquette UI-88 (`07_maquettes_UI/svg/UI-88_chirurgien_intervention.svg`) : liste « Chirurgien » de la déclaration, et section du
catalogue des chirurgiens dans les paramètres des expositions.

## Hors périmètre
- Correction du chirurgien d'une intervention déjà déclarée : non demandée (la déclaration se retire et se refait, comme sous ST-21).
- **Référentiel des professionnels** (permis, spécialités, rattachement aux installations) : à décider si l'établissement le
  demande. Le catalogue en tient lieu, sans changer l'exposition.
- Nommage de l'axe « Médecin » (séjours ADT) : inchangé ; il reste ventilé par code.
- Export nominatif des taux par chirurgien : interdit tant qu'une story n'en fixe pas les règles (R-6).

## Statut
Livrée (4 décembre 2026), branche `feature/st37-chirurgien`.

## Bilan
- Serveur, tests ciblés verts : 165 tests au passage final. Parmi eux :
  - `ChirurgiensTest` (7), `ExpositionControllerTest` (8, PostgreSQL réel), `CommandesExpositionTest` (21) ;
  - `AnalytiqueControllerTest` (25), `VentilationInterventions*` (contrat sur la doublure et l'adaptateur) ;
  - `ExportsSansChirurgienArchitectureTest`, ainsi que ArchUnit, résidence, conventions, portabilité SGBD, parité des messages et
    contrat d'API.
- JaCoCo : 100 % des lignes et des branches pour chaque classe touchée.
- Client : tsc et ESLint propres ; vitest 116 tests sur `exposition`, `analytique` et `commun/i18n`. Le module exposition est à
  100 % des lignes et 99,3 % des branches, et chaque fichier touché à 100 %.
- E2E :
  - `st37-chirurgien.spec.ts` (3) et `st21-interventions.spec.ts` (1), verts à 1280 px ; `st37` vert à 390 px ;
  - `ecrans.spec.ts` « Fiche patient », « Paramètres des expositions » et « Rapports et analyses » aux 4 largeurs : 36 verts.
- Non exécutés (consigne) : `mvn verify` complet, suite E2E complète, PIT, Stryker, JMeter, tests de pénétration.
