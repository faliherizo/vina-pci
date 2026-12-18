# A.7.5 — Croiser les domaines pour détecter des corrélations (souhaitable)

**Critère** de l'annexe 7.00, section A · **Souhaitable** · 2 fonctionnalités vérifiées par 3 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Un domaine se croise avec la période financière | CT-ST27-01, CT-ST27-02 |
| F2 | Le taux se ventile par spécialité | CT-A15-01 |

## Cas de tests

### CT-ST27-01

- **Spécification** : [`e2e/tests/st27-ventilation-par-periode.spec.ts`](../tests/st27-ventilation-par-periode.spec.ts)
- **Test Playwright** : « la spécialité se croise avec chaque période, dans une région défilable sans déborder la page (CA-1, CA-3) »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st27-ventilation-par-periode.json`](../donnees/st27-ventilation-par-periode.json)
- **Exécution** : `cd e2e && npx playwright test tests/st27-ventilation-par-periode.spec.ts -g "la spécialité se croise avec chaque période, dans une région défilable sans déborder la page \\(CA-1, CA-3\\)"`

```gherkin
# language: fr
Scénario: la spécialité se croise avec chaque période, dans une région défilable sans déborder la page (CA-1, CA-3)
    Étant donné un indicateur et des cas sur plusieurs périodes financières
    Lorsque l'utilisatrice calcule le taux ventilé par spécialité, croisé avec la période financière
    Alors le tableau croise chaque spécialité avec chaque période (corrélation entre domaines)
    Et le tableau défile dans sa propre région, sans débordement de la page
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST27-02

- **Spécification** : [`e2e/tests/st27-ventilation-par-periode.spec.ts`](../tests/st27-ventilation-par-periode.spec.ts)
- **Test Playwright** : « la période financière ne se croise pas avec elle-même (CA-2) »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st27-ventilation-par-periode.json`](../donnees/st27-ventilation-par-periode.json)
- **Exécution** : `cd e2e && npx playwright test tests/st27-ventilation-par-periode.spec.ts -g "la période financière ne se croise pas avec elle-même \\(CA-2\\)"`

```gherkin
# language: fr
Scénario: la période financière ne se croise pas avec elle-même (CA-2)
    Lorsque l'utilisatrice choisit la période financière comme premier axe
    Alors elle n'est pas proposée comme second axe de croisement
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-A15-01

- **Spécification** : [`e2e/tests/a15-ventilation-specialite.spec.ts`](../tests/a15-ventilation-specialite.spec.ts)
- **Test Playwright** : « le taux de l'indicateur se ventile par spécialité du séjour »
- **Données** : [`e2e/donnees/a15-ventilation-specialite.json`](../donnees/a15-ventilation-specialite.json), [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st16-sejours.json`](../donnees/st16-sejours.json)
- **Exécution** : `cd e2e && npx playwright test tests/a15-ventilation-specialite.spec.ts -g "le taux de l'indicateur se ventile par spécialité du séjour"`

```gherkin
# language: fr
Scénario: le taux de l'indicateur se ventile par spécialité du séjour
    Étant donné un indicateur rapporté aux patients-jours pour un programme du catalogue
    Et un patient fictif admis en médecine interne (« MED ») par l'ADT, avec un cas du programme pendant son séjour
    Lorsque l'utilisatrice calcule le taux pour l'installation, ventilé par « Spécialité »
    Alors le tableau « Taux par Spécialité » présente la ligne « Médecine interne »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
