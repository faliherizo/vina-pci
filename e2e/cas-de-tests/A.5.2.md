# A.5.2 — Adapter les règles aux normes de l'organisme

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 1 fonctionnalités vérifiées par 1 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | La règle s'adapte aux normes de l'organisme par une nouvelle version | CT-A52-01 |

## Cas de tests

### CT-A52-01

- **Spécification** : [`e2e/tests/a52-revision-definition.spec.ts`](../tests/a52-revision-definition.spec.ts)
- **Test Playwright** : « la version adaptée, publiée par une autre personne, remplace la précédente pour les résultats suivants »
- **Données** : [`e2e/donnees/a51-surveillance-programmes.json`](../donnees/a51-surveillance-programmes.json), [`e2e/donnees/a52-revision-definition.json`](../donnees/a52-revision-definition.json)
- **Exécution** : `cd e2e && npx playwright test tests/a52-revision-definition.spec.ts -g "la version adaptée, publiée par une autre personne, remplace la précédente pour les résultats suivants"`

```gherkin
# language: fr
Scénario: la version adaptée, publiée par une autre personne, remplace la précédente pour les résultats suivants
    Étant donné une définition SARM dont la version en vigueur exige un délai de 48 heures
    Et un premier patient fictif dont le SARM prélevé 72 heures après l'admission a fait naître un cas candidat
    Et l'administratrice qui rédige à l'écran une nouvelle version exigeant 96 heures (norme de l'organisme)
    Et l'approbateur qui l'approuve et la publie à l'écran, avec sa date d'effet
    Lorsque le laboratoire transmet le même résultat pour un second patient, prélevé 72 heures après son admission
    Alors aucun cas de cette définition n'est créé pour ce second patient
    Et la liste des définitions affiche « Version N en vigueur depuis le <date d'effet> »
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
