# A.4.1 — Comptabiliser les patients colonisés ou infectés par un organisme résistant

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 1 fonctionnalités vérifiées par 1 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Chaque patient porteur d'un organisme résistant compte au numérateur | CT-A41-01 |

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
