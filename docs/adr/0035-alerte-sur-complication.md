# ADR 0035 — Alerte sur complication : formulaires désignés et boîte d'envoi des notifications

- **Statut :** Accepté (24 novembre 2026, hypothèses en attente de Q-73) · **Story :** [ST-23](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-23/01_story_et_analyse.md)

## Contexte
A.4.12 (souhaitable) demande des alertes sur les complications (colectomies, mortalité post-DACD). Depuis ST-19, ces complications
sont des événements de formulaires définis par le tenant (MT-06 b) ; le code ne connaît aucun formulaire « complication »
(ADR 0005). La définition qui fait foi, le déclencheur, les destinataires et le délai ne sont pas confirmés (Q-73). La plateforme
dispose d'un canal d'alerte : la boîte d'envoi des notifications (ADR 0014), alimentée par des événements de domaine.

## Options
1. **Désignation de formulaires dans le module `evenement`** : le tenant désigne les formulaires qui déclenchent une alerte ; la
   saisie d'un événement d'un formulaire désigné publie `ComplicationSignalee`, que le module `notification` transforme en
   notifications d'un nouveau type `COMPLICATION`.
2. **Attribut « déclenche une alerte » sur la définition du formulaire** (module `configuration`).
3. **Moteur de règles d'alerte** : conditions sur les valeurs des champs (ex. « issue = décès »), destinataires par règle.
4. **File d'alertes dans l'application** (module `alerte`, comme les alertes de porteur, avec accusé de réception).

## Décision
**Option 1.** Elle livre l'alerte avec les briques existantes (événement de domaine, boîte d'envoi, destinataires par type) et
reste dans le module qui possède la saisie. L'option 2 lie une décision opérationnelle au cycle de version et de publication des
formulaires : changer de destinataire d'alerte obligerait à publier une nouvelle version. L'option 3 anticipe une réponse que le
client n'a pas donnée (Q-73) ; elle s'ajoutera au-dessus de la désignation si des conditions sur les valeurs sont demandées.
L'option 4 exigerait de généraliser la file des alertes de porteur (portage, mouvement, accusé) à des événements de nature
différente ; elle reste possible en consommant le même événement de domaine.

## Conséquences
- Une permission `evenement.administrer` (lecture et désignation) ; les rôles du tenant la reçoivent par configuration (ADR 0007).
- Une table `evenement.alertes_complication` (une ligne JSONB par tenant, RLS forcée).
- Un quatrième type de notification `COMPLICATION` : ses textes sont dans `messages*.properties` (serveur) et dans les ressources du
  client (libellé et aide de l'écran des notifications). Le courriel ne porte aucun renseignement de santé.
- L'événement de domaine n'expose que des UUID : un futur consommateur (file d'alertes, interface sortante) s'y branche sans
  dépendre du module `evenement`.
- Une complication déduite de l'ADT ou du bloc opératoire (Q-60) publiera le même événement.
- La saisie et son signalement partagent une unité de travail (`UniteDeTravailEvenement`) : sans elle, chaque adaptateur a sa propre
  transaction et une panne entre les deux perdrait l'alerte. Contrepartie : un échec de préparation annule la saisie.
- La désignation est journalisée comme toute modification de configuration (ADR 0013, famille `evenement.alertes`).
