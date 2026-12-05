# ST-45 — Clés d'extraction pour Excel et Power BI (B.2.5)

Récit : [ST-45](../../docs/SQO-2627-034-L_Dossier_Analyse/05_stories/ST-45/01_story_et_analyse.md) · ADR 0049 · Données :
[`st45-extraction.json`](../donnees/st45-extraction.json) · Spécification : [`st45-extraction.spec.ts`](../tests/st45-extraction.spec.ts).

| # | Scénario | Étant donné | Quand | Alors |
|---|---|---|---|---|
| 1 | Émission, lecture, fermeture et révocation (CA-1 à CA-5) | l'administratrice de démonstration (`extraction.utiliser`, `analytique.lire`) | elle émet une clé au libellé unique, la copie, la présente en en-tête `Bearer` au flux des cas, puis à la liste des clés, puis la révoque | la clé et la requête Power Query sont montrées une fois ; le flux répond 200 en `text/csv` ; la liste des clés répond 403 ; la clé apparaît « Active » avec sa dernière utilisation, puis « Révoquée » ; le flux répond alors 401 ; axe-core à 0 dans chaque état |

Les refus propres à l'API (autre tenant, autre personne, clé falsifiée ou mal formée, permission retirée, durée hors bornes) sont prouvés
par `ExtractionControllerTest` sur PostgreSQL réel ; les états de la page (vide, erreur de saisie, erreur de révocation) par
`PageClesExtraction.test.tsx`.
