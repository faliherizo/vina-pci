# A.6.2 — Ajouter de nouvelles règles à tout moment

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 2 fonctionnalités vérifiées par 2 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Un nouveau programme se définit et se surveille sans redéploiement | CT-A51-EMERGENT |
| F2 | Une nouvelle définition se rédige et se publie à l'écran | CT-ST03-01 |

## Cas de tests

### CT-A51-EMERGENT

- **Spécification** : [`e2e/tests/a51-surveillance-programmes.spec.ts`](../tests/a51-surveillance-programmes.spec.ts)
- **Test Playwright** : « pathogène émergent ajouté au catalogue (A.1.6, A.6.2) : un résultat conforme fait naître un cas candidat du programme »
- **Données** : [`e2e/donnees/a51-surveillance-programmes.json`](../donnees/a51-surveillance-programmes.json)
- **Exécution** : `cd e2e && npx playwright test tests/a51-surveillance-programmes.spec.ts -g "pathogène émergent ajouté au catalogue \\(A\\.1\\.6, A\\.6\\.2\\) : un résultat conforme fait naître un cas candidat du programme"`

```gherkin
# language: fr
Scénario: pathogène émergent ajouté au catalogue (A.1.6, A.6.2) : un résultat conforme fait naître un cas candidat du programme
    Étant donné le programme « Candida auris » ajouté au catalogue des programmes pendant l'exploitation
    Et sa définition publiée, sans redéploiement de l'application
    Lorsque le laboratoire transmet un résultat « CAUR » sur une plaie
    Alors la fiche du patient présente un cas candidat du nouveau programme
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
