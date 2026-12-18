# A.4.13 — Indicateurs personnalisables (conformité, incidence) (souhaitable)

**Critère** de l'annexe 7.00, section A · **Souhaitable** · 2 fonctionnalités vérifiées par 2 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Un indicateur se crée et se révise ; son taux porte sa version | CT-ST08-01 |
| F2 | Le taux d'un indicateur s'exporte | CT-ST08-02 |

## Cas de tests

### CT-ST08-01

- **Spécification** : [`e2e/tests/st08-indicateurs.spec.ts`](../tests/st08-indicateurs.spec.ts)
- **Test Playwright** : « un indicateur révisé donne son taux avec sa nouvelle version, sa période et son périmètre (CA-1, CA-5) »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st08-indicateurs.json`](../donnees/st08-indicateurs.json)
- **Exécution** : `cd e2e && npx playwright test tests/st08-indicateurs.spec.ts -g "un indicateur révisé donne son taux avec sa nouvelle version, sa période et son périmètre \\(CA-1, CA-5\\)"`

```gherkin
# language: fr
Scénario: un indicateur révisé donne son taux avec sa nouvelle version, sa période et son périmètre (CA-1, CA-5)
    Étant donné un cas déclaré dans une installation, et un indicateur créé puis révisé dans « Indicateurs »
    Lorsque l'utilisatrice calcule le taux de l'indicateur pour l'installation, écran « Rapports »
    Alors le résultat est un taux « pour 100 », avec la version révisée, la période et l'installation
    Et le numérateur et le dénominateur sont affichés
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST08-02

- **Spécification** : [`e2e/tests/st08-indicateurs.spec.ts`](../tests/st08-indicateurs.spec.ts)
- **Test Playwright** : « le résultat d'un indicateur s'exporte en Excel (EF-009) »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st08-indicateurs.json`](../donnees/st08-indicateurs.json)
- **Exécution** : `cd e2e && npx playwright test tests/st08-indicateurs.spec.ts -g "le résultat d'un indicateur s'exporte en Excel \\(EF-009\\)"`

```gherkin
# language: fr
Scénario: le résultat d'un indicateur s'exporte en Excel (EF-009)
    Étant donné le taux d'un indicateur calculé à l'écran
    Lorsque l'utilisatrice clique « Exporter en XLSX »
    Alors un fichier Excel nommé d'après l'indicateur est remis
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
