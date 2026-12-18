# A.2.1 — Facteurs de risque (contacts, temps d'exposition, croisement) ; alertes personnalisables au retour d'un cas contact

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 2 fonctionnalités vérifiées par 2 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Les contacts d'un cas sont trouvés avec leur temps d'exposition, mis sous suivi et alertés | CT-ST17-01 |
| F2 | Le seuil d'acquisition nosocomiale se paramètre et filtre le registre | CT-ST17-02 |

## Cas de tests

### CT-ST17-01

- **Spécification** : [`e2e/tests/st17-contacts.spec.ts`](../tests/st17-contacts.spec.ts)
- **Test Playwright** : « le contact présent dans la même unité est trouvé, mis sous suivi, puis alerté à son transfert (CA-1 à CA-3) »
- **Données** : [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st05-portages.json`](../donnees/st05-portages.json), [`e2e/donnees/st17-contacts.json`](../donnees/st17-contacts.json)
- **Exécution** : `cd e2e && npx playwright test tests/st17-contacts.spec.ts -g "le contact présent dans la même unité est trouvé, mis sous suivi, puis alerté à son transfert \\(CA-1 à CA-3\\)"`

```gherkin
# language: fr
Scénario: le contact présent dans la même unité est trouvé, mis sous suivi, puis alerté à son transfert (CA-1 à CA-3)
    Étant donné un cas index et un autre patient présents dans la même unité pendant la période
    Lorsque l'utilisatrice recherche les contacts du cas index sur la période (« Rechercher les contacts »)
    Alors une ligne présente le contact, avec son temps d'exposition croisé
    Lorsqu'elle met ce contact sous suivi (agent, date de début)
    Alors le suivi est créé et la ligne affiche « sous suivi »
    Lorsque le contact est transféré par l'ADT
    Alors la file des alertes présente une alerte pour le contact
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-ST17-02

- **Spécification** : [`e2e/tests/st17-contacts.spec.ts`](../tests/st17-contacts.spec.ts)
- **Test Playwright** : « le seuil d'acquisition se fixe dans les définitions et le registre se filtre par acquisition (CA-4) »
- **Données** : [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st05-portages.json`](../donnees/st05-portages.json), [`e2e/donnees/st17-contacts.json`](../donnees/st17-contacts.json)
- **Exécution** : `cd e2e && npx playwright test tests/st17-contacts.spec.ts -g "le seuil d'acquisition se fixe dans les définitions et le registre se filtre par acquisition \\(CA-4\\)"`

```gherkin
# language: fr
Scénario: le seuil d'acquisition se fixe dans les définitions et le registre se filtre par acquisition (CA-4)
    Lorsque l'administratrice fixe, dans « Définitions de surveillance », le seuil d'acquisition nosocomiale en heures
    Alors le seuil enregistré est affiché
    Lorsque l'utilisatrice filtre le registre des cas par acquisition « nosocomiale »
    Alors le filtre est appliqué au registre
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
