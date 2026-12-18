# A.1.2.4 — SARM (infection et colonisation)

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 2 fonctionnalités vérifiées par 2 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Un SARM conforme fait naître un cas candidat du programme | CT-A51-A.1.2.4 |
| F2 | Le programme SARM (colonisation et infection) reçoit ses cas dans la fiche | CT-EF002-SARM |

## Cas de tests

### CT-A51-A.1.2.4

- **Spécification** : [`e2e/tests/a51-surveillance-programmes.spec.ts`](../tests/a51-surveillance-programmes.spec.ts)
- **Test Playwright** : « SARM (A.1.2.4) : un résultat conforme fait naître un cas candidat du programme »
- **Données** : [`e2e/donnees/a51-surveillance-programmes.json`](../donnees/a51-surveillance-programmes.json)
- **Exécution** : `cd e2e && npx playwright test tests/a51-surveillance-programmes.spec.ts -g "SARM \\(A\\.1\\.2\\.4\\) : un résultat conforme fait naître un cas candidat du programme"`

```gherkin
# language: fr
Scénario: SARM (A.1.2.4) : un résultat conforme fait naître un cas candidat du programme
    Étant donné les catalogues du laboratoire et des programmes du tenant, avec les codes du système source
    Et un patient fictif admis il y a 6 jours dans une installation dédiée
    Et une définition publiée du programme « SARM » : organisme « SARM », spécimen « ECOUV-NASAL », délai de 48 heures
    Lorsque le laboratoire transmet un résultat « 11475-1 (codé, CWE) » de valeur source « MRSA », prélevé 72 heures après l'admission
    Alors la fiche du patient présente un cas candidat du programme (alerte visuelle du registre)
    Et l'API rend un cas de cette définition pour le patient
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF002-SARM

- **Spécification** : [`e2e/tests/ef002-programmes.spec.ts`](../tests/ef002-programmes.spec.ts)
- **Test Playwright** : « un cas « SARM — colonisation et infection (EF-002) » se déclare et figure dans la fiche du patient »
- **Données** : [`e2e/donnees/ef002-programmes.json`](../donnees/ef002-programmes.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef002-programmes.spec.ts -g "un cas « SARM — colonisation et infection \\(EF-002\\) » se déclare et figure dans la fiche du patient"`

```gherkin
# language: fr
Scénario: un cas « SARM — colonisation et infection (EF-002) » se déclare et figure dans la fiche du patient
    Étant donné le programme « SARM — colonisation et infection », valeur du catalogue des programmes du tenant (aucun programme figé dans le code)
    Et un patient fictif, avec un cas de ce programme déclaré dans une installation
    Lorsque l'utilisatrice ouvre la fiche du patient
    Alors la table « Cas de surveillance » présente le programme « SARM — colonisation et infection »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
