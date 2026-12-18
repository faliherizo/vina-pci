# A.1.7 — Isolements en établissement en temps réel ; exemples de tableaux

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 2 fonctionnalités vérifiées par 2 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Le parcours d'un patient est suivi d'une installation à l'autre | CT-ST04-01 |
| F2 | Une précaution (isolement) se déclare et se lève avec ses catalogues | CT-ST04-02 |

## Cas de tests

### CT-ST04-01

- **Spécification** : [`e2e/tests/st04-parcours.spec.ts`](../tests/st04-parcours.spec.ts)
- **Test Playwright** : « la fiche montre les séjours de deux installations, le transfert annulé gardé dans l'historique (CA-1, CA-3) »
- **Données** : [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json)
- **Exécution** : `cd e2e && npx playwright test tests/st04-parcours.spec.ts -g "la fiche montre les séjours de deux installations, le transfert annulé gardé dans l'historique \\(CA-1, CA-3\\)"`

```gherkin
# language: fr
Scénario: la fiche montre les séjours de deux installations, le transfert annulé gardé dans l'historique (CA-1, CA-3)
    Étant donné un patient fictif admis à Hull (urgence), transféré en médecine, transfert annulé, puis sorti
    Et le même patient admis ensuite à Gatineau, chaque message ADT reçu par le connecteur de son installation
    Lorsque l'utilisatrice ouvre la fiche du patient
    Alors le séjour de Hull présente ses 3 mouvements, dont le transfert « annulé le … » gardé dans l'historique
    Et le séjour de Gatineau figure aussi : le parcours régional est suivi d'une installation à l'autre
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST04-02

- **Spécification** : [`e2e/tests/st04-parcours.spec.ts`](../tests/st04-parcours.spec.ts)
- **Test Playwright** : « les catalogues désignés dans l'interface servent à déclarer puis lever une précaution (CA-2, CA-6, CA-7) »
- **Données** : [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json)
- **Exécution** : `cd e2e && npx playwright test tests/st04-parcours.spec.ts -g "les catalogues désignés dans l'interface servent à déclarer puis lever une précaution \\(CA-2, CA-6, CA-7\\)"`

```gherkin
# language: fr
Scénario: les catalogues désignés dans l'interface servent à déclarer puis lever une précaution (CA-2, CA-6, CA-7)
    Étant donné les catalogues des types de précaution, des motifs et des motifs de levée désignés dans « Précautions »
    Et un patient fictif dont l'utilisatrice déclare une précaution : installation, type, motif, début
    Lorsqu'elle lève la précaution sans motif de levée
    Alors le motif de levée est exigé sur son champ
    Lorsqu'elle la lève avec une fin et un motif de levée
    Alors la fiche présente « Levée le … » avec le motif
    Et une seconde levée est refusée (422, précaution déjà levée)
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
