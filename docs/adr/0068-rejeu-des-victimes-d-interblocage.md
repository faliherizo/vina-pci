# ADR 0068 — Rejeu des commandes et requêtes victimes d'un interblocage

- **Statut :** Accepté (16 décembre 2026) · **Étend :** [ADR 0064](0064-acces-odbc-schema-de-rapports-desidentifie.md) (rejeu limité aux comptes
  ODBC, ST-77) · **Complète :** [ADR 0003](0003-cqrs-sans-event-sourcing.md), [ADR 0009](0009-spring-data-jpa-pour-les-nouveaux-adaptateurs.md),
  [ADR 0063](0063-sql-server-moteur-de-livraison.md)

## Contexte
L'E2E complet sur la pile SQL Server (ST-70 z, 16 décembre 2026) a renvoyé des erreurs 500 sur trois interblocages que le moteur
résout en annulant la transaction d'une victime (erreur 1205 ; `40P01` sur PostgreSQL) :

1. **Comptes ODBC par l'API.** ST-77 rejouait la victime dans `TransactionDuTenant`, mais seulement à la frontière de la
   transaction. Par l'API, la création est journalisée (MT-05) : `InterceptionConfigurationAdaptateur` ouvre déjà une transaction
   autour du gestionnaire, `TransactionDuTenant` n'est plus à la frontière, et l'interblocage remontait tel quel. Le test de
   concurrence de ST-77 appelait l'adaptateur directement et ne pouvait pas le voir.
2. **Gestes sans rapport avec ODBC.** `CREATE USER` et `DROP USER` invalident le cache de sécurité de la base ; les sessions qui
   vérifient leurs permissions au même instant s'interbloquent sur des verrous de métadonnées (`PERMISSIONS`, `SECURITY_CACHE`).
   Une simple lecture de catalogue, sous la rédaction d'une définition de surveillance, a été désignée victime.
3. **Messages ADT concurrents d'un même patient.** Deux transactions mettent à jour les mêmes séjours (`parcours.sejour`) dans
   l'ordre inverse.

Ces interblocages sont propres à la concurrence, non à une donnée fautive : la même transaction rejouée un instant plus tard réussit.

## Options
1. **Corriger chaque interblocage à sa source** (ordre des verrous, procédures ODBC). Nécessaire pour (3) à terme, impossible pour (2) :
   aucun verrou applicatif ne couvre la mise en cohérence du cache de sécurité, qui est une transaction système du moteur.
2. **Rejouer dans chaque adaptateur exposé.** C'est ce que faisait ST-77 ; il faudrait recommencer pour chaque adaptateur, et un
   adaptateur imbriqué dans une transaction appelante ne peut de toute façon pas rejouer.
3. **Rejouer à la frontière extérieure de chaque commande et de chaque requête**, par un intercepteur unique placé avant tous les
   autres.

## Décision
**Option 3.**

- `RejeuInterblocageIntercepteur` (`commun.infrastructure.persistance`) enveloppe tout `…Gestionnaire.traiter` des paquets
  `application.commande.gestionnaire` et `application.requete.gestionnaire`. Il est d'ordre `HIGHEST_PRECEDENCE`, donc extérieur à la
  transaction du journal de configuration et à celle du gestionnaire : la victime est rejouée entière, journal compris.
- `RejeuInterblocage` porte les règles :
  - **frontière** : imbriqué dans une transaction ouverte ou dans un rejeu en cours, le geste s'exécute une fois et laisse
    l'appelant rejouer l'ensemble (un gestionnaire appelé par un autre ne multiplie pas les tentatives) ;
  - **rien de validé** : une tentative qui a déjà validé une transaction d'écriture n'est jamais rejouée. Un gestionnaire qui
    enchaîne plusieurs transactions d'adaptateur referait la première ; l'interblocage remonte alors tel quel. Les lectures
    (`readOnly`) n'empêchent pas le rejeu. Le composant est un `TransactionExecutionListener`, que Spring Boot attache au gestionnaire
    de transactions ;
  - **borne** : 5 tentatives, attente croissante de 200 ms (au plus 2 s cumulées).
- `TransactionDuTenant` délègue à `RejeuInterblocage` : appelée hors de tout gestionnaire, elle se rejoue elle-même ; sous un
  gestionnaire, elle s'exécute une fois.
- L'erreur 1205 ou `40P01` est reconnue dans toute la chaîne des causes (`Interblocage.estEnCause`).

## Conséquences
- **Positives** : les trois interblocages constatés ne remontent plus à l'utilisateur ni au système émetteur ; une seule règle, au
  même endroit, pour PostgreSQL comme pour SQL Server ; les adaptateurs n'ont plus à s'en soucier.
- **Effets hors base** : seuls deux gestionnaires appellent un système externe, `ExpedierNotificationsGestionnaire` (courriel) et
  `DistribuerTransmissionsGestionnaire` (SI-SPIN, admission). Ils envoient un élément de leur file, puis enregistrent son statut
  dans sa propre transaction. Si l'enregistrement du premier élément est la victime, le rejeu le renvoie ; c'était déjà le cas
  avant cette décision, puisque la tâche planifiée suivante le reprenait faute de statut. Dès qu'un statut est validé, la tentative
  n'est plus rejouée (règle « rien de validé »). Tout nouvel appel externe direct dans un gestionnaire doit être idempotent.
- **Latence** : une victime attend au plus 2 s avant sa dernière tentative ; au-delà, l'erreur remonte comme avant.
- **Interblocage ADT (3)** : le rejeu le masque ; l'ordre de mise à jour des séjours reste à stabiliser si la fréquence croît en
  production (à suivre par le journal, où chaque rejeu laisse l'avertissement du pilote).
- **Tests** : `RejeuInterblocageTest` (règles), `RejeuInterblocageIntercepteurTest` (ordre face à un aspect transactionnel sans
  ordre) et `ComptesOdbcConcurrenceSqlServerTest` (gestionnaires réels, journal compris, lectures concurrentes, chaîne intègre sans
  entrée en double).
