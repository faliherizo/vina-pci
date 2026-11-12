# ST-03 — Décision d'architecture

**Décisions :** règles déclaratives versionnées ([ADR 0005](../../../adr/0005-configuration-dynamique-par-catalogues.md)) ;
[ADR 0009](../../../adr/0009-spring-data-jpa-pour-les-nouveaux-adaptateurs.md) (module `surveillance` en Spring Data JPA) ;
[ADR 0012](../../../adr/0012-unite-de-travail-pour-les-commandes-inter-modules.md) (unité de travail).

- **Critères = types fermés du code, paramètres = données** : un critère est un type scellé du domaine (`ORGANISME`, `SPECIMEN`,
  `DELAI_ADMISSION`) dont les paramètres (valeurs de catalogue, seuils) sont stockés en JSON typé ; aucune expression ni code
  n'est interprété. Ajouter un type de critère = ajouter une classe et sa stratégie (OCP), jamais modifier une définition.
- **Évaluation synchrone par événement de domaine** : `laboratoire` publie `ResultatRecu` (types neutres) ; `surveillance`
  l'écoute dans la même transaction que la réception. Un échec d'évaluation place le message en exception (la source le renvoie) :
  aucun résultat n'échappe à l'évaluation, sans file d'attente à construire.
- **Faits lus par ports publiés** : séjour et admission (`parcours.RepertoireSejours`), catalogues désignés et historique des
  résultats (`laboratoire.CataloguesLaboratoire`, `laboratoire.HistoriqueResultats`) ; `surveillance` ne lit aucune table voisine.
- Options écartées :
  - **Moteur de règles générique** (Drools, expressions SpEL) : surface d'injection, règles opaques à l'approbation PCI.
  - **Évaluation asynchrone après validation** (file, `@TransactionalEventListener`) : perte possible d'évaluations sans outbox ;
    à reconsidérer si la latence de réception dépasse son SLO.
  - **Évaluation en lot nocturne** : contraire à EF-001 (temps réel).

## Statut
Acceptée (11 novembre 2026).
