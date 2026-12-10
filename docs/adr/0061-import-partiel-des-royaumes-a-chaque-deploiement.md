# ADR 0061 — Royaumes de démonstration : import partiel sans écrasement à chaque déploiement, secrets manquants complétés

- **Statut :** Accepté · **Date :** 2026-12-09 · **Contexte :** ST-67 (comptes de démonstration par profil métier) ; amende
  l'[ADR 0058](0058-palier-de-demonstration-ovh.md) sur la mise à jour des royaumes d'un palier existant.

## Contexte
L'ADR 0058 importe les royaumes Keycloak d'un palier (`--import-realm`) **au premier démarrage seulement** ; une modification
versionnée n'atteint pas un palier existant. Or deux stories en ajoutent :
- ST-67 : six comptes de profils métier dans `pci-demo` ;
- ST-68 : les rôles `plateforme.soutien.*`, à rendre à l'opérateur dans `pci-plateforme`.

Sur le palier OVH en service, ces ajouts restent invisibles. Les nouveaux mots de passe manquent aussi au `.env`, que
`preparer-le-palier.sh` refuse de réécrire, et leur absence fait échouer toute commande Compose (`:?`).

## Options
1. **Statu quo** : chaque ajout passe à la main par la console d'administration de Keycloak (tunnel SSH), et chaque secret est
   ajouté à la main au `.env`. Rien n'est automatisé, les oublis ne sont pas détectés, et l'état du palier s'écarte du dépôt.
2. **Réimport complet** (`ifResourceExists=OVERWRITE`, ou suppression puis réimport du royaume) : le dépôt redevient la vérité, mais
   les comptes existants sont recréés. Un mot de passe changé à la console serait perdu, les sessions coupées, et un réglage fait
   à la main serait effacé.
3. **Import partiel sans écrasement** à chaque déploiement (`partialImport`, `ifResourceExists=SKIP`), avec ajout explicite des
   rôles nouveaux à un compte existant, et complément des secrets manquants au `.env` avant toute commande Compose.

## Décision
Option 3, dans la chaîne (`deploiement/pipeline/ovh.mjs`) :
- **Étape « secrets de démonstration complétés »**, juste après « palier préparé » :
  - pour chaque compte de la liste `COMPTES_DEMONSTRATION`, la variable absente est tirée par `openssl` et ajoutée au `.env` ;
  - une ligne existante n'est jamais modifiée, et aucune valeur n'est affichée.
- **Étape « comptes de démonstration »**, après la bascule :
  - chaque royaume versionné est substitué sur l'hôte dans un fichier temporaire privé, effacé en sortie. Seules les valeurs du
    `.env` de forme sûre (`[A-Za-z0-9.-]`) sont substituées ;
  - un gabarit `${PCI_…}` non substitué arrête l'étape avant tout envoi ;
  - le royaume est ensuite importé en partie par `kcadm`, en `SKIP` : ce qui existe n'est pas touché ;
  - les rôles ajoutés à un compte existant sont rendus par `add-roles` (liste `ROLES_RATTRAPES`, ajout idempotent).
- La liste des comptes est unique. Des essais vérifient que les royaumes, `preparer-le-palier.sh` et la composition déclarent
  exactement les mêmes variables.

## Conséquences
- Un compte ou un rôle ajouté au dépôt atteint le palier existant au déploiement suivant, sans geste manuel.
- Ce qui existe reste maître : un mot de passe changé à la console est conservé (vérifié par essai réel). En contrepartie, la
  **modification** d'un compte existant dans le dépôt (prénom, rôles retirés) ne se propage pas. Elle reste un geste de console,
  ou un ajout à `ROLES_RATTRAPES` pour un rôle.
- **Un compte supprimé à la console est recréé** au déploiement suivant, avec le mot de passe du `.env`, et un rôle de
  `ROLES_RATTRAPES` retiré à la main est rendu. Révoquer un compte de démonstration (par exemple après une fuite de son mot de
  passe) se fait donc par **désactivation** (`enabled=false`, conservée par l'import en `SKIP`) et changement de mot de passe,
  jamais par suppression.
- `kcadm` se connecte avec l'administrateur d'amorçage, déjà dans l'environnement du conteneur (limite de l'ADR 0057) : son mot de
  passe apparaît dans la liste des processus du conteneur le temps de la connexion.
- L'étape suit la bascule : son échec rétablit la version validée, comme celui de l'amorçage. Un Keycloak indisponible empêche donc
  le déploiement, ce qui est voulu, puisque l'essai de fumée l'exigerait de toute façon.
