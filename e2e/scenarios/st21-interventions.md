# ST-21 (A.1.7.3, A.4.7, A.1.3) — Interventions, chirurgien et taux d'ISO ventilés

**Exigences.** A.1.7.3 (numérateurs et dénominateurs par type de chirurgie et chirurgien), A.4.7 (taux d'infections de sites
chirurgicaux), A.1.3 (surveillance des ISO). Attribution d'un cas à l'intervention des 30 jours précédents (ADR 0033).
**Spécification** `e2e/tests/st21-interventions.spec.ts` · **données** `e2e/donnees/st21-interventions.json`.

```gherkin
# language: fr
Fonctionnalité: Interventions chirurgicales et taux d'ISO

  Contexte:
    Étant donné le type d'exposition « Intervention chirurgicale » dénombré en interventions, et une installation dédiée

  Scénario: Une intervention conserve son chirurgien et son type de chirurgie
    Lorsque l'utilisatrice déclare, dans la fiche d'un patient, une intervention avec le code et le nom du chirurgien et le type « HANCHE »
    Alors la liste des expositions présente « Dre Roy (code) · HANCHE »
    Et l'écran ne présente aucune violation d'accessibilité

  Scénario: Le taux d'ISO se ventile par chirurgien
    Étant donné deux interventions d'un chirurgien fréquent et une d'un chirurgien rare en octobre
    Et un cas d'ISO débutant 10 jours après l'intervention du chirurgien rare
    Lorsque l'utilisatrice calcule l'indicateur d'ISO par 100 interventions, ventilé par « Chirurgien »
    Alors le chirurgien fréquent compte 0 cas sur 2 interventions et le chirurgien rare 1 cas sur 1
```
