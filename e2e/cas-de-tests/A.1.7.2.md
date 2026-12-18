# A.1.7.2 — Courbes épidémiologiques, graphiques et tableaux exportables (BMR, PAV, bactériémies)

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 3 fonctionnalités vérifiées par 4 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | La courbe épidémique se trace par pas et par installation | CT-ST08-03 |
| F2 | Deux courbes se comparent pas par pas | CT-A74-01, CT-A74-02 |
| F3 | Le résultat d'un indicateur s'exporte | CT-ST08-02 |

## Cas de tests

### CT-ST08-03

- **Spécification** : [`e2e/tests/st08-indicateurs.spec.ts`](../tests/st08-indicateurs.spec.ts)
- **Test Playwright** : « la courbe épidémique hebdomadaire ventile les cas par installation (CA-4) »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st08-indicateurs.json`](../donnees/st08-indicateurs.json)
- **Exécution** : `cd e2e && npx playwright test tests/st08-indicateurs.spec.ts -g "la courbe épidémique hebdomadaire ventile les cas par installation \\(CA-4\\)"`

```gherkin
# language: fr
Scénario: la courbe épidémique hebdomadaire ventile les cas par installation (CA-4)
    Étant donné un cas déclaré du programme
    Lorsque l'utilisatrice trace la courbe du programme au pas « semaine »
    Alors le tableau « Cas par pas de la période » présente les semaines de la période
    Et le tableau « Cas par installation » présente l'installation avec au moins un cas
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-A74-01

- **Spécification** : [`e2e/tests/a74-comparaison-courbes.spec.ts`](../tests/a74-comparaison-courbes.spec.ts)
- **Test Playwright** : « deux programmes se comparent pas par pas sur la même période »
- **Données** : [`e2e/donnees/a74-comparaison-courbes.json`](../donnees/a74-comparaison-courbes.json), [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/a74-comparaison-courbes.spec.ts -g "deux programmes se comparent pas par pas sur la même période"`

```gherkin
# language: fr
Scénario: deux programmes se comparent pas par pas sur la même période
    Étant donné, dans une installation dédiée, deux cas SARM et un cas ERV déclarés dans la même semaine
    Lorsque l'utilisatrice trace la courbe hebdomadaire du programme « SARM » en la comparant au programme « ERV »
    Alors le tableau « Comparaison des courbes » aligne, pour chaque semaine, les cas des deux programmes
    Et la semaine des cas compte 2 cas SARM et 1 cas ERV
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-A74-02

- **Spécification** : [`e2e/tests/a74-comparaison-courbes.spec.ts`](../tests/a74-comparaison-courbes.spec.ts)
- **Test Playwright** : « sans programme comparé, la courbe reste seule »
- **Données** : [`e2e/donnees/a74-comparaison-courbes.json`](../donnees/a74-comparaison-courbes.json), [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/a74-comparaison-courbes.spec.ts -g "sans programme comparé, la courbe reste seule"`

```gherkin
# language: fr
Scénario: sans programme comparé, la courbe reste seule
    Lorsque l'utilisatrice trace la courbe du programme « SARM » sans comparaison
    Alors aucun tableau « Comparaison des courbes » n'est présenté
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST08-02

- **Spécification** : [`e2e/tests/st08-indicateurs.spec.ts`](../tests/st08-indicateurs.spec.ts)
- **Test Playwright** : « le résultat d'un indicateur s'exporte en Excel (EF-009) »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st08-indicateurs.json`](../donnees/st08-indicateurs.json)
- **Exécution** : `cd e2e && npx playwright test tests/st08-indicateurs.spec.ts -g "le résultat d'un indicateur s'exporte en Excel \\(EF-009\\)"`

```gherkin
# language: fr
Scénario: le résultat d'un indicateur s'exporte en Excel (EF-009)
    Étant donné le taux d'un indicateur calculé à l'écran
    Lorsque l'utilisatrice clique « Exporter en XLSX »
    Alors un fichier Excel nommé d'après l'indicateur est remis
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
