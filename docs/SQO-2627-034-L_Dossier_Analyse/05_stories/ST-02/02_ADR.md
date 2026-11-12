# ST-02 — Décision d'architecture

**Décisions :** décision humaine obligatoire ; workflow configurable ([ADR 0005](../../../adr/0005-configuration-dynamique-par-catalogues.md)) ;
module `surveillance` en Spring Data JPA ([ADR 0009](../../../adr/0009-spring-data-jpa-pour-les-nouveaux-adaptateurs.md)).

- **Workflow minimal propre aux cas, données du tenant** : catalogue des états et catalogue des motifs **désignés**, état initial,
  transitions (départ → arrivée) stockés dans les paramètres de surveillance (JSON typé). Le code ne connaît que la mécanique
  (une transition est permise ou non) ; aucun état n'y est nommé. MT-06 généralisera ce mécanisme sans changer le contrat d'API.
- **État courant calculé** : un cas sans décision est dans l'état initial **en vigueur** ; seule une décision fixe un état.
  Changer l'état initial ne réécrit donc aucun cas.
- **Décisions en ajout seul**, distinctes du cas : la table `decision_cas` n'accorde que `SELECT, INSERT` au rôle applicatif ;
  l'historique ne peut pas être réécrit (EF-018).
- **Verrou optimiste par numéro de version + verrou de ligne** : le client rappelle la version lue ; l'adaptateur verrouille la
  ligne (`PESSIMISTIC_WRITE`) avant de comparer. Une seule de deux décisions concurrentes passe, l'autre reçoit 409.
- **Un seul agrégat `Cas`** pour les cas détectés (ST-03) et déclarés : l'origine est un type scellé (`Detection` avec la version
  appliquée, `Declaration` avec son auteur). Le registre, les éclosions (ST-06) et les indicateurs (ST-08) les traitent ensemble.
- Options écartées :
  - **Attendre MT-06** (moteur de workflow générique) : bloque EF-014 et EF-018 ; le contrat d'API reste le même après MT-06.
  - **États codés (`CONFIRME`, `EXCLU`)** : contraire à ADR 0005 ; chaque établissement nomme ses états et motifs.
  - **`@Version` Hibernate seul** : l'échec n'apparaît qu'au `flush` ou à la validation de la transaction, hors de l'adaptateur ;
    le verrou de ligne rend la comparaison déterministe et testable.
  - **Deux agrégats (cas détecté, cas déclaré)** : dédouble registre, portée et décisions sans différence de comportement.

## Conséquences
- La configuration du workflow n'est pas encore versionnée ni approuvée (MT-05) : chaque modification est immédiate.
- Un état retiré de son catalogue reste affiché sur les cas qui le portent ; il n'est plus proposé comme arrivée.

## Statut
Acceptée (11 novembre 2026).
