# ST-12 — Suivre les incidents et les niveaux de service

| Épopée | Modules | Exigences |
|---|---|---|
| Exploitation | hors plateforme (outil de billetterie du fournisseur) + observabilité | ENF-008, ENF-009, ENF-028 |

## Récit
En tant que gestionnaire de service, je veux suivre les incidents et les niveaux de service afin de maintenir le service.

## Règles métier vérifiables
1. Chaque demande est classée P1 à P4 et horodatée ; les échéances sont calculées selon le calendrier contractuel.
2. Un événement de sécurité suit la procédure du Contrat 10.15.04 (signalement immédiat, six rubriques, rapport post-événement).
3. La disponibilité et les temps de réponse sont mesurés par tenant (SLI) et comparés aux SLO.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un incident P1 ouvert à 9 h un mardi, **lorsque** il est enregistré, **alors** l'échéance de prise en charge est 13 h et celle de résolution le mercredi 9 h. |
| CA-2 | **Étant donné** un événement de sécurité, **lorsque** il est détecté, **alors** l'organisme est avisé immédiatement avec les six rubriques disponibles. |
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
| Verdict | **Hors logiciel (en partie)** |
| Constats | Billetterie fournisseur ; part logicielle = SLI par tenant et PERF-01. |
| Tests E2E (données JSON) | — |
| Tests de performance (JMeter, données CSV) | Couvert par PERF-01. |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).

---

## Découpage de la part logicielle (12 novembre 2026)
- **ST-12 a — événements de sécurité** (cette section) : détection d'accès anormal, registre aux six rubriques de CT-10.15.04 b,
  signalement immédiat, rapport post-événement (CT-10.15.04 c).
- **ST-12 b — SLI par tenant** : métriques HTTP étiquetées par tenant, exposées à l'exploitation (Prometheus), sans renseignement
  personnel.

# ST-12 a — Événements de sécurité

## Récit
En tant que responsable de la sécurité de l'organisation, je veux être avisée immédiatement d'un accès anormal aux renseignements de
santé, avec les rubriques exigées par le contrat, et suivre l'événement jusqu'au rapport post-événement, afin de limiter le préjudice
et d'en garder la preuve (ENF-028).

## Règles métier vérifiables
1. **Détection** (stratégie du code, seuils du tenant) : un même acteur qui dépasse `seuil` démasquages dans une `fenêtre` glissante
   déclenche un événement « accès anormal ». Seuil et fenêtre sont fixés par le tenant ; à défaut, ceux de la plateforme
   (`pci.securite.detection`, 20 démasquages par heure). Un seul événement ouvert par acteur et par fenêtre.
2. **Registre** : l'événement porte les six rubriques de CT-10.15.04 b, préremplies par la détection (renseignements visés, circonstances,
   période, moment de la prise de connaissance, nombre de personnes concernées, mesures) et complétables ; aucune valeur d'identifiant,
   aucun nom (seulement des identifiants internes et des nombres).
3. **Signalement immédiat** : une notification courriel (MT-08, type `EVENEMENT_SECURITE`) part vers les adresses désignées par le tenant,
   dans la transaction de la détection ; elle ne contient que le lien vers le registre.
4. **Suivi** : rubriques mises à jour au fil de l'enquête ; clôture par un rapport post-événement (causes, actions, mesures préventives),
   obligatoire et définitif.
5. Permission `securite.evenements.gerer` ; registre paginé ; chaque mise à jour est journalisée (MT-05).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un seuil de 3 démasquages par heure, **lorsque** un acteur en fait un 4ᵉ, **alors** un événement ouvert apparaît, rubriques préremplies (acteur, nombre de patients, période). |
| CA-2 | **Étant donné** un événement détecté, **alors** une notification `EVENEMENT_SECURITE` est préparée pour chaque adresse désignée. |
| CA-3 | **Étant donné** un 5ᵉ démasquage dans la même fenêtre, **alors** aucun second événement n'est créé. |
| CA-4 | **Étant donné** un événement ouvert, **lorsqu'**il est clos sans rapport complet, **alors** c'est refusé par champ ; avec rapport, il est clos et ne se modifie plus. |
| CA-T | Événements et seuils d'un tenant sont invisibles d'un autre ; les démasquages d'un tenant ne comptent pas pour un autre. |

