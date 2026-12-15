# ST-70 d — Feuille de route : les 20 modules restants sur SQL Server

Suite de [la fiche ST-70](01_story_et_analyse.md). Le socle (`locataire`, `organisation`, `identite`, `referentiel`, `audit`)
tourne sur SQL Server depuis ST-70 c ; ST-70 d y amène les 20 autres modules, **un lot à la fois, une branche par lot**,
fusionné dans `develop` seulement quand ses portes sont vertes.

## Règles de chaque lot

1. **Schéma SQL Server** : `db/sqlserver/<module>/<module>.sql`, traduction des changesets PostgreSQL du module (types,
   contraintes, index), politique de sécurité `<module>.isolation` (filtre + deux blocages par table, prédicats du schéma
   `securite`), droits de `pci_application`, `VIEW DEFINITION` pour l'attestation d'isolement ([ADR 0067](../../../adr/0067-schema-et-isolation-sur-sql-server.md)).
   Inclus dans `db/sqlserver/db.changelog-master.yaml` dans l'ordre de dépendance de PostgreSQL.
2. **Requêtes portables** : plus de `JdbcClient` ni de SQL natif dans le module. Spring Data JPA, méthodes dérivées, JPQL/HQL,
   `Specification`, `Pageable`/`Limit` ; seul le SQL propre au moteur vit dans `commun.infrastructure.sgbd.<moteur>`
   ([ADR 0039](../../../adr/0039-persistance-portable-entre-sgbd.md)). Depuis le lot 14, `PortabiliteSgbdTest` exige zéro écart.
3. **Contrats sur les deux moteurs** : chaque port de données du module a sa suite de contrat, exécutée sur PostgreSQL
   **et** sur SQL Server (`IntegrationSqlServer`) ; `EntitesJpaSqlServerTest` valide les entités contre le schéma.
4. **Données de démonstration** : `db/sqlserver/<module>/demo.sql` (contexte `demo`) si le module en a sur PostgreSQL.
5. **Portes** : `./mvnw verify` vert (couverture ≥ 96 % agrégée et par classe, ArchUnit, Checkstyle), analyse GitNexus,
   fiche et ADR à jour.

## Lots, dans l'ordre de dépendance

Inventaire du 14 décembre 2026 : tables PostgreSQL, fichiers `persistance/sql`, classes utilisant `JdbcClient`.

| Lot | Module(s) | Tables | SQL natif | `JdbcClient` | Statut |
|---|---|---:|---:|---:|---|
| 1 | Insertions à clause de conflit (11 modules) | — | 12 requêtes | — | **Fait** (b1d6a77) |
| 2 | `patient` | 4 | 3 | 6 | **Fait** (14 décembre) |
| 3 | `parcours` | 3 | 4 | 4 | **Fait** (14 décembre : 3 a, 3 b, 3 c) |
| 4 | `integration` | 5 | 0 | 0 | **Fait** (14 décembre) |
| 5 | `laboratoire`, `precaution` | 6 | 0 | 0 | **Fait** (14 décembre) |
| 6 | `surveillance` | 6 | 2 | 2 | **Fait** (14 décembre) |
| 7 | `alerte`, `eclosion` | 8 | 0 | 0 | **Fait** (14 décembre) |
| 8 | `exposition` | 2 | 1 | 1 | **Fait** (14 décembre) |
| 9 | `analytique`, `configuration` | 7 | 0 | 0 | **Fait** (14 décembre) |
| 10 | `evenement`, `notification` | 8 | 1 | 1 | Fait |
| 11 | `retention`, `portabilite`, `incident` | 7 | 2 | 1 | Fait |
| 12 | `transmission`, `mortalite` | 3 | 1 | 1 | Fait |
| 13 a | `soutien` | 4 | 0 | 0 | Fait |
| 13 b | `extraction` (vues et comptes ODBC, ST-74 sur SQL Server) | 3 | 0 | 0 | Fait (deux modes, ADR 0064 ; API du mode ENTRA : ST-77) |
| 14 | Clôture : dette de portabilité à zéro (liste supprimée, contrôle strict), pile Docker et E2E ciblés sur SQL Server | — | 1 | — | Fait (15 décembre) |

## Points d'attention connus

- **Pagination** : `LIMIT`/`OFFSET` deviennent `Pageable` ou `Limit` ; le tri doit être total (clé en dernier) pour que les
  pages soient stables sur les deux moteurs.
