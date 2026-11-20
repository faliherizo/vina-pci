# MT-08 — Notifications et rétention

| Épopée | Modules | Exigences |
|---|---|---|
| Multi-tenant (gouvernance) | `notification` (nouveau), `alerte`, `integration` (événements publiés) ; rétention : MT-08 b | ENF-023, ENF-022, ST-05 CA-4, EF-006 |

## Découpage (12 novembre 2026)
- **MT-08 a — notifications par courriel** (cette fiche, rang 17) : complète ST-05 (CA-4 reporté) et prévient l'équipe d'intégration.
- **MT-08 b — rétention par catégorie** (rang 17 bis) : durées configurables par le tenant, aucune durée par défaut (Q-11). Constat :
  aucun contenu de message n'est conservé (seule la trace) et les journaux de preuve sont en ajout seul pour le rôle applicatif ; la
  purge exigera une fonction de base dédiée et ses propres décisions (ADR).

## Récit (MT-08 a)
En tant que conseillère PCI ou responsable de l'intégration, je veux être prévenue par courriel d'une alerte porteur ou d'un message
en exception, sans qu'aucun renseignement de santé ne quitte la plateforme, afin d'agir sans surveiller l'écran en continu.

## Règles métier vérifiables
1. **Types de notification** (stratégies du code) : `ALERTE_PORTEUR` (alerte émise, ST-05) et `MESSAGE_EN_EXCEPTION` (message
   d'intégration en exception, ST-01). Le tenant désigne, par type, de 0 à 20 adresses courriel (forme contrôlée) ; sans adresse, rien
   n'est préparé.
2. **Préparation** dans la transaction de l'événement : une notification par destinataire, en attente, avec un **lien** vers la vue
   concernée (`/alertes`, `/administration/integration`) ; aucune donnée de l'événement (patient, installation, contenu) n'y est copiée.
3. **Contenu** (ENF-022, CA-4 de ST-05) : sujet et corps traduits, génériques, **sans nom ni identifiant**, seulement le lien absolu
   (adresse de l'application configurée).
4. **Expédition** différée et planifiée, tenant par tenant : au plus 3 tentatives ; canal SMTP configuré par l'exploitation ; sans
   canal configuré, la notification passe en échec motivé (`canal-non-configure`), visible de l'administrateur.
5. Désigner les destinataires exige `notification.administrer` et est journalisé (MT-05) ; la boîte d'envoi se consulte paginée avec
   la même permission.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** une adresse désignée pour `ALERTE_PORTEUR`, **lorsqu'**une alerte est émise, **alors** une notification en attente est préparée pour cette adresse. |
| CA-2 | **Étant donné** un courriel expédié, **alors** il ne contient ni nom, ni numéro de dossier, ni NAM, seulement un lien (ST-05 CA-4). |
| CA-3 | **Étant donné** un message HL7 en exception, **alors** les adresses désignées pour `MESSAGE_EN_EXCEPTION` reçoivent une notification. |
| CA-4 | **Étant donné** un canal SMTP en panne, **alors** la notification est retentée au plus 3 fois, puis marquée en échec. |
| CA-T | Les destinataires et la boîte d'envoi d'un tenant sont invisibles d'un autre. |

## Grille OWASP
| Risque | Contrôle | Test |
|---|---|---|
| A01 | Permission `notification.administrer` ; RLS | `NotificationControllerTest` |
| A03 / injection d'en-tête | Adresses validées (aucun saut de ligne), sujet fixe traduit | `NotificationDomaineTest` |
| A09 / divulgation | Aucun renseignement de santé dans le courriel ni dans la boîte d'envoi | `RedactionNotificationTest` |

## Plan de tests
| Critère | Unitaire | Intégration (PostgreSQL réel) | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-3 | `CommandesNotificationTest` | `NotificationControllerTest` (exception HL7 réelle) | `mt08-notifications.spec.ts` (`donnees/mt08-notifications.json`) | `plans/mt08.jmx` |
| CA-2 | `RedactionNotificationTest` | `NotificationControllerTest` | — | — |
| CA-4 | `NotificationDomaineTest`, `CommandesNotificationTest` (expéditeur en échec) | — | — | — |
| CA-T | contrat `NotificationRepositoryContrat` (doublure **et** PostgreSQL) | `NotificationControllerTest` | — | — |

Écran : `/administration/notifications` (destinataires par type, boîte d'envoi), UI-46.

## Bilan MT-08 a (12 novembre 2026)
- Module `notification` (ADR 0014) : boîte d'envoi préparée dans la transaction de l'événement (`AlerteEmise`, `MessageEnException`),
  expédition planifiée tenant par tenant (`RepertoireLocatairesActifs` paginé, lot `FOR UPDATE SKIP LOCKED`), SMTP activé par
  `spring.mail.host` et `pci.notification.expediteur`, 3 tentatives au plus, « canal non configuré » sans reprise.
- Correctif trouvé en chemin : le port des tenants actifs était plafonné à 200 lignes (des tenants auraient été ignorés en silence) ;
  il est paginé.
- Portes : backend `verify` vert (1 960 tests, JaCoCo agrégé et par classe, ArchUnit, Checkstyle, OpenAPI régénéré) ; frontend
  `verifier` vert (535 tests, 100 % des lignes) ; E2E `mt08-notifications` et `ecrans` verts aux 4 largeurs (axe-core à 0).
- Non exécutés (cadence) : PIT/Stryker, tir JMeter `plans/mt08.jmx`. La suite E2E complète a tourné une fois (292 réussis).

---

# MT-08 b — Rétention par catégorie

## Récit
En tant qu'administratrice du tenant, je veux fixer combien de temps chaque catégorie de traces est conservée, et voir ce que la
plateforme a détruit, afin d'appliquer la politique de gouvernance de mon organisation (ENF-023, CT-10.15.02 b) sans intervention
de l'éditeur.

## Portée retenue (12 novembre 2026)
Les politiques de gouvernance du client ne sont pas fournies (C-13, Q-11) : **aucune durée par défaut**, rien n'est détruit tant que
le tenant n'a pas fixé la durée d'une catégorie. Les catégories sont des **stratégies du code** ; v1 couvre les traces techniques et de
preuve sans valeur clinique propre :

| Catégorie | Données | Date de référence | Durée permise (jours) |
|---|---|---|---|
| `TRACES_MESSAGES` | traces des messages HL7 **traités ou sans effet** (`integration.message`) ; une exception reste visible | réception | 30 à 3 650 |
| `NOTIFICATIONS` | notifications **envoyées ou en échec** (`notification.notification`) ; une notification en attente est gardée | préparation | 30 à 3 650 |
| `CONSULTATIONS_SENSIBLES` | journal des démasquages et exports nominatifs (`audit.consultation_sensible`) | consultation | 365 à 3 650 |

Hors portée v1, en attente de Q-11 : dossiers cliniques (patients, cas, séjours, événements) et journal de configuration (chaîné :
une purge exige une ancre de chaîne, à décider avec MT-09).

## Règles métier vérifiables
1. Le tenant fixe ou retire la durée de chaque catégorie, dans les bornes du tableau ; sans durée, la catégorie n'est jamais purgée.
2. La purge planifiée détruit, par tenant et par catégorie, les lignes **antérieures à maintenant − durée**, par lots bornés, sous la
   RLS du tenant ; le rôle applicatif n'a toujours **aucun** `DELETE` : seule une fonction de base dédiée, à liste blanche, détruit.
3. Chaque purge non vide est **consignée** (catégorie, date limite, nombre détruit, moment), en ajout seul ; le registre se consulte
   paginé (purge vérifiable).
4. Fixer les durées exige `retention.administrer` et est journalisé (MT-05).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** une durée de 30 jours pour `TRACES_MESSAGES`, **lorsque** la purge passe, **alors** les traces traitées de plus de 30 jours sont détruites, les récentes et les exceptions restent. |
| CA-2 | **Étant donné** une catégorie sans durée, **alors** rien n'en est détruit. |
| CA-3 | **Étant donné** une purge non vide, **alors** le registre montre la catégorie, la date limite et le nombre détruit. |
| CA-4 | **Étant donné** une durée hors bornes (ex. 10 jours pour `CONSULTATIONS_SENSIBLES`), **alors** elle est refusée sur son champ. |
| CA-T | La purge d'un tenant ne détruit rien d'un autre ; politiques et registre sont isolés. |

## Grille OWASP
| Risque | Contrôle | Test |
|---|---|---|
| A01 | `retention.administrer` ; fonction de purge vérifiant le tenant de la transaction | `RetentionControllerTest`, `PurgeAdaptateurTest` |
| A03 | Catégorie en liste blanche dans la fonction (aucun SQL dynamique) | `PurgeAdaptateurTest` (catégorie inconnue refusée) |
| A09 | Registre des purges en ajout seul | `RetentionControllerTest` |

## Plan de tests
| Critère | Unitaire | Intégration (PostgreSQL réel) | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-2 | `CommandesRetentionTest` | `PurgeAdaptateurTest` (lignes antidatées) | — | `plans/mt08b.jmx` |
| CA-3 | `CommandesRetentionTest` | `RetentionControllerTest` | `mt08b-retention.spec.ts` | — |
| CA-4 | `RetentionDomaineTest` | `RetentionControllerTest` | `mt08b-retention.spec.ts` (`donnees/mt08b-retention.json`) | — |
| CA-T | contrats `DureesRetentionRepositoryContrat`, `RegistrePurgesContrat` | `PurgeAdaptateurTest` | — | — |

Écran : `/administration/retention` (durées par catégorie, registre des purges), UI-47. Décision : ADR 0015.

## Bilan MT-08 b (12 novembre 2026)
- Module `retention` (ADR 0015) : durées par catégorie fixées par le tenant (`DureesRetention`, aucune par défaut), purge planifiée
  (`pci.retention.intervalle`, une heure) tenant par tenant, destruction par la seule fonction `retention.purger` (liste blanche,
  tenant de la transaction exigé, lot de 1 à 5 000, états terminés seulement), registre `retention.purge` en ajout seul.
- Le préfixe `Politique…` étant réservé au paquet `domaine.politique` (`ResidenceTest`), les classes sont nommées `Durees…`.
- Portes : backend `verify` vert (1 995 tests) ; frontend `verifier` vert (543 tests, 100 % des lignes) ; E2E `mt08b-retention`,
  `mt08-notifications` et `ecrans` verts aux 4 largeurs.
- Non exécutés (cadence) : PIT/Stryker, tir JMeter `plans/mt08b.jmx`.

# MT-08 c — Conservation par famille, archivage et disposition tracés (addenda 01, A-4)

## Validation au regard du besoin
A-4 exige de paramétrer et d'appliquer conservation, **archivage** et **disposition** selon le calendrier de Santé Québec, en
distinguant **données cliniques**, **surveillance PCI**, **administratives** et **journaux d'audit**, avec la traçabilité de toute
opération. Le calendrier lui-même n'est pas transmis (Q-53) : les durées restent des données du tenant, sans valeur par défaut.

## Règles vérifiables
1. Chaque catégorie de conservation appartient à une **famille** (clinique, surveillance PCI, administrative, audit) ; les catégories de
   MT-08 b sont rattachées (traces de messages, notifications : administrative ; consultations sensibles : audit) et de nouvelles
   catégories couvrent les dossiers cliniques (séjours, résultats) et la surveillance (cas clos, éclosions closes).
2. Par catégorie, le tenant fixe une **durée active** puis, au choix, une **durée d'archivage** : au terme de la durée active, les
   données passent à l'**archive** (hors des écrans courants, consultables par une permission distincte) ; au terme de l'archivage,
   elles sont **disposées** (détruites).
3. Toute opération d'archivage ou de disposition est **consignée** (catégorie, famille, période visée, volume, moment, acteur ou
   tâche planifiée), en ajout seul, et exportable (preuve).
4. Une disposition de données cliniques ou de surveillance exige une **approbation** préalable par une autre personne (comme MT-09 b).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** des durées fixées pour une catégorie clinique, **lorsque** la tâche passe, **alors** les données échues sont archivées et l'opération consignée. |
| CA-2 | **Étant donné** une disposition clinique demandée, **alors** elle n'est exécutée qu'après approbation d'une autre personne. |
| CA-3 | **Étant donné** le registre, **alors** chaque archivage et chaque disposition y figure avec sa famille et son volume. |

## Version de base de MT-08 c (20 novembre 2026) — conception (ADR 0031)
- **Familles** (stratégies du code) : `TRACES_MESSAGES`, `NOTIFICATIONS` → administrative ; `CONSULTATIONS_SENSIBLES` → audit ;
  **`SEJOURS_CLOS`** (nouvelle, séjours sortis et leurs mouvements, date de référence : sortie, 365 à 36 500 jours) → clinique. Les
  catégories surveillance (cas, éclosions closes) et résultats de laboratoire viendront avec le calendrier (Q-53) : une branche de
  fonction chacune.
- **Durées** : durée active (MT-08 b) et **durée d'archivage** facultative (30 à 36 500 jours). Au terme de la durée active, la tâche
  planifiée archive (famille clinique ou surveillance : toujours ; autres : si une durée d'archivage est fixée, sinon destruction
  directe comme MT-08 b). Au terme de l'archivage : destruction automatique (administrative, audit) ou **demande de disposition**
  approuvée par une autre personne (clinique, surveillance).
- **Archive** : `archive.document` (famille, catégorie, identifiant source, date de référence, archivé le, contenu JSONB), RLS forcée ;
  liste paginée et document par `retention.archives.lire` (nouvelle permission).
- **Disposition** : `POST /api/v1/retention/dispositions` (catégorie) puis approbation `POST …/{id}/approbation` par une autre personne
  (`retention.administrer`) ; l'approbation exécute la destruction des archives échues de la catégorie et la consigne.
- **Registre** : opération (`ARCHIVAGE`, `DESTRUCTION`, `DISPOSITION`), famille et acteur (`tache-planifiee` ou sujet) ajoutés.

## Bilan MT-08 c (20 novembre 2026, version de base, ADR 0031)
- `retention` : familles (`FamilleConservation`, protégée = clinique, surveillance), nouvelle catégorie `SEJOURS_CLOS` (clinique),
  durées d'archivage (colonne `archivages`), tâche planifiée qui archive (famille protégée ou durée d'archivage fixée) ou détruit, puis
  détruit les archives administratives et d'audit échues ; demande de disposition et approbation par une autre personne
  (`Disposition`, refus du demandeur, approbation unique, destruction par lots bornés) ; registre étendu (opération, acteur).
- Base de données : schéma `archive` (`archive.document`, JSONB, RLS forcée, lecture seule pour le rôle applicatif), fonctions
  `retention.archiver` et `retention.disposer` (liste blanche, tenant de la transaction, lot borné, `SECURITY DEFINER`), table
  `retention.disposition` (approbateur différent du demandeur, contrainte en base).
- API : `GET|POST /api/v1/retention/dispositions`, `POST …/{id}/approbation`, `GET /api/v1/retention/archives[/{id}]`
  (`retention.archives.lire`, nouvelle permission) ; politique avec `archivages` et familles.
- Client : durées par famille (UI-47), section « Dispositions » avec confirmations en modale, registre avec opération et auteur, page
  « Archives » (UI-64) avec contenu en lecture seule.
- Écarts assumés : catégories surveillance (cas, éclosions closes) et résultats de laboratoire reportées (calendrier Q-53 ; une branche
  de fonction chacune) ; consultation d'une archive non consignée au journal de consultation (le contenu n'expose aucune valeur
  d'identifiant ; à décider avec Q-53) ; aucune restauration d'archive ; les statistiques ne voient plus les séjours archivés (durée
  active à choisir en conséquence, rappelée à l'écran).

| Porte (MT-08 c) | Résultat |
|---|---|
| Backend `verify` | **Vert** : 2 741 tests, 0 échec ; couverture agrégée 99,96 % lignes, 97,34 % branches ; seuils par classe et 100 % domaine tenus ; OpenAPI régénéré |
| Frontend `verifier` | **Vert** : 819 tests ; 100 % lignes, 98,76 % branches ; seuils par fichier atteints |
| E2E `mt08b-retention`, `mt08c-archivage`, `ecrans` (quatre largeurs, un seul travailleur) | **156/156** (154 au premier passage, 2 dépassements de délai d'axe-core à 1 680 px rejoués verts ; poste saturé par d'autres projets, charge moyenne > 500) |
| Suite E2E complète, PIT, Stryker, JMeter | **Non exécutés** (cadence : nuit ou fin de semaine) |
