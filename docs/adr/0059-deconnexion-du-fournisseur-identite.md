# ADR 0059 — Déconnexion du fournisseur d'identité à la fermeture de la session de l'application

- **Statut :** Accepté · **Date :** 2026-12-08 · **Contexte :** demande du 8 décembre 2026 (palier OVH, [ADR 0058](0058-palier-de-demonstration-ovh.md))

## Contexte
« Se déconnecter » fermait la seule session de l'onglet ([ADR 0026](0026-authentification-par-annuaire-ldap.md)) : jeton d'accès et
jeton de renouvellement oubliés. La session SSO du fournisseur (Keycloak, Entra ID…) restait ouverte. Un clic sur « Se connecter »
la rouvrait donc **sans mot de passe** : c'est inacceptable sur un poste partagé d'unité de soins, et trompeur en démonstration.

## Options
1. **Ne rien faire et compter sur l'expiration SSO du fournisseur.** Le délai reste de 30 min ou plus, ce qui ne règle pas le cas
   du poste partagé.
2. **Déconnexion initiée par le client (OIDC RP-Initiated Logout 1.0) en GET**, avec `id_token_hint` dans l'URL. C'est simple,
   mais le jeton d'identité aboutit dans l'historique du navigateur et dans les journaux d'accès des relais. Sans `id_token_hint`,
   Keycloak demande une confirmation de plus.
3. **La même déconnexion par un formulaire POST** vers l'`end_session_endpoint` annoncé par le fournisseur, avec `client_id`,
   `id_token_hint` et `post_logout_redirect_uri`. Ce mode est prévu par la spécification. Aucun jeton n'apparaît dans une URL.

## Décision
Option 3. Elle s'applique à **toute** fermeture de la session de l'application : déconnexion volontaire, expiration par
inactivité (B.8.3) ou refus de l'API.
- Le fonctionnement côté client :
  - l'adaptateur `FournisseurIdentiteHttp` mémorise l'`id_token` dans l'onglet, au même titre que le jeton de renouvellement ;
  - `deconnecter(retour)` oublie tout, puis soumet le formulaire au fournisseur de la connexion en cours ;
  - le fournisseur renvoie vers la page de connexion, avec la page demandée et le motif.
- Sans `id_token` (session de démonstration, ADR 0018) ou sans `end_session_endpoint` annoncé, la déconnexion reste locale.
- La CSP élargit `form-action` aux mêmes origines que `connect-src` : la sienne, plus celles des fournisseurs des organisations
  (`PCI_CSP_CONNEXION`).
- Les royaumes Keycloak versionnés déclarent déjà `post.logout.redirect.uris: "+"`, c'est-à-dire les mêmes adresses que la
  redirection de connexion. Rien n'est à changer sur les royaumes importés.

## Conséquences
- Après « Se déconnecter », une nouvelle connexion redemande le mot de passe au fournisseur.
- Une expiration par inactivité ferme aussi la session SSO. La personne revient sur la page de connexion avec le motif
  « expirée ».
- Une organisation dont le fournisseur n'autorise pas l'adresse de retour (Entra ID : *Front-channel logout URL* / URI de
  redirection) voit la page de déconnexion du fournisseur au lieu de revenir à l'application. Ce réglage est à faire lors de son
  inscription (MT-12 a).
- `form-action` n'est plus limitée à `'self'` quand des fournisseurs d'organisation sont déclarés. Elle reste bornée à ces origines
  explicites.
