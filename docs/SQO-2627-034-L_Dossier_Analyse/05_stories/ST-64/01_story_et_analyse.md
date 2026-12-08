# ST-64 — Palier de démonstration OVH : comptes, données fictives, sous-domaine d'organisation

| Épopée | Modules | Exigences |
|---|---|---|
| Exploitation, démonstration de l'offre | `deploiement/ovh` (royaumes, amorçage, composition), `deploiement/pipeline`, client `identite`, nginx du client | MT-12 a/b (fournisseur par tenant), ADR 0004, 0018, 0036, [ADR 0058](../../../adr/0058-palier-de-demonstration-ovh.md) |

## Récit
En tant qu'éditeur, je veux que le palier OVH de `pci.vinaitsolution.com` soit utilisable dès son déploiement, avec des comptes de
démonstration pour la console de l'éditeur et pour une organisation fictive, joignable par son sous-domaine, afin de présenter
l'offre sans exposer le profil de développement ni aucune donnée réelle.

## Validation au regard du besoin
- Demandes du 8 décembre 2026 : « déploie sur OVH la solution sur pci.vinaitsolution, et *.pci.vinaitsolution pour les différents
  tenants » ; « ajoute des données, compte démo pour le déploiement sur OVH ».
- ST-63 livre la pile ; hors profil `local` personne ne peut s'y connecter (fiche ST-63, « Hors périmètre »).
- Le tenant vient toujours du jeton (ADR 0004) : le sous-domaine ne fait que choisir le fournisseur proposé.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Le royaume `pci-plateforme` émet, pour l'opérateur et l'approbatrice, un jeton d'audience `pci-console`, `portee: plateforme` et leurs seules permissions `plateforme.*`, sans revendication `locataire`. | essai réel Keycloak (import, jetons décodés) |
| CA-2 | Le royaume `pci-demo` émet pour `administratrice-demo` un jeton d'audience `pci-api` dont le `sub` est l'identifiant fixé dans le royaume ; un mauvais mot de passe est refusé. | idem |
| CA-3 | Aucun mot de passe ni domaine n'est versionné : ils sont tirés par `preparer-le-palier.sh` et substitués à l'import ; les redirections admises sont celles du domaine du palier (et `demo.` pour l'organisation). | `preparer-le-palier.test.mjs` ; essai réel (redirections) |
| CA-4 | Chaque déploiement amorce, de façon idempotente, le fournisseur du tenant `demo` (sujet `sub`, étendue `profile` : invariantes du domaine, MT-12 règle 6) et le rattachement de son compte ; le domaine n'atteint psql que comme variable citée. | `AmorcageDemonstrationTest` (Testcontainers : script rejoué, fournisseur relu par l'adaptateur, rattachement résolu) ; `ovh.test.mjs` |
| CA-5 | Servie depuis `<code>.<domaine des organisations>`, la page de connexion propose le fournisseur de l'organisation `<code>`, comme `?organisation=<code>` ; ailleurs, rien ne change. Axe-core sans violation. | `organisationDeLAdresse.test.ts`, `FournisseurIdentiteHttp.test.ts`, `PageConnexion.test.tsx` |
| CA-6 | Le client relaie les royaumes du palier seulement (`master` → 404), admet l'origine principale en `connect-src`, écrit le domaine des organisations dans la page, et prend l'adresse du visiteur du seul relais déclaré. | essai réel nginx (gabarit, variables du palier) |
| CA-7 | Les limites de mémoire sont réglables par palier ; la composition garde ses contrôles (aucun port, aucun profil, lecture seule, `mem_limit` partout). | `etape-qualite-chaine.yml` (jq) |

## Conception
- **Royaumes** `deploiement/ovh/keycloak/*.json`, importés par `start --import-realm` (seulement s'ils n'existent pas). Ils
  reprennent le thème et le flux anti-robot du royaume de démonstration local, sans fédération LDAP.
- **Amorçage** `deploiement/ovh/amorcage/demonstration.sql`, exécuté par l'étape « amorçage de la démonstration » (après la bascule,
  avant l'essai de fumée). Un échec rétablit la version validée, comme toute étape suivant la première écriture.
