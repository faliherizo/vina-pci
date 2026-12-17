# ADR 0069 — Verrouillage optimiste par version de ligne, sans version dans le domaine

- **Statut :** Accepté (17 décembre 2026) · **Complète :** [ADR 0068](0068-rejeu-des-victimes-d-interblocage.md) (rejeu des conflits de
  concurrence), [ADR 0009](0009-spring-data-jpa-pour-les-nouveaux-adaptateurs.md) (adaptateurs Spring Data JPA)

## Contexte
Au moins sept établissements utilisent la plateforme en même temps. Les adaptateurs lisent un agrégat dans une transaction
(`charger`), le domaine le modifie, puis l'adaptateur l'enregistre dans une autre transaction en fusionnant (`merge`) une entité JPA
neuve construite depuis l'agrégat. Aucune entité ne portait de version (`@Version`) : si deux personnes modifiaient la même
donnée entre ces deux transactions, la dernière écrasait l'autre sans que personne ne le sache. Exemple vérifié par un test : deux
levées simultanées de la même précaution étaient toutes deux acceptées, la seconde remplaçant la date de fin de la première.

Deux agrégats se protégeaient déjà : le cas de surveillance (`versionAttendue` envoyée par l'interface) et l'éclosion (version
lue comparée sous verrou). Les autres, une cinquantaine, non.

## Options
1. **Une version dans chaque agrégat du domaine**, lue, transportée et comparée par chaque adaptateur, comme pour l'éclosion.
   Correct, mais une cinquantaine d'agrégats, de mappeurs et d'adaptateurs à modifier, et une donnée technique dans le domaine.
2. **Verrou pessimiste** : gestionnaire en une seule transaction, lecture `FOR UPDATE` / `UPDLOCK`. Contraire au découpage
   actuel en transactions d'adaptateur (ADR 0068, règle « rien de validé ») et source de nouveaux interblocages.
3. **Version de ligne tenue par l'infrastructure** : une colonne `version_ligne` (`@Version`) par entité à identifiant simple, et
   un écouteur Hibernate qui rend à l'entité fusionnée la version lue au début du geste.

## Décision
**Option 3.**

- Chaque entité JPA à identifiant simple porte `@Version long versionLigne` (colonne `version_ligne`, `BIGINT NOT NULL DEFAULT 0`,
  un changeset par module sur PostgreSQL et SQL Server), distincte de toute version métier (cas, éclosion, définition…). Règle
  ArchUnit `versionDeLigne`. Les entités à clé composée (tables de liaison, lignes ajoutées sans jamais être modifiées) n'en ont
  pas.
- `VerrouOptimiste` (`commun.infrastructure.persistance`), branché par `ConfigurationVerrouOptimiste` :
  - **après chaque chargement**, la version de la ligne est notée dans les versions de la tentative en cours (`VersionsLues`,
    portées par la tentative du rejeu, ADR 0068) ; la première lecture fait foi, c'est sur elle que le domaine a décidé ;
  - **avant chaque fusion**, l'entité détachée reçoit cette version ; Hibernate la compare à la base et n'écrit qu'avec
    `WHERE version_ligne = ?`. Une écriture concurrente intervenue depuis la lecture fait échouer la tentative ;
  - **après chaque écriture**, la version notée devient celle produite, pour qu'un second enregistrement du même geste ne se heurte
    pas à lui-même ;
  - **hors de toute tentative** (tâche technique, essai direct d'un adaptateur) ou pour une ligne que la tentative n'a pas lue,
    l'entité reçoit la version courante de la base : la dernière écriture l'emporte, comme avant.
- Une version périmée (`VersionPerimee` : `OptimisticLockException`, `StaleStateException`, `OptimisticLockingFailureException`) est
  un conflit de concurrence au sens de l'ADR 0068 : la tentative est rejouée, relit l'état à jour, et le domaine décide de nouveau
  (la seconde levée reçoit `precaution.deja-levee`, 409). Si le geste ne peut plus être rejoué (écriture déjà validée, tentatives
  épuisées), la réponse est `commun.concurrence.modification-concurrente` (409, `ModificationConcurrente`) : l'utilisateur recharge
  et refait son geste.
- La version primitive (`long`) garde à Spring Data et à Hibernate leur choix entre insertion et mise à jour par l'identifiant
  attribué : l'enregistrement d'une première ligne (paramètres d'un tenant) reste une insertion.

## Conséquences
- **Positives** : plus aucune écriture perdue en silence entre la lecture et l'enregistrement d'un même geste, pour toutes les
  entités présentes et à venir, sans changer le domaine, les ports ni l'API. Les transitions d'état concurrentes (levée, retrait,
  clôture, accusé) sont réévaluées sur l'état à jour au lieu d'être appliquées deux fois.
- **Limite assumée — formulaire ouvert longtemps** : la version comparée est celle lue *au début du geste*, pas celle affichée quand
  la personne a ouvert le formulaire. Pour les écrans où deux personnes peuvent remplacer le contenu complet d'une fiche à quelques
  minutes d'intervalle, la protection reste celle du domaine : cas de surveillance (`versionAttendue`) et éclosion. Les quatre
  remplacements administratifs (`PUT` d'un rôle, d'un catalogue, d'une valeur, d'une clientèle) restent « la dernière enregistrée
  l'emporte » à l'échelle humaine ; chacun est consigné avec ses versions dans le journal de configuration (MT-05), qui permet de
  retrouver et de restaurer la valeur écrasée. Étendre `versionAttendue` à ces écrans est possible sans revenir sur cette décision.
- **Coût** : une lecture de version (`SELECT version_ligne`) avant la fusion d'une ligne que la tentative n'a pas lue ; la fusion
  relisait déjà la ligne avant cette décision.
- **Droits par colonne** : Hibernate incrémente `version_ligne` à chaque mise à jour. Une table dont le rôle applicatif ne modifie
  que certaines colonnes (le nom d'un rôle, `identite.role`) doit lui accorder aussi `version_ligne`, sur chaque moteur ; l'oubli,
  côté SQL Server, a fait échouer toute redéfinition de rôle (E2E ST-69) avant le changeset `sqlserver-version-ligne-droits`.
  `DroitsVersionLigneContrat`, exécuté sous le rôle applicatif des deux moteurs, refuse désormais toute table versionnée que ce
  rôle modifie sans pouvoir en modifier la version.
- **Archives de rétention** : les archives JSON des lignes contiennent désormais `version_ligne`, sans effet sur leur lecture.
- **Tests** : `LeveesConcurrentesContrat` (PostgreSQL et SQL Server : la seconde de deux levées simultanées est refusée ; il échoue
  si `@Version` est retiré de `PrecautionJpa` ou si l'écouteur ignore la version lue), `RejeuInterblocageTest` (version périmée
  rejouée, puis 409), `VersionsLuesTest`, `VersionPerimeeTest`, `ArchitectureTest` (`versionDeLigne`), `EntitesJpaSqlServerTest`
  (colonnes présentes).
