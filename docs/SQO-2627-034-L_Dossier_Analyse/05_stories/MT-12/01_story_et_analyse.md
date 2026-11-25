# MT-12 — Choix de l'organisation, OIDC par tenant (Entra ID) et compte dans l'application

| Épopée | Modules | Exigences |
|---|---|---|
| Multi-tenant et identité | `locataire`, `identite`, `commun` (jetons), client (`identite`, `locataire`) | EFT-002, EFT-006, EFT-008 ; demande du 24 novembre 2026 |

## Constat (code lu le 25 novembre 2026)
- `ConfigurationJetonOidc` (hors profils local et test) accepte **un seul émetteur**, configuré par variable d'environnement.
- Aucun validateur ne contrôle l'audience (`aud`) : écart E-05 du rapport de tests de pénétration ; clés injoignables → 500 (E-03).
- Le tenant vient de la revendication `locataire` du jeton ; Entra ID ne l'émet pas sans configuration particulière.
- Le sujet est lu dans une revendication configurable (`sub` par défaut) ; les rôles sont résolus côté serveur (MT-07).
- La page Connexion ne propose ni organisation, ni fournisseur par organisation ; Keycloak (royaume `pci-demo`) existe en local.
- Le guide `docs/connexion-demonstration.md` dit qu'OIDC n'est pas branché : imprécis depuis ST-14 (ADR 0026).

## Découpage
| Story | Contenu |
|---|---|
| **MT-12 a** | Fournisseur d'identité **par tenant**, administré dans la console de l'éditeur ; validation du jeton (émetteur, audience, expiration, clés) ; compte exigé dans l'application |
| **MT-12 b** | Choix de l'organisation avant la connexion (liste déroulante) puis redirection vers la connexion du tenant |

## Règles vérifiables
1. Un fournisseur appartient à un tenant : émetteur (unique sur la plateforme), identifiant client, audience, adresse des clés,
   revendication du sujet, actif ou non. **Aucun secret** : client public, code d'autorisation avec PKCE.
2. Le **tenant est déduit de l'émetteur** du jeton vérifié, jamais d'un choix à l'écran ni d'un en-tête ; si une revendication
   `locataire` est présente et diffère, le jeton est refusé (401).
3. Émetteur inconnu ou inactif, audience différente, expiration absente ou passée, tenant suspendu : 401, sans détail.
4. Clés du fournisseur injoignables : refus contrôlé, jamais 500 ; les adresses sont en HTTPS et hors réseaux internes (SSRF).
5. Un jeton valide **ne suffit pas** : le sujet doit être un utilisateur **inscrit et actif** du tenant (pas de création
   automatique) ; sans rôle, il n'a aucun droit. Les groupes du fournisseur ne donnent aucun droit.
6. Sujet recommandé pour Entra ID : `oid` (immuable) avec un émetteur propre au répertoire ; jamais l'adresse courriel ni
   `preferred_username`, modifiables.
7. Choix de l'organisation : seules celles dont l'éditeur a activé « visible au choix » sont listées (**inactif par défaut**) ; les
   autres ont un lien direct par code. Un code inconnu et un code suspendu donnent la même réponse. Lecture publique limitée au
   code et au nom d'affichage, à débit limité.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | Deux tenants, deux fournisseurs : le jeton de l'un ne donne jamais accès à l'autre. |
| CA-2 | Audience, émetteur, expiration ou signature invalides : 401 (E-05, E-06 corrigés). |
| CA-3 | Clés injoignables : refus, pas de 500 (E-03 corrigé). |
| CA-4 | Compte absent ou suspendu dans l'application : accès refusé malgré un jeton valide ; message clair à l'écran. |
| CA-5 | L'utilisateur choisit son organisation au clavier, puis arrive à la connexion de son fournisseur ; axe-core à 0, 4 largeurs. |
| CA-6 | Une organisation non visible n'apparaît pas ; son lien direct fonctionne. |
| CA-7 | Le relais `/oidc/` n'expose ni console d'administration ni royaume `master` (E-14 corrigé). |

## Essais avec Keycloak
Deux royaumes jouent deux répertoires Entra ID (émetteurs distincts, revendication `oid`, audience propre). Essais : connexion
complète, compte absent, compte suspendu, jeton d'un autre royaume, mauvaise audience, jeton expiré, clés arrêtées.

**Ce que Keycloak ne prouve pas** : consentement d'administrateur, accès conditionnel, dépassement de groupes, particularités des
jetons v1 et v2 d'Entra ID. Une recette dans un répertoire Entra de test reste nécessaire ; elle est notée **non exécutée**.

## Hypothèses à confirmer
| ID | Hypothèse |
|---|---|
| H-1 | Comptes créés par l'administrateur du tenant ; provisionnement SCIM hors portée. |
| H-2 | Un fournisseur par tenant. |
| H-3 | Le nom d'une organisation cliente n'est pas public par défaut (règle 7). |
