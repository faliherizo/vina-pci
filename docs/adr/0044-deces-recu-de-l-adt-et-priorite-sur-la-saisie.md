# ADR 0044 — Décès reçu de l'ADT : provenance tracée et priorité sur la saisie

- **Statut :** Accepté (4 décembre 2026, Q-74 partielle) · **Story :** [ST-34](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-34/01_story_et_analyse.md)
- Complète l'[ADR 0034](0034-module-mortalite.md) (module `mortalite`), dont il réalise la « future provenance ADT ».

## Contexte
La réponse 74 de l'addenda 03 (constat C-66) indique que la date du décès, et la cause, **viennent de l'ADT**. ST-22 ne connaissait
que la saisie dans la fiche. HL7 v2.5 porte le décès dans PID-29 (date et heure), PID-30 (indicateur) et PV1-36 (disposition de
sortie, table 0112 définie par chaque système source), la cause éventuellement dans PDA-1. La saisie doit rester possible en
complément (établissement sans ADT, revue de mortalité). Un décès peut donc avoir deux sources ; il faut une règle de priorité qui
n'écrase jamais une saisie en silence et ne compte jamais deux fois le même décès dans le rapport (A.4.6, A.4.8).

## Options
1. **Un seul décès actif, priorité par élément, provenance tracée** : l'ADT fait foi pour la date ; la saisie fait foi pour la cause
   et l'imputabilité ; une date saisie remplacée par l'ADT est conservée ; chaque élément porte sa provenance (`SAISIE`, `INTERFACE`).
2. **La saisie prime sur tout** : un décès saisi ignore l'ADT.
3. **L'ADT écrase tout** : date, cause et imputabilité reçues remplacent la saisie.
4. **Deux décès parallèles** (reçu, saisi) réconciliés à l'écran.

## Décision
**Option 1.**
- Le module `mortalite` publie le port `EnregistrementDeces#signaler` ; `integration` lui transmet, en types neutres, les champs de
  décès du message, le patient et l'installation **du séjour** (PV1-19), le système source du connecteur et la date de sortie d'un A03.
- `mortalite` décide s'il y a décès : PID-30 = `Y`, PID-29 présent, ou PV1-36 traduit, par la correspondance en vigueur du tenant,
  vers le catalogue qu'il désigne pour le rôle `mortalite.disposition-deces` (ADR 0005 : aucune valeur figée ; mécanisme de ST-13 bis
  et ST-33). Date : PID-29, sinon date de sortie ; aucune ou future : rien n'est enregistré.
- L'agrégat `Deces` applique la priorité (`recevoirDeNouveau`, `completer`) et trace la provenance, la date saisie remplacée et la
  dernière modification (auteur `hl7:<système>` pour une réception). Un message identique est sans effet (idempotence).
- La saisie complète par une commande dédiée (`POST …/deces/{deces}/complement`) ; une seconde déclaration reste refusée (409).

L'option 2 contredit C-66 (la source officielle serait ignorée dès qu'une saisie existe). L'option 3 détruit la revue de mortalité
(cause, imputabilité) à chaque message ADT. L'option 4 rompt la règle « un décès actif par patient » (H-2 de ST-22) et expose le
rapport au double compte.

## Conséquences
- **Positives** : la date officielle arrive sans ressaisie ; rien de saisi n'est perdu ni écrasé sans trace ; les correspondances du
  tenant suffisent pour un nouveau système source.
- **Négatives** : la disposition PV1-36 est traduite **à la réception** (le décès est un agrégat à créer) : une correspondance ajoutée
  après coup ne s'applique qu'aux messages suivants (rejeu par la source ou le CSV) — écart assumé avec l'ADR 0027, qui traduit à la
  lecture. Un décès reçu retiré à tort est recréé si la source le renvoie : la correction se fait à la source.
- La cause devient facultative (`mortalite.deces.cause` nullable) : un décès reçu sans PDA s'affiche « à compléter ».
- **Q-74 reste partielle** : la distinction « attribuable » / « toutes causes » n'est pas tranchée ; les totaux de ST-22 sont
  inchangés.
