# A.4.2 — Marquage « tag » manuel ou automatique des porteurs

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 2 fonctionnalités vérifiées par 2 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | Le porteur est marqué manuellement dans la fiche et déclenche une alerte | CT-ST05-01 |
| F2 | Un nouvel agent ajouté au catalogue marque ses porteurs | CT-A77-01 |

## Cas de tests

### CT-ST05-01

- **Spécification** : [`e2e/tests/st05-portages.spec.ts`](../tests/st05-portages.spec.ts)
- **Test Playwright** : « un portage déclaré dans la fiche déclenche une seule alerte au transfert rejoué, accusée dans la file (CA-1, CA-3, CA-5) »
- **Données** : [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st05-portages.json`](../donnees/st05-portages.json)
- **Exécution** : `cd e2e && npx playwright test tests/st05-portages.spec.ts -g "un portage déclaré dans la fiche déclenche une seule alerte au transfert rejoué, accusée dans la file \\(CA-1, CA-3, CA-5\\)"`

```gherkin
# language: fr
Scénario: un portage déclaré dans la fiche déclenche une seule alerte au transfert rejoué, accusée dans la file (CA-1, CA-3, CA-5)
    Étant donné un patient fictif admis par l'ADT, déclaré porteur d'une BMR dans sa fiche (agent, date de début)
    Et le même transfert ADT reçu deux fois
    Lorsque l'utilisatrice ouvre la file des alertes
    Alors une seule alerte figure pour le patient (marquage du porteur, aucun doublon)
    Lorsqu'elle accuse l'alerte
    Alors l'alerte quitte la file
    Et, la case « Afficher aussi les alertes accusées » cochée, l'historique de l'alerte reste consultable
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```

### CT-A77-01

- **Spécification** : [`e2e/tests/a77-nouvel-agent.spec.ts`](../tests/a77-nouvel-agent.spec.ts)
- **Test Playwright** : « un agent ajouté au catalogue déclenche ses propres alertes au transfert du porteur »
- **Données** : [`e2e/donnees/a77-nouvel-agent.json`](../donnees/a77-nouvel-agent.json), [`e2e/donnees/st04-parcours.json`](../donnees/st04-parcours.json), [`e2e/donnees/st05-portages.json`](../donnees/st05-portages.json)
- **Exécution** : `cd e2e && npx playwright test tests/a77-nouvel-agent.spec.ts -g "un agent ajouté au catalogue déclenche ses propres alertes au transfert du porteur"`

```gherkin
# language: fr
Scénario: un agent ajouté au catalogue déclenche ses propres alertes au transfert du porteur
    Étant donné le catalogue des agents désigné dans les paramètres des alertes
    Et un nouvel agent ajouté à ce catalogue dans l'écran des catalogues, sans redéploiement
    Et un patient fictif admis, déclaré porteur du nouvel agent dans sa fiche
    Lorsque le système d'admission transfère le patient dans une autre unité
    Alors la file des alertes présente une alerte de ce nouvel agent pour le patient
    Et chaque écran traversé est conforme : axe-core sans violation, aucun débordement ni chevauchement, cibles ≥ 44 px
```
