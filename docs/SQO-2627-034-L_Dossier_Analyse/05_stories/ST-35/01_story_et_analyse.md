# ST-35 — Comparaison de courbes : année précédente et plusieurs installations

## Récit
En tant que **conseillère en prévention et contrôle des infections**, je veux superposer la courbe épidémique d'un programme à
celle de la **même période de l'année précédente**, ou comparer la courbe de **plusieurs installations de ma portée** sur la même
période, afin de juger si la situation actuelle est inhabituelle sans exporter les données dans un tableur.

## Validation au regard du besoin
- **Réponse C-67 (Q-75, addenda 03)** : la comparaison doit se faire « d'une année à l'autre pour une même installation » et
  « d'une période à l'autre entre installations ». La comparaison livrée (A.7.4, `TableauComparaison`) ne compare que **deux
  programmes**, sur la même installation et la même période.
- Exigences A.7.3, A.7.4 (courbes de tendance comparées), A.1.7.2 ; EF-008 (courbe épidémique).
- La comparaison entre programmes est conservée : elle devient l'un des modes de comparaison du même formulaire.

## Conception
- **Nouvelle requête** `GET /api/v1/analytique/courbe/comparaison` (CQRS : lecture d'une vue, aucun agrégat) :
  `programmeId`, `mode` (`ANNEE_PRECEDENTE` ou `INSTALLATIONS`), `installationId` (répétable), `debut`, `fin`, `granularite`.
  La réponse porte une **série par courbe** (installation, bornes de la période, points), toutes de même nombre de points : la
  comparaison s'aligne **par rang** (le pas k de chaque série est comparé au pas k des autres).
- **Domaine** (`analytique.domaine.valeur`) : `ModeComparaison` planifie les séries à tracer (`SerieComparee` : installation
  facultative, période) ; chaque mode porte sa propre règle (extension par ajout d'une constante, sans `switch` à modifier).
  `Periode.anneePrecedente()` décale le début d'un an et garde **le même nombre de jours** : les deux courbes ont alors
  exactement le même nombre de pas, par jour comme par semaine (la semaine k commence k × 7 jours après le début, ST-08 règle 6).
  Un début au 29 février devient le 28 février ; une période qui enjambe un 29 février se termine un jour plus tôt ou plus tard
  l'année précédente, plutôt que de compter un pas de plus ou de moins.
- **Calendrier financier** : la courbe épidémique se trace par jour ou par semaine (ST-08 règle 6) et n'utilise pas le
  calendrier financier du tenant ; le décalage est donc calendaire (12 mois). La comparaison d'une période financière à celle de
  l'exercice précédent relève de la ventilation par période (ST-27) et reste hors périmètre.
- **Portée** (MT-07, `PorteeUtilisateur` résolue côté serveur) : chaque installation demandée doit appartenir à la portée de
  `analytique.lire`, sinon **404** `analytique.installation.introuvable` (comme la courbe simple) **avant toute lecture** ;
  l'année précédente sans installation porte sur toute la portée ; une portée vide rend des séries nulles sans lecture.
- Le gestionnaire `ComparerCourbesGestionnaire` lit les cas par jour par le port publié `surveillance.application.port.StatistiquesCas`
  (aucune dépendance nouvelle entre modules) et construit chaque série par le service de domaine existant `CourbeCas`.
  SQL inchangé (portable, ADR 0039).
- **Client** : le formulaire de la courbe propose « Comparer avec » : aucune comparaison, un autre programme (existant, deux
  lectures de `/courbe`), la même période l'année précédente, d'autres installations (cases à cocher des installations de la
  portée). Les modes serveur rendent un **graphique superposé** (une ligne par série, chacune avec son propre tracé — continu,
  tirets, pointillés… — et sa légende textuelle, jamais la seule couleur), **doublé d'un tableau** natif aligné par rang
  (WCAG 1.1.1, 1.4.1), clé de cache préfixée du tenant.

## Règles vérifiables
| ID | Règle | Test |
|---|---|---|
| R-1 | Mode `ANNEE_PRECEDENTE` : deux séries, la période demandée puis la même période un an plus tôt (début − 1 an, même nombre de jours) ; les points s'alignent par rang, par jour comme par semaine. | `AnalytiqueDomaineComparaisonTest`, `ComparaisonCourbesTest` |
| R-2 | Un début au 29 février devient le 28 février ; une période enjambant un 29 février garde son nombre de jours l'année précédente. | `AnalytiqueDomaineComparaisonTest` |
| R-3 | Mode `ANNEE_PRECEDENTE` : au plus une installation (aucune : toute la portée), sinon 400 `analytique.comparaison.installation-unique` sur `installationId`. | `AnalytiqueDomaineComparaisonTest`, `ComparaisonCourbesControllerTest` |
| R-4 | Mode `INSTALLATIONS` : une série par installation distincte demandée, dans l'ordre de la demande, sur la même période ; de 2 à 6 installations, sinon 400 `analytique.comparaison.installations-nombre`. Le plafond est une borne de lisibilité (courbes distinguables, tableau lisible sur téléphone), non une référence métier ; il est soumis au client (Q-107). | `AnalytiqueDomaineComparaisonTest`, `ComparaisonCourbesTest` |
| R-5 | Chaque installation demandée appartient à la portée de `analytique.lire`, sinon 404 `analytique.installation.introuvable` avant toute lecture ; portée vide : séries nulles, aucune lecture. | `ComparaisonCourbesTest`, `ComparaisonCourbesControllerTest` |
| R-6 | Mode absent ou inconnu : 400 `analytique.comparaison.mode-inconnu` ; programme, période et pas validés comme la courbe simple. | `ComparaisonCourbesTest` |
| R-7 | Route déclarée dans `ReglesAccesAnalytique` (`analytique.lire`) ; sans la permission : 403 ; autre tenant : aucun cas d'un autre tenant. | `ComparaisonCourbesControllerTest`, `matrice-acces.json` |
| R-8 | Interface : choix « Comparer avec », graphique superposé à tracés distincts et légende textuelle, tableau aligné par rang (une colonne par série), erreurs reliées au champ ; WCAG 2.2 AA, 390 px sans débordement, cibles de 44 px. | `SectionCourbe.test.tsx`, `rangeesComparaison.test.ts`, `st35-comparaison-courbes.spec.ts`, `ecrans.spec.ts` |

## Interface
Maquette UI-87 (`svg/UI-87_comparaison_de_courbes.svg`), déclinaison de UI-42 (écran « Rapports et analyses »).

## Hors périmètre
- Superposition de plus de deux années, ou de l'année précédente **et** de plusieurs installations dans la même vue.
- Alignement sur les périodes du calendrier financier (voir Conception) et export de la comparaison (les exports existants portent
  sur les résultats et la liste des cas).

## Statut
Livrée (4 décembre 2026), sous réserve de la revue du `gardien-architecture`.

## Bilan
- Serveur : `AnalytiqueDomaineComparaisonTest` (15), `ComparaisonCourbesTest` (10), `ComparaisonCourbesControllerTest` (7, PostgreSQL
  réel) ; non-régression `AnalytiqueDomaineTest` (56) et `ExportsAnalytiqueTest` (21) ; ArchUnit, résidence, conventions AAA, parité
  des messages, contrat d'API (régénéré) et portabilité verts — 153 tests, 0 échec.
- Client : module analytique et i18n, 79 tests verts ; fichiers nouveaux ou modifiés à 100 % de lignes et de branches (sauf
  `mappeurAnalytique.ts`, 94,44 % de branches, et la doublure `AnalytiqueMemoire.ts`, 92,75 %) ; ESLint et `tsc` sans erreur.
- E2E : `st35-comparaison-courbes.spec.ts` (3 tests) à 1280 et 390 px, `a74-comparaison-courbes.spec.ts` (2, adaptée au choix
  « Comparer avec ») à 1280 px, `ecrans.spec.ts` « Rapports et analyses » aux 4 largeurs (12) : verts.
- Non exécutés (consigne de la machine partagée) : `mvn verify` complet (portes JaCoCo par classe), suite E2E complète, PIT, Stryker,
  JMeter.
