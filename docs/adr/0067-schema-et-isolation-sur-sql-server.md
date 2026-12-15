# ADR 0067 — Schéma et isolation des tenants sur SQL Server

- **Statut :** Accepté (13 décembre 2026, ST-70 b) · **Précise :** [ADR 0063](0063-sql-server-moteur-de-livraison.md) ·
  **Complète :** [ADR 0004](0004-multi-locataire-base-partagee-rls.md), [ADR 0008](0008-persistance-jdbc-liquibase.md),
  [ADR 0017](0017-destruction-d-un-tenant-par-fonction-de-plateforme.md)

## Contexte
L'ADR 0063 fait de SQL Server 2022 le moteur de livraison et annonce un changelog propre à ce moteur, des prédicats de sécurité
équivalents à la RLS forcée de PostgreSQL et des dépôts Spring Data JPA. ST-70 a a livré le contexte de session
(`ContexteSessionSqlServer`). Il reste à fixer, avant de traduire les 48 changelogs : où vit le changelog, comment chaque type
PostgreSQL se traduit, comment l'isolation est garantie, et quels comptes migrent et exploitent la base.

## Options
1. **Un changelog SQL Server distinct**, écrit à la main, qui reproduit l'état final de chaque module, avec les types qu'Hibernate attend
   sur SQL Server.
2. **Un changelog unique et neutre** (changements Liquibase en YAML, `dbms:` par changeset), réécrit pour les deux moteurs.
3. **Schéma généré par Hibernate** (`ddl-auto`) sur SQL Server.

## Décision
**Option 1.**
- **Emplacement** : `backend/src/main/resources/db/sqlserver/` (maître `db.changelog-master.yaml`, un fichier par module), choisi par
  `PCI_LIQUIBASE_CHANGELOG`. Il est hors de `db/changelog/` pour que les conventions qui inspectent le SQL PostgreSQL ne le lisent pas.
  Les changesets PostgreSQL publiés ne sont pas touchés (option 2 l'exigerait). Le changelog SQL Server reproduit l'**état atteint**
  par chaque module, sans rejouer son historique : aucune base SQL Server n'existe encore. Il s'enrichit module par module (ST-70 c et
  suivants).
- **Types** : `UUID` → `UNIQUEIDENTIFIER` ; `TIMESTAMPTZ` → `DATETIMEOFFSET(6)`, `now()` → `SYSDATETIMEOFFSET()` ; `BOOLEAN` →
  `BIT` ; `JSONB` → `NVARCHAR(MAX)` contrôlé par `ISJSON` ; **tableau → `XML`**, au format des tableaux Hibernate
  (`<Collection><e>…</e></Collection>`). Ce dernier point précise l'ADR 0063, qui prévoyait une table de liaison : les entités en
  `@JdbcTypeCode(SqlTypes.ARRAY)` restent inchangées et Hibernate écrit `text[]` sur PostgreSQL, `xml` sur SQL Server. La preuve en est
  `EntitesJpaSqlServerTest`, qui fait valider par Hibernate les entités de chaque module contre son schéma SQL Server.
- **Écarts imposés par le moteur** :
  - index sur expression → colonne calculée persistée et indexée ;
  - index unique partiel → index unique filtré. Sur une colonne calculée, SQL Server refuse le filtre : l'unicité de l'émetteur OIDC
    passe alors par une clé « émetteur sinon tenant » ;
  - contrainte sur la longueur d'un tableau (`cardinality`) → portée par le domaine seul, SQL Server n'admettant pas les méthodes XML
    dans un `CHECK` ;
  - `CHAR(n)` → `VARCHAR(n)` avec `CHECK (LEN(…) = n)`, type qu'attendent les entités.
- **Collation** `French_100_CS_AS_SC_UTF8` : sensible à la casse et aux accents comme PostgreSQL (mêmes contraintes d'unicité), texte
  Unicode en `VARCHAR`. Base en `READ_COMMITTED_SNAPSHOT` : une lecture n'attend pas une écriture, comme sous le MVCC de PostgreSQL.
- **Isolation** : schéma `securite` de fonctions de prédicat liées au schéma (`predicat_locataire`, `predicat_registre`,
  `predicat_plateforme`, plus celles de l'offre et des avis d'arrêt) lisant `SESSION_CONTEXT`. Chaque module a une **politique de
  sécurité** (`<module>.isolation`) qui pose, sur chaque table, un prédicat de **filtre** (équivalent de `USING`) et deux prédicats de
  **blocage** `AFTER INSERT` et `AFTER UPDATE` (équivalent de `WITH CHECK`). Les politiques s'appliquent à tout utilisateur, propriétaire
  compris ; sans contexte, rien n'est visible (échec fermé).
- **Comptes** (`docker/sqlserver/initialisation.sql`, idempotent, mots de passe tirés de l'environnement) :
  - `pci_proprietaire`, membre de `db_owner`, migre ;
  - `pci_application` ne reçoit que des droits par objet : il ne peut ni modifier ni désactiver une politique, ni altérer la preuve
    (aucun `DELETE` sur les journaux).
- **Seconde défense** : le contexte SQL Server vit autant que la connexion. En plus de l'effacement en fin de transaction (ST-70 a),
  `ContexteEffaceALEmprunt` enveloppe chaque source de données de l'API pour effacer le contexte à **chaque emprunt** (un aller-retour
  de plus par emprunt).
- **Destruction d'un tenant** (ADR 0017) : procédure `locataire.detruire_tenant` en `EXECUTE AS OWNER`, même contrat que la fonction
  PostgreSQL : portée plateforme, tenant suspendu, passes successives selon les clés étrangères, décompte JSON.

## Conséquences
- Chaque table nouvelle exige, sur chaque moteur, sa politique. `SchemaSocleSqlServerTest` vérifie que toute table de SQL Server porte un
  filtre actif, et que toute table portant `locataire_id` porte en plus ses deux blocages.
- Les essais d'intégration SQL Server partagent un conteneur préparé comme en production (`BaseSqlServer` : script d'initialisation,
  puis Liquibase avec le propriétaire).
- L'adresse JDBC de l'API sur SQL Server portera `sendStringParametersAsUnicode=false` : les colonnes sont en `VARCHAR` UTF-8, et un
  paramètre `NVARCHAR` forcerait une conversion qui empêche l'usage des index (réglage du démarrage de l'API, ST-70 c).
