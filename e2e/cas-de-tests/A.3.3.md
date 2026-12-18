# A.3.3 — Interface fonctionnelle SPIN testée avec succès

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 2 fonctionnalités vérifiées par 2 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | SI-SPIN accepte le message (MSA AA) | CT-ST44-01 |
| F2 | Un refus de SI-SPIN est mis en exception avec son motif | CT-ST44-02 |

## Cas de tests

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

### CT-ST44-02

- **Spécification** : [`e2e/tests/st44-simulateurs.spec.ts`](../tests/st44-simulateurs.spec.ts)
- **Test Playwright** : « un refus de SI-SPIN (MSA AE) met la transmission en exception avec le motif reçu »
- **Données** : [`e2e/donnees/st01bis-resultats.json`](../donnees/st01bis-resultats.json), [`e2e/donnees/st44-simulateurs.json`](../donnees/st44-simulateurs.json)
- **Exécution** : `cd e2e && npx playwright test tests/st44-simulateurs.spec.ts -g "un refus de SI-SPIN \\(MSA AE\\) met la transmission en exception avec le motif reçu"`

```gherkin
# language: fr
Scénario: un refus de SI-SPIN (MSA AE) met la transmission en exception avec le motif reçu
    Étant donné le simulateur SI-SPIN réglé pour refuser le message
    Lorsque la transmission est envoyée et que SI-SPIN répond MSA AE
    Alors la transmission passe en exception, avec le motif reçu de SI-SPIN
```
