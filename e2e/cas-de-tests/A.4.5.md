# A.4.5 — Interroger toutes les installations, filtrer par infection, installation, unité, service, médecin

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 2 fonctionnalités vérifiées par 3 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Toutes les installations s'interrogent ; la portée limite la vue | CT-EF017-01, CT-EF017-02 |
| F2 | Le taux se filtre par installation et se ventile par spécialité | CT-A15-01 |

## Cas de tests

### CT-EF017-01

- **Spécification** : [`e2e/tests/ef017-portee-installation.spec.ts`](../tests/ef017-portee-installation.spec.ts)
- **Test Playwright** : « une conseillère limitée à Gatineau ne voit que le cas de Gatineau »
- **Données** : [`e2e/donnees/ef017-portee-installation.json`](../donnees/ef017-portee-installation.json), [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef017-portee-installation.spec.ts -g "une conseillère limitée à Gatineau ne voit que le cas de Gatineau"`

```gherkin
# language: fr
Scénario: une conseillère limitée à Gatineau ne voit que le cas de Gatineau
    Étant donné deux installations, « Hull » et « Gatineau », et un cas dans chacune pour un même patient fictif
    Et un rôle de lecture des cas attribué à une nouvelle utilisatrice pour « Gatineau » seulement
    Lorsque cette conseillère ouvre la fiche du patient
    Alors la section « Cas de surveillance » ne présente que le cas de « Gatineau »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF017-02

- **Spécification** : [`e2e/tests/ef017-portee-installation.spec.ts`](../tests/ef017-portee-installation.spec.ts)
- **Test Playwright** : « l'administratrice régionale voit les cas des deux installations »
- **Données** : [`e2e/donnees/ef017-portee-installation.json`](../donnees/ef017-portee-installation.json), [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef017-portee-installation.spec.ts -g "l'administratrice régionale voit les cas des deux installations"`

```gherkin
# language: fr
Scénario: l'administratrice régionale voit les cas des deux installations
    Lorsque l'administratrice régionale ouvre la même fiche
    Alors les cas de « Hull » et de « Gatineau » y figurent : toutes les installations s'interrogent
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
