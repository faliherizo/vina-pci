# A.5.1 — Surveillance automatisée selon algorithmes INSPQ

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 3 fonctionnalités vérifiées par 7 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Un résultat conforme à la définition crée un cas | CT-A51-A.1.2.4, CT-A51-A.1.2.5, CT-A51-A.1.2.6, CT-A51-A.1.2.9, CT-A51-A.1.2.8 |
| F2 | Un résultat non conforme n'en crée aucun | CT-A51-NONCONFORME |
| F3 | La définition est rédigée et publiée à l'écran, par deux personnes | CT-ST03-01 |

## Cas de tests

### CT-A51-A.1.2.4

- **Spécification** : [`e2e/tests/a51-surveillance-programmes.spec.ts`](../tests/a51-surveillance-programmes.spec.ts)
- **Test Playwright** : « SARM (A.1.2.4) : un résultat conforme fait naître un cas candidat du programme »
- **Données** : [`e2e/donnees/a51-surveillance-programmes.json`](../donnees/a51-surveillance-programmes.json)
- **Exécution** : `cd e2e && npx playwright test tests/a51-surveillance-programmes.spec.ts -g "SARM \\(A\\.1\\.2\\.4\\) : un résultat conforme fait naître un cas candidat du programme"`

```gherkin
# language: fr
Scénario: SARM (A.1.2.4) : un résultat conforme fait naître un cas candidat du programme
    Étant donné les catalogues du laboratoire et des programmes du tenant, avec les codes du système source
    Et un patient fictif admis il y a 6 jours dans une installation dédiée
    Et une définition publiée du programme « SARM » : organisme « SARM », spécimen « ECOUV-NASAL », délai de 48 heures
    Lorsque le laboratoire transmet un résultat « 11475-1 (codé, CWE) » de valeur source « MRSA », prélevé 72 heures après l'admission
    Alors la fiche du patient présente un cas candidat du programme (alerte visuelle du registre)
    Et l'API rend un cas de cette définition pour le patient
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-A51-A.1.2.5

- **Spécification** : [`e2e/tests/a51-surveillance-programmes.spec.ts`](../tests/a51-surveillance-programmes.spec.ts)
- **Test Playwright** : « ERV (A.1.2.5) : un résultat conforme fait naître un cas candidat du programme »
- **Données** : [`e2e/donnees/a51-surveillance-programmes.json`](../donnees/a51-surveillance-programmes.json)
- **Exécution** : `cd e2e && npx playwright test tests/a51-surveillance-programmes.spec.ts -g "ERV \\(A\\.1\\.2\\.5\\) : un résultat conforme fait naître un cas candidat du programme"`

```gherkin
# language: fr
Scénario: ERV (A.1.2.5) : un résultat conforme fait naître un cas candidat du programme
    Étant donné les catalogues du laboratoire et des programmes du tenant, avec les codes du système source
    Et un patient fictif admis il y a 6 jours dans une installation dédiée
    Et une définition publiée du programme « ERV » : organisme « ERV », spécimen « SELLES », délai de 48 heures
    Lorsque le laboratoire transmet un résultat « 11475-1 (codé, CWE) » de valeur source « VRE », prélevé 72 heures après l'admission
    Alors la fiche du patient présente un cas candidat du programme (alerte visuelle du registre)
    Et l'API rend un cas de cette définition pour le patient
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-A51-A.1.2.6

- **Spécification** : [`e2e/tests/a51-surveillance-programmes.spec.ts`](../tests/a51-surveillance-programmes.spec.ts)
- **Test Playwright** : « BGNPC (A.1.2.6) : un résultat conforme fait naître un cas candidat du programme »
- **Données** : [`e2e/donnees/a51-surveillance-programmes.json`](../donnees/a51-surveillance-programmes.json)
- **Exécution** : `cd e2e && npx playwright test tests/a51-surveillance-programmes.spec.ts -g "BGNPC \\(A\\.1\\.2\\.6\\) : un résultat conforme fait naître un cas candidat du programme"`

