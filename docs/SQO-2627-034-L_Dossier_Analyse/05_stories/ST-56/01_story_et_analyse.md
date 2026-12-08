# ST-56 — Fonctionnement et performance sur un réseau étendu (WAN)

| Épopée | Modules | Exigences |
|---|---|---|
| Exploitation, performance | client (nginx), E2E | **B.11.1** (obligatoire), ENF-031 ; [ADR 0056](../../../adr/0056-compression-des-seules-ressources-statiques.md) |

## Récit
En tant qu'utilisatrice d'une installation éloignée de Santé Québec Outaouais, je veux que la plateforme reste utilisable et rapide
sur le réseau étendu de l'organisme, afin de travailler depuis n'importe quel site sans attendre l'application.

## Validation au regard du besoin
- **B.11.1** : « fonctionnelle et performante par l'entremise de réseaux étendus (WAN) […] latence supérieure à 100 ms, débit de
  10 Mb/s ». Obligatoire, au dépôt.
- Avant cette story : aucune compression, aucune mesure sous lien étendu ; statut ◐ (« budgets et pagination », sans preuve).
- **Hypothèses** (le réseau réel n'est pas décrit) : latence aller-retour de 150 ms et 10 Mb/s symétriques ; « performante » =
  écran prêt en 2 s (ENF-031) ; premier chargement d'un poste en 6 s au plus, 1,5 Mo transférés au plus.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Sous 150 ms de latence et 10 Mb/s, chaque écran principal atteint par la navigation (registre des cas, alertes, séjours, tableau de bord) affiche son titre et termine ses requêtes de l'API en 2 s au plus, et reste conforme (axe-core, sans débordement), aux quatre largeurs. | `e2e/tests/b111-reseau-etendu.spec.ts` |
| CA-2 | Sur la pile conteneurisée, sous le même lien, le premier chargement tient en 6 s et 1,5 Mo ; aucun script ni feuille de style n'est servi sans compression. | `e2e/tests/b111-reseau-etendu.spec.ts` (pile conteneurisée) |
| CA-3 | Les réponses de l'API et les pages du fournisseur d'identité ne sont jamais compressées (BREACH). | `b111-reseau-etendu.spec.ts` : `Accept-Encoding: gzip, br` sur `/api/v1/installations` et `/api/v1/referentiels/catalogues` (authentifiées) et la configuration OIDC, chacune d'au moins 1 Ko → aucun `Content-Encoding` ; un script de `/assets/` → `gzip`, en-têtes de sécurité présents (pile conteneurisée) |

## Conception
- `frontend/docker/nginx/pci-compression.conf` : gzip (niveau 5, au-delà de 1 Ko, types texte, script, style, SVG, JSON statique),
  inclus dans les locations `/assets/` et `/` seulement ; copié par `frontend/Dockerfile`.
- E2E : bridage par `Network.emulateNetworkConditions` (session DevTools de la page) ; navigation sans rechargement (historique,
  comme un lien du menu) ; écran prêt = titre de niveau 1 visible et aucune requête `/api/` en vol ; volume = somme des
  `encodedDataLength` ; une ressource de moins de 1 Ko (seuil `gzip_min_length`) n'est pas exigée compressée. Données :
  `e2e/donnees/b111-reseau-etendu.json`, validées par `e2e/src/donnees.ts` (latence > 100 ms et débit ≤ 10 Mb/s exigés).

## Séquences
1. La page s'ouvre sur la recherche de patients (lien local), puis le lien étendu est simulé.
2. La navigation de l'application ouvre l'écran mesuré ; ses requêtes partent sous 150 ms de latence.
3. Le test attend le titre et la fin des requêtes, compare le temps au budget, puis contrôle la conformité.

## MCD local
Aucun changement.

## Contrat d'API
Aucun changement (aucune route, aucune réponse modifiée).

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| A02 / BREACH (compression sous TLS) | Applicable | Compression limitée aux fichiers statiques, sans secret ni donnée de l'usager | ADR 0056 ; `b111-reseau-etendu.spec.ts` (CA-3) |
| API8 Configuration | Applicable | Snippet versionné, en-têtes de sécurité inchangés dans chaque location compressée | `b111-reseau-etendu.spec.ts` (CSP, `X-Content-Type-Options`, `X-Frame-Options`, COEP sur `/` et `/assets/`) |
| Autres risques API | Non applicable | Aucune route ni donnée nouvelle | — |

## Plan de tests
- **E2E** : `b111-reseau-etendu.spec.ts` aux quatre largeurs, **sur la pile conteneurisée seulement** (`docker compose --profile e2e
  run --rm e2e`) : CA-1, CA-2, CA-3. Contre Vite (modules non regroupés), la spécification est ignorée : la preuve de B.11.1 n'existe
  que par la pile conteneurisée, à inclure dans l'exécution de nuit (`PCI_BASE=pci_e2e docker compose --profile e2e run --rm e2e`).
- **Configuration** : `nginx -t` du snippet (image `nginx-unprivileged`).

## Statut
**Livrée le 7 décembre 2026** sur `story/st-56-reseau-etendu` (ADR 0056).

- E2E `b111-reseau-etendu` sur la pile conteneurisée (image `pci-web` avec `pci-compression.conf`, 150 ms, 10 Mbit/s) : **40/40**
  aux quatre largeurs (CA-1 à CA-3) ; premier chargement compressé (aucun script ni feuille de style servi sans `Content-Encoding`), 1,4 à 2,1 s
  de test ; chaque écran prêt dans 2 s.
- Sur le serveur Vite (modules non regroupés, un aller-retour de 150 ms chacun), « Registre des cas » prenait 2,2 à 3,1 s : mesure
  non représentative ; la spécification est réservée à la pile conteneurisée (ignorée hors de celle-ci).
- Revue `gardien-architecture` : non conforme (CA-3 sans test) ; corrigé : trois routes de l'API et de l'OIDC d'au moins 1 Ko
  demandées compressées et servies sans `Content-Encoding`, script et page avec leurs en-têtes de sécurité ; débit validé ≤ 10 Mb/s ;
  ressources sous 1 Ko exclues de CA-2 ; attente à 50 ms ; option de précompression ajoutée à l'ADR ; glossaire.
- Configuration nginx validée par `nginx -t`. Non exécuté : mesure sur le réseau réel de l'organisme (hors de cette story).

## Hors de cette story
- Mesure sur le réseau réel de l'organisme (préproduction).
- Compression des réponses de l'API (écartée, ADR 0056).
