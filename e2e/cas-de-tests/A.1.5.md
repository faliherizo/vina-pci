# A.1.5 — Taux d'incidence en temps réel par unité, médecin, groupe de patients

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 2 fonctionnalités vérifiées par 4 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Le taux se ventile par spécialité (groupe de patients, médecin) | CT-A15-01 |
| F2 | Le taux se ventile par période financière, paginé | CT-ST16B-01, CT-ST16B-02, CT-ST16B-03 |

## Cas de tests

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

### CT-ST16B-01

- **Spécification** : [`e2e/tests/st16-taux-ventiles.spec.ts`](../tests/st16-taux-ventiles.spec.ts)
- **Test Playwright** : « un exercice proposé en 13 périodes ventile le taux par période financière, dix périodes par page (CA-7, ST-58) »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st16-taux-ventiles.json`](../donnees/st16-taux-ventiles.json)
- **Exécution** : `cd e2e && npx playwright test tests/st16-taux-ventiles.spec.ts -g "un exercice proposé en 13 périodes ventile le taux par période financière, dix périodes par page \\(CA-7, ST-58\\)"`

```gherkin
# language: fr
Scénario: un exercice proposé en 13 périodes ventile le taux par période financière, dix périodes par page (CA-7, ST-58)
    Étant donné un exercice financier proposé en 13 périodes dans « Calendrier financier »
    Lorsque l'utilisatrice calcule le taux de l'indicateur, ventilé par période financière
    Alors le tableau présente 10 périodes sur la première page, la période 1 en tête
    Et le bouton « Page suivante » est actif
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST16B-02

- **Spécification** : [`e2e/tests/st16-taux-ventiles.spec.ts`](../tests/st16-taux-ventiles.spec.ts)
- **Test Playwright** : « la treizième période financière est sur la seconde page, conforme une fois paginée (CA-7, ST-58) »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st16-taux-ventiles.json`](../donnees/st16-taux-ventiles.json)
- **Exécution** : `cd e2e && npx playwright test tests/st16-taux-ventiles.spec.ts -g "la treizième période financière est sur la seconde page, conforme une fois paginée \\(CA-7, ST-58\\)"`

```gherkin
# language: fr
Scénario: la treizième période financière est sur la seconde page, conforme une fois paginée (CA-7, ST-58)
    Étant donné le même taux ventilé par période financière
    Lorsque l'utilisatrice passe à la page suivante
    Alors la seconde page présente les 3 dernières périodes, dont la treizième
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST16B-03

- **Spécification** : [`e2e/tests/st16-taux-ventiles.spec.ts`](../tests/st16-taux-ventiles.spec.ts)
- **Test Playwright** : « des périodes non contiguës sont refusées sur la première période fautive (CA-8) »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st16-taux-ventiles.json`](../donnees/st16-taux-ventiles.json)
- **Exécution** : `cd e2e && npx playwright test tests/st16-taux-ventiles.spec.ts -g "des périodes non contiguës sont refusées sur la première période fautive \\(CA-8\\)"`

```gherkin
# language: fr
Scénario: des périodes non contiguës sont refusées sur la première période fautive (CA-8)
    Étant donné la modale « Définir un exercice », deux périodes séparées par un trou
    Lorsque l'administratrice enregistre l'exercice
    Alors la période 2 est marquée invalide (aria-invalid) avec le message de contiguïté
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
