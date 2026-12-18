# A.7.3 — Courbes de tendances, taux d'incidence/prévalence

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 3 fonctionnalités vérifiées par 3 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | La courbe de tendance se trace | CT-ST08-03 |
| F2 | Le taux d'incidence se calcule | CT-ST08-01 |
| F3 | Les courbes se comparent | CT-A74-01 |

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

### CT-ST08-01

- **Spécification** : [`e2e/tests/st08-indicateurs.spec.ts`](../tests/st08-indicateurs.spec.ts)
- **Test Playwright** : « un indicateur révisé donne son taux avec sa nouvelle version, sa période et son périmètre (CA-1, CA-5) »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st08-indicateurs.json`](../donnees/st08-indicateurs.json)
- **Exécution** : `cd e2e && npx playwright test tests/st08-indicateurs.spec.ts -g "un indicateur révisé donne son taux avec sa nouvelle version, sa période et son périmètre \\(CA-1, CA-5\\)"`

```gherkin
# language: fr
Scénario: un indicateur révisé donne son taux avec sa nouvelle version, sa période et son périmètre (CA-1, CA-5)
    Étant donné un cas déclaré dans une installation, et un indicateur créé puis révisé dans « Indicateurs »
    Lorsque l'utilisatrice calcule le taux de l'indicateur pour l'installation, écran « Rapports »
    Alors le résultat est un taux « pour 100 », avec la version révisée, la période et l'installation
    Et le numérateur et le dénominateur sont affichés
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
