# ADR 0036 — Fournisseur d'identité OIDC par tenant, tenant déduit de l'émetteur

- **Statut :** Proposé (25 novembre 2026) · **Story :** [MT-12](../SQO-2627-034-L_Dossier_Analyse/05_stories/MT-12/01_story_et_analyse.md)

## Contexte
La production n'accepte qu'un émetteur OIDC, l'audience n'est pas contrôlée et le tenant vient d'une revendication `locataire` que
Entra ID n'émet pas d'office. Plusieurs organisations, chacune avec son répertoire, doivent se connecter à la même plateforme.

## Options
1. **Un fournisseur par tenant au registre** ; le tenant est déduit de l'émetteur vérifié.
2. **Courtier unique (Keycloak)** fédérant les répertoires et émettant la revendication `locataire`.
3. **Application Entra multi-répertoires** (émetteur commun) et correspondance du répertoire `tid` vers le tenant.

## Décision
**Option 1.** Un émetteur est propre à un répertoire et signé : le tenant ne dépend ni d'un choix à l'écran ni d'une revendication
personnalisée. L'option 2 ajoute un composant critique à exploiter ; elle reste compatible (un royaume par tenant) et sert aux
organisations sans OIDC (annuaire LDAP, ADR 0026). L'option 3 ne sert qu'Entra ID et accepte par défaut tout répertoire.

## Conséquences
- Complète ADR 0004 : le tenant reste issu du jeton, par son émetteur ; la revendication `locataire` n'est plus qu'un contrôle.
- La portée plateforme (ADR 0011) garde son propre émetteur, jamais confondu avec celui d'un tenant.
- L'audience et l'expiration deviennent obligatoires ; les fournisseurs existants doivent déclarer leur audience avant migration.
- Les adresses saisies par l'éditeur sont appelées par le serveur : HTTPS exigé et réseaux internes refusés (SSRF), sauf profil local.
