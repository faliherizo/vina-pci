# ST-15 — Réception HL7 par MLLP

| Épopée | Modules | Exigences |
|---|---|---|
| Interopérabilité | `integration` (infrastructure), client (`integration`) | B.7.1, B.7.18 (rapport des échecs), B.10.5 (chiffrement en transit), B.11.2 (TCP/IP), ENF-021 ; Q-51, Q-69, Q-66 (ouvertes) |

## Récit
En tant qu'équipe d'intégration de l'établissement, je veux que le moteur d'interface envoie les messages ADT et ORU à la plateforme
par une connexion **TCP/IP MLLP**, comme à ses autres destinataires, et reçoive pour chacun un **accusé HL7** qui lui dit si le
message est accepté, en erreur ou rejeté, afin de ne pas maintenir un transport HTTPS particulier.

## Validation au regard du besoin
- **B.7.1** (obligatoire) : HL7 v2.3 ou plus — déjà reçu (ST-01, ST-01 bis) — et « la communication **socket TCP/IP avec le protocole
  MLLP** est également **privilégiée** ». Aujourd'hui, la réception est une route HTTPS authentifiée par jeton
  (`POST /api/v1/integration/connecteurs/{code}/messages`) ; l'ADR de ST-01 prévoyait « un adaptateur MLLP derrière le même cas
  d'utilisation ». Réponse proposée à la grille : « engagement au développement » (04_reponses_proposees_conformite, B.7.1).
- Réutilisation : `RecevoirMessageGestionnaire` (connecteur actif du tenant, analyse, idempotence MSH-10, application atomique ou
  exception à motif stable, trace sans contenu) ne dépend d'aucun contexte HTTP : il reçoit le tenant en paramètre. Les lots de
  migration (ADR 0023) le réutilisent déjà. **Aucune règle métier n'est dupliquée** : MLLP n'est qu'un second transport.
- **ADR 0004** : le tenant ne vient jamais d'un en-tête ni du contenu du message. Sans jeton, il est fixé par la **configuration de
  l'écouteur** (port → tenant + connecteur), décidée par l'exploitant ([ADR 0030](../../../adr/0030-reception-hl7-par-mllp.md)).
- **B.10.5**, **ENF-021** : chiffrement en transit, aucun contenu de message dans un journal.
- **Q-51** (transport et accusé ESV2), **Q-69** (CHSLD et cliniques par les mêmes connecteurs : nombre d'écouteurs), **Q-66** (relance
  des transactions en échec, B.7.18) : ouvertes ; la version de base les rend paramétrables sans les trancher.

## Hypothèses
| ID | Hypothèse | Question |
|---|---|---|
| H-1 | Le moteur d'interface de l'établissement ouvre la connexion (la plateforme écoute), garde une connexion persistante et envoie les messages **un par un**, en attendant l'accusé avant le suivant (mode d'accusé « original », MSH-15/16 vides). | Q-51 |
| H-2 | Un **écouteur par connecteur** (un port par flux : six hôpitaux pour l'ADT, plus le SIL-P pour les ORU) ; les CHSLD passent par les connecteurs de leur hôpital de rattachement s'ils partagent son système source. | Q-69 |
| H-3 | **TLS** (1.2 ou 1.3) avec certificat serveur de l'organisme ; authentification mutuelle (certificat client du moteur) activable. MLLP en clair accepté seulement sur décision explicite de l'exploitant, avec une liste d'adresses autorisées. | Q-51 |
| H-4 | Relance (B.7.18) : par le moteur d'interface, qui conserve le message en erreur ; la plateforme ne conserve aucun contenu (ENF-021). Un message corrigé et renvoyé avec le même MSH-10 est retraité (l'idempotence ne retient que les messages appliqués ou sans effet). | Q-66 |
| H-5 | Jeu de caractères : celui de MSH-18 s'il est `UNICODE UTF-8` ou `8859/1`, sinon ISO-8859-1 par défaut de l'écouteur (paramétrable). | Q-51 |

