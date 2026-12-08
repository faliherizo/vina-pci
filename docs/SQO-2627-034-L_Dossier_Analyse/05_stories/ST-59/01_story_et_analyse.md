# ST-59 — Pagination accessible : navigation nommée, focus conservé, retour en première page

| Épopée | Modules | Exigences |
|---|---|---|
| Interface, accessibilité | client : `commun/ui` et les 72 appels de pagination (68 fichiers) ; i18n ; E2E (`verifierConformite`) | WCAG 2.2 AA : 2.4.3 (ordre du focus), 2.4.6 et 1.3.1 (repères distincts) ; suite de ST-58 |

## Récit
En tant qu'utilisateur au clavier ou d'un lecteur d'écran, je veux que chaque navigation entre pages dise quelle liste elle pagine,
que mon focus ne se perde pas en atteignant la dernière page, et qu'un nouveau résultat s'ouvre à sa première page.

## Validation au regard du besoin
- Demande du 8 décembre 2026 : « corrige les 3 défauts de Pagination restants ». Ce sont les constats S1, S2 et S3 de la revue de ST-58 :
  1. toutes les navigations s'appelaient « Pagination ». Un écran qui en affiche deux (courbe et ventilation, rôles et utilisateurs,
     connecteurs et exceptions) présentait deux repères identiques ;
  2. « Page suivante » devient inactif sur la dernière page alors qu'il a le focus, et le focus retombait sur le document (2.4.3) ;
  3. la page courante d'une liste paginée côté client survivait à un nouveau résultat (rapport recalculé sur un autre axe).

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Chaque navigation porte le nom de sa liste (« Pagination : Statut porteur ») ; le libellé est **obligatoire** : sans lui, la compilation échoue ; deux repères d'un écran ne portent jamais le même nom. | `Pagination.test.tsx` ; `tsc` (propriété `libelle` requise) ; règle axe `landmark-unique` dans `verifierConformite` (tous les E2E) |
| CA-2 | Quand « Page suivante » (ou « Page précédente ») atteint la borne, le focus passe au bouton opposé, y compris sur une liste de deux pages et quand la page arrive du serveur ; sinon, ou si l'utilisateur a porté son focus ailleurs, il ne bouge pas. | `Pagination.test.tsx` (5 cas) |
| CA-3 | Une liste paginée côté client revient à la première page quand ses éléments changent ; une relecture aux mêmes éléments garde la page ; aucun appel ne lui passe une liste construite dans l'appel. | `useListePaginee.test.tsx` (3 cas) ; `paginationDesTableaux.test.ts` (liste stable) |
| CA-4 | Les écrans restent conformes aux quatre largeurs. | `ecrans.spec.ts`, `st16-taux-ventiles`, `ef020-recherche` |

## Conception
- `Pagination` reçoit `libelle` (légende du tableau ou titre de la section) et l'insère dans `commun.pagination.libelle`
  (« Pagination : {{liste}} », « Pagination: {{liste}} »). `PaginationSiLongue` et `NavigationListe` le transmettent.
- Focus : le clic retient le bouton cliqué ; après le rendu de la nouvelle page (`useLayoutEffect` sur la page et le nombre de pages),
  si ce bouton est devenu inactif et garde le focus (ou si le focus est retombé sur le document), le focus passe au bouton opposé.
  Un déplacement au moment du clic échouait avec deux pages (le bouton opposé y est encore inactif) et ne couvrait pas la page lue sur
  le serveur. Les boutons restent `disabled` aux bornes : les E2E et l'aide `allerJusqua` en dépendent.
- Retour en page 1 : `useListePaginee` compare les éléments élément par élément avec ceux du rendu précédent. S'ils diffèrent, il remet
  la page à 1 pendant le rendu (motif React « ajuster l'état quand une prop change »). Le partage structurel de TanStack Query garde
  les mêmes éléments lors d'une relecture inchangée. Les quatre listes dérivées qui recréaient leurs éléments à chaque rendu
  (`rangeesCroisees`, `rangeesComparaison`, `Object.entries`, `comparerCourbes` dans `SectionCourbe`) passent par `useMemo`.
- Pas d'ADR : composant commun corrigé, sans dépendance ni règle d'architecture nouvelle.
- Séquence, MCD et contrat d'API sans objet.

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API4 Consommation de ressources | Applicable, déjà assuré | Collections bornées côté serveur (pagination, `@ReferentielBorne` ≤ 200) ; la pagination client ne fait que découper l'affichage | ArchUnit (pagination) |
| Autres risques (A01 à A10, API1 à API10) | Non applicable | Affichage seul : ni route, ni donnée, ni autorisation, ni dépendance nouvelle | — |

## Hypothèses et limites
- Le garde statique refuse une liste construite dans l'appel de `useListePaginee` (qui bouclerait : « Too many re-renders »). Il ne voit
  pas une liste recréée par le **parent** et passée en propriété : elle ramènerait en page 1 à chaque rendu du parent, sans boucler.
  Les 28 appelants ont été vérifiés en revue ; le commentaire du hook rappelle la règle.
- Libellés précisés en revue : rapports d'événements, de mortalité et réadmissions nommés d'après leur titre plutôt que « Résultat » ;
  « Cas candidats » pour le rattachement ; clé sans point final pour le tableau croisé.

## Statut
**Livrée le 8 décembre 2026** sur `story/st-59-pagination-accessible`.

- Client (`npm run verifier`) : 1 295 tests, 0 échec ; 99,95 % des instructions, 100 % des lignes, 98,75 % des branches.
- E2E, premier passage (avant la revue) : `ecrans`, `st16-taux-ventiles`, `ef020-recherche` aux quatre largeurs : 577 réussis, 3 ignorés,
  0 échec.
- E2E après les corrections de revue, avec `landmark-unique` : `ecrans`, `st06`, `st16`, `ef020`, `mt05` à 1280 px : 149 réussis,
  1 ignoré, 0 échec ; `mt07-acces` : vert. `st15-mllp` : pile conteneurisée seulement (port MLLP), non probant ici.
- Revue `gardien-architecture` : non conforme au premier passage (focus à deux pages, quatrième liste dérivée, fiche, garde) ; tous les
  constats corrigés, suggestions S-1 à S-4 retenues.
- Suite E2E complète (où `landmark-unique` s'applique désormais à chaque contrôle) et Stryker non lancées (cadence des tirs lourds).
