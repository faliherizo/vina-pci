# A.4.8 — Rapport de mortalité (souhaitable)

**Critère** de l'annexe 7.00, section A · **Souhaitable** · 1 fonctionnalités vérifiées par 1 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Le rapport de mortalité présente cause et diagnostic des 30 jours, par installation | CT-ST22-02 |

## Cas de tests

### CT-ST22-02

- **Spécification** : [`e2e/tests/st22-mortalite.spec.ts`](../tests/st22-mortalite.spec.ts)
- **Test Playwright** : « le rapport de mortalité montre la cause et le diagnostic des 30 jours, filtré par installation »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st22-mortalite.json`](../donnees/st22-mortalite.json)
- **Exécution** : `cd e2e && npx playwright test tests/st22-mortalite.spec.ts -g "le rapport de mortalité montre la cause et le diagnostic des 30 jours, filtré par installation"`

```gherkin
# language: fr
Scénario: le rapport de mortalité montre la cause et le diagnostic des 30 jours, filtré par installation
    Étant donné un décès survenu dans les 30 jours d'un cas, dans une installation
    Lorsque l'utilisatrice produit le rapport de mortalité filtré par installation
    Alors le rapport présente la cause du décès et le diagnostic des 30 jours
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
