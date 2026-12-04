# ST-36 — Ventilations : mission de l'installation (tranche d'âge, unité, clientèle : ST-36 b)

| Épopée | Modules | Exigences |
|---|---|---|
| Rapports et indicateurs | `analytique` (axe, stratégie, vue), `organisation` (ports publiés lus : inchangé), client (`analytique`) | A.1.5, A.7.2 ; addenda 03, C-68 / C-69 / Q-76 |

## Récit
En tant que gestionnaire ou conseillère en PCI, je veux ventiler un taux par **regroupement configurable** (mission de l'installation,
tranche d'âge, unité, clientèle), afin de comparer des populations comparables (CH entre eux, CHSLD entre eux, pédiatrie, néonatologie)
plutôt que des installations hétérogènes.

## Validation au regard du besoin
- **C-68 / C-69 / Q-76 (addenda 03)** : taux par regroupements configurables — tranche d'âge, unité ou secteur, **installation ou
  mission** (CH, CHSLD), spécialité ou service, type de soins, clientèle (pédiatrie, néonatologie)
  ([analyse](../../reponses/06_analyse_addenda_03.md)). Axes livrés avant ST-36 : installation (ST-08), spécialité, médecin, période
  financière (ST-16 b), chirurgien et type de chirurgie (ST-21), pathogène (ST-24).
- **Mission** : en droit québécois (LSSSS), une installation est le lieu où un établissement exerce **une mission** (CH, CHSLD, CLSC,
  CR…). La réponse Q-76 la met au même niveau que l'installation (« installation ou mission »). La plateforme porte déjà cette donnée :
  le **type d'installation**, valeur d'un catalogue que le tenant **désigne** (MT-04 ; `organisation.parametre_organisation`,
  `TypesInstallation`), attribué à chaque installation. Aucune nouvelle liste : la mission est le type d'installation du tenant
  (ADR 0005). Le jeu de démonstration porte déjà `CH`, `CHSLD`, `MDAA`.
- **Tranche d'âge, unité, clientèle** : ces trois axes sont des attributs du **séjour** (âge à l'admission, ST-20 ; unité des
  mouvements ; clientèle de l'unité). Leurs numérateurs et leurs patients-jours ne peuvent être produits que par le module `parcours`,
  propriétaire des séjours, par son port publié `VentilationSejours` (ADR 0027) — aucun autre module ne lit ses tables (règle 5). Le
  module `parcours` étant réservé à ST-34, menée en parallèle, ces trois axes sont **reportés à ST-36 b** (conception ci-dessous), sans
  rien figer d'ici là.

## Hypothèses
| ID | Hypothèse |
|---|---|
| H-1 | La ventilation par mission porte sur l'**installation demandée** ou, sans installation, sur **toutes les installations de la portée de lecture** (MT-07) : c'est le seul axe qui regroupe des installations. |
| H-2 | Le taux d'une mission = somme des numérateurs / somme des dénominateurs de ses installations (taux poolé), multiplié ; le dénominateur est celui de l'indicateur (patients-jours ou exposition), calculé installation par installation par la règle de ST-08. |
| H-3 | Une installation sans type, ou dont le type n'est plus une valeur du catalogue désigné, n'a **pas de mission** : ses cas sont « non attribués », ses patients-jours restent dans le taux global (règle 10 de ST-16 b). |
| H-4 | Une installation est retenue qu'elle soit active ou non à la fin de la période (une installation fermée garde ses cas et ses patients-jours passés). |
| H-5 | Les cas sans installation ne sont pas comptés : le taux global par mission porte sur un ensemble explicite d'installations, comme le taux d'une installation (ST-08). |

## Décision de conception
- **Extension par ajout (OCP)** : `AttributionVentilationGestionnaire` accueille une table de **stratégies autonomes** par axe
  (`Map<AxeVentilation, Strategie>`, interface fonctionnelle `ventiler`). `CalculerIndicateurVentileGestionnaire` délègue à la stratégie
  de l'axe demandé si elle existe, sinon garde les attributions de ST-16 b, ST-21 et ST-24, inchangées. Un nouvel axe (ST-36 b)
  s'ajoute par une valeur de `AxeVentilation`, une stratégie et une entrée de la configuration, sans modifier l'aiguillage.
- **Mission** : `VentilationParMissionGestionnaire` lit les installations du tenant (`InstallationLecture.lister`, borné à 200) et les
  types du catalogue désigné (`TypesInstallation`), garde celles de la portée, calcule le taux de chaque installation par
  `CalculerIndicateurGestionnaire` (mêmes règles de numérateur, de dénominateur et de portée que ST-08) et regroupe par mission
  (`VentilationTaux`, domaine).
- **Taux global sans installation** : `ResultatIndicateurVue.installationId` devient facultatif (vide : toute la portée) ; la réponse
  `ResultatIndicateurReponse.installationId` est alors nulle. Les autres axes exigent toujours une installation.
- Options écartées : (a) une mission figée dans le code (`CH`, `CHSLD`) — contraire à l'ADR 0005 ; (b) un nouveau catalogue « mission »
  distinct du type d'installation — doublon de MT-04 ; (c) une route distincte pour la mission — l'axe s'insère dans la route et
  l'écran existants, croisement par période (ST-27) compris ; (d) lire les tables du parcours depuis l'analytique pour les trois autres
  axes — viole l'isolation des modules. Aucun ADR : la décision structurante (désignation de catalogue, ADR 0005 ; ventilation par
  attribution, ADR 0027) existe déjà ; ST-36 en est une application.