## Règles vérifiables
1. **Trame MLLP** : `0x0B` + message + `0x1C 0x0D`. Les octets reçus avant `0x0B` sont ignorés ; une trame peut arriver en plusieurs
   lectures TCP et plusieurs trames peuvent se suivre sur une même connexion ; les messages d'une connexion sont traités **dans l'ordre
   de réception, un à la fois** (l'ordre des ADT est significatif).
2. **Écouteur** : configuré par l'exploitant (propriétés de l'installation, jamais par le tenant) — port, tenant (UUID), code du
   connecteur, TLS, authentification mutuelle, adresses autorisées (CIDR), jeu de caractères par défaut. Au démarrage, une configuration
   incohérente (port en double, tenant absent, ni TLS ni adresses autorisées) **empêche le démarrage** avec un message explicite.
3. **Admission d'une connexion** : adresse hors de la liste autorisée (si la liste est non vide) ou poignée de main TLS en échec →
   connexion fermée sans rien lire ; plafond de connexions simultanées par écouteur (défaut 4) ; inactivité (défaut 10 min) → fermeture.
4. **Traitement** : chaque message est remis à `RecevoirMessageGestionnaire` avec le tenant et le code du connecteur de l'écouteur ; le
   tenant doit être **inscrit et actif** (`RegistreLocataires`) et le module `integration` actif pour lui (`ModulesInactifs`, ADR 0019).
5. **Accusé** (mode original, version de MSH-12 renvoyée) : `MSH` (MSH-3/4 et MSH-5/6 inversés, MSH-9 `ACK^<événement>^ACK`, MSH-10
   nouvel identifiant par `GenerateurIdentifiant`, MSH-11 et MSH-12 repris), `MSA` (MSA-1, MSA-2 = MSH-10 reçu), `ERR` si erreur.
   | Issue | MSA-1 | Effet | Équivalent HTTPS |
   |---|---|---|---|
   | `TRAITE`, `SANS_EFFET`, doublon déjà traité | **AA** | appliqué ou acquitté | 200 |
   | `EXCEPTION` (motif stable, visible dans UI-23) | **AE** | journalisé, ne pas renvoyer tel quel ; ERR porte le motif | 200 + statut |
   | Illisible (MSH, MSH-9, MSH-10, PID ou PV1 manquants ou malformés) | **AR** | rien n'est journalisé | 400 |
   | Connecteur introuvable ou désactivé, tenant inactif, module inactif | **AR** | rien n'est journalisé | 404 / 422 / 401 |
   | Erreur technique (transaction annulée, base indisponible) | **AR** | rien n'est appliqué ; le moteur renvoie | 500 |
   Un message dont MSH-10 n'est pas lisible reçoit un AR dont MSA-2 est vide. L'ERR porte le **code stable** (ex.
   `integration.unite-inconnue`) — jamais une valeur du message ni un identifiant de patient.
6. **Taille** : une trame dépassant la taille maximale (défaut 1 Mio) reçoit un AR (`integration.message.trop-volumineux`) et la
   connexion est fermée (la fin de trame n'est plus fiable).
7. **Délai** : l'accusé part dans le délai de réception de ST-01 (p95 ≤ 500 ms) ; il est toujours envoyé avant la lecture du message
   suivant de la connexion.
8. **Journalisation** (normes §3.4) : ouverture et fermeture de connexion (écouteur, adresse du pair), issue par message (statut, MSH-10
   haché, durée) — **jamais le contenu**, ni un identifiant ou un nom de patient ; métriques par écouteur (messages AA/AE/AR,
   connexions actives) exposées à `/actuator/prometheus` (SLI). Les exceptions restent visibles dans UI-23 comme pour HTTPS (B.7.18).
9. **Arrêt** : à l'arrêt de l'application, les écouteurs cessent d'accepter, terminent le message en cours (accusé compris, délai borné
   à 10 s) puis ferment.
