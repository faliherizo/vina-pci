# ST-23 — Alerte sur complication (formulaires d'événement désignés par le tenant)

| Épopée | Modules | Exigences |
|---|---|---|
| Rapports et indicateurs | `evenement` (désignation, signalement), `notification` (nouveau type), client (`evenement`) | A.4.12 (souhaitable), A.1.2.7 |

## Récit
En tant que conseillère en PCI, je veux être prévenue dès qu'une complication (colectomie, admission aux soins intensifs, décès
après une DACD…) est saisie dans la fiche d'un patient, afin d'en faire la revue sans attendre le rapport périodique.

## Validation au regard du besoin
- **A.4.12** : « complications (colectomies, mortalité post-DACD) avec alertes ». ST-19 livre le rapport des événements cliniques ;
  l'alerte restait à paramétrer (critère ◐ de la grille).
- Les complications sont des **événements de formulaire** du tenant (MT-06 b) : aucun formulaire « complication » n'est figé dans
  le code (ADR 0005). L'alerte porte donc sur des **formulaires désignés** par le tenant.
- Le canal d'alerte existant est la **boîte d'envoi des notifications** (MT-08 a, ADR 0014) : courriel bilingue sans renseignement
  de santé, lien vers l'application où l'authentification et les permissions s'appliquent.

## Hypothèses (à confirmer : Q-73)
| ID | Hypothèse |
|---|---|
| H-1 | Les complications sont **saisies** par la conseillère (formulaire d'événement) ; leur déduction de l'ADT ou du bloc opératoire (GIC, Q-60) viendra après réponse, en publiant le même signalement. |
| H-2 | Le **déclencheur** est la saisie d'un événement dont le formulaire est désigné par le tenant ; aucune condition sur les valeurs des champs (ex. « issue = décès ») n'est encore demandée. |
| H-3 | Les **destinataires** sont les adresses désignées par le tenant pour le type de notification « Complication saisie » (au plus 20) ; aucune par défaut. |
| H-4 | Le **délai** est celui de la boîte d'envoi (expédition planifiée, ADR 0014) ; la notification est préparée dans la transaction de la saisie, donc jamais perdue. |
| H-5 | Le courriel ne contient **aucun renseignement de santé** (ni patient, ni formulaire, ni valeur) : il mène au rapport des événements (UI-69). |
| H-6 | Au plus **20 formulaires** désignés par tenant ; seul un formulaire **publié** peut l'être. |

## Règles vérifiables
1. Désignation : liste d'identifiants de formulaires, chacun publié dans le tenant (sinon erreur de champ
   `evenement.alertes.formulaire-inconnu`), au plus 20 (`evenement.alertes.trop-de-formulaires`) ; la liste remplace la précédente.
2. Lecture : tous les formulaires publiés du tenant avec leur libellé et la marque « désigné ».
3. Saisie (ST-19 inchangée) : si le formulaire de l'événement est désigné, l'événement de domaine `ComplicationSignalee` est publié
   dans la transaction de la saisie (types neutres : tenant, événement, formulaire, installation).
4. Notification : une notification `COMPLICATION` est préparée par adresse désignée pour ce type ; aucune si aucun destinataire.
5. Permissions : `evenement.administrer` (lire et désigner) ; tenant du jeton (RLS).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un formulaire « Complication DACD » désigné et un destinataire pour « Complication saisie », **lorsque** une complication est saisie dans la fiche, **alors** une notification `COMPLICATION` est préparée pour ce destinataire. |
| CA-2 | **Étant donné** un formulaire non désigné, **lorsqu'**un événement est saisi, **alors** aucune notification n'est préparée. |
| CA-3 | **Étant donné** un identifiant de formulaire inconnu du tenant, **lorsque** la désignation est enregistrée, **alors** elle est refusée sur le champ `formulaires`. |
| CA-4 | **Étant donné** l'écran « Alertes de complication », **lorsque** l'administrateur coche un formulaire et enregistre, **alors** la désignation est conservée et réaffichée. |
| CA-5 | **Étant donné** un utilisateur sans `evenement.administrer`, **alors** la lecture et la désignation sont refusées (403). |

## Conception (ADR 0035)
- Module `evenement` : agrégat `AlertesComplication` (tenant, formulaires désignés), port `AlertesComplicationRepository`
  (Spring Data JPA, ADR 0009, une ligne JSONB par tenant), gestionnaires `DesignerAlertesComplicationGestionnaire` et
  `LireAlertesComplicationGestionnaire`, service `SignalementComplicationGestionnaire` appelé après la saisie, événement de domaine
  `ComplicationSignalee`.
- Module `notification` : type `COMPLICATION` (lien `/analytique/evenements`), écouteur `ComplicationSignaleeEcouteur`, courriel
  bilingue dans `messages*.properties`.
- API : `GET|POST /api/v1/evenements/alertes`.
- Client : écran « Alertes de complication » (`/administration/alertes-complication`, UI-72) ; le type « Complication saisie »
  apparaît dans l'écran des notifications (UI-46) pour désigner les destinataires.

## Tests
- Unitaires : `AlertesComplication`, gestionnaires (désignation, lecture, signalement), saisie qui signale ou non.
- Contrat de port : `AlertesComplicationRepository` (doublure et adaptateur JPA).
- Intégration : contrôleur (permissions, erreurs de champ, autre tenant) ; saisie d'une complication → notification préparée.
- BDD : `02-indicateurs.md` (alerte sur complication).
- E2E : `st23-alerte-complication` (désignation à l'écran, saisie, notification dans la boîte d'envoi) ; `ecrans.spec.ts`
  (« Alertes de complication »).

## Reste après réponse du client
- Q-73 : définition des complications (INSPQ), conditions sur les valeurs (ex. issue « décès »), destinataires par installation,
  alerte dans l'application en plus du courriel, déduction depuis l'ADT ou le bloc opératoire (Q-60).
