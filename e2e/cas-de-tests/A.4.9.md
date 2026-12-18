# A.4.9 — Taux d'infections dus aux organismes résistants et multirésistants

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 1 fonctionnalités vérifiées par 1 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Le taux restreint aux infections confirmées | CT-A41-02 |

## Cas de tests

### CT-A41-02

- **Spécification** : [`e2e/tests/a41-organismes-resistants.spec.ts`](../tests/a41-organismes-resistants.spec.ts)
- **Test Playwright** : « restreint à l'état confirmé, le taux ne compte que les infections confirmées (A.4.9) »
- **Données** : [`e2e/donnees/a41-organismes-resistants.json`](../donnees/a41-organismes-resistants.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json)
- **Exécution** : `cd e2e && npx playwright test tests/a41-organismes-resistants.spec.ts -g "restreint à l'état confirmé, le taux ne compte que les infections confirmées \\(A\\.4\\.9\\)"`

```gherkin
# language: fr
Scénario: restreint à l'état confirmé, le taux ne compte que les infections confirmées (A.4.9)
    Étant donné un indicateur « Infections confirmées à SARM » restreint à l'état « Confirmé », numérateur N
    Et deux patients porteurs déclarés, dont un seul confirmé par une décision
    Lorsque l'utilisatrice calcule le taux de l'indicateur
    Alors le numérateur affiché vaut N + 1
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
