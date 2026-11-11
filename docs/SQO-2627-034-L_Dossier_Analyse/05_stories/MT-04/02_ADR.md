# MT-04 — Décision d'architecture

**Décision :** application de l'[ADR 0005](../../../adr/0005-configuration-dynamique-par-catalogues.md) dans le module
`referentiel`, sans nouvel ADR.

- `Catalogue`, `ValeurCatalogue` et `Correspondance` sont **trois agrégats** : une valeur s'ajoute sans charger tout le
  catalogue (des centaines de pathogènes), une correspondance sans charger les valeurs.
- La règle « une seule correspondance en vigueur par (système, catalogue, code source) » est garantie **en base** par un index
  unique partiel sur les correspondances non fermées : deux administrateurs concurrents ne peuvent pas créer de doublon.
- `referentiel` publie le port `ValeursCatalogue` (valeurs d'un catalogue désigné par son code, vigueur évaluée au jour de
  l'horloge) ; `organisation` le consomme par une couche anticorruption (`TypesInstallationAdaptateur`) pour le type
  d'installation. La résolution d'un code source est servie par `GET /api/v1/referentiels/resolutions` ; le port publié
  `ResolutionCodes` sera ajouté avec son premier consommateur (ST-01), pas avant.
- Le **code de catalogue** attendu par un module (`type-installation`) est une constante de ce module : c'est un contrat de
  schéma, pas une valeur fonctionnelle (les valeurs restent des données du tenant).
- Options écartées : énumération `TypeInstallation` (contraire à C-09) ; un seul agrégat `Catalogue` contenant ses valeurs
  (chargement intégral à chaque ajout, contention) ; unicité des correspondances vérifiée seulement en Java (course).

## Statut
Acceptée.
