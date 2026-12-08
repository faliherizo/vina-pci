# ADR 0054 — Rendez-vous eRDV (HL7 SIU) tenus par le module `parcours`, signalés une fois par version

- **Statut :** Accepté (7 décembre 2026), sous réserve de la réponse à Q-116 · **Story :** [ST-51](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-51/01_story_et_analyse.md)
- **S'appuie sur :** [ADR 0051](0051-actes-recus-par-pr1-en-expositions.md) (non remis en cause : un rendez-vous n'est pas un acte
  et ne crée aucune exposition), [ADR 0003](0003-cqrs-sans-event-sourcing.md), [ADR 0009](0009-spring-data-jpa-pour-les-nouveaux-adaptateurs.md),
  [ADR 0039](0039-persistance-portable-entre-sgbd.md) (schéma et requêtes portables)

## Contexte
L'addenda 04 (D-101) précise que les transactions eRDV sont des messages **HL7 SIU**. L'interface eRDV figure parmi les interfaces
à développer du devis. Nous retenons l'usage proposé en Q-116 : alerter l'équipe PCI qu'un **porteur** (portage actif, module
`alerte`) ou un usager **sous précautions additionnelles** (module `precaution`) a un rendez-vous à venir en clinique, afin que la
clinique soit prévenue. Trois questions de conception se posaient :
1. quel module **possède** le rendez-vous ;
2. qui décide qu'un rendez-vous est **à signaler**, alors que la décision combine deux modules ;
3. comment garantir **au plus un avis par rendez-vous et par version** malgré les rejeux et les déplacements.

Le graphe des modules contraint la réponse : `alerte` dépend déjà de `parcours` ; `integration` dépend de `alerte`, `precaution`
et `parcours` ; `notification` dépend de `integration` et de `alerte`. Aucun cycle n'est permis (`ArchitectureTest`).

## Options
1. **Rendez-vous dans `integration`.** Le module de réception garderait une donnée clinique durable, lue par un écran : il deviendrait
   un module métier. Écartée.
2. **Rendez-vous dans `alerte`.** Proche du portage, mais une précaution n'est pas un portage, et `alerte` devrait lire `precaution`.
   Écartée.
3. **Nouveau module `rendezvous`.** Propre, mais un module de plus pour un agrégat et une liste, avec ses règles d'accès, son
   changelog et ses écrans ; le rendez-vous est une étape du parcours de l'usager comme le séjour. Écartée pour l'instant
   (réversible : l'agrégat est isolé dans ses paquets).
4. **Rendez-vous dans `parcours`, décision « à signaler » prise par `integration`.** Retenue.

## Décision
- **Propriétaire : `parcours`.** Agrégat `RendezVous` (référence source `SCH-2.1`/`SCH-1.1` unique par tenant et système source,
  planification = date-heure, installation, clinique `AIL-3.1`, statut `PREVU`/`ANNULE`, `version`). Table `parcours.rendez_vous`
  (changeset `parcours:008-rendez-vous`) : `locataire_id NOT NULL`, clé `(locataire_id, id)`, RLS forcée, SQL portable.
- **Port publié** `parcours.application.port.EnregistrementRendezVous#recevoir(LocataireId, RendezVousRecuVue)` : seule entrée du
  module pour `integration`, avec des types neutres (UUID, texte, date-heure).
- **Orchestration dans `integration`** (`TraitementRendezVousGestionnaire`) : le gestionnaire rapproche le patient par `PID-3`. Un
  patient inconnu donne l'exception `integration.patient-inconnu`, et aucun dossier n'est créé. Le gestionnaire lit ensuite les deux
  statuts au jour de réception : le port existant `alerte.StatutPorteur` et le nouveau port publié
  `precaution.application.port.StatutPrecautions`. Il transmet enfin `estASignaler` à `parcours`. `parcours` ne dépend ainsi ni
  d'`alerte` ni de `precaution`.
- **Signalement une fois par version** : `RendezVous#signaler(aujourdhui)` mémorise `version_signalee`. Un rendez-vous déjà signalé
  dans sa version courante, annulé ou passé (jour de début antérieur au jour de réception) ne l'est pas. Un message identique au
  rendez-vous conservé est « sans effet » : pas de nouvelle version, donc pas de nouvel avis. Le signalement publie
  `PorteurAttenduSignale(locataire, rendezVous)` (types neutres) ; `notification` en fait l'avis `PORTEUR_ATTENDU` (type et moment
  seulement, ST-32).
- **Liste des porteurs attendus** (`GET /api/v1/parcours/rendez-vous-attendus`, `parcours.lire`) : les rendez-vous prévus, à venir,
  dont la **version courante** a été signalée, limités aux installations de la portée. Sans nom ni identifiant patient : un lien
  vers la fiche, qui applique ses propres règles.
- **Événements** : `S12` crée ; `S13`/`S14` mettent à jour (ou créent si le `S12` a été perdu) ; `S15` annule ; `S26` est accusé
  « sans effet » ; tout autre `SIU` est refusé comme événement non pris en charge.

## Conséquences
- (+) Aucun cycle entre modules ; chaque module garde sa règle : `parcours` sait ce qu'est un rendez-vous et sa version, `integration`
  sait quels statuts rendent un usager « à signaler ».
- (+) Rejeu, doublon et déplacement sont tous traités par la version : un avis par version, jamais deux.
- (−) Le statut est évalué **à la réception**, pas au jour du rendez-vous : un usager devenu porteur après la réception n'est pas
  signalé tant qu'aucun nouveau message n'arrive. Un rappel planifié le reprendrait ; hors périmètre tant que Q-116 n'est pas
  répondue.
- **Fusion de dossiers** (ADR 0041) : le rapprochement rend le survivant ; un rendez-vous créé sur un dossier ensuite absorbé reste
  rattaché à ce dossier, et le survivant reçu le poursuit (port publié `patient.EquivalencesPatients`, ADR 0047). Un patient sans
  lien de fusion reste refusé (`parcours.rendez-vous.autre-patient`).
- **Rétention** : `parcours.rendez_vous` n'entre pas encore dans la purge de MT-08 c (séjours et mouvements seulement) ; écart à
  combler par une story de suite.
- Un rendez-vous déplacé d'un usager qui n'a plus de statut quitte la liste : sa nouvelle version n'est pas signalée. C'est l'effet
  voulu, la liste ne montrant que des signalements à jour.
- Révision si Q-116 précise un autre usage (absences `S26`, rappel à J-1, clinique en `AIL-3` différente), ou si un module
  `rendezvous` devient nécessaire.
