# A.1.2.7 — Complications DACD (décès, colectomies)

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 3 fonctionnalités vérifiées par 5 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Le programme DACD reçoit ses cas dans la fiche | CT-EF002-DACD |
| F2 | Une complication (décès, colectomie) se saisit avec un formulaire publié | CT-MT06B-01, CT-MT06B-02 |
| F3 | Le rapport des complications répartit les issues, sans renseignement nominatif | CT-ST19-01, CT-ST19-02 |

## Cas de tests

### CT-EF002-DACD

- **Spécification** : [`e2e/tests/ef002-programmes.spec.ts`](../tests/ef002-programmes.spec.ts)
- **Test Playwright** : « un cas « Diarrhée associée au C. difficile (DACD) (EF-002) » se déclare et figure dans la fiche du patient »
- **Données** : [`e2e/donnees/ef002-programmes.json`](../donnees/ef002-programmes.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef002-programmes.spec.ts -g "un cas « Diarrhée associée au C\\. difficile \\(DACD\\) \\(EF-002\\) » se déclare et figure dans la fiche du patient"`

```gherkin
# language: fr
Scénario: un cas « Diarrhée associée au C. difficile (DACD) (EF-002) » se déclare et figure dans la fiche du patient
    Étant donné le programme « Diarrhée associée au C. difficile (DACD) », valeur du catalogue des programmes du tenant (aucun programme figé dans le code)
    Et un patient fictif, avec un cas de ce programme déclaré dans une installation
    Lorsque l'utilisatrice ouvre la fiche du patient
    Alors la table « Cas de surveillance » présente le programme « Diarrhée associée au C. difficile (DACD) »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-MT06B-01

- **Spécification** : [`e2e/tests/mt06b-formulaires.spec.ts`](../tests/mt06b-formulaires.spec.ts)
- **Test Playwright** : « un événement saisi dans la fiche avec le formulaire publié s'affiche avec sa version (CA-1) »
- **Données** : [`e2e/donnees/mt06b-formulaires.json`](../donnees/mt06b-formulaires.json)
- **Exécution** : `cd e2e && npx playwright test tests/mt06b-formulaires.spec.ts -g "un événement saisi dans la fiche avec le formulaire publié s'affiche avec sa version \\(CA-1\\)"`

```gherkin
# language: fr
Scénario: un événement saisi dans la fiche avec le formulaire publié s'affiche avec sa version (CA-1)
    Étant donné un formulaire d'événement publié par le tenant (site obligatoire tiré d'un catalogue, délai)
    Et un patient fictif dont l'utilisatrice ouvre la fiche
    Lorsqu'elle saisit un événement par « Saisir un événement » : formulaire, installation, moment, site, délai
    Alors la modale se ferme
    Et la ligne de l'événement présente « Site : <code> — <libellé> » et la version du formulaire
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-MT06B-02

- **Spécification** : [`e2e/tests/mt06b-formulaires.spec.ts`](../tests/mt06b-formulaires.spec.ts)
- **Test Playwright** : « l'auteur d'un brouillon ne peut pas le publier (CA-3) »
- **Données** : [`e2e/donnees/mt06b-formulaires.json`](../donnees/mt06b-formulaires.json)
- **Exécution** : `cd e2e && npx playwright test tests/mt06b-formulaires.spec.ts -g "l'auteur d'un brouillon ne peut pas le publier \\(CA-3\\)"`

```gherkin
# language: fr
Scénario: l'auteur d'un brouillon ne peut pas le publier (CA-3)
    Étant donné un brouillon de formulaire rédigé par l'utilisatrice
    Lorsqu'elle tente de le publier elle-même
    Alors la publication est refusée : la séparation des tâches exige une autre personne
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST19-01

- **Spécification** : [`e2e/tests/st19-evenements.spec.ts`](../tests/st19-evenements.spec.ts)
- **Test Playwright** : « les complications du jour sont réparties par issue et détaillées, sans renseignement nominatif »
- **Données** : [`e2e/donnees/st19-evenements.json`](../donnees/st19-evenements.json)
- **Exécution** : `cd e2e && npx playwright test tests/st19-evenements.spec.ts -g "les complications du jour sont réparties par issue et détaillées, sans renseignement nominatif"`

```gherkin
# language: fr
Scénario: les complications du jour sont réparties par issue et détaillées, sans renseignement nominatif
    Étant donné un formulaire de complications (DACD) dont le champ « issue » vaut colectomie ou décès
    Et un patient fictif avec une complication saisie pour chaque issue, ce jour, dans une installation dédiée
    Lorsque l'utilisatrice produit le rapport des événements : formulaire, champ de répartition, installation, période du jour
    Alors le total est affiché, la répartition compte 1 colectomie et 1 décès
    Et le détail présente 2 liens vers les événements, sans le nom du patient
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST19-02

- **Spécification** : [`e2e/tests/st19-evenements.spec.ts`](../tests/st19-evenements.spec.ts)
- **Test Playwright** : « un rapport incomplet ou une période inversée est expliqué, l'écran restant conforme »
- **Données** : [`e2e/donnees/st19-evenements.json`](../donnees/st19-evenements.json)
- **Exécution** : `cd e2e && npx playwright test tests/st19-evenements.spec.ts -g "un rapport incomplet ou une période inversée est expliqué, l'écran restant conforme"`

```gherkin
# language: fr
Scénario: un rapport incomplet ou une période inversée est expliqué, l'écran restant conforme
    Lorsque l'utilisatrice produit le rapport sans rien choisir
    Alors une alerte dit ce qui manque
    Lorsqu'elle choisit ensuite une période dont le début suit la fin
    Alors la période est refusée avec un message qui dit quoi corriger
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
