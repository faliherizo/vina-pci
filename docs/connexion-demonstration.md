# Se connecter à l'application en local

La connexion par le fournisseur d'identité de chaque organisation (OIDC, MT-02) n'est pas encore branchée. En local, on se connecte
par la page **Connexion**, en choisissant un **utilisateur de démonstration**
([ADR 0018](adr/0018-connexion-de-demonstration-en-profil-local.md)). Toutes les données sont fictives.

## Démarrer et ouvrir l'application

| Mode | Commande | Adresse |
|---|---|---|
| Pile conteneurisée (recommandé) | `docker compose up -d --build` | <http://localhost:5182> |
| Développement (Vite + API locale) | `docker compose up -d postgres`, puis `cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=local`, puis `cd frontend && npm run dev` | <http://localhost:5181> |

Toute page ouverte sans session mène à `/connexion`. Après le choix d'un profil, l'application revient à la page demandée.

## Utilisateurs de démonstration

| Bouton sur la page Connexion | Sujet | Organisation | Ce qu'il peut faire |
|---|---|---|---|
| Administratrice — Organisation de démonstration (tous les droits) | `developpeur-local` | Organisation de démonstration (`0f3c2b1a-…-00000000d3a0`) | Tous les écrans du tenant : patients, surveillance, alertes, éclosions, administration, configuration |
| Approbateur des définitions de surveillance — Organisation de démonstration | `approbateur-surveillance` | Organisation de démonstration | Lire la surveillance et **publier** une définition rédigée par quelqu'un d'autre (règle des quatre yeux, ST-03) |
| Administratrice — Organisation voisine (vérifier l'isolation) | `developpeur-local` | Organisation voisine (`0f3c2b1a-…-00000000e2e9`) | Les mêmes droits, dans un autre tenant : rien de l'organisation de démonstration n'y est visible |
| Opérateur de la plateforme — console des tenants | `operateur-plateforme` | aucune (portée plateforme) | Console des tenants : inscrire, suspendre, demander une destruction, activer les modules ; offres et abonnements (MT-10 b) ; taxes, tarifs et préfactures (MT-10 c) ; lire les métriques par tenant |
| Approbatrice de la plateforme — seconde validation d'une destruction | `approbatrice-plateforme` | aucune (portée plateforme) | Approuver une destruction demandée par l'opérateur (double validation, MT-09 b) |

Les droits d'un utilisateur de tenant viennent de **ses rôles dans l'organisation** (écran *Administration › Utilisateurs et rôles*),
pas du jeton : pour essayer un profil restreint, créez un rôle et attribuez-le dans cet écran.

## Session

- **Durée : 8 h.** À l'expiration, ou si l'API refuse la session (par exemple après la réinitialisation de la base), l'application
  revient à la Connexion avec le message « Votre session a expiré » : choisissez à nouveau un profil.
- **Se déconnecter** (bouton du bandeau) ferme la session ; un rechargement ne la rouvre pas.
- La session est propre à l'**onglet** : deux onglets peuvent être connectés avec deux utilisateurs différents (pratique pour la
  double validation).

## Ajouter ou modifier un profil

Les profils sont des données de configuration du profil `local`, dans
[`backend/src/main/resources/application-local.yml`](../backend/src/main/resources/application-local.yml), sous
`pci.developpement.connexion.profils` : code, libellés `fr-CA` / `en-CA`, sujet, et soit `locataire` (tenant), soit
`permissions-plateforme` (console). Un nouveau sujet de tenant doit exister dans l'organisation (données `identite/demo.sql` ou
écran *Utilisateurs et rôles*). Redémarrez l'API pour appliquer le changement.

## Jetons en ligne de commande (API, outils)

```bash
cd backend
outils/jeton-dev.sh                                    # administratrice de l'organisation de démonstration
SUJET=approbateur-surveillance outils/jeton-dev.sh     # autre utilisateur du tenant
outils/jeton-dev.sh --plateforme                       # opérateur de la plateforme (tenants, offres, facturation)
curl -H "Authorization: Bearer $(outils/jeton-dev.sh)" http://localhost:8093/api/v1/surveillance/cas
```

En mode Vite, `VITE_JETON_DEVELOPPEMENT=$(../backend/outils/jeton-dev.sh) npm run dev` ouvre directement une session (utilisé par
les tests de bout en bout locaux) ; sans cette variable, on passe par la page Connexion.

## Dépannage

| Symptôme | Cause | Que faire |
|---|---|---|
| « Votre session a expiré » | Session de plus de 8 h, ou base réinitialisée | Choisir à nouveau un profil |
| La Connexion dit de passer par le fournisseur d'identité de l'organisation | L'API ne tourne pas en profil `local` (`PCI_PROFILS`) | Démarrer l'API avec le profil `local` (par défaut dans `docker compose`) |
| Un écran répond « Vous n'avez pas la permission » | Le rôle de l'utilisateur ne porte pas cette permission | Ajouter la permission au rôle dans *Utilisateurs et rôles*, ou choisir l'administratrice |
| L'API ne démarre pas après un changement de migration | Changeset Liquibase modifié après son application à la base `pci` | `docker compose stop api`, réinitialiser la base de démonstration (`docker exec pci-postgres dropdb -U pci_proprietaire pci && docker exec pci-postgres createdb -U pci_proprietaire pci`), puis `docker compose up -d api web` |

> **Jamais hors du poste.** En profil `local`, quiconque atteint l'API peut ouvrir une session de démonstration : la pile locale ne
> doit pas être exposée sur un réseau. Hors des profils `local` et `test`, ces routes n'existent pas (refus par défaut).
