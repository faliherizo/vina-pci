# ST-21 (A.1.7.3, A.4.7, A.1.3) — Interventions et type de chirurgie

**Exigences.** A.1.7.3 (numérateurs et dénominateurs par type de chirurgie et chirurgien), A.4.7 (taux d'infections de sites
chirurgicaux), A.1.3 (surveillance des ISO). Attribution d'un cas à l'intervention des 30 jours précédents (ADR 0033).
**Spécification** `e2e/tests/st21-interventions.spec.ts` · **données** `e2e/donnees/st21-interventions.json`.

Le chirurgien, choisi depuis ST-37 dans le catalogue désigné par le tenant, et le taux d'ISO ventilé par chirurgien sont éprouvés
par [st37-chirurgien.md](st37-chirurgien.md) (ADR 0046).

```gherkin
# language: fr
Fonctionnalité: Interventions chirurgicales

  Contexte:
    Étant donné le type d'exposition « Intervention chirurgicale » dénombré en interventions, et une installation dédiée

  Scénario: Une intervention conserve son type de chirurgie
    Lorsque l'utilisatrice déclare, dans la fiche d'un patient, une intervention de type « HANCHE », sans chirurgien
    Alors la liste des expositions présente « HANCHE »
    Et l'écran ne présente aucune violation d'accessibilité
```
