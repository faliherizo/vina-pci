# ADR 0050 — Reprise du système maison par gabarit CSV ou description des colonnes, dans le module `integration`, par des ports publiés des modules propriétaires

- **Statut :** Accepté (5 décembre 2026), sous réserve des réponses à Q-104 et Q-105 · **Stories :** [ST-47](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-47/01_story_et_analyse.md) (portages),
  [ST-48](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-48/01_story_et_analyse.md) (précautions),
  [ST-49](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-49/01_story_et_analyse.md) (cas de surveillance),
  [ST-50](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-50/01_story_et_analyse.md) (éclosions)
- **S'appuie sur :** [ADR 0002](0002-ddd-clean-architecture-paquets.md) (paquets), [ADR 0005](0005-configuration-dynamique-par-catalogues.md)
  (aucune référence figée), [ADR 0009](0009-spring-data-jpa-pour-les-nouveaux-adaptateurs.md) (JPA),
  [ADR 0023](0023-lots-de-migration-hl7.md) (lots de migration), [ADR 0039](0039-persistance-portable-entre-sgbd.md)
  (schéma portable)

## Contexte
La réponse C-28 (addenda 02) annonce un fichier CSV pour reprendre le système maison « Service de protection des infections », dont
les colonnes ne sont pas connues (Q-85). Les données reprises n'appartiennent pas au module `integration` : un portage appartient à
`alerte`, un cas à `surveillance`, une éclosion à `eclosion`, une précaution à `precaution`. Les admissions, elles, sont reprises
par rejeu de messages ADT dans la réception (ADR 0023, ST-29), ce qui n'a pas d'équivalent HL7 pour un portage.

## Options
1. **Nouveau module `reprise`** : un contexte de plus (paquets, frontières ESLint, changelog, sécurité), alors que les lots de
   migration, la lecture CSV (`LectureCsv`) et la permission `integration.migrer` existent déjà dans `integration`. Écartée.
2. **Chargement dans chaque module propriétaire** (`alerte` lit lui-même son CSV) : la lecture CSV, la description des colonnes et le
   rapport seraient dupliqués dans quatre modules, et `alerte` ne peut pas importer le domaine d'`integration` (règle 5). Écartée.
3. **Reprise dans `integration`, écriture par un port publié du module propriétaire.** Retenue.

## Décision
- **`integration` lit, rapproche et rend compte** : description des colonnes (`DescriptionReprise`, gabarit publié
  `GABARIT_PORTAGES`), lecture (`LecturePortagesRepris`, sur `LectureCsv` de ST-29), rapprochement du patient par le port
  `RepertoirePatients` (type d'identifiant choisi par le pilote), rapport conservé (`Reprise` : volumes et lignes rejetées par numéro
  et code, jamais de valeur du fichier).
- **Le module propriétaire valide et crée**, par un port publié d'écriture (règle 5) : `alerte.application.port.RepriseDePortages`.
  Il traduit les codes du système source par les correspondances du référentiel (MT-04, `ValeursCatalogue.resoudre`) dans les
  catalogues qu'il désigne, applique ses invariants (`Portage.declarer`, `Portage.lever`) et décide du doublon. Chaque appel est une
  transaction : une reprise interrompue se relance, les lignes déjà reprises comptant comme doublons (B.7.18).
- **Idempotence métier**, sans table de correspondance : un portage du même patient, du même agent et du même début est un doublon,
  qu'il ait été repris ou saisi.
- **Signalement** : seul un portage actif est signalé (`PortageSignale`, ST-28) ; un portage historique levé ne l'est pas.
- **Profondeur** : 2 ans (hypothèse Q-105) à l'origine ; **remplacée par la portée choisie par le pilote** (complément ST-52 ci-dessous).
- **Suite** : chaque nature suivante (cas, éclosions, précautions) ajoute un gabarit, une valeur de `NatureReprise` et un port publié
  du module propriétaire, sans changer le schéma du rapport.

## Conséquences
- (+) Une seule lecture CSV, une seule permission (`integration.migrer`), un seul rapport pour toutes les natures.
- (+) Les invariants du portage restent dans `alerte` ; `integration` ne connaît aucune de ses entités.
- (−) `integration` dépend désormais d'`alerte` (port publié) : aucun cycle (`alerte` ne dépend pas d'`integration`), vérifié par
  `ArchitectureTest`.
