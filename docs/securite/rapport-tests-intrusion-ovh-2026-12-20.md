# Rapport de tests d'intrusion — plateforme PCI (palier dev OVH)

**Préparation à la certification TGV (Bureau de certification, Santé Québec / MCN)**

| | |
|---|---|
| Solution | Plateforme PCI — prévention et contrôle des infections (Vina IT Solution inc.) |
| Cible | `https://demo.pci.vinaitsolution.com` (palier *dev*, images identiques à la production) |
| Fournisseur d'identité | Keycloak — `https://pci.vinaitsolution.com/oidc/realms/pci-demo` |
| Type d'essai | Boîte blanche (exigence BCH : la boîte noire est refusée) |
| Période du tir | nuit du 2026-12-20, 01 h 37 → 02 h 00 (HNE) |
| Exécutant | Essai **interne** de préparation (ne remplace pas la firme indépendante exigée pour la certification) |
| Rapports machine | `pentest/rapports/ovh/` (suite `resultats.json`, `trivy/`, `zap/`) |

> **Portée et autorisation.** Seuls les noms `*.pci.vinaitsolution.com` du palier *dev* ont été visés, sur un serveur
> mutualisé avec d'autres applications. Débit bridé (pause entre requêtes, un seul fil), aucune tentative de déni de service,
> lectures seulement sur les données (aucune écriture sur les données fictives). Des comptes temporaires `pentest-<rôle>` ont été
> créés pour l'essai et **détruits à la fin** ; aucun compte de démonstration ni de comité n'a servi.

---

## 1. Contexte

La plateforme PCI est une solution SaaS multi-tenant et multilingue de surveillance des infections nosocomiales, déposée en
réponse à l'appel d'offres SQO-2627-034-L. Le présent essai prépare la **certification TGV** : il éprouve, en boîte blanche, la
surface exposée du palier de démonstration hébergé sur OVH, dont les images de conteneurs sont celles destinées à la production.

L'architecture exposée se compose de trois conteneurs derrière un relais TLS mutualisé (nginx central) :

- **client Web** (`pci-web`, nginx) — sert l'application React et relaie `/api` et `/oidc` ;
- **API** (`pci-api`, Spring Boot) — 264 opérations OpenAPI, autorisation résolue côté serveur à chaque requête ;
- **fournisseur d'identité** (`pci-oidc`, Keycloak) — connexion par code d'autorisation PKCE, second facteur TOTP obligatoire.

