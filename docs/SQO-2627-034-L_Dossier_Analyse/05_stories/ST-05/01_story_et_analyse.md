# ST-05 — Alerter sur les porteurs de BMR

| Épopée | Modules | Exigences |
|---|---|---|
| BMR | `precaution`, `alerte` | EF-006, EF-004 |

## Récit
En tant que conseillère PCI, je veux identifier un patient porteur et recevoir une alerte lors d'un mouvement afin de maintenir les précautions nécessaires.

## Règles métier vérifiables
1. Le portage est porté par le **patient** (agent du catalogue, période), pas par le séjour.
2. À chaque admission ou transfert, une alerte est émise vers l'installation de destination si un portage actif existe.
3. Destinataires, canaux et contenu de l'alerte sont configurés par le tenant ; le contenu est minimisé (pas d'identifiant en clair dans un courriel).
4. L'accusé de réception est tracé (qui, quand).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un patient porteur d'EPC actif, **lorsque** il est admis à l'Hôpital de Maniwaki, **alors** une alerte est créée pour cette installation et visible dans UI-07. |
| CA-2 | **Étant donné** un portage échu, **lorsque** le patient est transféré, **alors** aucune alerte n'est émise. |
| CA-3 | **Étant donné** une alerte reçue, **lorsque** un membre de l'équipe PCI l'accuse, **alors** l'accusé (auteur, date) est enregistré et l'alerte quitte la file. |
| CA-4 | **Étant donné** la notification par courriel configurée, **lorsque** l'alerte est émise, **alors** le courriel ne contient ni nom ni identifiant, seulement un lien. |
| CA-T | **Étant donné** un second tenant configuré différemment, **lorsque** les scénarios ci-dessus y sont rejoués, **alors** aucune donnée ni configuration n'est partagée (MT-CA-1, MT-CA-2). |

Chaque critère est couvert par un test automatisé au format AAA ([normes §6.2](../../../normes/04-normes-de-developpement.md#62-structure-aaa--obligatoire-pour-tout-test)).

## Portée tenant
Exécutée dans le tenant établi par le jeton ; listes, règles, rôles et paramètres proviennent de la configuration publiée du tenant
([source unique](../../03_architecture/07_architecture_multitenant_parametrage.md)).

## Dépendances
- Grille officielle de conformité A/B (Q-01) pour le rattachement aux énoncés.
- Référentiels et définitions PCI approuvés par le tenant.

## Validation (10 novembre 2026)

| Élément | Résultat |
|---|---|
| Verdict | **Prête après ST-02, ST-04** — révisé le 11 novembre 2026 : prête ; CA-4 reporté à MT-08 (canal courriel) |
| Constats | Canal courriel M365 à confirmer. |
| Tests E2E (données JSON) | Alerte visible et accusée (`e2e/donnees/st05-portages.json`). |
| Tests de performance (JMeter, données CSV) | Liste des alertes (L2). |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).

## Validation au regard du besoin du client (11 novembre 2026)

Écarts relevés et corrections retenues : [planificateur §3](../02_planificateur.md#3-validation-des-analyses-restantes-au-regard-du-besoin-du-client-11-novembre-2026),
intégrés ci-dessous.

## Validation détaillée (11 novembre 2026)

Dépendances livrées : ST-01 (admissions et transferts ADT), ST-02 (cas confirmés ou déclarés), ST-04 (précautions), MT-04
(catalogues désignés), MT-07 (portée par installation). Constats tranchés avant le code :

- **Module** : nouveau module `alerte` (prévu par l'architecture) ; il porte les **portages** (statut porteur du patient) et les
  **alertes**. Le module `precaution` reste celui des mesures d'isolement ; l'alerte rappelle de vérifier les précautions.
- **EF-006 « pendant tout leur parcours »** : le portage est porté par le patient, pas par le séjour (règle 1) ; il vaut dans toutes
  les installations du tenant. Il est déclaré par une personne (agent, début), levé plus tard (fin, motif) et peut **citer le cas** qui le fonde
  (cas confirmé ou déclaré de ST-02, vérifié par un port publié de `surveillance`) : aucune création automatique tant que l'état
  « confirmé » reste une donnée du tenant que le code ne nomme pas.
- **Déclenchement (règle 2)** : `parcours` publie `MouvementEnregistre` (types neutres) à chaque admission (A01) et transfert (A02) ;
  `alerte` l'écoute dans la même unité de travail (ADR 0012). L'installation de destination est celle du séjour (un transfert entre
  hôpitaux est une sortie puis une admission). Une alerte est créée **par portage actif à la date du mouvement** ; un portage échu ou
  futur n'en crée pas (CA-2). Au plus une alerte par portage et par mouvement (rejeu d'un message ADT).
- **Canaux (règle 3, CA-4)** : la notification se fait **dans l'application** (file des alertes de l'installation). Le canal
  courriel M365 n'est pas confirmé : il relève de MT-08, derrière un port ; le contenu minimisé (aucun nom ni identifiant, seulement
  un lien) y sera vérifié. CA-4 est donc **reporté à MT-08**, consigné au planificateur.
