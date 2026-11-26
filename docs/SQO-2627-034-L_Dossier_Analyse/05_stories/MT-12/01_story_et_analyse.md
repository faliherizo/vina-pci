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
| CA-8 | Une identité externe se rattache à un compte par l'administrateur ou par une invitation à usage unique ; jamais par le courriel. |
| CA-5 | L'utilisateur choisit son organisation au clavier, puis arrive à la connexion de son fournisseur ; axe-core à 0, 4 largeurs. |
| CA-6 | Une organisation non visible n'apparaît pas ; son lien direct fonctionne. |
| CA-7 | Le relais `/oidc/` n'expose ni console d'administration ni royaume `master` (E-14 corrigé). |

## Essais avec un bac à sable
Aucun répertoire Entra de test n'est disponible : le simulateur local [`docker/entra-bac-a-sable`](../../../../docker/entra-bac-a-sable/README.md)
joue deux répertoires. Essais : connexion complète, compte absent, compte désactivé, jeton de l'autre répertoire, mauvaise audience,
jeton expiré, jeton Graph, clés en panne, rotation des clés. Keycloak (ST-14) reste l'essai des organisations à annuaire LDAP.

**Ce que le simulateur ne prouve pas** est listé dans son README : une recette dans un vrai répertoire Entra reste nécessaire avant la
production ; elle est **non exécutée**.

## Hypothèses à confirmer
| ID | Hypothèse |
|---|---|
| H-1 | Comptes créés par l'administrateur du tenant ; provisionnement SCIM hors portée. |
| H-2 | Un fournisseur par tenant. |
| H-3 | Le nom d'une organisation cliente n'est pas public par défaut (règle 7). |

## Livraison MT-12 a (25 novembre 2026, branche `feature/mt12-choix-tenant-entra`)
| Élément | Livré |
|---|---|
| Console de l'éditeur | `GET|POST /api/v1/plateforme/locataires/{id}/fournisseur-identite` ; section et modale UI-74 |
| Connexion | `GET /api/v1/connexion/organisations/{code}` (public, débit limité) ; `/connexion?organisation=<code>` ; PKCE, nonce, étendue d'API |
| Compte exigé | `GET /api/v1/connexion/compte` ; écran « Aucun compte dans l'application » (CA-4) |
| Rattachement (CA-8) | `GET|POST /api/v1/acces/utilisateurs/{id}/identites`, `…/identites/{identiteId}/retrait`, `POST …/invitation` ; `POST /api/v1/connexion/invitation` ; modale UI-73 |
| Validation des jetons | `DecodeurFournisseurs` (CA-1 à CA-3) ; écarts E-02 à E-06 corrigés côté serveur |
| Client Web | CSP `connect-src` par `PCI_CSP_CONNEXION` ; relais `/oidc/` restreint (E-14) ; erreurs du relais avec CSP (E-15) |
| Essais | unitaires, contrat de port (doublure et PostgreSQL), intégration RS256 avec un fournisseur d'essai, E2E `mt12a-fournisseur-identite` contre le bac à sable |

**Non exécuté** : recette dans un vrai répertoire Entra ID ; suite E2E complète, PIT, Stryker (cadence de nuit).

## Livraison MT-12 b (25 novembre 2026, branche `feature/mt12b-choix-organisation`)
| Élément | Livré |
|---|---|
| Règle 7 | Marque « proposée dans la liste » du fournisseur (`estVisibleAuChoix`, **faux par défaut**) ; une organisation masquée reste joignable par son lien direct |
| API | `GET /api/v1/connexion/organisations` (public) : code et nom des organisations actives, à fournisseur actif et visibles, triées par nom, au plus 200 |
| Client | Page Connexion : liste déroulante « Votre organisation » (UI-75), puis lien direct `?organisation=<code>` ; console : case « Proposée dans la liste » (UI-74) |
| Débit | Relais nginx : liste et lecture par code limitées à 30 requêtes par minute et par adresse |
| Essais | adaptateur PostgreSQL (masquée exclue), contrôleur (liste sans émetteur ni client), client (CA-5, CA-6, axe-core), E2E `mt12a-fournisseur-identite` (choix dans la liste) |

Le choix à l'écran ne désigne jamais le tenant de la session : celui-ci reste déduit de l'émetteur du jeton (ADR 0036).

## Dépendance réseau (Q-20)
Le navigateur appelle directement le fournisseur d'identité de l'organisation (configuration publique, page de connexion, échange du
code). Si les postes passent par un mandataire ou une inspection TLS (Q-20), le domaine du fournisseur (Entra ID :
`login.microsoftonline.com`) doit y être autorisé sans réécriture des certificats, et son origine doit figurer dans `PCI_CSP_CONNEXION`.
