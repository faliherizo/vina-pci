# ST-73 — Second facteur obligatoire à la connexion web

| Épopée | Modules | Exigences |
|---|---|---|
| Sécurité, identité | Royaumes Keycloak (`docker/keycloak/`, `deploiement/ovh/keycloak/`), E2E (`e2e/src/session.ts`), aide en ligne | Réponse **E-143** (addenda 05), E-124 ; B.10.11, B.10.19 ; [ADR 0065](../../../adr/0065-second-facteur-obligatoire-a-la-connexion.md) |

## Récit
En tant que responsable de la sécurité de l'information, je veux que toute connexion à la solution web demande un second facteur,
afin qu'un mot de passe dérobé ne suffise pas à accéder à des renseignements de santé.

## Validation au regard du besoin
- **E-143** : « MFA pour la solution Web. » **E-124** : authentification par LDAP. Le second facteur s'ajoute au flux de Keycloak
  fédéré à l'annuaire, après le défi anti-robot (ADR 0055).
- Demande antérieure de l'utilisateur (8 décembre 2026) : OTP dans les royaumes, OVH compris.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Le flux de navigateur de chaque royaume versionné exige un OTP (TOTP 6 chiffres, 30 s) après le mot de passe et le défi anti-robot. | `RoyaumesKeycloakTest` (lecture des royaumes versionnés) |
| CA-2 | Un compte sans OTP reçoit `CONFIGURE_TOTP` à sa première connexion ; après enrôlement, un code faux refuse la connexion sans dire lequel des facteurs a échoué. | Intégration Keycloak (`identite-oidc`), E2E `st73-second-facteur` |
| CA-3 | Les E2E ouvrent la session en saisissant un code calculé depuis un secret de démonstration local ; aucun secret réel dans le dépôt. | `e2e/src/session.ts`, E2E ciblés |
| CA-4 | Les royaumes déjà importés sur OVH reçoivent le flux au déploiement (ADR 0061), sans écraser les comptes. | Essai de connexion OVH (Playwright) |
| CA-5 | Écrans d'enrôlement et de saisie du code : axe-core à 0, 4 largeurs, cibles de 44 px, français et anglais. | E2E `st73-second-facteur` |

## Statut
À réaliser.
