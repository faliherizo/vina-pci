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
| CA-1 | Le pilote (`transmission.designer`) choisit le mode **manuel** pour SI-SPIN dans la désignation ; le choix est journalisé (MT-05). | `DesignationTest`, `DesignationTransmissionControllerTest` |
| CA-2 | En mode manuel, la distribution ne tente aucun envoi vers SI-SPIN : la déclaration passe à l'état `A_SAISIR`. Le renvoi au système d'admission (ST-28) n'est pas touché. | `TransmissionTest`, `DistribuerTransmissionsGestionnaireTest` |
| CA-3 | La file des transmissions filtre les déclarations `A_SAISIR` et montre, pour chacune, les données à reporter dans SI-SPIN. | `TransmissionsControllerTest`, `PageTransmissions.test.tsx` |
| CA-4 | La conseillère (`transmission.saisir`) marque une déclaration « saisie manuellement » : état `SAISIE_MANUELLE`, auteur et moment conservés ; une déclaration déjà transmise ou saisie ne peut pas l'être. | `TransmissionTest`, `TransmissionsControllerTest` |
| CA-5 | Revenir au mode automatique remet les déclarations `A_SAISIR` en attente d'envoi ; celles qui sont `SAISIE_MANUELLE` ne sont jamais envoyées. | `DistribuerTransmissionsGestionnaireTest` |
| CA-6 | Modale native de confirmation, axe-core à 0, 4 largeurs sans superposition. | E2E `st76-spin-manuel` |

## Conception
- `Designation` reçoit `declarationsManuelles` (booléen, faux par défaut) ; colonne ajoutée par un nouveau changeset.
- `StatutTransmission` reçoit `A_SAISIR` et `SAISIE_MANUELLE` ; `Transmission.aSaisir(le)` et `Transmission.saisieManuellement(par, le)`
  portent les règles (pas de modèle anémique) ; exception métier `TransmissionDejaTraitee` (409).
- Nouvelle permission `transmission.saisir`, déclarée dans `ReglesAccesTransmission` ; route `POST /api/v1/transmissions/{id}/saisie`.

## Statut
À réaliser.
