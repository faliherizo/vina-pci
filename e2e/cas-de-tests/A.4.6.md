# A.4.6 — Mortalité liée aux infections (souhaitable)

**Critère** de l'annexe 7.00, section A · **Souhaitable** · 1 fonctionnalités vérifiées par 2 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Le décès se déclare dans la fiche ou se reçoit de l'ADT | CT-ST22-01, CT-ST22-03 |

## Cas de tests

### CT-ST22-01

- **Spécification** : [`e2e/tests/st22-mortalite.spec.ts`](../tests/st22-mortalite.spec.ts)
- **Test Playwright** : « un décès déclaré dans la fiche s'affiche et ne peut plus être déclaré une seconde fois »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st22-mortalite.json`](../donnees/st22-mortalite.json)
- **Exécution** : `cd e2e && npx playwright test tests/st22-mortalite.spec.ts -g "un décès déclaré dans la fiche s'affiche et ne peut plus être déclaré une seconde fois"`

```gherkin
# language: fr
Scénario: un décès déclaré dans la fiche s'affiche et ne peut plus être déclaré une seconde fois
    Étant donné un patient fictif dont l'utilisatrice ouvre la fiche
    Lorsqu'elle déclare son décès (date, cause)
    Alors la fiche affiche le décès
    Et la déclaration d'un second décès n'est plus proposée
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST22-03

- **Spécification** : [`e2e/tests/st22-mortalite.spec.ts`](../tests/st22-mortalite.spec.ts)
- **Test Playwright** : « un décès reçu de l'ADT (PID-29, PID-30) s'affiche « reçu de l'ADT » puis se complète dans la fiche (ST-34) »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st22-mortalite.json`](../donnees/st22-mortalite.json)
- **Exécution** : `cd e2e && npx playwright test tests/st22-mortalite.spec.ts -g "un décès reçu de l'ADT \\(PID-29, PID-30\\) s'affiche « reçu de l'ADT » puis se complète dans la fiche \\(ST-34\\)"`

```gherkin
# language: fr
Scénario: un décès reçu de l'ADT (PID-29, PID-30) s'affiche « reçu de l'ADT » puis se complète dans la fiche (ST-34)
    Étant donné un message ADT portant la date et l'indicateur de décès (PID-29, PID-30)
    Lorsque l'utilisatrice ouvre la fiche du patient
    Alors le décès s'affiche « reçu de l'ADT »
    Et l'utilisatrice le complète (cause) dans la fiche
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
