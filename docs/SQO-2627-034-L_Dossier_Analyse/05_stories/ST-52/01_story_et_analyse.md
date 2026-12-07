# ST-52 — Portée de la reprise du système maison choisie par le pilote (profondeur et agents)

| Épopée | Modules | Exigences |
|---|---|---|
| Interopérabilité, migration | `integration` (reprise, ST-47 à ST-50) | Réponse D-99 (addenda 04) ; Q-105, Q-119 ; B.7.11, B.7.18 ; [ADR 0005](../../../adr/0005-configuration-dynamique-par-catalogues.md), [ADR 0050](../../../adr/0050-reprise-du-systeme-maison-par-gabarit.md) |

## Récit
En tant que pilote du système de prévention des infections, je veux choisir, à chaque reprise du système maison, **depuis quelle date**
reprendre les données et, pour les portages, **quels agents** reprendre, afin de charger l'historique convenu avec Santé Québec
Outaouais (depuis 2011, ou les seuls porteurs de BMR) sans modification du code.

## Validation au regard du besoin
- **D-99 (addenda 04)** : l'historique du système maison remonte à **environ 2011** ; après l'évaluation de faisabilité, la portée
  « pourrait notamment être limitée aux usagers ayant un statut de porteur de BMR ». La portée n'est donc **pas connue au dépôt** et
  peut changer entre deux essais de chargement.
- Livré par ST-47 à ST-50 : une profondeur **figée à 2 ans** dans le code (`LectureReprise.PROFONDEUR`), hypothèse de Q-105. Elle
  contredit D-99 et l'ADR 0005 (aucune règle fonctionnelle figée).
- **Choix** : la portée est une **donnée de la reprise**, saisie par le pilote avec le fichier, et non un paramètre global du tenant.
  Motifs : (1) la reprise est une opération ponctuelle et relançable (B.7.18), conduite par essais successifs pendant la faisabilité ;
  (2) la portée est consignée **dans le rapport** de chaque reprise, ce qui rend chaque essai traçable ; (3) aucun écran de
  paramétrage supplémentaire. Sans saisie, la profondeur reste de **2 ans** (comportement de ST-47 à ST-50 inchangé pour un appel
  existant) ; l'écran propose cette date, modifiable.
- **Filtre d'agents** (Q-119, hypothèse : la liste des micro-organismes « BMR » est fixée par l'équipe PCI) : liste facultative de
  codes d'agent **tels qu'ils figurent dans le fichier** (avant correspondance MT-04), comparés sans égard à la casse ni aux blancs.
  Il ne vaut que pour les **portages** (seule nature dont le gabarit porte l'agent) ; il est ignoré pour les autres natures, comme le
  type d'identifiant l'est pour les éclosions.
- Une ligne écartée par la date **ou** par le filtre est comptée « hors portée » (ancien compteur « hors profondeur », renommé à
  l'écran) : elle n'est ni reprise ni rejetée.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Sans date saisie, la profondeur est de 2 ans avant le jour de l'horloge : comportement de ST-47 à ST-50 inchangé. | `PorteeRepriseTest#doitRetenirDeuxAnsSansDateSaisie`, tests existants des quatre natures |
| CA-2 | Avec une date « depuis » saisie (ex. 2011-01-01), un portage ou une précaution levés après cette date, un cas débuté après, une éclosion clôturée après sont repris ; avant, ils sont hors portée. | `PorteeRepriseTest`, `PorteeRepriseTest#doitJugerUneDateAuRegardDeLaDateSaisie`, `ReprisePortagesDomaineTest#doitReprendreDepuisLaDateSaisie`, tests existants des précautions, cas et éclosions (portée par défaut) |
| CA-3 | Une date « depuis » postérieure au jour est refusée (400, champ `depuis`, code `integration.reprise.depuis-future`). | `PorteeRepriseTest#doitRefuserUneDateFuture`, `RepriseControllerTest#doitRefuserUneProfondeurFuture` |
| CA-4 | Avec une liste d'agents, un portage dont l'agent n'y figure pas est hors portée ; la comparaison ignore la casse et les blancs ; liste vide = tous les agents. | `PorteeRepriseTest#doitRetenirLesSeulsAgentsListes`, `ReprisePortagesDomaineTest#doitEcarterUnAgentNonRetenu`, `RepriseControllerTest#doitRendreLaPorteeAuRapport` |
| CA-5 | Plus de 50 agents, un code vide ou de plus de 100 caractères : refus (400, champ `agents`, code `integration.reprise.agents-invalides`). | `PorteeRepriseTest#doitRefuserUneListeDAgentsInvalide` |
| CA-6 | La date et les agents retenus figurent au **rapport** de la reprise (liste et détail), pour tracer chaque essai. | `RepriseContrat#doitConserverLaPortee`, `RepriseControllerTest#doitRendreLaPorteeAuRapport` |
| CA-7 | Écran UI-91 : champ date « Reprendre depuis » prérempli à aujourd'hui moins 2 ans ; pour les portages, champ « Agents à reprendre » (codes séparés par des virgules, facultatif) ; rapport : « Repris depuis », « Agents repris » et compteur « Hors portée » (l'historique garde ses huit colonnes). WCAG 2.2 AA, 4 largeurs. | `porteeReprise.test.ts`, `PageReprise.test.tsx`, `e2e/tests/st47-reprise.spec.ts` |

## Conception
- `integration.domaine.valeur.PorteeReprise` (record) : `depuis` (`LocalDate`), `agents` (ensemble normalisé) ; fabrique
  `de(Optional<LocalDate>, List<String>, LocalDate aujourdhui)` qui valide ; `estAvant(LocalDate)` et `retient(String agent)`.
  `LectureReprise.PROFONDEUR` devient `PROFONDEUR_PAR_DEFAUT`.
- Les quatre lectures reçoivent la `PorteeReprise` au lieu du jour ; `CadreRepriseGestionnaire#portee(SaisieRepriseVue)` la construit.
- `SaisieRepriseVue` et `RepriseDemande` reçoivent `depuis` et `agents` (facultatifs) ; `Reprise` conserve la portée (colonnes
  `depuis`, `agents` ajoutées à `integration.reprise` par un nouveau changeset, valeurs par défaut pour l'existant).

## Hors de cette story
- Création du patient absent par la reprise : ST-53. Notes et prélèvement d'origine : ST-54.
