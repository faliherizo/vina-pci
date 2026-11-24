# ST-19 — Rapport des événements cliniques (complications)

| Épopée | Modules | Exigences |
|---|---|---|
| Rapports et indicateurs | `evenement` (requête), client (`evenement`) | A.4.12 (souhaitable), A.1.2.7 (complications DACD : décès, colectomies) ; contribue à A.4.6 et A.4.8 (mortalité, en attente de Q-13) |

## Récit
En tant que conseillère ou gestionnaire en PCI, je veux un rapport des complications saisies (colectomies, décès après une infection à
C. difficile, complications post-chirurgie), réparties par type et par période, avec leur détail, afin de suivre la gravité des
infections nosocomiales et d'alimenter les comités.

## Validation au regard du besoin
- **A.4.12** : « générer un rapport sur les complications liées aux infections nosocomiales, incluant les colectomies ainsi que la
  mortalité post-infection au C. difficile et post-chirurgie ». **A.1.2.7** : surveillance des complications DACD (décès, colectomies).
- Les complications se saisissent déjà dans la fiche du patient par des **formulaires d'événement** publiés par le tenant (MT-06 b) :
  aucun type de complication n'est figé dans le code (ADR 0005). Le rapport est donc **générique** : il répartit les événements d'un
  formulaire selon un de ses champs de type liste (ex. « type de complication » : colectomie, décès…).
- Les « alertes visuelles » demandées reposent sur la mise en évidence du total et de la répartition ; une alerte automatique sur un
  événement saisi relève d'une règle d'alerte (MT-08), hors de ce récit.

## Hypothèses
| ID | Hypothèse |
|---|---|
| H-1 | Le tenant crée un formulaire « Complication » (champ liste du type, éventuellement programme et date) ; c'est la donnée de référence du rapport. |
| H-2 | Le rapport porte sur une installation et une période de moments d'événement (366 jours au plus), comme les autres rapports. |
| H-3 | Les libellés des valeurs viennent des catalogues du tenant (options du formulaire) ; le serveur rend les identifiants de valeur. |

## Règles vérifiables
1. Formulaire et champ obligatoires ; période de 366 jours au plus, début ≤ fin ; refus par champ sinon.
2. Installation hors de la portée de l'utilisateur : rapport vide.
3. Répartition : nombre d'événements par valeur du champ (valeur absente comptée « non renseignée »), du plus fréquent au moins
   fréquent ; total ; détail paginé (moment, installation, valeur, patient par son identifiant technique — aucun nom).
4. Permission `evenement.lire` ; tenant du jeton seulement (RLS).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un formulaire « Complication DACD » publié et trois complications saisies (deux colectomies, un décès), **lorsque** le rapport est demandé sur le champ « type », **alors** il compte 2 colectomies, 1 décès, total 3. |
| CA-2 | **Étant donné** une période sans événement, **alors** le total est 0 et la répartition vide. |
| CA-3 | **Étant donné** une période de 400 jours ou un champ absent, **alors** la demande est refusée sur le champ fautif. |
| CA-T | Les événements d'un autre tenant ne comptent jamais. |

## Conception
- Application : `RapporterEvenementsRequete`, `RapporterEvenementsGestionnaire` (validation, portée), port de mesure `MesureEvenements`
  (comme `VentilationSejours` : comptes agrégés et détail paginé), vues `RapportEvenementsVue`, `CompteValeurVue`, `EvenementRapporteVue`.
- Infrastructure : `RapportEvenementsSql` (JSONB `valeurs ->> :champ`, requêtes paramétrées), `MesureEvenementsAdaptateur` (PorteeLocataire).
- API : `GET /api/v1/evenements/rapport?formulaireId&champ&installationId&debut&fin&page&taille` (`evenement.lire`).
- Client : écran « Rapport des événements » (`/analytique/evenements`, groupe Analytique), maquette UI-69, aide de l'écran.

## Séquence
1. Nominale : l'écran envoie formulaire, champ de liste, installation et période ; le gestionnaire valide (champ au format des codes
   de champ, période ≤ 366 jours), vérifie l'installation dans la portée (MT-07), lit la page du détail (dont le total est le
   dénombrement complet) et la répartition (au plus 200 valeurs, du plus fréquent au moins fréquent).
2. Erreurs : critère manquant ou champ mal formé → 400 `evenement.rapport.requis` ; période inversée ou trop longue → 400
   `evenement.rapport.periode-invalide` ; sans `evenement.lire` → 403 ; installation hors portée ou d'un autre tenant → rapport vide.

## Sécurité (OWASP API 2023)
- API1 (BOLA) : tenant du jeton, RLS forcée ; installation hors portée → rapport vide.
- API3 (exposition excessive) : aucun nom ni identifiant patient ; le détail ne porte que l'identifiant technique du patient.
- API4 (ressources) : champ borné (format `[a-z0-9-]{1,40}`), période ≤ 366 jours, répartition ≤ 200 valeurs, page ≤ 100 lignes ; index
  `evenement_rapport_ix` (changeset `evenement:002`). Requête paramétrée, y compris le champ JSONB (`valeurs ->> :champ`).

## Tests
Application (validation, portée), intégration PostgreSQL (CA-1 à CA-3, CA-T), client (page, passerelle), E2E `st19-evenements`,
`ecrans`, BDD `02-indicateurs`.

## Bilan de livraison (21 novembre 2026)

- Serveur : requête `RapporterEvenements` (port de mesure `MesureEvenements`, SQL paramétré sur `valeurs ->> :champ`, portée du
  tenant et des installations de l'utilisateur), route `GET /api/v1/evenements/rapport` sous `evenement.lire`.
- Client : écran UI-69 `/analytique/evenements` (`PageRapportEvenements`, `TableauRepartition`, `TableauDetailRapport`), aide
  contextuelle, textes fr-CA et en-CA.
- Tests : application, intégration PostgreSQL (`RapportEvenementsControllerTest`), client (page avec axe-core, passerelle,
  règles), E2E `st19-evenements` et `ecrans`, BDD `02-indicateurs` (2 scénarios). Plan JMeter `perf/plans/st19.jmx` ; ligne SLO.
- Reste : alerte sur complication (règle d'alerte configurable du tenant) et mortalité rattachée au décès du patient (Q-13).
