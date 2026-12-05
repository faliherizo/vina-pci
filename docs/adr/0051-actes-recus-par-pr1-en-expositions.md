# ADR 0051 — Actes reçus par interface (segment PR1) traduits en expositions par les correspondances du tenant

- **Statut :** Accepté (5 décembre 2026), sous réserve des réponses à Q-101 et Q-102 · **Story :** [ST-46](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-46/01_story_et_analyse.md)
- **S'appuie sur :** [ADR 0005](0005-configuration-dynamique-par-catalogues.md) (catalogues et correspondances),
  [ADR 0046](0046-chirurgien-designe-par-le-referentiel.md) (chirurgien désigné), ST-01 et ST-30 (réception HL7, flux consolidé)

## Contexte
Réponse C-52 (addenda 03) : les interfaces GIC (bloc opératoire) et Renal insight (hémodialyse) sont **valorisées** et réalisées en
phase 2. Réponse C-79 : les interventions et la dialyse viendront des **systèmes existants**. Le format exact n'est pas connu (Q-101,
Q-102). La solution reçoit déjà le HL7 v2.5 par MLLP et HTTPS au travers de l'engin d'interface (B.7.1, B.7.16) et tient des
expositions saisies (ST-03 bis), dont les dénominateurs (jours-dispositif, interventions) dépendent.

## Options
1. **Message propre à chaque système** (fichier quotidien GIC, fichier Renal insight). Écartée par défaut : un analyseur par système,
   aucune norme, et l'engin d'interface sait déjà produire du HL7.
2. **`BAR^P12` HL7 v2.5 avec un segment `PR1` par acte**, reçu par un connecteur comme un ADT. **Retenue** : segment normalisé pour les
   procédures, porté par l'engin d'interface, réutilise le rapprochement du patient, la consignation des messages, l'accusé et le
   retraitement des exceptions.
3. **`SIU^S12`** (rendez-vous du bloc). Écartée : un rendez-vous n'est pas un acte réalisé.

## Décision
- L'analyseur HL7 reconnaît `BAR` : PID, PV1 facultatif (établissement PV1-3.4 pour un flux consolidé), un acte par `PR1` (code
  PR1-3.1, moment PR1-5, chirurgien PR1-11.1) ; au plus 50 actes ; un acte incomplet rend le message illisible.
- Le module `integration` rapproche le patient puis remet les actes au module `exposition` par le port publié `EnregistrementActes`
  (vue `ActesRecusVue`, types neutres) ; le message est « traité » si au moins une exposition est créée, « sans effet » sinon.
- Le module `exposition` traduit chaque code par la **correspondance** du tenant (système source du connecteur → valeur en vigueur du
  catalogue des types d'exposition désigné) : aucun code d'acte n'est figé dans le code. Le chirurgien est traduit de même vers le
  catalogue désigné des chirurgiens (ADR 0046) ; inconnu, il n'est pas précisé (jamais deviné). Le **type de chirurgie** (ST-21) n'est
  pas renseigné : le code de l'acte est celui de la source, pas un code de la nomenclature du tenant qu'exige l'ADR 0033, et une
  séance de dialyse n'en a pas. Une correspondance vers cette nomenclature s'ajoutera si la réponse à Q-101 la rend utile.
- Les valeurs traduites (type, chirurgien) doivent être **en vigueur à la réception**, comme pour une déclaration saisie : une
  valeur retirée depuis l'acte ne sert plus à déclarer.
- L'exposition est de provenance `INTERFACE`, signée `hl7:<système source>` ; un acte futur, sans correspondance en vigueur ou déjà
  reçu (même patient, type et début) est ignoré : rejouer un message est sans effet.

## Conséquences
- Positives : GIC et Renal insight ne demandent que la configuration d'un connecteur et de correspondances, sans programmation ; les
  dénominateurs (ST-03 bis) se remplissent sans saisie ; le simulateur (projet `simulateurs/`) peut produire ces messages.
- Négatives : une séance de dialyse est un acte ponctuel (début seulement) ; une exposition « durée » (cathéter) exigera une fin, non
  portée par `PR1` — à revoir avec Q-102. Le contrôle des doublons ne voit pas un acte corrigé à la source (moment modifié) : il crée
  une seconde exposition, retirable par la conseillère.
- Le contrôle des doublons est une lecture suivie d'une écriture, sans contrainte d'unicité : deux messages différents portant le
  même acte, reçus **au même instant** par deux connexions (MLLP et HTTPS), peuvent créer deux expositions. Cas jugé improbable
  (un engin d'interface émet un message à la fois par destination) ; l'exposition en trop se retire dans la fiche. Un index unique
  partiel sur les expositions de provenance `INTERFACE` fermerait ce cas si l'essai d'intégration le montre.
- Un acte ancien dont la valeur a été retirée depuis est ignoré (« sans effet ») : la reprise d'un historique passe par la reprise
  (ST-47), pas par l'interface.
- PR1-11 (chirurgien) est conservé par HL7 v2.5 pour compatibilité ; le segment `ROL` le remplace. Si l'engin d'interface ne remplit
  que `ROL` (Q-101), l'analyseur lira `ROL` (rôle « chirurgien ») sans autre changement.
- À la réponse à Q-101 ou Q-102 : si un autre format est imposé, seul l'analyseur change ; le port `EnregistrementActes` reste.
