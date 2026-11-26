# ST-27 — Taux ventilé croisé avec les périodes financières

| Épopée | Modules | Exigences |
|---|---|---|
| Rapports et indicateurs | `analytique` (requête, route, règle d'accès), client (`analytique`) | A.7.5 (croisements), B.2.6 (forage) |

## Récit
En tant que conseillère en PCI, je veux **croiser** la ventilation d'un taux (spécialité, médecin, chirurgien, type de chirurgie,
pathogène) avec les **périodes financières** de l'exercice, afin de repérer quelle valeur porte une hausse et **à quel moment**, sans
exporter les cas ni relancer une ventilation par période.

## Validation au regard du besoin
- **A.7.5** (souhaitable) : « croiser les données entre différents domaines afin de détecter des corrélations ». Les axes livrés
  (ST-16 b, ST-21, ST-24) ventilent un taux selon **un** domaine (parcours, interventions, laboratoire) ; aucun écran ne croisait deux
  dimensions : critère ◐.
- **B.2.6** (souhaitable) : « forer » un rapport. La ventilation par période et la ventilation par axe existaient séparément ; le
  croisement permet de descendre d'une valeur de l'axe à ses périodes, et d'une période à ses valeurs.
- Le croisement de **deux axes cliniques** (ex. spécialité × pathogène) n'est pas retenu : leurs dénominateurs ne se composent pas
  (patients-jours d'une spécialité, interventions d'un chirurgien, dénominateur global d'un pathogène) et un taux croisé serait
  trompeur. Le temps, lui, se croise avec chaque axe sans changer la règle de dénominateur de cet axe.

## Hypothèses (à confirmer : Q-84)
| ID | Hypothèse |
|---|---|
| H-1 | Chaque cellule est le taux de l'axe **recalculé sur les bornes de la période** (mêmes règles d'attribution et de dénominateur que la ventilation de l'axe) ; la colonne « Exercice » est la ventilation sur l'exercice entier. |
| H-2 | Une valeur absente d'une période (aucun cas ni dénominateur) est affichée « — », pas zéro. |
| H-3 | Les axes nominatifs (médecin, chirurgien) gardent leur exigence : permission `analytique.ventiler-medecin` pour le médecin et portée du demandeur. |

## Règles vérifiables
1. Route `GET /api/v1/analytique/indicateurs/{id}/resultat/ventilation/periodes?installationId&axe&exerciceId` ; permission
   `analytique.lire`, plus `analytique.ventiler-medecin` pour l'axe `MEDECIN`.
2. Exercice obligatoire (`analytique.ventilation.exercice-requis`), exercice d'un autre tenant ou inconnu → 404.
3. L'axe `PERIODE_FINANCIERE` est refusé (`analytique.ventilation.croisement-identique`) ; un axe inconnu, comme pour la
   ventilation (`analytique.ventilation.axe-inconnu`).
4. Réponse : la ventilation sur l'exercice, puis une colonne par période (dans l'ordre des périodes) portant sa ventilation.
5. Indicateur d'un autre tenant → 404.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un exercice de 13 périodes et des cas en période 1 et 2, **lorsque** le taux est croisé par spécialité, **alors** chaque période porte sa ventilation, et l'exercice porte la somme des cas. |
| CA-2 | **Étant donné** l'axe période financière, **alors** le croisement est refusé sur le champ `axe`. |
| CA-3 | **Étant donné** l'écran des rapports, **lorsque** « Croiser avec les périodes » est coché, **alors** un tableau valeurs × périodes s'affiche, défilable dans sa région, sans débordement de la page (axe-core à 0, 4 largeurs). |
| CA-4 | **Étant donné** un médecin comme axe et un demandeur sans `analytique.ventiler-medecin`, **alors** 403. |

## Conception
- `analytique` : `CalculerVentilationParPeriodeGestionnaire` (réutilise `CalculerIndicateurVentileGestionnaire` sur l'exercice puis sur
  chaque période), vue `VentilationParPeriodeVue`, `VentilationParPeriodeController`, règle d'accès étendue à la nouvelle route.
- Client : case « Croiser avec les périodes financières » de la section Taux, tableau `TableauVentilationParPeriode` dans une région
  défilable (`role="region"`, focalisable).
- Coût : 14 ventilations (exercice + 13 périodes) ; ligne SLO ajoutée, à mesurer avec PERF.

## Reste après réponse du client
- Q-84 : croisements cliniques souhaités (deux axes), et la règle de dénominateur attendue pour chacun.
