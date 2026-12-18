# A.1.7.3 — Numérateurs et dénominateurs par service, unité, procédure, chirurgie, chirurgien

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 4 fonctionnalités vérifiées par 9 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Le dénominateur (jours d'exposition) se calcule par installation et période | CT-ST03BIS-01 |
| F2 | Chaque procédure à risque se déclare | CT-EF003-VENTILATION, CT-EF003-HEMODIALYSE, CT-EF003-SONDE, CT-EF003-INTERVENTION |
| F3 | Une intervention garde son type de chirurgie ; le chirurgien vient du catalogue | CT-ST21-01, CT-ST37-01, CT-ST37-02 |
| F4 | Numérateur et dénominateur s'affichent par chirurgien | CT-ST37-03 |

## Cas de tests

### CT-ST03BIS-01

- **Spécification** : [`e2e/tests/st03bis-expositions.spec.ts`](../tests/st03bis-expositions.spec.ts)
- **Test Playwright** : « une ventilation déclarée puis retirée dans la fiche alimente les dénominateurs de la période (CA-1 à CA-3) »
- **Données** : [`e2e/donnees/st03bis-expositions.json`](../donnees/st03bis-expositions.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json)
- **Exécution** : `cd e2e && npx playwright test tests/st03bis-expositions.spec.ts -g "une ventilation déclarée puis retirée dans la fiche alimente les dénominateurs de la période \\(CA-1 à CA-3\\)"`

```gherkin
# language: fr
Scénario: une ventilation déclarée puis retirée dans la fiche alimente les dénominateurs de la période (CA-1 à CA-3)
    Étant donné le catalogue des types d'exposition désigné, la ventilation mécanique comptée en jours d'exposition
    Et un patient fictif admis par l'ADT dans une installation dédiée
    Et, dans sa fiche, une exposition « Ventilation » déclarée (installation, début) puis retirée (fin) par la modale
    Lorsque l'utilisatrice calcule les dénominateurs de l'installation sur la période, écran « Dénominateurs »
    Alors le tableau présente les patients-jours de la période
    Et la ligne de la ventilation présente un nombre de jours d'exposition non nul (dénominateur des bactériémies et PAV)
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF003-VENTILATION

- **Spécification** : [`e2e/tests/ef003-procedures.spec.ts`](../tests/ef003-procedures.spec.ts)
- **Test Playwright** : « une exposition « Ventilation mécanique » (pneumonie sous ventilateur (PAV)) se déclare dans la fiche du patient »
- **Données** : [`e2e/donnees/ef003-procedures.json`](../donnees/ef003-procedures.json), [`e2e/donnees/st03bis-expositions.json`](../donnees/st03bis-expositions.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef003-procedures.spec.ts -g "une exposition « Ventilation mécanique » \\(pneumonie sous ventilateur \\(PAV\\)\\) se déclare dans la fiche du patient"`

```gherkin
# language: fr
Scénario: une exposition « Ventilation mécanique » (pneumonie sous ventilateur (PAV)) se déclare dans la fiche du patient
    Étant donné le catalogue des types d'exposition désigné par le tenant
    Et un patient fictif dont l'utilisatrice ouvre la fiche
    Lorsqu'elle déclare, par la modale « Déclarer une exposition », une exposition « Ventilation mécanique » : installation, début
    Alors la modale se ferme
    Et la fiche propose « Retirer l'exposition Ventilation mécanique » : l'exposition à risque de pneumonie sous ventilateur (PAV) est suivie
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF003-HEMODIALYSE

- **Spécification** : [`e2e/tests/ef003-procedures.spec.ts`](../tests/ef003-procedures.spec.ts)
- **Test Playwright** : « une exposition « Cathéter d'hémodialyse » (bactériémie sur cathéter d'hémodialyse) se déclare dans la fiche du patient »
- **Données** : [`e2e/donnees/ef003-procedures.json`](../donnees/ef003-procedures.json), [`e2e/donnees/st03bis-expositions.json`](../donnees/st03bis-expositions.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef003-procedures.spec.ts -g "une exposition « Cathéter d'hémodialyse » \\(bactériémie sur cathéter d'hémodialyse\\) se déclare dans la fiche du patient"`

```gherkin
# language: fr
Scénario: une exposition « Cathéter d'hémodialyse » (bactériémie sur cathéter d'hémodialyse) se déclare dans la fiche du patient
    Étant donné le catalogue des types d'exposition désigné par le tenant
    Et un patient fictif dont l'utilisatrice ouvre la fiche
    Lorsqu'elle déclare, par la modale « Déclarer une exposition », une exposition « Cathéter d'hémodialyse » : installation, début
    Alors la modale se ferme
    Et la fiche propose « Retirer l'exposition Cathéter d'hémodialyse » : l'exposition à risque de bactériémie sur cathéter d'hémodialyse est suivie
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF003-SONDE

- **Spécification** : [`e2e/tests/ef003-procedures.spec.ts`](../tests/ef003-procedures.spec.ts)
- **Test Playwright** : « une exposition « Sonde urinaire » (infection urinaire sur sonde) se déclare dans la fiche du patient »
- **Données** : [`e2e/donnees/ef003-procedures.json`](../donnees/ef003-procedures.json), [`e2e/donnees/st03bis-expositions.json`](../donnees/st03bis-expositions.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef003-procedures.spec.ts -g "une exposition « Sonde urinaire » \\(infection urinaire sur sonde\\) se déclare dans la fiche du patient"`

```gherkin
# language: fr
Scénario: une exposition « Sonde urinaire » (infection urinaire sur sonde) se déclare dans la fiche du patient
    Étant donné le catalogue des types d'exposition désigné par le tenant
    Et un patient fictif dont l'utilisatrice ouvre la fiche
    Lorsqu'elle déclare, par la modale « Déclarer une exposition », une exposition « Sonde urinaire » : installation, début
    Alors la modale se ferme
    Et la fiche propose « Retirer l'exposition Sonde urinaire » : l'exposition à risque de infection urinaire sur sonde est suivie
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

### CT-ST37-01

- **Spécification** : [`e2e/tests/st37-chirurgien.spec.ts`](../tests/st37-chirurgien.spec.ts)
- **Test Playwright** : « l'administratrice désigne le catalogue des chirurgiens dans les paramètres des expositions »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st03bis-expositions.json`](../donnees/st03bis-expositions.json), [`e2e/donnees/st37-chirurgien.json`](../donnees/st37-chirurgien.json)
- **Exécution** : `cd e2e && npx playwright test tests/st37-chirurgien.spec.ts -g "l'administratrice désigne le catalogue des chirurgiens dans les paramètres des expositions"`

