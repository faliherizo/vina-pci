# ST-66 — Page de connexion soignée

| Épopée | Modules | Exigences |
|---|---|---|
| Expérience utilisateur, démonstration de l'offre | client `identite` (page `PageConnexion`, composants de présentation), styles globaux `app/demarrage/styles.css` | MT-02 ter (UI-53), MT-12 a/b, ENF-021, SGQRI 008 3.0 / WCAG 2.2 AA, ADR 0018 |

## Récit
En tant que personne qui ouvre la plateforme (soignante, conseillère en PCI, administratrice ou opérateur de l'éditeur), je veux une
page de connexion claire et soignée, qui présente la plateforme et range les manières de se connecter par ordre d'importance, afin
de reconnaître le produit, de savoir quoi faire du premier coup d'œil et d'en garder une impression professionnelle dès la
démonstration.

## Validation au regard du besoin
- Demande du 9 décembre 2026 : « faire beau le design de la page de connexion ».
- La page actuelle (MT-02 ter, MT-12 a/b, ST-64) est une simple colonne : bandeau, titre, choix de l'organisation, bouton du
  fournisseur, liste de boutons pleine largeur. Son comportement reste inchangé : seuls la mise en page, la hiérarchie visuelle et
  dix textes de présentation par langue (`connexion.sousTitre`, `connexion.marque.*`) s'ajoutent.
- Exigences permanentes (CLAUDE.md) : WCAG 2.2 AA et SGQRI 008 3.0 (axe-core à 0 dans chaque état), 390 / 768 / 1280 / 1680 px sans
  défilement horizontal ni superposition, cibles ≥ 44 px, aucun libellé en dur, parité fr-CA / en-CA.
- Aucune nouvelle fonction : pas de sélecteur de langue (l'application n'en a pas), aucune dépendance ajoutée, aucune image
  téléchargée (icônes SVG en ligne).

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | La page présente la plateforme dans un en-tête (nom « Plateforme PCI », proposition de valeur) et un pied (quatre atouts à icônes décoratives masquées des technologies d'assistance, mention de Vina IT Solution) ; son seul titre de niveau 1 reste « Connexion ». Axe-core sans violation. | `PageConnexion.test.tsx` (ST-66, CA-1) |
| CA-2 | Le motif de la fermeture précédente (expiration, déconnexion) s'affiche dans un avis `status` stylé (liseré, icône, texte) ; un motif inconnu n'affiche rien. | `PageConnexion.test.tsx` (CA-2) ; `mt02ter-connexion.spec.ts` (avis d'expiration et de déconnexion) |
| CA-3 | Les profils de démonstration forment une grille de cartes nommées par leur libellé (même nom accessible qu'avant), chacune ≥ 44 px avec focus visible ; le choix ouvre la session et ramène à la page demandée. | `PageConnexion.test.tsx` (CA-3) ; `GardeSession.test.tsx` ; `mt02ter-connexion.spec.ts` |
| CA-4 | Dès 1024 px, panneau de marque à gauche et carte à droite ; en deçà, en-tête compact au-dessus de la carte et atouts dessous. À 390, 768, 1280 et 1680 px : aucun défilement horizontal, aucune collision (écart ≥ 4 px), cibles ≥ 44 px, axe-core à 0. | `ecrans.spec.ts` (écran « Connexion », 4 largeurs) ; `mt02ter-connexion.spec.ts`, `eft006-multi-tenant.spec.ts` (4 largeurs) |
| CA-5 | Contrastes calculés, thèmes clair et sombre : texte ≥ 4,5:1 sur chaque surface (y compris les deux extrémités du dégradé), limites de composants et focus ≥ 3:1 ; ratios écrits en commentaire dans `styles.css`. | calcul (tableau ci-dessous) ; axe-core (thème clair) |
| CA-6 | Les comportements existants sont intacts : choix de l'organisation (MT-12 b), lien direct et sous-domaine (MT-12 a, ST-64), console de l'éditeur, fournisseur injoignable, panne de l'API. | `PageConnexion.test.tsx` (10 cas existants) ; `ConnexionOrganisation` inchangé |

## Conception
- **Composants** (`identite/ui/composant`) : `PresentationPlateforme` (élément `header` : nom et proposition), `AtoutsPlateforme`
  (élément `footer` : atouts et éditeur), `ProfilsDemonstration` (section des profils, grille), `IconeConnexion` (tracés SVG au
  trait, `aria-hidden`, couleur du texte). `PageConnexion` garde la logique (session, motif, organisation, ouverture) et compose.
- **Ordre du DOM = ordre de lecture** à toute largeur : en-tête, `main` (carte), pied. Dès 1024 px, une grille à deux colonnes
  (5/12, 7/12) place l'en-tête et le pied dans la colonne de gauche et la carte, centrée, à droite ; aucune commande dans le panneau,
  l'ordre de tabulation ne change donc pas. En deçà, l'en-tête devient un bandeau compact, la carte prend la largeur, les atouts
  suivent : les commandes viennent d'abord sur un téléphone, rien n'est retiré (1.4.10).
- **Carte** : titre, sous-titre, avis de fermeture, puis sections séparées par un filet (choix de l'organisation, bouton du
  fournisseur pleine largeur, profils de démonstration). Les noms accessibles ne changent pas : les spécifications E2E existantes
  (`mt02ter-connexion`, `st14-authentification`, `mt12a-fournisseur-identite`, `eft006-multi-tenant`) restent valides.
- **Couleurs** : uniquement les variables de la palette (`--entete`, `--actif`, `--sur-entete`, `--accent-entete`, `--primaire`,
  `--fond`, `--page`, `--surface`, `--carte`, `--bordure`, `--secondaire`, `--titre`, `--texte`), donc thème sombre automatique.
- **Maquette** : `07_maquettes_UI/svg/UI-53_connexion.svg` refaite (1440 px) ; ligne UI-53 du README des maquettes à jour.
- **MCD, contrat d'API, serveur** : sans objet (aucune table, aucune route, aucun changement côté serveur).
- **Motif de fermeture** : lu dans l'adresse (`?motif=`), il est cherché dans une `Map` fermée ; un motif forgé (`toString`,
  `__proto__`…) n'atteint jamais une propriété héritée et n'affiche rien.

## Séquence
Sans objet : le parcours de connexion (MT-02 ter, MT-12 a/b, ST-64) est inchangé ; seule sa présentation change.

## Contrastes calculés (luminance relative WCAG 2.x)
| Surface | Élément | Clair | Sombre |
|---|---|---|---|
| Dégradé, extrémité foncée (`--entete`) | texte `--sur-entete` | 15,72:1 | 14,87:1 |
| Dégradé, extrémité claire (`--actif`) | texte `--sur-entete` | 9,54:1 | 9,42:1 |
| Dégradé (`--entete` / `--actif`) | icônes `--accent-entete` | 8,22:1 / 4,98:1 | 9,18:1 / 5,81:1 |
| Carte (`--fond`) | limite des cartes de profil `--bordure` | 4,31:1 | 5,32:1 |
| Carte (`--fond`) | focus `--primaire` | 6,45:1 | 8,12:1 |
| Carte (`--fond`) | texte secondaire `--secondaire` | 8,41:1 | 8,76:1 |
| Avis (`--surface`) | texte `--texte` | 12,93:1 | 13,16:1 |
| Page (`--page`, atouts sous 1024 px) | texte / secondaire / icônes `--primaire` | 12,93 / 7,77 / 5,96:1 | 15,13 / 10,08 / 9,34:1 |
| Bouton principal | `--sur-primaire` sur `--primaire` | 6,45:1 | 9,34:1 |

## Grille OWASP API Top 10 (2023)
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 à API10 | Non applicable | Aucune route, aucun appel ni aucune donnée nouvelle : la story ne touche que la présentation côté client | — |

## Grille OWASP (application web)
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| A03 Injection (XSS) | Applicable | Textes issus des ressources i18n et des libellés de profils rendus par React (échappés) ; aucun `dangerouslySetInnerHTML` | ESLint ; revue |
| A04 Conception non sûre | Applicable | Motif de l'adresse validé contre une liste fermée (`Map`), jamais contre les propriétés d'un objet | `PageConnexion.test.tsx` (motifs `toString`, `__proto__`, `constructor`, `hasOwnProperty`) |
| A05 Mauvaise configuration | Applicable | Aucune ressource externe (icônes en ligne) : la politique `connect-src`/`img-src` ne change pas | revue |
| A07 Identification et authentification | Inchangé | Parcours de connexion identiques (fournisseur, profils de démonstration du seul profil local, ADR 0018) | tests existants |

## Plan de tests
| Niveau | Fichier | Couvre |
|---|---|---|
| Unitaire (Vitest, RTL, axe) | `PageConnexion.test.tsx` | CA-1 à CA-3, CA-6 : en-tête et pied, avis de fermeture et motifs inconnus ou forgés, grille des profils, ouverture de session, comportements MT-12 |
| E2E | `mt02ter-connexion.spec.ts` | avis d'expiration et de déconnexion conformes aux 4 largeurs ; thème sombre (CA-5) |
| E2E | `ecrans.spec.ts` (« Connexion »), `eft006-multi-tenant.spec.ts`, `mt12a-fournisseur-identite.spec.ts` | CA-4, CA-6 aux 4 largeurs |
| Calcul | tableau des contrastes ci-dessus | CA-5 |

## Limites
- L'avis `role="status"` est présent dès le premier rendu : certains lecteurs d'écran ne l'annoncent pas (limite antérieure à ST-66).
- Le nom affiché sur la page est « Plateforme PCI » ; le titre long de l'application (`application.titre`) reste celui des autres pages.
- `mt12a-fournisseur-identite` exige le bac à sable Entra ID (`docker/entra-bac-a-sable`), absent du poste lors des essais.

## Statut
Livré le 2026-12-10, fusionné dans `develop`.

- Client : 1 432 tests, couverture 99,96 % lignes, 98,77 % branches ; ESLint et tsc à 0.
- E2E ciblés (`mt02ter-connexion` avec le thème sombre, `eft006-multi-tenant`, `ecrans` « Connexion ») : 28 tests réussis aux 4
  largeurs. `mt12a-fournisseur-identite` : échec dû au bac à sable Entra ID non démarré (voir Limites).
- Revue `gardien-architecture` : lien forgé `?motif=toString` qui faisait planter la page (corrigé, `Map`), fiche complétée,
  test CA-3 scindé, thème sombre et avis de déconnexion contrôlés en E2E.
- Non exécutés (cadence de nuit) : suite E2E complète, Stryker.
