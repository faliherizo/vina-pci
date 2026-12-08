# ADR 0055 — Défi anti-robot par preuve de travail sur le formulaire de connexion (B.10.19)

- **Statut :** Accepté (sous réserve de Q-65 : portée des « services externes ») · **Date :** 2026-12-07 · **Story :** ST-55
- **Complète :** [ADR 0026](0026-authentification-par-annuaire-ldap.md) (Keycloak fédéré à l'annuaire), dont la puce « CAPTCHA (B.10.19)
  et MFA : fonctions de Keycloak, activables par royaume » est remplacée par la présente décision pour le CAPTCHA.

## Contexte et problème
Le critère obligatoire **B.10.19** exige que « l'authentification aux services externes [soit] protégée par un dispositif CAPTCHA ».
La question **Q-65** (que recouvrent les « services externes » ?) est restée sans réponse. Hypothèse retenue : le service externe est
l'**écran de connexion** de la solution, seul point d'authentification joignable hors du réseau de l'organisme ; l'API n'authentifie
personne (serveur de ressources OIDC, ADR 0026) et n'a donc rien à protéger de plus.

Contraintes :
- **Accessibilité** : la plateforme vise WCAG 2.2 AA et SGQRI 008 3.0. Le critère **3.3.8 Authentification accessible (minimum)**,
  niveau AA, interdit d'exiger un test de fonction cognitive (reconnaître des caractères, résoudre une énigme, choisir des images) à
  une étape d'authentification, sauf alternative ; un CAPTCHA visuel ou sonore classique y contrevient ou impose une alternative.
- **Loi 25 et hébergement au Québec** : aucun renseignement (adresse IP, empreinte du navigateur, comportement) ne doit partir chez
  un tiers hors Québec pour « noter » la personne qui se connecte.
- **Pas de dépendance à un service en ligne** : la connexion doit fonctionner dans l'installation dédiée de l'organisme (ADR 0024),
  y compris si l'accès sortant vers Internet est fermé.
- Keycloak 26.8.2 ne fournit aucun CAPTCHA sur le formulaire de connexion : ses authentificateurs reCAPTCHA
  (`registration-recaptcha-action`, `registration-recaptcha-enterprise`) ne valent que pour le **formulaire d'inscription**, désactivé
  ici, et dépendent de Google.
- **MT-12 (Entra ID)** : quand un tenant se connecte par Entra ID, la page de connexion est celle de Microsoft, hors de notre portée ;
  la protection contre les robots y relève de Microsoft (détection d'attaques, MFA, accès conditionnel du répertoire du client).

## Options envisagées
1. **reCAPTCHA (Google) ou hCaptcha** sur un formulaire de connexion personnalisé.
2. **Cloudflare Turnstile** ou **Friendly Captcha** (service hébergé).
3. **CAPTCHA visuel auto-hébergé** (image de caractères déformés, avec alternative sonore).
4. **Défi par preuve de travail, implémenté par nous** (principe d'ALTCHA) : le serveur émet un défi, le navigateur le résout en
   arrière-plan, le serveur vérifie avant le mot de passe.
5. **Ne rien ajouter** et invoquer la détection des attaques par force brute de Keycloak (B.8.6) comme « dispositif ».
6. **Bibliothèque ALTCHA** (composant web et vérificateur Java tiers) plutôt qu'une implémentation propre.

## Décision
**Option 4.** Un authentificateur Keycloak (SPI `AuthenticatorFactory`) **remplace « Username Password Form »** dans un flux navigateur
dédié du royaume (`pci-navigateur`), et un **thème de connexion `pci`** (héritier de `keycloak.v2`) ajoute au formulaire le champ caché
et le script de résolution.

- **Défi** : sel aléatoire de 128 bits ; nombre secret tiré uniformément dans `[0, borne]` ; empreinte `SHA-256(sel + nombre)` ;
  échéance. Le défi (sans le nombre secret) est conservé dans les **notes de la session d'authentification** Keycloak, côté serveur.
- **Vérification, avant le mot de passe** : la réponse est lue, le défi en attente est **retiré** (usage unique, quelle que soit
  l'issue), puis l'échéance et l'exactitude sont contrôlées (comparaison à temps constant). Échec → formulaire réaffiché avec un
  message qui dit quoi faire, et **un nouveau défi** ; l'identifiant et le mot de passe ne sont pas examinés. Le refus est rendu par
  `forceChallenge`, **jamais par `failureChallenge`** : un échec de flux fait consigner par Keycloak un échec de connexion
  (`logFailure`) au compte nommé par la note `ATTEMPTED_USERNAME`, qu'un essai antérieur de la même session a pu laisser. Ainsi un
  refus du défi n'alimente jamais le verrouillage de compte (B.8.6), ce qui évite qu'un robot verrouille un compte sans résoudre le
  défi (preuves : `FormulaireConnexionAntiRobotTest#doitRefuserLeDefiSansJamaisImputerDEchecALaDetectionDesAttaquesParForceBrute`
  et `DefiAntiRobotKeycloakIT`, compteur `numFailures` inchangé).
- **Contournements à fermer par configuration** : le défi garde le formulaire du navigateur, pas les autres chemins vers un mot de
  passe. **`directAccessGrantsEnabled=false` est obligatoire sur chaque client** du royaume (l'octroi « password » d'OAuth vérifie le
  mot de passe sans formulaire) ; la console de l'éditeur s'en tient au client `admin-cli` du royaume `master`, hors des royaumes des
  tenants. Une **clé d'accès (passkey)** soumise par le formulaire (champ `authenticatorData`) est traitée par Keycloak avant
  `validateForm` et ne passe donc pas par le défi : c'est acceptable, l'authentification par clé d'accès étant cryptographique et non
  devinable ; le royaume de démonstration n'active pas les clés d'accès, et leur activation relève de Q-65 (MFA).
- **Navigateur** : le script résout le défi dès l'affichage (Web Crypto, `crypto.subtle.digest` ; repli JavaScript FIPS 180-4 hors
  contexte sécurisé) et retient une soumission faite avant la fin. Une zone `role="status"` annonce « Vérification anti-robot en cours… »
  puis « … terminée ». **Aucune action, aucun casse-tête** : 3.3.8 est satisfait sans alternative. Sans JavaScript, un avertissement
  `<noscript>` l'explique et le serveur refuse la connexion (« activez JavaScript »).
- **Difficulté paramétrable** par la configuration de l'exécution, dans la console d'administration du royaume (`pci.defi.borne`,
  défaut 100 000 : ~50 000 empreintes en moyenne, de l'ordre d'une demi-seconde sur un poste ordinaire ; `pci.defi.validite-secondes`,
  défaut 600). Hors limites → erreur typée.
- **Conception** (paquets de l'ADR 0002) : domaine pur — `domaine.valeur` (`DefiAntiRobot`, `ParametresDefi`, `Verdict`),
  `domaine.service` (`ServiceDefiAntiRobot`, `FonctionEmpreinte`), `domaine.port` (`RegistreDefi`, `SourceAleatoire`),
  `domaine.exception` (exceptions typées à `code` stable) — horloge et aléatoire injectés ; application
  (`application.commande.gestionnaire.GardeAntiRobot`) ; infrastructure Keycloak (`infrastructure.keycloak.adaptateur` :
  authentificateur, registre des notes de session, vue, messages ; `infrastructure.config` : fabriques). Ces règles sont exécutables
  (`ArchitectureTest` du module, ArchUnit). Une note de session altérée est tenue pour un défi absent. Points d'extension de `UsernamePasswordForm` 26.8.2 vérifiés dans ses sources :
  `challenge(contexte, donnees)` (affichage) et `validateForm(contexte, donnees)` (soumission).
- **Livraison** : module Maven autonome `identite-oidc/` (Java 21, dépendances Keycloak `provided`, portes JaCoCo : 96 % des lignes par
  classe, 100 % lignes et branches pour le domaine ; tests Node du script à 100 % lignes, branches et fonctions ; PIT du domaine,
  MSI ≥ 90 %, profil `pitest` ; intégration sur un Keycloak 26.8.2 réel, profil `integration`). Le **thème est livré dans le même
  JAR** (`META-INF/keycloak-themes.json`) ; `identite-oidc/Dockerfile`, aux images épinglées par empreinte, lance les tests du module,
  part de `quay.io/keycloak/keycloak:26.8.2`, y dépose le JAR et lance `kc.sh build`. Le royaume de
  démonstration déclare le flux, la configuration et le thème.

## Justification des options écartées
- **1 (reCAPTCHA, hCaptcha)** : transfert de l'adresse IP et de signaux comportementaux chez un tiers hors Québec (Loi 25, évaluation
  des facteurs relatifs à la vie privée), dépendance à un service en ligne, défis visuels contraires à 3.3.8 sans alternative.
- **2 (Turnstile, Friendly Captcha hébergé)** : plus accessibles, mais même transfert hors Québec et même dépendance réseau.
- **3 (CAPTCHA visuel auto-hébergé)** : contraire à 3.3.8 sans alternative ; l'alternative sonore est elle-même un test cognitif ;
  faible contre la reconnaissance automatique de caractères.
- **5 (verrouillage seul)** : ne répond pas à la lettre de B.10.19 (un « dispositif CAPTCHA ») et, seul, permet à un robot de
  verrouiller des comptes légitimes.
- **6 (bibliothèque ALTCHA)** : composant web et vérificateur tiers à intégrer au thème Keycloak, à suivre en sécurité et en licence ;
  le principe tient en quelques dizaines de lignes testables, que nous maîtrisons entièrement.

## Conséquences
- (+) B.10.19 couvert sous l'hypothèse de Q-65, sans service tiers, sans donnée hors Québec, sans casse-tête (3.3.8).
- (+) Coût marginal pour une personne (une demi-seconde, en arrière-plan) ; coût linéaire pour un robot qui multiplie les essais, en
  plus du verrouillage de compte.
- (+) Réglages par royaume (donc par tenant), dans la console d'administration, sans redéploiement.
- (−) Une preuve de travail **ralentit** un robot, elle ne l'arrête pas : un attaquant disposé à payer le calcul passe. C'est le compromis
  assumé d'un dispositif accessible ; il s'ajoute au verrouillage (B.8.6) et à la journalisation des refus (événement
  `defi_anti_robot_refuse` du royaume).
- (−) `login.ftl` du thème est une copie du gabarit parent : à comparer avec celui de `keycloak.v2` à chaque montée de version de
  Keycloak (le point d'extension Java est vérifié par les tests du module).
- (−) JavaScript devient obligatoire pour se connecter (avertissement explicite) ; les postes de l'organisme l'ont déjà, la plateforme
  étant une application web monopage.
- (−) Les cibles de 44 px et les contrôles axe-core de la page entière de Keycloak ne sont pas couverts par cette décision : seul le
  formulaire, qui porte les ajouts, est contrôlé par l'E2E ST-14 (écart déjà noté par l'ADR 0026).
- **Hors portée** : MFA (Q-65) ; connexion par Entra ID (MT-12, page de Microsoft) ; inscription en libre-service (désactivée).
