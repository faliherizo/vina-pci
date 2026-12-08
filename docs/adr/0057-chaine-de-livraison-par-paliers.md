# ADR 0057 — Chaîne de livraison par paliers : orchestrateur GitHub Actions, étapes séparées, dev sur OVH, preprod et prod sur Azure

- **Statut :** Accepté · **Date :** 2026-12-08 · **Story :** [ST-63](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-63/01_story_et_analyse.md)

## Contexte
Le dépôt n'avait aucune intégration continue : les portes (Checkstyle, ArchUnit, JaCoCo, ESLint, Vitest, couverture) ne tournaient
que sur le poste, et rien ne livrait l'application sur un serveur. La demande du 8 décembre 2026 fixe la cible : un orchestrateur
de pipeline dont chaque étape vit dans son propre fichier (construction, analyse de sécurité, vulnérabilités…), et des paliers —
dev sur le serveur OVH de démonstration, preprod et prod sur Azure, plus tard. Le dépôt est sur GitHub ; la chaîne de télésoin
(ADR-0162 de ce produit) a éprouvé le même découpage.

Deux contraintes viennent du code :
- le profil `local` publie ses secrets et ouvre une session d'administration en un clic (ADR 0018) : la `docker-compose.yml` de la
  racine ne peut pas servir sur un serveur exposé ;
- hors profil `local`, l'API exige l'émetteur, les clés et l'audience des jetons de la console (ADR 0036) et les clés maîtresses de
  chiffrement (ADR 0006, 0040) : un palier se prépare avant son premier déploiement.

## Options
1. **Un seul workflow** qui construit, contrôle et déploie. Simple au départ ; contraire à la demande, illisible au troisième palier,
   et chaque étape hérite des permissions de toutes les autres.
2. **Orchestrateur + étapes `workflow_call`, logique dans des scripts essayés** (modèle télésoin). Chaque étape a sa
   responsabilité et ses permissions ; les règles (paliers, manifeste, déploiement, retour arrière) sont du code couvert par des
   essais, réutilisable par un futur orchestrateur Azure DevOps.
3. **Outil de déploiement tiers** (Argo CD, Watchtower, Coolify…) sur le serveur. Ajoute un service permanent à un serveur déjà
   contraint en mémoire, et ne répond pas à la demande d'étapes de contrôle dans la chaîne.

## Décision
Option 2.
- **Orchestrateur** `.github/workflows/livraison.yml`, sans règle. **Étapes** `etape-*.yml` : paramètres, qualité de la chaîne,
  serveur, client, fournisseur d'identité, sécurité du code (CodeQL, gitleaks), sécurité des dépendances (Dependency-Check,
  `npm audit`, Trivy), E2E de fumée, images, analyse et signature des images (Trivy, cosign sans clé, attestations SLSA et
  CycloneDX), déploiement OVH, déploiement Azure. Actions tierces **épinglées par empreinte de commit**.
- **Paliers** : `develop` → dev ; `main` → dev, preprod ; étiquette `vX.Y.Z` → dev, preprod, prod ; manuel borné par la
  référence. Dev part dès les images poussées (chemin rapide) ; preprod exige tous les contrôles réussis ; prod, une étiquette.
  Approbations humaines = environnements GitHub « preprod » et « prod ».
- **Azure reporté** : tant que `PCI_AZURE_ACTIF` n'est pas vrai, le plan annonce preprod et prod reportés et la livraison réussit ;
  l'étape Azure refuse explicitement si elle est appelée avant d'être réalisée.
- **Images par empreinte** : construites une fois (GHCR), le manifeste refuse toute image sans `sha256` ou hors du registre.
- **Palier OVH** : composition autonome `deploiement/ovh/docker-compose.yml` (aucun profil Spring, aucun port publié, `web` seul
  sur le réseau du nginx central, base sur un réseau interne sans sortie, API et client en lecture seule sans privilège, limites de
  mémoire et de processus) ; secrets tirés **sur le serveur** par `preparer-le-palier.sh`. Déploiement par SSH, empreinte d'hôte
  épinglée : sauvegarde de toutes les bases **avant** toute écriture (un vidage en échec ou vide arrête tout), tirage avec le jeton
  éphémère du job (configuration Docker temporaire), bascule `up --wait` sans construction, essai de fumée (dont l'absence de la
  route de session de démonstration), puis enregistrement de la **version validée** ; tout échec après la première écriture
  **rétablit automatiquement** cette version (composition et images).
- **Sous-domaines** `*.pci.vinaitsolution.com` : servis par le même palier, certificat générique (DNS-01). Le sous-domaine n'est
  jamais une donnée d'autorisation : le tenant vient du jeton (ADR 0004).

## Conséquences
- **Positives :** les portes locales deviennent bloquantes à chaque fusion ; aucune image non analysée n'atteint preprod ou prod ;
  aucun secret ni dans le dépôt ni dans la chaîne (clé SSH et empreinte d'hôte dans l'environnement du palier) ; un déploiement raté
  revient seul à la version précédente.
- **Négatives :** le palier dev se déploie même si un contrôle échoue (assumé : c'est le palier de développement) ; le défi DNS-01
  manuel ne se renouvelle pas seul (greffon `certbot-dns-ovh` à installer avec un jeton OVH limité à la zone) ; la base de
  démonstration et ses clés de chiffrement vivent sur un seul serveur, sans réplication (sauvegardes locales avant chaque
  déploiement, 14 jours) — conforme à une démonstration, pas à une production.
- **Assumées :** la promotion se fait par référence (chaque livraison reconstruit ses images), non par artefact ; le retour arrière
  ne défait pas les migrations de schéma (restauration du vidage) ; le compte `deploy` du groupe `docker` est équivalent
  administrateur du serveur partagé, d'où la clé dédiée et l'empreinte d'hôte épinglée ; une étiquette `v*` hors de `main` n'est
  pas refusée par le plan (protection des étiquettes à poser dans le dépôt).
- **À faire :** Keycloak en lecture seule et `start --optimized` (image construite avec `--db=postgres`) ; ST-64 (comptes et données de démonstration, royaumes Keycloak, sous-domaine de tenant à la connexion) ; story de la
  cible Azure ; réglages GitHub du dépôt (environnements, relecteurs, variables) décrits dans
  [docs/exploitation/chaine-de-livraison.md](../exploitation/chaine-de-livraison.md).