10. **Coexistence** : la réception HTTPS reste disponible (lots de migration, sources qui la préfèrent) ; un même connecteur peut
    recevoir par les deux transports, l'idempotence par MSH-10 s'appliquant à l'ensemble.
11. **Consultation** : l'écran Intégration (UI-23 ou voisin) affiche, pour chaque connecteur, ses écouteurs (port, TLS, mutuel, à
    l'écoute ou non, connexions actives, dernier message reçu) — lecture seule, `integration.lire`.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un écouteur du connecteur CLINIBASE-HULL, **lorsque** un client TCP envoie un A01 en trame MLLP, **alors** il reçoit un ACK `AA` dont MSA-2 vaut le MSH-10 envoyé, et le séjour est créé dans le tenant de l'écouteur. |
| CA-2 | **Étant donné** un A01 dont l'unité est inconnue, **lorsque** il est envoyé, **alors** l'accusé est `AE` avec le code `integration.unite-inconnue` et le message figure dans les exceptions (UI-23). |
| CA-3 | **Étant donné** une trame contenant un texte qui n'est pas un message HL7, **lorsque** elle est envoyée, **alors** l'accusé est `AR` et rien n'est journalisé dans les messages du connecteur. |
| CA-4 | **Étant donné** trois messages envoyés à la suite sur une même connexion, dont un découpé en deux écritures TCP, **alors** trois accusés reviennent dans l'ordre d'envoi et les mouvements sont appliqués dans cet ordre. |
| CA-5 | **Étant donné** le même message renvoyé (même MSH-10), **alors** l'accusé est `AA` et rien n'est appliqué deux fois. |
| CA-6 | **Étant donné** un connecteur désactivé, **lorsque** un message arrive sur son écouteur, **alors** l'accusé est `AR`. |
| CA-7 | **Étant donné** un écouteur TLS à authentification mutuelle, **lorsque** un client sans certificat reconnu se connecte, **alors** la connexion échoue avant tout échange applicatif ; avec le certificat, CA-1 est obtenu. |
| CA-8 | **Étant donné** une liste d'adresses autorisées qui exclut le client, **lorsque** il se connecte, **alors** la connexion est fermée sans accusé. |
| CA-9 | **Étant donné** une trame de 2 Mio pour un maximum de 1 Mio, **alors** l'accusé est `AR` (`integration.message.trop-volumineux`) et la connexion est fermée. |
| CA-T | **Étant donné** deux écouteurs rattachés à deux tenants et des connecteurs de **même code** dans chacun, **lorsque** un A01 arrive sur l'écouteur du tenant B, **alors** il est appliqué dans B seulement ; un MSH-5/MSH-6 désignant A n'y change rien. |

## Conception ([ADR 0030](../../../adr/0030-reception-hl7-par-mllp.md))

### Domaine et application (`integration`)
- `domaine/service/AccuseHl7` (pur, sans E/S) : construit l'accusé à partir de l'en-tête reçu (ou de son absence), de l'issue et de
  l'identifiant de contrôle fourni ; échappement des séparateurs de MSH-1/MSH-2 reçus.
- `domaine/valeur/IssueReception` (scellée : `Acceptee`, `EnErreur(motif)`, `Rejetee(motif)`) ; `domaine/valeur/CodeAccuse`
  (`AA`, `AE`, `AR` — codes du protocole HL7, table 0008, pas des valeurs fonctionnelles).
