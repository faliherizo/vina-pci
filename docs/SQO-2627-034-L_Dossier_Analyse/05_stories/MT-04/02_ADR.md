# MT-04 — Décision d'architecture

**Décision :** application de l'[ADR 0005](../../../adr/0005-configuration-dynamique-par-catalogues.md) dans le module
`referentiel`, sans nouvel ADR.

- `Catalogue`, `ValeurCatalogue` et `Correspondance` sont **trois agrégats** : une valeur s'ajoute sans charger tout le
  catalogue (des centaines de pathogènes), une correspondance sans charger les valeurs.
- La règle « une seule correspondance en vigueur par (système, catalogue, code source) » est garantie **en base** par un index
  unique partiel sur les correspondances non fermées : deux administrateurs concurrents ne peuvent pas créer de doublon.
- `referentiel` publie le port `ValeursCatalogue` (catalogues du tenant, un catalogue par identifiant, ses valeurs) ;
  `organisation` le consomme par une couche anticorruption (`CataloguesReferentielAdaptateur`). Le catalogue des types
  d'installation est **désigné par le tenant** (`organisation.parametre_organisation`), jamais nommé dans le code. La résolution d'un code source est servie par `GET /api/v1/referentiels/resolutions` ; le port publié
  `ResolutionCodes` sera ajouté avec son premier consommateur (ST-01), pas avant.
- L'existence du catalogue désigné se vérifie **par identifiant**, jamais dans la liste bornée à 200 (défaut révélé par le
  tir JMeter : un tenant de plus de 200 catalogues voyait sa désignation refusée) ; le catalogue désigné figure toujours parmi
  les choix proposés.
- Options écartées : énumération `TypeInstallation` (contraire à C-09) ; code de catalogue `type-installation` attendu par le
  module (premier choix, refusé par l'utilisateur : « tout doit être dynamique ») ; un seul agrégat `Catalogue` contenant ses
  valeurs (chargement intégral à chaque ajout, contention) ; unicité des correspondances vérifiée seulement en Java (course).

## Statut
Acceptée.
