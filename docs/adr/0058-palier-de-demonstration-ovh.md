# ADR 0058 — Palier de démonstration OVH : royaumes Keycloak par palier, comptes tirés sur le serveur, sous-domaine d'organisation

- **Statut :** Accepté, amendé par l'[ADR 0061](0061-import-partiel-des-royaumes-a-chaque-deploiement.md) · **Date :** 2026-12-08 · **Story :** [ST-64](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-64/01_story_et_analyse.md)

## Contexte
ST-63 ([ADR 0057](0057-chaine-de-livraison-par-paliers.md)) livre la pile sur le serveur OVH, mais personne ne peut s'y connecter.
Hors profil `local`, la session de démonstration en un clic n'existe pas ([ADR 0018](0018-connexion-de-demonstration-en-profil-local.md)), et la
connexion passe par deux types de jetons ([ADR 0036](0036-fournisseur-identite-par-tenant.md)) :
- la **console de l'éditeur**, avec les jetons de l'émetteur de la plateforme. Ils exigent l'audience configurée, la revendication
  `portee: plateforme` et des permissions `plateforme.*` ;
- les **tenants**, avec les jetons du fournisseur que l'éditeur a inscrit pour chacun. Le tenant se déduit de l'émetteur et la
  personne se rattache par son identité externe.

La demande du 8 décembre 2026 vise `pci.vinaitsolution.com` et `*.pci.vinaitsolution.com`, un sous-domaine par tenant, avec des
données et des comptes de démonstration.

## Options
1. **Exposer le profil `local`.** On obtient les sessions en un clic, mais les secrets sont publics et l'administration ouverte à
   tous. Refusé par l'ADR 0018.
2. **Royaumes Keycloak créés à la main dans la console d'administration, après le déploiement.** Rien n'est versionné ni rejouable,
   et la configuration dérive à chaque nouveau palier.
3. **Royaumes versionnés, importés au premier démarrage, avec domaine et mots de passe substitués depuis l'environnement ;
   amorçage SQL idempotent du fournisseur et du rattachement.** Le palier se reconstruit à l'identique, et aucun secret n'est dans le
   dépôt.
4. **Tenant déduit du sous-domaine par l'API.** Contraire à l'ADR 0004 : le tenant vient du jeton, jamais de la requête.

## Décision
Option 3, et le sous-domaine ne fait que **choisir le fournisseur proposé** à la connexion.
- **Royaumes** (`deploiement/ovh/keycloak/`) :
  - `pci-plateforme` (console de l'éditeur) : client public `pci-web` avec PKCE et audience `pci-console`. La revendication
    `portee` est fixe ; les permissions sont des rôles de royaume `plateforme.*` (opératrice ou opérateur : toutes ; approbatrice :
    `plateforme.locataires.*`, pour la seconde validation d'une destruction).
  - `pci-demo` (organisation fictive `demo`) : audience `pci-api`, sans fédération à un annuaire.
  - Les deux royaumes ont le thème `pci` et le flux anti-robot ([ADR 0055](0055-defi-anti-robot-a-la-connexion.md)).
  - Le domaine (`${PCI_DOMAINE}`) et les mots de passe (`${PCI_DEMO_MDP_*}`) sont substitués par Keycloak à l'import.
    `preparer-le-palier.sh` les tire sur le serveur.
  - L'import n'a lieu que si le royaume n'existe pas : une modification ultérieure passe par la console d'administration de
    Keycloak, ou par un nouveau palier. **Amendé par l'[ADR 0061](0061-import-partiel-des-royaumes-a-chaque-deploiement.md)** :
    chaque déploiement importe désormais en partie ce qui manque, sans écraser l'existant.
- **Sujet** : `sub`, immuable, pour la console comme pour le tenant. Jamais `preferred_username`, qui peut changer de titulaire
  (MT-12, règle 6 ; `RevendicationSujet` n'admet que `oid` et `sub`). Chaque compte de démonstration reçoit un `id` fixe dans son
  royaume : le rattachement amorcé connaît ainsi son sujet externe d'avance. L'étendue demandée au fournisseur du tenant est
  `profile` (`ClientOidc` en exige une).
- **Amorçage** (`deploiement/ovh/amorcage/demonstration.sql`, étape du déploiement après la bascule) :
  - il inscrit le fournisseur du tenant `demo` (émetteur public `https://<domaine>/oidc/realms/pci-demo`, admis par la garde SSRF) ;
  - il rattache `administratrice-demo` à l'utilisateur fictif d'administration du contexte Liquibase `demo`, que le palier OVH
    active (`PCI_LIQUIBASE_CONTEXTES=production,demo`) ;
  - il est idempotent. Sans le contexte `demo`, il ne modifie rien. Le domaine n'atteint psql que comme variable citée.
- **Sous-domaine** : la page de connexion servie depuis `<code>.<domaine>` propose le fournisseur de l'organisation `<code>`, comme
  le lien direct `?organisation=<code>` (MT-12 a).
  - Le domaine des organisations est une valeur du palier : nginx l'écrit dans `index.html` (meta `pci-domaine-organisations`).
    Une même image sert donc tous les paliers.
  - Le bouton par défaut des images de la chaîne vise `pci-plateforme` (argument de construction `VITE_OIDC_ROYAUME`).
- **Relais** : le client relaie les deux royaumes (`PCI_OIDC_ROYAUME`) ; ni `master` ni la console d'administration ne sont relayés.
  - Derrière le nginx central, l'adresse du visiteur est reprise de `X-Forwarded-For` (`set_real_ip_from`, réseau Docker
    seulement). Sans cela, la limite de débit de la lecture publique des organisations s'appliquerait à tous à la fois.
  - La CSP admet l'origine principale (`PCI_CSP_CONNEXION`), d'où un sous-domaine échange son code.
- **Mémoire** : les limites sont réglables par palier (`PCI_MEMOIRE_*`). Le serveur OVH est partagé.

## Conséquences
- Le palier de démonstration se reconstruit entièrement à partir du dépôt et du seul `.env` du serveur.
- Les mots de passe de démonstration figurent dans l'environnement du conteneur Keycloak, comme l'administrateur d'amorçage
  (limite déjà notée à l'ADR 0057). Ils ne protègent que des données fictives. Pour une organisation réelle, les comptes viennent
  de son propre fournisseur, jamais d'un import.
- Le contexte `demo` ne crée aucun patient : les noms et identifiants sont chiffrés par la clé du tenant
  ([ADR 0040](0040-nom-du-patient-chiffre.md)). Un jeu de patients fictifs passera par l'API (suite notée à la fiche).
- Un nouveau tenant de démonstration demande trois choses : son royaume (ou son fournisseur réel) ; son inscription par la console
  de l'éditeur ; une redirection admise pour son sous-domaine ; son nom ajouté au certificat (noms explicites par HTTP-01, tant
  que le générique `*.<domaine>` par DNS-01 n'est pas en place).
- L'amorçage écrit hors de l'application : il ne passe ni par la validation du domaine ni par le journal de la plateforme. Un test
  d'intégration (`AmorcageDemonstrationTest`) le rejoue contre le schéma réel et relit le fournisseur par l'adaptateur du domaine.
