# MT-03 — Décision d'architecture

**Décision :** module `organisation` séparé ; `Installation` et `Unite` sont deux agrégats (une unité se crée sans charger
toutes les autres) ; le module publie le port `RepertoireInstallations` que le module `patient` consomme par une couche
anticorruption pour vérifier la portée d'un identifiant. Aucun ADR nouveau : application des ADR 0002, 0004, 0005.

## Statut
Acceptée.
