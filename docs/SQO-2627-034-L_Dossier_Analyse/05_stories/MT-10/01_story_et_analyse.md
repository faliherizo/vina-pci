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

# MT-10 b — Offres et quotas de licences

## Récit
En tant qu'opératrice de la plateforme, je veux définir des offres (modules inclus, modules optionnels, licences nommées) et en
attribuer une à chaque tenant, afin que ses fonctions et son nombre d'utilisateurs correspondent à ce qu'il a souscrit.

## Validation au regard du besoin
- DV-p.8 et C-08 demandent de détailler des **licences nommées ou concurrentes** et des **paliers additionnels** : l'offre porte un
  quota de licences nommées (palier de base) et un plafond facultatif ; le dépassement du quota, sans plafond, est permis et facturé
  (MT-10 c). Les licences **concurrentes** (sessions simultanées) exigent la connexion OIDC (MT-02) : hors portée, consigné ici.
- Hypothèse de travail, sans réponse du client : **licence nommée = utilisateur actif du tenant** (MT-07) ; un utilisateur désactivé
  libère sa licence.

## Règles vérifiables
1. **Offre = donnée de la plateforme** : code unique, nom, modules inclus, modules optionnels, licences incluses, plafond facultatif.
   Aucune offre n'est écrite dans le code ; aucune n'est versionnée hors du contexte `demo`.
2. **Composition valide** : modules connus et hors socle (le socle est toujours compris) ; aucun module à la fois inclus et optionnel ;
   les dépendances d'un module inclus sont incluses ou au socle ; celles d'un module optionnel sont dans l'offre ou au socle.
   Licences incluses ≥ 0 ; plafond, s'il existe, ≥ licences incluses.
3. **Attribution** d'une offre à un tenant : tout module hors socle et hors modules inclus est désactivé (les optionnels démarrent
   désactivés) ; refusée si les licences actives du tenant dépassent le plafond de l'offre (`locataire.offre.plafond-depasse`).
4. **Accès borné par l'offre** : un tenant doté d'une offre ne peut activer (MT-10 a) que le socle, les modules inclus et les modules
   optionnels de son offre (`locataire.module-hors-offre`) ; désactiver un module inclus reste permis.
5. **Plafond appliqué** : l'inscription ou la réactivation d'un utilisateur qui porterait les licences actives au-delà du plafond est
   refusée (409 `identite.licences.plafond-atteint`). Sans plafond, aucune limite ; sans offre, comportement de MT-10 a.
6. La **composition** d'une offre attribuée n'est plus modifiable (`locataire.offre.en-usage`) : on crée une nouvelle offre et on
   l'attribue. Son nom, son quota et son plafond le restent, avec effet immédiat (un plafond abaissé ne retire aucun utilisateur).
7. Permissions : `plateforme.offres.lire` et `plateforme.offres.administrer` pour le catalogue ; l'attribution exige
   `plateforme.locataires.administrer`. Toute route refusée à un jeton de tenant.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** la console, **lorsque** l'opératrice crée une offre valide, **alors** elle est listée avec ses modules et ses licences. |
| CA-2 | **Étant donné** une composition contraire à la règle 2, **alors** la demande est refusée sur le champ fautif avec un code stable. |
| CA-3 | **Étant donné** une offre attribuée à un tenant, **alors** les modules hors offre sont désactivés, un optionnel peut être activé et un module hors offre ne peut pas l'être. |
| CA-4 | **Étant donné** un tenant au plafond de son offre, **lorsque** son administrateur inscrit ou réactive un utilisateur, **alors** l'API répond 409 `identite.licences.plafond-atteint`. |
| CA-5 | **Étant donné** la fiche d'un tenant, **alors** elle affiche son offre, ses licences actives, incluses et le plafond. |
| CA-6 | **Étant donné** un jeton de tenant, **alors** le catalogue des offres et l'attribution lui sont refusés (403). |

## Conception ([ADR 0020](../../../adr/0020-catalogue-commercial-de-la-plateforme.md))
- Schéma `plateforme` (données de l'éditeur, aucune donnée de tenant), table `plateforme.offre`, Spring Data JPA (`OffreJpa`,
  `OffreDepot`) ; colonne `offre_id` du registre des tenants.
- `locataire` : `Offre` (agrégat), `CodeOffre`, `NomOffre`, `QuotaLicences`, `CompositionOffre` ; politique
  `PolitiqueActivationModules` étendue (composition, accès borné) ; commandes `CreerOffre`, `ModifierOffre`, `AttribuerOffre` ;
  requêtes `ListerOffres`, `LireAbonnement`.
- Ports communs : `PlafondLicences` (publié par `locataire`, lu dans la portée du tenant) et `LicencesActives` (publié par
  `identite`, décompte des utilisateurs actifs) ; `identite` contrôle le plafond à l'inscription et à la réactivation.
