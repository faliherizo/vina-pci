# A.1.2.3 — Bactériémies sur accès veineux en hémodialyse

**Critère** de l'annexe 7.00, section A · **Obligatoire** · 2 fonctionnalités vérifiées par 2 cas de tests.

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).

## Fonctionnalités vérifiées

| # | Fonctionnalité | Cas de tests |
|---|---|---|
| F1 | L'exposition « Cathéter d'hémodialyse » se déclare dans la fiche | CT-EF003-HEMODIALYSE |
| F2 | Les jours d'exposition comptent au dénominateur | CT-ST03BIS-01 |

## Cas de tests

### CT-EF003-HEMODIALYSE

- **Spécification** : [`e2e/tests/ef003-procedures.spec.ts`](../tests/ef003-procedures.spec.ts)
- **Test Playwright** : « une exposition « Cathéter d'hémodialyse » (bactériémie sur cathéter d'hémodialyse) se déclare dans la fiche du patient »
- **Données** : [`e2e/donnees/ef003-procedures.json`](../donnees/ef003-procedures.json), [`e2e/donnees/st03bis-expositions.json`](../donnees/st03bis-expositions.json)
- **Exécution** : `cd e2e && npx playwright test tests/ef003-procedures.spec.ts -g "une exposition « Cathéter d'hémodialyse » \\(bactériémie sur cathéter d'hémodialyse\\) se déclare dans la fiche du patient"`

```gherkin
# language: fr
Scénario: une exposition « Cathéter d'hémodialyse » (bactériémie sur cathéter d'hémodialyse) se déclare dans la fiche du patient
    Étant donné le catalogue des types d'exposition désigné par le tenant
    Et un patient fictif dont l'utilisatrice ouvre la fiche
    Lorsqu'elle déclare, par la modale « Déclarer une exposition », une exposition « Cathéter d'hémodialyse » : installation, début
    Alors la modale se ferme
    Et la fiche propose « Retirer l'exposition Cathéter d'hémodialyse » : l'exposition à risque de bactériémie sur cathéter d'hémodialyse est suivie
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