Écran : `/administration/securite` (seuils, registre, fiche d'un événement), UI-51.

## Bilan ST-12 a (12 novembre 2026)
- Module `incident` : détection à chaque consultation consignée (`audit` publie `ConsultationConsignee` et le port `ActiviteConsultations`),
  seuils du tenant ou de la plateforme (`pci.securite.detection`), un événement ouvert par acteur et par fenêtre, six rubriques
  préremplies sans nom ni valeur d'identifiant, signalement par la notification `EVENEMENT_SECURITE` (MT-08), complément et clôture
  journalisés (MT-05) ; UI-51.
- Corrections en chemin : la validation des rubriques précède désormais tout accès au registre ; l'erreur globale « rubriques » est
  affichée dans la modale (aucun champ ne la portait) ; constructeur d'écriture inutilisé retiré de `SeuilsDetectionJpa`.
- Portes : backend `verify` vert (2 143 tests) ; frontend `verifier` vert (597 tests, 100 % des lignes) ; E2E `st12a-securite` et `ecrans`
  verts aux 4 largeurs.
- Non exécutés (cadence) : PIT/Stryker, tir JMeter `plans/st12a.jmx`.

---

# ST-12 b — SLI par tenant

## Récit
En tant qu'exploitante, je veux mesurer la disponibilité et les temps de réponse de chaque tenant et les comparer aux SLO, afin de
tenir les engagements de service tenant par tenant (ENF-008, ENF-009) et de repérer un tenant dégradé avant qu'il ne le signale.

## Règles vérifiables
1. Chaque requête HTTP est mesurée (`http.server.requests`) avec une étiquette `locataire` : l'identifiant du tenant du jeton,
   `plateforme` pour la console, `aucun` pour une requête anonyme ou refusée avant authentification. Aucune autre donnée de la requête
   (ni chemin concret, ni paramètre, ni sujet) : l'URI est le gabarit de la route.
2. Les histogrammes sont alignés sur les classes de SLO (150 ms, 300 ms, 500 ms, 1 s, 2 s, 5 s) pour calculer p95 et taux de réussite par
   tenant.
3. Les métriques sont exposées au format Prometheus (`/actuator/prometheus`) au seul jeton de plateforme muni de `plateforme.sli.lire`
   (refus par défaut : 401 sans jeton, 403 pour un jeton de tenant).
4. Les requêtes PromQL de comparaison aux SLO sont documentées dans `docs/performance/sli-slo-sla.md`.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** une requête d'un tenant, **alors** la série `http_server_requests_seconds_count` porte `locataire="<tenant>"` et le gabarit de route. |
| CA-2 | **Étant donné** un jeton de tenant ou aucun jeton, **alors** `/actuator/prometheus` est refusé (403, 401). |
| CA-3 | **Étant donné** un jeton de plateforme muni de `plateforme.sli.lire`, **alors** les métriques sont rendues, avec les seaux des SLO. |

## Bilan ST-12 b (12 novembre 2026)
- `ConventionRequetesParLocataire` étiquette `http.server.requests` par tenant (attribut posé par `ContexteJournalFiltre`), seaux alignés
  sur les SLO, `/actuator/prometheus` réservé à `plateforme.sli.lire` ; requêtes PromQL dans `docs/performance/sli-slo-sla.md`.
- Portes : backend `verify` vert (2 146 tests) ; contrôle sur la pile conteneurisée : 401 sans jeton, 403 jeton de tenant, séries
  `locataire="<tenant>"` rendues au jeton de plateforme ; E2E `mt01-locataires` vert.
- Hors logiciel (verdict initial) : billetterie P1–P4, tableau de bord et alertes de supervision (outil de l'exploitation).
