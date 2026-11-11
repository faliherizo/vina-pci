# ST-01 bis — Décision d'architecture

**Décisions :** [ADR 0001](../../../adr/0001-monolithe-modulaire.md) (module `laboratoire`),
[ADR 0009](../../../adr/0009-spring-data-jpa-pour-les-nouveaux-adaptateurs.md) (Spring Data JPA / Hibernate),
[ADR 0012](../../../adr/0012-unite-de-travail-pour-les-commandes-inter-modules.md) (atomicité du message).

- **`integration` reste l'orchestrateur du protocole** : l'analyseur HL7 v2 devient polymorphe (`MessageHl7` scellé :
  `MessageAdt`, `MessageOru`), le rapprochement d'identité est extrait de l'ADT et partagé, puis le résultat est remis au port
  publié `laboratoire.application.port.ReceptionResultats` en **types neutres** (UUID et codes texte).
- **`laboratoire` porte le sens métier** : paramètres du tenant (catalogues désignés, codes d'observation), traduction par les
  correspondances (port publié `referentiel` `ValeursCatalogue#resoudre`, par **identifiant** de catalogue, jamais par nom), cycle
  des statuts et versions. L'agrégat `Resultat` conserve ses versions ; la persistance stocke les organismes d'une version en
  tableau PostgreSQL `uuid[]` (Hibernate 7 natif), ce qui évite une collection imbriquée dans une collection d'éléments.
- `parcours` publie `RepertoireSejours` (lecture d'un séjour par numéro dans une installation) : `integration` vérifie le séjour
  et son patient sans lire les tables de `parcours`.
- Options écartées :
  - **HAPI HL7v2** (réévaluée comme prévu par l'ADR de ST-01) : 3 segments utiles de plus (`OBR`, `OBX`, `SPM`) ne justifient
    pas une dépendance lourde ni sa surface de vulnérabilités ; à reconsidérer si ST-10 importe des versions HL7 hétérogènes.
  - **Traduction des codes dans `integration`** : mettrait la connaissance des catalogues de laboratoire hors de son module.
  - **Liste figée de codes LOINC d'organisme** : contraire à l'ADR 0005 ; les codes locaux des SIL (Q-34) l'auraient rendue fausse.

## Statut
Acceptée.
