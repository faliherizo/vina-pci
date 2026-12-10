# ADR 0062 — Un rôle est redéfini par une personne qui ne le détient pas

- **Statut :** Accepté (10 décembre 2026, ST-69) · **Complète :** [ADR 0007](0007-permissions-codees-roles-configurables.md),
  [ADR 0037](0037-attribution-par-une-autre-personne.md)

## Contexte
ST-69 permet de modifier les permissions d'un rôle existant et de retirer un rôle. Les permissions se résolvent côté serveur à
chaque requête (MT-07) : une modification prend effet immédiatement pour **tous** les détenteurs du rôle.
L'ADR 0037 interdit de s'attribuer un rôle à soi-même. Sans règle supplémentaire, un administrateur des accès pourrait contourner
cette interdiction en ajoutant `patient.identifiant.demasquer` au rôle qu'il détient déjà.

## Options
1. **Refuser la redéfinition d'un rôle par l'un de ses détenteurs**, quelle que soit la portée de l'attribution.
2. N'autoriser que les retraits de permissions sur un rôle détenu (réduction de droits) : plus souple, mais deux règles à
   expliquer et à tester, pour un cas rare.
3. Double approbation de toute redéfinition : la plus sûre ; elle exige un circuit d'approbation des rôles qui n'existe pas.
4. Rôles figés après création (supprimer et recréer) : oblige à retirer puis réattribuer chaque utilisateur, sans trace de la
   continuité du rôle.

## Décision
**Option 1.** `PolitiqueRedefinitionRole` (domaine) refuse avec `identite.role.detenu-par-le-demandeur` (422).
Le code d'un rôle est immuable : seuls le nom et les permissions changent.
Un rôle ne se retire que si aucune attribution ne le désigne (409 `identite.role.encore-attribue`). Ses détenteurs ne perdent
donc jamais leurs droits sans qu'on retire d'abord leurs attributions, et personne ne peut retirer un rôle qu'il détient.

## Conséquences
- Redéfinition et retrait sont journalisés (ADR 0013, `identite.role.modifier`, `identite.role.retirer`).
- Le rôle de l'administrateur des accès ne se modifie que par un autre administrateur. Un administrateur seul crée un nouveau
  rôle. Au démarrage du tenant, il peut se l'attribuer (exception de l'ADR 0037).
- Changeset `pci:identite:005-redefinition-role` : `UPDATE (nom)` sur `identite.role` et `DELETE` sur `identite.role` et
  `identite.permission_role` pour le rôle applicatif. La RLS forcée reste en place.
- Une attribution concurrente au retrait est tranchée par la clé étrangère `attribution_role_fk`, traduite en 409.
- Risque accepté, comme pour l'ADR 0037 : deux administrateurs complices peuvent étendre mutuellement leurs rôles. Le journal
  de configuration en garde la trace, et l'option 3 reste possible ensuite.
