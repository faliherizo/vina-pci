# ST-04 — Décision d'architecture

**Décisions :** historisation des mouvements (événements horodatés, localisation calculée) ;
[ADR 0005](../../../adr/0005-configuration-dynamique-par-catalogues.md) (catalogues désignés par le tenant) ;
[ADR 0009](../../../adr/0009-spring-data-jpa-pour-les-nouveaux-adaptateurs.md) (module `precaution` en Spring Data JPA).

- **La sortie est un mouvement** (`SORTIE`) et une annulation ADT (A12, A13) **marque** le mouvement visé (`annuleLe`) au lieu de
  le supprimer : l'historique est intègre (règle 1, CA-3), la localisation courante et la sortie sont calculées sur les mouvements
  non annulés. La colonne `sorti_le` reste une projection recalculée à chaque enregistrement (lecture et index sans calcul).
- **Module `precaution`** distinct de `parcours` : cycle de vie propre (déclaration, levée), catalogues propres, et ST-05 en
  dérivera les alertes ; il lit `patient` (existence), `organisation` (installation) et `referentiel` (valeurs des catalogues
  désignés) par leurs ports publiés seulement.
- **Portée par installation** (MT-07) appliquée dans les gestionnaires de requête et de commande, par `PorteeUtilisateur`, jamais
  dans l'interface seule.
- Options écartées :
  - **Supprimer et réécrire le mouvement** à l'annulation : perd la trace exigée par CA-3 et par les enquêtes d'éclosion (ST-06).
  - **Chronologie unique paginée par curseur** côté serveur : obligerait `parcours` à lire `precaution` (ou l'inverse) pour une
    fusion triée ; aux volumes d'un patient (≤ 200 séjours), la composition dans la fiche suffit.
  - **Précautions dans `parcours`** : couplerait deux cycles de vie et deux jeux de permissions.

## Statut
Acceptée (11 novembre 2026).
