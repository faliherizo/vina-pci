# ST-76 — Déclarations SI-SPIN en mode manuel

| Épopée | Modules | Exigences |
|---|---|---|
| Transmission | `transmission` (désignation, boîte d'envoi), client `transmission` | Réponses **E-115** et **E-117** (addenda 05), C-43, C-46 ; B.7.3, B.7.27 ; ADR 0022 |

## Récit
En tant que conseillère en prévention des infections, si l'interface avec SI-SPIN n'est pas en service, je veux voir les déclarations
à saisir à la main dans SI-SPIN et indiquer celles que j'ai saisies, afin qu'aucune déclaration ne soit oubliée ni saisie deux fois.

## Validation au regard du besoin
- **E-115** : l'interface se réalise avec l'INSPQ ; « si impossible, la saisie dans SI-SPIN se fera manuellement ». **E-117** : le
  maintien d'un processus manuel demeure une option.
- Aujourd'hui, une déclaration non transmissible reste `EN_ATTENTE` (« destination non configurée ») et est revue chaque heure, sans
  issue : la file ne dit pas ce qui reste à saisir, et rien n'empêche une double saisie quand l'interface est mise en service ensuite.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Le pilote (`transmission.administrer`) choisit le mode **manuel** pour SI-SPIN dans la désignation ; le choix est journalisé (MT-05). | `SaisieManuelleDomaineTest`, `SaisieManuelleTest`, `TransmissionControllerTest` |
| CA-2 | En mode manuel, la distribution ne tente aucun envoi vers SI-SPIN : la déclaration passe à l'état `A_SAISIR`. Le renvoi au système d'admission (ST-28) n'est pas touché. | `SaisieManuelleTest` (`doitMettreASaisirSansRienLireNiEnvoyerEnModeManuel`, `doitEnvoyerLesRenvoisAuSystemeDAdmissionMemeEnModeManuel`) |
| CA-3 | La file des transmissions filtre les déclarations `A_SAISIR` et montre, pour chacune, le lien vers la fiche du patient où lire les données à reporter dans SI-SPIN. | `TransmissionContrat`, `TransmissionControllerTest`, `PageDeclarationsASaisir.test.tsx` |
| CA-4 | La conseillère (`transmission.saisir`) marque une déclaration « saisie manuellement » : état `SAISIE_MANUELLE`, auteur et moment conservés ; une déclaration déjà transmise ou saisie ne peut pas l'être. | `SaisieManuelleDomaineTest`, `SaisieManuelleTest`, `TransmissionControllerTest` |
| CA-5 | Revenir au mode automatique remet les déclarations `A_SAISIR` en attente d'envoi ; celles qui sont `SAISIE_MANUELLE` ne sont jamais envoyées. | `SaisieManuelleTest` |
| CA-6 | Modale native de confirmation, axe-core à 0, 4 largeurs sans superposition. | E2E `st76-spin-manuel` |

## Conception
- `Designation` reçoit `declarationsManuelles` (booléen, faux par défaut) ; colonne ajoutée par un nouveau changeset.
- `StatutTransmission` reçoit `A_SAISIR` et `SAISIE_MANUELLE` ; `Transmission.aSaisir(le)`, `reprendre(le)` et
  `saisieManuellement(par, le)` portent les règles (pas de modèle anémique) ; exception métier `SaisieManuelleImpossible`
  (`transmission.saisie-impossible`, 409) : seule une déclaration **SI-SPIN** « à saisir » ou « en exception » se marque saisie.
- Nouvelle permission `transmission.saisir`, déclarée dans `ReglesAccesTransmission` ; route `POST /api/v1/transmissions/{id}/saisie` ;
  `GET /api/v1/transmissions` accepte `statut` et s'ouvre à `transmission.saisir` ; la réponse porte l'identifiant interne du patient
  (jamais un identifiant de patient), pour ouvrir sa fiche — la consultation y reste journalisée comme ailleurs.
- Écran UI-99 « Déclarations à saisir dans SI-SPIN » (`/surveillance/declarations-a-saisir`), modale native de confirmation ; case du
  mode manuel dans la désignation (UI-52).

## Séquences
**Nominal.** Décision d'un cas désigné → `PreparerTransmissionGestionnaire` met une transmission SI-SPIN `EN_ATTENTE` → la distribution
planifiée (chaque minute) lit la désignation : mode manuel → `Transmission.aSaisir` (`A_SAISIR`, rien n'est lu ni divulgué) → la
conseillère ouvre UI-99, puis la fiche du patient, reporte la déclaration dans SI-SPIN → « Marquer comme saisie » → modale →
`POST /api/v1/transmissions/{id}/saisie` → `SaisirTransmissionGestionnaire` charge, applique `saisieManuellement(acteur, maintenant)`
et remplace le suivi **seulement si le statut lu n'a pas changé** (compare-et-remplace) → 204.

**Erreurs.** Transmission absente ou d'un autre tenant → 404 `transmission.introuvable`. Déjà transmise, déjà saisie, renvoi au système
d'admission, ou saisie par une autre personne entre la lecture et l'écriture → 409 `transmission.saisie-impossible`. Statut de filtre
inconnu → 400 `transmission.statut-invalide`. Sans `transmission.saisir` → 403. Retour au mode automatique : les déclarations `A_SAISIR`
sont reprises (`EN_ATTENTE`) par compare-et-remplace avant le lot ; une saisie concurrente l'emporte.

## Modèle de données (local)
`transmission.designation` + `declarations_manuelles boolean NOT NULL DEFAULT false` ; `transmission.transmission` + `saisie_par
VARCHAR(200)` (sujet du fournisseur d'identité, jamais un nom), index `(locataire_id, statut, preparee_le)`. Le moment de la saisie est
`transmise_le`. RLS forcée inchangée.

## Contrat d'API
| Route | Permission | Entrée | Réponses |
|---|---|---|---|
| `GET /api/v1/transmissions?page&taille&statut` | `transmission.administrer` ou `transmission.saisir` | `statut` facultatif parmi les cinq | 200 page (`patient` : identifiant interne ou null) ; 400 statut inconnu |
| `POST /api/v1/transmissions/designation` | `transmission.administrer` | `declarationsManuelles` facultatif (faux) | 204 ; 400 |
| `POST /api/v1/transmissions/{id}/saisie` | `transmission.saisir` | aucun corps | 204 ; 404 ; 409 |

## Sécurité (OWASP API Top 10 2023, ASVS niveau 2)
| Risque | Traitement |
|---|---|
| API1 BOLA | Tenant du jeton, `PorteeLocataire` et RLS ; transmission d'un autre tenant → 404 (`TransmissionControllerTest`). |
| API2 Authentification | Inchangée (jeton du fournisseur d'identité, session requise). |
| API3 Exposition de propriétés | La file n'expose que l'identifiant interne du patient, jamais un identifiant (NAM, dossier) ; les données se lisent dans la fiche, où la consultation est journalisée. |
| API4 Ressources | Pagination bornée existante ; aucune nouvelle charge lourde. |
| API5 Fonctions | Route déclarée dans `ReglesAccesTransmission` ; désignation réservée à `transmission.administrer`. Écart assumé : `transmission.saisir` lit toute la file (tous statuts) — restreindre aux déclarations SI-SPIN est noté comme amélioration. |
| API6 Flux sensibles | Double saisie empêchée par le compare-et-remplace (409). |
| API7 SSRF, API10 consommation d'API | Non applicables : aucun appel sortant ajouté ; en mode manuel, rien n'est envoyé. |
| API8 Configuration | Aucun réglage nouveau ; choix du mode journalisé (MT-05). |
| API9 Inventaire | OpenAPI régénéré, matrice des tests de pénétration à jour. |

## Plan de tests
Domaine `SaisieManuelleDomaineTest` ; application `SaisieManuelleTest` (mode manuel, reprise, saisie, conflit simultané, filtre) ;
contrat de port `TransmissionContrat` (doublure et JPA, dont le compare-et-remplace) ; API `TransmissionControllerTest` (un comportement
par test : saisie, double saisie 409, 403, 404 autre tenant, 400 statut, désignation) ; démonstration `ProfilsDemonstrationTest` ; client
`PageDeclarationsASaisir.test.tsx` ; E2E `st76-spin-manuel` (4 largeurs, axe-core dans chaque état, modale ouverte comprise).

## Statut
Réalisé le 2026-12-13 (branche `fonction/st76-saisie-manuelle-si-spin`).
- Changesets `pci:transmission:003-declarations-manuelles` (colonnes `declarations_manuelles`, `saisie_par`, index par statut),
  `pci:identite:demo-032-saisie-si-spin` (conseillère, gestionnaire, super-utilisateur) et `demo-033-saisie-si-spin-administration`.
- Tests : `SaisieManuelleDomaineTest` (17), `SaisieManuelleTest` (12), `TransmissionContrat` (3 essais de plus, doublure et JPA),
  `TransmissionControllerTest` (7 de plus), `ProfilsDemonstrationTest` ; client `PageDeclarationsASaisir.test.tsx` (7),
  `PageTransmissions.test.tsx`, `TransmissionGatewayHttp.test.ts` ; E2E `st76-spin-manuel` sur le tenant voisin (le mode manuel vaut
  pour tout le tenant : il ne doit perturber ni `st07a` ni `ef006`).
- OpenAPI régénéré, ligne SLO, matrice d'accès des tests de pénétration, maquette UI-99.
- Revue `gardien-architecture` : compare-et-remplace ajouté contre la double saisie, tests du contrôleur découpés, code `transmission.statut-invalide`, glossaire. Améliorations notées, non faites : file restreinte aux déclarations SI-SPIN pour `transmission.saisir` ; déclarations en exception absentes de UI-99 (saisissables par l'API) ; retour à la dernière page après la saisie du dernier élément d'une page.
- Non exécutés : suite E2E complète, mutations PIT et Stryker (fin de semaine).
