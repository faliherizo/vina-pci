# MT-10 — Console de la plateforme : modules, offres, facturation

## Contexte (17 novembre 2026)
La console de la plateforme (MT-01, MT-01 bis) inscrit, suspend, réactive et détruit les tenants. Elle ne permet ni de choisir les
modules d'un tenant, ni de borner ses licences, ni de le facturer : tout tenant dispose de tous les modules. Le devis demande de
détailler des licences nommées ou concurrentes et des paliers additionnels (DV-p.8, C-08) ; l'éditeur doit facturer chaque tenant de la
plateforme multi-tenant (EFT-008).

Décisions de l'éditeur (17 novembre 2026) : facturation par **abonnement à une offre** (modules inclus, quota de licences nommées) plus
les **licences actives au-delà du quota** et les **modules optionnels** ; la plateforme calcule une **préfacture** par période, validée
par l'opérateur et exportée vers le logiciel comptable, qui émet la facture officielle.

## Découpage
| Story | Contenu | Dépend de |
|---|---|---|
| **MT-10 a** | Modules activables par tenant ; refus côté serveur des fonctions d'un module désactivé | — |
| MT-10 b | Offres (modules inclus, quota de licences nommées, modules optionnels) ; attribution d'une offre à un tenant ; quota appliqué | MT-10 a |
| MT-10 c | Grille tarifaire, relevé d'utilisation, préfacture par période (taxes paramétrables), validation, export CSV/XLSX | MT-10 b |

# MT-10 a — Modules activables par tenant

## Récit
En tant qu'opératrice de la plateforme, je veux activer ou désactiver les modules fonctionnels d'un tenant, afin de ne lui ouvrir que
les fonctions souscrites, sans toucher à ses données.

## Règles vérifiables
1. **Catalogue des modules issu du code** : un module est un contexte métier qui déclare des permissions (`ReglesAcces<Module>`) ; son
   code est celui de son paquet. Aucune liste de modules n'est écrite à la main.
2. **Socle et dépendances = données de configuration** (`pci.modules.socle`, `pci.modules.dependances`) : un module du socle n'est
   jamais désactivable ; un module ne reste actif que si ses dépendances le sont.
3. **Refus côté serveur** : à chaque requête d'un tenant, les permissions d'un module désactivé sont retirées des permissions résolues
   (MT-07) : ses routes répondent 403, ses menus disparaissent, aucun cache côté client n'y donne accès.
4. **Données conservées** : désactiver puis réactiver un module rend les données intactes ; seul l'accès change.
5. Par défaut, tous les modules sont actifs (aucun tenant existant ne perd de fonction).
6. Portée plateforme seulement (`plateforme.locataires.lire` pour consulter, `plateforme.locataires.administrer` pour modifier) ;
   l'état est porté par le registre des tenants (seule table de la portée plateforme, ADR 0011).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** la fiche d'un tenant dans la console, **alors** chaque module est listé avec son état ; ceux du socle sont marqués non désactivables. |
| CA-2 | **Étant donné** un module désactivé pour un tenant, **lorsque** un utilisateur de ce tenant appelle une de ses routes, **alors** l'API répond 403 et le menu ne propose plus le module. |
| CA-3 | **Étant donné** le module réactivé, **alors** l'accès et les données reviennent à l'identique. |
| CA-4 | **Étant donné** une demande désactivant un module du socle, un module inconnu ou une dépendance encore requise, **alors** elle est refusée sur le champ `inactifs` avec un code stable. |
| CA-5 | **Étant donné** un jeton de tenant, **alors** la gestion des modules lui est refusée. |

## Conception
- `commun` : `CatalogueModules` (permissions → module, d'après les `ReglesAcces`), port `ModulesInactifs` ; `ConvertisseurJeton`
  retire les permissions des modules inactifs (portée tenant et portée par installation).
- `locataire` : agrégat `ModulesLocataire` (modules désactivés), colonne `modules_inactifs TEXT[]` du registre, commande
  `DefinirModulesLocataire`, requête `LireModulesLocataire`, port `ModulesConnus` (catalogue + socle + dépendances), adaptateur
  `ModulesInactifsAdaptateur` (lecture dans la portée du tenant, comme le contrôle du tenant actif).
- API : `GET` / `POST /api/v1/plateforme/locataires/{id}/modules`.
- Client : section « Modules » de la fiche du tenant (UI-54), libellés traduits par code de module.
- Persistance en `JdbcClient` : la colonne appartient au registre des tenants, déjà servi ainsi (MT-01, MT-09 b) ; ADR 0009 vise les
  nouveaux agrégats en tables propres.

## Tests
Unitaires (agrégat, validation, filtrage du convertisseur), contrat de port (doublure et PostgreSQL), intégration API (403 après
désactivation, menu de session sans le module, réactivation), E2E `mt10a-modules` (JSON), JMeter `mt10a` (CSV).

## Bilan MT-10 a (17 novembre 2026)
- `commun` : `CatalogueModules` (module = paquet des `ReglesAcces`, permission partagée refusée au démarrage), `FiltreModules`,
  port `ModulesInactifs` ; `ConvertisseurJeton` retire les permissions des modules désactivés (impact GitNexus CRITIQUE : un seul
  point d'application, identité sans module désactivé ; suite backend complète verte).
- `locataire` : `CodeModule`, `ModulesLocataire`, `PolitiqueActivationModules` (socle, inconnus, dépendances rapportés ensemble),
  commande et requête, colonne `modules_inactifs` (changeset `locataire:005-modules`), `GET`/`POST /api/v1/plateforme/locataires/{id}/modules`.
- Configuration : `pci.modules.socle` (identite, patient, referentiel, organisation, audit, configuration, portabilite, retention,
  incident) et `pci.modules.dependances` (alerte, eclosion, transmission, analytique → surveillance ; laboratoire, parcours → integration).
- Client : section « Modules » de la fiche du tenant et modale (UI-54) ; libellés des 21 modules fr/en.
- Portes : backend `verify` vert (2 219 tests) ; frontend `verifier` vert (642 tests, 100 % des lignes) ; E2E `mt10a-modules` vert à
  390, 768 et 1280 dans la suite complète.
- Suite E2E complète (17 novembre, base neuve) : 480/488. Corrigé : les dates « du jour » des tests étaient calculées en UTC alors que
  l'API juge dans le fuseau de la plateforme (ST-06 refusé le soir) ; une fonction commune `joursAvant` (fuseau America/Toronto)
  remplace quatre copies. Les autres échecs sont des délais dépassés, la machine étant saturée par un autre projet (charge ≈ 180) :
  **à relancer** quand le poste est libre.
- Non exécutés (cadence) : PIT/Stryker, tir JMeter `plans/mt10a.jmx`.
