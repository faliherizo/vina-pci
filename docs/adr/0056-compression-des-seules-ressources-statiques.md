# ADR 0056 — Réseau étendu : compression des seules ressources statiques, budget d'écran mesuré sous lien simulé

- **Statut :** Accepté (7 décembre 2026) · **Story :** [ST-56](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-56/01_story_et_analyse.md)
- **S'appuie sur :** [ADR 0010](0010-images-conteneurs.md) (pile conteneurisée, client servi par nginx), normes de sécurité (en-têtes nginx, écart E-14)

## Contexte
B.11.1 (obligatoire) exige une solution « fonctionnelle et performante par l'entremise de réseaux étendus (WAN) » avec une latence
supérieure à 100 ms et un débit de 10 Mb/s. Le client est une application monopage : un seul paquet JavaScript chargé une fois,
puis des requêtes JSON paginées côté serveur. Jusqu'ici, nginx ne compressait rien, et aucun test ne mesurait l'application sous un
lien étendu : la conformité n'était qu'affirmée (statut ◐ de la grille).

## Options
1. **Compresser toutes les réponses** (nginx `gzip on` au niveau du serveur, ou `server.compression` de Spring Boot) : gain maximal,
   mais les réponses de l'API portent des renseignements de santé et peuvent refléter une saisie (recherche, filtres) ; les pages du
   fournisseur d'identité portent des jetons de session. Leur compression sous TLS ouvre les attaques par oracle de compression
   (BREACH).
2. **Compresser les seules ressources statiques** (paquet JavaScript, feuilles de style, `index.html`, SVG) : elles ne contiennent
   aucun secret ni donnée de l'usager ; ce sont aussi les plus volumineuses, chargées au premier accès.
3. **Précompresser à la construction** (`gzip_static`, Brotli par le module `ngx_brotli`) : meilleur taux et aucun coût processeur
   par requête, mais un module tiers à compiler dans l'image (Brotli) ou des fichiers `.gz` à produire et tenir à jour par la
   construction ; écartée pour l'instant, le gain mesuré de gzip à la volée suffisant aux budgets (à reconsidérer si le processeur
   du conteneur web devient un goulot).
4. **Ne rien compresser** et compter sur le cache (`immutable`) : le premier accès d'un poste sur le WAN reste lent.

## Décision
Option 2.
- `frontend/docker/nginx/pci-compression.conf` (gzip, niveau 5, au-delà de 1 Ko) est inclus **seulement** dans les locations
  `/assets/` et `/` ; les locations `/api/` et `/oidc/` ne le reçoivent pas.
- Les fichiers fingerprintés restent servis `immutable` : un poste ne les télécharge qu'une fois par version.
- La performance sous lien étendu est **mesurée**, pas affirmée : `e2e/tests/b111-reseau-etendu.spec.ts` simule 150 ms de latence
  et 10 Mb/s (protocole DevTools de Chromium) et exige qu'un écran atteint par la navigation soit prêt (titre et requêtes de l'API
  terminées) en 2 s (ENF-031) ; sur la pile conteneurisée, que le premier chargement soit compressé et tienne dans ses budgets
  (temps, octets) fixés dans `e2e/donnees/b111-reseau-etendu.json`.

## Conséquences
- (+) Le premier chargement transfère une fraction du paquet ; les écrans ne dépendent ensuite que de petites réponses JSON paginées.
- (+) Aucune surface BREACH : rien de ce qui porte un renseignement ou un jeton n'est compressé.
- (−) Les réponses JSON volumineuses (exports, listes de 100 éléments) ne sont pas compressées : à revoir seulement si une mesure
  sur le réseau de l'organisme le justifie, par une compression sans secret reflété (nouvel ADR).
- (−) La mesure du premier chargement n'a de sens que sur la pile conteneurisée (nginx, ressources de production) : elle est
  ignorée contre le serveur de développement Vite, qui sert des modules non compressés.
- (−) La latence simulée est celle du navigateur ; le réseau réel de l'organisme (RITM, Service F) reste à confirmer en
  préproduction.
