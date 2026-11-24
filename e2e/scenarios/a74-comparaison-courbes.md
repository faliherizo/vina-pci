# A.7.3 et A.7.4 — Courbes de tendance comparées

**Exigences.** A.7.3 (courbes de tendance et taux d'incidence), A.7.4 (comparer des courbes de tendance), A.1.7.2 (courbes
épidémiologiques et tableaux) ; EF-008.
**Spécification** `e2e/tests/a74-comparaison-courbes.spec.ts` · **données** `e2e/donnees/a74-comparaison-courbes.json`.

```gherkin
# language: fr
Fonctionnalité: Comparaison de deux courbes dans l'écran Rapports et analyses

  Contexte:
    Étant donné deux programmes du catalogue, « SARM » et « ERV »
    Et, dans une installation dédiée, deux cas SARM et un cas ERV déclarés dans la même semaine

  Scénario: Deux programmes se comparent semaine par semaine
    Lorsque l'utilisatrice trace la courbe hebdomadaire du programme « SARM » en la comparant au programme « ERV »
    Alors le tableau « Comparaison des courbes » aligne, pour chaque semaine, les cas des deux programmes
    Et la semaine des cas compte 2 cas SARM et 1 cas ERV
    Et l'écran ne présente aucune violation d'accessibilité

  Scénario: Sans programme de comparaison, la courbe reste seule
    Lorsque l'utilisatrice trace la courbe du programme « SARM » sans comparaison
    Alors aucun tableau « Comparaison des courbes » n'est présenté
```