```gherkin
# language: fr
Scénario: l'administratrice désigne le catalogue des chirurgiens dans les paramètres des expositions
    Étant donné le catalogue « e2e-chirurgiens » du référentiel du tenant
    Lorsque l'administratrice le choisit, dans « Paramètres des expositions », par la modale des chirurgiens
    Alors la page présente ce catalogue comme catalogue des chirurgiens, modale ouverte comme fermée conforme
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST37-02

- **Spécification** : [`e2e/tests/st37-chirurgien.spec.ts`](../tests/st37-chirurgien.spec.ts)
- **Test Playwright** : « une intervention déclarée dans la fiche nomme son chirurgien par sa valeur du catalogue »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st03bis-expositions.json`](../donnees/st03bis-expositions.json), [`e2e/donnees/st37-chirurgien.json`](../donnees/st37-chirurgien.json)
- **Exécution** : `cd e2e && npx playwright test tests/st37-chirurgien.spec.ts -g "une intervention déclarée dans la fiche nomme son chirurgien par sa valeur du catalogue"`

```gherkin
# language: fr
Scénario: une intervention déclarée dans la fiche nomme son chirurgien par sa valeur du catalogue
    Étant donné le chirurgien « Dre Roy » (code unique au tir) en vigueur dans le catalogue désigné
    Lorsque l'utilisatrice déclare, dans la fiche d'un patient, une intervention « HANCHE » en choisissant « Dre Roy (code) »
    Alors la liste des expositions présente « Dre Roy (code) · HANCHE »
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
