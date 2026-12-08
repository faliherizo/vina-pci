# ST-55 — Défi anti-robot accessible sur la page de connexion (CAPTCHA des services externes)

| Épopée | Modules | Exigences |
|---|---|---|
| Sécurité | Fournisseur d'identité (nouveau module Maven autonome `identite-oidc/` : authentificateur Keycloak et thème de connexion `pci`), pile conteneurisée (image `identite-oidc`, royaume de démonstration), E2E ST-14 ; aucun module de l'API ni du client touché | **B.10.19** (obligatoire) ; Q-65 (sans réponse) ; B.8.6 (verrouillage, inchangé) ; WCAG 2.2 AA, critère **3.3.8** ; SGQRI 008 3.0 ; Loi 25 ; [ADR 0026](../../../adr/0026-authentification-par-annuaire-ldap.md), [ADR 0055](../../../adr/0055-defi-anti-robot-a-la-connexion.md) |

## Récit
En tant qu'organisme qui expose la page de connexion de la plateforme hors de son réseau, je veux que cette page refuse les
soumissions automatisées par un dispositif anti-robot, sans casse-tête ni service tiers, afin de satisfaire B.10.19 sans gêner le
personnel — y compris les personnes qui ne peuvent pas résoudre un test visuel ou cognitif — et sans transmettre de données hors
Québec.

## Validation au regard du besoin
- **B.10.19** : « Le SOUMISSIONNAIRE doit s'assurer que l'authentification aux services externes est protégée par un dispositif
  CAPTCHA. » Critère obligatoire, jusqu'ici reporté par ST-14 (« fonctions de Keycloak, non activées »).
- **Q-65** (portée des « services externes ») est restée sans réponse. **Hypothèse retenue** : le service externe est l'**écran de
  connexion** de la solution, seul point d'authentification joignable hors du réseau de l'organisme. L'API n'authentifie personne
  (serveur de ressources OIDC, ADR 0026) ; les écouteurs MLLP et les clés d'extraction ne sont pas des authentifications de personnes
  par formulaire.
- **Accessibilité (WCAG 2.2, 3.3.8 Authentification accessible, niveau AA)** : aucune étape d'authentification ne doit exiger un test
  de fonction cognitive. Un CAPTCHA visuel ou sonore y contrevient ; une **preuve de travail** résolue par le navigateur, sans action
  de la personne, y satisfait sans alternative. L'état est annoncé par une zone `role="status"` (4.1.3 Messages d'état).
- **Loi 25** : aucun service tiers ne « note » la personne (pas d'adresse IP ni d'empreinte du navigateur envoyée hors Québec).
- **Keycloak 26.8.2** n'offre aucun CAPTCHA sur la connexion (reCAPTCHA seulement pour l'inscription, désactivée, et chez Google) :
  le dispositif est un **authentificateur maison** (SPI) qui remplace « Username Password Form », plus un **thème** qui ajoute le champ
  et le script. Points d'extension vérifiés dans les sources de `keycloak-services` 26.8.2 : `UsernamePasswordForm#challenge(contexte,
  donnees)` (premier affichage) et `UsernamePasswordForm#validateForm(contexte, donnees)` (soumission, avant `validateUserAndPassword`).
- **MT-12 (Entra ID)** : un tenant qui se connecte par Entra ID passe par la page de Microsoft, hors de notre portée (ADR 0055).
- **B.8.6 (verrouillage)** inchangé : un refus du défi ne compte jamais dans le verrouillage, même après un essai antérieur de la
  même session qui a nommé un compte (note `ATTEMPTED_USERNAME`) : le formulaire est réaffiché par `forceChallenge`, qui ne consigne
  aucun échec, et non par `failureChallenge`, qui ferait appeler `logFailure` par Keycloak. Le verrouillage s'applique aux essais qui
  ont résolu le défi.
