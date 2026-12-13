# ADR 0065 — Second facteur obligatoire à la connexion web

- **Statut :** Accepté (13 décembre 2026, ST-73) · **Complète :** [ADR 0026](0026-authentification-par-annuaire-ldap.md),
  [ADR 0055](0055-defi-anti-robot-a-la-connexion.md), [ADR 0058](0058-palier-de-demonstration-ovh.md)

## Contexte
L'addenda 05 exige le « MFA pour la solution Web » (E-143) et confirme l'authentification par LDAP (E-124). La connexion passe par
Keycloak, fédéré à l'annuaire par LDAP (ADR 0026), après un défi anti-robot (ADR 0055). Aucun second facteur n'est demandé ; l'ADR 0058
le note comme limite du déploiement de démonstration.

## Options
1. **OTP à durée limitée (TOTP, RFC 6238) dans le flux de connexion de Keycloak**, obligatoire pour tous les comptes.
2. Second facteur porté par l'annuaire ou par Entra ID (accès conditionnel) seulement.
3. Second facteur implanté dans l'application.

## Décision
**Option 1.**
- Flux de navigateur de chaque royaume : identifiant et mot de passe (LDAP), défi anti-robot, puis **OTP obligatoire** ; un compte sans
  OTP configuré reçoit l'action requise `CONFIGURE_TOTP` à sa première connexion.
- Politique OTP : TOTP, 6 chiffres, 30 secondes, SHA-1 (compatibilité avec les applications d'authentification courantes),
  fenêtre de tolérance d'un pas.
- Quand l'organisme fédère Entra ID (ADR 0036), le second facteur peut être délégué à son accès conditionnel : le royaume accepte alors
  l'attestation `amr` du fournisseur ; cette délégation est un paramètre du royaume, pas du code.
- Royaumes versionnés (`docker/keycloak/`, `deploiement/ovh/keycloak/`) mis à jour ; les royaumes déjà importés sur OVH reçoivent le
  flux par l'API d'administration à leur prochain déploiement (ADR 0061).
- Tests : les E2E saisissent un code calculé à partir d'un secret de démonstration connu des seuls tests locaux ; aucun secret réel
  dans le dépôt.

## Conséquences
- Toute connexion web demande un second facteur ; les comptes de service (jetons de machine, MLLP) ne sont pas concernés.
- L'aide en ligne et le guide de connexion décrivent l'enrôlement et la perte d'appareil (réinitialisation par l'administrateur
  des accès, journalisée).

## Options écartées
- **Annuaire ou Entra ID seuls** : SQO authentifie par LDAP (E-124), qui n'offre pas de second facteur ; dépendrait d'un outillage de
  l'organisme non décrit.
- **Dans l'application** : réimplanterait ce que Keycloak fournit et éprouve, avec un secret de plus à protéger.