- `application/commande/gestionnaire/ReceptionTransportGestionnaire` : enveloppe `RecevoirMessageGestionnaire` pour un transport sans
  jeton — contrôle du tenant actif et du module actif, traduction des refus (`ConnecteurIntrouvable`, `ConnecteurDesactive`,
  `ValidationEchouee` d'analyse, erreurs techniques) en `IssueReception` ; ne connaît ni socket ni MLLP.
- `RecevoirMessageGestionnaire` **inchangé** ; `ReceptionVue` suffit (statut, motif, doublon).

### Infrastructure (`integration/infrastructure/mllp/…`)
- `proprietes/ProprietesMllp` (`pci.integration.mllp.ecouteurs[]` : `port`, `locataire`, `connecteur`, `tls.actif`, `tls.magasin-cles`,
  `tls.magasin-confiance`, `tls.mutuel`, `adresses-autorisees`, `jeu-caracteres` ; communs : `taille-maximale`, `inactivite`,
  `connexions-maximales`, `delai-arret`) ; validation au démarrage (règle 2) ; mots de passe des magasins par variables
  d'environnement, jamais dans le dépôt.
- `mllp/adaptateur/EcouteurMllpAdaptateur` (`SmartLifecycle`) : `ServerSocket` ou `SSLServerSocket` par écouteur, un **fil virtuel**
  (Java 25) par connexion, file séquentielle par connexion (règle 1) ; `mllp/adaptateur/LecteurTrameMllp` (machine à états des octets,
  taille maximale) ; `mllp/adaptateur/FiltreAdresses` (CIDR IPv4/IPv6) ; `mllp/adaptateur/CodageMessage` (règle H-5).
- Transaction : chaque message s'exécute dans l'unité de travail existante (`UniteDeTravail`), qui applique `PorteeLocataire` ; aucune
  transaction ne couvre l'attente réseau.
- `config/ConfigurationMllp` (`@ConditionalOnBooleanProperty("pci.integration.mllp.actif")`, désactivée par défaut et en test hors des
  tests MLLP) ; `ContexteJournal` renseigné (tenant, connecteur, corrélation) pour chaque message.
- Indicateur de santé `mllp` (écouteurs à l'écoute) **sans détail** sur la route publique `/actuator/health` ; métriques Micrometer.
- Lecture pour l'écran : port `application/port/EtatEcouteurs` (implémenté par l'adaptateur), requête `ListerEcouteurs`,
  `GET /api/v1/integration/ecouteurs` (`integration.lire`), filtré sur le tenant du jeton.
- Exploitation : port d'écoute exposé par l'image de l'API (2575, port MLLP usuel ; pile locale : à choisir hors des ports pris, ex.
  25751) ; `docker-compose.yml` et guide d'installation dédiée (ADR 0024) mis à jour par la story — **hors du présent travail
  documentaire**.

### Client
- `integration/ui/composant/TableauEcouteurs` dans `PageIntegration` (règle 11) ; libellés fr-CA / en-CA ; aucune modale (lecture
  seule). Maquette : UI-67 (numéro à confirmer selon ST-14).

## Sécurité (grille OWASP)
| Menace | Mesure |
|---|---|
| Usurpation du tenant (A01) | Tenant fixé par l'écouteur, jamais par MSH-4/5/6 (CA-T) ; contrôle du tenant actif à chaque message. |
| Écoute ou altération en transit (A02) | TLS 1.2+ par défaut, suites de chiffrement de la JVM durcies ; mutuel activable (CA-7). |
| Accès non autorisé au port (A05, A07) | Liste d'adresses, plafond de connexions, démarrage refusé sans TLS ni liste (règle 2). |
| Déni de service (A04) | Taille maximale de trame, inactivité, connexions plafonnées, traitement séquentiel par connexion. |
| Fuite de renseignements de santé (A09) | Aucun contenu dans les journaux, MSH-10 haché, ERR limité aux codes stables (règles 5, 8). |
| Injection dans l'accusé | Valeurs reprises de MSH (applications, établissements) bornées et échappées ; aucun texte libre du message renvoyé. |

## Tests
- Unitaires (domaine, 100 %) : `AccuseHl7` (AA/AE/AR, MSA-2 absent, séparateurs non standard, versions 2.3 à 2.6), `IssueReception` ;
  `LecteurTrameMllp` (trame en plusieurs lectures, trames consécutives, octets parasites, taille maximale, fin de flux en cours de
  trame), `FiltreAdresses`, `CodageMessage`, validation de `ProprietesMllp`.
