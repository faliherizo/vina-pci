# ST-01 — Décision d'architecture

**Décisions :** [ADR 0001](../../../adr/0001-monolithe-modulaire.md) (module `integration` dans le monolithe, derrière des
ports) ; [ADR 0009](../../../adr/0009-spring-data-jpa-pour-les-nouveaux-adaptateurs.md) (Spring Data JPA / Hibernate).

- `integration` orchestre : analyse du message HL7 v2 (aucune bibliothèque tierce : un analyseur de segments, champs,
  composantes et répétitions suffit au sous-ensemble ADT), puis appelle les ports publiés de `patient` (rapprochement par
  empreinte, création), `organisation` (unité de l'installation) et `parcours` (séjours, mouvements). Aucun module n'accède aux
  tables d'un autre.
- Le transport ESV2 étant inconnu (Q-07), la réception est une route HTTP authentifiée (`text/plain` HL7) ; un adaptateur MLLP
  ou ESV2 se branchera derrière le même cas d'utilisation.
- Aucun message brut n'est conservé (ENF-021) ; l'idempotence repose sur `(locataire, connecteur, MSH-10)`.
- Options écartées : bibliothèque HAPI HL7v2 (dépendance lourde pour 4 événements, à réévaluer pour ORU/ST-01 bis) ; stockage
  du message brut chiffré pour retraitement (plus de surface PHI ; la source renvoie le message corrigé).

## Statut
Acceptée.
