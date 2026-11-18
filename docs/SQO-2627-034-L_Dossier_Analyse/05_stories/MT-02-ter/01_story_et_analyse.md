# MT-02 ter — Connexion de démonstration et garde de session

## Récit
En tant qu'utilisatrice de la démonstration, je veux me connecter en choisissant un utilisateur de démonstration et être renvoyée à la
connexion quand ma session est absente ou expirée, afin de ne jamais voir une page de l'application sans session valide
(« Votre session a expiré » affiché dans une page vide).

## Constat (13 novembre 2026)
`/surveillance/cas` sur la pile conteneurisée (5182) : « L'opération n'a pas abouti — Votre session a expiré ». Le jeton inséré au
démarrage du conteneur `web` est valide 8 h ; il était expiré depuis environ 6 h (API : 401 `commun.securite.non-authentifie`). Le
client affichait quand même les pages, sans moyen de se reconnecter.

## Règles vérifiables
1. Profils de démonstration déclarés en configuration (profil `local`) : code, libellés fr-CA / en-CA, sujet, tenant **ou** portée
   plateforme avec ses permissions `plateforme.*`. Aucun profil dans le code.
2. `GET /api/v1/developpement/profils` rend les profils (sans secret) ; `POST /api/v1/developpement/sessions {profil}` rend un jeton
   frais et son expiration ; profil inconnu → 404. Ces routes n'existent qu'en profils `local` et `test` (ADR 0018).
3. Toute page de l'application exige une session valide ; sinon redirection vers `/connexion?retour=<page demandée>`.
4. Une réponse 401 de l'API ferme la session et renvoie vers `/connexion` avec le motif « session expirée ».
5. « Se déconnecter » dans le bandeau ferme la session ; un rechargement ne la rouvre pas.
6. Après connexion, retour à la page demandée (chemin interne seulement), sinon à l'accueil de la portée.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** une session expirée, **lorsque** j'ouvre `/surveillance/cas`, **alors** je suis sur `/connexion` avec le motif d'expiration, sans la page demandée. |
| CA-2 | **Étant donné** la page de connexion, **lorsque** je choisis « Administratrice de démonstration », **alors** je reviens sur la page demandée, données chargées. |
| CA-3 | **Étant donné** une session ouverte, **lorsque** je me déconnecte puis recharge, **alors** je reste sur `/connexion`. |
| CA-4 | **Étant donné** un profil inconnu, **alors** l'API répond 404 ; hors profils `local`/`test`, les routes sont refusées. |
| CA-5 | **Étant donné** une réponse 401 pendant la navigation, **alors** la session est fermée et je suis renvoyée à la connexion. |

Écran : `/connexion` (UI-53). Guide : [docs/connexion-demonstration.md](../../../connexion-demonstration.md).

## Bilan (13 novembre 2026)
- API (module `identite`, profils `local`/`test` seulement, règle ArchUnit `connexionDeDemonstrationEnDeveloppementSeulement`) :
  `GET /api/v1/developpement/profils`, `POST /api/v1/developpement/sessions` ; profils en configuration (`application-local.yml`) :
  administratrice et approbateur de l'organisation de démonstration, administratrice de l'organisation voisine, opérateur et
  approbatrice de la plateforme.
- Client : `AuthentificationNavigateur` (session de l'onglet, expiration lue, fermeture observable), `GardeSession` sur toutes les
  pages, `ClientHttpFetch` n'envoie plus de jeton expiré et ferme la session sur 401, page `/connexion` (UI-53), « Se déconnecter ».
  Retour après connexion limité aux chemins internes (pas de redirection ouverte).
- Conteneur `web` : plus aucun jeton inséré au démarrage (cause du défaut : jeton de 8 h figé au démarrage) ; ADR 0010 révisé.
- E2E : fixture `e2e/src/session.ts` (session de l'administratrice par onglet) ; spécification `mt02ter-connexion`.
- Guide : [docs/connexion-demonstration.md](../../../connexion-demonstration.md).
- Portes : backend `verify` vert (2 188 tests) ; frontend `verifier` vert (634 tests, 100 % des lignes) ; E2E `mt02ter-connexion`,
  `ecrans`, `mt01bis-console`, `st07a-transmissions` verts aux 4 largeurs (140/140, base neuve).
- Non exécutés (cadence) : suite E2E complète (toutes les spécifications passent désormais par la fixture), PIT/Stryker.
