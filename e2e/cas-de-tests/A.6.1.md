# A.6.1 — Compiler et intégrer diverses bases, surveillance quantitative et qualitative

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 3 fonctionnalités vérifiées par 5 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Les systèmes d'admission alimentent la plateforme | CT-EF012-CLINIBASE-CI, CT-EF012-CLINIBASE-MDAA, CT-EF012-SICHELD |
| F2 | Le laboratoire alimente la surveillance | CT-ST03-01 |
| F3 | Les expositions déclarées alimentent les dénominateurs (quantitatif) | CT-ST03BIS-01 |

## Cas de tests

### CT-EF012-CLINIBASE-CI

- **Spécification** : [`e2e/tests/ef012-sources.spec.ts`](../tests/ef012-sources.spec.ts)
- **Test Playwright** : « une admission reçue de Clinibase CI (ADT, volet hospitalier) apparaît comme séjour dans la fiche du patient »
- **Données** : [`e2e/donnees/ef012-sources.json`](../donnees/ef012-sources.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef012-sources.spec.ts -g "une admission reçue de Clinibase CI \\(ADT, volet hospitalier\\) apparaît comme séjour dans la fiche du patient"`

```gherkin
# language: fr
Scénario: une admission reçue de Clinibase CI (ADT, volet hospitalier) apparaît comme séjour dans la fiche du patient
    Étant donné un connecteur paramétré pour Clinibase CI (ADT, volet hospitalier), rattaché à son installation
    Lorsque ce système transmet une admission ADT^A01
    Alors le message est « TRAITE »
    Et la fiche du patient présente le séjour « <installation> · visite <numéro> » : la base source est intégrée
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF012-CLINIBASE-MDAA

- **Spécification** : [`e2e/tests/ef012-sources.spec.ts`](../tests/ef012-sources.spec.ts)
- **Test Playwright** : « une admission reçue de Clinibase (ADT, volet hébergement MDAA) apparaît comme séjour dans la fiche du patient »
- **Données** : [`e2e/donnees/ef012-sources.json`](../donnees/ef012-sources.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef012-sources.spec.ts -g "une admission reçue de Clinibase \\(ADT, volet hébergement MDAA\\) apparaît comme séjour dans la fiche du patient"`

```gherkin
# language: fr
Scénario: une admission reçue de Clinibase (ADT, volet hébergement MDAA) apparaît comme séjour dans la fiche du patient
    Étant donné un connecteur paramétré pour Clinibase (ADT, volet hébergement MDAA), rattaché à son installation
    Lorsque ce système transmet une admission ADT^A01
    Alors le message est « TRAITE »
    Et la fiche du patient présente le séjour « <installation> · visite <numéro> » : la base source est intégrée
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF012-SICHELD

- **Spécification** : [`e2e/tests/ef012-sources.spec.ts`](../tests/ef012-sources.spec.ts)
- **Test Playwright** : « une admission reçue de SICHELD (ADT, volet CHSLD) apparaît comme séjour dans la fiche du patient »
- **Données** : [`e2e/donnees/ef012-sources.json`](../donnees/ef012-sources.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef012-sources.spec.ts -g "une admission reçue de SICHELD \\(ADT, volet CHSLD\\) apparaît comme séjour dans la fiche du patient"`

```gherkin
# language: fr
Scénario: une admission reçue de SICHELD (ADT, volet CHSLD) apparaît comme séjour dans la fiche du patient
    Étant donné un connecteur paramétré pour SICHELD (ADT, volet CHSLD), rattaché à son installation
    Lorsque ce système transmet une admission ADT^A01
    Alors le message est « TRAITE »
    Et la fiche du patient présente le séjour « <installation> · visite <numéro> » : la base source est intégrée
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST03-01

- **Spécification** : [`e2e/tests/st03-surveillance.spec.ts`](../tests/st03-surveillance.spec.ts)
- **Test Playwright** : « une définition rédigée dans l'interface, publiée par une autre personne, crée un cas à la réception d'un ORU (CA-1, CA-5) »
- **Données** : [`e2e/donnees/st01bis-resultats.json`](../donnees/st01bis-resultats.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/st03-surveillance.spec.ts -g "une définition rédigée dans l'interface, publiée par une autre personne, crée un cas à la réception d'un ORU \\(CA-1, CA-5\\)"`

```gherkin
# language: fr
Scénario: une définition rédigée dans l'interface, publiée par une autre personne, crée un cas à la réception d'un ORU (CA-1, CA-5)
    Étant donné les catalogues du laboratoire (organismes, spécimens) et des programmes, désignés par le tenant
    Et l'administratrice qui crée, dans « Définitions de surveillance », une définition (code, libellé, programme)
    Et qui rédige sa version : organisme, spécimen, délai minimal depuis l'admission, enregistrée en brouillon
    Et sa propre demande « Approuver et publier » refusée par une alerte : l'auteur ne publie pas sa version
    Et la version approuvée et publiée par une autre personne
    Et un patient fictif admis dans une installation dédiée par un message ADT^A01
    Lorsque le laboratoire transmet un résultat ORU^R01 conforme à la définition
    Alors le message est « TRAITE »
    Et un cas de cette définition naît pour le patient, sans action de l'utilisatrice (surveillance en temps réel)
    Et la liste des définitions affiche la version publiée
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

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