```gherkin
# language: fr
Scénario: BGNPC (A.1.2.6) : un résultat conforme fait naître un cas candidat du programme
    Étant donné les catalogues du laboratoire et des programmes du tenant, avec les codes du système source
    Et un patient fictif admis il y a 6 jours dans une installation dédiée
    Et une définition publiée du programme « BGNPC » : organisme « BGNPC », spécimen « SELLES », délai de 48 heures
    Lorsque le laboratoire transmet un résultat « 11475-1 (codé, CWE) » de valeur source « CPE », prélevé 72 heures après l'admission
    Alors la fiche du patient présente un cas candidat du programme (alerte visuelle du registre)
    Et l'API rend un cas de cette définition pour le patient
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-A51-A.1.2.9

- **Spécification** : [`e2e/tests/a51-surveillance-programmes.spec.ts`](../tests/a51-surveillance-programmes.spec.ts)
- **Test Playwright** : « BGNMR (A.1.2.9) : un résultat conforme fait naître un cas candidat du programme »
- **Données** : [`e2e/donnees/a51-surveillance-programmes.json`](../donnees/a51-surveillance-programmes.json)
- **Exécution** : `cd e2e && npx playwright test tests/a51-surveillance-programmes.spec.ts -g "BGNMR \\(A\\.1\\.2\\.9\\) : un résultat conforme fait naître un cas candidat du programme"`

```gherkin
# language: fr
Scénario: BGNMR (A.1.2.9) : un résultat conforme fait naître un cas candidat du programme
    Étant donné les catalogues du laboratoire et des programmes du tenant, avec les codes du système source
    Et un patient fictif admis il y a 6 jours dans une installation dédiée
    Et une définition publiée du programme « BGNMR » : organisme « BGNMR », spécimen « URINE », délai de 48 heures
    Lorsque le laboratoire transmet un résultat « 11475-1 (codé, CWE) » de valeur source « MDRGN », prélevé 72 heures après l'admission
    Alors la fiche du patient présente un cas candidat du programme (alerte visuelle du registre)
    Et l'API rend un cas de cette définition pour le patient
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-A51-A.1.2.8

- **Spécification** : [`e2e/tests/a51-surveillance-programmes.spec.ts`](../tests/a51-surveillance-programmes.spec.ts)
- **Test Playwright** : « COVID-19, résultat textuel (A.1.2.8) : un résultat conforme fait naître un cas candidat du programme »
- **Données** : [`e2e/donnees/a51-surveillance-programmes.json`](../donnees/a51-surveillance-programmes.json)
- **Exécution** : `cd e2e && npx playwright test tests/a51-surveillance-programmes.spec.ts -g "COVID-19, résultat textuel \\(A\\.1\\.2\\.8\\) : un résultat conforme fait naître un cas candidat du programme"`

```gherkin
# language: fr
Scénario: COVID-19, résultat textuel (A.1.2.8) : un résultat conforme fait naître un cas candidat du programme
    Étant donné les catalogues du laboratoire et des programmes du tenant, avec les codes du système source
    Et un patient fictif admis il y a 6 jours dans une installation dédiée
    Et une définition publiée du programme « COVID-19, résultat textuel » : organisme « SARS-COV-2 », spécimen « NASOPHARYNX », délai de 48 heures
    Lorsque le laboratoire transmet un résultat « 94500-6 (texte, ST) » de valeur source « DETECTE », prélevé 72 heures après l'admission
    Alors la fiche du patient présente un cas candidat du programme (alerte visuelle du registre)
    Et l'API rend un cas de cette définition pour le patient
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-A51-NONCONFORME

- **Spécification** : [`e2e/tests/a51-surveillance-programmes.spec.ts`](../tests/a51-surveillance-programmes.spec.ts)
- **Test Playwright** : « résultat d'un autre organisme que la définition SARM (A.5.1) : aucun cas n'est créé »
- **Données** : [`e2e/donnees/a51-surveillance-programmes.json`](../donnees/a51-surveillance-programmes.json)
- **Exécution** : `cd e2e && npx playwright test tests/a51-surveillance-programmes.spec.ts -g "résultat d'un autre organisme que la définition SARM \\(A\\.5\\.1\\) : aucun cas n'est créé"`

```gherkin
# language: fr
Scénario: résultat d'un autre organisme que la définition SARM (A.5.1) : aucun cas n'est créé
    Étant donné la définition du programme « SARM » publiée
    Lorsque le laboratoire transmet, pour le même spécimen, un résultat « VRE »
    Alors aucun cas de cette définition n'est créé
    Et la fiche annonce « Aucun cas pour ce patient. »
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