- API : `GET`/`POST /api/v1/plateforme/offres`, `POST /api/v1/plateforme/offres/{id}`, `GET /api/v1/plateforme/modules`,
  `GET`/`POST /api/v1/plateforme/locataires/{id}/abonnement`.
- Client : page « Offres » de la console (UI-55), section « Abonnement » de la fiche du tenant et modale d'attribution (UI-56).

## Tests
Unitaires (offre, composition, quota, politique), contrat de port (doublure et PostgreSQL), intégration API (création, refus de
composition, attribution et modules, plafond à l'inscription et à la réactivation, 403 en jeton de tenant), inspection du catalogue
PostgreSQL (schéma `plateforme`), E2E `mt10b-offres` (JSON), JMeter `mt10b` (CSV).


## Bilan MT-10 b (18 novembre 2026)
- `locataire` : `Offre`, `CodeOffre`, `NomOffre`, `QuotaLicences`, `CompositionOffre`, `DefinitionOffre` ; `ModulesLocataire` porte l'offre
  souscrite ; `PolitiqueActivationModules` vérifie la composition et borne l'activation par l'offre ; commandes `CreerOffre`,
  `ModifierOffre`, `AttribuerOffre` ; requêtes `ListerOffres`, `LireAbonnement`, `ListerModulesConnus`.
- `identite` : `PolitiqueLicences` ; inscription et réactivation refusées au plafond (port commun `PlafondLicences`) ; décompte publié
  par `LicencesActives`.
- Base : changeset `locataire:006-offres` (schéma `plateforme`, `plateforme.offre`, politique `isolation_plateforme`, colonne
  `offre_id` du registre). Inspection du catalogue étendue ; règle ArchUnit 9 étendue à une liste nominative d'identifiants de l'éditeur
  (ADR 0020).
- Convention du projet retenue : modifications en `POST` (aucun `PUT` dans l'API). Ajout de `GET /api/v1/plateforme/modules`, nécessaire
  à la modale de l'offre.
- Permissions `plateforme.offres.lire` et `plateforme.offres.administrer` ajoutées au profil de démonstration « Opérateur de la
  plateforme » et au jeton par défaut de `jeton-dev.sh --plateforme`.
- Portes : backend `verify` vert (2 303 tests, couverture globale et par classe tenue, OpenAPI régénéré) ; frontend `verifier` vert
  (665 tests, 100 % des lignes) ; E2E `mt10b-offres` (3 scénarios), `mt10a-modules` et `mt01bis-console` verts aux 4 largeurs.
- Machine saturée pendant le tir (charge ≈ 200) : les E2E ciblés ne passent qu'en série (`--workers=1 --timeout=120000`) ; en parallèle,
  l'analyse axe dépasse 30 s.
- Non exécutés (cadence) : suite E2E complète, PIT/Stryker, tir JMeter `plans/mt10b.jmx`.

# MT-10 c — Préfacturation des tenants

## Récit
En tant qu'opératrice de la plateforme, je veux calculer chaque mois la préfacture de chaque tenant d'après son offre et son
utilisation, la valider puis l'exporter vers le logiciel comptable, afin que l'éditeur facture sans ressaisie.

## Validation au regard du besoin
- Décision de l'éditeur (17 novembre 2026) : **préfacture** seulement ; la facture officielle (numérotation, paiements) reste dans le
  logiciel comptable. Le contrat SQO (jalons 15/30/30/25 %) n'est pas la base de calcul.
- Hypothèses de travail, sans réponse du client ni du comptable : période **mensuelle** (`AAAA-MM`) ; utilisation **relevée au calcul**
  (licences actives et modules optionnels actifs à cet instant, sans prorata) ; dollars canadiens, arrondi au cent ; taxes
  **paramétrables** (aucune valeur dans le code : TPS et TVQ sont saisies dans la console).

## Règles vérifiables
1. **Tarifs = données de l'offre** : prix de l'abonnement par période, prix d'une licence en sus du quota, prix de chaque module
   optionnel. Montants ≥ 0, au plus deux décimales. Modifiables à tout moment ; une préfacture validée n'en est jamais affectée.
2. **Taxes = données de la plateforme** : code, libellé, taux (0 à 100 %, au plus trois décimales), ordre d'affichage, active ou non.
   Chaque taxe active s'applique au sous-total, arrondie au cent (demi supérieur).
3. **Calcul d'une période** : pour chaque tenant actif doté d'une offre, une préfacture en **brouillon** : ligne d'abonnement, ligne de
   licences en sus (actives − incluses, si positif), une ligne par module optionnel actif ; sous-total, taxes, total. Un tenant sans
   offre n'est pas préfacturé. Recalculer remplace les brouillons de la période ; une préfacture **validée** n'est jamais recalculée.
4. **Validation** par l'opératrice : la préfacture devient immuable (`locataire.prefacture.deja-validee` sinon).
5. **Export** des préfactures validées d'une période en CSV ou XLSX : une ligne par ligne de préfacture (tenant, période, libellé,
   quantité, prix unitaire, montant) puis taxes et total ; aucun renseignement de santé, aucun utilisateur nommé.
6. **Conservation** : la préfacture garde le code et le nom du tenant et survit à la destruction de ses données (MT-09 b) — pièce
   comptable de l'éditeur, non donnée du tenant.
7. Permissions : `plateforme.facturation.lire` (consulter, exporter) et `plateforme.facturation.administrer` (tarifs, taxes, calcul,
   validation). Toute route refusée à un jeton de tenant.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** une offre tarifée, un tenant qui l'a souscrite avec des licences en sus et un module optionnel actif, **lorsque** l'opératrice calcule la période, **alors** sa préfacture porte les trois sortes de lignes, les taxes actives et le total exact au cent. |
| CA-2 | **Étant donné** une préfacture en brouillon, **lorsque** l'utilisation change puis qu'on recalcule, **alors** le brouillon est remplacé ; une préfacture validée reste inchangée. |
| CA-3 | **Étant donné** une préfacture validée, **alors** sa revalidation est refusée et elle figure dans l'export CSV et XLSX de la période. |
| CA-4 | **Étant donné** un tarif ou un taux invalide, **alors** la demande est refusée sur le champ fautif avec un code stable. |
| CA-5 | **Étant donné** un jeton de tenant, **alors** toute route de facturation lui est refusée (403). |

## Conception ([ADR 0021](../../../adr/0021-prefacturation-des-tenants.md))
- `locataire` : objets valeur `Montant`, `Taux`, `Periode`, `TarifOffre` (dans l'offre), agrégats `Taxe` et `Prefacture` (lignes,
  sous-total, taxes, total, statut), service de domaine `CalculPrefacture` (pur, testé à 100 %).
- Schéma `plateforme` (ADR 0020) : colonnes de tarif de `plateforme.offre`, tables `plateforme.taxe` et `plateforme.prefacture`
  (référence au tenant `locataire_facture`, sans clé étrangère ni `locataire_id` : la pièce survit à la destruction).
- Utilisation relevée par les ports existants : `ModulesLocataireRepository` (modules actifs, offre) et `LicencesActives` ;
  tenants actifs par `RepertoireLocatairesActifs`.
- Export : adaptateurs CSV et XLSX (Apache POI, ADR de ST-08).
- API : `POST /api/v1/plateforme/offres/{id}/tarif`, `GET`/`POST /api/v1/plateforme/taxes`, `POST /api/v1/plateforme/taxes/{id}`,
  `GET /api/v1/plateforme/prefactures?periode=`, `POST /api/v1/plateforme/prefactures/calcul`,
  `POST /api/v1/plateforme/prefactures/{id}/validation`, `GET /api/v1/plateforme/prefactures/export?periode=&format=`.
- Client : page « Facturation » de la console (UI-57 : période, calcul, préfactures, validation, export), taxes (UI-58), tarif dans la
  modale de l'offre.

## Tests
Unitaires (montants, arrondis, taxes, calcul, immuabilité), contrats de port (doublure et PostgreSQL), intégration API (calcul,
recalcul, validation, export, refus), inspection du catalogue (`plateforme.*`), E2E `mt10c-facturation` (JSON), JMeter `mt10c` (CSV).

## Bilan MT-10 c (18 novembre 2026)
- `locataire` : `Montant`, `Taux`, `Periode`, `TarifOffre` (porté par l'offre, prix de module limité aux optionnels), `Taxe`,
  `Prefacture` (brouillon recalculable, validée figée : `PrefactureFigee`), service pur `CalculPrefacture` ; commandes tarif, taxes,
  calcul de période (tous les tenants actifs dotés d'une offre, par pages de 100), validation ; requêtes taxes, préfactures, export.
- Schéma `plateforme` : colonnes de tarif de l'offre, tables `taxe` et `prefacture` (RLS forcée, portée plateforme seulement ;
  `locataire_facture` sans `locataire_id` : pièce conservée après destruction, ADR 0021) ; changeset `locataire:007-facturation`.
- Exports CSV (formules neutralisées) et XLSX (Apache POI), en-têtes et natures traduits ; seules les préfactures validées sont exportées.
- Permissions `plateforme.facturation.lire` / `.administrer` ; règle ArchUnit 9 : `TaxeId` et `PrefactureId` ajoutés à la liste
  nominative des identifiants de l'éditeur.
- Client : page « Facturation des tenants » (UI-57 : taxes, calcul, préfactures, validation confirmée, export) et tarif d'une offre (UI-58).
- Portes (18 novembre 2026) : backend `verify` vert (2 404 tests, couverture globale, par classe et 100 % domaine tenues, OpenAPI
  régénéré) ; frontend `verifier` vert (682 tests, 100 % des lignes, seuils par fichier tenus) ; **suite E2E complète sur base neuve :
  516/516** aux 4 largeurs (premier passage 512/516 : un sélecteur ambigu du scénario MT-10 c, corrigé et rejoué 8/8).
- Non exécutés (cadence) : PIT/Stryker, tirs JMeter.
