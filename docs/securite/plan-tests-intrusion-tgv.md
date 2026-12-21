# Plan des tests d'intrusion — préparation à la certification TGV (BCH du MSSS)

Plateforme PCI, palier **dev sur OVH** (`demo.pci.vinaitsolution.com`, `pci.vinaitsolution.com`), mêmes images que la production.
Référentiel : *Orientation sur les tests d'intrusion* et *Orientation sur le délai de remédiation des vulnérabilités* du Bureau de
certification et d'homologation (BCH), *Orientation sur l'authentification à facteurs multiples* (MSSS, 2025-12-19), 15 mesures de
sécurité minimales et 12 exigences infonuagiques du MCN.

> **Campagne interne de préparation.** Le BCH n'accepte que le rapport d'un **prestataire indépendant** (représentants au Canada,
> personnel certifié en tests d'intrusion, antécédents vérifiés, rapport en français remis sans frais au BCH). Cette campagne,
> menée par l'éditeur, sert à corriger avant ce test officiel. Elle ne le remplace pas.

## 1. Portée et règles d'engagement

| Élément | Décision |
|---|---|
| Type de test | **Boîte blanche** (seul type accepté dans tous les cas, orientation BCH § 3 a) : code source, OpenAPI, matrice des permissions et configuration du déploiement connus. |
| Environnement | Palier dev OVH : images identiques à la préproduction et à la production (orientation § 2) ; données **fictives** du tenant de démonstration. |
| Rôles testés | Tous les rôles du tenant (orientation § 3) : administratrice, conseillère, gestionnaire, pilote, microbiologiste, super-utilisateur, TI ; console de l'éditeur (portée plateforme) ; visiteur anonyme. |
| Comptes | Comptes **temporaires** `pentest-<rôle>` créés pour le tir dans le royaume de démonstration, rattachés aux utilisateurs fictifs de chaque profil, avec leur propre second facteur ; **supprimés à la fin du tir**. Les comptes des personnes (démonstration, comité d'évaluation) ne sont jamais utilisés : aucun second facteur n'est enrôlé à leur place. |
| Fenêtre | Nuit, à partir de **1 h 30** (heure de l'Est). |
| Serveur partagé | Le serveur OVH héberge d'autres applications : seuls les noms `*.pci.vinaitsolution.com` sont visés ; débit plafonné ; aucun déni de service volontaire ; le balayage de ports se limite aux ports que la pile PCI utiliserait. |
| Arrêt | Toute indisponibilité d'une autre application du serveur arrête le tir. |

## 2. Méthodologie

OWASP **WSTG** 4.2 et **ASVS** 4.0.3 (niveau 2), OWASP **API Security Top 10** (2023), OWASP **MASVS** pour l'usage mobile, NIST
SP 800-115, base **NVD** pour les composants. Cotation : CVSS 3.1, puis classement impact × probabilité de la grille de remédiation
du MCN (tableau 4). Chaque essai est **automatisé et rejouable** (`pentest/`), sauf mention contraire. Un essai est consigné même s'il
ne trouve rien (exigence 3 du rapport BCH).

## 3. Essais — client Web (front end)

| Code | Essai | Référence | Attendu |
|---|---|---|---|
| FE-01 | TLS : protocoles (TLS 1.2 et 1.3 seulement), suites, certificat, HSTS | WSTG-CRYP-01 | Aucun protocole faible ; HSTS ≥ 1 an |
| FE-02 | En-têtes de sécurité de chaque page : CSP sans `unsafe-inline` de script, `X-Content-Type-Options`, `frame-ancestors`/`X-Frame-Options`, `Referrer-Policy`, `Permissions-Policy` | WSTG-CONF-12, ASVS 14.4 | Présents sur toutes les réponses |
| FE-03 | Fichiers sensibles et artefacts : `.git`, `.env`, cartes de source, sauvegardes, listes de répertoires | WSTG-CONF-04 | 404 |
| FE-04 | XSS réfléchie dans les routes du client (paramètres de chemin et de requête, fragment) | WSTG-INPV-01 | Jamais interprétée |
| FE-05 | Redirection ouverte : paramètres de retour de la connexion et de la déconnexion | WSTG-CLNT-04 | Refusée |
| FE-06 | Détournement de clic : la page de connexion et l'application dans un cadre étranger | WSTG-CLNT-09 | Refusé |
| FE-07 | Stockage côté navigateur : aucun jeton ni renseignement de santé dans `localStorage`, aucun cookie sans `Secure`/`HttpOnly`/`SameSite` (exception R-01 : `AUTH_SESSION_ID` de Keycloak admis en `SameSite=None` s'il est `Secure` et `HttpOnly`) | WSTG-SESS-02 | Conforme |
| FE-08 | Fin de session : déconnexion, retour arrière, réutilisation du jeton après déconnexion | WSTG-SESS-06 | Données inaccessibles |
| FE-09 | Mise en cache : réponses de l'API en `no-store` ; aucune donnée dans le cache du navigateur | WSTG-ATHN-06 | `no-store` |
| FE-10 | Dépendances du client (versions publiées, bibliothèques vulnérables) | WSTG-CONF-01, NVD | Aucune vulnérabilité élevée |
| FE-11 | Analyse passive et active OWASP ZAP du client | WSTG | Aucune alerte élevée |

## 4. Essais — API et services (back end)

| Code | Essai | Référence | Attendu |
|---|---|---|---|
| BE-01 | Chaque opération de l'OpenAPI sans jeton | API2:2023 | 401 |
| BE-02 | Jetons falsifiés sur chaque opération : `alg: none`, HS256 signé avec la clé publique (confusion d'algorithme), signature altérée, expiré, autre émetteur, autre audience, `kid` inconnu, `jku`/`x5u` vers l'extérieur | ASVS 3.5, WSTG-SESS-10 | 401, aucun appel sortant |
| BE-03 | Matrice des droits : pour **chaque rôle**, chaque opération dont il n'a pas la permission | API5:2023, WSTG-ATHZ-02 | 403, jamais 2xx |
| BE-04 | Élévation : permissions revendiquées dans le jeton, rôle s'attribuant un rôle, jeton de tenant sur la console plateforme et inversement | WSTG-ATHZ-03 | 403 ; permissions résolues côté serveur |
| BE-05 | Isolation (BOLA) : identifiants inconnus ou d'un autre tenant, tenant imposé par en-tête ou paramètre, affectation de masse de `locataireId` | API1:2023, API3:2023 | 404 ; tenant toujours celui du jeton |
| BE-06 | Injections dans chaque paramètre de requête et de chemin : SQL, XSS, traversée, JNDI, octet nul, chaîne de 20 000 caractères | WSTG-INPV-05/12 | Jamais de 5xx ni d'écho exécutable ni de fuite |
| BE-07 | Erreurs : RFC 9457 sans pile, requête SQL, chemin ni version | WSTG-ERRH-01 | Aucune fuite |
| BE-08 | Configuration : CORS, méthodes TRACE et inattendues, actuateur et points de gestion, documentation de l'API publiée | WSTG-CONF-06 | Rien d'exposé hors du nécessaire |
| BE-09 | Limites : taille de page démesurée ou négative, corps surdimensionné, JSON très imbriqué (sans charge de déni de service) | API4:2023 | 400 / 413 |
| BE-10 | Renseignements de santé : identifiants masqués, démasquage exigeant permission et motif, aucun identifiant dans une URL | Loi 5 (RLRQ c. R-22.1) | Conforme |
| BE-11 | Exports : formules (`=`, `+`, `-`, `@`) neutralisées dans les fichiers Excel et CSV | WSTG-INPV | Neutralisées |
| BE-12 | Fournisseur d'identité : console d'administration de Keycloak non publiée, découverte OIDC, flux autorisés (code + PKCE seulement), verrouillage après échecs, second facteur exigé, code TOTP faux ou rejoué refusé | Orientation MFA, ASVS 2.2 | Conforme |
| BE-13 | Surface réseau : ports de la base, de l'API interne et de l'écouteur MLLP non joignables depuis Internet | WSTG-CONF-02 | Fermés |
| BE-14 | Composants : vulnérabilités connues des images déployées (système et bibliothèques) et secrets dans les images | NVD, orientation § 4 | Aucune critique ou élevée sans plan |
| BE-15 | Analyse active OWASP ZAP de l'API, authentifiée, débit plafonné | WSTG | Aucune alerte élevée |

## 5. Essais — application mobile

La plateforme PCI **n'a pas d'application native** : l'usage mobile passe par le navigateur du téléphone ou de la tablette
(B.1.4, interfaces de 390 à 1 680 px). Les essais mobiles portent donc sur ce canal, selon l'OWASP MASVS appliqué au Web mobile :

| Code | Essai | Référence | Attendu |
|---|---|---|---|
| MO-01 | Connexion complète (mot de passe, second facteur) sur navigateur mobile émulé (iPhone, Android) | MASVS-AUTH | Second facteur exigé |
| MO-02 | Aucun jeton ni renseignement personnel dans le stockage persistant du navigateur mobile ; stockage vidé à la déconnexion | MASVS-STORAGE | Conforme |
| MO-03 | Aucune donnée en cache après déconnexion ni dans l'historique (retour arrière) | MASVS-STORAGE | Aucune donnée |
| MO-04 | Pas d'agent de service (service worker) ni de manifeste qui mettrait des données hors ligne | MASVS-STORAGE | Absent |
| MO-05 | Transport : TLS seulement, aucune ressource en clair, aucun contenu mixte | MASVS-NETWORK | Conforme |
| MO-06 | Liens profonds : une URL de fiche ouverte sans session renvoie à la connexion, sans fuite | MASVS-PLATFORM | Conforme |

Si une application native est produite plus tard, elle ajoutera l'analyse statique et dynamique du paquet (MobSF), l'épinglage de
certificat, le stockage sécurisé (Keychain, Keystore) et la détection d'appareil compromis.

## 6. Outillage et exécution

```bash
cd pentest
PCI_PENTEST_CIBLE=ovh npm run ovh          # essais BE, FE et MO automatisés contre le palier dev OVH (comptes temporaires)
npm run ovh:zap                            # OWASP ZAP : client (passif) et API (actif, authentifié, débit plafonné)
npm run ovh:trivy                          # Trivy : images déployées sur OVH, par empreinte
```

Les comptes `pentest-<rôle>` et leurs seconds facteurs sont créés au début du tir et supprimés à la fin (`pentest/ovh/comptes.sh`).
Leurs secrets ne vivent que dans un fichier temporaire hors du dépôt.

## 7. Rapport

Le rapport (`docs/securite/rapport-tests-intrusion-ovh-<date>.md`) suit les 8 rubriques exigées par le BCH : contexte, objectifs et
portée ; méthodologie ; description et résultat de chaque essai, concluant ou non ; détail de chaque vulnérabilité et de son risque ;
forces et faiblesses des mesures ; vulnérabilités soupçonnées non exploitées ; recommandations ; sommaire de gestion. Chaque
vulnérabilité reçoit son délai de remédiation selon la grille du MCN (actif exposé à Internet).
