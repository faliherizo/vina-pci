# ST-13 bis — Sexe du patient (addenda 01, A-15)

| Épopée | Modules | Exigences |
|---|---|---|
| Patients | `patient`, `integration`, `referentiel` | EF-023, A-15 (données SI-SPIN), Q-54 |

## Récit
En tant que conseillère PCI, je veux que le sexe de chaque patient soit connu de la plateforme, afin que les déclarations SI-SPIN
portent les données exigées par la province (date de naissance, numéro de dossier, sexe).

## Validation au regard du besoin
- **A-15** : SI-SPIN requiert date de naissance, numéro de dossier et sexe. Les deux premiers existent (état civil, identifiant de type
  DOSSIER) ; le sexe manque.
- Règle du projet (ADR 0005) : aucune liste figée. Les valeurs du sexe forment un **catalogue du tenant** (MT-04) que le module patient
  **désigne** dans ses paramètres, comme les modules alerte, laboratoire et exposition. Les codes reçus des systèmes sources (PID-8) sont
  traduits par les **correspondances** du tenant (MT-04, règle 7). Valeurs attendues par SI-SPIN : Q-54.

## Règles vérifiables
1. Le tenant désigne le catalogue des sexes (`patient.administrer`) ; tant qu'il ne l'a pas fait, le sexe n'est ni saisi ni reçu.
2. **Saisie** : à la création d'un patient, le sexe est facultatif ; s'il est fourni, il doit être une valeur en vigueur du catalogue
   désigné (`patient.sexe-inconnu`).
3. **Réception HL7** : PID-8 est traduit par la correspondance du système source ; un code sans correspondance met le message en
   **exception** (`patient.sexe-sans-correspondance`), comme une unité inconnue : rien n'est attribué par défaut. PID-8 vide : sexe absent.
4. La fiche du patient affiche le sexe (libellé de la valeur du catalogue) ; le sexe n'est pas un identifiant (aucun chiffrement requis).
5. Le module patient publie le sexe et la date de naissance aux autres modules par un port de lecture (ST-07 c).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un catalogue des sexes désigné, **lorsque** une patiente est créée avec un sexe, **alors** sa fiche l'affiche. |
| CA-2 | **Étant donné** un sexe hors du catalogue désigné, **alors** la création est refusée sur le champ `sexe`. |
| CA-3 | **Étant donné** un A01 dont PID-8 a une correspondance, **alors** le patient inscrit porte le sexe traduit. |
| CA-4 | **Étant donné** un A01 dont PID-8 n'a aucune correspondance, **alors** le message est en exception avec le motif stable. |
| CA-T | Le catalogue désigné et les sexes d'un tenant sont invisibles d'un autre. |

## Conception
- `patient` : valeur `SexeRef` (valeur de catalogue), attribut facultatif du patient ; agrégat `ParametresPatient` (catalogue des
  sexes, Spring Data JPA) ; commande `DesignerParametresPatient` ; requête `LireParametresPatient` (catalogue et valeurs) ; colonne
  `sexe_id` de `patient.patient` ; port publié `DonneesDeclarationPatient` (ST-07 c).
- `integration` : PID-8 lu par `AnalyseurHl7`, transmis dans `PatientSourceVue` avec le système source.
- API : `GET`/`POST /api/v1/patients/parametres` ; champ `sexe` de la création et de la fiche.
- Client : section « Sexe » des paramètres des patients, liste de choix à la création, affichage sur la fiche.
- Démonstration : catalogue `SEXE` (F, M, X, U) et correspondances CLINIBASE, désigné pour le tenant de démonstration.

## Tests
Unitaires (validation, traduction), contrat de port (doublure et PostgreSQL), intégration API et réception HL7, E2E `st13bis-sexe`.

## Bilan ST-13 bis (19 novembre 2026)
- `patient` : `SexeRef`, sexe facultatif de l'`EtatCivil` ; `SexeValidator` (valeur choisie en vigueur, code transmis traduit par
  la correspondance du système source, ignoré sans catalogue désigné) ; `LireParametresPatient` ; `GET /api/v1/patients/parametres`
  (`patient.lire`) ; champ `sexeId` de la création et de la fiche ; Liquibase `patient:004-sexe`, `patient:005` (retrait de la table
  provisoire `patient.parametres`).
- `referentiel` (décision du 19 novembre 2026) : **désignation d'un catalogue par rôle** (`DesignationCatalogue`, rôle défini par le
  module, ex. `patient.sexe`) ; port publié `DesignationsCatalogues` ; `POST /api/v1/referentiels/designations`
  (`referentiel.administrer`), **journalisé comme configuration** (`referentiel.designation.designer`) ; Spring Data JPA, table
  `referentiel.designation_catalogue`, RLS forcée. Le module `patient`, clinique, reste hors du journal (invariant intact).
- `integration` : PID-8 lu dans sa première composante, transmis avec le système source du connecteur ; un code sans correspondance met
  le message en exception (`patient.sexe-sans-correspondance`).
- Démonstration : catalogue `sexe` (F, M, X, U), correspondances CLINIBASE et SIL-P, désigné pour le tenant fictif (`patient.sexe`).
- Client : page « Paramètres des patients » (UI-61, menu Configuration), modale de désignation, sexe affiché sur la fiche.
- E2E : les scénarios ORU (`st01bis`, `st03`) déclarent désormais la correspondance de sexe de leur système source `SIL-E2E`.

| Porte | Résultat |
|---|---|
| Backend `verify` | 2 523 tests, 0 échec ; 99,97 % lignes, 97,94 % branches agrégées ; classes ST-13 bis à 100 % lignes ; ArchUnit, Checkstyle, AAA : 0 |
| Frontend `verifier` | 725 tests ; 100 % lignes, 98,77 % branches ; seuils par fichier atteints |
| E2E `st13bis-sexe`, `st01bis`, `st03`, `ecrans` (1280 px) | 38/38 |
| E2E `st13bis-sexe`, `st17-contacts`, `ecrans` (quatre largeurs) | 148/148 |
| Suite E2E complète, PIT, Stryker, JMeter | **Non exécutés** (cadence : nuit ou fin de semaine) |

Limites :
- **Journal de configuration** : résolu par le déplacement de la désignation dans `referentiel` (arbitrage du 19 novembre 2026) ;
  portes à rejouer après ce changement (voir ci-dessous).
- Le sexe d'un patient déjà connu n'est pas mis à jour par un message ultérieur (rapprochement sans mise à jour d'identité).
- Aucun écran de création manuelle de patient n'existe dans le client (patients reçus par ADT) : la saisie du sexe est disponible par
  l'API seulement.
- Port publié `DonneesDeclarationPatient` (règle 5) : reporté à ST-07 c, son seul consommateur.
