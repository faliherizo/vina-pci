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
| Web mobile : téléphones Android émulés (Galaxy S21 FE 6,4 po, 412 px CSS ; Galaxy S21 6,2 po, 360 px CSS ; écran tactile, fr-CA) | E2E (projets `mobile-s21-fe`, `mobile-s21` : `ecrans.spec.ts`, `mt02ter-connexion.spec.ts`) |
| Sous 768 px : bandeau en une rangée de commandes, titre dessous ; un tableau plus large que l'écran défile dans son cadre (jamais la page), aucun mot coupé lettre à lettre, et devient focalisable s'il déborde (2.1.1) | E2E ci-dessus ; `useTableauxDefilables` |
| Cibles interactives ≥ 44 px (population utilisatrice élargie, postes et tablettes) | E2E (`verifierConformite`) |
| Contraste ≥ 4,5:1 (texte) et 3:1 (limites de composants), **calculé**, thèmes clair et sombre | Table des jetons ci-dessous, calculs consignés |
| Aucun libellé en dur ; fr-CA et en-CA livrés ensemble | ESLint `i18next/no-literal-string`, parité des ressources |
| Messages d'erreur qui disent quoi corriger, annoncés (`role="alert"`) | Tests de pages |

## 2. Jetons de design (`frontend/src/app/demarrage/styles.css`)

Aucune couleur n'est utilisée hors de cette table. Depuis le 18 décembre 2026, deux thèmes **neutres, sans teinte** : le
thème clair est **tout gris** (bandeau, menu et page gris, cartes blanches, commandes anthracite), le thème sombre **tout noir**
(bandeau, menu et page noirs, cartes gris très foncé, commandes gris clair). Le rouge d'erreur est la seule couleur, toujours
doublée d'un texte (1.4.1) ; les liens du contenu restent soulignés. Ratios **calculés** (formule de luminance relative WCAG 2.x)
le même jour.

| Paire (thème clair, gris) | Ratio | Exigence |
|---|---:|---|
| texte `#1F1F1F` / carte `#FFFFFF` | 16,48:1 | ≥ 4,5 |
| texte `#1F1F1F` / page `#ECECEC` | 13,95:1 | ≥ 4,5 |
| titre `#111111` / page `#ECECEC` | 15,98:1 | ≥ 4,5 |
| secondaire `#474747` / page `#ECECEC` | 7,86:1 | ≥ 4,5 |
| primaire (liens, boutons) `#333333` / carte `#FFFFFF` | 12,63:1 | ≥ 4,5 |
| primaire `#333333` / page `#ECECEC` | 10,69:1 | ≥ 4,5 |
| texte `#FFFFFF` / bouton `#333333` | 12,63:1 | ≥ 4,5 |
| texte et focus `#141414` / bandeau et menu `#D9D9D9` | 13,05:1 | ≥ 4,5 |
| texte `#141414` / entrée de menu active `#BDBDBD` | 9,81:1 | ≥ 4,5 |
| erreur `#A4262C` / carte `#FFFFFF` | 7,26:1 | ≥ 4,5 |
| bordure de champ `#6B6B6B` / carte `#FFFFFF` | 5,33:1 | ≥ 3 (1.4.11) |
| bordure de champ `#6B6B6B` / page `#ECECEC` | 4,51:1 | ≥ 3 (1.4.11) |

| Paire (thème sombre, noir) | Ratio | Exigence |
|---|---:|---|
| texte `#E6E6E6` / page `#000000` | 16,83:1 | ≥ 4,5 |
| texte `#E6E6E6` / carte `#141414` | 14,76:1 | ≥ 4,5 |
| secondaire `#B3B3B3` / carte `#141414` | 8,79:1 | ≥ 4,5 |
| texte et focus `#EDEDED` / bandeau et menu `#0A0A0A` | 16,91:1 | ≥ 4,5 |
| texte `#EDEDED` / entrée de menu active `#2B2B2B` | 12,09:1 | ≥ 4,5 |
| primaire `#E0E0E0` / carte `#141414` | 13,96:1 | ≥ 4,5 |
| texte `#000000` / bouton `#E0E0E0` | 15,91:1 | ≥ 4,5 |
| erreur `#FF9C9C` / carte `#141414` | 9,20:1 | ≥ 4,5 |
| bordure `#8A8A8A` / carte `#141414` | 5,34:1 | ≥ 3 (1.4.11) |

Les bordures de carte (`#CCCCCC`, `#333333`) et les filets du bandeau et du menu sont décoratifs : ils ne délimitent aucun
composant interactif (1.4.11 non
applicable). **Listes** : dix éléments par page partout ; une liste paginée par l'API l'est côté serveur, une liste référentielle
(bornée à 200) est filtrée (champ « Filtrer la liste ») et paginée côté client dès qu'elle dépasse dix éléments.

Cibles : `--cible: 44px` (hauteur minimale de tout lien, bouton et champ, vérifiée en E2E par `verifierConformite`). En-tête dans
le flux (aucun élément fixe), tableaux à colonnes fixes avec retour à la ligne (aucun défilement horizontal), modale plein écran sous 768 px.
L'identité visuelle propre à un tenant (MT-01) devra respecter les mêmes ratios, recalculés à l'enregistrement.
