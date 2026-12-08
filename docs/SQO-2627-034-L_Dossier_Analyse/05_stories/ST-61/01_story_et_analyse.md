# ST-61 — Espacement partout : aucun élément collé à un autre

| Épopée | Modules | Exigences |
|---|---|---|
| Interface, accessibilité | client (`app/demarrage/styles.css`), E2E (`verifierConformite`, `src/collisions.ts`) | CLAUDE.md « aucun élément ne recouvre un autre, alignement effectif » ; WCAG 2.2 AA (2.5.8 cibles, 1.4.11 limites de composants) |

## Récit
En tant qu'utilisateur, je veux que chaque commande (bouton, case à cocher, champ, lien) et chaque boîte se détachent nettement de tout
ce qui les entoure, afin de ne jamais confondre deux éléments ni toucher le mauvais.

## Validation au regard du besoin
- Demande du 8 décembre 2026, après ST-60 : « il y a encore des boutons et des cases à cocher qui se collent à d'autres balises
  HTML » (exemple : « Modifier le complément — Alertes porteurs », `/administration/aides`) ; « scanne, et valide qu'aucune autre
  balise ne se colle, pas seulement eux ».
- La mesure de ST-60 ne comparait que les **boutons** aux **boîtes**. Elle ignorait les cases à cocher, les champs, les listes
  déroulantes, les liens, le texte, et le bord intérieur du conteneur.
- Inventaire par la nouvelle mesure sur les 47 écrans de `ecrans.json` à 1280 px : 13 écrans en défaut, en cinq familles :
  1. cases à cocher empilées sans écart (`/administration/alertes-complication`), ou case suivie d'un tableau (`/alertes`) ;
  2. champ de filtre ou sélecteur collé au tableau qu'il commande (`NavigationListe` : installations, catalogues, indicateurs,
     calendrier financier ; filtre d'acquisition du registre des cas) ;
  3. libellé à 3 px du champ voisin (deux champs empilés d'un groupe : conservation et archivage) ;
  4. deux boutons d'une cellule : le second, passé à la ligne, était décalé de 8 px de son voisin (ST-60 écartait par la marge
     *gauche* du second) — c'est le cas des aides ; la pile du port 5182 servait de plus l'image antérieure à ST-60 ;
  5. bouton suivi d'un lien sans écart (« Déclarer un portage » et « Rechercher les contacts » de la fiche patient, relevé
     44 fois par la suite complète) ; message d'erreur collé au bloc suivant ; saisie collée à son libellé dans une modale.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Dans un même plan (la page, ou une même boîte de dialogue), aucun élément visible n'est à moins de 4 px d'un autre : commande ↔ toute boîte, commande ou texte (y compris son propre libellé) qui n'est ni son ancêtre ni son descendant ; commande ↔ bord intérieur du cadre qui l'entoure ; boîte ↔ boîte voisine. Le message nomme les deux éléments et l'écart mesuré. | `verifierConformite` (tous les E2E) ; `ecrans.spec.ts` |
| CA-2 | Les familles relevées sont corrigées par des règles générales, sans retouche écran par écran. | `ecrans.spec.ts` aux quatre largeurs et sur les deux téléphones ; suite E2E à 1280 px |
| CA-4 | La mesure elle-même est éprouvée : un cas collé est signalé, un cas espacé passe, une page sans plan mesurable est signalée. | `collisions.spec.ts` (`donnees/mesure-collisions.json`) |
| CA-3 | Deux commandes voisines d'une cellule ou d'une rangée restent alignées à gauche quand la seconde passe à la ligne. | `ecrans.spec.ts` (`/administration/aides`) |

## Conception
- Mesure `src/collisions.ts`, injectée dans la page par `verifierConformite`. Fonctions courtes, chacune transmise par son texte
  (`page.evaluate` n'emporte pas les fonctions voisines). Choix de la mesure :
  - **visible** = `checkVisibility` (le contenu d'un `<details>` replié garde une boîte, il n'est pas visible) ;
  - **boîte** = cadre complet (bordure visible sur les quatre côtés), fond opaque ou image ; un filet d'un seul côté (séparateur
    d'une liste, liseré d'un signal) ne délimite pas une boîte ; les cellules d'un tableau, contiguës par construction, sont exclues ;
  - **commande** = bouton, champ, case, liste, résumé, lien en bloc ; une commande sans cadre (lien, résumé) se mesure par son
    texte, sa cible de 44 px étant invisible ;
  - **texte** = chaque nœud texte, mesuré par une `Range`.
