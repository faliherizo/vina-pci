# MT-05 — Journal et versions de la configuration

| Épopée | Modules | Exigences |
|---|---|---|
| Multi-tenant (gouvernance de la configuration) | `audit` (journal), `commun` (annotation), modules dont la configuration est journalisée | EF-018, EF-019, ENF-025, MT-CA-3, MT-CA-5 |

## Récit
En tant qu'administrateur ou responsable de la sécurité d'un tenant, je veux que chaque modification de la configuration soit
journalisée de façon inaltérable, versionnée et exportable, afin de prouver qui a changé quoi et quand, et d'expliquer tout
résultat par la configuration alors en vigueur.

## Origine
- **EF-018** : conserver l'historique des actions pour la traçabilité ; les actions cliniques ont déjà leur trace (décisions des
  cas, accusés d'alerte, rattachements, journal de consultation) ; les **actions de configuration** n'en ont aucune.
- **EF-019** : configuration et évolution des règles ; [architecture multi-tenant §6](../../03_architecture/07_architecture_multitenant_parametrage.md#6-cycle-de-vie-dune-configuration) :
  « toute publication crée une version immuable (contenu, auteur, date, différence) ; l'historique n'est jamais réécrit ».
- **ENF-025** (CT-10.15.02 d) : droit de vérification de l'organisme ; preuves exportables (journaux, configuration).
- Planificateur, rang 15 ; le cycle brouillon → approbation → publication des **définitions** est livré par ST-03.

## Règles métier vérifiables
1. **Toute commande de configuration réussie est journalisée dans la même transaction** que la modification : un échec du
   journal annule la modification ; une commande refusée (validation, conflit, introuvable) n'écrit rien. La liste des
   commandes journalisées est fermée et vérifiée par un test (annexe A).
2. Une entrée porte : **rang** (séquence du tenant, sans trou), horodatage (horloge injectée), **acteur** (sujet du jeton),
   **domaine** (code stable de la commande, p. ex. `referentiel.catalogue.creer`), **objet** (identifiant de l'objet configuré,
   rendu par la commande ou désigné par elle), **version** de l'objet (1, 2, … par famille de domaine et objet), **contenu soumis**
   (JSON de la commande, sans tenant ni acteur, au plus 64 Kio), empreinte précédente et **empreinte**.
3. **Inaltérabilité.** Le rôle applicatif n'a que `INSERT` et `SELECT` sur le journal (inspection du catalogue PostgreSQL) ;
   l'empreinte est `SHA-256(empreinte précédente ‖ rang ‖ horodatage ‖ acteur ‖ domaine ‖ objet ‖ version ‖ contenu)` ; la
   **vérification de la chaîne** signale le premier rang altéré.
4. **Consultation** paginée côté serveur (20 par page, du plus récent au plus ancien), filtrée par famille de domaine, objet,
   acteur et période (au plus 366 jours) ; les **versions d'un objet** sont listées avec la **différence** de chacune par rapport
   à la précédente (champs ajoutés, retirés, modifiés).
5. **Export de preuve** (ENF-025) : CSV ou JSON des entrées d'une période (au plus 366 jours et 10 000 entrées), accompagné du
   résultat de la vérification de la chaîne ; l'export est lui-même journalisé (`audit.journal.exporter`).
6. **Aucun renseignement de santé** : seules les commandes de configuration sont annotées ; aucune commande des modules
   cliniques (patient, parcours, cas, expositions, portages, précautions, éclosions, alertes) ne l'est (test d'architecture).
7. Permissions (ADR 0007) : `audit.configuration.lire` (consulter, vérifier), `audit.configuration.exporter` (exporter).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un administrateur qui crée un catalogue puis y ajoute une valeur, **lorsque** je consulte le journal, **alors** deux entrées apparaissent dans l'ordre, avec acteur, horodatage, domaine, objet et version. |
| CA-2 | **Étant donné** une commande refusée (code déjà utilisé), **alors** aucune entrée n'est écrite ; **étant donné** un échec d'écriture du journal, **alors** la modification est annulée. |
| CA-3 | **Étant donné** un indicateur révisé deux fois, **lorsque** je consulte ses versions, **alors** les trois versions restent consultables et chacune montre sa différence avec la précédente (MT-CA-3, MT-CA-5). |
| CA-4 | **Étant donné** une entrée modifiée directement en base, **lorsque** je vérifie la chaîne, **alors** le rang altéré est signalé ; sans altération, la chaîne est déclarée intègre. |
| CA-5 | **Étant donné** un responsable de la sécurité, **lorsqu'il** exporte le journal d'une période, **alors** il reçoit le fichier (CSV ou JSON) avec la vérification de la chaîne, et l'export est journalisé. |
| CA-T | **Étant donné** un second tenant, **lorsque** les scénarios y sont rejoués, **alors** chaque tenant a sa propre chaîne et ne voit que ses entrées (MT-CA-1). |

## Portée tenant
Journal et tête de chaîne portent `locataire_id`, clé primaire `(locataire_id, …)`, RLS forcée ; tenant issu du jeton ; rangs et
empreintes par tenant.

## Dépendances
MT-02 (RLS), MT-07 (permissions, sujet du jeton) ; toutes les stories dont la configuration est journalisée (annexe A).

