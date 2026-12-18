# A.7.4 — Comparer des courbes de tendances

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 2 fonctionnalités vérifiées par 6 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Deux programmes se comparent pas par pas | CT-A74-01, CT-A74-02 |
| F2 | Une courbe se compare à l'année précédente et à d'autres installations | CT-ST35-01, CT-ST35-02, CT-ST35-03, CT-ST35-04 |

## Cas de tests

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

### CT-ST35-01

- **Spécification** : [`e2e/tests/st35-comparaison-courbes.spec.ts`](../tests/st35-comparaison-courbes.spec.ts)
- **Test Playwright** : « la courbe d'une installation se superpose à celle de l'année précédente, pas par pas »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st35-comparaison-courbes.json`](../donnees/st35-comparaison-courbes.json)
- **Exécution** : `cd e2e && npx playwright test tests/st35-comparaison-courbes.spec.ts -g "la courbe d'une installation se superpose à celle de l'année précédente, pas par pas"`

```gherkin
# language: fr
Scénario: la courbe d'une installation se superpose à celle de l'année précédente, pas par pas
    Étant donné des cas d'une installation sur la période et sur la même période de l'année précédente
    Lorsque l'utilisatrice trace la courbe en la comparant à l'année précédente
    Alors chaque pas présente le nombre de cas de l'année et celui de l'année précédente
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST35-02

- **Spécification** : [`e2e/tests/st35-comparaison-courbes.spec.ts`](../tests/st35-comparaison-courbes.spec.ts)
- **Test Playwright** : « plusieurs installations se comparent sur la même période »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st35-comparaison-courbes.json`](../donnees/st35-comparaison-courbes.json)
- **Exécution** : `cd e2e && npx playwright test tests/st35-comparaison-courbes.spec.ts -g "plusieurs installations se comparent sur la même période"`

```gherkin
# language: fr
Scénario: plusieurs installations se comparent sur la même période
    Lorsque l'utilisatrice coche plusieurs installations et trace la courbe
    Alors chaque installation a sa série, alignée sur les mêmes pas
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST35-03

- **Spécification** : [`e2e/tests/st35-comparaison-courbes.spec.ts`](../tests/st35-comparaison-courbes.spec.ts)
- **Test Playwright** : « tous les hôpitaux se comparent entre eux, en petits multiples au-delà de six »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st35-comparaison-courbes.json`](../donnees/st35-comparaison-courbes.json)
- **Exécution** : `cd e2e && npx playwright test tests/st35-comparaison-courbes.spec.ts -g "tous les hôpitaux se comparent entre eux, en petits multiples au-delà de six"`

```gherkin
# language: fr
Scénario: tous les hôpitaux se comparent entre eux, en petits multiples au-delà de six
    Lorsque l'utilisatrice compare toutes les installations (plus de six)
    Alors les courbes se présentent en petits multiples, une par installation
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST35-04

- **Spécification** : [`e2e/tests/st35-comparaison-courbes.spec.ts`](../tests/st35-comparaison-courbes.spec.ts)
- **Test Playwright** : « une seule installation cochée est refusée sur le groupe des installations »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st35-comparaison-courbes.json`](../donnees/st35-comparaison-courbes.json)
- **Exécution** : `cd e2e && npx playwright test tests/st35-comparaison-courbes.spec.ts -g "une seule installation cochée est refusée sur le groupe des installations"`

```gherkin
# language: fr
Scénario: une seule installation cochée est refusée sur le groupe des installations
    Lorsque l'utilisatrice ne coche qu'une installation pour une comparaison
    Alors le groupe des installations est refusé avec un message qui dit quoi corriger
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
