# ST-37 (C-71 / Q-79 ; A.1.7.3, A.4.7) — Chirurgien désigné par le référentiel

**Exigences.** A.1.7.3 (numérateurs et dénominateurs par chirurgien), A.4.7 (taux d'ISO), réponse C-71 de l'addenda 03.
**Décision** ADR 0046 : le chirurgien est une valeur du catalogue que le tenant désigne pour le rôle `exposition.chirurgien` ;
l'exposition n'en conserve que le code, le nom est lu dans le catalogue.
**Spécification** `e2e/tests/st37-chirurgien.spec.ts` · **données** `e2e/donnees/st37-chirurgien.json` (fictives).

```gherkin
# language: fr
Fonctionnalité: Chirurgien de l'intervention choisi dans le référentiel

  Contexte:
    Étant donné le type d'exposition « Intervention chirurgicale » dénombré en interventions, une installation dédiée
    Et le catalogue « e2e-chirurgiens » du référentiel du tenant

  Scénario: L'administratrice désigne le catalogue des chirurgiens
    Lorsque, dans « Paramètres des expositions », elle choisit le catalogue « e2e-chirurgiens » dans la modale des chirurgiens
    Alors la page présente ce catalogue comme catalogue des chirurgiens
    Et l'écran ne présente aucune violation d'accessibilité, modale ouverte comme fermée

  Scénario: Une intervention nomme son chirurgien par sa valeur du catalogue
    Étant donné le chirurgien « Dre Roy » (code unique au tir) en vigueur dans le catalogue désigné
    Lorsque l'utilisatrice déclare, dans la fiche d'un patient, une intervention de type « HANCHE » en choisissant « Dre Roy (code) »
    Alors la liste des expositions présente « Dre Roy (code) · HANCHE »
    Et l'écran ne présente aucune violation d'accessibilité

  Scénario: Le taux d'ISO se ventile par chirurgien nommé
    Étant donné deux interventions de « Dre Roy » et une de « Dr Lavoie » en octobre
    Et un cas d'ISO débutant 10 jours après l'intervention de « Dr Lavoie »
    Lorsque l'utilisatrice calcule l'indicateur d'ISO par 100 interventions, ventilé par « Chirurgien »
    Alors « Dre Roy (code) » compte 0 cas sur 2 interventions et « Dr Lavoie (code) » 1 cas sur 1
```
