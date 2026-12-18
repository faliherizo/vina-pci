# A.4.11 — Taux de réadmission < 30 jours (souhaitable)

**Critère** de l'annexe 7.00, section A · **Souhaitable** · 3 fonctionnalités vérifiées par 3 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Une réadmission sous le délai figure au détail, avec le taux | CT-ST18-01 |
| F2 | Une réadmission programmée n'est pas comptée | CT-ST18-02 |
| F3 | Chaque refus est expliqué | CT-ST18-03 |

## Cas de tests

### CT-ST18-01

- **Spécification** : [`e2e/tests/st18-readmissions.spec.ts`](../tests/st18-readmissions.spec.ts)
- **Test Playwright** : « une réadmission à 12 jours figure au détail, avec le taux de l'installation »
- **Données** : [`e2e/donnees/st18-readmissions.json`](../donnees/st18-readmissions.json)
- **Exécution** : `cd e2e && npx playwright test tests/st18-readmissions.spec.ts -g "une réadmission à 12 jours figure au détail, avec le taux de l'installation"`

```gherkin
# language: fr
Scénario: une réadmission à 12 jours figure au détail, avec le taux de l'installation
    Étant donné un patient fictif admis puis sorti, puis réadmis 12 jours après sa sortie, par l'ADT
    Lorsque l'utilisatrice calcule le taux de réadmission de l'installation pour le jour de la sortie
    Alors le détail présente la visite index avec l'écart de 12 jours
    Et le taux de réadmission s'affiche « Taux de réadmission : x,xx % »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST18-02

- **Spécification** : [`e2e/tests/st18-readmissions.spec.ts`](../tests/st18-readmissions.spec.ts)
- **Test Playwright** : « une réadmission programmée (PV1-4 élective) n'est pas comptée (ST-33, CA-1) »
- **Données** : [`e2e/donnees/st18-readmissions.json`](../donnees/st18-readmissions.json)
- **Exécution** : `cd e2e && npx playwright test tests/st18-readmissions.spec.ts -g "une réadmission programmée \\(PV1-4 élective\\) n'est pas comptée \\(ST-33, CA-1\\)"`

```gherkin
# language: fr
Scénario: une réadmission programmée (PV1-4 élective) n'est pas comptée (ST-33, CA-1)
    Étant donné un patient sorti puis réadmis de façon programmée (PV1-4 élective)
    Lorsque l'utilisatrice calcule le taux de réadmission de l'installation
    Alors le taux s'affiche et la visite index ne figure pas au détail
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST18-03

- **Spécification** : [`e2e/tests/st18-readmissions.spec.ts`](../tests/st18-readmissions.spec.ts)
- **Test Playwright** : « chaque refus est expliqué et l'écran reste conforme : installation manquante, délai hors bornes (CA-4) »
- **Données** : [`e2e/donnees/st18-readmissions.json`](../donnees/st18-readmissions.json)
- **Exécution** : `cd e2e && npx playwright test tests/st18-readmissions.spec.ts -g "chaque refus est expliqué et l'écran reste conforme : installation manquante, délai hors bornes \\(CA-4\\)"`

```gherkin
# language: fr
Scénario: chaque refus est expliqué et l'écran reste conforme : installation manquante, délai hors bornes (CA-4)
    Lorsque l'utilisatrice calcule le taux sans installation
    Alors une alerte explique le refus
    Lorsqu'elle saisit un délai de réadmission hors bornes
    Alors le délai est refusé avec un message qui dit quoi corriger
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