- Une colonne XML est peu commode pour un outil ODBC : le schéma de rapports (ST-74) l'aplatit.
- **Écritures JPA et contexte de session (ST-70 c)** : Hibernate n'envoie les entités modifiées qu'à la validation, après les
  synchronisations de transaction. `ContexteSessionSqlServer` vide donc le contexte de persistance (`beforeCommit`) avant d'effacer
  ses deux clés (`beforeCompletion`) : sans cela, l'`UPDATE` partirait sans tenant et le prédicat lui masquerait la ligne (0 ligne
  modifiée). À l'annulation, rien n'est écrit. Une synchronisation qui modifierait encore une entité après ce vidage échouerait de
  même : aucune ne le fait.
- **Documents JSON interrogés (ST-70 c)** : les critères de recherche d'un document (émetteur, fournisseur actif, visible au choix)
  sont des colonnes dérivées par la base (`GENERATED … STORED` sur PostgreSQL, calculées `PERSISTED` sur SQL Server), lues par du
  JPQL ordinaire. Les fonctions JSON de HQL (`json_value`) sont écartées : Hibernate 7 les livre en « tech preview », désactivées par
  défaut.
- **Unicité** : SQL Server signale une violation par son code d'erreur (2627 contrainte, 2601 index) sous l'état générique `23000` ;
  `ViolationUnicite` reconnaît les deux moteurs.
- L'adresse JDBC de l'API porte `sendStringParametersAsUnicode=false` (ci-dessus) ; les essais SQL Server démarrent l'API avec ce
  réglage, accents compris (`IntegrationSqlServer`).
- **Insertion « si absente » (ST-70 c)** : `ON CONFLICT DO NOTHING` cède la place à la clause de conflit de l'API Criteria de
  Hibernate (`onConflict().onConflictDoNothing()`), que chaque dialecte traduit ; la ligne de paramètres d'un tenant passe par
  `LigneDuTenant.creerSiAbsente` (ST-70 d), un remplacement par `onConflictDoUpdate` (seuils de détection). Un filtre facultatif
  s'écrit en deux requêtes plutôt qu'en `:date IS NULL OR …` : PostgreSQL ne sait pas typer un paramètre lié seul dans
  `? IS NULL`.