Aucun conteneur ne publie de port sur l'hôte ; la base PostgreSQL et les ports internes ne sont pas joignables depuis Internet
(vérifié en boîte blanche). Le tenant est toujours issu du jeton (jamais d'un en-tête), et les permissions sont résolues côté
serveur à chaque requête.

## 2. Méthodologie

Référentiels appliqués : **OWASP WSTG 4.2**, **OWASP ASVS niveau 2**, **OWASP API Security Top 10 (2023)**, **OWASP MASVS**
(volet mobile), **NIST SP 800-115**. Cotation des vulnérabilités selon **CVSS**, délais de remédiation selon la **grille du MCN**
(voir § 7). Le plan détaillé des cas de test figure dans [plan-tests-intrusion-tgv.md](plan-tests-intrusion-tgv.md).

Trois volets automatisés, rejouables, cadencés pour ne jamais saturer le serveur mutualisé :

1. **Suite dynamique** (`pentest/ovh/tests`, Node) — 392 cas répartis en cinq familles : surface, authentification, autorisation,
   injections, client Web et navigateur mobile. Chaque opération de l'OpenAPI est éprouvée ; les rôles sont joués par des comptes
   temporaires dont les permissions réelles sont lues sur `GET /configuration/session`.
2. **Analyse de composition (SCA)** — Trivy 0.58.1 sur les trois images **réellement déployées** (repérées par leur empreinte de
   registre) : vulnérabilités connues HIGH/CRITICAL des paquets système et des dépendances, secrets embarqués.
3. **Balayage dynamique (DAST)** — OWASP ZAP. Reporté au premier tir faute de mémoire sur le poste partagé, puis joué le
   20-12 : **passif** du client sur le palier OVH, **actif** de l'API authentifié sur la **pile locale** (image identique). Le
   balayage actif n'est pas lancé sur OVH : il écrit massivement et le palier est en cours d'évaluation par le comité à partir du
   21-12 ; aucune écriture ni balayage actif n'y est fait pendant cette période.

## 3. Tests réalisés et résultats

Suite dynamique — premier tir : **388 cas réussis sur 392** ; re-tir du 20-12 après correctifs : **389 sur 392**, les 3 cas restants
relevant du risque accepté R-01 (voir § 4), que la suite admet désormais sous condition :

| Famille | Réussis | Échecs | Portée |
|---|---:|---:|---|
| Surface exposée (TLS, en-têtes, fichiers, ports) | 49 | 1 | TLS 1.0/1.1 refusés, TLS 1.3, redirection HTTP→HTTPS, HSTS ≥ 1 an, CSP/XFO/nosniff/Referrer, fichiers sensibles (`.git`, cartes de source), actuator/swagger/routes dev, TRACE, CORS, fuites d'erreur, ports internes fermés |
| Authentification (API et fournisseur d'identité) | 287 | 0 | 401 sans jeton sur chaque opération protégée ; 14 familles de jetons falsifiés refusées (alg `none`, signature/charge altérées, confusion HS256/clé publique, clés attaquant par `kid`/`jku`/`jwk`/`x5u`, autre émetteur, jeton tronqué) ; flux par mot de passe et implicite refusés, PKCE exigé, `redirect_uri` étranger refusé, mauvais OTP sans code, défi anti-robot exigé, verrouillage après échecs, messages d'erreur identiques comptes connus/inconnus, jeton de rafraîchissement inutilisable après déconnexion |
| Autorisation par rôle et isolation | 15 | 0 | Chaque opération tenant classée en matrice d'accès ; par rôle, refus 403 des opérations non permises et aucune erreur serveur sur les autres ; permissions revendiquées en en-tête ignorées ; jeton tenant refusé sur la console éditeur ; BOLA (identifiants aléatoires → 400/404) ; tenant imposé par en-tête/paramètre ignoré ; aucun NAM en clair dans les listes |
| Injections et bornes (lectures) | 25 | 0 | SQL, SQL temporisé (SQL Server et PostgreSQL), XSS, traversée, JNDI, octet nul, chaîne de 20 000 caractères, gabarit (SSTI) sur chaque paramètre de requête et de chemin ; bornes de pagination ; JSON profond et corps de 21 Mio refusés (413) |
| Client Web et navigateur mobile | 12 | 3 | Poste, iPhone 13 (WebKit), Pixel 7 : connexion au second facteur, aucun jeton ni NAM persistant, aucune requête en clair, pas de *service worker*, retour arrière après déconnexion sans donnée, lien profond sans session redirigé, XSS réfléchi, redirection ouverte |

Analyse de composition (Trivy) — **aucune vulnérabilité HIGH/CRITICAL corrigible** :

| Image déployée | Base | HIGH | CRITICAL |
|---|---|---:|---:|
| `pci-api` | ubuntu 26.04 | 0 | 0 |
| `pci-web` | alpine 3.24.2 | 0 | 0 |
| `pci-oidc` (identité) | — | 0 | 0 |

Balayage dynamique (OWASP ZAP 2.16) — **aucune alerte de niveau FAIL** :

| Balayage | Cible | URL | FAIL | WARN | PASS |
|---|---|---:|---:|---:|---:|
| Passif du client | palier OVH | — | 0 | 6 | — |
| Actif de l'API authentifié (OpenAPI importée) | pile locale | 769 | 0 | 2 | 114 |
| Passif du client | pile locale | 6 | 0 | 5 | 62 |

Les avertissements sont informatifs : `Content-Type` inattendu sur 5 réponses d'erreur de l'API, commentaires « suspects » et
horodatages Unix dans le paquet JavaScript minifié, contenu cachable des ressources statiques, détection d'une application Web
moderne, version de ZAP non à jour. Aucun n'est une vulnérabilité exploitable ; rapports dans `pentest/rapports/zap/`.

## 4. Détail des vulnérabilités

Deux vulnérabilités réelles, toutes deux de **faible gravité**, isolées par les quatre cas en échec (les autres écarts relevés au
premier tir étaient des défauts de l'outillage de test, corrigés — voir § 6).

### V-01 — Bannière de version du serveur Web (divulgation d'information)

- **Cas** : FE-02. L'en-tête HTTP `Server` renvoie `nginx/1.29.6` sur toutes les routes.
- **Référence** : WSTG-INFO-02 ; CWE-200. **CVSS 3.1 : 3.1 (faible)** — `AV:N/AC:L/PR:N/UI:N/S:U/C:L/I:N/A:N`.
- **Impact** : facilite le ciblage d'exploits propres à une version ; aucune donnée exposée.
- **Cause** : le relais TLS mutualisé n'active pas `server_tokens off` sur le bloc du domaine PCI (le conteneur client le fait déjà).
- **Correctif** : `server_tokens off;` ajouté au bloc PCI du relais ([deploiement/ovh/nginx/pci.conf](../../deploiement/ovh/nginx/pci.conf)),
  répercuté sur le fichier du nginx central du serveur. Portée limitée au domaine PCI, sans effet sur les autres applications.
- **État** : **corrigé, déployé et vérifié en ligne le 20-12** (en-tête `Server: nginx`, sans version ; autres applications
  inchangées).

### V-02 — Cookie de session du fournisseur d'identité sans attribut `Secure`

- **Cas** : MO-01/02/05 (poste, iPhone 13, Pixel 7). Le cookie Keycloak `AUTH_SESSION_ID` est posé sans l'attribut `Secure`
  (il porte déjà `HttpOnly` et `SameSite=Lax`).
- **Référence** : WSTG-SESS-02 ; CWE-614 ; ASVS 3.4.1. **CVSS 3.1 : 4.8 (moyen, atténué faible)** — `AV:N/AC:H/PR:N/UI:R/S:U/C:L/I:L/A:N`.
- **Impact** : en théorie, exposition du cookie sur un canal non chiffré. **Fortement atténué** : le domaine n'est joignable qu'en
  HTTPS avec HSTS (≥ 1 an, `includeSubDomains`), ce qui empêche toute rétrogradation vers HTTP ; `HttpOnly` interdit la lecture par
  script.
- **Cause** : le relais interne (edge → client) est en clair ; le nginx client transmettait `X-Forwarded-Proto: $scheme` (= `http`),
  si bien que Keycloak jugeait la requête non sécurisée et omettait `Secure`.
- **Correctif** : le nginx client honore désormais le `X-Forwarded-Proto` d'origine (https) transmis par le relais
  ([frontend/docker/nginx/pci.conf.template](../../frontend/docker/nginx/pci.conf.template)) ; Keycloak voit « https » et pose le
  cookie en `Secure`.
- **État** : **corrigé, déployé et vérifié en ligne le 20-12** (`AUTH_SESSION_ID` : `Secure; HttpOnly`).

### R-01 — Risque accepté : `AUTH_SESSION_ID` en `SameSite=None`

- **Constat** : une fois la requête vue en HTTPS (V-02), Keycloak pose `AUTH_SESSION_ID` en `SameSite=None; Secure; HttpOnly`,
  ce que relèvent les cas MO-01/02/05 (FE-07 : `SameSite` attendu `Lax` ou `Strict`).
- **Justification** : ce cookie doit être reçu au **retour inter-sites en POST** de la connexion fédérée Entra ID (ST-64) ; en
  `Lax` ou `Strict`, le navigateur ne l'enverrait pas et la connexion fédérée échouerait. C'est le comportement prévu de Keycloak.
- **Atténuation** : `Secure` (jamais en clair), `HttpOnly` (illisible par script), cookie limité à la session d'authentification ;
  les formulaires de Keycloak portent leur propre jeton anti-CSRF ; le cookie de session de l'application n'est pas concerné.
- **Décision** : risque **accepté** (faible) le 20-12 ; la suite n'admet l'exception que pour `AUTH_SESSION_ID` **et** à la
  condition qu'il soit `Secure` et `HttpOnly` — toute régression sur ces deux attributs refait échouer le cas.

## 5. Forces et faiblesses

**Forces constatées**

- **Authentification robuste** : 14 familles de jetons falsifiés refusées (pas de confusion d'algorithme, pas d'injection de clé par
  `kid`/`jku`/`jwk`/`x5u`), PKCE exigé, flux par mot de passe et implicite désactivés, second facteur TOTP obligatoire, verrouillage
  après échecs, messages indifférenciés comptes connus/inconnus.
- **Autorisation en refus par défaut** : permissions résolues côté serveur, revendications du jeton ignorées, isolation multi-tenant
  tenue (tenant imposé par en-tête ou paramètre sans effet, ressource d'un autre tenant → 404), aucun NAM en clair dans les listes.
- **Robustesse aux injections** : aucune réponse 5xx, aucun écho exécutable, aucun délai suspect, aucune fuite d'implémentation sur
  l'ensemble des paramètres éprouvés ; bornes de taille et de pagination tenues.
- **Surface minimale** : TLS 1.0/1.1 refusés, HSTS d'au moins un an, aucune route d'administration/actuator/swagger exposée, aucun
  port interne joignable, images sans vulnérabilité HIGH/CRITICAL ni secret.
- **Client** : CSP stricte et `X-Frame-Options: DENY` sur l'application, aucun secret persistant côté navigateur, aucun *service worker*.

**Faiblesses constatées** : les deux seules, de faible gravité, décrites au § 4 (bannière de version ; attribut `Secure`), toutes
deux corrigées, déployées et vérifiées en ligne le 20-12 ; un risque résiduel faible accepté (R-01).

## 6. Vulnérabilités recherchées et non exploitées

Les attaques suivantes ont été tentées et **n'ont pas abouti** (comportement conforme) :

- falsification et rejeu de jetons (alg `none`, signatures/charges altérées, confusion d'algorithme, injection de clé) ;
- élévation de privilèges par revendication de permissions ou de rôles dans le jeton ou les en-têtes ;
- accès transversal entre tenants (BOLA, tenant imposé par en-tête/paramètre, identifiants d'autrui) ;
- injections SQL (classiques et temporisées), XSS réfléchi, traversée de répertoire, JNDI, SSTI, octet nul ;
- contournement du second facteur et du défi anti-robot, flux OAuth détournés (mot de passe, implicite, `redirect_uri` étranger) ;
- cadrage (*clickjacking*) de l'application, redirection ouverte, exposition de secrets côté navigateur ;
- déni par corps démesuré ou JSON profond (refusés en 413/4xx).

**Écarts de l'outillage de test (non des vulnérabilités), corrigés pour la fidélité du tir** : inspection du 302 au lieu de la page
de connexion rendue (FE-06) ; construction d'un jeton d'attaque `jwk` à partir d'une clé publique (BE-02) ; matrice d'accès
n'encodant qu'une des deux permissions admises par `GET /transmissions` (`administrer` **ou** `saisir`, BE-03) ; détection SSTI sur
une sous-chaîne trop courante — produit distinctif désormais. Après correction, les quatre seuls cas en échec sont exactement V-01
et V-02.

## 7. Recommandations

| # | Recommandation | Gravité | Exposé Internet | Correctif dispo. | **Délai MCN** | État |
|---|---|---|---|---|---|---|
| V-01 | Activer `server_tokens off` sur le bloc PCI du nginx central | Faible | Oui | Oui | **60 j** | Corrigé, déployé, vérifié (20-12) |
| V-02 | Propager `X-Forwarded-Proto: https` au client pour que Keycloak pose `AUTH_SESSION_ID` en `Secure` | Faible | Oui | Oui | **60 j** | Corrigé, déployé, vérifié (20-12) |
| R-01 | `AUTH_SESSION_ID` en `SameSite=None`, requis par la connexion fédérée Entra ID | Faible | Oui | — | — | Risque accepté (20-12) |

Délais tirés de la grille MCN « actif exposé à Internet, correctif disponible », impact et probabilité **faibles** (60 jours civils).
Les deux correctifs ont été déployés le jour même du tir : la remédiation tient très largement dans le délai.

Recommandations complémentaires (bonnes pratiques, hors écart) :

1. **Conserver le volet ZAP dans la cadence de nuit** ; rejouer le balayage actif sur le palier OVH une fois l'évaluation du
   comité terminée, et mettre à jour l'image ZAP.
2. **Faire réaliser le test officiel par une firme indépendante** : le présent essai interne prépare la certification mais ne la
   remplace pas (exigence du BCH).
3. **Réexaminer R-01** si la connexion fédérée Entra ID n'est pas retenue par le client : `SameSite=Lax` redeviendrait alors
   possible.

## 8. Sommaire de gestion

Le palier de démonstration de la plateforme PCI a été soumis, en boîte blanche, à un tir d'intrusion automatisé couvrant la surface
exposée, l'authentification, l'autorisation, les injections, le client Web et le navigateur mobile, complété d'une analyse des
images déployées et d'un balayage OWASP ZAP. Sur **392 cas, 388 réussissent** au premier tir et **389** au re-tir après
correctifs, les 3 restants relevant du risque accepté R-01 ; les images déployées ne présentent **aucune vulnérabilité HIGH/CRITICAL** ni
secret, et ZAP ne relève **aucune alerte de niveau FAIL**.

Deux vulnérabilités réelles ont été relevées, **toutes deux de faible gravité** et **toutes deux corrigées et déployées le 20-12** :
une bannière de version du serveur Web et l'absence de l'attribut `Secure` sur un cookie de session (atténuée par HTTPS obligatoire
et HSTS). Aucune faille d'authentification, d'autorisation, d'isolation multi-tenant ou d'injection n'a été exploitée. Les délais de
remédiation du MCN (60 jours) sont tenus avec une large marge.

Une réserve de gestion : le **test officiel doit être confié à une firme indépendante** pour la certification ; le balayage actif
ZAP du palier OVH sera rejoué après l'évaluation du comité. Sous ces réserves, la posture de sécurité du palier est jugée **solide**.
