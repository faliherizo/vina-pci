# MT-01 bis — Écran de la console plateforme

| Épopée | Modules | Exigences |
|---|---|---|
| Multi-tenant (provisionnement) | client : `locataire` (nouveau), `commun` (session), `app` (menus) ; API livrée par MT-01 et MT-09 b | MT-01, MT-09 b (ENF-029), ADR 0011 |

## Récit
En tant qu'opératrice de la plateforme, je veux inscrire, suspendre, réactiver et, au terme d'un contrat, faire détruire un tenant
depuis une console, afin de ne plus passer par l'API à la main.

## Règles vérifiables
1. **Portée** : un jeton de portée plateforme (ADR 0011) ne voit que la console ; ses permissions `plateforme.*` sont celles du jeton
   (le serveur les honore pour cette seule portée). Un utilisateur de tenant ne voit jamais la console (lien absent, API refusée).
2. **Registre** paginé côté serveur : code, nom, statut, motif de suspension.
3. **Inscription** en modale : code, nom, langues (fr-CA obligatoire), fuseau, administrateur initial ; erreurs par champ.
4. **Suspension** en modale avec motif (10 à 500 caractères) ; **réactivation** confirmée en modale.
5. **Destruction** (MT-09 b) : demande en modale (motif, code retapé), approbation confirmée en modale par une autre personne,
   attestation affichée (décompte par table, empreinte, expiration des sauvegardes). Un tenant détruit n'offre plus de réactivation.
6. **Session de développement** : un jeton peut être substitué au démarrage par `sessionStorage` (`pci.jeton-developpement`), pour les
   essais de la console ; en production, la connexion OIDC remplace cette session (MT-02).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un jeton de plateforme, **alors** le menu ne propose que la console et l'accueil y mène. |
| CA-2 | **Étant donné** une inscription valide en modale, **alors** le tenant apparaît au registre, actif. |
| CA-3 | **Étant donné** un tenant suspendu puis réactivé, **alors** son statut suit, motif compris. |
| CA-4 | **Étant donné** une demande de destruction puis l'approbation par une autre personne, **alors** l'attestation s'affiche et la réactivation n'est plus offerte. |
| CA-5 | **Étant donné** un jeton de tenant, **alors** la console n'apparaît pas au menu. |

## Plan de tests
| Critère | Unitaire (Vitest) | E2E (JSON) |
|---|---|---|
| CA-1, CA-5 | `routes.test.tsx`, `AuthentificationDeveloppement.test.ts` | `mt01bis-console.spec.ts` (`donnees/mt01bis-console.json`) |
| CA-2, CA-3, CA-4 | `PageLocataires.test.tsx`, `PageLocataire.test.tsx`, `PlateformeGatewayHttp.test.ts` | `mt01bis-console.spec.ts` |

Écrans : `/plateforme/locataires`, `/plateforme/locataires/:id` (UI-50).

## Bilan (12 novembre 2026)
- Client : session à portée (`FournisseurJeton.portee`, permissions `plateforme.*` du jeton), session du tenant non demandée pour un
  opérateur, menu restreint à la console, accueil redirigé ; module `locataire` (registre, fiche, modales de suspension, réactivation,
  demande et approbation de destruction, attestation) ; UI-50.
- Défaut trouvé par l'E2E : le client HTTP lisait en JSON toute réponse autre que 204 ; la création 201 sans corps (demande de
  destruction) échouait. Corrigé dans `ClientHttpFetch` (corps vide = aucun résultat) et testé ; les doublures en mémoire ne pouvaient
  pas le révéler.
- Portes : frontend `verifier` vert (582 tests, 100 % des lignes) ; aucun code serveur modifié ; E2E `mt01bis-console` (deux
  opérateurs, quatre modales, axe-core), `ecrans`, `mt09-export` : 116 réussis aux 4 largeurs.
