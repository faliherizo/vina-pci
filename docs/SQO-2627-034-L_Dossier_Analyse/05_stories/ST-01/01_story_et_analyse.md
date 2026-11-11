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

## Validation détaillée et découpage (11 novembre 2026)

Constats complémentaires, tranchés avant le code :
- **Trop large pour un seul incrément sûr** (3 modules, ADT et résultats). Découpage :
  **ST-01 (ce document) = flux ADT** (patient, séjour, mouvements) ; **ST-01 bis = résultats ORU^R01** (module `laboratoire`),
  à livrer avant ST-03 qui en dépend.
- **Authentification du connecteur** : le système source appelle l'API avec un jeton de **compte de service** du tenant
  (sujet inscrit dans `identite`, rôle portant `integration.recevoir`, MT-07) ; le tenant vient du jeton, jamais du message.
- **Configuration par connecteur, rien de figé** : code, système source (clé des correspondances MT-04), installation émettrice
  (MT-03), type d'identifiant du **dossier** et type d'identifiant **provincial** (codes de types du tenant, ST-13). Les codes
  HL7 de la table 0203 (`MR`, `JHN`) sont des constantes du **protocole**, pas des valeurs fonctionnelles.
- **Unités** : le code d'unité reçu (PV1-3.1) doit être celui d'une unité de l'installation du connecteur (MT-03) ; sinon
  exception — jamais de valeur par défaut.
- **Aucun message brut conservé** (renseignements de santé, ENF-021) : seuls l'en-tête (type, identifiant de contrôle MSH-10),
  le statut et le motif d'exception (sans donnée nominative) sont journalisés ; un message en exception est **renvoyé** par la
  source après correction (le même MSH-10 est alors retraité).
- **A08** : acquitté **sans effet** (la modification des renseignements démographiques sera traitée avec ST-10) ; **A40** :
  toujours en exception « fusion à valider » (règle 4 : jamais de fusion silencieuse).
- Persistance des nouveaux modules `integration` et `parcours` : **Spring Data JPA / Hibernate** (ADR 0009).

### Règles complémentaires vérifiables
6. Connecteur : code `[A-Z0-9][A-Z0-9_-]{0,29}` unique dans le tenant ; installation active du tenant ; types d'identifiant
   actifs du tenant ; désactivé, il refuse tout message (422).
7. A01 crée le séjour (numéro de visite PV1-19 unique dans l'installation) et le mouvement d'admission ; A02 ajoute un mouvement ;
   A03 clôt le séjour ; un séjour inconnu (A02, A03) ou déjà existant (A01) → exception.
8. Statuts d'un message : `TRAITE`, `SANS_EFFET` (A08), `EXCEPTION` (motif codé), et doublon acquitté sans retraitement.

### Critères ajoutés
| ID | Critère |
|---|---|
| CA-6 | **Étant donné** un A02 puis un A03 pour le séjour admis, **lorsqu'ils** sont traités, **alors** la chronologie du séjour montre l'admission, le transfert et la sortie. |
| CA-7 | **Étant donné** un A40, **lorsqu'il** est reçu, **alors** il est en exception `integration.fusion-a-valider` et aucun patient n'est modifié. |
| CA-8 | **Étant donné** un connecteur désactivé, **lorsqu'il** reçoit un message, **alors** la réponse est 422 et rien n'est enregistré. |

### Plan de tests (classes réelles)
| Critère | Unitaire | Intégration (PostgreSQL réel) | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-2, CA-6 | `AnalyseurHl7Test`, `RecevoirMessageTest`, `ParcoursDomaineTest`, `CommandesParcoursTest` | `IntegrationControllerTest` | `st01-adt.spec.ts` (`donnees/st01-messages.json`) | `plans/st01.jmx` (fin de semaine) : A01 + A03 par connecteur, `donnees/st01-messages.csv` |
| CA-3, CA-4, CA-7 | `RecevoirMessageTest` | `IntegrationControllerTest` (exception, ambiguïté, **annulation complète**) | `st01-adt.spec.ts` (exception dans l'écran) | — |
| CA-5, CA-T | contrats `IntegrationRepositoryContrat`, `SejourRepositoryContrat` (doublure **et** PostgreSQL) | `IntegrationControllerTest` (second tenant, même code de connecteur) | — | — |
| CA-8, règle 6 | `ConnecteurDomaineTest`, `CommandesConnecteurTest` (installation, types actifs du tenant) | `IntegrationControllerTest` (422, 409, 400) | — | — |
| Écran | `PageIntegration.test.tsx`, `IntegrationGatewayHttp.test.ts`, `mappeurIntegration.test.ts` | — | `ecrans.spec.ts` (4 largeurs) | — |

Permissions : `integration.lire`, `integration.administrer`, `integration.recevoir` (compte de service du moteur d'interface
seulement), `parcours.lire`. Atomicité du traitement : [ADR 0012](../../../adr/0012-unite-de-travail-pour-les-commandes-inter-modules.md).

Écran : `PageIntegration` (connecteurs en modale `<dialog>`, exceptions paginées) — maquettes
[UI-29](../../07_maquettes_UI/svg/UI-29_configuration_d_un_connecteur_et_des_mappings.svg) et UI-23.

Synthèse et ordre de traitement : [validation des analyses](../01_validation_analyses.md).
