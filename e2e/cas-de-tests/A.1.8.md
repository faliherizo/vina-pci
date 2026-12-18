# A.1.8 — Taux par 1 000 / 10 000 jours-présence, par service, médecin, unité, établissement, période financière, année

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 2 fonctionnalités vérifiées par 4 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Un taux se calcule par 1 000 patients-jours, par installation et période | CT-A41-01 |
| F2 | Le taux se ventile par période financière | CT-ST16B-01, CT-ST16B-02, CT-ST16B-03 |

## Cas de tests

### CT-A41-01

- **Spécification** : [`e2e/tests/a41-organismes-resistants.spec.ts`](../tests/a41-organismes-resistants.spec.ts)
- **Test Playwright** : « chaque patient porteur d'un organisme résistant est compté au numérateur, avec le taux de la période (A.4.1, A.4.4) »
- **Données** : [`e2e/donnees/a41-organismes-resistants.json`](../donnees/a41-organismes-resistants.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json)
- **Exécution** : `cd e2e && npx playwright test tests/a41-organismes-resistants.spec.ts -g "chaque patient porteur d'un organisme résistant est compté au numérateur, avec le taux de la période \\(A\\.4\\.1, A\\.4\\.4\\)"`

```gherkin
# language: fr
Scénario: chaque patient porteur d'un organisme résistant est compté au numérateur, avec le taux de la période (A.4.1, A.4.4)
    Étant donné un indicateur « Patients porteurs de SARM » rapporté aux patients-jours, pour 1 000, sur tous les états
    Et son numérateur N lu sur l'installation pour les 30 derniers jours
    Et deux patients fictifs admis il y a 5 jours, chacun avec un cas SARM déclaré il y a 2 jours
    Lorsque l'utilisatrice calcule le taux dans l'écran « Rapports », pour l'installation et la période
    Alors le numérateur affiché vaut N + 2
    Et le résultat est un taux « … pour 1000 »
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
