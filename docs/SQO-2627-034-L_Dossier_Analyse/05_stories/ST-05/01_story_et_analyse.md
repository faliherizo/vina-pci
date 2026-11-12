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
| Verdict | **Prête après ST-02, ST-04** |
| Constats | Canal courriel M365 à confirmer. |
| Tests E2E (données JSON) | Alerte visible et accusée (`e2e/donnees/st05-portages.json`). |
| Tests de performance (JMeter, données CSV) | Liste des alertes (L2). |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).

## Validation au regard du besoin du client (11 novembre 2026)

Écarts relevés et corrections retenues : [planificateur §3](../02_planificateur.md#3-validation-des-analyses-restantes-au-regard-du-besoin-du-client-11-novembre-2026). Ils sont intégrés à cette fiche au moment de son traitement.
