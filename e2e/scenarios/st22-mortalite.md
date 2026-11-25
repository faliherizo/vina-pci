# ST-22 — Décès du patient et rapport de mortalité (A.4.6, A.4.8)

Récit : [ST-22](../../docs/SQO-2627-034-L_Dossier_Analyse/05_stories/ST-22/01_story_et_analyse.md) · ADR 0034 · Données :
[`st22-mortalite.json`](../donnees/st22-mortalite.json) · Spécification : [`st22-mortalite.spec.ts`](../tests/st22-mortalite.spec.ts).

| # | Scénario | Étant donné | Quand | Alors |
|---|---|---|---|---|
| 1 | Déclaration dans la fiche (CA-1) | un patient sans décès, l'installation fixe du jeu | la conseillère déclare le décès (installation, date, cause unique, imputabilité « attribuable ») | la section « Décès » montre la cause et l'imputabilité, le bouton « Déclarer le décès » disparaît ; axe-core à 0 avant et après |
| 2 | Rapport filtré par installation (CA-2, CA-4) | une installation unique au tir, un cas débuté le 5 octobre et un décès le 20 octobre pour le même patient | le rapport d'octobre est affiché pour cette installation | totaux : 1 décès, 1 attribuable ; la ligne porte la cause, l'imputabilité, le cas du 5 octobre et le lien vers la fiche, sans nom ; axe-core à 0 |

Le cas déclaré par l'API n'a pas d'admission : son acquisition reste « indéterminée » et le décès n'est pas compté parmi les
associés (la fenêtre de 30 jours et l'association nosocomiale sont prouvées par `LienInfectionTest` et le scénario BDD).