- (−) Le pilote qui détient `integration.migrer` crée des portages sans détenir `alerte.gerer` : c'est l'acte de reprise, signé de
  son sujet et conservé dans le rapport.
- (−) Traitement **synchrone** : un fichier de 5 000 lignes s'exécute dans la requête. Le délai du mandataire inverse doit le
  couvrir. Le volume réel reste à confirmer (Q-104) ; au-delà, un traitement différé ferait l'objet d'un nouvel ADR.
- (+) Volume borné **avant l'analyse** : 2 000 000 de caractères au plus (`integration.reprise.trop-volumineux`). Chaque champ
  est aussi borné (identifiant 64, agent 100, dates 30, motif 100 ; `integration.reprise.valeur-trop-longue`). Une valeur
  démesurée est donc rejetée à sa ligne, sans atteindre la base.
- (+) Chaque portage est confié à `alerte` dans sa **propre transaction** (`REQUIRES_NEW`). Une ligne refusée par un invariant
  d'alerte ne fait pas échouer la reprise entière ; elle est rapportée à son numéro de ligne.
- Revue d'architecture du 5 décembre 2026 : non conforme, corrigée le jour même (tests découpés, bornes, plan JMeter, SLO L2,
  région défilable, taux selon la langue). **Restent ouverts**, sans danger pour la livraison :
  - les responsabilités des mappeurs de la description ;
  - le couplage entre les deux gestionnaires de reprise ;
  - la liste des systèmes source, qui reste en saisie libre ;
  - le libellé du type d'identifiant, affiché par son code (même modèle que le connecteur) ;
  - le contexte Liquibase `volume` pour les nouvelles tables.

## Complément ST-48 — précautions additionnelles (5 décembre 2026)
La deuxième nature applique la « suite » prévue ci-dessus, sans nouveau module, sans nouvelle table ni nouvelle permission.
- **Lecture commune** : `LectureReprise` lit toute nature décrite par une `DescriptionReprise<C>` générique, dont les colonnes
  sont une énumération de `ChampRepris` (requis, longueur maximale). Bornes, profondeur, levée incomplète et fin antérieure sont
  communes ; `LecturePortagesRepris` et `LecturePrecautionsReprises` ne gardent que la conversion propre à leur nature.
- **Cadre commun des gestionnaires** : `CadreRepriseGestionnaire`, injecté dans les deux gestionnaires, porte la provenance exigée, le rapprochement du patient, le
  rattrapage d'un refus métier en ligne rejetée et la conclusion du rapport. Il répond au point ouvert « couplage entre les deux
  gestionnaires de reprise ».
- **Gabarit des précautions** : `identifiant,installation,type,motif,debut,fin,motif_levee`, dates `yyyy-MM-dd HH:mm` (une date
  sans heure vaut minuit) ; `NatureReprise.PRECAUTION` et le changeset `integration:reprise-002` élargissent la contrainte de nature.
- **Port publié** `precaution.application.port.RepriseDePrecautions`, adaptateur `REQUIRES_NEW` par ligne. `precaution` traduit le
  type, le motif et le motif de levée par les correspondances MT-04 et applique l'invariant de période de `Precaution`.