- **Client** : règle `identite/domaine/regle/organisationDeLAdresse` ; le port `FournisseurIdentite` expose
  `organisationDeLAdresse()` ; la page de connexion l'emploie à défaut de `?organisation=`. Le domaine vient de la meta
  `pci-domaine-organisations`, que nginx remplit (`PCI_DOMAINE_ORGANISATIONS`).
- **Image web de la chaîne** construite avec `VITE_OIDC_ROYAUME=pci-plateforme` : le bouton par défaut ouvre la console.
- **MCD, contrat d'API** : sans objet (aucune table, aucune route ; l'amorçage écrit dans les tables existantes du registre des
  tenants et des identités externes, au format relu par leurs adaptateurs).

## Séquence — connexion depuis le sous-domaine d'une organisation

```mermaid
sequenceDiagram
  participant N as Navigateur (demo.pci…)
  participant W as Client web (nginx)
  participant A as API
  participant K as Keycloak (pci.…/oidc)
  N->>W: GET /connexion
  W-->>N: index.html (meta pci-domaine-organisations = pci.…)
  N->>N: organisationDeLAdresse → « demo »
  N->>A: GET /api/v1/connexion/organisations/demo (débit limité par adresse réelle)
  A-->>N: fournisseur inscrit (émetteur, client, étendue)
  N->>K: autorisation (PKCE S256), puis échange du code (CORS : origine admise par le client du royaume)
  K-->>N: jeton (iss = royaume pci-demo, aud = pci-api, sub fixe)
  N->>A: requête + jeton
  A->>A: émetteur → fournisseur actif → tenant ; sub → rattachement → utilisateur
```

| Cas | Comportement |
|---|---|
| Sous-domaine hors norme ou domaine non configuré | Aucune organisation proposée : page ordinaire (bouton de la console, choix d'organisation). |
| Code inconnu ou organisation suspendue | Même réponse que le lien direct : « organisation introuvable ». |
| Lien direct `?organisation=` vers une autre | Le lien direct l'emporte. |
| Compte non rattaché | Jeton accepté, aucune permission : parcours d'invitation existant (MT-12). |

## Comptes du palier
| Royaume | Compte | Rôle | Mot de passe (`.env` du serveur) |
|---|---|---|---|
| `pci-plateforme` | `operateur-plateforme` | console de l'éditeur, toutes permissions `plateforme.*` | `PCI_DEMO_MDP_OPERATEUR` |
| `pci-plateforme` | `approbatrice-plateforme` | seconde validation d'une destruction (`plateforme.locataires.*`) | `PCI_DEMO_MDP_APPROBATRICE` |
| `pci-demo` | `administratrice-demo` | administration complète de l'organisation fictive `demo` | `PCI_DEMO_MDP_ADMINISTRATRICE` |

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| A07 Identification et authentification | Applicable | Comptes à mots de passe tirés sur le serveur ; PKCE S256 ; flux anti-robot ; protection contre la force brute du royaume ; aucune session en un clic | essai réel Keycloak ; essai de fumée (401/404) |
| A01 Contrôle d'accès | Applicable | Tenant déduit de l'émetteur inscrit, jamais du sous-domaine ; permissions de la console limitées par rôle ; console d'administration Keycloak et royaume `master` non relayés | essai réel nginx (`master` 404) ; `DecodeurFournisseurs` (existant) |
| A02 Secrets | Applicable | Aucun secret versionné ; `.env` 600 | `preparer-le-palier.test.mjs` ; gitleaks |
| A03 Injection | Applicable | Domaine validé à la préparation, passé à psql comme variable citée (`:'emetteur'`) | `ovh.test.mjs` |
| A05 Configuration | Applicable | Adresse réelle crue du seul relais déclaré ; CSP `connect-src` limitée à l'origine principale | essai réel nginx |
| A10 SSRF | Applicable | Le fournisseur du tenant est joint par son adresse publique HTTPS : la garde existante n'est pas relâchée | `AccesReseauFournisseurTest` (existant) |
| A04, A06, A08, A09 ; API1 à API10 | Non applicable | Aucune route ni règle métier nouvelles ; chaîne d'approvisionnement couverte par ST-63 | — |

## Plan de tests
| Critère | Essai |
|---|---|
| CA-1, CA-2, CA-3 | Keycloak (image du dépôt) lancé avec les royaumes, jetons obtenus et décodés ; redirections lues par l'API d'administration |
| CA-3 | `preparer-le-palier.test.mjs` (contextes, trois mots de passe de 20 caractères hexadécimaux) |
| CA-4 | `ovh.test.mjs` (ordre, commande, fichiers transmis) ; script exécuté sur la base locale dans une transaction annulée |
| CA-5 | Vitest : règle (10 cas), adaptateur HTTP (3 cas), page (sous-domaine avec axe-core, priorité du lien direct) |
| CA-6 | nginx du client lancé avec le gabarit et les variables du palier |
| CA-7 | `etape-qualite-chaine.yml` |

## Limites
- **Aucun patient fictif** : le contexte `demo` n'en crée pas (noms et identifiants chiffrés par la clé du tenant, ADR 0040). Les
  créer passera par l'API avec le compte d'administration (story à venir).
- **Mots de passe de démonstration** dans l'environnement du conteneur Keycloak, comme l'administrateur d'amorçage (ADR 0057).
- **Royaumes importés une seule fois** : une modification versionnée n'atteint pas un palier existant (console d'administration
  Keycloak ou palier neuf).
