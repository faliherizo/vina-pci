# ST-32 — Notifications dans l'application, canal courriel désactivable

## Récit
En tant que **conseillère PCI**, je veux voir dans l'application, avec un compteur de non lus, les avis qui me concernent (alerte
porteur, message en exception, événement de sécurité, complication), afin d'être prévenue sans courriel. En tant
qu'**administrateur du tenant**, je veux désactiver le canal courriel, que Santé Québec Outaouais ne veut pas.

## Validation au regard du besoin
- **Réponses 35 et 82 (addenda 03, Q-41)** : notification **dans l'application** seulement. Jusqu'ici, seul le courriel existait
  (MT-08 a).
- **Réponse 65 (Q-73)** : l'alerte de complication DACD est souhaitée dans l'application (ST-23 l'envoyait par courriel).
- **Réponse 33** : les rapports sont transmis **à la main** ; aucun envoi automatisé n'est ajouté.
- Exigences : A.2.1, A.4.12, A.7.7, EF-006.

## Conception
- Un **avis** par événement et par tenant (type, moment ; aucune donnée de l'événement, aucun renseignement de santé), émis dans la
  transaction de l'événement, quel que soit le canal courriel.
- Un avis n'est visible que des utilisateurs qui détiennent la **permission de la vue vers laquelle il mène** (alerte porteur :
  `alerte.lire` ; message en exception : `integration.lire` ; événement de sécurité : `securite.evenements.gerer` ; complication :
  `evenement.lire`), permissions **résolues côté serveur à chaque requête** (MT-07). Aucune liste de destinataires à tenir.
- L'état « lu » est **propre à chaque utilisateur** (sujet stable du fournisseur d'identité) : lecture d'un avis, ou « tout marquer
  comme lu » (repère de lecture daté).
- Le canal courriel devient un **paramètre du tenant** (actif par défaut, pour ne rien changer aux tenants existants) ; désactivé, aucun
  courriel n'est préparé, les avis restent émis.

## Règles vérifiables
| ID | Règle | Test |
|---|---|---|
| R-1 | Chaque événement notifié (4 types) émet un avis du tenant (type, moment), dans la transaction de l'événement, même sans destinataire courriel. | `AvisApplicationTest`, `AvisControllerTest` |
| R-2 | Un utilisateur ne voit que les avis des types dont il détient la permission, du plus récent au plus ancien, paginés ; sans aucune de ces permissions, la liste est vide. | `AvisApplicationTest`, `AvisControllerTest` |
| R-3 | Le compteur donne le nombre d'avis visibles non lus par l'utilisateur ; lire un avis ou tout marquer comme lu le fait baisser pour lui seul. | `AvisApplicationTest`, `AvisControllerTest` |
| R-4 | Lire un avis inconnu, d'un autre tenant ou d'un type non permis : 404 `notification.avis.introuvable`. | `AvisApplicationTest`, `AvisControllerTest` |
| R-5 | Le tenant (permission `notification.administrer`) active ou désactive le canal courriel ; désactivé, aucune notification courriel n'est préparée ; actif par défaut. | `AvisApplicationTest`, `AvisControllerTest`, `PageNotifications.test` |
| R-6 | Les avis ne se lisent que dans une session de tenant (console de l'éditeur : 403) ; isolation par RLS. | `AvisControllerTest`, `AvisContrat` (doublure et adaptateurs réels) |
| R-7 | Interface : cloche et compteur dans l'en-tête, page « Avis » (liste paginée, lien vers la vue, « Marquer comme lu », « Tout marquer comme lu »), case « Envoyer aussi par courriel » dans les paramètres des notifications ; WCAG 2.2 AA. | `PageAvis.test`, `PageNotifications.test`, `ecrans.spec.ts` |

## Interface
Maquette UI-82 (`svg/UI-82_avis_dans_l_application.svg`).

## Hors périmètre
- Notification en temps réel (poussée) : le compteur est relu toutes les 2 minutes et à chaque navigation.
- Purge des avis anciens (rétention) : à rattacher aux durées de rétention (ST-24) si demandé.

## Bilan des tests (4 décembre 2026)
- Serveur, ciblés : module `notification` (domaine 15, application 9, contrôleurs 9, contrats `AvisContrat` et
  `ParametresNotificationContrat` exécutés contre la doublure et les adaptateurs PostgreSQL), `ArchitectureTest`, `ResidenceTest`,
  `ConventionsTestsTest`, `PortabiliteSgbdTest`, `MessagesPariteTest`, `ContratApiDocumentationTest` (OpenAPI régénéré, 6 lignes SLO) : 122 tests verts.
- Client : `npm run verifier` complet, soit 1 105 tests verts. Après ajout des tests d'erreur, `CanalCourriel` et `PageAvis` sont à 100 % ; ESLint (frontières, complexité) et `tsc` à zéro.
- E2E : `ecrans.spec.ts`, écrans « Avis » et « Notifications courriel » à 1280 px (6 tests verts), puis le contrôle
  d'accessibilité et de débordement aux 4 largeurs avec la fiche patient, l'indicateur étant dans l'en-tête (12 tests verts).
- **Non exécutés** (fin de série) : `mvn verify` complet avec portes JaCoCo, suite E2E complète, PIT, Stryker, JMeter, intrusion.
- Risque relevé : les écouteurs de notification émettent l'avis **dans la transaction de l'événement source** (R-1). Une panne
  de l'écriture de l'avis annulerait donc l'événement : c'est voulu (aucun événement sans avis), mais c'est à surveiller.

## Statut
Livrée le 4 décembre 2026.
