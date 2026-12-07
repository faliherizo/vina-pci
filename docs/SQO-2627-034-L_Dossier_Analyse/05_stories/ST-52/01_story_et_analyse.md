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

## Séquences
**Nominal — reprise avec une portée saisie.**
1. Le pilote ouvre la modale de reprise (UI-91) : « Reprendre depuis » est proposé à aujourd'hui moins deux ans ; pour les portages,
   il peut saisir les agents retenus (codes du fichier, séparés par des virgules).
2. `POST /reprises/{nature}` `{…, depuis?, agents?}` → `CadreRepriseGestionnaire#portee` construit `PorteeReprise.de(depuis, agents,
   aujourd'hui)` (horloge injectée) ; une saisie invalide lève `ValidationEchouee` (400) avant toute lecture.
3. La lecture de la nature applique la portée **à chaque ligne, avant le rapprochement du patient** : ligne levée ou clôturée avant
   `depuis`, ou agent non retenu → `HorsProfondeur` (comptée « Hors portée », jamais traitée, même si son patient est inconnu).
4. Le rapport conserve `depuis` et `agents` (liste et détail).

**Erreurs.**
| Cas | Où | Réponse |
|---|---|---|
| `depuis` postérieure au jour | `PorteeReprise.de` | 400, champ `depuis`, `integration.reprise.depuis-future` |
| Plus de 50 agents, code vide ou de plus de 100 caractères | `PorteeReprise.de` | 400, champ `agents`, `integration.reprise.agents-invalides` |
| Sans `integration.migrer` | `ReglesAccesIntegration` | 403 |

## MCD local
- `integration.reprise` : colonnes facultatives `depuis DATE` et `agents VARCHAR(5100)` (codes séparés par un saut de ligne, vide =
  tous), changeset `pci:integration:reprise-005`, rollback fourni. Une reprise antérieure n'a pas de portée consignée (deux ans
  implicites). Aucune nouvelle table ; RLS inchangée.

## Contrat d'API
| Opération | Permission | Changement |
|---|---|---|
| `POST /api/v1/integration/reprises/{portages,precautions,cas,eclosions}` | `integration.migrer` | `RepriseDemande` reçoit `depuis?` (date) et `agents?` (liste, portages seulement) ; 400 sur portée invalide |
| `GET /api/v1/integration/reprises` | `integration.migrer` | `RepriseReponse` rend `depuis` et `agents` |

Détail : [`docs/api/openapi.json`](../../../api/openapi.json).

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 Autorisation au niveau objet | Inchangé | La portée ne désigne aucun objet ; rapports lus dans le tenant (RLS) | `RepriseContrat` |
| API3 Propriétés | Applicable | `depuis` et `agents` sont des codes du système source, sans renseignement personnel ; DTO explicites | `RepriseControllerTest#doitRendreLaPorteeAuRapport` |
| API4 Ressources | Applicable | Liste d'agents bornée (50 codes de 100 caractères) ; bornes de fichier de ST-47 inchangées | `PorteeRepriseTest#doitRefuserUneListeDAgentsInvalide` |
| API5 Autorisation par fonction | Inchangé | Mêmes routes sous `integration.migrer` | `RepriseControllerTest` |
| Injection (A03) | Applicable | Date typée, codes comparés en mémoire, aucun SQL composé | `PorteeRepriseTest` |
| API7, API10 | Non applicable | Aucun appel sortant | — |

## Plan de tests
- **Domaine (100 %)** : `PorteeRepriseTest` ; lectures des quatre natures (`ReprisePortagesDomaineTest`, `ReprisePrecautionsDomaineTest`,
  `RepriseCasDomaineTest`, `RepriseEclosionsDomaineTest`).
- **Contrat** : `RepriseContrat#doitConserverLaPortee` (doublure et PostgreSQL).
- **Intégration** : `RepriseControllerTest` (portée au rapport, date future refusée).
- **Client** : `porteeReprise.test.ts`, `PageReprise.test.tsx` (axe-core dans chaque état).
- **E2E** : `st47-reprise.spec.ts` (« Reprendre depuis » 2011, agent non retenu), quatre largeurs.

## Statut
Livrée le 7 décembre 2026 (branche `story/st-52-portee-reprise`, commit eab9608), vérifiée avec ST-53 et ST-54 :
- **Suite serveur complète** (`./mvnw verify`, branche ST-54 qui contient ST-52 et ST-53, 7 décembre 2026) : 4 783 tests verts,
  ArchUnit, Checkstyle et `ContratApiDocumentationTest` verts ; portes JaCoCo vertes après l'ajout des tests des types « origine »
  (commit 22fd19a, revérifiées par `jacoco:check`).
- **Client** (`npm run verifier`) : 1 250 tests verts, 100 % des lignes ; porte de branches par fichier verte (commit 969957d).
- **E2E ciblés aux quatre largeurs** : `st47` à `st50` et `ecrans.spec.ts`, 588 tests verts. Seul `st47` « agent non retenu »
  échouait, sur une attente fausse (2 lignes hors portée au lieu de 3 : la ligne au dossier inconnu porte aussi l'agent écarté) ;
  l'attente est corrigée.
- **Revue `gardien-architecture` du 7 décembre 2026** : non conforme (fiches incomplètes, ADR 0050, contrat de port, MCD,
  glossaire, E2E, SLO), corrigée le jour même.
- **Non exécutés** (cadence des tests lourds) : suite E2E complète, PIT, Stryker, tir JMeter des reprises.
