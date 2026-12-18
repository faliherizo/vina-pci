# A.4.3 — Synchronisation bidirectionnelle avec l'admission (souhaitable)

**Critère** de l'annexe 7.00, section A · **Souhaitable** · 3 fonctionnalités vérifiées par 3 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Le portage déclaré est renvoyé au système d'admission | CT-EF006-01 |
| F2 | La transmission vers un système externe est préparée par un déclencheur désigné | CT-ST07A-01 |
| F3 | La levée du portage est renvoyée aussi | CT-EF006-02 |

## Cas de tests

### CT-EF006-01

- **Spécification** : [`e2e/tests/ef006-statut-porteur.spec.ts`](../tests/ef006-statut-porteur.spec.ts)
- **Test Playwright** : « un portage déclaré pendant le séjour prépare une transmission « Statut de porteur » vers l'admission (CA-1) »
- **Données** : [`e2e/donnees/ef006-statut-porteur.json`](../donnees/ef006-statut-porteur.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st05-portages.json`](../donnees/st05-portages.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef006-statut-porteur.spec.ts -g "un portage déclaré pendant le séjour prépare une transmission « Statut de porteur » vers l'admission \\(CA-1\\)"`

```gherkin
# language: fr
Scénario: un portage déclaré pendant le séjour prépare une transmission « Statut de porteur » vers l'admission (CA-1)
    Étant donné le renvoi du statut de porteur au système d'admission activé
    Et un patient fictif admis, séjour en cours
    Lorsque l'utilisatrice déclare un portage dans la fiche
    Alors une transmission « Statut de porteur » est préparée vers le système d'admission
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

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

### CT-EF006-02

- **Spécification** : [`e2e/tests/ef006-statut-porteur.spec.ts`](../tests/ef006-statut-porteur.spec.ts)
- **Test Playwright** : « la levée du portage prépare une seconde transmission vers l'admission (CA-2) »
- **Données** : [`e2e/donnees/ef006-statut-porteur.json`](../donnees/ef006-statut-porteur.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st05-portages.json`](../donnees/st05-portages.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef006-statut-porteur.spec.ts -g "la levée du portage prépare une seconde transmission vers l'admission \\(CA-2\\)"`

```gherkin
# language: fr
Scénario: la levée du portage prépare une seconde transmission vers l'admission (CA-2)
    Étant donné ce portage déclaré
    Lorsque l'utilisatrice lève le portage
    Alors une seconde transmission vers l'admission est préparée pour ce portage
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
