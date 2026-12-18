# A.1.2.8 — Résultats COVID-19 reçus en texte

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 1 fonctionnalités vérifiées par 1 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Un résultat COVID-19 reçu en texte fait naître un cas candidat | CT-A51-A.1.2.8 |

## Cas de tests

### CT-A51-A.1.2.8

- **Spécification** : [`e2e/tests/a51-surveillance-programmes.spec.ts`](../tests/a51-surveillance-programmes.spec.ts)
- **Test Playwright** : « COVID-19, résultat textuel (A.1.2.8) : un résultat conforme fait naître un cas candidat du programme »
- **Données** : [`e2e/donnees/a51-surveillance-programmes.json`](../donnees/a51-surveillance-programmes.json)
- **Exécution** : `cd e2e && npx playwright test tests/a51-surveillance-programmes.spec.ts -g "COVID-19, résultat textuel \\(A\\.1\\.2\\.8\\) : un résultat conforme fait naître un cas candidat du programme"`

```gherkin
# language: fr
Scénario: COVID-19, résultat textuel (A.1.2.8) : un résultat conforme fait naître un cas candidat du programme
    Étant donné les catalogues du laboratoire et des programmes du tenant, avec les codes du système source
    Et un patient fictif admis il y a 6 jours dans une installation dédiée
    Et une définition publiée du programme « COVID-19, résultat textuel » : organisme « SARS-COV-2 », spécimen « NASOPHARYNX », délai de 48 heures
    Lorsque le laboratoire transmet un résultat « 94500-6 (texte, ST) » de valeur source « DETECTE », prélevé 72 heures après l'admission
    Alors la fiche du patient présente un cas candidat du programme (alerte visuelle du registre)
    Et l'API rend un cas de cette définition pour le patient
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
