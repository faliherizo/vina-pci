# A.3.5 — Intégrer les mises à jour INSPQ avant leur entrée en vigueur

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 2 fonctionnalités vérifiées par 2 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Une version publiée pour une date future n'agit qu'à cette date | CT-EF019-02 |
| F2 | Une version se simule avant sa publication | CT-EF019-01 |

## Cas de tests

### CT-EF019-02

- **Spécification** : [`e2e/tests/ef019-regles.spec.ts`](../tests/ef019-regles.spec.ts)
- **Test Playwright** : « une version publiée pour une date future n'agit pas sur le résultat reçu avant cette date (A.3.5) »
- **Données** : [`e2e/donnees/a51-surveillance-programmes.json`](../donnees/a51-surveillance-programmes.json), [`e2e/donnees/ef019-regles.json`](../donnees/ef019-regles.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef019-regles.spec.ts -g "une version publiée pour une date future n'agit pas sur le résultat reçu avant cette date \\(A\\.3\\.5\\)"`

```gherkin
# language: fr
Scénario: une version publiée pour une date future n'agit pas sur le résultat reçu avant cette date (A.3.5)
    Étant donné une définition publiée par une autre personne, en vigueur le 2036-01-01 (mise à jour INSPQ anticipée)
    Lorsque le résultat conforme du patient est reçu aujourd'hui
    Alors aucun cas n'est créé pour cette définition
    Et l'écran des définitions affiche « Version 1 en vigueur depuis le 2036-01-01 »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF019-01

- **Spécification** : [`e2e/tests/ef019-regles.spec.ts`](../tests/ef019-regles.spec.ts)
- **Test Playwright** : « un brouillon se simule dans sa modale sur les résultats reçus, sans créer de cas (EFT-004) »
- **Données** : [`e2e/donnees/a51-surveillance-programmes.json`](../donnees/a51-surveillance-programmes.json), [`e2e/donnees/ef019-regles.json`](../donnees/ef019-regles.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef019-regles.spec.ts -g "un brouillon se simule dans sa modale sur les résultats reçus, sans créer de cas \\(EFT-004\\)"`

```gherkin
# language: fr
Scénario: un brouillon se simule dans sa modale sur les résultats reçus, sans créer de cas (EFT-004)
    Étant donné un organisme dédié au jeu, et un patient fictif dont un résultat conforme a été reçu
    Et une définition de cet organisme, version 1 en brouillon
    Lorsque l'administratrice simule le brouillon sur 7 jours de résultats, dans la modale « Simuler la version 1 de … »
    Alors la modale annonce « N résultats évalués, M cas candidats. », avec au moins un cas candidat
    Et aucun cas n'est créé pour cette définition
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