## Validation (12 novembre 2026)
| Point | Constat | Décision |
|---|---|---|
| Généralisation de l'approbation (séparation des tâches) | Livrée pour les définitions (ST-03) ; les autres paramètres cliniques (workflow, règles de signal) relèvent des **workflows de configuration** de MT-06. | Hors MT-05 ; le journal trace auteur et contenu de chaque changement, ce qui suffit à la preuve. |
| Retour arrière | Architecture §6 : « un retour arrière publie une nouvelle version ». | Toute version reste consultable avec son contenu ; republier un contenu antérieur est une nouvelle commande, journalisée. Aucune restauration automatique (chaque module garde ses contrôles). |
| Mécanisme | Une trentaine de gestionnaires dans onze modules. | [ADR 0013](../../../adr/0013-journal-de-configuration-par-interception.md) : annotation `@ModificationConfiguration` + aspect transactionnel du module `audit`. |
| Commandes de la console plateforme (tenants) | Portée plateforme, registre hors tenant. | Journalisées par MT-09 (audit plateforme). |
| Écran | Maquette UI-15 « Journal d'audit et sécurité » (À venir). | `/administration/journal` : journal de configuration, versions et différences, vérification, export (UI-43). |

## Grille OWASP
| Risque | Contrôle | Test |
|---|---|---|
| A01 Contrôle d'accès | Routes en refus par défaut ; permissions `audit.configuration.*` ; autre tenant → aucune entrée | `JournalConfigurationControllerTest` |
| A04 Conception | Journal en ajout seul, chaîne d'empreintes, transaction unique avec la modification | contrat + inspection du catalogue + `JournalConfigurationAspectTest` |
| A08 Intégrité | Vérification de la chaîne ; rôle sans `UPDATE` ni `DELETE` | `JournalConfigurationAdaptateurTest` |
| A09 Journalisation | Aucun renseignement de santé ni secret dans le contenu (commandes de configuration seulement, test d'architecture) | `JournalConfigurationArchitectureTest` |
| Export (injection de formule) | Cellules CSV neutralisées comme ST-08 | `ExportJournalTest` |

## Plan de tests
| Critère | Unitaire | Intégration (PostgreSQL réel) | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-2 | `JournalDomaineTest`, `JournalConfigurationAspectTest` | `JournalConfigurationControllerTest` (catalogue, valeur, refus, annulation) | `mt05-journal.spec.ts` (`donnees/mt05-journal.json`) | `plans/mt05.jmx` : écritures de configuration journalisées (`donnees/mt05-catalogues.csv`) |
| CA-3 | `DifferenceTest` | `JournalConfigurationControllerTest` (indicateur révisé) | `mt05-journal.spec.ts` | versions |
| CA-4 | `ChaineEmpreintesTest` | `JournalConfigurationAdaptateurTest` (altération par le propriétaire) | — | vérification |
| CA-5 | `ExportJournalTest` | `JournalConfigurationControllerTest` | `mt05-journal.spec.ts` (fichier relu) | export |
| CA-T | contrat `JournalConfigurationRepositoryContrat` (doublure **et** PostgreSQL) | `JournalConfigurationControllerTest` | — | — |

## Annexe A — commandes de configuration journalisées
| Module | Commandes (domaine) |
|---|---|
| `referentiel` | types d'identifiant : créer, activer, désactiver ; catalogues : créer, modifier (MT-04 bis) ; valeurs : créer, modifier, retirer, suspendre, réactiver (MT-04 bis) ; correspondances : créer, remplacer |
| `organisation` | installation : créer, fermer ; unité : créer ; catalogue des types d'installation : désigner |
| `identite` | rôle : créer ; utilisateur : inscrire, changer d'état ; attribution : attribuer, retirer |
| `integration` | connecteur : créer, changer d'état |
| `laboratoire` | paramètres : désigner |
| `surveillance` | paramètres : désigner ; workflow : catalogues, règles ; définition : créer, rédiger une version, publier |
| `alerte`, `precaution`, `eclosion`, `exposition` | paramètres : désigner ; règles de signal ; dénombrements |
| `analytique` | indicateur : créer, réviser |

## Livraison (12 novembre 2026)

| Contrôle | Résultat |
|---|---|
| Backend `./mvnw verify` | **BUILD SUCCESS** (1 797 tests) ; aucune ligne non couverte dans `audit` ; ArchUnit (liste fermée des commandes journalisées, aucun module clinique) |
| Client `npm run verifier` | 498 tests ; 100 % des lignes, 99,5 % des branches ; portes par fichier vertes |
| E2E `mt05-journal` (4 largeurs) | 12 / 12 ; `ecrans` (avec `/administration/journal`) passé |
| OpenAPI | régénéré ; quatre opérations engagées dans [sli-slo-sla](../../../performance/sli-slo-sla.md) |
| Non exécutés (cadence) | suite E2E complète, PIT / Stryker, tir `plans/mt05.jmx` |

Décisions de réalisation :
- annotation renommée `@ModificationConfiguration` (un nom commençant par « Configuration » est réservé à `infrastructure.config`) ;
- horodatage ramené à la microseconde dans le domaine : défaut détecté par l'E2E (horloge réelle en nanosecondes, `TIMESTAMPTZ` en
  microsecondes, empreinte recalculée différente) ;
- les commandes d'un même agrégat de paramètres partagent une famille (`surveillance.parametres.*`, `exposition.parametres.*`), pour
  que leurs versions se suivent ;
- course corrigée au passage dans six modules : la première désignation des paramètres d'un tenant, concurrente, insérait deux fois
  la même ligne (`INSERT … ON CONFLICT DO NOTHING` avant `merge`).
