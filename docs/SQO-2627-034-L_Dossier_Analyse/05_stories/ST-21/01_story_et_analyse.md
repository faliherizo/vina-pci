# ST-21 — Interventions chirurgicales : chirurgien, type de chirurgie et taux d'ISO ventilés

| Épopée | Modules | Exigences |
|---|---|---|
| Surveillance et rapports | `exposition` (déclaration, port publié), `surveillance` (port des cas), `analytique` (ventilation), client (`exposition`, `analytique`) | A.1.7.3 (obligatoire), A.4.7 (obligatoire), A.1.3 (souhaitable) |

## Récit
En tant que conseillère en PCI, je veux saisir le chirurgien et le type de chirurgie d'une intervention, et obtenir le taux
d'infections de sites opératoires ventilé par chirurgien et par type de chirurgie, afin de suivre les ISO comme le demande la
surveillance provinciale.

## Validation au regard du besoin
- **A.1.7.3** : numérateurs et dénominateurs « par service, unité, procédure, type de chirurgie et chirurgien ». Service, unité et
  procédure sont couverts (ST-03 bis, ST-16 b) ; **type de chirurgie et chirurgien manquaient**.
- **A.4.7** : « taux d'infections de sites chirurgicaux (par site, par pathogène) ». Le **site** est porté par le type de chirurgie
  (codification du tenant) ; le **pathogène** n'est pas couvert ici (voir Hypothèses, H-5).
- Sans interface du bloc opératoire (GIC, Q-60), l'intervention est **saisie** dans la fiche, comme les autres expositions.

## Hypothèses (à confirmer : Q-79, Q-37, Q-60)
| ID | Hypothèse |
|---|---|
| H-1 | Une intervention est une exposition dont le type est dénombré en **événements** (ST-03 bis) ; chirurgien et type de chirurgie sont des précisions **facultatives** de toute exposition. |
| H-2 | Le chirurgien est saisi par son **code** (et un nom affichable), le type de chirurgie par un **code** de la nomenclature du tenant, comme la spécialité et le médecin du séjour. |
| H-3 | Un cas d'ISO est **attribué** à l'intervention la plus récente du même patient, dans la même installation, commencée au plus **30 jours** avant le début du cas (fenêtre courante de la surveillance des ISO sans implant). |
| H-4 | Le dénominateur ventilé est le **nombre d'interventions** du type de l'indicateur commencées dans la période, par valeur de l'axe. |
| H-5 | Le taux par **pathogène** n'est pas livré : le cas ne porte pas l'organisme du résultat. Il reste possible par un programme par pathogène ; à revoir avec Q-79. |

## Règles vérifiables
1. Les précisions sont bornées (code ≤ 20 caractères, nom ≤ 250) et facultatives ; une précision vide n'est pas conservée.
2. Les axes « Chirurgien » et « Type de chirurgie » ne s'appliquent qu'à un indicateur dont le dénominateur est un type d'exposition ;
   sinon la demande est refusée sur le champ `axe`.
3. Numérateur : cas de l'indicateur attribués (H-3) ; cas sans intervention attribuable comptés « non attribués ».
4. Dénominateur : interventions du type, par valeur ; une valeur sans cas a un taux de 0, une valeur sans intervention n'a pas de taux.
5. Permissions : `exposition.declarer` pour saisir, `analytique.lire` pour le taux ; tenant du jeton (RLS) ; portée d'installation.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** une intervention saisie avec le chirurgien « C100 » et le type « HANCHE », **alors** l'exposition listée dans la fiche porte ces précisions. |
| CA-2 | **Étant donné** deux interventions de C100 et une de C200 dans la période, et un cas d'ISO 10 jours après l'intervention de C200, **lorsque** le taux par chirurgien est calculé, **alors** C100 : 0 sur 2, C200 : 1 sur 1. |
| CA-3 | **Étant donné** un cas débutant 40 jours après la dernière intervention, **alors** il est compté non attribué. |
| CA-4 | **Étant donné** un indicateur rapporté aux patients-jours, **lorsque** l'axe « Chirurgien » est demandé, **alors** la demande est refusée sur `axe`. |
| CA-T | Les interventions et les cas d'un autre tenant ne comptent jamais. |

## Conception
- Domaine `exposition` : valeur `PrecisionsIntervention` (chirurgien code et nom, type de chirurgie), facultative dans la déclaration.
- Port publié `VentilationInterventions` (`exposition.application.port`, ADR 0033) : `attribuer` (cas → valeur de l'axe de
  l'intervention attribuée), `interventions` (dénombrement par valeur). Vues neutres (UUID, texte).
- `surveillance` : le port `StatistiquesCas` rend aussi les cas d'un indicateur avec patient, installation et date de début.
- `analytique` : `AxeVentilation.CHIRURGIEN`, `TYPE_CHIRURGIE` ; stratégie de ventilation par interventions à côté de la ventilation
  par séjours (ajout, aucune modification du `switch` existant).
- Persistance : colonnes `chirurgien_code`, `chirurgien_nom`, `type_chirurgie_code` (changeset `exposition:00x-precisions`).
- Client : champs de précision dans la modale de déclaration d'exposition ; axes dans l'écran Rapports.

## Sécurité (OWASP API 2023)
API1 : tenant du jeton, RLS, portée d'installation ; API3 : aucun nom de patient, le nom du chirurgien est un renseignement
professionnel affiché aux seuls porteurs de `analytique.lire` ; API4 : précisions bornées, attribution bornée par le plafond de
cas de la ventilation (ADR 0027).

## Tests
Domaine (précisions, attribution par fenêtre), application (validation de l'axe), contrats des ports (doublure et PostgreSQL),
intégration (CA-1 à CA-4, CA-T), client, E2E `st21-interventions`, BDD `02-indicateurs`.
