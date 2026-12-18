# A.4.7 — Taux d'infections de sites chirurgicaux par site, par pathogène

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 3 fonctionnalités vérifiées par 3 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Le taux d'ISO se ventile par chirurgien | CT-ST37-03 |
| F2 | Le taux se ventile par pathogène | CT-EF007-01 |
| F3 | L'intervention garde son type de chirurgie (site) | CT-ST21-01 |

## Cas de tests

### CT-ST37-03

- **Spécification** : [`e2e/tests/st37-chirurgien.spec.ts`](../tests/st37-chirurgien.spec.ts)
- **Test Playwright** : « le taux d'ISO se ventile par chirurgien nommé »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st03bis-expositions.json`](../donnees/st03bis-expositions.json), [`e2e/donnees/st37-chirurgien.json`](../donnees/st37-chirurgien.json)
- **Exécution** : `cd e2e && npx playwright test tests/st37-chirurgien.spec.ts -g "le taux d'ISO se ventile par chirurgien nommé"`

```gherkin
# language: fr
Scénario: le taux d'ISO se ventile par chirurgien nommé
    Étant donné deux interventions de « Dre Roy » et une de « Dr Lavoie » en octobre
    Et un cas d'ISO débutant 10 jours après l'intervention de « Dr Lavoie »
    Lorsque l'utilisatrice calcule l'indicateur d'ISO par 100 interventions, ventilé par « Chirurgien »
    Alors « Dre Roy (code) » compte 0 cas sur 2 interventions (numérateur et dénominateur affichés)
    Et « Dr Lavoie (code) » compte 1 cas sur 1 intervention
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF007-01

- **Spécification** : [`e2e/tests/ef007-pathogene.spec.ts`](../tests/ef007-pathogene.spec.ts)
- **Test Playwright** : « le cas détecté compte sous son organisme, le cas déclaré sans résultat « non attribué » »
- **Données** : [`e2e/donnees/a51-surveillance-programmes.json`](../donnees/a51-surveillance-programmes.json), [`e2e/donnees/ef007-pathogene.json`](../donnees/ef007-pathogene.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef007-pathogene.spec.ts -g "le cas détecté compte sous son organisme, le cas déclaré sans résultat « non attribué »"`

```gherkin
# language: fr
Scénario: le cas détecté compte sous son organisme, le cas déclaré sans résultat « non attribué »
    Étant donné un cas détecté sur un résultat SARM et un cas du même programme déclaré sans résultat
    Et un indicateur du programme rapporté aux patients-jours
    Lorsque l'utilisatrice calcule le taux sur les 30 derniers jours, ventilé par « Pathogène »
    Alors le tableau « Taux par Pathogène » présente la ligne « SARM »
    Et la ligne « Non attribué (cas sans séjour ou sans valeur) »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST21-01

- **Spécification** : [`e2e/tests/st21-interventions.spec.ts`](../tests/st21-interventions.spec.ts)
- **Test Playwright** : « une intervention déclarée dans la fiche conserve son type de chirurgie »
- **Données** : [`e2e/donnees/st03bis-expositions.json`](../donnees/st03bis-expositions.json), [`e2e/donnees/st21-interventions.json`](../donnees/st21-interventions.json)
- **Exécution** : `cd e2e && npx playwright test tests/st21-interventions.spec.ts -g "une intervention déclarée dans la fiche conserve son type de chirurgie"`

```gherkin
# language: fr
Scénario: une intervention déclarée dans la fiche conserve son type de chirurgie
    Étant donné le type d'exposition « Intervention chirurgicale » dénombré en interventions, et une installation dédiée
    Lorsque l'utilisatrice déclare, dans la fiche d'un patient, une intervention de type « HANCHE », sans chirurgien
    Alors la liste des expositions présente « HANCHE »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
