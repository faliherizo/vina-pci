# ADR 0038 — Statut de porteur renvoyé au système d'admission par la boîte d'envoi des transmissions

- **Statut :** Accepté (26 novembre 2026, hypothèses en attente de Q-81) · **Story :** [ST-28](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-28/01_story_et_analyse.md)

## Contexte
A.4.3 (souhaitable) demande une synchronisation **bidirectionnelle** avec le système d'admission pour l'identification des porteurs
de germes résistants. Le sens entrant existe : l'ADT reçu (ST-01) rattache le séjour, et l'admission d'un porteur connu déclenche une
alerte (ST-05). Le sens sortant manque : le système d'admission n'apprend pas qu'un patient est devenu porteur, ni qu'il ne l'est plus.
Le format, la destination et le transport ne sont pas décrits (Q-04 répondue « souhaitable », Q-81 sans réponse). La plateforme a déjà
une boîte d'envoi sortante fiable (ST-07 a : préparation dans la transaction, reprises espacées, exception sur refus) et un canal HL7 v2
provisoire vers SI-SPIN (ADR 0022).

## Options
1. **Nouvelle destination `ADMISSION` de la boîte d'envoi des transmissions** : le module `alerte` publie `PortageSignale` (début, fin) ;
   le module `transmission` prépare une transmission si le tenant l'a activée, et un canal HL7 v2 provisoire (`ADT^A08`, segment `OBX`
   du statut) l'envoie à l'adresse fournie par l'exploitation.
2. **Boîte d'envoi propre au module `alerte`** : duplication des reprises, des statuts et de l'écran de suivi.
3. **Exposer une API de lecture des porteurs** que le système d'admission interrogerait : déplace la synchronisation chez le client,
   sans garantie de délai, et le système d'admission ne sait pas consommer d'API REST (Q-04).
4. **Attendre Q-81** : laisse A.4.3 non couverte à l'évaluation.

## Décision
**Option 1.** Elle réutilise la file sortante éprouvée (aucune transmission perdue, reprises, écran de suivi, journal de divulgation)
et garde le format dans un adaptateur remplaçable, comme pour SI-SPIN. La charge d'une transmission devient une interface scellée
(`Charge`) à deux réalisations : la décision de cas (ST-07) et le mouvement de portage (ST-28). L'option 2 duplique une mécanique
critique ; l'option 3 suppose un consommateur qui n'existe pas ; l'option 4 renonce à une exigence codable sous hypothèses.

## Conséquences
- Désignation du tenant étendue : `portagesVersAdmission` (faux par défaut ; rien n'est envoyé sans activation). Colonne
  `transmission.designation.portages_admission` (changeset `transmission:002`).
- Propriétés d'exploitation `pci.transmission.admission.*` (adresse HTTPS hors poste local, jeton, délai, version) : adresse vide =
  destination non configurée, la transmission attend et est revue chaque heure (comportement de ST-07 a).
- Message provisoire : `MSH` (`ADT^A08`), `PID` (dossier de l'installation du séjour en cours, date de naissance, sexe), `OBX` du
  statut (`PORTEUR`, agent, `F` au début, `D` à la fin, date). Accusé `MSA` synchrone, comme SI-SPIN. Format à confirmer (Q-81).
- Le dossier est celui de l'installation du **séjour en cours** au moment du mouvement ; sans séjour en cours, la transmission passe en
  exception « données incomplètes » (motif visible dans la file), à reprendre quand le format sera confirmé.
- L'événement `PortageSignale` n'expose que des UUID, une date et le mouvement : tout autre consommateur s'y branche sans dépendre
  du module `alerte`.