- **Accusé (règle 4, CA-3)** : auteur et horodatage tracés ; une alerte accusée quitte la file mais reste consultable (EF-018).
- **Portée** : la file ne montre que les alertes des installations où l'utilisateur détient `alerte.lire` ; accuser exige
  `alerte.accuser` sur l'installation de l'alerte (404 sinon) ; déclarer ou lever un portage exige `alerte.gerer`.
- **Rien de figé** (ADR 0005) : le tenant désigne le catalogue des agents (BMR) et celui des motifs de fin de portage.
- Persistance du nouveau module : Spring Data JPA / Hibernate (ADR 0009).

### Règles complémentaires vérifiables
5. Un portage exige un patient du tenant (404), un agent en vigueur du catalogue désigné (400 `agentId`), un début non futur (400
   `debut`) et, s'il cite un cas, un cas du même patient (400 `casId`). Sa fin n'est fixée qu'à sa levée.
6. Lever un portage fixe sa fin (≥ début) et un motif de fin en vigueur (400 `motifFinId`) ; un portage levé ne se lève plus (422
   `alerte.portage.deja-leve`).
7. Une alerte déjà accusée ne s'accuse plus (422 `alerte.deja-accusee`) ; accuser une alerte d'une installation hors de la portée
   répond 404.

### Critères ajoutés
| ID | Critère |
|---|---|
| CA-5 | **Étant donné** un portage déclaré dans la fiche patient avec un agent du catalogue désigné, **lorsque** le patient est transféré d'unité, **alors** une alerte est créée pour son installation, une seule même si le message est rejoué. |
| CA-6 | **Étant donné** une conseillère limitée à l'installation de Hull, **lorsqu'elle** ouvre la file, **alors** elle ne voit pas l'alerte de Gatineau et ne peut pas l'accuser (404). |

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 objet | Applicable | Tenant du jeton, RLS forcée ; portée par installation (file, accusé) ; autre tenant → 404 | CA-6, CA-T |
| API3 propriétés | Applicable | DTO explicites ; ni tenant, ni auteur, ni installation d'alerte acceptés du client | Contrôleurs |
| API4 ressources | Applicable | File et portages paginés ≤ 100 | Contrôleurs |
| API5 fonction | Applicable | `alerte.lire`, `alerte.accuser`, `alerte.gerer`, `alerte.administrer` ; refus par défaut | Contrôleurs (403) |
| Renseignements de santé | Applicable | Alerte sans nom ni identifiant (UUID interne et liens) ; aucun journal de contenu | Revue, tests |

## Plan de tests
| Critère | Unitaire | Intégration (PostgreSQL réel) | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-2, CA-5, règle 2 | `AlerteDomaineTest`, `MouvementEnregistreEcouteurTest` | `AlerteControllerTest` (A01 puis A02 rejoué : une alerte) | `st05-portages.spec.ts` (`donnees/st05-portages.json`) | `plans/st05.jmx` : ADT avec portage actif, file (`donnees/st05-portages.csv`) |
| CA-3, règle 7 | `AlerteDomaineTest`, `CommandesAlerteTest`, `PageAlertes.test.tsx` | `AlerteControllerTest` | `st05-portages.spec.ts` | accusé |
| CA-6 | `CommandesAlerteTest` (portée) | `AlerteControllerTest` (portée limitée) | — | — |
| Règles 5, 6 | `PortageDomaineTest`, `CommandesPortageTest`, `PagePortagesPatient.test.tsx` | `AlerteControllerTest` | `st05-portages.spec.ts` | déclaration |
| CA-T | contrat `AlerteRepositoryContrat` (doublure **et** PostgreSQL) | `AlerteControllerTest` (second tenant : 404) | — | — |
| CA-4 | Reporté à MT-08 (canal courriel derrière un port) | — | — | — |

Écrans : file `PageAlertes` (`/alertes`), section « Statut porteur » de la fiche patient (déclaration et levée en modales `<dialog>`),
`PageParametresAlerte` (`/administration/alertes`). Maquette [UI-39](../../07_maquettes_UI/svg/UI-39_alertes_porteurs.svg),
entrées dans `e2e/donnees/ecrans.json`. Tests réels : `AlerteDomaineTest`, `MouvementEnregistreTest`, `CommandesAlerteTest`,
`CommandesParcoursTest` (publication), contrat `AlerteRepositoryContrat` (`AlerteMemoireTest`, `AlerteAdaptateursTest`),
`AlerteControllerTest` ; client `PageAlertes.test.tsx`, `PagePortagesPatient.test.tsx`, `PageParametresAlerte.test.tsx`,
`AlerteGatewayHttp.test.ts` ; E2E `st05-portages.spec.ts` ; plan `perf/plans/st05.jmx` (`donnees/st05-portages.csv`).
