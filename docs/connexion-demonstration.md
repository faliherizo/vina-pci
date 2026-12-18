# Se connecter à l'application en local

En local, on se connecte par la page **Connexion**, en choisissant un **utilisateur de démonstration**
([ADR 0018](adr/0018-connexion-de-demonstration-en-profil-local.md)). Deux autres voies existent : le royaume Keycloak fédéré à
l'annuaire de démonstration (ST-14, [ADR 0026](adr/0026-authentification-par-annuaire-ldap.md)) et, depuis MT-12 a, le fournisseur
d'identité que l'éditeur inscrit pour chaque organisation ([ADR 0036](adr/0036-fournisseur-identite-par-tenant.md)), essayé en local avec
le [bac à sable Entra ID](../docker/entra-bac-a-sable/README.md) (section ci-dessous). Toutes les données sont fictives.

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
| Conseillère PCI — Organisation de démonstration | `conseillere-demo` | Organisation de démonstration | Patients (démasquage motivé et consigné), surveillance (déclarer, valider, rédiger une définition publiée après approbation, régler les paramètres), précautions, alertes, éclosions, expositions, événements, décès ; indicateurs en lecture |
| Gestionnaire PCI — Organisation de démonstration | `gestionnaire-demo` | Organisation de démonstration | Droits de la conseillère, plus : **approuver** une définition, paramètres des alertes, précautions, éclosions et expositions, indicateurs (administration, exportation nominative), lecture des accès ; rôle **Détenteur de l'information** (ST-75, E-144) : journal d'audit et journal des consultations |
| Pilote applicatif — Organisation de démonstration | `pilote-demo` | Organisation de démonstration | Paramétrage : référentiels, organisation, utilisateurs et rôles, configuration et formulaires, avis, laboratoire, événements ; **aucune lecture de donnée de patient** (mais il peut l'accorder à un autre compte en administrant les accès) |
| Microbiologiste — Organisation de démonstration | `microbiologiste-demo` | Organisation de démonstration | **Lecture seule** : patients, séjours, résultats de laboratoire, surveillance, précautions, alertes, éclosions, expositions, indicateurs |
| Super-utilisateur — Organisation de démonstration | `superutilisateur-demo` | Organisation de démonstration | Droits de la conseillère, plus la lecture des accès (qui a quel rôle) pour épauler les collègues |
| Technicien TI / DTBI — Organisation de démonstration | `ti-demo` | Organisation de démonstration | Intégrations et transmissions, événements de sécurité, journal de configuration ; **aucune donnée de patient** |
| Administratrice — Organisation voisine (vérifier l'isolation) | `developpeur-local` | Organisation voisine (`0f3c2b1a-…-00000000e2e9`) | Les mêmes droits, dans un autre tenant : rien de l'organisation de démonstration n'y est visible |
| Opérateur de la plateforme — console des tenants | `operateur-plateforme` | aucune (portée plateforme) | Console des tenants : inscrire, suspendre, demander une destruction, activer les modules ; offres et abonnements (MT-10 b) ; taxes, tarifs et préfactures (MT-10 c) ; lire les métriques par tenant |
| Approbatrice de la plateforme — seconde validation d'une destruction | `approbatrice-plateforme` | aucune (portée plateforme) | Approuver une destruction demandée par l'opérateur (double validation, MT-09 b) |

Les droits d'un utilisateur de tenant viennent de **ses rôles dans l'organisation** (écran *Administration › Utilisateurs et rôles*),
pas du jeton. Les six profils métier (ST-67) sont des rôles **fictifs** du contexte `demo`, au moindre privilège ; les droits du
microbiologiste, du pilote et du super-utilisateur restent à confirmer avec le client. Pour un autre profil, créez un rôle et
attribuez-le dans cet écran.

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

## Connexion par le fournisseur d'une organisation (MT-12 a, bac à sable Entra ID)

1. `docker compose --profile entra up -d entra-bac-a-sable` (simulateur sur <http://localhost:8096>).
2. Console de la plateforme (profil « Opérateur de la plateforme ») → fiche du tenant → **Définir le fournisseur d'identité** :
   émetteur `http://localhost:8096/11111111-aaaa-4aaa-8aaa-000000000001/v2.0`, clés
   `http://entra-bac-a-sable:8080/11111111-aaaa-4aaa-8aaa-000000000001/discovery/v2.0/keys`, client, audience et étendue du répertoire
   (fichier `docker/entra-bac-a-sable/repertoires.json`), revendication `oid`. Le réseau interne n'est admis qu'en profil local.
3. Accès et rôles du tenant → **Identités** d'un utilisateur → rattacher son `oid`, ou émettre une invitation.
4. Ouvrir `/connexion?organisation=<code du tenant>` et choisir le compte dans le simulateur.

Une personne authentifiée sans compte rattaché voit « Aucun compte dans l'application » et n'a accès à rien ; elle peut saisir un code
d'invitation. Le simulateur ne remplace pas une recette dans un vrai répertoire Entra ID.

## Démonstration en ligne : palier OVH (ST-64, ADR 0058)

Le palier dev de la [chaîne de livraison](exploitation/chaine-de-livraison.md) sert la démonstration publique. Hors du profil `local`,
il n'y a **pas** de bouton de profil : on se connecte par Keycloak, avec l'un des douze comptes ci-dessous. Toutes les données sont
fictives (contexte Liquibase `demo`).

La page <https://pci.vinaitsolution.com/connexion> présente **deux chemins qui mènent à deux royaumes distincts** ; un compte
n'existe que dans le sien. Saisir le compte d'un royaume sur la page de l'autre donne « Nom d'utilisateur ou mot de passe invalide ».

| Compte | Chemin à suivre | Royaume Keycloak | Ce qu'il peut faire |
|---|---|---|---|
| `operateur-plateforme` | <https://pci.vinaitsolution.com/connexion> → bloc du bas « Console de l'éditeur » → « Se connecter à la console de l'éditeur » | `pci-plateforme` | Console de la plateforme : tenants, modules, offres, facturation, arrêts planifiés (toutes les permissions `plateforme.*`) |
| `approbatrice-plateforme` | idem | `pci-plateforme` | Console de la plateforme, `plateforme.locataires.*` : seconde validation d'une destruction (MT-09 b) |
| `administratrice-demo` | <https://demo.pci.vinaitsolution.com> → « Se connecter avec le compte de l'organisation » ; ou <https://pci.vinaitsolution.com/connexion> → bloc « Votre organisation » → « Organisation de démonstration » → Continuer | `pci-demo` | Tous les écrans de l'organisation de démonstration (rattachée à l'utilisateur fictif `developpeur-local`, rôle d'administration complet) |
| `conseillere-demo` | idem | `pci-demo` | Conseillère PCI — patients (démasquage motivé et consigné), surveillance (déclarer, valider, rédiger une définition publiée après approbation, régler les paramètres), précautions, alertes, éclosions, expositions, événements, décès ; indicateurs en lecture |
| `gestionnaire-demo` | idem | `pci-demo` | Gestionnaire PCI — droits de la conseillère, plus : **approuver** une définition, paramètres des alertes, précautions, éclosions et expositions, indicateurs (administration, exportation nominative), lecture des accès ; rôle **Détenteur de l'information** (ST-75, E-144) : journal d'audit et journal des consultations |
| `pilote-demo` | idem | `pci-demo` | Pilote applicatif — paramétrage : référentiels, organisation, utilisateurs et rôles, configuration et formulaires, avis, laboratoire, événements ; **aucune lecture de donnée de patient** (mais il peut l'accorder à un autre compte en administrant les accès) |
| `microbiologiste-demo` | idem | `pci-demo` | Microbiologiste — **lecture seule** : patients, séjours, résultats de laboratoire, surveillance, précautions, alertes, éclosions, expositions, indicateurs |
| `superutilisateur-demo` | idem | `pci-demo` | Super-utilisateur — droits de la conseillère, plus la lecture des accès (qui a quel rôle) pour épauler les collègues |
| `ti-demo` | idem | `pci-demo` | Technicien TI / DTBI — intégrations et transmissions, événements de sécurité, journal de configuration ; **aucune donnée de patient** |
| `evaluation-a-demo`, `evaluation-b-demo`, `evaluation-c-demo` | idem | `pci-demo` | Comité d'évaluation de l'appel d'offres SQO-2627-034-L : un compte **neuf** par évaluateur, rôle d'administration complet ; chacun enrôle son propre second facteur à la première connexion |

Le lien <https://pci.vinaitsolution.com/connexion?organisation=demo> mène au même compte d'organisation que le sous-domaine. La page
Keycloak indique son royaume dans l'adresse (`/oidc/realms/pci-plateforme/…` ou `/oidc/realms/pci-demo/…`) : c'est le moyen de
vérifier qu'on est au bon endroit.

Le bloc du bas s'intitule « Console de l'éditeur » parce que les images de la chaîne sont construites avec
`VITE_CONNEXION_PAR_DEFAUT=console` (royaume par défaut `pci-plateforme`) ; ailleurs (pile locale), il reste « Compte de
l'organisation » et mène au royaume `pci-demo`.

**Mots de passe : jamais dans ce dépôt (public).** Ils sont tirés sur le serveur : par `preparer-le-palier.sh` pour un palier neuf,
par le déploiement pour un compte ajouté depuis (ADR 0061). Pour les lire (accès SSH au serveur requis) :

```bash
ssh deploy@<serveur> "grep '^PCI_DEMO_MDP_' ~/pci-dev/.env"
# PCI_DEMO_MDP_OPERATEUR      → operateur-plateforme
# PCI_DEMO_MDP_APPROBATRICE   → approbatrice-plateforme
# PCI_DEMO_MDP_ADMINISTRATRICE → administratrice-demo
# PCI_DEMO_MDP_CONSEILLERE     → conseillere-demo
# PCI_DEMO_MDP_GESTIONNAIRE    → gestionnaire-demo
# PCI_DEMO_MDP_PILOTE          → pilote-demo
# PCI_DEMO_MDP_MICROBIOLOGISTE → microbiologiste-demo
# PCI_DEMO_MDP_SUPERUTILISATEUR → superutilisateur-demo
# PCI_DEMO_MDP_TI              → ti-demo
# PCI_DEMO_MDP_EVALUATIONA     → evaluation-a-demo (idem B, C)
```

Les transmettre par le gestionnaire de secrets de l'équipe, jamais par courriel ni messagerie en clair.

| Question | Réponse |
|---|---|
| Changer un mot de passe | Console d'administration Keycloak (royaume concerné → Utilisateurs → Identifiants). Modifier le `.env` après coup n'a **aucun** effet : les royaumes ne sont importés qu'au premier démarrage. La console d'administration n'est pas relayée publiquement : tunnel SSH vers le conteneur `pci-dev-identite-oidc-1`. |
| Ajouter un compte de démonstration | Dans le royaume concerné (console d'administration) ; pour un compte d'organisation, le rattacher ensuite à un utilisateur du tenant (*Accès et rôles › Identités*, par son `sub`) ou lui émettre une invitation. |
| Se déconnecter | Ferme aussi la session Keycloak ([ADR 0059](adr/0059-deconnexion-du-fournisseur-identite.md)) : la connexion suivante redemande le mot de passe. Une expiration par inactivité fait de même. |
| Compte bloqué après des essais | Protection contre la force brute du royaume (5 échecs → 15 min) : attendre, ou débloquer dans la console d'administration. |
| Second facteur | **Exigé** dans les deux royaumes depuis [ST-73](SQO-2627-034-L_Dossier_Analyse/05_stories/ST-73/01_story_et_analyse.md) ([ADR 0065](adr/0065-second-facteur-obligatoire-a-la-connexion.md), réponse E-143) : après le mot de passe, un code à usage unique (TOTP, 6 chiffres, 30 s). À la **première connexion**, Keycloak affiche un code QR : le lire avec une application d'authentification (FreeOTP, Google Authenticator, Microsoft Authenticator…), saisir le code affiché, puis le nom de l'appareil. Un même code ne sert qu'une fois. |
| Appareil perdu ou remplacé | Console d'administration Keycloak (royaume concerné → Utilisateurs → le compte → Identifiants) : supprimer l'identifiant « otp ». La connexion suivante redemande l'enrôlement. Pile locale : l'E2E `st14-authentification` fait de même par l'API d'administration (`PCI_E2E_OIDC`, non relayée par nginx). |
