# ST-10 — Migrer les données historiques

| Épopée | Modules | Exigences |
|---|---|---|
| Migration | `integration` (lots de migration) | EF-013, C-04 |

## Récit
En tant que pilote, je veux migrer les données historiques pertinentes afin de préserver la continuité du suivi.

## Règles métier vérifiables
1. Chaque lot de migration cible un tenant explicite ; il passe par les mêmes validations et correspondances que les flux courants.
2. Rapport de réconciliation par lot : volumes source, chargés, rejetés, échantillons contrôlés.
3. Rejouable sans doublon (idempotence par identifiant source).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un lot de 2 ans de Clinibase CI chargé en test, **lorsque** la réconciliation est produite, **alors** les écarts sont listés par cause et le taux de rejet est mesuré. |
| CA-2 | **Étant donné** le même lot rejoué, **lorsque** il est chargé, **alors** aucun doublon n'est créé. |
| CA-3 | **Étant donné** un enregistrement sans installation connue, **lorsque** il est chargé, **alors** il est rejeté avec sa cause, rien n'est attribué par défaut. |
| CA-T | **Étant donné** un second tenant configuré différemment, **lorsque** les scénarios ci-dessus y sont rejoués, **alors** aucune donnée ni configuration n'est partagée (MT-CA-1, MT-CA-2). |