- **Attestation d'isolement (ST-70 c, MT-09 c)** : le catalogue se lit par dialecte (`CatalogueIsolement`). Sur SQL Server, une table
  est « active » si une politique activée la vise, « forcée » si elle porte des prédicats `BLOCK` (l'équivalent de `WITH CHECK` et de
  la RLS forcée), et le login contourne l'isolement s'il est `sysadmin`, `db_owner` ou titulaire de `ALTER ANY SECURITY POLICY`.
  Le login applicatif ne voit les métadonnées d'une politique qu'avec `VIEW DEFINITION` sur celle-ci, accordé par changeset ; ce
  droit ne permet ni de la modifier ni de la désactiver.
- **Données de démonstration (ST-70 c)** : un fichier `demo.sql` par module migré, contexte `demo`, inclus après tout le schéma. Il
  reproduit l'état final des changesets `demo` PostgreSQL (relus sur une base jetable) plutôt que de les traduire un à un. Insertions
  **et annulations** posent le contexte de session, puisque les prédicats laissent un propriétaire sans contexte ne rien voir ni
  supprimer. La base des essais migre avec le contexte `test`, comme sur PostgreSQL.
- **Routines de conservation (ST-70 d)** : `retention.purger`, `archiver` et `disposer` deviennent des procédures `EXECUTE AS OWNER`,
  même contrat que les fonctions PostgreSQL (liste blanche, tenant du contexte, lot borné de 1 à 5 000). L'API les appelle par
  l'API JPA des procédures (`markAsFunctionCall`), sans SQL natif : `select retention.purger(…)` sur PostgreSQL,
  `{?=call retention.purger(…)}` sur SQL Server. Hibernate ne rendant le code de retour d'une procédure que comme paramètre de
  sortie, chaque procédure rend aussi son volume par un `SELECT` final, lu comme le résultat de la fonction PostgreSQL. Le contenu
  archivé est le JSON de la ligne (`FOR JSON PATH, INCLUDE_NULL_VALUES`) : mêmes clés que `to_jsonb`, mais formats propres au moteur
  (identifiants en majuscules, dates avec décalage).
- **Instantané de lecture (ST-70 d)** : l'export de portabilité (ADR 0016) lit toute la base dans un même instantané. Le
  `REPEATABLE READ` de SQL Server poserait un verrou partagé sur chaque ligne lue et bloquerait les écritures pendant l'export ; la
  base permet donc l'isolation `SNAPSHOT` (`ALLOW_SNAPSHOT_ISOLATION ON`, script d'initialisation), posée par
  `InstantaneLectureSqlServer`. Le catalogue de l'export se lit dans `INFORMATION_SCHEMA` en majuscules non citées, accepté par les deux
  moteurs malgré la collation sensible à la casse.
- **File d'attente des notifications (ST-70 d)** : SQL Server verrouille chaque ligne *lue* par `UPDLOCK, READPAST`, non seulement
  chaque ligne rendue. L'index de la file y est ordonné et couvrant pour que `TOP n` ne lise que ses n lignes ; sans lui, une instance
  réserverait toute la file du tenant.
- **Création « si absente » (lot 14, constaté sur la pile E2E)** : sur SQL Server, Hibernate rend la clause de conflit « ne rien
  faire » par un `INSERT` simple et neutralise la violation de clé qui en résulte (0 ligne), là où PostgreSQL emploie
  `ON CONFLICT DO NOTHING`. Le résultat est sûr en concurrence (l'unicité est garantie par la clé), plus qu'un `MERGE` sans
  `HOLDLOCK` ; la violation reste toutefois consignée en avertissement (`org.hibernate.orm.jdbc.error`, codes 2627/2601) à chaque
  première écriture d'un tenant. Ces avertissements sont attendus et ne doivent pas être pris pour des incidents ; on ne baisse pas
  le niveau de ce journal, qui porte aussi les vraies erreurs SQL.
- Option 2 écartée : réécrire 48 changelogs publiés, ou les doubler de `dbms:` sur les deux moteurs, alourdit sans gain, le SQL des
  politiques restant de toute façon propre à chaque moteur. Option 3 écartée : Hibernate ne crée ni contraintes `CHECK` métier, ni
  politiques, ni droits, et l'ADR 0009 interdit `ddl-auto`.