## Règles vérifiables
| ID | Règle | Test |
|---|---|---|
| R-1 | L'axe `MISSION` ventile le taux par **type d'installation** du catalogue désigné : une ligne par mission (clé = identifiant du type, code et libellés du catalogue), taux poolé (H-2). | `VentilationMissionAnalytiqueTest.doitRegrouperLesInstallationsParMissionEtPoolerLeTaux`, `doitNommerLaMissionParLeCatalogueDuTenant` ; `AnalytiqueControllerTest.doitVentilerParMissionSurToutesLesInstallationsDeLaPortee` |
| R-2 | Sans installation demandée, toutes les installations de la **portée de lecture** sont retenues ; une installation hors portée n'est jamais comptée ; avec une installation, elle seule (404 si hors portée). | `VentilationMissionAnalytiqueTest.doitNeRetenirQueLesInstallationsDeLaPortee`, `doitSeLimiterALInstallationDemandee`, `doitRefuserUneInstallationHorsPortee` |
| R-3 | Les cas d'une installation **sans mission** (sans type, ou type absent du catalogue) sont non attribués ; ses patients-jours restent au global (H-3). | `VentilationMissionAnalytiqueTest.doitCompterNonAttribuesLesCasDUneInstallationSansMission` |
| R-4 | Le taux global porte sur l'ensemble retenu, **sans installation** désignée quand la portée entière est demandée. | `VentilationMissionAnalytiqueTest.doitRegrouperLesInstallationsParMissionEtPoolerLeTaux` (global) ; `AnalytiqueControllerTest.doitVentilerParMissionSurToutesLesInstallationsDeLaPortee` (`installationId` nul) |
| R-5 | Aucune installation retenue → 404 ; indicateur inconnu → 404 ; période invalide → 400 (règles de ST-08). | `VentilationMissionAnalytiqueTest.doitRefuserSansAucuneInstallationRetenue`, `doitRendreVideUnIndicateurInconnu`, `doitValiderLaPeriode` |
| R-6 | Les axes existants exigent toujours une installation et sont inchangés ; seul l'axe `MISSION` est délégué à sa stratégie. | Suites existantes `VentilationAnalytiqueTest`, `VentilationInterventionsAnalytiqueTest`, `VentilationPathogenesAnalytiqueTest`, `VentilationParPeriodeTest` ; `VentilationMissionAnalytiqueTest.doitSeCroiserAvecLesPeriodesFinancieres` |
| R-7 | Une liste d'installations qui atteint la borne du référentiel (200) peut être tronquée : la ventilation par mission est refusée (422) plutôt que rendue partielle sans le dire. | `VentilationMissionAnalytiqueTest.doitRefuserUneListeDInstallationsQuiAtteintLaBorneDuReferentiel` |
| R-8 | Isolation (CA-T) : un autre tenant, ou une portée qui exclut l'installation, n'obtient aucune installation ni aucun type du tenant (404). | `AnalytiqueControllerTest.doitRespecterLaPorteeEtLeTenant` (axe `MISSION`, autre tenant et portée limitée) ; RLS des ports `InstallationLecture` et `TypesInstallation` (adaptateurs de l'organisation, inchangés) |
| R-9 | Interface : l'axe « Mission de l'installation » est proposé ; l'option vide du champ installation se lit « Aucune — toute ma portée (axe Mission seulement) » ; le taux global sans installation affiche « Toute ma portée » et ne propose pas d'export (l'export exige une installation) ; fr-CA / en-CA ; WCAG 2.2 AA. | `PageRapports.test.tsx` (« ventile par mission sur toute la portée », axe-core) ; parité i18n ; E2E `st36-ventilation-mission.spec.ts` (non exécuté) |

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** Hull (CH) et Gatineau (CHSLD) dans la portée, **lorsque** je ventile un indicateur par mission sans choisir d'installation, **alors** j'obtiens une ligne CH et une ligne CHSLD, chacune avec ses cas, ses patients-jours et son taux, et un taux global sur les deux installations. |
| CA-2 | **Étant donné** une installation sans type, **alors** ses cas sont non attribués et ses patients-jours comptent au global. |
| CA-3 | **Étant donné** une portée limitée à Hull, **alors** Gatineau n'est jamais compté. |
| CA-T | Les installations et les types d'un autre tenant ne sont jamais lus (ports publiés filtrés par tenant, RLS). |

## Conception
- `analytique.domaine.valeur.AxeVentilation.MISSION`.
- `analytique.application.commande.gestionnaire.AttributionVentilationGestionnaire` : quatrième composante `autonomes`
  (`Map<AxeVentilation, StrategieVentilation>`) et méthode `autonome(axe)` ; table remplie par `ConfigurationAnalytique` ; interface
  `analytique.application.port.StrategieVentilation` (contrat de lecture, hors du paquet des commandes).
- `analytique.application.requete.gestionnaire.VentilationParMissionGestionnaire` (stratégie) ; `CalculerIndicateurVentileGestionnaire`
  délègue avant d'exiger l'installation.
- `ResultatIndicateurVue.installationId` : `Optional<UUID>` ; `ExporterResultatGestionnaire` et les attributions de ST-16 b gardent
  l'installation du taux calculé.
- API : route inchangée `GET /api/v1/analytique/indicateurs/{id}/resultat/ventilation?axe=MISSION[&installationId]` ; aucune route
  nouvelle (pas de règle d'accès ni d'entrée de matrice nouvelles ; la permission reste `analytique.lire`) ; lignes SLO des routes
  `…/ventilation` et `…/ventilation/periodes` complétées du coût de l'axe `MISSION` (un taux ST-08 par installation, au plus 199) ;
  `ResultatIndicateurReponse.installationId` peut être nul (contrat OpenAPI inchangé : le champ n'y est pas marqué requis).
- Message serveur `analytique.ventilation.trop-d-installations` (fr-CA, en-CA).
- Client : `AxeVentilation` += `MISSION` ; champ installation du taux à option vide « Aucune — toute ma portée (axe Mission seulement) » ; `ResultatIndicateur` sans
  installation ; maquette **UI-83**.

## ST-36 b — conception des axes reportés (à mener après la fusion de ST-34)
- `parcours` : `AxeSejourVue` += `UNITE` (unité du mouvement, patients-jours par unité selon la convention intra-journalière de Q-68)
  et `AGE` (âge à l'admission, ST-20) ; `VentilationSejours` inchangé dans sa forme, SQL portable (ADR 0039).
- `organisation` : clientèle de l'unité = valeur d'un catalogue désigné (`organisation.clientele`), comme le type d'installation.
- `analytique` : stratégies `UNITE`, `CLIENTELE` (regroupement des lignes `UNITE` par clientèle) et `TRANCHE_AGE` (regroupement des
  lignes `AGE` par **bornes définies par le tenant**, paramètre analytique) ajoutées à la liste des stratégies autonomes.

## Sécurité (OWASP API 2023)
| Risque | Traitement |
|---|---|
| API1 (BOLA) | Tenant du jeton ; installations et types lus par les ports publiés de l'organisation, filtrés par tenant (RLS forcée) ; autre tenant → 404 (R-8). |
| API2 (authentification) | Inchangée : jeton exigé, route existante. |
| API3 (propriétés) | Réponse sans renseignement personnel : codes, libellés du catalogue, comptes agrégés. |
| API4 (ressources) | Au plus 199 installations par calcul (422 au-delà, R-7), un taux ST-08 par installation ; période ≤ 366 jours. |
| API5 (fonctions) | Permission `analytique.lire` et portée de lecture (MT-07) appliquée avant tout calcul ; installation hors portée → 404. |
| API6, API7, API10 | Sans objet : aucun flux métier sensible, aucune URL sortante, aucune API tierce consommée. |
| API8 (configuration) | Aucun paramètre nouveau ; erreurs RFC 9457 sans détail interne. |
| API9 (inventaire) | Route existante, OpenAPI inchangé. |
| Injection | Aucun SQL nouveau : lectures par les ports publiés et les agrégats existants. |

## Hors périmètre
- Axes tranche d'âge, unité, clientèle (ST-36 b, ci-dessus) ; type de soins (non défini par Q-76).
- Export du taux ventilé (l'export reste celui du taux global d'une installation, ST-16 b').

## Statut
**Partiellement réalisée** le 4 décembre 2026 sur `feature/st36-axes-ventilation` : axe **mission** livré ; axes tranche d'âge, unité
et clientèle reportés à **ST-36 b** (module `parcours` réservé à ST-34 pendant cette story).

| Porte | Résultat |
|---|---|
| Serveur, tests ciblés (tests `analytique`, `ArchitectureTest`, `ResidenceTest`, `ConventionsTestsTest`, `PortabiliteSgbdTest`, `MessagesPariteTest`, `ContratApiDocumentationTest`) | 274 tests, 0 échec ; Checkstyle : 0 ; `openapi.json` inchangé |
| JaCoCo (classes touchées, sur ce périmètre) | `VentilationParMissionGestionnaire` 49/49 lignes, 6/6 branches ; `CalculerIndicateurVentileGestionnaire` 46/46, 12/12 ; `CalculerIndicateurGestionnaire`, `ExporterResultatGestionnaire`, `AttributionVentilationGestionnaire`, `AnalytiqueMappeur`, `ConfigurationAnalytique`, `AxeVentilation`, `VentilationImpossible` : 100 % des lignes |
| Client (`eslint src`, `tsc`, `vitest` sur `analytique` et `commun/i18n`) | 0 erreur ; 67 tests, 0 échec ; fichiers touchés à 100 % des lignes |
| E2E (`tsc`, `eslint` de `st36-ventilation-mission.spec.ts`) | 0 erreur |
| E2E `st36-ventilation-mission`, `ecrans`, suite complète, `mvn verify` complet, PIT, Stryker, JMeter | **Non exécutés** (poste partagé ; base locale partagée avec une autre story) |

Revue `gardien-architecture` : constats corrigés (CA-T testé, interface `StrategieVentilation` déplacée dans `application.port`, borne
de 200 installations refusée, lignes SLO, glossaire, grille OWASP, AAA). Restent ouverts : suite de contrat des ports
`InstallationLecture` / `TypesInstallation` (ports de l'organisation, sans contrat existant), état « mission, toute la portée » non
déclaré dans `e2e/donnees/ecrans.json`, tri des lignes par identifiant du type (et non par code).
