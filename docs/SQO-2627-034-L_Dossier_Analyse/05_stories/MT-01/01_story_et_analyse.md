# MT-01 — Provisionner et gérer un tenant (console plateforme)

| Épopée | Modules | Exigences |
|---|---|---|
| Fondation multi-tenant | `locataire` (nouveau), `commun` (jeton, contrôle du tenant actif) | MT-CA-1, MT-CA-4, ENF-021, ADR 0004, [source unique §7](../../03_architecture/07_architecture_multitenant_parametrage.md) |

## Récit
En tant qu'opérateur de la plateforme (éditeur), je veux inscrire un tenant, désigner son administrateur initial, le suspendre
et le réactiver, afin qu'une organisation utilise la plateforme sans intervention en base — et qu'un tenant suspendu ne puisse
plus rien faire, ses données restant intactes.

## Analyse
- Sources : la [source unique](../../03_architecture/07_architecture_multitenant_parametrage.md) §7 (provisionner, activer /
  suspendre) ; MT-CA-4 (aucune requête sans tenant valide) ; le MCD `LOCATAIRE` (code unique plateforme, statut, langues, fuseau).
- **Constat de validation (11 novembre 2026)** : l'ordre retenu plaçait MT-07 (utilisateurs, rôles) avant MT-01, dont il
  dépend : sans MT-01, aucun administrateur initial n'existe en production. **MT-01 est traitée avant MT-07.**
- Existant : le tenant vient du jeton et n'est vérifié que sur sa forme (UUID) ; un tenant inconnu est accepté.
- Hors périmètre : export et destruction (MT-09) ; un fournisseur d'identité par tenant (MT-02) ; gabarit d'amorçage des
  catalogues (MT-01 bis) ; identité visuelle ; journal des opérations plateforme (MT-09, audit) ; **écran de la console
  plateforme** (MT-01 bis : public restreint d'opérateurs de l'éditeur, API livrée ici, testée de bout en bout par l'API).

## Règles métier vérifiables
1. Un tenant a un code unique sur la plateforme (`[a-z0-9][a-z0-9-]{1,39}`), un nom (2 à 150), des langues actives
   (`fr-CA` obligatoire — langue de référence ; `en-CA` facultative), un fuseau horaire IANA valide et un administrateur
   initial (sujet du fournisseur d'identité, 1 à 200 caractères imprimables), que MT-07 dotera du rôle d'administration.
2. Un tenant naît **actif** ; il se **suspend** avec un motif (10 à 500 caractères) et se **réactive** ; suspendre un tenant
   suspendu ou réactiver un tenant actif est refusé (422).
3. **Toute** requête d'un tenant **inconnu ou suspendu** est refusée (401) avant d'atteindre un module ; ses données restent
   intactes ; la réactivation prend effet à la requête suivante.
4. Les routes `/api/v1/plateforme/**` exigent un **jeton de portée plateforme** (`portee: plateforme`, sans tenant) et une
   permission `plateforme.locataires.lire` / `.administrer`. Un jeton de plateforme ne porte **que** des permissions
   `plateforme.*` (aucun accès clinique) ; un jeton de tenant ne peut **jamais** porter une permission `plateforme.*`.
5. Le registre est soumis à la RLS forcée : un tenant ne voit que sa propre ligne ; seule la **portée plateforme**, posée par le
   module `locataire` uniquement (règle ArchUnit), voit tout le registre.
6. La liste des tenants est paginée côté serveur (taille ≤ 100).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un opérateur plateforme, **lorsqu'il** inscrit le tenant « cisss-outaouais » (fr-CA, en-CA, America/Toronto), **alors** il apparaît actif dans la liste et ses utilisateurs peuvent appeler l'API. |
| CA-2 | **Étant donné** le code « cisss-outaouais » déjà inscrit, **lorsqu'il** le réutilise, **alors** la réponse est 409 `locataire.code-deja-utilise`. |
| CA-3 | **Étant donné** un tenant actif, **lorsqu'il** le suspend avec un motif, **alors** la requête suivante d'un utilisateur de ce tenant est refusée (401) et, après réactivation, de nouveau acceptée. |
| CA-4 | **Étant donné** un jeton dont le tenant n'est pas inscrit, **lorsqu'il** appelle une route, **alors** la réponse est 401. |
| CA-5 | **Étant donné** un jeton de tenant portant `plateforme.locataires.administrer`, **lorsqu'il** appelle la console plateforme, **alors** la réponse est 403 ; **et** un jeton de plateforme portant `patient.lire` n'accède à aucune route clinique (403). |
| CA-6 | **Étant donné** des langues sans `fr-CA`, un fuseau inconnu, un code ou un nom invalides, **lorsqu'il** inscrit le tenant, **alors** chaque champ fautif est rapporté (400). |
| CA-7 | **Étant donné** un tenant suspendu, **lorsqu'il** le suspend de nouveau, **alors** la réponse est 422 `locataire.deja-suspendu`. |

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 objet | Applicable | Registre sous RLS forcée ; portée plateforme réservée au module `locataire` (ArchUnit) | Inspection, `ArchitectureTest`, CA-4 |
| API2 authentification | Applicable | Tenant inconnu ou suspendu refusé à la validation du jeton (échec fermé) | CA-3, CA-4 |
| API5 fonction | Applicable | Portée de jeton + permissions séparées tenant / plateforme ; refus par défaut | CA-5 |
| API3, API4 | Applicable | DTO explicites ; liste paginée ; longueurs bornées | CA-6, contrôleur |
| Injection | Applicable | SQL paramétré | Intégration |

## Plan de tests
| Critère | Unitaire | Intégration | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-2, CA-6, CA-7 | `LocataireDomaineTest`, `CommandesLocataireTest` | `LocataireControllerTest` | `mt01-locataires.spec.ts` (`donnees/mt01-locataires.json`, par l'API) | `plans/mt01.jmx` (fin de semaine) |
| CA-3, CA-4 | `ValidateurLocataireActifTest` | `LocataireControllerTest` (suspension → 401 → réactivation) | idem | coût du contrôle par requête : tous les plans |
| CA-5 | `ConvertisseurJetonTest` | `SecuriteTest`, `LocataireControllerTest` | — | — |
| Contrat | contrat `LocataireRepositoryContrat` (doublure **et** PostgreSQL) | idem | — | — |

## Portée tenant
Console de l'éditeur, hors tenant ; le registre reste sous RLS forcée et un jeton de tenant n'y voit que sa ligne.
