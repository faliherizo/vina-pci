# ST-65 — Espace super-administrateur : vue d'ensemble, modules et registre des tenants

| Épopée | Modules | Exigences |
|---|---|---|
| Console de l'éditeur (multi-tenant) | `locataire` (serveur et client), navigation `app` | MT-01, MT-01 bis, MT-10 a, ADR 0011, ADR 0019 |

## Récit
En tant qu'opérateur de la plateforme, je veux une vue d'ensemble des tenants et des modules et gérer les modules depuis le catalogue
lui-même, afin de piloter le parc des organisations sans ouvrir chaque fiche de tenant une à une.

## Validation au regard du besoin
- Demande du 9 décembre 2026 : « mettre en place un espace superadmin pour gérer les modules et les tenants ».
- La console existe (MT-01 bis : registre, fiche, statut, destruction ; MT-10 a : modules par tenant ; MT-10 b/c : offres et
  facturation ; ST-41 : arrêts). Il manque une vue d'ensemble, une recherche dans le registre et une gestion des modules par module
  (qui l'a, qui ne l'a pas), reprise de l'espace super-administrateur d'urgences-sante (catalogue groupé par famille, recherche,
  effet des dépendances annoncé avant l'enregistrement).
- Les règles d'activation restent celles du serveur (ADR 0019 : socle jamais désactivable, dépendances, offre du tenant) ; la console
  ne fait qu'annoncer leur effet.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | `GET /api/v1/plateforme/synthese` (permission `plateforme.locataires.lire`) rend le nombre de tenants inscrits, actifs et suspendus, et pour chaque module connu : socle, modules requis, modules qui le requièrent, nombre de tenants où il est actif (un module du socle l'est partout). | `LireSynthesePlateformeTest`, `SynthesePlateformeControllerTest` |
| CA-2 | `GET /api/v1/plateforme/locataires?recherche=&statut=` filtre le registre côté serveur : texte cherché sans casse dans le code ou le nom (`%` et `_` pris littéralement), statut `ACTIF` ou `SUSPENDU` ; un autre statut → 400 `locataire.statut-inconnu` sur le champ `statut`. La pagination porte sur la liste filtrée. | `LocataireControllerTest`, `ListerLocatairesTest` |
| CA-3 | `GET /api/v1/plateforme/modules/{code}/locataires` (permission `plateforme.locataires.lire`) rend, paginés, les tenants avec l'état du module pour chacun ; module inconnu → 404 `locataire.module-introuvable`. | `ListerLocatairesDuModuleTest`, `SynthesePlateformeControllerTest` |
| CA-4 | Page « Vue d'ensemble » (`/plateforme`, accueil de l'opérateur) : indicateurs, adoption de chaque module, accès au registre et aux modules. | `PageVueEnsemble.test.tsx`, `st65-console-plateforme.spec.ts` |
| CA-5 | Page « Modules » (`/plateforme/modules`) : catalogue groupé par famille, filtrable ; un module choisi montre ses tenants paginés et permet de l'activer ou de le désactiver pour chacun, après une confirmation (modale native) qui annonce les modules entraînés par les dépendances ; l'enregistrement passe par la route existante `POST /locataires/{id}/modules` (permission `plateforme.locataires.administrer`) ; un refus du serveur (offre, socle) est affiché. | `effetBascule.test.ts`, `PageModules.test.tsx`, `st65-console-plateforme.spec.ts` |
| CA-6 | Registre : champ de recherche et filtre de statut ; la page revient à 1 à chaque changement. | `PageLocataires.test.tsx`, `st65-console-plateforme.spec.ts` |
| CA-7 | Les deux nouveaux écrans passent les contrôles de conformité (axe-core à 0, 4 largeurs sans débordement ni superposition, cibles ≥ 44 px). | `ecrans.spec.ts` (entrées UI-93, UI-94) |

## Conception
- **Serveur** (module `locataire`, portée plateforme, ADR 0011) :
  - critère `application/critere/CriteresRegistre` (recherche, `StatutRegistre`) porté par `ListerLocatairesRequete` ;
  - port `EtatsLocatairesLecture` (état de chaque tenant : code, nom, actif, modules inactifs), implanté par l'adaptateur existant
    `LocataireLectureAdaptateur` (aucun nouvel adaptateur `JdbcClient`, aucune construction SQL non portable nouvelle) ;
  - requêtes `LireSynthesePlateformeRequete` et `ListerLocatairesDuModuleRequete` : l'agrégation se fait en mémoire, le registre
    des tenants d'une plateforme restant de l'ordre de la dizaine à la centaine de lignes ;
  - exception `ModuleIntrouvable` (404).
- **Client** (module `locataire`) : règles pures `familleDuModule`, `effetBascule` (fermeture des dépendances dans les deux sens) ;
  pages `PageVueEnsemble`, `PageModules` ; modale `ModaleBasculeModule` ; registre filtrable.
- **Navigation** : groupe « Plateforme » ouvert par « Vue d'ensemble », suivi de « Modules ».
- **MCD** : sans objet (aucune table, aucune colonne). **Contrat d'API** : `docs/api/openapi.json` régénéré.
- **Maquettes** : UI-93 (vue d'ensemble), UI-94 (modules) dans `07_maquettes_UI/`.

## Hors périmètre
Quotas, consommation, bannière de maintenance globale (déjà couverte par les arrêts planifiés, ST-41), emprunt d'identité.
