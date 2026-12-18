# A.1.2.1 — Bactériémies nosocomiales pan-hospitalières, alerte visuelle

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 2 fonctionnalités vérifiées par 2 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Le programme « Bactériémies » existe au catalogue et reçoit ses cas, présentés dans la fiche | CT-EF002-BACT |
| F2 | Le cas né d'un résultat conforme est signalé dans la fiche (alerte visuelle) | CT-ST03-01 |

## Cas de tests

### CT-EF002-BACT

- **Spécification** : [`e2e/tests/ef002-programmes.spec.ts`](../tests/ef002-programmes.spec.ts)
- **Test Playwright** : « un cas « Bactériémies (EF-002) » se déclare et figure dans la fiche du patient »
- **Données** : [`e2e/donnees/ef002-programmes.json`](../donnees/ef002-programmes.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef002-programmes.spec.ts -g "un cas « Bactériémies \\(EF-002\\) » se déclare et figure dans la fiche du patient"`

```gherkin
# language: fr
Scénario: un cas « Bactériémies (EF-002) » se déclare et figure dans la fiche du patient
    Étant donné le programme « Bactériémies », valeur du catalogue des programmes du tenant (aucun programme figé dans le code)
    Et un patient fictif, avec un cas de ce programme déclaré dans une installation
    Lorsque l'utilisatrice ouvre la fiche du patient
    Alors la table « Cas de surveillance » présente le programme « Bactériémies »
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
