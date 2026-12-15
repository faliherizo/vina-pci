# ADR 0063 — SQL Server 2022, moteur de livraison de la plateforme

- **Statut :** Accepté pour le choix du moteur (13 décembre 2026, ST-70 ; SQL Server en édition Developer dans Docker, demandé par
  l'utilisateur) ; la portée démontrée au dépôt reste à décider · **Révise :** [ADR 0039](0039-persistance-portable-entre-sgbd.md) ·
  **Complète :** [ADR 0004](0004-multi-locataire-base-partagee-rls.md), [ADR 0009](0009-spring-data-jpa-pour-les-nouveaux-adaptateurs.md)

## Contexte
L'ADR 0039 (décision D-4) gardait PostgreSQL au dépôt et reportait SQL Server ou Oracle après adjudication, parce que l'addenda 03
ne faisait que **préconiser** ces moteurs. L'addenda 05 tranche : « Seuls les SGBD SQL Serveur et Oracle sont acceptés » (E-121,
notre Q-88). B.6.3 est **obligatoire** ; B.6.1 exige que la base puisse être hébergée sur les serveurs de l'organisme et gérée par le
fournisseur. En l'état, la plateforme ne fonctionne que sur PostgreSQL 17.

État au 13 décembre 2026 : port `ContexteSession` (une implémentation, PostgreSQL), moteur choisi par `pci.sgbd.moteur` et vérifié par
`CoherenceSgbd`, cliquet `PortabiliteSgbdTest` ; dette : **35 fichiers** de SQL natif, **48 changelogs** SQL propres à PostgreSQL,
dont **31** déclarent des politiques RLS ; 41 adaptateurs `JdbcClient`, 73 entités JPA. Ouverture des soumissions : 22 décembre 2026.

## Options
1. **SQL Server 2022** comme moteur de livraison.
2. **Oracle 19c** comme moteur de livraison.
3. Les deux moteurs dès le dépôt.

## Décision proposée
**Option 1.**
- B.6.3 détaille d'abord les licences SQL Server (Standard, CAL, Express) : c'est le moteur courant des établissements du réseau.
- SQL Server offre une isolation par rangée native équivalente à la RLS forcée de PostgreSQL : **prédicats de sécurité**
  (`CREATE SECURITY POLICY` avec filtre et blocage) lisant `SESSION_CONTEXT(N'locataire')`, posé par `sp_set_session_context`
  dans la transaction. Le port `ContexteSession` reçoit son implémentation `ContexteSessionSqlServer`, éprouvée par la suite de contrat
  `ContexteSessionContrat` contre un vrai SQL Server (Testcontainers `mcr.microsoft.com/mssql/server:2022`).
- Excel et Power BI ont un pilote ODBC SQL Server natif : B.2.5 (ST-74) en découle sans composant tiers.
- Oracle reste possible par le même port (contexte applicatif + VPD) ; il n'est pas construit tant que l'organisme ne l'impose pas.
- **Changelog** : un changelog Liquibase propre à SQL Server (`db/changelog/sqlserver/`), un fichier par module, types communs (UUID →
  `uniqueidentifier`, `timestamptz` → `datetimeoffset`, `jsonb` → `nvarchar(max)` validé par `ISJSON`, tableaux → table de liaison) ;
  les changesets publiés de PostgreSQL ne sont jamais modifiés. Le contexte `demo` est repris à l'identique.
- **Dépôts en Spring Data JPA** (exigence de l'utilisateur, 13 décembre 2026) : tous les adaptateurs de persistance passent par des
  dépôts Spring Data JPA (entités `…Jpa`, interfaces `…Depot`, méthodes dérivées, JPQL, `Pageable`), comme l'ADR 0009 le prévoit pour
  les nouvelles stories. Hibernate traduit vers le dialecte du moteur (`SQLServerDialect`, `OracleDialect`, `PostgreSQLDialect`) :
  c'est ce qui rend la plateforme portable, et non un SQL réécrit par moteur. Les 41 adaptateurs `JdbcClient` et les 35 fichiers de
  `DettePortabiliteSgbd` sont migrés module par module ; il ne reste de SQL natif que dans `commun.infrastructure.sgbd.<moteur>`
  (contexte de session, prédicats de sécurité), et la dette doit atteindre zéro.
- **Environnements de l'éditeur** : SQL Server 2022 **édition Developer** en conteneur (`mcr.microsoft.com/mssql/server:2022-latest`,
  `MSSQL_PID=Developer`) dans `docker-compose.yml` (service `sqlserver`, profil `sqlserver`), pour le développement, les tests
  Testcontainers, les E2E et la démonstration. L'édition Developer offre toutes les fonctions de l'édition Enterprise, prédicats de
  sécurité et SQL Server Audit compris, mais sa licence interdit la production : chez l'organisme, la base tourne sur sa licence
  SQL Server 2022 **Standard** (B.6.3).
- **Preuve** : la suite d'intégration s'exécute sur les deux moteurs (profil Maven `sqlserver`) ; les E2E et la démonstration tournent
  sur la pile conteneurisée avec SQL Server.

## Conséquences
- Ampleur : 48 changelogs à transposer, 31 politiques d'isolation à réécrire, 35 fichiers de SQL natif, environ 1 000 tests
  d'intégration à rendre exécutables sur SQL Server. C'est plusieurs semaines de travail à une personne : **tout ne peut pas être
  livré et démontré le 22 décembre**. Le calendrier et la portée au dépôt (moteur complet, ou modules démontrés et plan daté jusqu'à la
  mise en production) sont une **décision de la direction**.
- PostgreSQL reste supporté pour le développement et les environnements de l'éditeur tant que la dette n'est pas résorbée ; la
  livraison chez l'organisme se fait sur SQL Server.
- Le pilote JDBC `mssql-jdbc` entre dans les dépendances (audit OWASP Dependency-Check, Trivy).
- La réponse à B.6.3 décrit SQL Server 2022 Standard (licences par cœur ou serveur + CAL, à chiffrer) ; Q-88 est close.

## Évolution (ST-77) — effacement du contexte à la validation
Le contexte de session est effacé dans `beforeCommit`, après l'envoi des écritures JPA, et non plus dans `beforeCompletion`. Spring
journalise sans la propager une erreur levée dans `beforeCompletion`. Une transaction victime d'un interblocage pendant l'effacement
(erreur 1205) était donc annulée par SQL Server, mais passait pour validée auprès de l'appelant : l'écriture était perdue sans
signal. Les gestes ODBC concurrents l'ont révélé (`ComptesOdbcConcurrenceSqlServerTest`). Désormais, l'erreur annule la transaction et
remonte à l'appelant (`ContexteSessionSqlServerTest`). `beforeCompletion` n'efface plus que sur le chemin de l'annulation. Les gestes
qui changent les principaux de la base sont rejoués par `TransactionDuTenant`.

## Options écartées
- **Oracle 19c** : licences plus coûteuses pour l'organisme, pilote ODBC moins répandu sur les postes, image de conteneur plus lourde
  pour les tests ; aucun avantage d'isolation (VPD ≈ prédicats de sécurité).
- **Les deux moteurs dès le dépôt** : double l'effort de ST-70 sans exigence qui le demande.
