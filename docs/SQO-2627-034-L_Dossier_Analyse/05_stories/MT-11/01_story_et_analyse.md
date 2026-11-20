# MT-11 — Aide contextuelle par écran

| Épopée | Modules | Exigences |
|---|---|---|
| Ergonomie, configuration du tenant | client (`commun`, `app`), `configuration` | B.1.16, critère 5 (navigation 20 %, éliminatoire), B.3 (documentation), WCAG 2.2 AA (3.2.6, 2.4.3, 2.4.7, 3.1.2) |

## Récit
En tant qu'utilisatrice, je veux ouvrir depuis n'importe quel écran une aide qui m'explique cet écran (à quoi il sert, les étapes, les
notions), en français, sans perdre mon travail ; en tant qu'administratrice du tenant, je veux y ajouter les consignes propres à mon
organisation (procédure locale, personne à joindre).

## Validation au regard du besoin
- **B.1.16** (obligatoire) : « aide contextuelle **en français** ». Aujourd'hui, seules des aides de champ existent (`ChampFormulaire`,
  propriété `aide`) : aucune aide d'écran.
- **Critère 5** (30 %, éliminatoire) cite les « aide-mémoire intégrés » parmi les éléments de navigation évalués : l'aide doit être
  visible, constante et utile pendant la démonstration.
- **WCAG 2.2, 3.2.6 (aide constante, niveau A)** : un mécanisme d'aide présent sur plusieurs pages doit figurer **au même endroit
  relatif** sur chacune — d'où un bouton unique dans le bandeau du gabarit, et non un bouton propre à chaque page.
- Multilingue (règle 13) : fr-CA de référence, en-CA ; parité vérifiée. ADR 0005 : le complément du tenant est une donnée du tenant.
- Personnalisation par le tenant : souhaitable (consignes locales), non exigée ; livrée dans la version de base sous forme d'un
  **complément** qui s'ajoute au contenu de l'éditeur sans le remplacer.

## Hypothèses
| ID | Hypothèse |
|---|---|
| H-1 | L'écran est identifié par une clé d'aide portée par le `handle` de chaque route : par défaut la vue des repères (`reperes(groupe, vue)`), précisée quand plusieurs routes partagent une vue (42 routes pour 34 vues : ex. `/patients`, `/patients/:id` et `/patients/:id/contacts` sont trois écrans d'aide distincts : `patients`, `patients.fiche`, `patients.contacts`). |
| H-2 | Le contenu de l'éditeur suit les versions du client (il décrit l'écran livré) : il vit dans les ressources de traduction du client. |
| H-3 | Le complément du tenant est du **texte structuré** (paragraphes et liens), jamais du HTML : aucun risque d'injection, rendu accessible garanti. |
| H-4 | Les écrans de la console de la plateforme ont l'aide de l'éditeur, sans complément (aucun tenant). |

## Règles vérifiables
1. **Bouton « Aide »** dans le bandeau du gabarit, à la même place sur tous les écrans authentifiés (3.2.6) ; libellé visible « Aide »,
   nom accessible « Aide sur l'écran *titre* » (commence par le libellé visible, 2.5.3) ; cible ≥ 44 px.
2. Il ouvre une **modale native `<dialog>`** (`ModaleDialogue`) titrée « Aide — *titre de l'écran* » : sections **À quoi sert cet
   écran**, **Étapes principales** (liste ordonnée), **Notions** (termes du glossaire), **Consignes de votre organisation** (complément du
   tenant, si présent), lien vers la page « Aide ». Le contenu de l'écran reste en place (aucune perte de saisie) ; Échap ferme ; le focus
   revient sur le bouton « Aide ».
3. **Couverture** : chaque route munie de repères a un contenu d'aide en fr-CA **et** en en-CA (objet et au moins une étape). Un test
   unitaire parcourt les routes et échoue pour toute vue sans aide : un écran ajouté sans son aide casse la construction.
