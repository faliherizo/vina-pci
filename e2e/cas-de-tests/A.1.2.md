# A.1.2 — Surveillance de l'intégralité des processus SI-SPIN

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 3 fonctionnalités vérifiées par 15 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Chaque programme SI-SPIN est une valeur du catalogue du tenant, à laquelle un cas se déclare | CT-EF002-DACD, CT-EF002-SARM, CT-EF002-ERV, CT-EF002-EPC, CT-EF002-BACT, CT-EF002-INFLUENZA, CT-EF002-GASTRO, CT-EF002-SYNDROMIQUE |
| F2 | Chaque programme à surveillance automatisée fait naître ses cas | CT-A51-A.1.2.4, CT-A51-A.1.2.5, CT-A51-A.1.2.6, CT-A51-A.1.2.9, CT-A51-A.1.2.8 |
| F3 | Complications DACD : saisie et alerte au destinataire | CT-ST23-01, CT-ST23-02 |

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

### CT-EF002-SARM

- **Spécification** : [`e2e/tests/ef002-programmes.spec.ts`](../tests/ef002-programmes.spec.ts)
- **Test Playwright** : « un cas « SARM — colonisation et infection (EF-002) » se déclare et figure dans la fiche du patient »
- **Données** : [`e2e/donnees/ef002-programmes.json`](../donnees/ef002-programmes.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef002-programmes.spec.ts -g "un cas « SARM — colonisation et infection \\(EF-002\\) » se déclare et figure dans la fiche du patient"`

```gherkin
# language: fr
Scénario: un cas « SARM — colonisation et infection (EF-002) » se déclare et figure dans la fiche du patient
    Étant donné le programme « SARM — colonisation et infection », valeur du catalogue des programmes du tenant (aucun programme figé dans le code)
    Et un patient fictif, avec un cas de ce programme déclaré dans une installation
    Lorsque l'utilisatrice ouvre la fiche du patient
    Alors la table « Cas de surveillance » présente le programme « SARM — colonisation et infection »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF002-ERV

- **Spécification** : [`e2e/tests/ef002-programmes.spec.ts`](../tests/ef002-programmes.spec.ts)
- **Test Playwright** : « un cas « ERV — colonisation et infection (EF-002) » se déclare et figure dans la fiche du patient »
- **Données** : [`e2e/donnees/ef002-programmes.json`](../donnees/ef002-programmes.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef002-programmes.spec.ts -g "un cas « ERV — colonisation et infection \\(EF-002\\) » se déclare et figure dans la fiche du patient"`

```gherkin
# language: fr
Scénario: un cas « ERV — colonisation et infection (EF-002) » se déclare et figure dans la fiche du patient
    Étant donné le programme « ERV — colonisation et infection », valeur du catalogue des programmes du tenant (aucun programme figé dans le code)
    Et un patient fictif, avec un cas de ce programme déclaré dans une installation
    Lorsque l'utilisatrice ouvre la fiche du patient
    Alors la table « Cas de surveillance » présente le programme « ERV — colonisation et infection »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF002-EPC

- **Spécification** : [`e2e/tests/ef002-programmes.spec.ts`](../tests/ef002-programmes.spec.ts)
- **Test Playwright** : « un cas « EPC — colonisation et infection (EF-002) » se déclare et figure dans la fiche du patient »
- **Données** : [`e2e/donnees/ef002-programmes.json`](../donnees/ef002-programmes.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef002-programmes.spec.ts -g "un cas « EPC — colonisation et infection \\(EF-002\\) » se déclare et figure dans la fiche du patient"`

```gherkin
# language: fr
Scénario: un cas « EPC — colonisation et infection (EF-002) » se déclare et figure dans la fiche du patient
    Étant donné le programme « EPC — colonisation et infection », valeur du catalogue des programmes du tenant (aucun programme figé dans le code)
    Et un patient fictif, avec un cas de ce programme déclaré dans une installation
    Lorsque l'utilisatrice ouvre la fiche du patient
    Alors la table « Cas de surveillance » présente le programme « EPC — colonisation et infection »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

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

### CT-EF002-INFLUENZA

- **Spécification** : [`e2e/tests/ef002-programmes.spec.ts`](../tests/ef002-programmes.spec.ts)
- **Test Playwright** : « un cas « Influenza (EF-002) » se déclare et figure dans la fiche du patient »
- **Données** : [`e2e/donnees/ef002-programmes.json`](../donnees/ef002-programmes.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef002-programmes.spec.ts -g "un cas « Influenza \\(EF-002\\) » se déclare et figure dans la fiche du patient"`

```gherkin
# language: fr
Scénario: un cas « Influenza (EF-002) » se déclare et figure dans la fiche du patient
    Étant donné le programme « Influenza », valeur du catalogue des programmes du tenant (aucun programme figé dans le code)
    Et un patient fictif, avec un cas de ce programme déclaré dans une installation
    Lorsque l'utilisatrice ouvre la fiche du patient
    Alors la table « Cas de surveillance » présente le programme « Influenza »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF002-GASTRO

- **Spécification** : [`e2e/tests/ef002-programmes.spec.ts`](../tests/ef002-programmes.spec.ts)
- **Test Playwright** : « un cas « Gastroentérite (EF-002) » se déclare et figure dans la fiche du patient »
- **Données** : [`e2e/donnees/ef002-programmes.json`](../donnees/ef002-programmes.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef002-programmes.spec.ts -g "un cas « Gastroentérite \\(EF-002\\) » se déclare et figure dans la fiche du patient"`

```gherkin
# language: fr
Scénario: un cas « Gastroentérite (EF-002) » se déclare et figure dans la fiche du patient
    Étant donné le programme « Gastroentérite », valeur du catalogue des programmes du tenant (aucun programme figé dans le code)
    Et un patient fictif, avec un cas de ce programme déclaré dans une installation
    Lorsque l'utilisatrice ouvre la fiche du patient
    Alors la table « Cas de surveillance » présente le programme « Gastroentérite »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-EF002-SYNDROMIQUE

- **Spécification** : [`e2e/tests/ef002-programmes.spec.ts`](../tests/ef002-programmes.spec.ts)
- **Test Playwright** : « un cas « Surveillance syndromique (EF-002) » se déclare et figure dans la fiche du patient »
- **Données** : [`e2e/donnees/ef002-programmes.json`](../donnees/ef002-programmes.json), [`e2e/donnees/st03-surveillance.json`](../donnees/st03-surveillance.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef002-programmes.spec.ts -g "un cas « Surveillance syndromique \\(EF-002\\) » se déclare et figure dans la fiche du patient"`

```gherkin
# language: fr
Scénario: un cas « Surveillance syndromique (EF-002) » se déclare et figure dans la fiche du patient
    Étant donné le programme « Surveillance syndromique », valeur du catalogue des programmes du tenant (aucun programme figé dans le code)
    Et un patient fictif, avec un cas de ce programme déclaré dans une installation
    Lorsque l'utilisatrice ouvre la fiche du patient
    Alors la table « Cas de surveillance » présente le programme « Surveillance syndromique »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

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

### CT-ST23-01

- **Spécification** : [`e2e/tests/st23-alerte-complication.spec.ts`](../tests/st23-alerte-complication.spec.ts)
- **Test Playwright** : « un formulaire désigné à l'écran prévient le destinataire à chaque saisie (CA-1, CA-4) »
- **Données** : [`e2e/donnees/st23-alerte-complication.json`](../donnees/st23-alerte-complication.json)
- **Exécution** : `cd e2e && npx playwright test tests/st23-alerte-complication.spec.ts -g "un formulaire désigné à l'écran prévient le destinataire à chaque saisie \\(CA-1, CA-4\\)"`

```gherkin
# language: fr
Scénario: un formulaire désigné à l'écran prévient le destinataire à chaque saisie (CA-1, CA-4)
    Étant donné un formulaire de complications désigné à l'écran comme déclencheur d'alerte, avec son destinataire
    Lorsqu'une complication est saisie avec ce formulaire
    Alors le destinataire reçoit un avis à chaque saisie
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST23-02

- **Spécification** : [`e2e/tests/st23-alerte-complication.spec.ts`](../tests/st23-alerte-complication.spec.ts)
- **Test Playwright** : « un formulaire non désigné ne prévient personne (CA-2) »
- **Données** : [`e2e/donnees/st23-alerte-complication.json`](../donnees/st23-alerte-complication.json)
- **Exécution** : `cd e2e && npx playwright test tests/st23-alerte-complication.spec.ts -g "un formulaire non désigné ne prévient personne \\(CA-2\\)"`

```gherkin
# language: fr
Scénario: un formulaire non désigné ne prévient personne (CA-2)
    Étant donné un formulaire non désigné comme déclencheur
    Lorsqu'un événement est saisi avec ce formulaire
    Alors aucun avis n'est émis
```
