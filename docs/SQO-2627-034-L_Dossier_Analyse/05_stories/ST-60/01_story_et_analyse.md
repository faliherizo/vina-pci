# ST-60 — Espacement des boutons : aucun bouton collé à la boîte voisine

| Épopée | Modules | Exigences |
|---|---|---|
| Interface, accessibilité | client (`app/demarrage/styles.css`, `commun/ui`, `locataire/ui`), E2E (`verifierConformite`) | CLAUDE.md « aucun élément ne recouvre un autre, alignement effectif » ; WCAG 2.2 AA (2.5.8 cibles, 1.4.11 limites de composants) |

## Récit
En tant qu'utilisateur, je veux que chaque bouton se détache nettement des cartes, tableaux, champs et boutons qui l'entourent, afin de
ne jamais confondre sa limite avec celle d'un autre élément ni toucher le mauvais.

## Validation au regard du besoin
- Demande du 8 décembre 2026 : « Ouvrir une éclosion » (`/eclosions`) et « Publier un avis d'arrêt » (`/plateforme/arrets`) collés
  au bloc du dessous ; « scanne et corrige partout ».
- Inventaire automatisé (nouvelle mesure, ci-dessous) sur les 48 écrans de `ecrans.json` à 1280 px, puis sur les spécifications de la
  console et des listes filtrées : 14 cas sur les écrans, 1 cas en modale de confirmation, en quatre familles :
  1. bouton seul posé entre deux blocs (« Ouvrir une éclosion ») ;
  2. rangée `.actions` sans marge, touchant le tableau ou la carte suivante (« Publier un avis d'arrêt », « Nouveau formulaire »,
     « Exporter toutes les données », « Produire un dossier de preuves », « Reprendre des éclosions », « Ajouter un complément ») ;
  3. navigation de pagination collée à la section suivante ;
  4. deux boutons voisins sans espace (« Modifier » et « Retirer » d'une cellule ; confirmation et « Fermer » d'une modale).

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Aucun bouton n'est à moins de 4 px d'une boîte du même plan (carte, figure, tableau, champ, groupe, navigation, autre bouton) qui n'est ni son ancêtre ni son descendant ; le message nomme les deux éléments et l'écart mesuré. | `verifierConformite` (tous les E2E) ; `ecrans.spec.ts` |
| CA-2 | Les quatre familles sont corrigées par des règles générales, sans retouche écran par écran. | `ecrans.spec.ts` aux quatre largeurs et sur les deux téléphones ; spécifications de la console et des catalogues |
| CA-3 | Les listes de la console qui grandissent avec les données (offres, taxes, préfactures) se filtrent, et chaque champ de filtre porte le nom de sa liste. | `mt10b-offres`, `mt10c-facturation` ; `NavigationListe.test.tsx` |

## Conception
- `styles.css`, bloc ST-60 : marge verticale d'un bouton enfant direct de `main`, d'une section, d'une figure, d'un groupe ou d'une
  modale ; marge verticale des rangées `.actions` et `.pagination` ; écart de 0,5 rem entre deux boutons voisins d'une cellule, d'un
  élément de liste, d'un paragraphe, d'une modale ou d'un bloc (hors `.actions` et `.pagination`, qui ont leur `gap`) ; marge verticale
  des boutons de cellule, pour l'écart quand ils passent à la ligne.
- Mesure E2E `boutonsCollants` dans `verifierConformite` : une boîte de dialogue recouvre la page par construction, seuls les éléments
  d'un même plan (même `<dialog>` ou page) se comparent.
- Mis au jour par la mesure : la pagination de ST-58 cachait l'offre ou la préfacture qu'un test venait de créer, une fois la base
  E2E au-delà de dix éléments ; en production aussi, ces listes grandissent. `TableauOffres`, `TableauTaxes` et `TableauPrefactures`
  passent à `NavigationListe` (filtre par code et nom). Le champ de filtre est nommé d'après sa liste (« Filtrer la liste : Taxes… »),
  comme les navigations de ST-59 : deux listes d'un écran ne se confondent pas.
- Pas d'ADR.

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| Tous (A01 à A10, API1 à API10) | Non applicable | Présentation seule : ni route, ni donnée, ni autorisation, ni dépendance nouvelle | — |

## Hypothèses et limites
- La mesure ne voit que les écrans et états parcourus par les E2E. Les écrans de la console ne sont pas inscrits dans `ecrans.json` ;
  ils sont contrôlés par leurs spécifications (`mt01bis`, `mt10a` à `mt10c`, `st41`).
- Le texte nu (paragraphe, libellé, titre) n'est pas une « boîte » de la mesure : sa boîte de ligne contient déjà de l'interligne.
- La suite E2E complète, où la mesure s'applique désormais à chaque contrôle, n'a pas été lancée (cadence des tirs lourds) : d'autres
  états (modales, erreurs) peuvent encore révéler des cas, corrigés par les mêmes règles générales.

## Statut
**Livrée le 8 décembre 2026** sur `story/st-60-espacement-boutons`.

- Client (`npm run verifier`) : 1 295 tests, 0 échec ; 100 % des lignes.
- `ecrans.spec.ts` : 1280 et 390 px, 279 réussis, 1 ignoré ; 768, 1680 px, `mobile-s21` et `mobile-s21-fe`, 558 réussis, 2 ignorés.
- Console, listes filtrées et analytique (`mt01bis`, `mt03`, `mt04`, `mt10a` à `mt10c`, `st01`, `st03`, `st08`, `st13`, `st16`, `st36b`,
  `st41`, `a77`) à 1280 et 390 px : 108 réussis puis, après correction de la modale de confirmation, `mt04` 30 sur 30.
- Suite E2E complète et Stryker non lancées (cadence). La pile de démonstration du port 5182 sert encore l'image antérieure : la
  reconstruire pour voir la correction (`docker compose up -d --build`).