4. **Complément du tenant** : au plus 20 blocs par écran et par langue ; bloc = paragraphe (≤ 2 000 caractères) ou lien (libellé
   ≤ 120 caractères, adresse `https://` ou chemin interne commençant par `/`) ; tout autre schéma (`javascript:`, `data:`, `http:`) est
   refusé (`configuration.aide.lien-invalide`). fr-CA requis ; en-CA facultatif — en son absence, le texte fr-CA est affiché avec
   `lang="fr-CA"` (3.1.2, langue d'un passage).
5. Clé d'écran validée par motif (`[a-zA-Z][a-zA-Z0-9.-]{0,59}`) ; un complément sur une clé qu'aucun écran n'emploie est sans effet et
   listé comme « orphelin » dans l'écran d'administration.
6. Toute définition ou suppression d'un complément est **journalisée comme configuration** (`configuration.aide.definir`, ADR 0013).
7. **Page « Aide »** : index des aides des seuls écrans permis à l'utilisatrice (même filtre que le menu, MT-06 a), recherche par mot dans
   les titres, liste des commandes clavier de l'application (Tab, Maj+Tab, Échap, Entrée, flèches des menus), lien vers le guide
   d'utilisation (B.3).
8. Permissions : lecture du complément d'un écran : toute session authentifiée du tenant (route déclarée `authenticated()`, comme
   `/api/v1/configuration/session`) — le contenu n'est pas sensible ; liste et écriture : `configuration.administrer`.
9. Aucune touche de raccourci à caractère unique (2.1.4) ; aucun panneau superposé hors de la modale ; contraste ≥ 4,5:1 dans les deux
   thèmes.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** l'écran « Registre des cas », **lorsque** j'active « Aide » au clavier, **alors** une modale « Aide — Registre des cas » s'ouvre avec l'objet, les étapes et les notions, et Échap la ferme en rendant le focus au bouton. |
| CA-2 | **Étant donné** chaque écran de `e2e/donnees/ecrans.json`, **lorsque** j'ouvre son aide, **alors** son contenu n'est pas vide et axe-core ne relève aucune violation, modale ouverte, aux quatre largeurs. |
| CA-3 | **Étant donné** une route ajoutée sans clés d'aide, **lorsque** les tests du client s'exécutent, **alors** le test de couverture des aides échoue en nommant la vue. |
| CA-4 | **Étant donné** un complément « Joindre l'équipe PCI au poste 1234 » défini par l'administratrice pour le registre, **lorsque** une conseillère ouvre l'aide de cet écran, **alors** la section « Consignes de votre organisation » l'affiche après le contenu de l'éditeur. |
| CA-5 | **Étant donné** un lien `javascript:alert(1)` dans un complément, **lorsque** il est enregistré, **alors** il est refusé sur le champ du bloc fautif. |
| CA-6 | **Étant donné** une session en en-CA et un complément en fr-CA seulement, **lorsque** j'ouvre l'aide, **alors** le complément s'affiche dans un élément `lang="fr-CA"`. |
| CA-7 | **Étant donné** une utilisatrice sans `surveillance.lire`, **lorsque** elle ouvre la page « Aide », **alors** l'aide du registre des cas n'y figure pas. |
| CA-T | Le complément défini par un tenant n'apparaît jamais dans un autre tenant ; la liste des compléments d'un tenant est invisible d'un autre. |

## Conception ([ADR 0029](../../../adr/0029-aide-contextuelle-contenu-editeur-et-complement-du-tenant.md))

### Client
- `commun/ui/composant/BoutonAide` (bandeau du gabarit de `routes.tsx`, à côté de `BoutonDeconnexion`) : lit la clé d'aide courante (`handle.aide`, à défaut `handle.vue`) par
  `useMatches()` comme `FilAriane`, ouvre `ModaleAide`.
- `commun/ui/modale/ModaleAide` : contenu de l'éditeur (`t("aide.<cle>.objet")`, `t("aide.<cle>.etapes", { returnObjects: true })`,
  notions) puis complément du tenant ; titre focalisé à l'ouverture (`tabIndex={-1}`).
- `commun/domaine/modele/ComplementAide`, `commun/domaine/regle/validerLienAide` ; `commun/application/port/AideGateway`,
  `commun/application/cas-utilisation/lireComplementAide`, `definirComplementAide` ; clés de cache
  `["locataire", locataireId, "aide", cle]` ; `commun/infrastructure/http/AideGatewayHttp`, DTO et mappeur.
