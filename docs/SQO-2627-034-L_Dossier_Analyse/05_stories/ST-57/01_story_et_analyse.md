# ST-57 — Validation du web mobile sur téléphone Android (Galaxy S21, S21 FE)

| Épopée | Modules | Exigences |
|---|---|---|
| Interface, accessibilité | client (`app`, `commun/ui`), E2E | WCAG 2.2 AA / SGQRI 008 3.0 (1.4.10, 2.1.1, 4.1.2, 2.5.8) ; [conception UX](../../../architecture/03-design-ux-accessibilite.md) |

## Récit
En tant que membre de l'équipe PCI qui consulte la plateforme sur son téléphone, je veux des écrans lisibles et utilisables sur un
appareil de 6,2 à 6,4 po, afin de suivre un cas, une alerte ou une liste sans poste de travail.

## Validation au regard du besoin
- Appareils visés (demande du 7 décembre 2026) : Galaxy S21 FE (6,4 po, 2400 × 1080) et Galaxy S21 (6,2 po). Fenêtre CSS : 360 × 800 à
  densité 3 pour le S21 (sources publiques) ; 412 px pour le S21 FE à densité 2,625 (**hypothèse** déduite de la résolution : selon
  la mise à l'échelle de l'affichage, il rend 360 ou 412 px, d'où les deux profils).
- Les quatre largeurs de référence (390 à 1680 px) restent ; s'y ajoutent deux profils **mobiles** (navigateur mobile, écran
  tactile, densité, fr-CA), limités aux écrans inscrits (`ecrans.json`) et à la connexion, pour ne pas multiplier la suite complète.
- Constats des captures du 7 décembre (360 px) que les contrôles automatiques ne voyaient pas : tableaux coupés **lettre à lettre**
  (`table-layout: fixed` et `overflow-wrap: anywhere`) ; bandeau de quatre rangées (≈ 200 px, un quart de l'écran).
- Un tableau de données peut défiler en deux dimensions (exception de 1.4.10) : son cadre défile, jamais la page ; il est alors
  atteignable au clavier (2.1.1) et nommé (4.1.2), par sa légende ou, à défaut, par le titre de sa section.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Chaque écran inscrit est conforme (axe à 0, aucun défilement horizontal, cibles ≥ 44 px) sur S21 FE et S21. | `ecrans.spec.ts` (projets `mobile-s21-fe`, `mobile-s21`) |
| CA-2 | La connexion, l'expiration et la déconnexion fonctionnent en navigateur mobile ; un visiteur sans session arrive à la connexion. | `mt02ter-connexion.spec.ts` (mêmes projets, appareil complet) |
| CA-3 | Sous 768 px, un tableau plus large que l'écran défile dans son cadre, focalisable et nommé ; tout tableau focalisable a un nom. | `ecrans.spec.ts` (tableau débordant), `verifierConformite`, `useTableauxDefilables.test.tsx` |
| CA-4 | Sous 768 px, les commandes du bandeau tiennent sur une rangée (deux à 360 px), le titre dessous. | Captures ; `ecrans.spec.ts` (aucune superposition, cibles) |

## Conception
- `styles.css`, bloc `@media (max-width: 767px)` : bandeau (`order`, `flex-basis`), tableaux `display: block; overflow-x: auto;
  table-layout: auto`, cellules `overflow-wrap: normal`.
- `commun/ui/composant/useTableauxDefilables`, branché par le gabarit (`app/routes/routes.tsx`) sur la zone de contenu : un tableau
  qui déborde reçoit `tabindex="0"` et, sans légende ni nom, `aria-labelledby` vers le titre de sa section ; un tableau d'une région
  défilante nommée (ST-27) est laissé à celle-ci. Aucun `<table>` du JSX ne déclare `tabIndex` : React ne réconcilie pas l'attribut.
- Pas d'ADR : ni dépendance, ni règle d'architecture modifiée ; la règle est consignée dans la conception UX.

## Hypothèses et limites
- iPhone non visé : WebKit a, par le passé, retiré la sémantique de tableau d'un `<table>` dont le `display` change ; à vérifier si
  le web mobile iOS est demandé.
- Le tableau n'est réévalué qu'aux ajouts et retraits de nœuds et au redimensionnement ; un texte de cellule modifié sur place ne
  relance pas l'évaluation (sans effet constaté : les listes sont rendues par remplacement de rangées).
- L'écran de connexion Keycloak (ST-55) n'est pas couvert par ces projets.

## Statut
**Livrée le 7 décembre 2026** sur `story/validation-mobile-s21`.

- Client (`npm run verifier`) : 1 272 tests, 0 échec ; 99,95 % lignes, 98,75 % branches ; `useTableauxDefilables` à 100 %.
- E2E `ecrans` et `mt02ter-connexion` sur `mobile-s21`, `mobile-s21-fe`, 390 et 768 px : 571 réussis, 1 ignoré (tableau débordant,
  sans objet à 768 px), 0 échec. `st47-reprise` et `st51-rendez-vous-attendus` à 390 et 768 px : verts.
- Captures des 47 écrans sur les deux profils, menu fermé et ouvert, relues avant et après correction.
- Correction de test : le visiteur « sans session » de `mt02ter` héritait du jeton de développement du serveur Vite (8 h) ; il démarre
  désormais avec une session fermée, sur l'appareil complet du projet.
- Revue `gardien-architecture` : conforme ; points 1 à 4 corrigés (nom des tableaux focalisables, appareil complet du visiteur,
  assertion en navigateur, fiche) ; suggestions retenues : nettoyage testé, région ST-27 exclue. Mutation (Stryker) non lancée (cadence).
