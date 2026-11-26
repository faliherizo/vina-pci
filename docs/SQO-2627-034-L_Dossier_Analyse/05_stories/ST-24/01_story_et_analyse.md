# ST-24 — Taux ventilé par pathogène

| Épopée | Modules | Exigences |
|---|---|---|
| Rapports et indicateurs | `analytique` (axe, attribution), `surveillance` et `laboratoire` (ports publiés), client (`analytique`) | A.4.7 (par pathogène), A.7.5, B.2.6 |

## Récit
En tant que conseillère en PCI, je veux ventiler un taux (infections de site opératoire, bactériémies…) **par pathogène**, afin de
repérer l'agent qui porte la hausse d'un taux sans exporter les cas.

## Validation au regard du besoin
- **A.4.7** : « taux d'infections de sites chirurgicaux par site, par pathogène ». ST-21 a livré la ventilation par type de chirurgie
  (le site) ; le pathogène manquait (ADR 0033, H-5 de ST-21) : critère ◐.
- Le cas **détecté** garde la référence du résultat de laboratoire qui l'a produit (ST-03) ; ce résultat porte ses **organismes**,
  valeurs du catalogue des organismes que le tenant a désigné (ST-01 bis). Aucun champ nouveau n'est nécessaire.

## Hypothèses (à confirmer : Q-82)
| ID | Hypothèse |
|---|---|
| H-1 | Le pathogène d'un cas est l'**organisme** de la version courante du résultat qui l'a déclenché ; un résultat polymicrobien compte le cas **sous chaque organisme** (la somme des lignes peut dépasser le nombre de cas). |
| H-2 | Un cas **déclaré** (sans résultat) ou dont le résultat n'a pas d'organisme est « **non attribué** ». |
| H-3 | Le **dénominateur** de chaque ligne est celui du taux global (patients-jours ou interventions) : le taux par pathogène se lit « cas à tel agent pour 1 000 jours-présence ». |
| H-4 | Le libellé de l'organisme est celui de sa valeur dans le catalogue désigné ; une valeur absente des 200 premières du catalogue s'affiche par son identifiant. |
| H-5 | L'axe n'est pas nominatif : la permission de lecture des indicateurs suffit (pas de `analytique.ventiler-medecin`). |

## Règles vérifiables
1. Axe `PATHOGENE` accepté pour tout indicateur ; installation obligatoire, comme les autres axes.
2. Au plus 20 000 cas retenus (même plafond qu'à ST-21), sinon refus `analytique.ventilation.trop-de-cas`.
3. Une ligne par organisme rencontré, triée par clé ; numérateur = cas distincts de l'organisme ; dénominateur = celui du taux global.
4. Non attribués = cas sans résultat ou sans organisme.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** deux cas détectés, l'un sur un résultat à SARM, l'autre sur un résultat à SARM et *E. coli*, **lorsque** le taux est ventilé par pathogène, **alors** SARM compte 2 cas, *E. coli* 1, chacun sur le dénominateur global. |
| CA-2 | **Étant donné** un cas déclaré à la main, **alors** il est compté « non attribué ». |
| CA-3 | **Étant donné** l'écran des indicateurs, **lorsque** l'axe « Pathogène » est choisi, **alors** les lignes portent le libellé de l'organisme (axe-core à 0). |
| CA-4 | **Étant donné** un autre tenant, **alors** ses résultats et cas n'entrent jamais dans le calcul (RLS, ports cantonnés au tenant). |

## Conception
- `surveillance` : `StatistiquesCas.resultatsDeclencheurs` (cas retenus, résultat déclencheur éventuel).
- `laboratoire` : `HistoriqueResultats.organismes` (organismes de la version courante de chaque résultat demandé).
- `analytique` : `AxeVentilation.PATHOGENE`, `AttributionPathogenesGestionnaire` (libellés par `CataloguesLaboratoire` et
  `ValeursCatalogue`), branchement dans `CalculerIndicateurVentileGestionnaire`.
- Client : option « Pathogène » de l'axe de ventilation.

## Reste après réponse du client
- Q-82 : règle d'attribution d'un cas polymicrobien (H-1), dénominateur (H-3), regroupement d'organismes (familles, résistances).
