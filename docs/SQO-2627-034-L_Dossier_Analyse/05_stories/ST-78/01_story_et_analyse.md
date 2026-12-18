# ST-78 — Thème clair ou sombre choisi par l'utilisateur

**Demande** (17 décembre 2026) : « La couleur du fond de la page vire au noir la nuit ; l'utilisateur doit pouvoir la changer
depuis son espace ; ajouter dans l'en-tête le bouton pour changer le thème. »

## Constat

L'interface suit seulement le réglage de l'appareil (`prefers-color-scheme`) : un poste réglé en apparence automatique passe au
thème sombre le soir, sans que la personne puisse l'en empêcher. Aucun écran ne regroupe les préférences de l'utilisateur.

## Récit

En tant qu'utilisatrice de la plateforme, je veux choisir le thème de l'affichage (celui de l'appareil, clair ou sombre), depuis mon
espace ou d'un geste dans l'en-tête, afin de garder un affichage lisible quelle que soit l'heure.

## Règles

1. Trois préférences : **Appareil** (défaut, comportement actuel), **Clair**, **Sombre**.
2. Le bouton de l'en-tête bascule le thème **affiché** vers l'autre (clair ↔ sombre) et enregistre ce choix ; son libellé dit
   l'action (« Thème sombre » quand l'affichage est clair), jamais le seul état (WCAG 4.1.2, 2.5.3).
3. L'écran **Mon espace** (`/mon-espace`, menu « Vue d'ensemble ») propose les trois préférences en boutons radio, appliquées dès
   le choix et annoncées par un message de statut (4.1.3).
4. La préférence est propre au **navigateur du poste** (stockage local), sans renseignement personnel ; elle est appliquée avant
   le premier rendu, pour éviter un éclair de l'autre thème, et survit à la fermeture de session.
5. Les deux palettes existantes sont reprises telles quelles : leurs contrastes sont déjà calculés
   ([03-design-ux-accessibilite.md](../../../architecture/03-design-ux-accessibilite.md) §2).
6. Préférence « Appareil » : un changement du réglage de l'appareil s'applique sans recharger la page.

## Critères d'acceptation

- CA-1 Sur un appareil en apparence sombre, sans préférence enregistrée, la page s'affiche en thème sombre (comportement actuel).
- CA-2 Le bouton de l'en-tête passe au thème clair ; le fond de page devient clair ; le libellé devient « Thème sombre ».
- CA-3 Après rechargement de la page, le thème choisi est conservé.
- CA-4 Dans Mon espace, « Sombre » puis « Appareil » appliquent chacun leur thème et annoncent « Thème enregistré ».
- CA-5 Aucune violation axe-core, dans chaque thème, sur Mon espace ; cible du bouton ≥ 44 px ; aucune superposition aux quatre
  largeurs (390, 768, 1 280, 1 680 px).

## Conception

| Couche | Élément |
|---|---|
| Domaine | `commun/domaine/modele/Theme.ts` (préférence, thème) ; `commun/domaine/regle/theme.ts` (validation, thème effectif, opposé) |
| Application | port `Apparence` ; `useApparence` (contexte, instantané observé) |
| Infrastructure | `ApparenceNavigateur` : `localStorage` (`pci.apparence.theme`), attribut `data-theme` de la racine, `matchMedia` |
| UI | `BoutonTheme` (en-tête), `PageMonEspace` ; CSS : palette sombre sous `[data-theme="sombre"]` et sous la préférence système hors `[data-theme="clair"]` |

Maquette : [UI-101](../../07_maquettes_UI/svg/UI-101_mon_espace.svg). E2E : `e2e/tests/st78-theme.spec.ts`, données
`e2e/donnees/st78-theme.json` ; écran ajouté à `e2e/donnees/ecrans.json`.