- `commun/ui/page/PageAide` (UI-65, route `/aide`, groupe « ensemble ») ; `configuration/ui/page/PageAidesTenant` (UI-66, menu
  Configuration) et `configuration/ui/modale/ModaleComplementAide` (blocs fr-CA et en-CA, ajout, retrait, ordre).
- Ressources : `aide.<cle>.{titre, objet, etapes[], notions[]}` dans `fr-CA.json` et `en-CA.json` pour les clés d'aide des 42 routes existantes ;
  test `aides.test.ts` (règle 3) qui croise `routes.tsx` et les deux ressources.
- Maquettes : UI-64 (modale d'aide), UI-65 (page Aide), UI-66 (compléments du tenant) ; numéros à confirmer selon ST-14.

### Serveur (`configuration`, Spring Data JPA)
- Domaine : agrégat `ComplementAide` (`ComplementAideId`, `LocataireId`, `CleEcran`, blocs par langue) ; valeurs `CleEcran`,
  `BlocAide` (scellée : `Paragraphe`, `Lien`), `AdresseLien` (règle 4), `LangueAide` ; exceptions métier à code stable.
- Application : commande `DefinirComplementAide` et `RetirerComplementAide` (`@ModificationConfiguration`) ; requêtes
  `LireComplementAide`, `ListerComplementsAide` ; port `ComplementAideRepository`, port de lecture `ComplementAideLecture`.
- Infrastructure : `ComplementAideJpa` (blocs en `jsonb` validés à l'écriture), `ComplementAideDepot`, adaptateur appelant
  `PorteeLocataire` ; Liquibase `configuration:00N-aide` (table `configuration.complement_aide`, PK `(locataire_id, id)`, unicité
  `(locataire_id, cle_ecran)`, RLS forcée) ; `ReglesAccesConfiguration` (règle 8).
- API : `GET /api/v1/configuration/aides/{cle}` (authentifiée), `GET /api/v1/configuration/aides`,
  `PUT /api/v1/configuration/aides/{cle}`, `DELETE /api/v1/configuration/aides/{cle}` (`configuration.administrer`) ; OpenAPI.
- Démonstration : un complément d'exemple sur le registre des cas et la page « Contacts du patient ».

## Tests
- Client : `BoutonAide`, `ModaleAide` (contenu, absence de complément, repli `lang` : CA-6), `PageAide` (filtre des permissions),
  règle `estLienSur` (`aide.test.ts`), cas d'utilisation, passerelle HTTP ; `src/test/aidesDesEcrans.test.ts` (couverture des
  aides, CA-3) ; seuils `perFile`.
- Serveur : unitaires `AdresseLien`, `BlocAide`, `ComplementAide` ; contrat `ComplementAideRepository` (doublure et PostgreSQL) ;
  intégration API (CA-4, CA-5, droits, isolation CA-T, journal de configuration).
- E2E : `mt11-aide.spec.ts` (CA-4, CA-5, modales d'ajout, de modification et de retrait conformes) ; CA-6 l'est en test du
  client (`BoutonAide.test.tsx`) ; `ecrans.spec.ts` étendu : pour **chaque** écran, ouverture de l'aide puis axe-core
  modale ouverte, aucune superposition hors de la modale, focus rendu au bouton (CA-2) — un écran ajouté à `ecrans.json` reçoit ce
  contrôle sans code de plus.

## Questions client
Aucune bloquante. À confirmer en démonstration : niveau de détail attendu de l'aide (B.1.16 ne le précise pas) et lien avec la
documentation exigée en B.3 (guide d'utilisation, aide-mémoire imprimable).

## Bilan MT-11 (20 novembre 2026)
- Aide de l'éditeur : `aide.<cle>.{titre, objet, etapes[], notions[]}` en fr-CA et en-CA pour toutes les routes ; le test
  `src/test/aidesDesEcrans.test.ts` croise `routes.tsx` et les deux ressources et nomme l'écran sans aide (CA-3).
- Bouton « Aide » du bandeau (`BoutonAide`, clé `handle.aide` à défaut de la vue), modale native ; page « Aide » (UI-65) limitée aux
  écrans du menu permis, même filtre que la navigation (CA-7) ; « Aides de l'organisation » (UI-66, `configuration.administrer`).
- Écarts de conception, consignés dans l'ADR 0029 (accepté) : composants du module client `configuration` plutôt que `commun` ;
  écritures en `POST …/aides/{cle}` et `POST …/aides/{cle}/retrait` (le client HTTP commun n'a ni `PUT` ni `DELETE`) ; validation
  des liens portée par la valeur `BlocAide.Lien` (pas de valeur `AdresseLien` séparée).
- Serveur : agrégat `ComplementAide` (Spring Data JPA, RLS forcée, unicité `(locataire_id, cle_ecran)`), Liquibase
  `configuration:003-complement-aide`, démonstration `demo-001-complement-aide` (registre des cas) ; écritures au journal de
  configuration ; lecture permise à toute session du tenant, jamais demandée depuis la console de la plateforme.
- Le formulaire du complément relit les blocs à chaque saisie (`onChange` du formulaire) : un ajout ou un retrait de bloc ne perd
  rien, sans référence au DOM.
- Portes : backend `verify` vert (2 804 tests, 99,94 % lignes / 97,39 % branches, JaCoCo par classe, ArchUnit, Checkstyle, OpenAPI
  régénéré) ; frontend `verifier` vert (862 tests, 100 % lignes / 98,8 % branches, seuils par fichier) ; E2E `mt11-aide` et `ecrans`
  verts aux 4 largeurs (312 réussis), `ecrans` ouvrant désormais l'aide de chaque écran sous session, axe-core modale ouverte, Échap
  rendant le focus au bouton (CA-2).
- Non exécutés (cadence) : PIT/Stryker, suite E2E complète, tir JMeter.

### Corrections après la revue d'architecture (20 novembre 2026)
- **Bloquant corrigé** : un chemin `/\hote` passait la règle des liens sûrs (le navigateur lit `\` comme `/`, norme WHATWG URL) ;
  toute barre oblique inverse est désormais refusée, au serveur (`BlocAide.Lien`) comme au client (`estLienSur`), cas ajoutés aux tests.
- Le client n'affiche un lien que si `estLienSur` l'admet (sinon le libellé en texte) ; un lien externe annonce le nouvel onglet dans
  son nom accessible (G201).
- Borne de 200 écrans appliquée à l'écriture (`TropDeComplementsAide`, code `configuration.aide.trop-de-complements`, fr et en) ;
  un remplacement reste toujours admis ; port `nombre`, contrat étendu (comptage, retrait refusé dans un autre tenant).
- Tests du contrôleur scindés : un comportement par test (lecture, liste, journal, isolation en lecture et en écriture, refus 403 par
  route, retrait) ; noms de types de bloc portés par le domaine (`BlocAide.PARAGRAPHE`/`LIEN`), plus par le mappeur de vues ; type
  stocké inconnu signalé (`IllegalStateException`), plus deviné ; conversion vue → DTO dans `ComplementAideMappeur`.
- La liste « Écran » d'un nouveau complément exclut les écrans qui en ont déjà un (aucun remplacement à l'insu).
- E2E restructurés en AAA strict (une action par test) ; modales de modification et de retrait contrôlées par axe-core ; écran
  d'ajout distinct par largeur, remis à zéro par l'API en préparation (les largeurs tournent en parallèle).
- Plan JMeter `perf/plans/mt11.jmx` et `perf/donnees/mt11-aides.csv` (générateurs mis à jour) ; tir non exécuté (cadence).
- Écart maintenu : `BoutonAide` porte sa propre modale, car la règle ESLint `boundaries` interdit à un composant d'importer une modale.
- Portes après corrections : backend `verify` vert (2 845 tests, 99,94 % / 97,41 %) ; frontend `verifier` vert (865 tests, 100 % /
  98,8 %) ; E2E `mt11-aide` et `ecrans` aux 4 largeurs : 472 tests, 466 réussis au premier tir et les 6 dépassements de délai (charge
  machine ~470) réussis au rejeu.
