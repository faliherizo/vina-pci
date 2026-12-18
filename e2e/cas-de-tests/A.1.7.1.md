# A.1.7.1 — Rapports exportables : nombres absolus et taux par unité, service, médecin, chirurgie, groupe

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 3 fonctionnalités vérifiées par 8 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | La liste des cas s'exporte en Excel, Word, PowerPoint et CSV | CT-EF009-XLSX, CT-EF009-DOCX, CT-EF009-PPTX, CT-EF009-CSV |
| F2 | La liste des cas s'exporte en PDF accessible, dé-identifiée par défaut | CT-ST08-04, CT-ST08-05, CT-ST08-06 |
| F3 | Le taux d'un indicateur s'exporte en Excel | CT-ST08-02 |

## Cas de tests

### CT-EF009-XLSX

- **Spécification** : [`e2e/tests/ef009-formats.spec.ts`](../tests/ef009-formats.spec.ts)
- **Test Playwright** : « la liste des cas s'extrait en XLSX (Excel) »
- **Données** : [`e2e/donnees/ef009-formats.json`](../donnees/ef009-formats.json), [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef009-formats.spec.ts -g "la liste des cas s'extrait en XLSX \\(Excel\\)"`

```gherkin
# language: fr
Scénario: la liste des cas s'extrait en XLSX (Excel)
    Étant donné un cas du programme déclaré sur la période
    Lorsque l'utilisatrice exporte, écran « Exports », la liste des cas : programme, format « XLSX », premier et dernier jour
    Alors le fichier se nomme d'après la période, avec l'extension du format XLSX
    Et son contenu commence par « PK » (archive OOXML) : il s'ouvre dans Excel
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF009-DOCX

- **Spécification** : [`e2e/tests/ef009-formats.spec.ts`](../tests/ef009-formats.spec.ts)
- **Test Playwright** : « la liste des cas s'extrait en DOCX (Word) »
- **Données** : [`e2e/donnees/ef009-formats.json`](../donnees/ef009-formats.json), [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef009-formats.spec.ts -g "la liste des cas s'extrait en DOCX \\(Word\\)"`

```gherkin
# language: fr
Scénario: la liste des cas s'extrait en DOCX (Word)
    Étant donné un cas du programme déclaré sur la période
    Lorsque l'utilisatrice exporte, écran « Exports », la liste des cas : programme, format « DOCX », premier et dernier jour
    Alors le fichier se nomme d'après la période, avec l'extension du format DOCX
    Et son contenu commence par « PK » (archive OOXML) : il s'ouvre dans Word
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF009-PPTX

- **Spécification** : [`e2e/tests/ef009-formats.spec.ts`](../tests/ef009-formats.spec.ts)
- **Test Playwright** : « la liste des cas s'extrait en PPTX (PowerPoint) »
- **Données** : [`e2e/donnees/ef009-formats.json`](../donnees/ef009-formats.json), [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef009-formats.spec.ts -g "la liste des cas s'extrait en PPTX \\(PowerPoint\\)"`

```gherkin
# language: fr
Scénario: la liste des cas s'extrait en PPTX (PowerPoint)
    Étant donné un cas du programme déclaré sur la période
    Lorsque l'utilisatrice exporte, écran « Exports », la liste des cas : programme, format « PPTX », premier et dernier jour
    Alors le fichier se nomme d'après la période, avec l'extension du format PPTX
    Et son contenu commence par « PK » (archive OOXML) : il s'ouvre dans PowerPoint
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF009-CSV

- **Spécification** : [`e2e/tests/ef009-formats.spec.ts`](../tests/ef009-formats.spec.ts)
- **Test Playwright** : « la liste des cas s'extrait en CSV (Excel (texte)) »
- **Données** : [`e2e/donnees/ef009-formats.json`](../donnees/ef009-formats.json), [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef009-formats.spec.ts -g "la liste des cas s'extrait en CSV \\(Excel \\(texte\\)\\)"`

```gherkin
# language: fr
Scénario: la liste des cas s'extrait en CSV (Excel (texte))
    Étant donné un cas du programme déclaré sur la période
    Lorsque l'utilisatrice exporte, écran « Exports », la liste des cas : programme, format « CSV », premier et dernier jour
    Alors le fichier se nomme d'après la période, avec l'extension du format CSV
    Et son contenu commence par l'en-tête des colonnes : il s'ouvre dans Excel (texte)
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST08-04

- **Spécification** : [`e2e/tests/st08-indicateurs.spec.ts`](../tests/st08-indicateurs.spec.ts)
- **Test Playwright** : « la liste des cas est remise dé-identifiée par défaut (CA-2) »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st08-indicateurs.json`](../donnees/st08-indicateurs.json)
- **Exécution** : `cd e2e && npx playwright test tests/st08-indicateurs.spec.ts -g "la liste des cas est remise dé-identifiée par défaut \\(CA-2\\)"`

```gherkin
# language: fr
Scénario: la liste des cas est remise dé-identifiée par défaut (CA-2)
    Étant donné un cas déclaré pour un patient fictif
    Lorsque l'utilisatrice exporte la liste des cas du programme (écran « Exports »)
    Alors le fichier porte un pseudonyme « P-XXXXXXXX » et jamais le nom du patient
    Et un message de statut annonce le nom du fichier remis
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST08-05

- **Spécification** : [`e2e/tests/st08-indicateurs.spec.ts`](../tests/st08-indicateurs.spec.ts)
- **Test Playwright** : « la liste des cas s'exporte en PDF accessible (ST-08 bis, CA-1) »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st08-indicateurs.json`](../donnees/st08-indicateurs.json)
- **Exécution** : `cd e2e && npx playwright test tests/st08-indicateurs.spec.ts -g "la liste des cas s'exporte en PDF accessible \\(ST-08 bis, CA-1\\)"`

```gherkin
# language: fr
Scénario: la liste des cas s'exporte en PDF accessible (ST-08 bis, CA-1)
    Lorsque l'utilisatrice exporte la liste des cas au format PDF
    Alors le fichier se nomme d'après la période et commence par la signature « %PDF- »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST08-06

- **Spécification** : [`e2e/tests/st08-indicateurs.spec.ts`](../tests/st08-indicateurs.spec.ts)
- **Test Playwright** : « l'export nominatif sans motif est refusé sur son champ (CA-3) »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st08-indicateurs.json`](../donnees/st08-indicateurs.json)
- **Exécution** : `cd e2e && npx playwright test tests/st08-indicateurs.spec.ts -g "l'export nominatif sans motif est refusé sur son champ \\(CA-3\\)"`

```gherkin
# language: fr
Scénario: l'export nominatif sans motif est refusé sur son champ (CA-3)
    Lorsque l'utilisatrice coche « Export nominatif (permission requise) » sans motif et exporte
    Alors le motif est exigé sur son champ
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST08-02

- **Spécification** : [`e2e/tests/st08-indicateurs.spec.ts`](../tests/st08-indicateurs.spec.ts)
- **Test Playwright** : « le résultat d'un indicateur s'exporte en Excel (EF-009) »
- **Données** : [`e2e/donnees/st02-cas.json`](../donnees/st02-cas.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st08-indicateurs.json`](../donnees/st08-indicateurs.json)
- **Exécution** : `cd e2e && npx playwright test tests/st08-indicateurs.spec.ts -g "le résultat d'un indicateur s'exporte en Excel \\(EF-009\\)"`

```gherkin
# language: fr
Scénario: le résultat d'un indicateur s'exporte en Excel (EF-009)
    Étant donné le taux d'un indicateur calculé à l'écran
    Lorsque l'utilisatrice clique « Exporter en XLSX »
    Alors un fichier Excel nommé d'après l'indicateur est remis
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
