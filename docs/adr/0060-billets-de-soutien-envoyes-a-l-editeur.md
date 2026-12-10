# ADR 0060 — Billets de soutien : envoi consenti à l'éditeur, module `soutien` ouvert à la portée plateforme

- **Statut :** Accepté · **Date :** 2026-12-09 · **Contexte :** demande du 9 décembre 2026 (billetterie P1 à P4 de l'espace
  super-administrateur), B.13.7, B.13.13, annexe 5 du devis ; décision de l'utilisateur du 9 décembre 2026 (« envoi consenti »,
  « capture automatique »)

## Contexte
Un utilisateur d'un tenant signale un problème depuis l'application : message, priorité P1 à P4 (annexe 5), page en cours et capture
d'écran. L'éditeur traite le billet depuis sa console. Le billet est donc écrit dans la portée du tenant et lu dans la portée
plateforme. Or l'[ADR 0011](0011-portee-plateforme-et-registre-des-tenants.md) réserve la portée plateforme au module `locataire`
(règle ArchUnit `porteePlateformeReserveeAuxModulesLocataireEtSoutien`), afin qu'elle ne serve jamais à lire les données d'un tenant. Une capture
d'écran peut montrer des renseignements de santé (Loi 25, B.10.10, B.12.1).

## Options
1. **Envoi consenti.** Le billet est une communication que l'utilisateur adresse lui-même à l'éditeur. Il voit la capture avant
   l'envoi, peut la retirer, et doit attester qu'elle ne montre aucun renseignement de santé. Un module `soutien` est ouvert à la
   portée plateforme, pour ses seules tables.
2. **Accès de soutien accordé.** Le billet reste une donnée du tenant ; l'éditeur ne le lit qu'avec un accès temporaire accordé par
   l'administrateur du tenant. C'est plus sûr, mais plus lourd pour un simple signalement, et l'éditeur ne voit pas la file de ses
   billets sans ces accès.
3. **Message seulement.** La capture reste dans le tenant ; l'éditeur ne la voit jamais. C'est simple, mais le diagnostic devient
   aveugle.

## Décision
Option 1, retenue par l'utilisateur.
- **Consentement explicite** à chaque envoi :
  - envoi à l'éditeur accepté ;
  - si une capture est jointe, attestation « aucun renseignement de santé visible ».
  Sans consentement, le serveur refuse : 400 `soutien.consentement-requis`, ou `soutien.attestation-capture-requise` pour la capture.
- **Portée plateforme étendue au seul module `soutien`.** La règle ArchUnit admet `..soutien..` à côté de `..locataire..`. Le
  module `soutien` n'emploie la portée plateforme que pour ses propres tables : billets, messages, captures et consultations. Il ne
  lit aucune donnée clinique et n'accède à aucune autre table du tenant.
- **Tables du tenant.** Chaque table porte `locataire_id NOT NULL`, une clé `(locataire_id, id)` et une RLS forcée. La politique
  admet le tenant courant ou la portée plateforme, comme le registre des tenants.
- **Capture chiffrée.** AES-256-GCM avec une clé dérivée par tenant et par usage (HKDF, contexte `pci/capture-soutien/v1`), à partir
  de la clé maîtresse existante. Les données authentifiées sont le tenant et le billet. La capture est limitée à 3 Mio et aux
  formats PNG ou JPEG, vérifiés par leur signature binaire.
- **Transparence.** Chaque consultation de la capture par l'éditeur est consignée : opérateur et heure. Le demandeur voit ces
  consultations dans son billet.
- **Aucune capture ni texte de billet dans un journal applicatif ou un `toString()`** (normes §3.4).
- **Capture automatique** dans le navigateur, avec la bibliothèque `html-to-image`. Elle est préférée à `html2canvas` parce qu'elle
  est plus légère et activement maintenue ; elle passe l'audit de dépendances (`npm audit`) avant intégration. Les champs de saisie
  sont exclus de la capture, ainsi que les listes déroulantes et les modales ouvertes. L'adaptateur vit dans un nouveau paquet
  client `infrastructure/navigateur` (adaptateurs des API du navigateur) ; la règle ESLint `boundaries` y admet cette seule
  bibliothèque. Les passerelles `infrastructure/http` du même module peuvent en dépendre : la lecture d'une image reçue en adresse
  `data:` (FileReader) y vit aussi.

## Conséquences
- **Positives :**
  - B.13.7 est couvert : système de billets traçable, fil de messages ;
  - B.13.13 aussi : priorités et délais de l'annexe 5, échéances calculées et retards signalés ;
  - le diagnostic s'appuie sur ce que l'utilisateur voyait.
- **Négatives :**
  - une seconde porte vers la portée plateforme existe : elle est bornée par la règle ArchUnit et par le test d'isolation du module ;
  - **risque résiduel accepté** : le consentement repose sur l'attestation de l'utilisateur. La capture reproduit l'écran tel quel ;
    signalée depuis une liste de patients, une fiche de dossier ou un tableau de cas, elle montre des noms, des identifiants et
    des résultats, qui sortent alors du tenant vers l'éditeur. Aucun masquage automatique n'est fiable sur une image. D'où les
    mesures qui en réduisent la portée sans l'annuler :
    - l'aperçu retirable dans la modale ;
    - le chiffrement au repos ;
    - un affichage seulement à la demande, consigné avant divulgation et visible du demandeur ;
    - la conservation limitée à celle du billet (rétention à fixer avec le client, Q à ouvrir).

    Un masquage des zones sensibles avant capture (attribut posé sur les composants qui affichent un renseignement de santé)
    est la piste d'amélioration ;
  - seule la consultation d'une capture enregistre l'opérateur. Une réponse, un reclassement ou un changement de statut
    n'enregistrent que l'auteur « éditeur » et l'heure, comme les actions de la console des tenants. Un journal des actions de la
    plateforme, commun aux deux modules, reste à décider ;
  - les jours ouvrables ne comptent que les fins de semaine : les jours fériés sont à préciser avec le client (Q à ouvrir).
