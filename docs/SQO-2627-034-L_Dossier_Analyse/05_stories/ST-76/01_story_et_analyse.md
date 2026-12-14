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
| CA-7 (b) | Sans `transmission.administrer`, la file ne rend que les déclarations destinées à SI-SPIN (refus par défaut, décidé côté serveur) ; demander les renvois au système d'admission rend une page vide. Filtre `destination` facultatif. | `ListerTransmissionsTest`, `TransmissionContrat`, `TransmissionControllerTest` |
| CA-8 (b) | UI-99 montre aussi, dans une seconde section, les déclarations SI-SPIN en exception, avec le motif du refus, saisissables de la même façon. | `PageDeclarationsASaisir.test.tsx` |
| CA-9 (b) | Après la saisie du dernier élément d'une page, la section revient à la dernière page qui existe encore. | `pagination.test.ts`, `PageDeclarationsASaisir.test.tsx` |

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
- Améliorations (b) : critères `CriteresFileTransmissions` (statut, destination ; valeur inconnue → 400 sur son champ) ;
  `ListerTransmissionsGestionnaire` reçoit `PorteeUtilisateur` et limite la file à SI-SPIN sans `transmission.administrer` (détenue
  sur une installation au moins : la file n'est rattachée à aucune) ; une requête JPQL par combinaison de filtres. Côté client,
  `SectionDeclarations` (une par statut, `A_SAISIR` et `EXCEPTION`, destination SI-SPIN) et la règle `pageExistante`.

## Séquences
**Nominal.** Décision d'un cas désigné → `PreparerTransmissionGestionnaire` met une transmission SI-SPIN `EN_ATTENTE` → la distribution
planifiée (chaque minute) lit la désignation : mode manuel → `Transmission.aSaisir` (`A_SAISIR`, rien n'est lu ni divulgué) → la
conseillère ouvre UI-99, puis la fiche du patient, reporte la déclaration dans SI-SPIN → « Marquer comme saisie » → modale →
`POST /api/v1/transmissions/{id}/saisie` → `SaisirTransmissionGestionnaire` charge, applique `saisieManuellement(acteur, maintenant)`
et remplace le suivi **seulement si le statut lu n'a pas changé** (compare-et-remplace) → 204.

**Erreurs.** Transmission absente ou d'un autre tenant → 404 `transmission.introuvable`. Déjà transmise, déjà saisie, renvoi au système
d'admission, ou saisie par une autre personne entre la lecture et l'écriture → 409 `transmission.saisie-impossible`. Statut de filtre
inconnu → 400 `transmission.statut-invalide` ; destination inconnue → 400 `transmission.destination-invalide`. Sans `transmission.saisir` → 403. Retour au mode automatique : les déclarations `A_SAISIR`
sont reprises (`EN_ATTENTE`) par compare-et-remplace avant le lot ; une saisie concurrente l'emporte.

## Modèle de données (local)
`transmission.designation` + `declarations_manuelles boolean NOT NULL DEFAULT false` ; `transmission.transmission` + `saisie_par
VARCHAR(200)` (sujet du fournisseur d'identité, jamais un nom), index `(locataire_id, statut, preparee_le)`. Le moment de la saisie est
`transmise_le`. RLS forcée inchangée.

## Contrat d'API
| Route | Permission | Entrée | Réponses |
|---|---|---|---|
| `GET /api/v1/transmissions?page&taille&statut&destination` | `transmission.administrer` ou `transmission.saisir` (SI-SPIN seulement) | `statut` facultatif parmi les cinq ; `destination` facultative (`SI_SPIN`, `ADMISSION`) | 200 page (`patient` : identifiant interne ou null) ; 400 statut ou destination inconnus |
| `POST /api/v1/transmissions/designation` | `transmission.administrer` | `declarationsManuelles` facultatif (faux) | 204 ; 400 |
| `POST /api/v1/transmissions/{id}/saisie` | `transmission.saisir` | aucun corps | 204 ; 404 ; 409 |

## Sécurité (OWASP API Top 10 2023, ASVS niveau 2)
| Risque | Traitement |
|---|---|
| API1 BOLA | Tenant du jeton, `PorteeLocataire` et RLS ; transmission d'un autre tenant → 404 (`TransmissionControllerTest`). |
| API2 Authentification | Inchangée (jeton du fournisseur d'identité, session requise). |
| API3 Exposition de propriétés | La file n'expose que l'identifiant interne du patient, jamais un identifiant (NAM, dossier) ; les données se lisent dans la fiche, où la consultation est journalisée. |
| API4 Ressources | Pagination bornée existante ; aucune nouvelle charge lourde. |
| API5 Fonctions | Route déclarée dans `ReglesAccesTransmission` ; désignation réservée à `transmission.administrer`. Sans `transmission.administrer`, la file se limite côté serveur aux déclarations destinées à SI-SPIN (`ListerTransmissionsGestionnaire`, refus par défaut : portée absente = aucune installation) ; les renvois au système d'admission (ST-28) n'y paraissent jamais, même demandés par `destination=ADMISSION` (page vide) — `ListerTransmissionsTest`, `TransmissionControllerTest`. |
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
- Revue `gardien-architecture` : compare-et-remplace ajouté contre la double saisie, tests du contrôleur découpés, code `transmission.statut-invalide`, glossaire.
- Non exécutés : suite E2E complète, mutations PIT et Stryker (fin de semaine).

**Améliorations (b), réalisées le 2026-12-14** (branche `fonction/st76b-ameliorations`) : les trois améliorations notées à la revue.
- File limitée aux déclarations SI-SPIN sans `transmission.administrer` (CA-7, API5) ; filtre `destination` ; OpenAPI régénéré.
- UI-99 en deux sections, « À saisir » et « Refusées par SI-SPIN (en exception) », avec le motif du refus (CA-8) ; maquette
  `svg/UI-99_d_declarations_en_exception.svg` ; libellés fr-CA et en-CA.
- Retour à la dernière page qui existe encore après la saisie du dernier élément d'une page (CA-9, règle `pageExistante`).
- Tests réels : serveur `./mvnw verify` complet vert — 5 217 tests, 0 échec ; JaCoCo 99,96 % lignes, 97,89 % branches ; classes
  touchées à 100 % ; ciblés : `ListerTransmissionsTest` (8), `TransmissionControllerTest` (14, dont 4 nouveaux), `TransmissionContrat`
  (+1, doublure et JPA), soit 69 tests du module. Client `npm run verifier` vert — 211 fichiers, 1 483 tests ; couverture 99,93 %
  instructions, 98,72 % branches, 100 % lignes ; `PageDeclarationsASaisir.test.tsx` (10, dont 3 nouveaux), `pagination.test.ts` (+1).
  E2E `st76-spin-manuel` 8/8 aux 4 largeurs ; `ecrans.spec.ts` aux 4 largeurs : 583 réussis, 3 ignorés (par conception), 6 en échec
  à 390 px au démarrage (navigateur fermé, « session closed », écrans autres que UI-99), réussis à la reprise (21/21).
- Non exécutés : suite E2E complète, mutations PIT et Stryker (fin de semaine). L'E2E n'amène pas de déclaration en exception
  (il faudrait le simulateur SI-SPIN en refus) : l'état est couvert par les tests du client.
