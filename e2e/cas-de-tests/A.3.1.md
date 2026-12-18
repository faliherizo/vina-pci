# A.3.1 — Normes et nomenclature SPIN

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 1 fonctionnalités vérifiées par 1 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Le jeu de référence se traduit dans la nomenclature SPIN de l'organisation | CT-A31-01 |

## Cas de tests

### CT-A31-01

- **Spécification** : [`e2e/tests/a31-nomenclature-spin.spec.ts`](../tests/a31-nomenclature-spin.spec.ts)
- **Test Playwright** : « le jeu de référence se traduit dans la nomenclature de l'organisation et s'importe en brouillons »
- **Données** : [`e2e/donnees/a31-nomenclature-spin.json`](../donnees/a31-nomenclature-spin.json)
- **Exécution** : `cd e2e && npx playwright test tests/a31-nomenclature-spin.spec.ts -g "le jeu de référence se traduit dans la nomenclature de l'organisation et s'importe en brouillons"`

```gherkin
# language: fr
Scénario: le jeu de référence se traduit dans la nomenclature de l'organisation et s'importe en brouillons
    Étant donné une organisation neuve, son catalogue des programmes à la nomenclature SPIN (BACTERIEMIES, DACD, BMR), désigné
    Et ses catalogues du laboratoire portant les codes SARM, CDIFF, ERV et HEMOCULTURE
    Et l'écran des définitions qui propose « Importer 3 définitions en brouillons »
    Lorsque l'utilisatrice confirme l'import
    Alors chacun des trois exemples de règles figure dans la liste, avec le code de son programme SPIN
    Et chacun est un brouillon : « Aucune version publiée · brouillon 1 »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
