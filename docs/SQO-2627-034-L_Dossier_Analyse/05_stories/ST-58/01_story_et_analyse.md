# ST-58 — Pagination des tableaux pouvant dépasser dix lignes

| Épopée | Modules | Exigences |
|---|---|---|
| Interface, accessibilité | client : `commun/ui` et 9 modules (analytique, audit, configuration, eclosion, evenement, exposition, integration, locataire, patient) ; E2E ; documentation | Normes « toute collection est paginée » ; CLAUDE.md « listes paginées côté serveur et client » ; WCAG 2.2 AA |

## Récit
En tant que membre de l'équipe PCI, je veux qu'un tableau de plus de dix lignes soit présenté par pages, afin de garder l'écran lisible,
notamment sur téléphone (ST-57), et de retrouver la même navigation partout.

## Validation au regard du besoin
- Demande du 7 décembre 2026 : « ajouter de la pagination pour les tableaux qui peuvent contenir plus de 10 lignes ».
- Inventaire des **61** fichiers `.tsx` qui rendent un `<table>` :
  - 28 tableaux reçoivent une page du serveur, et leur parent affiche la `Pagination` ;
  - 4 sont paginés par le serveur dans le même fichier (`PageArchives`, `RegistrePurges`, `SectionDispositions`, `RapportReprise`) ;
  - 8 se paginaient déjà côté client (`useListePaginee`, `NavigationListe`) ;
  - **21** affichaient une liste complète sans pagination et sont paginés par ST-58 :
    - analytique : ventilations, comparaisons, courbes, calendrier financier ;
    - écarts d'une version du journal de configuration (`ModaleVersions`) ;
    - formulaires et aides du tenant ;
    - courbe épidémique ;
    - rapport d'événements ;
    - dénominateurs ;
    - rapport de lot de migration et écouteurs MLLP ;
    - attestation de destruction ;
    - modules, offres, préfactures et taxes de la plateforme ;
    - sexes des paramètres patient.
- Le serveur borne déjà toute collection (pagination, ou `@ReferentielBorne` ≤ 200, vérifié par ArchUnit) : la story ne touche que le
  client.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Un tableau de dix lignes ou moins n'affiche aucune navigation. Au-delà, il affiche dix lignes par page et la navigation entre les pages. | `PaginationSiLongue.test.tsx`, `TableauTaxes.test.tsx` |
| CA-2 | Chaque tableau de l'interface a une navigation, la sienne ou celle de chaque composant qui l'affiche. Si un nouvel écran l'oublie, la construction échoue. | `src/test/paginationDesTableaux.test.ts` |
| CA-3 | Les totaux d'un tableau paginé (taux global, cas non attribués) portent sur toutes les lignes, et non sur la seule page affichée. | `PageRapports.test.tsx` (ST-58, CA-3) : 15 et 12 lignes, page 2, pied inchangé |
| CA-4 | Les écrans touchés restent conformes aux quatre largeurs, **y compris une fois paginés** : axe à 0, sans débordement ni superposition. | `st16-taux-ventiles.spec.ts` (13 périodes : page 1 et page 2 avec `verifierConformite`), `ecrans.spec.ts` et spécifications des écrans touchés |

## Conception
- `commun/ui/composant/PaginationSiLongue` affiche la `Pagination` seulement si la liste dépasse une page. `useListePaginee` gagne
  `SANS_FILTRE`, pour les tableaux qui n'ont pas de champ de filtre.
- Chaque tableau :
  - appelle `useListePaginee(lignes, SANS_FILTRE)` et rend `pages.visibles` ;
  - place `<PaginationSiLongue>` après le tableau. Pour ST-27, elle se place après la région défilante, et non dedans.
- Les pieds (`PiedGlobal`, `PiedNonAttribues`) lisent le résultat complet, jamais `pages.visibles`.
- Des sous-composants ont été extraits là où une fonction dépassait 40 lignes : `PiedNonAttribues`, `PiedGlobal`, `TableauCauses`,
  `TableauEcarts`.
- `PageDenominateurs` garde la rangée de référence « patients-jours » au-dessus des dix lignes paginées, ce qui fait onze rangées par
  page. C'est voulu : cette rangée sert de référence à chaque page.
- Le calendrier financier passe à `NavigationListe` (filtre par nom au-delà de dix exercices) : un exercice qu'on vient de créer peut
  tomber sur une autre page, et le filtre permet de le retrouver.
