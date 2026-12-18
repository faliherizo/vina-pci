# A.4.12 — Complications (colectomies, mortalité post-DACD) avec alertes (souhaitable)

**Critère** de l'annexe 7.00, section A · **Souhaitable** · 2 fonctionnalités vérifiées par 3 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Une complication saisie avec un formulaire désigné alerte son destinataire | CT-ST23-01, CT-ST23-02 |
| F2 | Les complications (colectomie, décès) sont réparties par issue | CT-ST19-01 |

## Cas de tests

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
