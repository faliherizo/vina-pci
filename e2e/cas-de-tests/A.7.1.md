# A.7.1 — Localiser les patients opérés, suivre leur parcours (lieu, durée, service, médecin) avec alerte

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 3 fonctionnalités vérifiées par 6 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Le parcours du patient se suit d'une installation à l'autre | CT-ST04-01 |
| F2 | Le séjour porte lieu, médecin, spécialité et diagnostic | CT-ST16A-01, CT-ST16A-02 |
| F3 | Les séjours se filtrent par durée et par médecin | CT-A410-01, CT-A410-02, CT-A410-03 |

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

### CT-ST16A-01

- **Spécification** : [`e2e/tests/st16-sejours.spec.ts`](../tests/st16-sejours.spec.ts)
- **Test Playwright** : « la fiche affiche le contexte clinique reçu, traduit par les correspondances (CA-1) »
- **Données** : [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st16-sejours.json`](../donnees/st16-sejours.json)
- **Exécution** : `cd e2e && npx playwright test tests/st16-sejours.spec.ts -g "la fiche affiche le contexte clinique reçu, traduit par les correspondances \\(CA-1\\)"`

```gherkin
# language: fr
Scénario: la fiche affiche le contexte clinique reçu, traduit par les correspondances (CA-1)
    Étant donné un séjour reçu de l'ADT portant médecin traitant, spécialité, raison d'admission et diagnostic
    Et les correspondances du tenant qui traduisent les codes du système source
    Lorsque l'utilisatrice ouvre la fiche du patient
    Alors la fiche affiche le médecin, la spécialité, la raison d'admission et le diagnostic traduits
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST16A-02

- **Spécification** : [`e2e/tests/st16-sejours.spec.ts`](../tests/st16-sejours.spec.ts)
- **Test Playwright** : « la liste des séjours de l'installation se filtre par spécialité et mène à la fiche (CA-4) »
- **Données** : [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st16-sejours.json`](../donnees/st16-sejours.json)
- **Exécution** : `cd e2e && npx playwright test tests/st16-sejours.spec.ts -g "la liste des séjours de l'installation se filtre par spécialité et mène à la fiche \\(CA-4\\)"`

```gherkin
# language: fr
Scénario: la liste des séjours de l'installation se filtre par spécialité et mène à la fiche (CA-4)
    Étant donné le séjour reçu dans une installation dédiée
    Lorsque l'utilisatrice affiche les séjours de l'installation, admis sur la période, de la spécialité reçue, triés par durée décroissante
    Alors le séjour figure avec sa spécialité
    Et un lien mène à la fiche du patient
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-A410-01

- **Spécification** : [`e2e/tests/a410-sejours-duree.spec.ts`](../tests/a410-sejours-duree.spec.ts)
- **Test Playwright** : « une durée minimale ne retient que le séjour long, avec sa durée »
- **Données** : [`e2e/donnees/a410-sejours-duree.json`](../donnees/a410-sejours-duree.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json)
- **Exécution** : `cd e2e && npx playwright test tests/a410-sejours-duree.spec.ts -g "une durée minimale ne retient que le séjour long, avec sa durée"`

```gherkin
# language: fr
Scénario: une durée minimale ne retient que le séjour long, avec sa durée
    Étant donné, dans une installation dédiée, un séjour court (2 jours) et un séjour long (9 jours), clos par l'ADT, chacun avec son médecin
    Lorsque l'utilisatrice affiche les séjours d'une durée d'au moins 5 jours
    Alors seul le séjour long figure, avec sa durée « 9 jours »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-A410-02

- **Spécification** : [`e2e/tests/a410-sejours-duree.spec.ts`](../tests/a410-sejours-duree.spec.ts)
- **Test Playwright** : « une durée maximale ne retient que le séjour court »
- **Données** : [`e2e/donnees/a410-sejours-duree.json`](../donnees/a410-sejours-duree.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json)
- **Exécution** : `cd e2e && npx playwright test tests/a410-sejours-duree.spec.ts -g "une durée maximale ne retient que le séjour court"`

```gherkin
# language: fr
Scénario: une durée maximale ne retient que le séjour court
    Étant donné les mêmes séjours court et long
    Lorsque l'utilisatrice affiche les séjours d'au plus 5 jours
    Alors seul le séjour court figure, avec sa durée « 2 jours »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-A410-03

- **Spécification** : [`e2e/tests/a410-sejours-duree.spec.ts`](../tests/a410-sejours-duree.spec.ts)
- **Test Playwright** : « le médecin traitant ne retient que ses séjours »
- **Données** : [`e2e/donnees/a410-sejours-duree.json`](../donnees/a410-sejours-duree.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json)
- **Exécution** : `cd e2e && npx playwright test tests/a410-sejours-duree.spec.ts -g "le médecin traitant ne retient que ses séjours"`

```gherkin
# language: fr
Scénario: le médecin traitant ne retient que ses séjours
    Étant donné les mêmes séjours, chacun avec un médecin traitant différent
    Lorsque l'utilisatrice affiche les séjours du médecin du séjour long
    Alors seul le séjour long figure
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
