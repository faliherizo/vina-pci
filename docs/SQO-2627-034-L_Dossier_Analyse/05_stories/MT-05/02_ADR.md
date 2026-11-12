# MT-05 — Décision d'architecture

**Décision :** [ADR 0013](../../../adr/0013-journal-de-configuration-par-interception.md) — chaque gestionnaire de commande de
configuration porte `@ModificationConfiguration(domaine, objet)` ; un aspect du module `audit` exécute la commande et écrit
l'entrée du journal **dans la même transaction**, chaînée par empreinte SHA-256 par tenant. Le journal est en ajout seul.

Options écartées et conséquences : voir l'ADR 0013.

## Statut
Accepté — 12 novembre 2026.