- **Agrégats PostgreSQL** (`FILTER (WHERE`, `make_interval`, `EXTRACT(EPOCH`, transtypage `::`) : `CASE WHEN` en JPQL, ou
  calcul en Java sur une projection bornée ; jamais un second dialecte écrit à la main hors de `commun.infrastructure.sgbd`.
- **Renseignements de santé** (`patient`) : nom, prénom et valeurs d'identifiant restent chiffrés, recherche par empreinte ;
  les colonnes binaires deviennent `VARBINARY` sur SQL Server ([ADR 0040](../../../adr/0040-nom-du-patient-chiffre.md)).
- **Colonnes JSON** : `NVARCHAR(MAX)` avec contrainte `ISJSON` sur SQL Server, `@JdbcTypeCode(SqlTypes.JSON)` côté entité.
- **Tableaux PostgreSQL** (`text[]`) : XML `<Collection>` sur SQL Server, comme `locataire.modules_inactifs`.

## Journal des lots

- **Lot 2, `patient`** : entités `PatientJpa` (complétée) et `IdentifiantPatientJpa`, dépôts Spring Data (méthodes dérivées,
  `Limit`, `JpaSpecificationExecutor`) ; recherche multicritère en `Specification` (sous-requêtes `EXISTS` pour l'identifiant et
  les fusions actives), pagination `PageRequest` à tri total ; violation de l'index des valeurs uniques reconnue sur les deux
  moteurs. Schéma `db/sqlserver/patient/patient.sql` : index unique filtré `WHERE est_unique = 1` (SQL Server tient deux NULL
  pour égaux, comme `NULLS NOT DISTINCT`), contrainte du nom protégé réécrite en `CASE`. Nouveau contrat `LecturesPatientsContrat`
  (11 essais : fiche, autre tenant, nom accentué, identifiant, pagination, fusions, valeur protégée, identités, lots en clair,
  déclaration) et contrats d'écriture et de fusion, sur PostgreSQL et SQL Server ; entités validées contre le schéma SQL Server
  (`organisation` ajouté au passage). Aucune donnée de démonstration en état final (la table des paramètres est supprimée par 005).
- **Lot 3 a, `parcours` (schéma et requêtes simples)** : schéma `db/sqlserver/parcours/parcours.sql` (séjour, mouvement,
  rendez-vous, index filtré des séjours en cours, politique `parcours.isolation`). Liste des séjours d'une installation en HQL
  (`SejoursInstallationDepot`) : durée en jours entiers par `(fin - debut) by second`, tri `nulls last` à clé totale, filtres
  ajoutés par fragments constants, jamais par concaténation de valeurs. Séjour en cours d'un patient en JPQL avec `Limit`.
  Nouveau contrat `ListeSejoursContrat` (6 essais) et contrats d'écriture et de rendez-vous, sur PostgreSQL et SQL Server.
  Reste à 3 b : `SejourDepot.patientsJours` est encore natif et soustrait deux dates, ce que SQL Server refuse ; le détecteur de
  portabilité ne reconnaît pas cette construction, il n'est donc pas un garde-fou pour ce cas.
- **Lot 3 b, `parcours` (patients-jours et ventilation)** : `PatientsJoursDepot` en HQL remplace la requête native de
  `SejourDepot` et `VentilationSejoursSql` : jours par `(fin - debut) by day` entre dates bornées par `least`/`greatest`, fenêtre
  filtrée sur les instants (sans transtypage de colonne dans le `where`), colonnes d'axe sur liste blanche ; valeurs des séjours
  lues par lots de 1 000 (SQL Server refuse plus de 2 100 paramètres). Nouveau contrat `PresenceSejoursContrat` (3 essais) ; les
  contrats de ventilation (dont un essai à 2 500 séjours demandés) et d'occupation des unités tournent aussi sur SQL Server.