- Correction relevée par les E2E à 390 px (ST-57 × ST-27) : sous 768 px, un tableau d'une région défilante nommée reste un tableau
  (`.defilement-horizontal table { display: table }`). Sinon, il défilait lui-même dans la région, sans être focalisable (règle axe
  `scrollable-region-focusable`).
- Il n'y a pas d'ADR : la primitive existante est réutilisée, et aucune dépendance ni règle d'architecture n'est modifiée. La règle est
  ajoutée aux normes (§ listes).
- Séquence, MCD et contrat d'API sont sans objet : il n'y a ni route, ni donnée, ni flux serveur nouveau.

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API4 Consommation de ressources | Applicable, déjà assuré | Collections bornées côté serveur (pagination, `@ReferentielBorne` ≤ 200) ; la pagination client ne fait que découper l'affichage | ArchUnit (pagination) |
| Autres risques (A01 à A10, API1 à API10) | Non applicable | Ni route, ni donnée, ni autorisation, ni dépendance nouvelle ; affichage seul | — |

## Hypothèses et limites
- **Le test de garde est statique.** Il lit le texte des sources :
  - il compte, par fichier, les `<table` et les navigations rendues (`Pagination`, `PaginationSiLongue`, `NavigationListe`) ;
  - il résout les importations relatives par leur chemin ;
  - il exige une navigation pour chaque tableau propre et pour chaque tableau délégué par un enfant.

  Il ne sait pas **quelle** liste une navigation pagine. Un fichier qui contient un tableau non paginé et une navigation servant une
  autre liste passerait le test : c'était le cas des écarts de `ModaleVersions`, relevé en revue et corrigé. Pour la même raison, un
  tableau rendu sans `<table` littéral échapperait au test. La revue reste donc nécessaire.
- La page courante n'est pas conservée dans l'URL pour ces tableaux. La liste est locale, comme avec `NavigationListe`. Si on change de
  données (un autre axe, par exemple), la page courante reste celle d'avant, ramenée dans les bornes.
- Les données de démonstration n'affichent la pagination que sur une partie des écrans touchés. L'état paginé est contrôlé en E2E par
  `st16-taux-ventiles` (13 périodes) ; les autres tableaux le sont par leurs tests de composant.
- Deux constats de la revue existaient déjà dans `Pagination` et s'étendent maintenant à ces tableaux. Ils restent à traiter dans une
  story distincte :
  - toutes les navigations portent le même nom « Pagination » ;
  - le focus se perd quand « Page suivante » devient inactif sur la dernière page (WCAG 2.4.3).

## Statut
**Livrée le 7 décembre 2026** sur `story/st-58-pagination-tableaux`.

- Client (`npm run verifier`) : 1 284 tests, 0 échec ; 99,95 % des instructions, 100 % des lignes, 98,75 % des branches ; aucun seuil
  par fichier en échec.
- E2E à 1280 px sur les 17 spécifications des écrans touchés : 177 réussis, 1 ignoré, 2 échecs.
  - `st16` : le test attendait 13 lignes sur une seule page. Il est découpé en page 1 et page 2 ; la page 2 est contrôlée par axe une
    fois paginée.
  - `st27` : la modale d'exercice restait ouverte. C'est une course du test, qui enregistrait avant que les périodes proposées soient
    remplies (400 « début requis ») ; le test attend désormais la proposition.
- E2E aux autres largeurs :
  - `ecrans`, `st16`, `st27`, `mt05-journal`, `mt10c-facturation` et `st10-migration` à 390, 768 et 1680 px : 450 réussis, 2 ignorés,
    4 échecs. Ces échecs sont corrigés ci-dessus (course de `st27`, exercice sur une autre page, tableau défilant imbriqué) ;
  - `st16` et `st27` aux quatre largeurs : 20 sur 20 ;
  - `ecrans` à 390 px et sur `mobile-s21` : 280 sur 280.
- `st15-mllp` (écouteurs) ne s'exécute que sur la pile conteneurisée (port MLLP 25751 publié par Docker) : non exécuté ici, à inclure
  dans la campagne de nuit ; le tableau paginé des écouteurs est couvert par `TableauEcouteurs.test.tsx`.
- Suite E2E complète et mutation (Stryker) non lancées (cadence des tirs lourds).
- Revue `gardien-architecture` : non conforme au premier passage. Corrigé : B1 à B3, C1 à C5, S4 (consigné) et S8. Restent en dehors de
  la story : S1, S2, S3 (consignés aux limites), S5, S6 et S7.
