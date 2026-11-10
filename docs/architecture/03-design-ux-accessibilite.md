# Design, UX et accessibilité

> Exigence ENF-020 : **WCAG 2.2 niveau AA et SGQRI 008 3.0** sur tout écran. Maquettes : catalogue UI-01 à UI-33 du
> [dossier d'analyse](../SQO-2627-034-L_Dossier_Analyse/07_maquettes_UI/README_MAQUETTES_UI.md).

## 1. Règles

| Règle | Vérification |
|---|---|
| 0 violation axe-core par écran × état × thème | Tests de composants (`src/test/accessibilite.ts`) et E2E (`e2e/tests/ecrans.spec.ts`) |
| Éléments natifs (`button`, `table`, `dialog`, `label`) plutôt que des `div` interactives | ESLint `jsx-a11y` strict |
| Ajout, modification, confirmation en modale native `<dialog>` + `showModal()` | Revue ; composant `ModaleDialogue` |
| 4 largeurs (390, 768, 1280, 1680 px) sans défilement horizontal ni superposition ; aucun élément `position: fixed/sticky` recouvrant | E2E (projets Playwright par largeur) |
| Cibles interactives ≥ 44 px (population utilisatrice élargie, postes et tablettes) | E2E (`verifierConformite`) |
| Contraste ≥ 4,5:1 (texte) et 3:1 (limites de composants), **calculé**, thèmes clair et sombre | Table des jetons ci-dessous, calculs consignés |
| Aucun libellé en dur ; fr-CA et en-CA livrés ensemble | ESLint `i18next/no-literal-string`, parité des ressources |
| Messages d'erreur qui disent quoi corriger, annoncés (`role="alert"`) | Tests de pages |

## 2. Jetons de design (`frontend/src/app/demarrage/styles.css`)

Aucune couleur n'est utilisée hors de cette table. Ratios **calculés** (formule de luminance relative WCAG 2.x) le 10 novembre 2026.

| Paire (thème clair) | Ratio | Exigence |
|---|---:|---|
| texte `#1F2D3A` / fond `#FFFFFF` | 14,05:1 | ≥ 4,5 |
| texte `#1F2D3A` / surface `#F4F7FA` | 13,07:1 | ≥ 4,5 |
| primaire (liens) `#176B83` / fond `#FFFFFF` | 6,06:1 | ≥ 4,5 |
| primaire `#176B83` / surface `#F4F7FA` | 5,63:1 | ≥ 4,5 |
| texte `#FFFFFF` / bouton `#176B83` | 6,06:1 | ≥ 4,5 |
| erreur `#A4262C` / fond `#FFFFFF` | 7,26:1 | ≥ 4,5 |
| bordure de champ `#6B7C89` / fond `#FFFFFF` | 4,31:1 | ≥ 3 (1.4.11) |

| Paire (thème sombre) | Ratio | Exigence |
|---|---:|---|
| texte `#E6EDF3` / fond `#11181F` | 15,13:1 | ≥ 4,5 |
| texte `#E6EDF3` / surface `#1B252E` | 13,16:1 | ≥ 4,5 |
| primaire `#7CC4D8` / fond `#11181F` | 9,15:1 | ≥ 4,5 |
| texte `#11181F` / bouton `#7CC4D8` | 9,15:1 | ≥ 4,5 |
| erreur `#FF9C9C` / fond `#11181F` | 8,93:1 | ≥ 4,5 |
| bordure `#8A99A6` / fond `#11181F` | 6,12:1 | ≥ 3 (1.4.11) |

Cibles : `--cible: 44px` (hauteur minimale de tout lien, bouton et champ, vérifiée en E2E par `verifierConformite`). En-tête dans
le flux (aucun élément fixe), tableaux à colonnes fixes avec retour à la ligne (aucun défilement horizontal), modale plein écran sous 768 px.
L'identité visuelle propre à un tenant (MT-01) devra respecter les mêmes ratios, recalculés à l'enregistrement.