- Application : `ReceptionTransportGestionnaire` avec doublures (chaque refus → issue attendue).
- Intégration **avec un vrai socket** (Testcontainers PostgreSQL 17, rôle applicatif réel) : écouteur sur port éphémère (`port: 0`),
  client `Socket` du test — CA-1 à CA-6, CA-8, CA-9, CA-T ; TLS et mutuel (CA-7) avec un magasin de clés **généré au lancement de la
  suite** (`keytool` du JDK, répertoire temporaire), jamais versionné ; arrêt propre (règle 9).
- **Parité de transport** : une table de cas (A01 appliqué, unité inconnue, illisible, doublon, connecteur désactivé) rejouée en HTTPS
  et en MLLP, mêmes effets en base et issues correspondantes (règle 5).
- Architecture : `java.net`/`javax.net` confinés à `integration.infrastructure.mllp` (règle ArchUnit ajoutée).
- E2E : `st15-mllp.spec.ts` — un client TCP Node (`net.connect`) envoie un A01 à la pile conteneurisée, puis l'écran Intégration montre
  le séjour et l'écouteur ; `ecrans.spec.ts` pour l'écran Intégration modifié.
- JMeter `st15` : 50 messages/s soutenus sur une connexion (échantillonneur TCP de JMeter, trame MLLP) ; p95 de l'accusé ≤ 500 ms.

