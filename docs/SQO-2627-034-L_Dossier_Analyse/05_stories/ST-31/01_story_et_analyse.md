# ST-31 — Jeu de définitions de référence (INSPQ) maintenu par l'éditeur

## Récit
En tant que **pilote de la surveillance d'un tenant**, je veux recevoir le jeu de définitions de surveillance **de référence**
(programmes SPIN de l'INSPQ en vigueur), maintenu et versionné par l'éditeur, le comparer à mes définitions et l'importer en
brouillons que j'approuve. Je ne rédige ainsi plus moi-même des définitions que l'INSPQ publie.

## Validation au regard du besoin
- **Réponse 38 (addenda 03, C-32 / C-80)** : les définitions de l'INSPQ font foi, et c'est le **fournisseur** qui les maintient dans
  la solution. Jusqu'ici, les définitions étaient des données du tenant, rédigées par le pilote (ST-03).
- Exigences A.3.1, A.3.4, A.3.5, A.5.1. Engagement contractuel : mise à jour du jeu à chaque révision de l'INSPQ.

## Conception ([ADR 0045](../../../adr/0045-jeu-de-definitions-de-reference.md))
- Le **jeu de référence** est une ressource versionnée, livrée avec l'application : une révision et des définitions (code,
  libellés, programme, critères). L'éditeur le met à jour à chaque révision de l'INSPQ, par une nouvelle livraison. Son
  emplacement est paramétrable (`pci.surveillance.jeu-reference.emplacement` ; vide : aucun jeu), ce qui permet un correctif sans recompilation.
- Le jeu désigne les valeurs **par leur code** (programme, organismes, spécimens, types d'exposition), jamais par l'identifiant d'un
  tenant. Chaque tenant les traduit au moment de la comparaison, dans **ses** catalogues désignés : programmes (paramètres de
  surveillance), organismes et spécimens (laboratoire), types d'exposition. Aucune liste n'est figée dans le code (ADR 0005).
- Comparaison, définition par définition :
  - **nouvelle** : code absent du tenant ;
  - **à jour** : mêmes critères que la dernière version ;
  - **modifiée** : critères différents ;
  - **à compléter** : un code introuvable dans les catalogues du tenant, listé ;
  - **brouillon en cours** : un brouillon rédigé par une personne existe, l'import ne l'écrase pas.
- **Import** : chaque définition nouvelle ou modifiée devient un **brouillon** dont l'auteur est l'éditeur
  (`editeur:inspq:<révision>`). Le pilote l'approuve par la publication existante, avec sa date d'effet. La règle « publiée par une
  autre personne » (ST-03) est donc respectée, et le tenant garde la décision de la date d'effet. L'import passe par les mêmes
  validations que la saisie (création, rédaction) et il est consigné au journal de configuration. Il est idempotent : une
  définition à jour n'est pas réimportée.

## Règles vérifiables
| ID | Règle | Test |
|---|---|---|
| R-1 | Le jeu de référence est lu depuis sa ressource (révision, définitions) ; un jeu illisible empêche le démarrage. | `JeuDefinitionsReferenceAdaptateurTest` |
| R-2 | Les codes du jeu sont traduits dans les catalogues désignés du tenant ; un code absent ou retiré rend la définition « à compléter », avec la liste des codes manquants. | `JeuReferenceApplicationTest` |
| R-3 | État de chaque définition : nouvelle, à jour, modifiée, à compléter, brouillon en cours. | `JeuReferenceApplicationTest` |
| R-4 | L'import crée les définitions nouvelles et rédige un brouillon pour les modifiées, auteur `editeur:inspq:<révision>` ; il ignore les définitions à jour, à compléter et en brouillon ; un second import ne fait rien. | `JeuReferenceApplicationTest`, `JeuReferenceControllerTest` |
| R-5 | Le brouillon importé est approuvé par la publication existante (auteur ≠ approbateur). | `JeuReferenceControllerTest` |
| R-6 | Consultation : `surveillance.lire` ; import : `surveillance.administrer` ; tenant isolé. | `JeuReferenceControllerTest` |
| R-7 | Interface : section « Jeu de définitions de référence » de l'écran des définitions (révision, état par définition, codes manquants, import confirmé en modale) ; WCAG 2.2 AA. | tests client, `ecrans.spec.ts` |

## Interface
Maquette UI-85 (`svg/UI-85_jeu_de_definitions_de_reference.svg`).

## Hors périmètre
- **Contenu officiel** : la ressource livrée est un **jeu d'exemple** (révision `exemple-2026-12`), clairement marqué. Les
  définitions SPIN en vigueur sont transcrites des publications de l'INSPQ par l'éditeur, avec validation par un conseiller PCI,
  avant la mise en production.
- Diffusion d'un jeu par la console de l'éditeur sans livraison (téléversement) : non demandé.

## Statut
Livrée (4 décembre 2026).

## Bilan
- Serveur : `JeuReferenceApplicationTest` (18), `JeuReferenceControllerTest` (7, PostgreSQL réel),
  `JeuDefinitionsReferenceAdaptateurTest` (3) ; ArchUnit, résidence, conventions, parité des messages et contrat d'API verts.
- Client : `PageSurveillanceJeuReference.test.tsx` (6) et passerelle HTTP ; module surveillance 100 tests verts, nouveaux fichiers
  au-dessus des portes par fichier.
- E2E : `ecrans.spec.ts` « Définitions de surveillance » aux 4 largeurs (9 verts).
- Non exécutés (fin de chantier) : `mvn verify` complet, suite E2E complète, PIT, Stryker.
