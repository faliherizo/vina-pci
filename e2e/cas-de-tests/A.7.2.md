# A.7.2 — Trier selon sexe, âge, spécialité, raison d'admission, durée

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 3 fonctionnalités vérifiées par 6 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Les séjours se filtrent par spécialité | CT-ST16A-02 |
| F2 | Les séjours se filtrent par durée | CT-A410-01, CT-A410-02 |
| F3 | Les séjours se filtrent par âge et par sexe, et se trient par âge | CT-ST20-01, CT-ST20-02, CT-ST20-03 |

## Cas de tests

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

### CT-ST20-01

- **Spécification** : [`e2e/tests/st20-sejours-profil.spec.ts`](../tests/st20-sejours-profil.spec.ts)
- **Test Playwright** : « un âge minimal ne retient que le séjour de la patiente âgée, avec son âge et son sexe »
- **Données** : [`e2e/donnees/a410-sejours-duree.json`](../donnees/a410-sejours-duree.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st20-sejours-profil.json`](../donnees/st20-sejours-profil.json)
- **Exécution** : `cd e2e && npx playwright test tests/st20-sejours-profil.spec.ts -g "un âge minimal ne retient que le séjour de la patiente âgée, avec son âge et son sexe"`

```gherkin
# language: fr
Scénario: un âge minimal ne retient que le séjour de la patiente âgée, avec son âge et son sexe
    Étant donné une patiente née le 1940-05-10 (F) et un patient né le 1992-03-01 (M), admis le 2026-10-05 par l'ADT
    Lorsque l'utilisatrice affiche les séjours d'un âge minimal de 65 ans à l'admission
    Alors seul le séjour de la patiente figure, avec « 86 ans » et le sexe « F »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST20-02

- **Spécification** : [`e2e/tests/st20-sejours-profil.spec.ts`](../tests/st20-sejours-profil.spec.ts)
- **Test Playwright** : « un code de sexe ne retient que les séjours de ce sexe »
- **Données** : [`e2e/donnees/a410-sejours-duree.json`](../donnees/a410-sejours-duree.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st20-sejours-profil.json`](../donnees/st20-sejours-profil.json)
- **Exécution** : `cd e2e && npx playwright test tests/st20-sejours-profil.spec.ts -g "un code de sexe ne retient que les séjours de ce sexe"`

```gherkin
# language: fr
Scénario: un code de sexe ne retient que les séjours de ce sexe
    Étant donné les mêmes séjours
    Lorsque l'utilisatrice affiche les séjours de sexe « M »
    Alors seul le séjour du patient figure, avec « 34 ans »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST20-03

- **Spécification** : [`e2e/tests/st20-sejours-profil.spec.ts`](../tests/st20-sejours-profil.spec.ts)
- **Test Playwright** : « le tri par âge décroissant place la patiente âgée en premier »
- **Données** : [`e2e/donnees/a410-sejours-duree.json`](../donnees/a410-sejours-duree.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st20-sejours-profil.json`](../donnees/st20-sejours-profil.json)
- **Exécution** : `cd e2e && npx playwright test tests/st20-sejours-profil.spec.ts -g "le tri par âge décroissant place la patiente âgée en premier"`

```gherkin
# language: fr
Scénario: le tri par âge décroissant place la patiente âgée en premier
    Étant donné les mêmes séjours
    Lorsque l'utilisatrice trie les séjours par âge, du plus âgé au plus jeune
    Alors le séjour de la patiente de 86 ans précède celui du patient de 34 ans
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
