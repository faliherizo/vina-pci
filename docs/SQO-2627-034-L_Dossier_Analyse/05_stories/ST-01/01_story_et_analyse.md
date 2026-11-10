# ST-01 — Recevoir les données des systèmes sources

| Épopée | Modules | Exigences |
|---|---|---|
| Socle & intégration | `integration`, `patient`, `parcours`, `laboratoire` | EF-011, EF-012, EF-018, ENF-021 |

## Récit
En tant que plateforme, je veux recevoir les données patient, séjour et résultat des systèmes sources afin de constituer un référentiel régional sans double saisie.

## Règles métier vérifiables
1. Le tenant d'un message est déterminé par le **connecteur** qui l'a reçu (route authentifiée), jamais par le contenu du message.
2. Idempotence : `(locataire_id, connecteur_id, identifiant_message)` est unique ; un doublon est acquitté sans retraitement.
3. Tout code source (unité, organisme, type de spécimen) est traduit par une `CORRESPONDANCE_CODE` du tenant ; code inconnu → exception, jamais de valeur par défaut.
4. Rapprochement d'identité par empreinte d'identifiant (numéro de dossier de l'installation, puis NAM) ; ambiguïté → exception, jamais de fusion silencieuse.
5. Un message corrigé crée une nouvelle version de la donnée ; l'ancienne reste consultable.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un message ADT^A01 valide reçu par le connecteur Clinibase CI du tenant A, **lorsque** il est traité, **alors** le séjour et le mouvement sont créés dans A avec leur provenance, et le message passe à `TRAITE`. |
| CA-2 | **Étant donné** le même message reçu une seconde fois, **lorsque** il est traité, **alors** aucune donnée n'est dupliquée et le message est acquitté. |
| CA-3 | **Étant donné** un message dont le code d'unité n'a pas de correspondance, **lorsque** il est traité, **alors** une `EXCEPTION_INTEGRATION` est créée, rien n'est enregistré, l'exception est visible dans UI-23. |
| CA-4 | **Étant donné** deux patients du tenant correspondent à l'identifiant reçu, **lorsque** le rapprochement est tenté, **alors** le message est mis en exception `patient.identite.ambigue`. |
| CA-5 | **Étant donné** un connecteur du tenant B, **lorsque** il reçoit un message portant des identifiants connus de A, **alors** aucune donnée de A n'est lue ni modifiée (MT-CA-1, MT-CA-4). |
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
| Verdict | **Prête après dépendances (MT-03, MT-04, ST-13)** |
| Constats | Ajouter ADT^A08 (mise à jour) et ADT^A40 (fusion) ; connecteur HL7 v2 générique derrière un port tant que ESV2 est inconnu (Q-07). |
| Tests E2E (données JSON) | Réception d'un message ADT simulé puis séjour visible dans la chronologie (`e2e/donnees/st01-messages.json`). |
| Tests de performance (JMeter, données CSV) | `perf/plans/integration.jmx` : débit de réception de messages (classe E1), CSV de messages. |

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).