- `styles.css`, bloc ST-60/ST-61 :
  - deux commandes voisines (bouton, lien) de la page ou d'une modale s'écartent par la marge **droite** de la première
    (`:has(+ …)`) : passée à la ligne, la seconde reste alignée ; les rangées `.actions` et `.pagination` gardent leur `gap` ;
  - un bouton d'une cellule, d'un élément de liste, d'un paragraphe ou d'un bloc garde 0,25 rem de marge verticale ;
  - `.champ` : écart libellé ↔ saisie porté à 0,5 rem ; hors formulaire, marge verticale (filtre, sélecteur) ; deux champs
    empilés hors grille s'écartent ;
  - `.case` : marge verticale de 0,5 rem ;
  - `.alerte-erreur` : marge verticale (le message d'erreur touchait le groupe, la figure ou la liste suivante) ;
  - une saisie posée directement après son libellé, hors `.champ`, passe dessous avec une marge (modale d'une clé d'extraction).
- Mis au jour par la suite complète :
  - `filtrerListe` attendait l'absence de tout `role="status"`, alors qu'un compte rendu (« 23 préfactures calculées. ») reste affiché.
    Elle n'attend plus que la fin d'un chargement.
  - `mt10c` attend désormais ce compte rendu avant de filtrer : filtrer pendant le calcul perdait le filtre au remplacement de la
    liste.
- Les règles CSS sont limitées au contenu (`main`) et aux modales : le bandeau, la navigation et le fil d'Ariane ne sont pas touchés.
  Deux champs empilés ne s'écartent que dans un groupe (`fieldset`) : côte à côte dans une rangée, leurs bords hauts restent alignés.
- `collisions.spec.ts` éprouve la mesure sur des fragments HTML (`page.setContent`) : sans lui, une fonction oubliée à l'injection
  rendrait `[]` et toute la conformité resterait verte.
- Pas d'ADR.

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| Tous (A01 à A10, API1 à API10) | Non applicable | Présentation seule : ni route, ni donnée, ni autorisation, ni dépendance nouvelle | — |

## Hypothèses et limites
- La mesure ne voit que les écrans et états parcourus par les E2E, et seulement le contenu (`main`) et les modales ouvertes : le
  bandeau, la navigation latérale et le fil d'Ariane, hors `main`, ne sont pas mesurés. Une page sans `main` ni modale est signalée.
- La mesure compare chaque paire d'éléments d'un plan (O(n²)) : sur une fiche patient chargée, elle allonge le contrôle de conformité.
- Le texte se mesure par sa boîte de glyphes : deux lignes de texte nu se suivent par l'interligne et ne sont pas comparées entre
  elles ; seul le texte voisin d'une commande l'est.
- Seuil de 4 px : en deçà, deux éléments paraissent collés ; au-delà, l'écart relève de la maquette, pas de la conformité.

## Statut
**Livrée le 8 décembre 2026** sur `story/st-61-espacement-partout`.

- Client (`npm run verifier`) : 1 295 tests, 0 échec ; 99,95 % des instructions, 100 % des lignes, 98,75 % des branches.
- E2E : lint et tsc verts ; `collisions.spec.ts` 6 sur 6.
- `ecrans.spec.ts` sur six profils (390, 768, 1280, 1680 px, `mobile-s21`, `mobile-s21-fe`) : 836 réussis, 3 ignorés, 1 dépassement de
  délai au chargement (`/administration/portabilite` à 390 px), réussi au second essai. Après la restriction des règles au contenu
  (revue) : `ecrans` à 1280 et 390 px repassés.
- Suite E2E complète à 1280 px (scan demandé) : 368 réussis, 55 échecs au premier passage, dont 49 constats de la mesure, tous
  corrigés par les règles ci-dessus (second passage : 49 sur 49). Hors mesure :
  - `st14`, `st15`, `mt12a` : exigent la pile conteneurisée (LDAP, port MLLP) ou le bac à sable Entra ; non exécutés ici ;
  - `eft006` : échoue en local, défaut antérieur — le client E2E démarre avec un jeton de développement, la page de connexion
    attendue n'apparaît donc pas ; à exécuter sur la pile conteneurisée (campagne de nuit) ;
  - `mt10c` : course corrigée (voir Conception) ; `mt10b` et `mt10c` 5 sur 5.
- Suite E2E complète aux quatre largeurs et Stryker non lancés (cadence des tirs lourds).
- Revue `gardien-architecture` : conforme sous réserve. Corrigés : seuil transmis à la règle du bord (1), règles CSS limitées au
  contenu et aux modales (2, 3), statut (4), page sans plan signalée et limite consignée (5), test de la mesure (6), `.case` fusionnée
  (10). Consignés : coût O(n²) (7), notation des couleurs (8). Restent hors story : écart doublé dans les rangées flex à `gap` (9),
  texte « Chargement… » figé dans `listes.ts`.
- La pile de démonstration du port 5182 sert une image antérieure à ST-60 : la reconstruire (`docker compose up -d --build`).