## Questions client
Q-51 (transport, accusé, version), Q-69 (nombre d'écouteurs), Q-66 (relance), et nouvelle question proposée : « Le moteur d'interface
de SQO exige-t-il le **mode d'accusé amélioré** (accusé de réception CA/CE/CR puis accusé applicatif) ou le mode original (AA/AE/AR) ?
Retient-il un message en `AE` pour relance, ou le considère-t-il comme livré ? »

## Bilan ST-15 (20 novembre 2026) — version de base
- **Réception** : `ReceptionTransportGestionnaire` contrôle à chaque message le tenant (inscrit et actif) et le module `integration`,
  puis délègue à la réception de ST-01, inchangée ; l'issue devient un accusé HL7 en mode original (`AccuseHl7`, domaine pur) :
  AA (appliqué, sans effet, doublon), AE (exception, motif stable en MSA-3 et, dès la version 2.5, en ERR-3), AR (illisible, connecteur
  ou tenant refusé, trame trop volumineuse, erreur technique). Les valeurs reprises de MSH sont débarrassées des séparateurs et bornées.
- **Transport** (`integration.infrastructure.mllp`) : un écouteur par connecteur (`pci.integration.mllp.ecouteurs[]`, aucun par défaut),
  sockets du JDK, un fil virtuel par connexion, messages traités un à un dans l'ordre, TLS 1.2/1.3 et authentification mutuelle,
  adresses autorisées en CIDR (littéraux seulement, aucun DNS), plafond de connexions, inactivité, taille maximale, arrêt qui termine le
  message en cours ; jeu de caractères de MSH-18 (H-5). Journal sans contenu : code d'accusé, durée, MSH-10 haché ; métriques
  `pci.mllp.messages` et `pci.mllp.connexions`. Règle ArchUnit : sockets et `javax.net` confinés à ce paquet.
- **Consultation** : `GET /api/v1/integration/ecouteurs` (`integration.lire`, tenant du jeton) ; section « Écouteurs MLLP » de l'écran
  Intégration (UI-67), lecture seule.
- **Exploitation** : la pile Docker déclare un écouteur de démonstration (tenant local, connecteur `E2E-MLLP`) en clair restreint aux
  réseaux privés, port publié 25751 ; une installation réelle déclare des écouteurs TLS (magasins et mots de passe par l'environnement).
- **Écarts à la fiche** : pas d'indicateur de santé `mllp` (métriques seulement) ; une section `tls` explicite est exigée pour chaque
  écouteur (« TLS par défaut » se traduit par un refus de démarrer sans magasin, plutôt que par une valeur implicite).
- **Tests** : domaine `AccuseHl7Test` (versions, neutralisation) ; application `ReceptionTransportTest` (chaque issue) ; vrais sockets sur
  ports éphémères `EcouteurMllpAdaptateurTest` (CA-1, CA-3 à CA-9, CA-T, TLS simple et mutuel avec magasins générés par `keytool`,
  plafond, inactivité, arrêt pendant un message, échecs de démarrage) ; `ReceptionMllpIntegrationTest` sur PostgreSQL réel (CA-1,
  écouteurs filtrés par tenant) ; E2E `st15-mllp.spec.ts` (client TCP Node contre la pile conteneurisée).
- **Portes** : backend `verify` vert (2 923 tests, 99,95 % lignes / 97,41 % branches, chaque classe MLLP à 100 % des lignes, OpenAPI
  régénéré) ; frontend `verifier` vert (869 tests, 100 % / 98,81 %) ; E2E `st15-mllp`, `st01-adt` et l'écran Intégration de `ecrans`
  aux 4 largeurs : verts (4 dépassements de délai sous une charge machine de ~500, rejoués et réussis).
- **Non exécutés (cadence)** : PIT/Stryker, suite E2E complète, tir JMeter `perf/plans/st15.jmx` (échantillonneur Groovy en trame
  MLLP ; exige un écouteur déclaré pour le tenant mesuré).
- **Questions client** maintenues : Q-51 (transport, accusé, version ; mode amélioré), Q-69 (nombre d'écouteurs), Q-66 (relance).

### Corrections après la revue d'architecture (20 novembre 2026)
- **Bloquant corrigé** : une suite d'octets `0x1C` non suivis de `0x0D` échappait à la taille maximale (croissance sans borne, arrêt de la
  JVM par `ExitOnOutOfMemoryError`) ; la taille est vérifiée à chaque octet conservé, test `doitSignalerUneTrameTropVolumineuseFaiteDe0x1C`.
- Bornes ajoutées contre l'occupation des places : délai de poignée de main TLS (10 s) et durée maximale d'une trame (30 s), en plus de
  l'inactivité ; lecture tamponnée ; avertissement de refus limité à un par minute ; erreur d'acceptation persistante espacée.
- Journal : une erreur technique n'est journalisée que par sa classe (règle 8) ; la fermeture de connexion est journalisée.
- Démarrage : jeu de caractères inconnu, taille, inactivité, plafond, délais nuls ou négatifs refusés avec un message explicite.
- Arrêt : le message lu est marqué en traitement dès sa lecture ; aucune admission après l'arrêt demandé ; test d'arrêt synchronisé par
  barrières (`CountDownLatch`) plutôt que par des attentes.
- Pile Docker : écouteur de démonstration publié sur `127.0.0.1` seulement.
- Tests : 401 et 403 de `GET /api/v1/integration/ecouteurs` ; règle de libellé du chiffrement déplacée dans `domaine/regle` du client.
- Écarts consignés : `ReceptionTransportGestionnaire.traiter` rend une vue (l'accusé), comme `RecevoirMessageGestionnaire` de ST-01
  (écart à l'ADR 0003 hérité : le transport exige une réponse synchrone) ; codes d'accusé et de connecteur transmis en texte dans les vues ;
  classes techniques du transport directement dans `integration.infrastructure.mllp` (comme `analytique.infrastructure.export.pdf`),
  seul l'adaptateur résidant dans `mllp.adaptateur`. Limites TLS (lien certificat ↔ connecteur, TLS simple) : ADR 0030.
- Portes après corrections : backend `verify` vert (2 935 tests, 99,93 % lignes / 97,31 % branches, chaque classe au seuil) ; frontend
  `verifier` vert (872 tests, 100 % / 98,81 %) ; E2E
  `st15-mllp`, `st01-adt` et l'écran Intégration de `ecrans` aux 4 largeurs, un seul fil : 28 réussis ; port MLLP de la pile publié sur
  `127.0.0.1` vérifié (`docker port`).