- **Contournements fermés par configuration** (ADR 0055) : `directAccessGrantsEnabled=false` obligatoire sur chaque client du royaume
  (l'octroi « password » ne passe pas par le formulaire) ; une clé d'accès (`authenticatorData`) est traitée par Keycloak avant
  `validateForm`, sans défi, ce qui est acceptable pour une authentification cryptographique (non activée dans le royaume de
  démonstration, relève de Q-65).
- **Hors de cette story** : MFA (Q-65) ; inscription en libre-service (désactivée) ; cibles de 44 px et axe-core sur la page entière
  de Keycloak (écart déjà nommé par l'ADR 0026 ; seul le formulaire, qui porte les ajouts, est contrôlé).

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | À chaque affichage du formulaire de connexion, un **défi** est émis (sel aléatoire de 128 bits, empreinte SHA-256 de sel + nombre secret, borne, échéance), conservé côté serveur dans les notes de la session d'authentification, **sans le nombre secret**, et publié à la page. | `FormulaireConnexionAntiRobotTest#doitPresenterUnDefiAuPremierAffichageDuFormulaire`, `ServiceDefiAntiRobotTest#doitEmettreUnDefiDontLEmpreinteEstCelleDuSelEtDuNombreSecret`, `RegistreDefiNotesSessionTest#doitConserverLeDefiSansNombreSecretDansLesNotesDeLaSession`, E2E `st14-authentification` (ST-55, 1ᵉʳ test) |
| CA-2 | Une réponse juste, dans le délai, est acceptée : l'identifiant et le mot de passe sont alors vérifiés comme avant (connexion réelle par l'annuaire). | `FormulaireConnexionAntiRobotTest#doitVerifierLIdentifiantEtLeMotDePasseQuandLeDefiEstResolu`, `ServiceDefiAntiRobotTest#doitAccepterLaBonneReponse`, E2E `st14-authentification` (CA-1 de ST-14, connexion réelle) |
| CA-3 | Une soumission **sans réponse** (JavaScript désactivé, requête forgée) est refusée **avant** le mot de passe, même juste, avec le message « activez JavaScript » ; une réponse **fausse** ou hors borne est refusée avec le message « réessayez ». | `FormulaireConnexionAntiRobotTest#doitRefuserUneSoumissionSansReponseAvecLeMessageDActiverJavaScript`, `#doitRefuserUneReponseFausseSansVerifierLeMotDePasse`, `ServiceDefiAntiRobotTest#doitRefuserUneReponseFausse`, `#doitRefuserUnNombreAuDelaDeLaBorneMemeSiSonEmpreinteConvenait`, E2E `st14-authentification` (soumission forgée) |
| CA-4 | **Usage unique et échéance** : un défi est consommé à la première soumission, quelle qu'en soit l'issue ; rejouer une réponse déjà utilisée est refusé ; un défi échu est refusé avec le message « a expiré ». Chaque refus réaffiche le formulaire avec un **nouveau** défi. | `GardeAntiRobotTest#doitRefuserLaMemeSolutionSoumiseDeuxFois`, `#doitConsommerLeDefiMemeQuandLaReponseEstFausse`, `FormulaireConnexionAntiRobotTest#doitRefuserLeRejeuDUneReponseDejaUtilisee`, `#doitRefuserUnDefiEchu`, `#doitPresenterUnNouveauDefiAuFormulaireReaffiche`, `ServiceDefiAntiRobotTest#doitRefuserUnDefiEchu` |
| CA-5 | **Accessible** : aucun casse-tête ni action ; le navigateur résout en arrière-plan, une zone `role="status"` annonce « Vérification anti-robot en cours… » puis « … terminée » ; une soumission faite avant la fin attend la solution puis part d'elle-même ; si la résolution est impossible, la soumission est retenue et le message exact réannoncé (3.3.3) ; sans JavaScript, un avertissement `<noscript>` l'explique ; textes en français et en anglais. | `defi-anti-robot.test.cjs` (21 tests), `ThemePciTest`, E2E `st14-authentification` (zone d'état, axe-core sur le formulaire) |
| CA-6 | **Difficulté et validité paramétrables** par royaume (configuration de l'exécution) : défauts 100 000 et 600 s ; bornes 1 000–10 000 000 et 30–3 600 s ; valeur illisible ou hors bornes refusée par une erreur typée à code stable. | `ParametresDefiTest`, `FabriqueGardeKeycloakTest`, `FormulaireConnexionAntiRobotFactoryTest#doitProposerLaDifficulteEtLaValiditeEnConfiguration` |
| CA-7 | **Livraison** : l'image `identite-oidc` (Keycloak 26.8.2 + JAR de l'extension, `kc.sh build`) est construite par `docker compose` ; le royaume de démonstration déclare le flux `pci-navigateur`, sa configuration et le thème `pci`. | `FormulaireConnexionAntiRobotFactoryTest#doitEtreDeclareeAuChargeurDeServicesDeKeycloak`, `ThemePciTest#doitDeclarerLeThemeEtHeriterDuThemeParDefautDeKeycloak`, E2E `st14-authentification` (pile conteneurisée) |

## Règles vérifiables
| ID | Règle | Vérification |
|---|---|---|
| R-1 | Ordre du jugement : réponse absente ou vide → `REPONSE_ABSENTE` ; sinon aucun défi en attente → `DEFI_INCONNU` ; sinon échu (instant strictement après l'échéance) → `DEFI_ECHU` ; sinon réponse non décimale (`\d{1,10}`), au-delà de la borne ou d'empreinte différente → `REPONSE_FAUSSE` ; sinon `ACCEPTE`. | `ServiceDefiAntiRobotTest` (19 cas) |
| R-2 | Le défi en attente est **retiré** de la session avant le jugement (usage unique) ; un nouveau défi n'est présenté que lorsque le formulaire est réaffiché (refus du défi ou échec de l'identifiant ou du mot de passe). Une note de session altérée est tenue pour un défi absent. | `GardeAntiRobotTest`, `FormulaireConnexionAntiRobotTest#doitPresenterUnNouveauDefiAuFormulaireReaffiche`, `RegistreDefiNotesSessionTest#doitTenirPourAbsentUnDefiDontUneNoteEstAlteree` |
| R-3 | Empreinte comparée **à temps constant** (`MessageDigest.isEqual`) ; texte encodé en UTF-8, nombre en décimal, empreinte en hexadécimal minuscule — mêmes conventions que le script. | `FonctionEmpreinteTest`, `defi-anti-robot.test.cjs` (`sha256Hex` = `node:crypto`) |
| R-4 | Refus du défi : événement d'erreur `defi_anti_robot_refuse`, formulaire réaffiché par **`forceChallenge`** (jamais `failureChallenge` ni `failure`, qui feraient consigner un échec au compte de la note `ATTEMPTED_USERNAME`), message général (pas d'erreur de champ), **ni l'identifiant ni le mot de passe examinés** : aucun refus du défi ne compte dans le verrouillage. | `FormulaireConnexionAntiRobotTest#doitRefuserUneReponseFausseSansVerifierLeMotDePasse`, `#doitRefuserLeDefiSansJamaisImputerDEchecALaDetectionDesAttaquesParForceBrute`, `#doitAfficherLeRefusDuDefiEnMessageGeneralEtNonSurUnChamp`, `DefiAntiRobotKeycloakIT#doitNeJamaisCompterUnRefusDuDefiDansLeVerrouillageDuCompte` |
| R-5 | Message selon le verdict : `REPONSE_ABSENTE` → `defiAntiRobotManquant` ; `DEFI_ECHU` → `defiAntiRobotEchu` ; autres → `defiAntiRobotRefuse`. Les messages disent quoi faire. | `MessagesDefiTest` |
| R-6 | Le script n'agit que sur une page qui porte le champ `#pci-defi-reponse` ; algorithme autre que SHA-256, défi incomplet, borne illisible ou erreur de calcul → « impossible » annoncé, aucune réponse déposée, soumission retenue avec le message réannoncé. Web Crypto si disponible, repli JavaScript sinon (contexte non sécurisé). | `defi-anti-robot.test.cjs` |
| R-7 | Horloge et aléatoire injectés (`Clock`, `SourceAleatoire`) ; aléatoire cryptographique (`SecureRandom`) en production. | `SourceAleatoireSecuriseeTest`, doublures `HorlogeReglable`, `SourceAleatoireScriptee` |

## Conception
Module Maven **autonome** `identite-oidc/` (Java 21, version d'exécution de Keycloak 26 ; dépendances Keycloak `provided`), paquet
`ca.vinaitsolution.pci.identiteoidc`. Il ne dépend pas de l'API et ne suit pas les modules métier de l'API ; il en reprend le découpage
en paquets de l'ADR 0002, vérifié par `ArchitectureTest` (ArchUnit : domaine sans Keycloak, Jakarta ni aléatoire du système ;
application sans infrastructure ; couches dirigées vers l'intérieur ; aucune classe hors d'un paquet de responsabilité) :
- **domaine** (logique pure, 100 % lignes et branches) : `domaine.valeur` — `DefiAntiRobot` (record), `ParametresDefi` (réglages et
  bornes), `Verdict` ; `domaine.exception` — `ParametresDefiInvalidesException`, `DefiAntiRobotInvalideException` (codes stables) ;
  `domaine.service` — `FonctionEmpreinte` (SHA-256, comparaison à temps constant), `ServiceDefiAntiRobot` (émettre, vérifier) ;
  `domaine.port` — `RegistreDefi` (conserver, retirer) et `SourceAleatoire` ;
- **application** : `application.commande.gestionnaire.GardeAntiRobot` (présenter = émettre et conserver ; contrôler = retirer puis
  juger) ;
- **infrastructure Keycloak** : `infrastructure.keycloak.adaptateur` — `FormulaireConnexionAntiRobot` (hérite de
  `UsernamePasswordForm`), `FabriqueGarde`, `RegistreDefiNotesSession` (notes `pci.defi-anti-robot.*`), `SourceAleatoireSecurisee`,
  `VueDefiAntiRobot` (accesseurs du gabarit), `MessagesDefi` ; `infrastructure.config` — `FormulaireConnexionAntiRobotFactory` (hérite
  de `UsernamePasswordFormFactory`, identifiant `pci-formulaire-connexion-anti-robot`, configurable), `FabriqueGardeKeycloak`
  (réglages de l'exécution, session d'authentification) ;
- **thème `pci`** (dans le JAR, `META-INF/keycloak-themes.json`) : `theme.properties` (parent `keycloak.v2`, script),
  `login.ftl` (copie du gabarit parent + avertissement `<noscript>`, champ caché porteur du défi, zone d'état),
  `messages_fr` / `messages_en`, `resources/js/defi-anti-robot.js` ;
- **livraison** : `identite-oidc/Dockerfile` (images épinglées par empreinte ; construction Maven avec les tests JUnit et ArchUnit,
  puis `quay.io/keycloak/keycloak:26.8.2`, JAR dans `providers/`, `kc.sh build`) ; `docker-compose.yml` construit l'image `pci-identite-oidc:local` ; royaume de démonstration : `loginTheme: pci`,
  `browserFlow: pci-navigateur`, configuration `pci-defi-anti-robot`.

## Séquences
**Nominal — connexion.**
1. Le client redirige vers Keycloak (flux *authorization code* + PKCE, inchangé). Le flux `pci-navigateur` : pas de session →
   sous-flux `pci-navigateur formulaires` → `FormulaireConnexionAntiRobot.authenticate` → `challenge(contexte, donnees)` :
   `GardeAntiRobot.presenter` (défi émis, notes de session écrites), attribut `defiAntiRobot` posé, formulaire rendu par le thème `pci`.
2. Le script lit le défi, annonce « en cours », cherche le nombre (lots de 2 000 empreintes, pause rendue au navigateur entre les lots),
   le dépose dans `defiAntiRobot`, annonce « terminée ». La personne saisit identifiant et mot de passe ; une soumission anticipée
   attend la solution.
3. `validateForm` : `GardeAntiRobot.controler` (défi retiré, jugé) → `ACCEPTE` ; `UsernamePasswordForm.validateForm` vérifie identifiant et mot de passe auprès de l'annuaire (ADR 0026) → session. Un échec de l'identifiant ou du mot de passe réaffiche le formulaire par `challenge(contexte, erreur, champ)`,
   qui présente un nouveau défi.

**Erreurs.**
| Cas | Où | Effet |
|---|---|---|
| Sans réponse (JavaScript désactivé, forge) | `ServiceDefiAntiRobot.verifier` | Formulaire réaffiché (`forceChallenge`, aucun échec consigné), « activez JavaScript », nouveau défi ; mot de passe non examiné |
| Réponse fausse, hors borne, rejouée | idem | « a échoué … réessayez », nouveau défi |
| Défi échu | idem | « a expiré … réessayez », nouveau défi |
| Mauvais mot de passe (défi juste) | `UsernamePasswordForm` | Comportement de Keycloak inchangé (erreur sur le champ, verrouillage B.8.6), nouveau défi |
| Réglage hors bornes | `ParametresDefi` | `ParametresDefiInvalidesException` (code `defi.*`), page d'erreur de Keycloak ; corriger la configuration |

## MCD local
Aucune table de la plateforme. État transitoire dans la **session d'authentification** Keycloak (côté serveur, détruite avec elle) :
notes `pci.defi-anti-robot.sel`, `.empreinte`, `.borne`, `.echeance` (millisecondes epoch). Le nombre secret n'est conservé nulle part.
Configuration du royaume : `authenticatorConfig` `pci-defi-anti-robot` (`pci.defi.borne`, `pci.defi.validite-secondes`).

## Contrat d'API
Aucune opération de l'API de la plateforme ajoutée ni modifiée (`docs/api/openapi.json` inchangé). Contrat du formulaire de Keycloak :
champ `defiAntiRobot` (nombre décimal) ajouté au `POST` de `login-actions/authenticate` ; la page porte le défi dans les attributs
`data-algorithme`, `data-sel`, `data-empreinte`, `data-borne` de `#pci-defi-reponse`. Aucune ligne SLO ajoutée (aucune route de l'API).

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| A07 Authentification (automatisation, bourrage d'identifiants) | Applicable | Preuve de travail avant le mot de passe, usage unique, échéance ; verrouillage B.8.6 conservé | `FormulaireConnexionAntiRobotTest`, `GardeAntiRobotTest`, E2E soumission forgée |
| Rejeu | Applicable | Défi retiré de la session à la première soumission ; nouveau sel de 128 bits à chaque affichage | `#doitRefuserLeRejeuDUneReponseDejaUtilisee` |
| Prévisibilité | Applicable | `SecureRandom` pour le sel et le nombre secret ; nombre secret jamais conservé ni publié | `SourceAleatoireSecuriseeTest`, `RegistreDefiNotesSessionTest` |
| Canal auxiliaire temporel | Applicable | Comparaison d'empreintes à temps constant | `FonctionEmpreinteTest#doitComparerDeuxEmpreintes` |
| Entrées (A03) | Applicable | Réponse bornée à `\d{1,10}` puis à `[0, borne]` ; réglages bornés ; aucun HTML injecté (valeurs hexadécimales et entières dans le gabarit) | `ServiceDefiAntiRobotTest`, `ParametresDefiTest` |
| Déni de service par verrouillage | Applicable | Refus rendu par `forceChallenge` : aucun échec consigné, même au compte d'un essai antérieur ; un robot ne peut pas verrouiller un compte sans payer le calcul | R-4, `DefiAntiRobotKeycloakIT` |
| Contournement du formulaire | Applicable | `directAccessGrantsEnabled=false` sur chaque client (guide §Activer) ; clés d'accès hors défi, cryptographiques, non activées | Royaume de démonstration, `royaume-integration.json` |
| Données personnelles, tiers (A02, Loi 25) | Applicable | Aucun service tiers, aucune donnée hors de l'installation ; rien de personnel dans le défi | ADR 0055 |
| Journalisation (A09) | Applicable | Événement `defi_anti_robot_refuse` du royaume, sans mot de passe ni réponse | `FormulaireConnexionAntiRobotTest#doitRefuserUneReponseFausseSansVerifierLeMotDePasse` |
| Composants (A06) | Applicable | Aucune dépendance d'exécution ajoutée (Keycloak `provided`) ; image de base Keycloak 26.8.2 suivie avec la pile | 📄 |
| API1 à API10 de l'API | Non applicable | Aucune route de l'API touchée | — |

## Plan de tests
- **Unitaires (domaine, 100 %)** : `ServiceDefiAntiRobotTest`, `ParametresDefiTest`, `DefiAntiRobotTest`, `FonctionEmpreinteTest` ;
  mutation PIT du domaine (`./mvnw -Ppitest verify`, MSI ≥ 90 %).
- **Architecture** : `ArchitectureTest` (ArchUnit).
- **Application** : `GardeAntiRobotTest` (doublure `RegistreDefiMemoire`).
- **Contrat de port** : `RegistreDefiContrat` exécuté contre la doublure (`RegistreDefiMemoireTest`) **et** contre l'adaptateur des notes
  de session (`RegistreDefiNotesSessionTest`).
- **Infrastructure Keycloak** (doublures Mockito des interfaces Keycloak, `UsernamePasswordForm` réel) : `FormulaireConnexionAntiRobotTest`,
  `FormulaireConnexionAntiRobotFactoryTest`, `FabriqueGardeKeycloakTest`, `SourceAleatoireSecuriseeTest`, `VueDefiAntiRobotTest`,
  `MessagesDefiTest`, `ThemePciTest` (gabarit, déclaration du thème, parité fr/en).
- **Script** : `identite-oidc/src/test/js/defi-anti-robot.test.cjs` (`node --test`, SHA-256 de repli contre `node:crypto`, résolution
  Web Crypto et repli, DOM doublé : annonce, soumission retenue puis relancée, cas d'impossibilité, soumission retenue quand la
  résolution est impossible, démarrage navigateur) ; seuils de 100 % lignes, branches et fonctions branchés sur `verify`.
- **Intégration** : `DefiAntiRobotKeycloakIT` (Testcontainers, Keycloak 26.8.2 réel avec le JAR, royaume `royaume-integration.json`) :
  défi publié, refus sans réponse, réponse fausse, compteur `numFailures` inchangé après des refus du défi, connexion réussie.
  Profil `integration` (`./mvnw -Pintegration verify`, `outils/tests.sh oidc:integration`), hors de `verify` par défaut.
- **E2E** : `e2e/tests/st14-authentification.spec.ts` — les deux tests de ST-14 (connexion réelle, mauvais mot de passe) passent
  désormais par le défi ; deux tests ST-55 : défi résolu sans action et annoncé (axe-core sur le formulaire), soumission forgée sans
  réponse refusée avec le bon mot de passe.

## Statut
**Livrée le 7 décembre 2026** sur la branche `story/st-55-defi-anti-robot`.
- **Module `identite-oidc`** (`./mvnw verify`) : 103 tests JUnit verts (dont ArchUnit) ; portes JaCoCo atteintes — **100 % des
  lignes** de chacune des 15 classes (169/169), branches 49/49 ; domaine 100 % lignes et branches. Compilation `-Xlint:all -Werror`.
- **Mutation** (`./mvnw -Ppitest verify`) : 47 mutants du domaine, 47 tués, MSI 100 %.
- **Script** : 21 tests Node verts ; couverture 100 % lignes, branches et fonctions (`node --test --experimental-test-coverage`) ;
  résolution mesurée sous Node 22 pour un nombre médian (50 000) : ~0,4 s (repli JavaScript), ~0,7 s (Web Crypto).
- **Intégration** (`outils/tests.sh oidc:integration`) : `DefiAntiRobotKeycloakIT` 5/5 sur Keycloak 26.8.2 réel avec le JAR (défi
  refusé, réponse fausse, session ouverte, compteur de force brute inchangé par un refus du défi). Le test renvoie les cookies
  `Secure` que Keycloak 26 pose même en HTTP, comme un navigateur sur `localhost`.
- **E2E** `st14-authentification` sur la pile conteneurisée (image `identite-oidc` construite, annuaire LDAP, API, client) :
  16/16 aux quatre largeurs.
- **Revue `gardien-architecture`** du commit c9d22bc : non conforme (refus du défi imputé au verrouillage par `failureChallenge`,
  tests du module hors de `outils/tests.sh`) ; corrigée par le commit suivant. B.10.19 passe à ✅ (E2E vert).
