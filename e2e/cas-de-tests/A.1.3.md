# A.1.3 — Infections de sites opératoires (souhaitable)

**Critère** de l'annexe 7.00, section A · **Souhaitable** · 2 fonctionnalités vérifiées par 3 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Une intervention chirurgicale se déclare avec son type de chirurgie | CT-ST21-01, CT-EF003-INTERVENTION |
| F2 | Le taux d'ISO se ventile par chirurgien | CT-ST37-03 |

## Cas de tests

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

### CT-EF003-INTERVENTION

- **Spécification** : [`e2e/tests/ef003-procedures.spec.ts`](../tests/ef003-procedures.spec.ts)
- **Test Playwright** : « une exposition « Intervention chirurgicale » (infection de site opératoire (ISO)) se déclare dans la fiche du patient »
- **Données** : [`e2e/donnees/ef003-procedures.json`](../donnees/ef003-procedures.json), [`e2e/donnees/st03bis-expositions.json`](../donnees/st03bis-expositions.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef003-procedures.spec.ts -g "une exposition « Intervention chirurgicale » \\(infection de site opératoire \\(ISO\\)\\) se déclare dans la fiche du patient"`

```gherkin
# language: fr
Scénario: une exposition « Intervention chirurgicale » (infection de site opératoire (ISO)) se déclare dans la fiche du patient
    Étant donné le catalogue des types d'exposition désigné par le tenant
    Et un patient fictif dont l'utilisatrice ouvre la fiche
    Lorsqu'elle déclare, par la modale « Déclarer une exposition », une exposition « Intervention chirurgicale » : installation, début
    Alors la modale se ferme
    Et la fiche propose « Retirer l'exposition Intervention chirurgicale » : l'exposition à risque de infection de site opératoire (ISO) est suivie
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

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
