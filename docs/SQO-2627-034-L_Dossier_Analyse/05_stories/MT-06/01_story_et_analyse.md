# MT-06 — Vues par rôle, menus et tableaux de bord ; formulaires d'événement configurables

| Épopée | Modules | Exigences |
|---|---|---|
| Multi-tenant (configuration dynamique) | `configuration` (nouveau), client | EF-015, EF-022, EFT (architecture multi-tenant §5 « Interface ») |

## Découpage (12 novembre 2026)
Le backlog regroupe sous MT-06 quatre sujets d'ampleur inégale. Ils sont livrés en deux temps :
- **MT-06 a — menus et tableaux de bord adaptés au rôle** (cette fiche, rang 16) ;
- **MT-06 b — formulaires d'événement configurables** (UI-18, UI-28 : champs typés liés aux catalogues, versions publiées par une autre
  personne, saisie dans la fiche patient), rang 16 bis.
Les **workflows** existent déjà pour les cas (ST-02 : états, transitions, motifs du tenant) ; leur généralisation à d'autres objets
attend un besoin exprimé (aucun autre objet à états dans le Devis).

## Récit (MT-06 a)
En tant qu'utilisateur d'un tenant, je veux que les menus et le tableau de bord ne me présentent que ce que mon rôle me permet, dans
l'ordre choisi par mon organisation, afin d'aller directement à mon travail (conseillère, gestionnaire, pilote, microbiologiste).

## Règles métier vérifiables
1. **Session** : `GET /api/v1/configuration/session` rend le sujet, ses permissions effectives (MT-07, résolues côté serveur) et les
   indicateurs de son tableau de bord ; route ouverte à tout utilisateur **authentifié du tenant** (elle ne rend que ce qui le concerne).
