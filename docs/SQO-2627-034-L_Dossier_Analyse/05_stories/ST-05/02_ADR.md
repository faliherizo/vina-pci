# ST-05 — Décision d'architecture

**Décisions :** statut porteur centralisé au niveau du patient ; alertes déclenchées par les mouvements
([ADR 0012](../../../adr/0012-unite-de-travail-pour-les-commandes-inter-modules.md), unité de travail) ; nouveau module `alerte` en
Spring Data JPA ([ADR 0009](../../../adr/0009-spring-data-jpa-pour-les-nouveaux-adaptateurs.md)) ; rien de figé
([ADR 0005](../../../adr/0005-configuration-dynamique-par-catalogues.md)).

- **Événement `MouvementEnregistre` publié par `parcours`** (admission, transfert), types neutres (UUID, date) ; `alerte` l'écoute de
  façon synchrone. Une alerte manquée est impossible : si sa création échoue, le message ADT passe en exception et la source le renvoie.
- **Portage dans `alerte`**, pas dans `precaution` : un portage ne prescrit aucune mesure, il signale un risque à chaque mouvement.
  Il peut citer un cas de surveillance (port publié `surveillance.RepertoireCas`), sans en dépendre.
- **Idempotence** : contrainte d'unicité (portage, séjour, moment du mouvement) ; un message rejoué ne double pas l'alerte.
- **Notification dans l'application d'abord** ; le canal courriel passera par un port (MT-08) dont l'adaptateur ne recevra que
  l'identifiant de l'alerte et un lien.
- Options écartées :
  - **Alerte calculée à la lecture** (jointure portages × séjours) : aucune trace de l'émission ni de l'accusé (EF-018).
  - **Création automatique du portage à la confirmation d'un cas** : exigerait que le code connaisse l'état « confirmé », donnée du
    tenant ; à reconsidérer avec les workflows de MT-06 (action configurée sur une transition).
  - **Écoute après validation de la transaction** (`@TransactionalEventListener`) : perte possible sans boîte d'envoi.

## Conséquences
- `parcours` publie désormais un événement : ses gestionnaires d'admission et de transfert reçoivent le publicateur.
- CA-4 (courriel) est livré avec MT-08.

## Statut
Acceptée (11 novembre 2026).
