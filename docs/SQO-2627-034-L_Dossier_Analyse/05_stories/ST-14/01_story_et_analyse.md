# ST-14 — Authentification par l'annuaire (LDAP / Active Directory), fin de session par inactivité, verrouillage

| Épopée | Modules | Exigences |
|---|---|---|
| Sécurité | `commun`, client, pile (Keycloak, annuaire) | B.8.5, B.8.3, B.8.6, B.10.19 (reporté), critère 6 (10 %), Q-65 |

## Récit
En tant qu'utilisatrice de l'établissement, je veux ouvrir une session avec mon identifiant et mon mot de passe de l'annuaire
Active Directory de l'organisation, afin de ne pas gérer un compte de plus ; en tant qu'administrateur du tenant, je veux régler la fin
de session par inactivité et le verrouillage après des essais infructueux.

## Validation au regard du besoin
- **B.8.5** et critère 6 : identifiant et mot de passe uniques **par LDAP et Active Directory** (valorisé à l'évaluation).
- **B.8.3** : fin de session automatique après une inactivité **paramétrable par l'organisme**.
- **B.8.6** : prévention des essais répétitifs après un nombre **paramétrable** d'échecs.
- **B.10.19** (CAPTCHA des « services externes ») et MFA : portée inconnue → Q-65 ; fonctions de Keycloak, non activées. CAPTCHA traité ensuite par [ST-55](../ST-55/01_story_et_analyse.md) (défi anti-robot maison, ADR 0055).
- Arbitrage du 19 novembre 2026 ([ADR 0026](../../../adr/0026-authentification-par-annuaire-ldap.md)) : **Keycloak fédéré à l'AD en
  LDAP**, l'API reste un serveur de ressources OIDC ; aucune règle de sécurité exécutable n'est assouplie.

## Règles vérifiables
1. Un royaume Keycloak par tenant ; sa fédération LDAP (lecture seule) pointe sur l'annuaire de l'organisme ; le mot de passe n'atteint
   jamais l'API.
2. Le jeton d'accès porte `locataire` (UUID du tenant) ; le sujet de la plateforme est lu dans la revendication configurée
   (`preferred_username` pour Keycloak) ; l'utilisatrice doit être **inscrite et active** dans le tenant (MT-07), sinon aucune permission.
3. Inactivité (B.8.3) : délai d'inactivité de la session du royaume ; le client ne renouvelle le jeton qu'après une activité ; sans
   activité, la session s'éteint et toute page renvoie vers `/connexion`.
4. Verrouillage (B.8.6) : détection des attaques par force brute du royaume (échecs avant verrouillage, durée), réglée par l'organisme.
5. Aucun jeton dans une URL ni un journal ; le code d'autorisation est échangé avec PKCE (S256) et l'état est vérifié.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un annuaire LDAP fédéré et une utilisatrice inscrite, **lorsqu'**elle se connecte avec son mot de passe de l'annuaire, **alors** elle atteint le tableau de bord de son tenant. |
| CA-2 | **Étant donné** un mauvais mot de passe, **alors** aucune session n'est ouverte (Keycloak refuse). |
| CA-3 | **Étant donné** un jeton du royaume, **alors** l'API identifie l'utilisatrice par `preferred_username` et résout ses permissions. |
| CA-4 | **Étant donné** une session inactive au-delà du délai, **alors** le client la ferme et renvoie vers `/connexion`. |
| CA-T | Un jeton d'un royaume ne vaut que pour le tenant qu'il porte ; un tenant inconnu ou suspendu est refusé (401). |

## Conception
- `commun` : revendication du sujet configurable, normalisée au décodage (`DecodeurSujet`) ; décodeur `local` composite (jetons de
  démonstration ou jetons du royaume, aiguillés par l'émetteur).
- Client : connexion OIDC (authorization code + PKCE) à côté des profils de démonstration ; renouvellement sur activité ; configuration
  d'exécution (autorité, client) insérée au démarrage du conteneur `web`.
- Pile : `identite-oidc` (Keycloak `start-dev`, royaume `pci-demo` importé : client public `pci-web`, mapper `locataire`, délai
  d'inactivité, force brute) et `annuaire` (OpenLDAP fictif, utilisatrices de démonstration).

## Tests
Unitaires (décodeur et sujet configurable, PKCE et renouvellement côté client), intégration API avec des jetons signés RS256 par une clé
de test (JWK), E2E `st14-authentification` contre Keycloak et l'annuaire de la pile.

## Bilan ST-14 (19 novembre 2026)
- Pile de démonstration : `annuaire` (OpenLDAP 1.5.0, annuaire fictif : `developpeur-local`, `approbateur-surveillance`, `e2e-refus`)
  et `identite-oidc` (Keycloak 26.2.5, royaume `pci-demo` importé : client public `pci-web` en PKCE S256, revendication `locataire`,
  fédération LDAP en lecture seule avec ses quatre *mappers*, inactivité 30 min, force brute : 5 échecs → 15 min). Keycloak est servi
  sous `/oidc` par le client web (nginx, Vite) : même origine, émetteur fonction de l'origine du navigateur.
- `commun` : `DecodeurSujet` (sujet lu dans `preferred_username` pour Keycloak), `DecodeurParEmetteur` et `ValidateurEmetteurs` (profil
  `local` : jetons de démonstration ou du royaume, aiguillés par l'émetteur) ; `ConfigurationJetonOidc` lit le sujet configuré
  (`pci.securite.jeton.revendication-sujet`, `sub` par défaut). Aucune règle exécutable de sécurité assouplie.
- Client : section « Compte de l'organisation » de `/connexion`, page de retour `/connexion/organisation` (échange du code, état PKCE
  vérifié), `RenouvellementSession` (renouvellement sur activité, fermeture au-delà du délai d'inactivité du royaume), SHA-256 propre
  (`crypto.subtle` est absent hors contexte sécurisé, ex. `http://web:8080` du conteneur E2E).

| Porte | Résultat |
|---|---|
| Backend `verify` | 2 547 tests, 0 échec ; portes JaCoCo atteintes ; OpenAPI régénéré |
| Frontend `verifier` | 762 tests ; 100 % lignes, 98,81 % branches ; seuils par fichier atteints (SHA-256 propre compris) |
| E2E `st14-authentification` (quatre largeurs, Keycloak et annuaire réels) | 8/8 (CA-1, CA-2, CA-3) |
| E2E `st13bis-sexe`, `ecrans` (1280 px) | 35/35 |
| CA-4 (inactivité) | tests unitaires et de composant (minuterie simulée) ; non rejoué en E2E (30 min) |
| Suite E2E complète, PIT, Stryker, JMeter | **Non exécutés** (cadence : nuit ou fin de semaine) |

Limites : la page de connexion est celle de Keycloak (thème par défaut ; accessibilité SGQRI à vérifier dans un thème du royaume) ;
déconnexion locale à l'onglet (la session SSO du royaume expire par inactivité) ; CAPTCHA et MFA en attente de Q-65 ; le démarrage de
Keycloak `start-dev` est lent sur un poste chargé (jusqu'à 5 min).
