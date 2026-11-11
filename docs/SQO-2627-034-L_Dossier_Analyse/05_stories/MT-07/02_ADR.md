# MT-07 — Décision d'architecture

**Décisions :** [ADR 0007](../../../adr/0007-permissions-codees-roles-configurables.md) (permissions codées, rôles du tenant),
appliquée ici ; [ADR 0009](../../../adr/0009-spring-data-jpa-pour-les-nouveaux-adaptateurs.md) (Spring Data JPA / Hibernate).

- La résolution des permissions passe par le port `ResolutionPermissions` (commun.application.port), implanté par le module
  `identite` ; `ConvertisseurJeton` l'appelle pour tout jeton de tenant (la revendication `permissions` y est ignorée).
- Les permissions connues du logiciel sont **déclarées par chaque module** avec ses règles d'accès (`ReglesAcces#permissions`)
  et collectées dans un catalogue : ajouter un module ajoute ses permissions sans toucher à `identite` (principe ouvert/fermé).
- La portée « installation » est exposée par le port `PorteeUtilisateur` (commun) : `organisation` filtre ses données selon
  les installations autorisées pour la permission en jeu.
- L'administrateur initial est lu dans le registre des tenants (`RegistreLocataires#estAdministrateurInitial`, MT-01).
- Options écartées : permissions dans le jeton (non révocables avant expiration, contraire à CA-4) ; cache des permissions
  (révocation différée) ; rôles codés (contraire à ADR 0005 / ADR 0007).

## Statut
Acceptée.
