# A.3.2 — Classifier selon SPIN et transmettre automatiquement

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 2 fonctionnalités vérifiées par 2 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | La décision d'un cas prépare une transmission SI-SPIN classée selon sa nature | CT-ST07A-01 |
| F2 | La transmission est envoyée et accusée automatiquement | CT-ST44-01 |

## Cas de tests

### CT-ST07A-01

- **Spécification** : [`e2e/tests/st07a-transmissions.spec.ts`](../tests/st07a-transmissions.spec.ts)
- **Test Playwright** : « le déclencheur désigné dans l'interface prépare une transmission en attente à la décision d'un cas (règle 1, CA-1, CA-2 bis ; ST-28 CA-5) »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st07a-transmissions.json`](../donnees/st07a-transmissions.json)
- **Exécution** : `cd e2e && npx playwright test tests/st07a-transmissions.spec.ts -g "le déclencheur désigné dans l'interface prépare une transmission en attente à la décision d'un cas \\(règle 1, CA-1, CA-2 bis ; ST-28 CA-5\\)"`

```gherkin
# language: fr
Scénario: le déclencheur désigné dans l'interface prépare une transmission en attente à la décision d'un cas (règle 1, CA-1, CA-2 bis ; ST-28 CA-5)
    Étant donné l'écran « Transmissions » où l'administratrice désigne l'état déclencheur « Confirmé », le programme et la case d'admission
    Et le message « enregistré » qui confirme le déclencheur
    Et un patient fictif avec un cas déclaré du programme
    Lorsque le cas est confirmé (décision du workflow)
    Alors une transmission SI-SPIN « en attente » est préparée pour le cas, classée selon la nature SPIN
    Et la liste des transmissions présente son statut, sa destination et sa nature
    Et le déclencheur reste affiché tel qu'enregistré
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST44-01

- **Spécification** : [`e2e/tests/st44-simulateurs.spec.ts`](../tests/st44-simulateurs.spec.ts)
- **Test Playwright** : « un message conforme est accepté (MSA AA) : la transmission passe à TRANSMISE (B.7.3, ADR 0022) »
- **Données** : [`e2e/donnees/st01bis-resultats.json`](../donnees/st01bis-resultats.json), [`e2e/donnees/st44-simulateurs.json`](../donnees/st44-simulateurs.json)
- **Exécution** : `cd e2e && npx playwright test tests/st44-simulateurs.spec.ts -g "un message conforme est accepté \\(MSA AA\\) : la transmission passe à TRANSMISE \\(B\\.7\\.3, ADR 0022\\)"`

```gherkin
# language: fr
Scénario: un message conforme est accepté (MSA AA) : la transmission passe à TRANSMISE (B.7.3, ADR 0022)
    Étant donné le simulateur SI-SPIN, destinataire HTTP des transmissions
    Et la décision d'un cas qui prépare une transmission
    Lorsque la transmission est envoyée et que SI-SPIN répond par l'accusé MSA AA
    Alors la transmission passe à « TRANSMISE » : l'interface SPIN est éprouvée de bout en bout
```
