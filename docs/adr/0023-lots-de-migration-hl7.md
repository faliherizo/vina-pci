# ADR 0023 — Migration des données historiques par lots de messages HL7 rejoués dans la réception courante

- **Statut :** Accepté (révisé le 1er décembre 2026 : CSV converti dans la plateforme, ST-29) · **Date :** 2026-11-18

## Contexte
ST-10 doit migrer l'historique pertinent (EF-013, C-04) ; les extractions Clinibase CI, leurs volumes et leur forme ne sont pas connus
(Q-05). La réception HL7 v2 (ST-01, ST-01 bis) valide déjà chaque message, applique les correspondances du tenant, rapproche les
patients, rejette avec un motif stable et ignore un message déjà traité (MSH-10 par connecteur).

## Options
1. Attendre Q-05 : aucune migration démontrable.
2. Chargeur spécifique par table cible (CSV vers patients, séjours, cas) : contourne les règles du flux courant, double les
   validations, risque d'attribuer par défaut.
3. **Lots de messages HL7 rejoués dans la réception courante**, avec un rapport de réconciliation conservé.

## Décision
Option 3. Un lot est un fichier texte de messages HL7 (enveloppes FHS/BHS ignorées), découpé au segment MSH, plafonné à 5 000 messages ;
chaque message passe par `RecevoirMessageGestionnaire` dans sa propre transaction. Le rapport (`integration.lot_migration`) compte
messages lus, traités, sans effet, doublons et rejetés, groupe les rejets par cause et garde au plus cinq MSH-10 par cause.

## Conséquences
- (+) Mêmes validations, correspondances et exceptions que le flux courant (CA-3) ; idempotence acquise (CA-2) ; aucun nouveau chemin
  d'écriture dans les modules métier.
- (−) Le lot n'est pas atomique : un rejeu après correction ne retraite que les messages non encore traités.
- (−) Traitement synchrone borné (5 000 messages) ; un volume historique important exigera un traitement planifié par lots (à mesurer,
  JMeter) — ADR à réviser avec les volumes de Q-05.
- (−) Les extractions qui ne sont pas en HL7 doivent être converties hors plateforme.

## Révision du 19 novembre 2026 (addenda 01)
Q-05 répondue (A-4, A-8) : 2 ans d'admissions (Clinibase, Clinibase CI, SICHELD) depuis eClinibase ; aucun autre chargement. La
décision tient si l'extraction est fournie en messages ADT (Q-52) ; le volume se charge par lots successifs sous le plafond de 5 000.

## Révision du 1er décembre 2026 (addenda 02, réponse 27)
L'extraction sera fournie en **CSV** (B-27), pas en messages ADT. La décision tient : chaque ligne du CSV est **convertie dans la
plateforme** en message ADT HL7, puis rejouée par la réception courante (ST-29). Le tenant décrit le fichier à chaque chargement
(colonnes, séparateur, valeurs d'événement, formats de date) : aucune colonne n'est figée dans le code (ADR 0005). La conséquence
« (−) Les extractions qui ne sont pas en HL7 doivent être converties hors plateforme » est levée. Une ligne fautive est rejetée avec son
motif et repérée par `ligne-N` ; son identifiant de contrôle est la colonne désignée ou une empreinte stable de la ligne, ce qui
conserve l'idempotence (CA-2).