- **Un seul tenant de démonstration** (`demo`) ; `demo-voisin` existe sans fournisseur ni compte.
- **Amorçage hors console** : le fournisseur du tenant `demo` est inscrit sans passer par la console de l'éditeur, donc sans trace
  au journal de la plateforme (A09) ; `AmorcageDemonstrationTest` garantit seulement qu'il respecte les invariantes du domaine.
- **Pas de second facteur** sur les comptes `pci-plateforme`, exposés publiquement et porteurs de `plateforme.locataires.detruire`
  (la double validation d'une destruction exige tout de même deux comptes). À exiger (`CONFIGURE_TOTP`) avant toute donnée réelle.
- **Relais de confiance** : plage entière du réseau Docker (`PCI_RELAIS_DE_CONFIANCE`) plutôt que le seul sous-réseau de `partage`,
  non fixé pour éviter une collision sur le serveur partagé ; à resserrer au sous-réseau attribué après le premier déploiement.
- **Port `FournisseurIdentite` élargi** d'une lecture (`organisationDeLAdresse`) qui ne relève pas du flux OIDC ; sans suite de
  contrat commune à la doublure et à l'adaptateur (lacune antérieure).

## Statut
Réalisée le 8 décembre 2026 sur `story/st-64-demonstration-ovh`.
- Client : `npm run verifier` vert, **1 310 tests**, couverture 99,95 % instructions, 98,73 % branches, 100 % lignes.
- Chaîne : **96 essais** Node, 100 % lignes ; `actionlint`, `shellcheck`, contrôle jq de la composition sans écart.
- Serveur : `AmorcageDemonstrationTest` (Testcontainers, 2 cas) vert ; Checkstyle, `ArchitectureTest`, `ConventionsTestsTest` verts
  (exécutés dans une copie du dépôt, PIT occupant `backend/target`).
- Essais réels : Keycloak avec les deux royaumes (jetons : `sub` fixe, audiences, `portee`, permissions ; mot de passe refusé ;
  redirections substituées) ; nginx du client (`master` 404, meta, CSP).
- Revue `gardien-architecture` : non conforme au premier passage — un bloquant (amorçage en `preferred_username` et étendue vide,
  refusés par le domaine), quatre majeurs (amorçage sans test d'intégration, sujet de la console, mise à niveau d'un palier existant,
  priorité du lien direct non testée), neuf mineurs. Corrigés le même jour ; restes écrits aux limites.
- **Non exécutés** : E2E (pile locale à reconstruire pendant PIT), `./mvnw verify` complet ; connexion de bout en bout sur le serveur
  (après le premier déploiement par la chaîne).
