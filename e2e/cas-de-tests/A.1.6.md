# A.1.6 — Pathogènes émergents, BGN résistants, ESKAPE, influenza, gastro, COVID-19, complications

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 2 fonctionnalités vérifiées par 5 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Un pathogène émergent ajouté au catalogue est surveillé sans redéploiement | CT-A51-EMERGENT |
| F2 | Influenza, gastroentérite, BGN résistants, COVID-19 sont des programmes du catalogue | CT-EF002-INFLUENZA, CT-EF002-GASTRO, CT-A51-A.1.2.9, CT-A51-A.1.2.8 |

## Cas de tests

### CT-A51-EMERGENT

- **Spécification** : [`e2e/tests/a51-surveillance-programmes.spec.ts`](../tests/a51-surveillance-programmes.spec.ts)
- **Test Playwright** : « pathogène émergent ajouté au catalogue (A.1.6, A.6.2) : un résultat conforme fait naître un cas candidat du programme »
- **Données** : [`e2e/donnees/a51-surveillance-programmes.json`](../donnees/a51-surveillance-programmes.json)
- **Exécution** : `cd e2e && npx playwright test tests/a51-surveillance-programmes.spec.ts -g "pathogène émergent ajouté au catalogue \\(A\\.1\\.6, A\\.6\\.2\\) : un résultat conforme fait naître un cas candidat du programme"`

```gherkin
# language: fr
Scénario: pathogène émergent ajouté au catalogue (A.1.6, A.6.2) : un résultat conforme fait naître un cas candidat du programme
    Étant donné le programme « Candida auris » ajouté au catalogue des programmes pendant l'exploitation
    Et sa définition publiée, sans redéploiement de l'application
    Lorsque le laboratoire transmet un résultat « CAUR » sur une plaie
    Alors la fiche du patient présente un cas candidat du nouveau programme
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF002-INFLUENZA

- **Spécification** : [`e2e/tests/ef002-programmes.spec.ts`](../tests/ef002-programmes.spec.ts)
- **Test Playwright** : « un cas « Influenza (EF-002) » se déclare et figure dans la fiche du patient »
- **Données** : [`e2e/donnees/ef002-programmes.json`](../donnees/ef002-programmes.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef002-programmes.spec.ts -g "un cas « Influenza \\(EF-002\\) » se déclare et figure dans la fiche du patient"`

```gherkin
# language: fr
Scénario: un cas « Influenza (EF-002) » se déclare et figure dans la fiche du patient
    Étant donné le programme « Influenza », valeur du catalogue des programmes du tenant (aucun programme figé dans le code)
    Et un patient fictif, avec un cas de ce programme déclaré dans une installation
    Lorsque l'utilisatrice ouvre la fiche du patient
    Alors la table « Cas de surveillance » présente le programme « Influenza »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF002-GASTRO

- **Spécification** : [`e2e/tests/ef002-programmes.spec.ts`](../tests/ef002-programmes.spec.ts)
- **Test Playwright** : « un cas « Gastroentérite (EF-002) » se déclare et figure dans la fiche du patient »
- **Données** : [`e2e/donnees/ef002-programmes.json`](../donnees/ef002-programmes.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef002-programmes.spec.ts -g "un cas « Gastroentérite \\(EF-002\\) » se déclare et figure dans la fiche du patient"`

```gherkin
# language: fr
Scénario: un cas « Gastroentérite (EF-002) » se déclare et figure dans la fiche du patient
    Étant donné le programme « Gastroentérite », valeur du catalogue des programmes du tenant (aucun programme figé dans le code)
    Et un patient fictif, avec un cas de ce programme déclaré dans une installation
    Lorsque l'utilisatrice ouvre la fiche du patient
    Alors la table « Cas de surveillance » présente le programme « Gastroentérite »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-A51-A.1.2.9

- **Spécification** : [`e2e/tests/a51-surveillance-programmes.spec.ts`](../tests/a51-surveillance-programmes.spec.ts)
- **Test Playwright** : « BGNMR (A.1.2.9) : un résultat conforme fait naître un cas candidat du programme »
- **Données** : [`e2e/donnees/a51-surveillance-programmes.json`](../donnees/a51-surveillance-programmes.json)
- **Exécution** : `cd e2e && npx playwright test tests/a51-surveillance-programmes.spec.ts -g "BGNMR \\(A\\.1\\.2\\.9\\) : un résultat conforme fait naître un cas candidat du programme"`

```gherkin
# language: fr
Scénario: BGNMR (A.1.2.9) : un résultat conforme fait naître un cas candidat du programme
    Étant donné les catalogues du laboratoire et des programmes du tenant, avec les codes du système source
    Et un patient fictif admis il y a 6 jours dans une installation dédiée
    Et une définition publiée du programme « BGNMR » : organisme « BGNMR », spécimen « URINE », délai de 48 heures
    Lorsque le laboratoire transmet un résultat « 11475-1 (codé, CWE) » de valeur source « MDRGN », prélevé 72 heures après l'admission
    Alors la fiche du patient présente un cas candidat du programme (alerte visuelle du registre)
    Et l'API rend un cas de cette définition pour le patient
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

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