2. **Menus** : un lien de navigation n'est affiché que si l'utilisateur détient la permission de lecture de la vue (correspondance
   vue → permission tenue par le client ; le serveur reste l'autorité, refus par défaut).
3. **Tableau de bord** : les indicateurs sont des **stratégies du code** (cas suivis, alertes à traiter, alertes émises, éclosions
   ouvertes, signaux, messages en exception, connecteurs actifs), chacun exigeant une permission ; le tenant choisit lesquels figurent
   et dans quel ordre (au plus 12, sans doublon) ; sans configuration, tous les indicateurs du code, dans leur ordre par défaut.
4. Un utilisateur ne voit que les indicateurs choisis **et** permis par ses rôles : la vue s'adapte au rôle sans configuration par rôle.
5. Modifier le tableau de bord exige `configuration.administrer` ; la modification est journalisée (MT-05).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** une microbiologiste sans permission sur les éclosions, **lorsqu'**elle ouvre l'application, **alors** ni le lien « Registre des éclosions » ni l'indicateur « Éclosions ouvertes » ne s'affichent. |
| CA-2 | **Étant donné** un administrateur qui retient trois indicateurs dans un ordre donné, **lorsqu'**un utilisateur ouvre le tableau de bord, **alors** il voit ces indicateurs permis, dans cet ordre. |
| CA-3 | **Étant donné** un indicateur inconnu ou en double, **lorsqu'**il est soumis, **alors** il est refusé par champ. |
| CA-T | Deux tenants composent des tableaux de bord différents sans se voir. |

## Grille OWASP
| Risque | Contrôle | Test |
|---|---|---|
| A01 | Masquer un lien n'est pas un contrôle : chaque route reste en refus par défaut côté serveur | `SessionControllerTest` (403 conservés) |
| A04 | Indicateurs = liste fermée du code ; aucune expression ni code fourni par le tenant | `ConfigurationDomaineTest` |

## Plan de tests
| Critère | Unitaire | Intégration (PostgreSQL réel) | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-2 | `ConfigurationDomaineTest`, `CommandesConfigurationTest`, `routes.test.tsx`, `PageParametresTableauDeBord.test.tsx` | `ConfigurationControllerTest` | `mt06-tableau-de-bord.spec.ts` (`donnees/mt06-tableau-de-bord.json`) | `plans/mt06.jmx` (session à chaque ouverture) |
| CA-3 | `ConfigurationDomaineTest` | `ConfigurationControllerTest` | — | — |
| CA-T | contrat `TableauDeBordRepositoryContrat` (doublure **et** PostgreSQL) | `ConfigurationControllerTest` | — | — |

Écran : `/administration/tableau-de-bord` (UI-44) ; menus et tableau de bord du gabarit filtrés par la session.

## Livraison MT-06 a (12 novembre 2026)

| Contrôle | Résultat |
|---|---|
| Backend `./mvnw verify` | **BUILD SUCCESS**, 1 817 tests ; OpenAPI régénéré, trois opérations engagées dans les SLO |
| Client `npm run verifier` | 506 tests ; 100 % des lignes, 99,51 % des branches |
| E2E `mt06-tableau-de-bord`, `ecrans`, `st13` (4 largeurs) | 124 / 124 |
| Non exécutés (cadence) | suite E2E complète, PIT / Stryker, tir `plans/mt06.jmx` |

Décisions de réalisation : la vue s'adapte au rôle **par les permissions** (aucune configuration par rôle à tenir) ; tant que la
session n'est pas lue, seul le tableau de bord est proposé ; délai d'attente des tests client porté à 5 s (le gabarit attend la
session) ; fournisseurs de contexte composés par une liste d'enveloppes typées.

---

# MT-06 b — Formulaires d'événement configurables

| Épopée | Modules | Exigences |
|---|---|---|
| Configuration dynamique | `configuration` (formulaires), `evenement` (nouveau : événements de la fiche), `patient`, `organisation`, `referentiel` (ports publiés) | EF-014, EF-015, EF-018, EF-019 ; UI-18, UI-28 |

## Récit
En tant qu'administrateur PCI, je veux définir des formulaires d'événement (champs typés, obligatoires, liés aux catalogues du tenant),
les publier après approbation d'une autre personne, afin que les conseillères saisissent dans la fiche patient des événements
structurés sans développement.

## Règles métier vérifiables
1. Un formulaire a un code unique du tenant (`[a-z0-9-]{1,40}`), un libellé français requis et 1 à 30 champs ; un champ a un code
   unique dans le formulaire, un libellé, un **type du code** (TEXTE, NOMBRE, DATE, BOOLEEN, LISTE), un caractère obligatoire et ses
   contraintes : longueur maximale (TEXTE, 1 à 2 000), bornes (NOMBRE), catalogue du tenant (LISTE, valeurs en vigueur).
2. **Versions** : la création donne la version 1 en brouillon ; rédiger remplace le brouillon courant, ou ouvre la version suivante si
   la dernière est publiée ; une version publiée est immuable.
3. **Publication** (séparation des tâches, architecture §6) : exige `configuration.formulaire.publier` et une personne **autre** que
   l'auteur du brouillon ; seule la dernière version publiée sert à la saisie.
4. **Saisie d'un événement** dans la fiche : formulaire publié, installation de la portée de saisie, moment non futur, valeurs contrôlées
   **côté serveur** selon la version publiée (obligatoire, type, bornes, valeur en vigueur, aucun champ inconnu) ; toutes les erreurs par
   champ (`valeurs.<code>`). L'événement retient le formulaire **et sa version** (MT-CA-5) et qui l'a saisi, quand (EF-018).
5. Les événements d'un patient se lisent paginés, du plus récent au plus ancien, chacun affiché selon la version de son formulaire.
6. Création, rédaction et publication sont journalisées (MT-05) ; la saisie, clinique, ne l'est pas au journal de configuration.
7. Permissions : `configuration.administrer` (définir), `configuration.formulaire.publier` (publier), `evenement.lire`, `evenement.saisir`.

Hors portée (consigné) : champs conditionnels, dépendances et règles d'affichage entre champs (UI-28) ; champs répétables ; ils
demandent un langage de règles que le Devis ne précise pas.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un formulaire « Infection de site opératoire » publié par une autre personne, **lorsqu'**une conseillère saisit un événement complet, **alors** il apparaît dans la fiche avec ses valeurs libellées et la version du formulaire. |
| CA-2 | **Étant donné** une valeur obligatoire absente, un nombre hors bornes et une valeur de liste échue, **alors** l'événement est refusé avec une erreur par champ. |
| CA-3 | **Étant donné** l'auteur d'un brouillon, **lorsqu'**il tente de le publier, **alors** la publication est refusée. |
| CA-4 | **Étant donné** une version 2 publiée, **alors** les événements saisis en version 1 restent affichés selon la version 1. |
| CA-T | Un autre tenant ne voit ni les formulaires ni les événements (404 sur le patient). |

## Grille OWASP
| Risque | Contrôle | Test |
|---|---|---|
| A01 | Portée de saisie par installation ; patient d'un autre tenant → 404 ; routes en refus par défaut | `EvenementControllerTest` |
| A03 | Valeurs contrôlées par type côté serveur ; aucune expression évaluée ; libellés échappés par React | `ControleValeursTest` |
| A04 | Séparation des tâches à la publication | `FormulaireDomaineTest` |

## Plan de tests
| Critère | Unitaire | Intégration (PostgreSQL réel) | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-4 | `FormulaireDomaineTest`, `CommandesFormulaireTest`, `CommandesEvenementTest` | `EvenementControllerTest` | `mt06b-formulaires.spec.ts` (`donnees/mt06b-formulaires.json`) | `plans/mt06b.jmx` (`donnees/mt06b-evenements.csv`) |
| CA-2 | `CommandesEvenementTest` | `EvenementControllerTest` | `mt06b-formulaires.spec.ts` | — |
| CA-3 | `FormulaireDomaineTest` | `FormulaireControllerTest` | — | — |
| CA-T | contrats `FormulaireRepositoryContrat`, `EvenementRepositoryContrat` (doublure **et** PostgreSQL) | contrôleurs | — | — |

Écrans : `/administration/formulaires` (définition, versions, publication) ; section « Événements » de la fiche patient (UI-45).

## Livraison MT-06 b (12 novembre 2026)

| Contrôle | Résultat |
|---|---|
| Backend `./mvnw verify` | **BUILD SUCCESS**, 1 908 tests ; OpenAPI régénéré, sept opérations engagées dans les SLO ; liste fermée des commandes journalisées mise à jour |
| Client `npm run verifier` | 527 tests ; 100 % des lignes, 99,43 % des branches |
| E2E `mt06b-formulaires`, `ecrans`, `mt06-tableau-de-bord`, `st03bis` (4 largeurs) | 108 / 108 |
| Non exécutés (cadence) | suite E2E complète, PIT / Stryker, tir `plans/mt06b.jmx` |

Décisions de réalisation : nouveau module `evenement` (données cliniques) distinct de `configuration` (définitions) ; versions du
formulaire en JSON dans une colonne (aucune version publiée n'est réécrite) ; port publié `RepertoireFormulaires` ; l'approbateur
fictif de ST-03 publie aussi les formulaires dans les données de démonstration.
