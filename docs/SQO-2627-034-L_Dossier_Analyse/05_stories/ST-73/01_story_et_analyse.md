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
| CA-1 | Le flux de navigateur de chaque royaume versionné exige un OTP (TOTP 6 chiffres, 30 s) après le mot de passe et le défi anti-robot. | `RoyaumesVersionnesTest` (`identite-oidc`, lecture des quatre royaumes versionnés : flux et politique OTP) |
| CA-2 | Un compte sans OTP reçoit `CONFIGURE_TOTP` à sa première connexion ; après enrôlement, un code faux refuse la connexion sans dire lequel des facteurs a échoué. | `DefiAntiRobotKeycloakIT` (Keycloak 26.8.2 réel : enrôlement, code juste, code faux), E2E `st14-authentification` |
| CA-3 | Les E2E ouvrent la session en saisissant un code calculé depuis un secret de démonstration local ; aucun secret réel dans le dépôt. | `e2e/src/secondFacteur.ts` (code RFC 6238 calculé depuis le secret publié par la page d'enrôlement), E2E `st14-authentification` |
| CA-4 | Les royaumes déjà importés sur OVH reçoivent le flux au déploiement (ADR 0061), sans écraser les comptes. | Étape « second facteur des royaumes » de `deploiement/pipeline/ovh.mjs` et ses tests (exécution rejouée, idempotente) ; essai de connexion OVH après déploiement |
| CA-5 | Écrans d'enrôlement et de saisie du code : axe-core à 0, 4 largeurs, cibles de 44 px, français et anglais. | E2E `st14-authentification` (axe-core sur le formulaire du code) |

## Conception
- **Royaumes** (`docker/keycloak/pci-demo-realm.json`, `deploiement/ovh/keycloak/pci-{demo,plateforme}-realm.json`) : politique OTP
  `totp`, HmacSHA1, 6 chiffres, 30 s, `lookAhead` 1, `codeReusable` faux ; exécution `auth-otp-form` **REQUIRED** (priorité 20) dans le
  sous-flux `pci-navigateur formulaires`, après le formulaire anti-robot (priorité 10). Un compte sans OTP reçoit l'action requise
  `CONFIGURE_TOTP` par le formulaire lui-même : aucune action requise à poser compte par compte.
- **Déploiement OVH** (ADR 0061) : l'import partiel saute les flux existants ; l'étape `etapeSecondFacteur` règle donc la politique OTP
  et ajoute l'exécution par `kcadm` si elle manque, puis la rend obligatoire **avec sa priorité (20)** : un PUT sans priorité la remet à
  0 dans Keycloak 26.8, et l'OTP passerait alors avant l'identification (connexion impossible). L'étape relit enfin le sous-flux et
  échoue si l'ordre ou l'exigence diffèrent des royaumes versionnés ; une lecture en échec ne crée rien. Rejouable : elle remet en ordre
  un état partiel. Le retour arrière des images ne défait pas la configuration de Keycloak (en base) : relancer le déploiement suffit.
  Les comptes existants enrôlent leur appareil à la connexion suivante ; aucun mot de passe touché.
- **Thème `pci`** : `login-config-totp.ftl` surchargé, copie du gabarit `keycloak.v2` dont les libellés désignaient un identifiant
  absent (`form-vertical-name`) ; les champs du code et du nom de l'appareil ont désormais leur libellé (axe-core `label`).
- **Message d'échec** : celui de Keycloak (« Code d'authentification invalide ») n'indique pas lequel des facteurs a échoué au-delà de
  l'étape courante ; le mot de passe a déjà été accepté à ce stade, ce que la page de saisie du code révèle par construction (limite connue
  de tout second facteur séquentiel, acceptée dans l'ADR 0065).

## Sécurité (OWASP ASVS 5.0, V6)
- Code à usage unique non rejouable (`codeReusable: false`) ; fenêtre de tolérance d'un pas ; force brute couverte par la protection du
  royaume (5 échecs → 15 min), qui compte aussi les codes faux.
- Secret TOTP jamais journalisé ni versionné : les E2E le lisent dans la page d'enrôlement et le perdent à la fin du test.
- Administration de Keycloak non relayée par nginx (`/oidc/admin` → 404) : la remise à zéro du second facteur passe par la console ou
  l'API, en direct sur le conteneur.

## Statut
Réalisé (13 décembre 2026).
- `RoyaumesVersionnesTest` 8/8 ; `DefiAntiRobotKeycloakIT` 7/7 contre Keycloak 26.8.2 (dont enrôlement, ouverture de session par code,
  refus d'un code faux) ; `identite-oidc` : portes JaCoCo atteintes.
- Pipeline OVH : `npm test` 110/110, `ovh.mjs` à 100 % ; le faux `kcadm` imite Keycloak 26.8 (création DISABLED, priorité remise à 0
  sans `priority`, lecture triée) : état partiel remis en ordre, lecture en échec sans création.
- CA-4 contre Keycloak 26.8.2 réel (pile locale, royaume `pci-demo`, partie de l'étape générée) : OTP retiré puis rétabli en priorité
  20 REQUIRED ; rejouée sans création ; état défectueux de l'ancienne étape (priorité 0) reproduit puis réparé. Non automatisé :
  l'essai de connexion OVH après déploiement reste à faire.
- E2E `st14-authentification` réécrit : premier passage avec enrôlement, connexion suivante par code, refus d'un code faux. Ces tests
  partagent le compte unique de l'annuaire (`developpeur-local`) : ils s'exécutent à la file, sur la seule largeur 1280 ; le tableau de
  bord atteint reste contrôlé aux 4 largeurs par `ecrans.spec.ts`.
  Joué contre la pile conteneurisée : 16 réussis, 12 sautés (tests du compte unique hors largeur 1280), trois fois de suite ; un échec
  isolé observé juste après le redémarrage de Keycloak. Axe-core à 0 sur les formulaires d'enrôlement et de saisie du code.
- Image `identite-oidc` : `RoyaumesVersionnesTest` exclu de la construction (contexte limité au module) ; il tourne dans la chaîne, dont
  le filtre de chemins couvre désormais les royaumes de `docker/keycloak/` et `deploiement/ovh/keycloak/`.
- **Écart CA-5** : les pages d'enrôlement et de code sont celles du thème `keycloak.v2` (parent du thème `pci`, gabarit d'enrôlement
  corrigé) ; axe-core est vérifié sur leurs deux formulaires en largeur 1280 seulement, et la traduction anglaise est celle de Keycloak.
- **Écart CA-3** : les E2E de l'application ouvrent toujours leur session par jeton de développement (ADR 0018) ; seul `st14` passe
  par Keycloak et saisit le code.
- **Déployé sur OVH** (13 décembre 2026, livraison 49183321973) : étape « second facteur des royaumes » réussie, relecture comprise ;
  connexion de `conseillere-demo` vérifiée par Playwright jusqu'à la page d'enrôlement (`required-action`, libellé du code lié), sans
  enrôler d'appareil. **Chaque compte de démonstration OVH enrôle désormais une application d'authentification à sa première
  connexion** ; les films de démonstration qui passent par Keycloak devront en tenir compte.
- La livraison a d'abord été bloquée par CVE-2026-136270 (glibc de l'image officielle Keycloak), levée par l'[ADR 0066](../../../adr/0066-socle-de-l-image-keycloak-reconstruit.md).
