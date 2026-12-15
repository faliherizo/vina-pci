# ADR 0039 — Persistance portable : PostgreSQL au dépôt, SQL Server ou Oracle après adjudication

- **Statut :** Accepté (4 décembre 2026, décision D-4) · **Story :** [ST-42](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-42/01_story_et_analyse.md)


> **Révisé par l'[ADR 0063](0063-sql-server-moteur-de-livraison.md)** (13 décembre 2026) : PostgreSQL n'est plus accepté (addenda 05, E-121).
## Contexte
L'addenda 03 (réponse 54, notre Q-62) indique que Santé Québec **préconise** Microsoft SQL Server 2022+ ou Oracle 19c+ ; la grille
cite les mêmes SGBD (B.6.3). La plateforme est construite sur PostgreSQL 17 : isolation des tenants par RLS forcée (ADR 0004),
changelogs Liquibase en SQL, 42 adaptateurs en `JdbcClient` (ADR 0008) et des requêtes natives. Au 4 décembre 2026, l'inventaire
compte **34 fichiers** de production employant des constructions propres à PostgreSQL (`ON CONFLICT`, `LIMIT`/`OFFSET`,
transtypages `::`, `jsonb`, `generate_series`…) et **40 fichiers** écrits avec `JdbcClient`. Le dépôt a lieu le 22 décembre 2026 ;
la migration n'est utile que si le contrat est gagné.

## Options
1. **Rester sur PostgreSQL** sans autre mesure : chaque nouvelle story alourdit la migration future.
2. **PostgreSQL au dépôt, persistance rendue portable progressivement** : moteur choisi par configuration, mécanismes propres au
   moteur isolés derrière des ports, dette recensée et bornée par un test cliquet, migration des adaptateurs vers Spring Data JPA
   (JPQL et méthodes dérivées, portables), puis dialecte SQL Server ou Oracle réalisé après adjudication.
3. **Supporter SQL Server dès le dépôt** : changelogs, politiques d'isolation (prédicats de sécurité) et tests sur deux moteurs en
   moins de trois semaines, au détriment des exigences fonctionnelles.

## Décision
**Option 2** (décision de l'utilisateur, 4 décembre 2026).
- **Configuration** : `pci.sgbd.moteur` (`postgresql` par défaut, `sqlserver`, `oracle`) ; l'API refuse de démarrer si le moteur
  déclaré ne correspond pas à `spring.datasource.url` (`CoherenceSgbd`). Le changelog Liquibase est désigné par
  `PCI_LIQUIBASE_CHANGELOG` (un changelog par moteur ; les changesets publiés de PostgreSQL ne sont jamais modifiés).
- **Isolation des tenants** : les politiques lisent des variables de session ; leur déclaration passe par le port
  `ContexteSession`, une implémentation par moteur choisie par la configuration (`ContexteSessionPostgresql` : `set_config`
  transactionnel ; SQL Server : `sp_set_session_context` + prédicats de sécurité ; Oracle : contexte applicatif + VPD). La suite de
  contrat `ContexteSessionContrat` s'exécute contre chaque implémentation, sur le moteur réel (Testcontainers).
- **Accès aux données** : Spring Data JPA (ADR 0009) ; SQL natif seulement dans le paquet du dialecte
  (`commun.infrastructure.sgbd.<moteur>`) ou dans un fichier recensé comme dette.
- **Cliquet** : `PortabiliteSgbdTest` compare l'inventaire du code à `DettePortabiliteSgbd` par égalité stricte. Un nouveau fichier
  lié à PostgreSQL fait échouer la construction ; un fichier migré doit sortir de la liste. La dette ne peut que diminuer.
- **Schéma** : types communs aux trois moteurs pour toute nouvelle colonne (identifiants UUID mappés par Hibernate, `varchar`,
  `timestamp`, booléens mappés par JPA) ; pas de nouveau `jsonb` hors d'une colonne convertie par un `AttributeConverter`.

## Conséquences
- Une installation SQL Server ou Oracle exige, après adjudication : le changelog du moteur (schéma de base généré depuis le modèle,
  puis changesets), l'implémentation de `ContexteSession` et ses politiques d'isolation, la migration des fichiers de dette restants,
  et l'exécution des tests d'intégration et de contrat sur ce moteur. Estimation à produire dans l'offre (option chiffrée).
- Les drivers JDBC de SQL Server et d'Oracle ne sont pas ajoutés tant qu'aucun dialecte ne les emploie (aucune dépendance inutile).
- Les nouvelles stories écrivent un code portable ; la migration des modules livrés (`JdbcClient`) est conduite module par module
  (stories techniques), chaque migration retirant ses fichiers de la dette.
- La réponse à B.6.3 décrit PostgreSQL 17 et cet engagement de portabilité ; Q-88 demande au client si PostgreSQL est conforme.

## Évolution (ST-70 d, lot 14) — contrôle strict

La dette recensée le 4 décembre 2026 est soldée : tous les modules passent par Spring Data JPA (méthodes dérivées, JPQL/HQL,
`Specification`, appels de routine JPA), et la dernière requête native (`EffacementTenantAdaptateur`, transtypage `AS text`) devient un
appel de routine portable. `DettePortabiliteSgbd` est supprimée ; `PortabiliteSgbdTest` exige désormais un inventaire **vide** hors
des paquets `commun.infrastructure.sgbd.<moteur>`, et détecte aussi les requêtes natives JPA et Spring Data (`createNativeQuery`,
`nativeQuery = true`, `@NativeQuery`), que le détecteur de constructions ne reconnaissait pas quand leur texte était neutre. Une
exception future exige un ADR, jamais le retour d'une liste de tolérance.
