# ADR 0066 — Socle de l'image du fournisseur d'identité reconstruit sur UBI 9 à jour

- **Statut :** Accepté (13 décembre 2026) · **Complète :** [ADR 0055](0055-defi-anti-robot-a-la-connexion.md) (image `identite-oidc`),
  [ADR 0058](0058-palier-de-demonstration-ovh.md) (palier OVH et sa chaîne)

## Contexte
La chaîne de livraison refuse une image qui porte une vulnérabilité critique ou élevée **corrigeable** (Trivy, `ignore-unfixed`).
Le 13 décembre 2026, la base Trivy signale CVE-2026-136270 (glibc, élévation de privilèges, élevée) dans l'image officielle
`quay.io/keycloak/keycloak:26.8.2`, dernière publiée (reconstruite le 7 décembre) : elle embarque glibc 2.34-290.el9_9, corrigée en
2.34-290.el9_9.2, déjà disponible dans les dépôts UBI 9. Toute livraison est bloquée, quel que soit le changement livré. L'image
officielle ne contient ni `dnf` ni `rpm` : impossible de mettre le paquet à jour par-dessus.

## Options
1. **Reconstruire le socle** comme le fait le Containerfile de Keycloak : `java-21-openjdk-headless`, `glibc-langpack-en`,
   `findutils` installés dans une racine vierge depuis UBI 9 (paquets du jour), copiés sur UBI 9 micro ; `/opt/keycloak` repris
   de l'image officielle épinglée par empreinte.
2. Exempter la CVE dans la porte jusqu'à une nouvelle image de Keycloak.
3. Attendre la prochaine reconstruction de l'image officielle, livraisons suspendues.

## Décision
**Option 1.** Images UBI 9 et UBI 9 micro épinglées par empreinte ; utilisateur 1000, groupe 0, variables `LANG` et
`KC_RUN_IN_CONTAINER`, ports et point d'entrée identiques à l'image officielle. Le remplacement de Guava (CVE-2026-102554) et
`kc.sh build` sont inchangés.

## Conséquences
- La porte reste entière : l'image reconstruite passe Trivy sans exemption (0 critique ou élevée corrigeable ; l'officielle : 3).
- Vérifié : pile conteneurisée et E2E `st14-authentification` (connexion par l'annuaire, défi anti-robot, enrôlement et code TOTP).
- Les correctifs du système suivent désormais le rafraîchissement des empreintes UBI, à faire avec chaque montée de Keycloak ou
  chaque alerte de la porte ; la JVM devient celle d'UBI 9 (OpenJDK 21 de Red Hat, comme l'image officielle).
- Retour à `FROM quay.io/keycloak/keycloak` dès qu'une image officielle passe la porte : le socle reconstruit n'est pas une fin.

## Options écartées
- **Exemption** : affaiblit une porte de sécurité pour une faille dont le correctif existe ; décision qui reviendrait à la direction.
- **Attente** : bloque toute livraison pour une durée inconnue (les reconstructions de Keycloak sont espacées d'une à trois semaines).
