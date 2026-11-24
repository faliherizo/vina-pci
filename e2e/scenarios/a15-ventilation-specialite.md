# A.1.5 et A.4.5 — Taux ventilé par spécialité

**Exigences.** A.1.5 (taux d'incidence par unité, médecin, groupe de patients), A.4.5 (interroger les installations et filtrer par
service), A.7.5 (croiser les domaines) ; EF-007.
**Spécification** `e2e/tests/a15-ventilation-specialite.spec.ts` · **données** `e2e/donnees/a15-ventilation-specialite.json`.

```gherkin
# language: fr
Fonctionnalité: Ventilation d'un taux par axe clinique

  Contexte:
    Étant donné un indicateur rapporté aux patients-jours pour un programme du catalogue
    Et un patient fictif admis en médecine interne (spécialité « MED ») par le système d'admission, dans une installation dédiée
    Et un cas de ce programme déclaré pour ce patient pendant son séjour

  Scénario: Le taux se ventile par spécialité
    Lorsque l'utilisatrice calcule le taux de l'indicateur pour l'installation, ventilé par « Spécialité »
    Alors le tableau « Taux par Spécialité » présente la ligne « Médecine interne »
    Et l'écran ne présente aucune violation d'accessibilité
```