- **Lot 3 c, `parcours` (co-présences et réadmissions)** : réadmissions en HQL (`ReadmissionsDepot`) : la première réadmission est
  celle qu'aucune autre admission admissible ne précède (`not exists`), à la place d'une jointure latérale ; délai comparé en
  secondes. Deux admissions au même instant se départagent par l'identifiant, dont l'ordre suit le moteur. Co-présences : séjours du
  patient index et séjours voisins lus en JPQL par pages bornées, intervalles calculés par le nouveau service de domaine
  `CoPresence` (fenêtre glissante `LEAD` remplacée par l'historique trié). Nouveau contrat `CoPresencesContrat` (5 essais) ; contrats
  des réadmissions et des co-présences sur PostgreSQL et SQL Server. **Module `parcours` : plus aucune entrée de dette.**
- **Lot 4, `integration`** : schéma SQL Server (`connecteur`, `message`, `lot_migration`, `reprise`, `reprise_rejet`), politique
  `integration.isolation` à un filtre et deux blocages sur chaque table, y compris celles que l'application ne met jamais à jour
  (défense en profondeur exigée par `SchemaSocleSqlServerTest`), droits calqués sur PostgreSQL. Tri des messages en exception rendu
  total (`recuLe` décroissant puis identifiant) pour un ordre identique sur les deux moteurs. Nouveau contrat
  `IntegrationLectureContrat` ; contrats des connecteurs (code déjà utilisé compris), des lots de migration et des reprises exécutés
  sur PostgreSQL et SQL Server. Aucune dette de portabilité dans ce module.
- **Lot 5, `laboratoire` et `precaution`** : schémas SQL Server et politiques `laboratoire.isolation` et `precaution.isolation`
  (un filtre et deux blocages par table). Les tableaux `TEXT[]` et `UUID[]` deviennent des colonnes `XML` au format des tableaux
  Hibernate, sans changement des entités (`@JdbcTypeCode(SqlTypes.ARRAY)`). Le plafond de 20 codes d'observation, contrôlé par
  `CHECK` sur PostgreSQL, repose sur l'objet valeur `CodesObservation` : SQL Server refuse les méthodes XML dans un `CHECK`. La
  contrainte de levée `(fin IS NULL) = (motif_levee_id IS NULL)` est réécrite en disjonction. Contrats du laboratoire, des
  précautions (origine des reprises comprise), du statut « sous précautions » et de l'historique des organismes exécutés sur
  SQL Server ; la reprise des précautions (orchestration par l'API) reste vérifiée sur PostgreSQL, sa persistance passant par
  le contrat des précautions.
- **Lot 6, `surveillance`** : agrégats des cas en HQL (`StatistiquesCasDepot`, fragments constants ; les cas sans décision sont
  retenus par le choix du fragment, SQL Server n'acceptant pas un paramètre booléen comme prédicat), cas des patients publiés à la
  mortalité en JPQL par lots de 1 000 patients, fusionnés dans l'ordre du port. Les identifiants à départager sont triés en Java par
  leur forme textuelle, qui reproduit l'ordre de PostgreSQL : l'ordre rendu est le même sur les deux moteurs. `StatistiquesCasSql`
  et `DiagnosticsPatientsSql` supprimés ; dette du module soldée. Schéma SQL Server : l'unicité d'une détection
  `(definition_id, resultat_id)` devient un index unique filtré, car SQL Server tient deux `NULL` pour égaux et refuserait le
  deuxième cas déclaré d'un tenant. Nouveau contrat `StatistiquesCasContrat` ; contrats et lectures de la surveillance, de
  l'observation et des diagnostics (plus de 1 000 patients) exécutés sur SQL Server. La reprise des cas (orchestration par l'API)
  reste vérifiée sur PostgreSQL.
- **Lot 7, `alerte` et `eclosion`** : schémas SQL Server et politiques d'isolation (un filtre et deux blocages par table), droits
  calqués sur PostgreSQL ; règles du signal en JSON contrôlé par `ISJSON`. Les contraintes d'égalité de nullité
  (`(fin IS NULL) = (… IS NULL)`) sont réécrites en disjonction. Aucun SQL natif dans ces modules : contrats et lectures des
  portages, alertes, statut porteur et éclosions exécutés sur SQL Server sans changement de code. Les reprises (orchestration par
  l'API) restent vérifiées sur PostgreSQL.
- **Lot 8, `exposition`** : cumuls des dénominateurs en HQL (jours d'exposition par différence de dates `by day`, comptage des
  expositions commencées par `sum(case …)` au lieu de `COUNT(*) FILTER (WHERE …)`), candidates à l'attribution en JPQL par lots de
  1 000 patients, interventions par code de chirurgien ou de type de chirurgie en JPQL (période passée par SpEL). Cumuls triés par la
  forme textuelle du type, ordre de PostgreSQL. `InterventionsSql` supprimé ; dette du module soldée. Schéma SQL Server de
  l'exposition. Nouvel essai du contrat de ventilation sur 2 500 patients ; contrats exécutés sur SQL Server. L'enregistrement des
  actes (orchestration par l'API) reste vérifié sur PostgreSQL.
- **Lot 9, `analytique` et `configuration`** : schémas SQL Server (état final : `parametre_ventilation` sans la liste texte, bornes
  en lignes ; reprise PostgreSQL 006 sans objet). Les périodes d'un exercice sont contrôlées comme tableau JSON
  (`ISJSON(…, ARRAY)`, SQL Server 2022) ; leur nombre (1 à 53) repose sur `ExerciceFinancier`, SQL Server ne comptant pas les
  éléments d'un tableau JSON dans un `CHECK`. Données de démonstration de `configuration` (complément d'aide des deux tenants
  fictifs) dans `configuration/demo.sql`, vérifiées et annulées par `DonneesDemonstrationSqlServerTest`. Le module `patient` n'en a
  pas : sa table de paramètres est supprimée sur PostgreSQL (`schema-002`). Nouvel utilitaire d'essai
  `IntegrationSqlServer#enTenant` : accès direct du propriétaire sous le contexte d'un tenant, la politique de sécurité
  s'appliquant à lui aussi. Contrats des indicateurs, exercices, tranches d'âge, formulaires, compléments d'aide et tableau de bord
  exécutés sur SQL Server.
- **Lot 10, `evenement` et `notification`** : rapport des événements en HQL (dénombrement, détail paginé trié par moment puis
  identifiant) ; la répartition des valeurs d'un champ lit les valeurs JSON en Java et non par `json_value`, fonction JSON de
  Hibernate encore en préversion technique (désactivée par défaut). Lot d'expédition réservé par une requête dérivée Spring Data
  (`@Lock(PESSIMISTIC_WRITE)` et délai de verrou `-2`, soit `SKIP LOCKED` sur PostgreSQL et `UPDLOCK, READPAST` sur SQL Server).
  Nouveau contrat `ReservationNotificationsContrat` (une instance passe le lot réservé par l'autre, sans attente) ; il a révélé que
  SQL Server verrouille chaque ligne lue : l'index de file d'attente y est ordonné `(locataire_id, statut, preparee, id)` et
  couvrant, pour que `TOP n` ne lise que ses n lignes. `RapportEvenementsSql` supprimé ; dette des deux modules soldée. Schémas
  SQL Server (valeurs et listes en JSON contrôlées par `ISJSON … OBJECT/ARRAY`) ; contrats exécutés sur SQL Server.
- **Lot 11, `retention`, `portabilite` et `incident`** : les fonctions de purge, d'archivage et de disposition deviennent sur
  SQL Server des procédures `EXECUTE AS OWNER` de même contrat ; l'API les appelle par `RoutinesRetentionDepot`, appel JPA de
  procédure sans SQL natif (`select f(…)` sur PostgreSQL, `{?=call p(…)}` sur SQL Server, volume rendu par un `SELECT` final).
  Lecture de l'archive en Spring Data (entité en lecture seule `DocumentArchiveJpa`, page par `Pageable`) ; `ArchiveSql` supprimé et
  `ArchiveLectureAdaptateur` sorti de la dette JdbcClient. Export de portabilité : catalogue `INFORMATION_SCHEMA` portable (majuscules
  non citées, collation sensible à la casse de SQL Server) et instantané par moteur (`InstantaneLecture` : `REPEATABLE READ` sur
  PostgreSQL, `SNAPSHOT` sur SQL Server, permise par le script d'initialisation), avec un contrat exécuté sur les deux moteurs.
  Schémas SQL Server des trois modules ; contrats, routines, archive et export exécutés sur SQL Server. Le parcours complet de
  l'export par l'API (patients, identifiants en clair) reste éprouvé sur PostgreSQL. ADR 0067 complété.
- **Lot 12, `transmission` et `mortalite`** : lot échu des transmissions réservé en JPQL verrouillé (`@Lock(PESSIMISTIC_WRITE)`,
  délai `-2`, `Limit`), comme la file des notifications, avec son contrat de concurrence `ReservationTransmissionsContrat` exécuté
  sur les deux moteurs ; index de la file ordonné `(locataire_id, statut, preparee_le, id)` portant l'échéance sur SQL Server. Registre
  des décès par période en JPQL (période passée par SpEL, installations visibles en second requête), ordre de PostgreSQL rétabli en
  Java ; `DecesSql` supprimé, `RegistreDecesAdaptateur` sorti de JdbcClient. **La liste de dette de portabilité est vide** : plus aucun
  SQL natif PostgreSQL ni JdbcClient hors `commun.infrastructure.sgbd`. Schémas SQL Server des deux modules (décès actif unique par
  index filtré) ; contrats exécutés sur SQL Server, y compris la relecture d'une charge antérieure sans patient (`JSON_MODIFY`).
- **Lot 13 a, `soutien`** : schéma SQL Server des billets de soutien. Les quatre politiques PostgreSQL (lecture par le tenant ou la
  portée plateforme, insertion d'un billet et de sa capture par le tenant seul, consultation de capture consignée par l'éditeur seul)
  deviennent des prédicats de filtre et de blocage choisis table par table (`predicat_registre`, `predicat_locataire`,
  `predicat_plateforme`). L'index d'expression de la file de l'éditeur devient une colonne calculée persistée. Aucun code changé ;
  contrats d'écriture et de lecture exécutés sur SQL Server. `extraction` est séparé en lot 13 b : ses comptes ODBC sont des rôles
  PostgreSQL créés par vérificateur SCRAM, sans équivalent direct sur SQL Server (décision à prendre).
- **Lot 13 b, `extraction`** : décision « deux modes » (ADR 0064) — identité Entra ID rattachée (production, Azure SQL) ou utilisateur
  contenu à mot de passe (démonstration, installation sans Entra) ; base partiellement contenue. Schéma SQL Server : clés d'extraction,
  comptes, sel, six vues dé-identifiées au pseudonyme identique à PostgreSQL, prédicats `predicat_compte_odbc` et `predicat_rapports`
  (substitué au filtre des neuf tables lues par les vues), quatre procédures transactionnelles et déclencheur de destruction. Côté
  Java, la forme de remise du mot de passe devient une stratégie par moteur (`RemiseMotDePasseOdbc`) et le générateur garantit la
  complexité exigée par SQL Server. Contrats des clés et des comptes exécutés sur SQL Server ; isolation prouvée en se connectant
  avec le compte ODBC (tenant du compte seul, contexte de session ignoré, table, sel, écriture et création refusés, renouvellement,
  révocation, mode ENTRA sans rien consigner hors Azure, destruction du tenant). Deux défauts trouvés et corrigés en chemin : conflit
  de collation de `USER_NAME()` dans une base contenue, et compte consigné sans utilisateur quand l'instruction dynamique échouait
  à la compilation en validation automatique.
- **Lot 14, clôture** : la dernière requête native (`EffacementTenantAdaptateur`, `CAST(locataire.detruire_tenant(…) AS text)`, que le
  détecteur de constructions ne reconnaissait pas) devient un appel de routine JPA portable (`select f(?)` sur PostgreSQL,
  `{?=call p(?)}` sur SQL Server), éprouvé par `EffacementTenantSqlServerTest`. `DettePortabiliteSgbd` est supprimée ;
  `PortabiliteSgbdTest` exige un inventaire vide hors des paquets de dialecte et détecte en plus les requêtes natives JPA et Spring
  Data (`createNativeQuery`, `nativeQuery = true`, `@NativeQuery`). Pile vérifiée : API du profil local démarrée sur SQL Server 2022
  (conteneur `sqlserver`, base contenue), changelog complet appliqué avec les données de démonstration, puis 14 spécifications E2E
  ciblées à 1 280 px (écrans, recherche patient, parcours, cas, éclosions, indicateurs, événements, mortalité, extraction,
  destruction, rétention, catalogues, soutien, transmissions) : **188 réussies, 1 ignorée par construction (largeur), 0 échec**, aucune
  erreur au journal de l'API. Constat consigné à l'ADR 0067 : la création « si absente » se rend sur SQL Server par un `INSERT` dont
  Hibernate neutralise la violation de clé, d'où des avertissements attendus au journal. Restent à ST-70 z : suite E2E complète sur
  SQL Server (de nuit), pile entièrement conteneurisée sur ce moteur, et réponse B.6.3.

## ST-70 z — pile conteneurisée et réponse B.6.3 (15 décembre 2026)
- `docker-compose.sqlserver.yml` superpose la pile sur SQL Server : base `pci` et connexions créées par `sqlserver-initialisation`
  avant l'API, changelog SQL Server et données de démonstration appliqués au démarrage, PostgreSQL écarté. Vérifié : API en bonne
  santé, client servi.
- Réponse B.6.3 réécrite (licences : incluses en SaaS Azure ; sinon Standard au cœur, au moins 4 cœurs, sans CAL ; Express exclu).
- **Reste** : la suite E2E complète contre cette pile. Le premier essai a échoué faute de mémoire dans la machine virtuelle Docker
  (7,6 Go, dont plus de 4 Go pris par d'autres projets) : SQL Server lève l'erreur 17300. À relancer de nuit, quand la mémoire est
  libre, ou après avoir porté la mémoire de Docker Desktop à 12 Go.