Chaque critère est couvert par un test automatisé au format AAA ([normes §6.2](../../../normes/04-normes-de-developpement.md#62-structure-aaa--obligatoire-pour-tout-test)).

## Portée tenant
Exécutée dans le tenant établi par le jeton ; listes, règles, rôles et paramètres proviennent de la configuration publiée du tenant
([source unique](../../03_architecture/07_architecture_multitenant_parametrage.md)).

## Dépendances
- Grille officielle de conformité A/B (Q-01) pour le rattachement aux énoncés.
- Référentiels et définitions PCI approuvés par le tenant.

## Validation (10 novembre 2026)

| Élément | Résultat |
|---|---|
| Verdict | **Bloquée (Q-05)** |
| Constats | Extractions et volumes inconnus ; réutilise le pipeline de ST-01. |
| Tests E2E (données JSON) | Rapport de réconciliation d'un lot (`e2e/donnees/st10-lots.json`). |
| Tests de performance (JMeter, données CSV) | Chargement d'un lot (T1). |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).

# ST-10 — Version de base : lots de migration HL7 (18 novembre 2026)

## Validation au regard du besoin
- EF-013 et C-04 demandent de migrer les données historiques pertinentes. **Q-05 reste sans réponse** (extractions Clinibase CI,
  volumes, profondeur). Décision de l'éditeur (18 novembre 2026) : livrer une **version de base** ([ADR 0023](../../../adr/0023-lots-de-migration-hl7.md)).
- Hypothèse : l'historique est fourni sous forme de **messages HL7 v2** (ADT et ORU^R01) regroupés dans un fichier de lot — le format
  que le moteur d'interface du CISSS sait déjà produire et que la plateforme sait déjà valider (ST-01, ST-01 bis). Toute autre forme
  d'extraction passera par une conversion vers ce format, hors plateforme.

## Règles vérifiables
1. Un lot cible le tenant du jeton et un **connecteur actif** du tenant ; chaque message passe par la **même réception** que le flux
   courant (validations, correspondances, rapprochement patient, exceptions motivées) : rien n'est attribué par défaut (CA-3).
2. **Découpage** : un message commence à chaque segment `MSH` ; les segments d'enveloppe `FHS`, `BHS`, `BTS`, `FTS` sont ignorés.
   Lot vide refusé (`integration.lot.vide`) ; au plus 5 000 messages par lot (`integration.lot.trop-volumineux`).
3. **Rapport de réconciliation** conservé : messages lus, traités, sans effet, doublons, rejetés ; rejets **par cause** (code stable)
   avec au plus cinq identifiants de contrôle (MSH-10) par cause en échantillon ; taux de rejet. Aucun contenu de message conservé.
4. **Rejouable sans doublon** : un message déjà traité (même MSH-10 sur le même connecteur) est compté comme doublon, sans effet (CA-2).
5. Permission `integration.migrer` (charger un lot, lire les rapports).

## Critères d'acceptation (version de base)
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un lot chargé, **alors** le rapport liste les volumes, les rejets par cause et le taux de rejet. |
| CA-2 | **Étant donné** le même lot rejoué, **alors** aucun doublon n'est créé : chaque message déjà traité est compté comme doublon. |
| CA-3 | **Étant donné** un message sur une installation ou une unité inconnue, **alors** il est rejeté avec sa cause, rien n'est attribué par défaut. |
| CA-T | **Étant donné** un autre tenant, **alors** ses rapports de lots sont invisibles. |

## Conception
- `integration` : service de domaine `DecoupageLotHl7`, agrégat `LotMigration` (bilan, causes, échantillons), commande
  `ChargerLotMigration` (réutilise `RecevoirMessageGestionnaire` message par message), requête `ListerLotsMigration` (paginée).
- Table `integration.lot_migration` (RLS forcée, `locataire_id` en tête de clé), Spring Data JPA.
- API : `POST /api/v1/integration/connecteurs/{code}/lots` (`{"contenu": …}`, comme toute demande du client), `GET /api/v1/integration/lots`.
- Client : page « Migration des données » (UI-59) du groupe Interopérabilité : choix du connecteur, fichier du lot, rapport, historique.

## Tests
Unitaires (découpage, bilan, taux), application (lot traité, doublons au rejeu, rejets par cause, connecteur inactif, lot vide ou trop
volumineux), contrat de port (doublure et PostgreSQL), intégration API (rapport, rejeu, isolation), E2E `st10-migration` (JSON), JMeter.

## Bilan ST-10 (18 novembre 2026, version de base)
- `integration` : `DecoupageLotHl7`, `BilanLot` (volumes, causes, cinq échantillons MSH-10 par cause, taux de rejet), `LotMigration`,
  commande `ChargerLotMigration` (chaque message par `RecevoirMessageGestionnaire`, sa transaction), requête paginée des rapports ;
  table `integration.lot_migration` (RLS forcée, changeset `integration:003-lot-migration`) ; permission `integration.migrer`
  (rôle d'administration de démonstration : changeset `identite:demo-021-migration`).
- API `POST /api/v1/integration/connecteurs/{code}/lots`, `GET /api/v1/integration/lots` ; page « Migration des données » (UI-59).
- E2E `st10-migration` : rapport (lu, traité, rejet « unité inconnue » motivé), rejeu compté en doublon, aux 4 largeurs ; écran ajouté à
  `ecrans.json`.
- Portes (18 novembre 2026) : backend `verify` vert (2 404 tests, couverture globale, par classe et 100 % domaine tenues, OpenAPI
  régénéré) ; frontend `verifier` vert (682 tests, 100 % des lignes, seuils par fichier tenus) ; **suite E2E complète sur base neuve :
  516/516** aux 4 largeurs (premier passage 512/516 : un sélecteur ambigu du scénario MT-10 c, corrigé et rejoué 8/8).
- Non exécutés (cadence) : PIT/Stryker, tirs JMeter.
- Reste à confirmer avec Q-05 : forme et volumes des extractions (traitement planifié si le volume l'exige, ADR 0023).

## Addenda 01 (19 novembre 2026) — portée confirmée
- **Q-05 et Q-36 répondues** (A-4, A-8) : chargement de **2 ans** pour les systèmes d'admission **Clinibase, Clinibase CI et SICHELD**,
  **à partir d'eClinibase** ; **aucun** chargement pour les autres systèmes (dont le système maison).
- La version de base (lots HL7 rejoués dans la réception, ADR 0023) reste adaptée si l'extraction eClinibase est fournie en messages
  ADT ; sa forme et ses volumes sont demandés (Q-52). Si l'extraction est un fichier plat, un convertisseur vers des messages ADT
  (hors plateforme ou en adaptateur d'entrée) sera ajouté sans changer la réception.
- Dimensionnement : 2 ans d'admissions d'une vingtaine d'installations (A-17) dépasseront le plafond de 5 000 messages par lot ;
  le chargement se fera par **lots successifs** (un par mois et par système, par exemple), rejouables sans doublon.