- **Installation par son code** (`RepertoireInstallations.installationDeCode`) : une précaution **en cours** exige une installation
  active ; une précaution **levée** peut viser une installation fermée depuis (l'historique reste fidèle).
- **Doublon** : même patient, même type, même début, qu'elle ait été reprise ou saisie. Il est décidé **après** la validation, car il se
  reconnaît au type traduit.
- **Patient du tenant exigé par chaque port publié** (revue du 5 décembre 2026, API1) : `RepriseDePrecautions` et `RepriseDePortages`
  ne font pas confiance à l'UUID reçu. Ils vérifient `RepertoirePatients#existe` dans le tenant de la reprise avant toute écriture
  (`precaution.patient-introuvable`, `alerte.patient.introuvable`). La ligne est alors rejetée. Les contrats des deux ports le
  vérifient entre deux tenants complets, sur doublure et sur PostgreSQL.
- **Dates futures refusées** (début ou fin postérieurs au jour de l'horloge) : le système maison ne peut pas connaître l'avenir.
- (−) Comme pour les portages, le pilote crée des précautions sans détenir `precaution.gerer`, et la reprise ne filtre pas par la
  portée d'installation de l'utilisateur : la reprise est un acte de mise en service, signé et conservé dans le rapport.
- (−) Le **rollback** du changeset `integration:reprise-002` rétablit la contrainte `PORTAGE` seul. Il doit donc d'abord supprimer
  les rapports de nature `PRECAUTION` et leurs lignes rejetées, qui sont la preuve des reprises effectuées. Avant un retour arrière
  en production, il faut exporter ces rapports. Les précautions reprises restent dans `precaution`.

## Complément ST-49 — cas de surveillance (5 décembre 2026)
La troisième nature applique le même cadre (`LectureReprise`, `CadreRepriseGestionnaire`, rapport sans valeur du fichier), sans
nouvelle table d'`integration` ni nouvelle permission. Ce qui est propre au cas, et structurant pour `surveillance`, est décidé par
l'[ADR 0053](0053-origine-reprise-du-cas-de-surveillance.md).
- **Gabarit des cas** : `identifiant,installation,programme,etat,debut`, date `yyyy-MM-dd`, **toutes les colonnes obligatoires**
  (l'état historique fait partie du cas repris) ; `NatureReprise.CAS` et le changeset `integration:reprise-003` élargissent la
  contrainte de nature.
- **Port publié** `surveillance.application.port.RepriseDeCas`, vues neutres `CasReprisVue` et `IssueRepriseCasVue`, adaptateur
  `surveillance.infrastructure.publication.adaptateur.RepriseDeCasAdaptateur` en `REQUIRES_NEW` par ligne. `surveillance` vérifie le
  patient du tenant, traduit le programme et l'état par les correspondances MT-04 (l'état parmi les valeurs du catalogue des états du
  workflow), et exige une installation ouverte à la date du début.
- **Profondeur** jugée sur la date de début du cas (un cas n'a pas de levée) ; un début futur est refusé.
- **Doublon** : même patient, même programme, même début, quelle que soit l'origine du cas (détecté, déclaré ou repris).
- **Aucun effet** : le cas repris est écrit sans décision et sans publication d'événement ; aucune alerte, aucune notification ni
  transmission (SI-SPIN) n'en découle (ADR 0053).
- (−) Le **rollback** du changeset `integration:reprise-003` supprime d'abord les rapports de nature `CAS` et leurs lignes rejetées,
  comme `reprise-002` pour les précautions ; il faut les exporter avant un retour arrière en production.

## Complément ST-50 — éclosions (5 décembre 2026)
La quatrième et dernière nature applique le même cadre, sans nouvelle table d'`integration` ni nouvelle permission. Le principe de
l'origine « reprise » de l'ADR 0053 est repris pour l'éclosion sans nouvel ADR : il ne change ni l'architecture ni un contrat publié
existant, il en ajoute un champ facultatif.
- **Gabarit des éclosions** : `numero,installations,categorie,agent,mesures,debut,cloture`, date `yyyy-MM-dd` ; numéro, installations,
  catégorie et début obligatoires. Une éclosion touche plusieurs installations et porte plusieurs mesures : chaque liste se sépare
  par `|` dans sa colonne (entre guillemets, RFC 4180, si le fichier utilise lui-même `|`). `NatureReprise.ECLOSION` et le changeset
  `integration:reprise-004` élargissent la contrainte de nature.
- **Aucun patient** : la saisie n'exige que le système source (`CadreRepriseGestionnaire#exigerSystemeSource`) ; le type
  d'identifiant n'est ni demandé ni lu. Le cadre confie chaque ligne par `confier(numero, BooleanSupplier)`, que la reprise par patient
  réutilise.
- **Port publié** `eclosion.application.port.RepriseDEclosions`, vues neutres `EclosionReprisVue` et `IssueRepriseEclosionVue`,
  adaptateur `eclosion.infrastructure.publication.adaptateur.RepriseDEclosionsAdaptateur` en `REQUIRES_NEW` par ligne. `eclosion`
  borne lui-même le système source (30 caractères), vérifie que chaque installation est **du tenant** et ouverte au moins un jour de
  la période, traduit catégorie, agent et mesures par les correspondances MT-04 dans ses catalogues désignés, refuse un début ou une
  clôture futurs et une clôture antérieure au début.
- **Profondeur** jugée sur la **clôture** : une éclosion clôturée depuis plus de deux ans n'est pas reprise ; une éclosion ouverte
  l'est toujours.
- **Doublon** : même numéro, même début, cherché avant toute traduction (la clé se lit telle quelle) ; une relance ne met jamais à jour une éclosion déjà reprise (Q-110). Un numéro déjà pris par une autre éclosion rejette la ligne (`eclosion.numero.deja-utilise`) ;
  la contrainte unique `eclosion_numero_uk` tranche deux reprises concurrentes (Q-109).
- **Origine marquée** : colonne `eclosion.repris_de` (système source, changeset `eclosion:003-eclosion-reprise`), lue par la fiche
  (`reprisDe`) ; ouverture et clôture signées du pilote au moment de la reprise, version 0, aucun cas rattaché.
- **Aucun effet** : le module `eclosion` ne publie aucun événement et aucun module n'en dépend ; une éclosion reprise ne crée ni ne
  retire aucun signal, aucune alerte, notification ni transmission (preuve : `RepriseDEclosionsAdaptateurTest`).
- **Liaison des cas non reprise** en phase 1 (Q-108) : une éclosion reprise clôturée n'a ni ligne du temps ni courbe épidémique.
- (−) Le **rollback** de `integration:reprise-004` supprime d'abord les rapports de nature `ECLOSION` ; celui de
  `eclosion:003-eclosion-reprise` efface l'origine des éclosions reprises. Les exporter avant un retour arrière en production.

## Complément ST-52, ST-53, ST-54 — portée, dossier créé, origine (7 décembre 2026, addenda 04)
- **Portée saisie (ST-52, réponse D-99)** : la constante de deux ans disparaît. Le pilote choisit la date « Reprendre depuis »
  (proposée à aujourd'hui moins deux ans, jamais future) et, pour les portages, la liste des agents retenus (vide : tous).
  `PorteeReprise` est un objet valeur du domaine, appliqué **à la lecture**, avant le rapprochement du patient : une ligne hors portée
  est comptée (« Hors portée ») et jamais traitée, même si son patient est inconnu. La portée est conservée au rapport (`depuis`,
  `agents`, changeset `integration:reprise-005`).
- **Dossier créé par la reprise (ST-53)** : quand le fichier désigne le nom, le prénom et la date de naissance, un usager introuvable
  est inscrit par le port publié `patient.application.port.RepertoirePatients#inscrire` (le module `patient` chiffre le nom,
  ADR 0040, et applique ses règles de type d'identifiant ; un refus rejette la ligne avec son code). Une identité partielle est
  refusée (`integration.reprise.identite-incomplete`). Sans identité, le comportement de ST-47 demeure (ligne rejetée).
- **Origine conservée (ST-54)** : notes complémentaires (4 000 caractères, sauts de ligne admis) et prélèvement d'origine (date et
  résultat ensemble) sont transmis en types neutres et conservés par le module propriétaire, **seulement pour une ligne reprise**
  (jamais pour un doublon). Portage : colonnes `origine_*` de `alerte.portage` (`alerte:003-origine-reprise`), sûres car la levée
  modifie l'entité gérée champ par champ. Précaution : **table distincte** `precaution.origine_reprise` (`precaution:003-origine-reprise`,
  RLS forcée, `SELECT, INSERT` seulement), car la mise à jour d'une précaution réécrit sa ligne entière (`merge`) et aurait effacé
  des colonnes d'origine. L'invariant « origine écrite une fois » est tenu côté portage par le gestionnaire (l'annotation suit
  l'ajout), côté précaution par la table (aucun `UPDATE` accordé).
- (−) **Extension de privilège assumée (OWASP API5)** : le détenteur d'`integration.migrer` **crée des dossiers patients** (nom,
  prénom, naissance, identifiant) sans détenir `patient.creer`. Comme pour les portages et précautions, c'est l'acte de mise en
  service, signé de son sujet et conservé dans le rapport ; le tenant ne confie `integration.migrer` qu'au pilote de la reprise. Le
  contrôle d'unicité et de format reste celui du module `patient`.
- (−) Les notes sont un **texte libre de santé** renvoyé par l'API de lecture des portages et précautions (OWASP API3) : elles ne sont
  lues que sous `alerte.lire` / `precaution.lire`, dans la portée de l'utilisateur, et n'apparaissent dans aucun journal, rapport ni
  `toString()`.
