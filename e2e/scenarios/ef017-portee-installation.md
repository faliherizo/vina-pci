# EF-017 — Utilisateur limité à une installation

**Exigence.** EF-017 (A.4.5) : la consultation régionale est réservée aux utilisateurs autorisés ; une conseillère dont le rôle ne
vaut que pour une installation ne voit que les cas de cette installation. Les permissions sont résolues côté serveur à chaque requête
(MT-07, ADR 0007).
**Spécification** `e2e/tests/ef017-portee-installation.spec.ts` · **données** `e2e/donnees/ef017-portee-installation.json`.

```gherkin
# language: fr
Fonctionnalité: Portée d'installation d'un rôle

  Contexte:
    Étant donné deux installations du tenant, « Hull » et « Gatineau », et un cas déclaré dans chacune pour un même patient fictif
    Et un rôle « Conseillère PCI (lecture des cas) » attribué à une nouvelle utilisatrice pour l'installation « Gatineau » seulement

  Scénario: La conseillère limitée ne voit que les cas de son installation
    Lorsqu'elle ouvre la fiche du patient
    Alors la section « Cas de surveillance » ne présente que le cas de « Gatineau »
    Et l'écran ne présente aucune violation d'accessibilité

  Scénario: L'administratrice régionale voit les cas des deux installations
    Lorsque l'administratrice de démonstration ouvre la même fiche
    Alors les cas de « Hull » et de « Gatineau » y figurent
```
