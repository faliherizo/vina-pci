# Maquettes UI — plateforme PCI Santé Québec Outaouais

## Objectif et portée

Ce dossier propose une architecture d’écrans web pour matérialiser le catalogue des exigences fonctionnelles `EF-001` à `EF-022` du document `02_exigences/01_exigences_fonctionnelles.md`. Les maquettes sont des supports de discussion et de validation; elles ne constituent ni un engagement fournisseur, ni une spécification clinique finale.

- **30 écrans web** en SVG éditable et PNG de prévisualisation.
- Navigation latérale regroupée par domaine fonctionnel.
- Données d’exemple entièrement fictives et identifiants patients masqués.
- Les nombres, indicateurs, statuts et intitulés d’actions sont illustratifs.
- Les exigences provenant du devis sont distinguées des exigences déduites dans le catalogue EF.

## Principes de conception

1. Une navigation persistante par domaines PCI, avec menus cohérents et accès selon rôle.
2. Une vue régionale en premier, puis un accès aux détails par installation, unité, surveillance et patient.
3. Séparer les cas candidats, confirmés et en exception; une détection automatique ne vaut pas confirmation clinique.
4. Afficher période, périmètre, provenance, horodatage et définition des indicateurs dans les vues analytiques.
5. Journaliser les consultations, validations, modifications et exports sensibles.
6. Réserver les opérations de configuration aux rôles habilités; proposer une validation avant publication des règles.
7. Prévoir des états de chargement, erreur, données manquantes, doublon potentiel et accès refusé dans la conception détaillée.

## Arborescence des menus proposée

| Menu principal | Pages / sous-menus |
|---|---|
| Vue d’ensemble | Tableau de bord régional |
| Surveillance | Surveillance régionale; Registre des cas; Infections associées aux procédures; Règles et référentiels |
| Patients | Recherche patient et parcours; Alertes porteurs BMR |
| Flux patients | Isolements et transferts |
| Éclosions | Registre et suivi des éclosions |
| Interopérabilité | Flux et exceptions; Échanges SI-SPIN / INSPQ |
| Analytique | Rapports et analyses; Exports Microsoft |
| Administration tenant | Profil tenant; Structure organisationnelle; Référentiels; Règles; Workflows; Menus et tableaux de bord; Utilisateurs et rôles; Intégrations; Notifications; Rapports; Audit |
| Administration plateforme | Provisionnement et cycle de vie des tenants (accès opérateur distinct) |

## Correspondance exigences → écrans

| Exigence | Écrans | Intitulés |
|---|---|---|
| EF-001 | UI-01, UI-02, UI-03 | Tableau de bord régional, Surveillance régionale, Registre des cas |
| EF-002 | UI-02, UI-03 | Surveillance régionale, Registre des cas |
| EF-003 | UI-05 | Infections associées aux procédures |
| EF-004 | UI-01, UI-06 | Tableau de bord régional, Isolements et transferts |
| EF-005 | UI-01, UI-08 | Tableau de bord régional, Gestion des éclosions |
| EF-006 | UI-04, UI-06, UI-07 | Fiche patient et parcours régional, Isolements et transferts, Alertes porteurs de germes multirésistants |
| EF-007 | UI-01, UI-02, UI-05, UI-11 | Tableau de bord régional, Surveillance régionale, Infections associées aux procédures, Rapports et analyses |
| EF-008 | UI-01, UI-05, UI-08, UI-11, UI-12 | Tableau de bord régional, Infections associées aux procédures, Gestion des éclosions, Rapports et analyses, Exports et extractions |
| EF-009 | UI-12 | Exports et extractions |
| EF-010 | UI-10 | Échanges SI-SPIN / INSPQ |
| EF-011 | UI-09, UI-10 | Flux de données et exceptions, Échanges SI-SPIN / INSPQ |
| EF-012 | UI-09 | Flux de données et exceptions |
| EF-013 | UI-09 | Flux de données et exceptions |
| EF-014 | UI-03, UI-07, UI-10, UI-13, UI-14, UI-15 | Registre des cas, Alertes porteurs de germes multirésistants, Échanges SI-SPIN / INSPQ, Règles de surveillance et référentiels, Utilisateurs, rôles et accès, Journal d’audit et sécurité |
| EF-015 | Toutes les maquettes | Toutes les maquettes |
| EF-016 | UI-02, UI-05, UI-11, UI-13 | Surveillance régionale, Infections associées aux procédures, Rapports et analyses, Règles de surveillance et référentiels |
| EF-017 | UI-01, UI-02, UI-06, UI-11, UI-14 | Tableau de bord régional, Surveillance régionale, Isolements et transferts, Rapports et analyses, Utilisateurs, rôles et accès |
| EF-018 | UI-03, UI-04, UI-06, UI-08, UI-09, UI-10, UI-12, UI-15 | Registre des cas, Fiche patient et parcours régional, Isolements et transferts, Gestion des éclosions, Flux de données et exceptions, Échanges SI-SPIN / INSPQ, Exports et extractions, Journal d’audit et sécurité |
| EF-019 | UI-02, UI-03, UI-05, UI-13 | Surveillance régionale, Registre des cas, Infections associées aux procédures, Règles de surveillance et référentiels |
| EF-020 | UI-04, UI-06, UI-07 | Fiche patient et parcours régional, Isolements et transferts, Alertes porteurs de germes multirésistants |
| EF-021 | UI-08 | Gestion des éclosions |
| EF-022 | UI-01, UI-03, UI-14 | Tableau de bord régional, Registre des cas, Utilisateurs, rôles et accès |

## Inventaire des écrans

### UI-01 — Tableau de bord régional

- **Menu :** Vue d’ensemble
- **Exigences :** EF-001, EF-002, EF-004, EF-005, EF-007, EF-008, EF-017, EF-022
- **Intention :** Vue consolidée de la prévention et du contrôle des infections.
- **Contenu principal :** Situation régionale par installation; indicateurs synthétiques; filtres et actions contextuelles.
- **Fichier SVG :** `svg/UI-01_01_tableau_de_bord_regional.svg`
- **Aperçu PNG :** `png/UI-01_01_tableau_de_bord_regional.png`

### UI-02 — Surveillance régionale

- **Menu :** Surveillance
- **Exigences :** EF-001, EF-002, EF-007, EF-016, EF-017, EF-019
- **Intention :** Surveillances nosocomiales et syndromiques par période et territoire.
- **Contenu principal :** Répartition par type de surveillance; indicateurs synthétiques; filtres et actions contextuelles.
- **Fichier SVG :** `svg/UI-02_02_surveillance_regionale.svg`
- **Aperçu PNG :** `png/UI-02_02_surveillance_regionale.png`

### UI-03 — Registre des cas

- **Menu :** Surveillance
- **Exigences :** EF-001, EF-002, EF-014, EF-018, EF-019, EF-022
- **Intention :** Recherche, tri et validation des événements infectieux.
- **Contenu principal :** Cas et événements; indicateurs synthétiques; filtres et actions contextuelles.
- **Fichier SVG :** `svg/UI-03_03_registre_des_cas.svg`
- **Aperçu PNG :** `png/UI-03_03_registre_des_cas.png`

### UI-04 — Fiche patient et parcours régional

- **Menu :** Patients
- **Exigences :** EF-006, EF-018, EF-020
- **Intention :** Chronologie des séjours, résultats et événements liés — accès selon habilitations.
- **Contenu principal :** Chronologie du parcours (données fictives); indicateurs synthétiques; filtres et actions contextuelles.
- **Fichier SVG :** `svg/UI-04_04_fiche_patient_parcours.svg`
- **Aperçu PNG :** `png/UI-04_04_fiche_patient_parcours.png`

### UI-05 — Infections associées aux procédures

- **Menu :** Surveillance
- **Exigences :** EF-003, EF-007, EF-008, EF-016, EF-019
- **Intention :** Suivi des événements liés aux dispositifs et interventions de soins.
- **Contenu principal :** Suivis par type de procédure; indicateurs synthétiques; filtres et actions contextuelles.
- **Fichier SVG :** `svg/UI-05_05_surveillance_procedures.svg`
- **Aperçu PNG :** `png/UI-05_05_surveillance_procedures.png`

### UI-06 — Isolements et transferts

- **Menu :** Flux patients
- **Exigences :** EF-004, EF-006, EF-017, EF-018, EF-020
- **Intention :** Vue régionale des précautions et mouvements en cours d’hospitalisation.
- **Contenu principal :** Mouvements et mesures en cours; indicateurs synthétiques; filtres et actions contextuelles.
- **Fichier SVG :** `svg/UI-06_06_isolements_et_transferts.svg`
- **Aperçu PNG :** `png/UI-06_06_isolements_et_transferts.png`

### UI-07 — Alertes porteurs de germes multirésistants

- **Menu :** Patients
- **Exigences :** EF-006, EF-014, EF-018, EF-020
- **Intention :** Signalement et suivi longitudinal des porteurs dans le réseau.
- **Contenu principal :** Alertes porteurs; indicateurs synthétiques; filtres et actions contextuelles.
- **Fichier SVG :** `svg/UI-07_07_alertes_porteurs_bmr.svg`
- **Aperçu PNG :** `png/UI-07_07_alertes_porteurs_bmr.png`

### UI-08 — Gestion des éclosions

- **Menu :** Éclosions
- **Exigences :** EF-005, EF-008, EF-018, EF-021
- **Intention :** Détection, suivi des cas liés, mesures et clôture des épisodes.
- **Contenu principal :** Registre des éclosions; indicateurs synthétiques; filtres et actions contextuelles.
- **Fichier SVG :** `svg/UI-08_08_gestion_eclosions.svg`
- **Aperçu PNG :** `png/UI-08_08_gestion_eclosions.png`

### UI-09 — Flux de données et exceptions

- **Menu :** Interopérabilité
- **Exigences :** EF-011, EF-012, EF-013, EF-018
- **Intention :** Supervision des réceptions, rapprochements et données mises en quarantaine.
- **Contenu principal :** État des interfaces; indicateurs synthétiques; filtres et actions contextuelles.
- **Fichier SVG :** `svg/UI-09_09_surveillance_flux_et_exceptions.svg`
- **Aperçu PNG :** `png/UI-09_09_surveillance_flux_et_exceptions.png`

### UI-10 — Échanges SI-SPIN / INSPQ

- **Menu :** Interopérabilité
- **Exigences :** EF-010, EF-014, EF-018
- **Intention :** Préparer, contrôler et transmettre les données des surveillances provinciales.
- **Contenu principal :** Historique des transmissions; indicateurs synthétiques; filtres et actions contextuelles.
- **Fichier SVG :** `svg/UI-10_10_echanges_si_spin.svg`
- **Aperçu PNG :** `png/UI-10_10_echanges_si_spin.png`

### UI-11 — Rapports et analyses

- **Menu :** Analytique
- **Exigences :** EF-007, EF-008, EF-016, EF-017
- **Intention :** Courbes épidémiologiques, chronologies et taux par secteur.
- **Contenu principal :** Aperçu — évolution des cas (illustration); indicateurs synthétiques; filtres et actions contextuelles.
- **Fichier SVG :** `svg/UI-11_11_rapports_analytiques.svg`
- **Aperçu PNG :** `png/UI-11_11_rapports_analytiques.png`

### UI-12 — Exports et extractions

- **Menu :** Analytique
- **Exigences :** EF-008, EF-009, EF-014, EF-018
- **Intention :** Extraire les données autorisées vers les outils Microsoft.
- **Contenu principal :** Préparer une extraction; indicateurs synthétiques; filtres et actions contextuelles.
- **Fichier SVG :** `svg/UI-12_12_exports_microsoft.svg`
- **Aperçu PNG :** `png/UI-12_12_exports_microsoft.png`

### UI-13 — Règles de surveillance et référentiels

- **Menu :** Configuration PCI
- **Exigences :** EF-014, EF-016, EF-019
- **Intention :** Paramétrage contrôlé des définitions, seuils et nomenclatures.
- **Contenu principal :** Catalogue des règles; indicateurs synthétiques; filtres et actions contextuelles.
- **Fichier SVG :** `svg/UI-13_13_regles_et_referentiels.svg`
- **Aperçu PNG :** `png/UI-13_13_regles_et_referentiels.png`

### UI-14 — Utilisateurs, rôles et accès

- **Menu :** Administration
- **Exigences :** EF-014, EF-017, EF-018
- **Intention :** Administration des accès PCI et des périmètres d’installation.
- **Contenu principal :** Comptes et habilitations (exemples); indicateurs synthétiques; filtres et actions contextuelles.
- **Fichier SVG :** `svg/UI-14_14_utilisateurs_roles_acces.svg`
- **Aperçu PNG :** `png/UI-14_14_utilisateurs_roles_acces.png`
- **Compléments (ST-69) :** `svg/UI-14b_modification_d_un_role.svg` (modale de modification) et `svg/UI-14c_retrait_d_un_role.svg` (liste des rôles et modale de retrait), décrits plus bas.

### UI-15 — Journal d’audit et sécurité

- **Menu :** Administration
- **Exigences :** EF-014, EF-018
- **Intention :** Traçabilité des consultations, validations, exports et changements.
- **Contenu principal :** Événements récents; indicateurs synthétiques; filtres et actions contextuelles.
- **Fichier SVG :** `svg/UI-15_15_journal_audit_securite.svg`
- **Aperçu PNG :** `png/UI-15_15_journal_audit_securite.png`

## Limites et décisions à confirmer

- Le devis exprime des capacités attendues, mais ne prescrit pas ces écrans, libellés ou parcours précis. Ils constituent une proposition de conception.
- Les définitions de cas, règles de surveillance, dénominateurs, seuils d’alerte et critères de clôture doivent être confirmés par les experts PCI et les programmes provinciaux concernés.
- Le parcours patient est une vue conceptuelle à accès restreint; la minimisation des renseignements personnels, les règles de masquage et les habilitations devront être approuvées par la sécurité, la protection des renseignements personnels et les responsables cliniques.
- Les détails des échanges SI-SPIN, ESV2 et des systèmes sources dépendent des spécifications d’interfaces et des grilles de conformité A/B. Ces grilles A/B n’étaient pas incluses dans les trois documents fournis.
- La version mobile/tablette, les comportements responsives, les composants interactifs, les états d’erreur et les parcours d’accessibilité seront à détailler lors de la conception UX/UI.

## Formats

- `svg/` : fichiers vectoriels éditables (un SVG par écran).
- `png/` : rendus PNG 1440 × 900 pour revue rapide.
- `generer_maquettes_ui.py` : script source permettant de régénérer les maquettes.



## Conception dynamique et multi-tenant — règle obligatoire

Les maquettes UI précédentes sont des **wireframes illustratifs**, et non des écrans à reproduire avec des valeurs codées en dur. Les libellés, listes, colonnes, statuts, filtres, seuils, indicateurs, menus, widgets, unités, installations, règles, formulaires, modèles d'export et droits doivent être rendus à partir des configurations publiées du tenant actif. Les textes et nombres visibles dans les images sont des données fictives de démonstration; en production ils sont alimentés par API et configuration. Le code UI ne doit pas embarquer de tableau de pathogènes, de seuils ou de nomenclatures propres à un client.

Chaque écran métier doit afficher le tenant actif et le périmètre autorisé, et charger ses options à partir du service de configuration. Un changement de tenant recharge les données, menus et paramètres, puis invalide les caches. L'API reste l'autorité : masquer un menu dans le navigateur ne remplace jamais l'autorisation serveur.

### Nouvel écran

### UI-16 — Administration du tenant et configuration dynamique

- **Menu :** Administration tenant
- **Exigences :** EFT-001 à EFT-008 (transverses)
- **Intention :** Administrer le profil et les paramètres fonctionnels propres au tenant sans intervention de développement.
- **Contenu principal :** Identité du tenant; structure organisationnelle; référentiels; règles de surveillance; workflows; menus/widgets; utilisateurs et permissions; connecteurs; notifications; rapports; versions, approbations et audit.
- **Fichier SVG :** `svg/UI-16_16_administration_tenant.svg`
- **Aperçu PNG :** `png/UI-16_16_administration_tenant.png`

### Règles de conception à appliquer aux 16 écrans

1. Composants pilotés par métadonnées et API; aucune liste métier ou valeur client codée en dur.
2. Menus et actions calculés à partir des permissions du tenant et de l'utilisateur.
3. Les champs et validations de formulaires sont décrits par configuration versionnée.
4. Les règles de calcul et indicateurs proviennent de définitions versionnées; afficher leur période, leur définition et leur version.
5. Toutes les requêtes incluent le contexte tenant côté serveur; le client ne peut pas usurper un tenant.
6. Afficher les états « non configuré », « brouillon », « en attente d'approbation », « publié », « expiré » et « erreur de configuration ».
7. Les maquettes ne doivent pas figer les données réelles, les noms d'établissements ou les paramètres cliniques.


## Écrans détaillés de saisie et manipulation (UI-17 à UI-30)

Les écrans UI-17 à UI-30 couvrent les opérations de création, modification, validation, configuration et export. Ils complètent les vues de consultation UI-01 à UI-16.

| Écran | Formulaire |
|---|---|
| UI-17 | Création / édition d’un cas PCI |
| UI-18 | Fiche patient — saisie d’un événement |
| UI-19 | Création / modification d’un isolement |
| UI-20 | Saisie d’un transfert patient |
| UI-21 | Surveillance d’une infection associée aux procédures |
| UI-22 | Création / suivi d’une éclosion |
| UI-23 | Traitement d’une exception de données |
| UI-24 | Validation d’un résultat microbiologique |
| UI-25 | Paramétrage d’une règle de surveillance |
| UI-26 | Gestion des installations et unités — implanté par MT-03 : `PageInstallations` (création, unités, fermeture en modales `<dialog>`) ; type d'installation ajouté par MT-04 |
| UI-27 | Création / édition d’un utilisateur et ses accès — implanté par MT-07 : `PageAcces` (rôles, utilisateurs, attributions par portée en modales `<dialog>`) |
| UI-28 | Configuration d’un formulaire et de ses champs |
| UI-29 | Configuration d’un connecteur et des mappings |
| UI-30 | Saisie / validation d’une extraction |

Voir `ANALYSE_ECRANS_SAISIE_ET_MANIPULATION.md` pour les champs détaillés, les rôles, les contrôles, les workflows et les points à confirmer. Voir `../02_exigences/03_matrice_operations_par_role.md` pour les droits par objet.

**Important :** les champs sont des propositions de conception, et non des champs contractuels tous explicitement prescrits par le devis. Les listes et règles sont administrables par tenant; les valeurs métier de démonstration ne sont pas des constantes de production.

## Écrans UI-31 à UI-33 — identifiants patient configurables (ST-13, 9 novembre 2026)

| Écran | Fichier | Exigences | Implanté |
|---|---|---|---|
| UI-31 Recherche de patients (nom, naissance, valeur exacte d'un identifiant) | `svg/UI-31_recherche_patient_identifiants.svg` | EF-020, EF-025 | `PageRecherchePatients` (nom et naissance ; recherche par identifiant côté API) |
| UI-32 Fiche patient, identifiants masqués, modale de démasquage avec motif | `svg/UI-32_fiche_patient_identifiants_masques.svg` | EF-023, EF-024, EF-026 | `PageFichePatient`, `ModaleDemasquage` |
| UI-33 Administration des types d'identifiant (NAS inactif, justification) | `svg/UI-33_administration_types_identifiant.svg` | EF-024, EF-027 | `PageTypesIdentifiant` (liste ; création et activation par l'API) |

Ces écrans remplacent les maquettes « NAS » du dossier `…_Complet_SVG`, qui figeaient le NAS comme champ de la fiche et
montraient des données d'un autre organisme et un identifiant de tenant.

## Écran UI-34 — catalogues et correspondances de codes (MT-04, 10 novembre 2026)

| Écran | Maquette | Exigences | Implantation |
|---|---|---|---|
| UI-34 Catalogues, valeurs datées, correspondances code source → valeur | `svg/UI-34_catalogues_et_correspondances.svg` | EF-016, EF-019, C-09 | `PageCatalogues`, `ModaleNouveauCatalogue`, `ModaleValeurs`, `ModaleRetraitValeur`, `ModaleCorrespondances` (modification des libellés : UI-76, MT-04 bis ; remplacement d'une correspondance : API seulement) |

## Écran UI-35 — paramètres du laboratoire (ST-01 bis, 11 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-35 Catalogues désignés (spécimens, organismes) et codes d'observation d'organisme | `svg/UI-35_parametres_laboratoire.svg` | EF-012, EF-018, C-06, ADR 0005 | `PageLaboratoire`, `ModaleParametresLaboratoire`, `ChampCodesObservation` (consultation des résultats : avec la validation des cas, ST-02) |

## Écran UI-36 — parcours et précautions d'un patient (ST-04, 11 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-36 Séjours de toutes les installations visibles (mouvements annulés marqués), précautions paginées, déclaration et levée | `svg/UI-36_parcours_et_precautions.svg` | EF-004, EF-006, EF-018, EF-020 | `SectionParcours` (parcours), `PagePrecautionsPatient`, `TableauPrecautions`, `ModaleDeclarationPrecaution`, `ModaleLeveePrecaution`, `ChampMoment` (precaution), composées dans `PageFichePatient` par les routes ; `PagePrecautions` et `ModaleParametresPrecaution` (désignation des catalogues) |

## Écran UI-37 — définitions de surveillance (ST-03, 11 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-37 Catalogue des programmes, définitions versionnées, critères, approbation par une autre personne, simulation | `svg/UI-37_definitions_de_surveillance.svg` | EF-001, EF-002, EF-016, EF-019 | `PageSurveillance`, `TableauDefinitions`, `CasesValeurs`, `ModaleNouvelleDefinition`, `ModaleVersion`, `ModalePublication`, `ModaleSimulation`, `ModaleParametresSurveillance` (liste et validation des cas candidats : ST-02) |

## Écran UI-38 — registre et validation des cas (ST-02, 11 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-38 Registre des cas de la portée, décision et historique, déclaration et correction dans la fiche patient, workflow des cas | `svg/UI-38_registre_des_cas.svg` | EF-001, EF-002, EF-014, EF-018 | `PageRegistreCas`, `TableauCas`, `ModaleDecisionCas`, `PageCasPatient`, `ChampsCas`, `ModaleDeclarationCas`, `ModaleCorrectionCas`, `ModaleWorkflow` |

## Écran UI-39 — alertes porteurs et statut porteur (ST-05, 11 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-39 File des alertes porteurs de la portée, accusé, historique ; statut porteur dans la fiche patient ; paramètres des alertes | `svg/UI-39_alertes_porteurs.svg` | EF-004, EF-006, EF-018 | `PageAlertes`, `TableauAlertes`, `PagePortagesPatient`, `TableauPortages`, `ModaleDeclarationPortage`, `ModaleLeveePortage`, `PageParametresAlerte`, `ModaleParametresAlerte` |

## Écran UI-40 — éclosions (ST-06, 12 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-40 Signaux de regroupement et registre des éclosions ; fiche (ligne du temps, courbe épidémique, cas rattachés, rattachement, ajustement, clôture) ; paramètres des éclosions | `svg/UI-40_eclosions.svg` | EF-005, EF-008, EF-018, EF-021 | `PageEclosions`, `ListeSignaux`, `TableauEclosions`, `ModaleOuvertureEclosion`, `PageEclosion`, `LigneDuTemps`, `CourbeEpidemique`, `TableauCasRattaches`, `ModaleRattachement`, `ModalePerimetre`, `ModaleCloture`, `PageParametresEclosion`, `ModaleParametresEclosion`, `ModaleReglesSignal` |

## Écran UI-41 — expositions et dénominateurs (ST-03 bis, 12 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-41 Dénominateurs d'une installation et d'une période ; expositions dans la fiche patient ; paramètres des expositions ; critère d'exposition | `svg/UI-41_expositions_et_denominateurs.svg` | EF-003, EF-008, EF-018 | `PageDenominateurs`, `PageExpositionsPatient`, `TableauExpositions`, `ModaleDeclarationExposition`, `ModaleRetraitExposition`, `PageParametresExposition`, `ModaleCatalogueExposition`, `ModaleDenombrements`, `ChampsExposition` |

## Écran UI-42 — indicateurs, rapports et exports (ST-08, 12 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-42 Rapports et analyses (taux d'un indicateur avec définition, version, périmètre et période ; courbe épidémique et ventilation) ; exports et extractions (liste des cas dé-identifiée ou nominative motivée) ; indicateurs du tenant (création, révision) | `svg/UI-42_indicateurs_et_exports.svg` | EF-007, EF-008, EF-009, EF-016, EF-018 | `PageRapports`, `SectionTaux`, `ResultatIndicateur`, `SectionCourbe`, `CourbeAnalytique`, `TableauVentilation`, `PageExports`, `PageIndicateurs`, `TableauIndicateurs`, `LigneIndicateur`, `ModaleIndicateur`, `ModaleRevisionIndicateur`, `ChampsFormule` |

## Écran UI-43 — journal de configuration et menu repliable (MT-05, 12 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-43 Journal de configuration (filtres, liste paginée côté serveur, versions et écarts d'un objet, vérification de la chaîne, export de preuve) ; ossature : bouton « Menu », sous-menus repliables, élément actif marqué | `svg/UI-43_journal_de_configuration.svg` | EF-018, EF-019, ENF-025 | `PageJournal`, `FiltresJournal`, `TableauJournal`, `VerificationJournal`, `ModaleVersions`, `ModaleExportJournal`, `NavigationPrincipale`, `useMenuPrincipal` |

## Écran UI-44 — tableau de bord et menus adaptés au rôle (MT-06 a, 12 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-44 Composition du tableau de bord du tenant (indicateurs retenus, ordre) ; menus et indicateurs filtrés par les permissions de l'utilisateur | `svg/UI-44_tableau_de_bord_par_role.svg` | EF-015, EF-022 | `PageParametresTableauDeBord`, `CompositionTableau`, `IndicateursConfigures`, `usePermissions` |

## Écran UI-45 — formulaires d'événement et saisie dans la fiche (MT-06 b, 12 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-45 Formulaires d'événement (définition, versions, publication par une autre personne) ; section « Événements » de la fiche patient (saisie selon les champs typés, lecture selon la version) | `svg/UI-45_formulaires_d_evenement.svg` | EF-014, EF-015, EF-018, EF-019 | `PageFormulaires`, `EditeurChamps`, `ModaleFormulaire`, `ModaleBrouillon`, `PageEvenementsPatient`, `TableauEvenements`, `ModaleSaisieEvenement`, `ChampEvenement` |


## Écran UI-46 — notifications courriel (MT-08 a, 12 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-46 Destinataires des notifications par type (une adresse par ligne, au plus 20) ; boîte d'envoi paginée (statut, tentatives, motif du dernier échec), sans renseignement de santé | `svg/UI-46_notifications_courriel.svg` | ENF-022, ENF-023, EF-006 | `PageNotifications`, `DestinatairesNotification`, `ChampAdresses`, `BoiteEnvoi` |

## Écran UI-47 — rétention par catégorie (MT-08 b, 12 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-47 Durées de conservation par catégorie (bornes affichées, vide = conservée sans limite, erreur sur le champ) ; registre des purges paginé | `svg/UI-47_retention_par_categorie.svg` | ENF-023 | `PageRetention`, `DureesConservation`, `ChampDuree`, `RegistrePurges` |

## Écran UI-48 — export complet du tenant (MT-09 a, 12 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-48 Demande d'export complet en modale (avertissement de divulgation, motif obligatoire, erreur sur le champ) ; registre des exports paginé | `svg/UI-48_export_complet_du_tenant.svg` | ENF-027 | `PagePortabilite`, `ModaleExportComplet`, `RegistreExports` |

## Écran UI-49 — preuves de vérification (MT-09 c, 12 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-49 Attestation d'isolement à la demande (verdict, tables non isolées) ; journal des consultations sensibles filtré et paginé ; dossier de preuves d'une période en modale | `svg/UI-49_preuves_de_verification.svg` | ENF-025, ENF-028 | `PagePreuves`, `IsolementTenant`, `FiltresConsultations`, `TableauConsultations`, `ModaleDossierPreuves` |

## Écran UI-50 — console de la plateforme (MT-01 bis, 12 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-50 Registre des tenants (inscription en modale), fiche d'un tenant (suspension, réactivation), destruction à deux personnes et attestation ; menu restreint à la console pour un opérateur | `svg/UI-50_console_plateforme.svg` | MT-01, ENF-029 | `PageLocataires`, `PageLocataire`, `TableauLocataires`, `ActionsStatut`, `SectionDestruction`, `AttestationDestruction`, `ModaleInscriptionLocataire`, `ModaleMotif`, `ModaleConfirmation` |

## Écran UI-51 — événements de sécurité (ST-12 a, 12 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-51 Seuils de détection d'accès anormal ; registre des événements ; fiche aux six rubriques de CT-10.15.04 b, complément et clôture par le rapport post-événement en modale | `svg/UI-51_evenements_de_securite.svg` | ENF-028 | `PageSecurite`, `SeuilsDetection`, `TableauEvenements`, `PageEvenementSecurite`, `RubriquesEvenement`, `ModaleRubriques`, `ModaleCloture` |

## Écran UI-52 — transmissions externes (ST-07 a, 12 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-52 Déclencheur de la transmission (état du workflow, programmes déclarables cochés parmi les catalogues du tenant ; une valeur retirée mais désignée reste proposée) ; file paginée des transmissions (destination, statut, tentatives, prochain essai, motif) ; case « Renvoyer le statut de porteur au système d'admission » avec son aide, colonne « Nature » (décision de cas, statut de porteur) et destination « Système d'admission » (ST-28, 26 novembre 2026) | `svg/UI-52_transmissions_externes.svg` | EF-010, EF-011 | `PageTransmissions`, `DesignationTransmission`, `SectionFile`, `FileTransmissions` |

## Écran UI-53 — connexion (MT-02 ter, 13 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-53 Connexion (refonte ST-66, 9 décembre 2026) : dès 1024 px, panneau de marque à gauche (nom du produit, proposition de valeur, quatre atouts à icônes décoratives, mention de l'éditeur) et carte de connexion à droite ; en deçà, en-tête compact, carte, puis atouts. Carte : motif de la fermeture (expiration, déconnexion) en avis, choix de l'organisation, bouton du fournisseur d'identité ou de la console, profils de démonstration en grille de cartes (≥ 44 px) ; bouton « Se déconnecter » du bandeau des pages sous session | `svg/UI-53_connexion.svg` | ENF-021, MT-02 | `PageConnexion`, `PresentationPlateforme`, `AtoutsPlateforme`, `ProfilsDemonstration`, `IconeConnexion`, `GardeSession`, `BoutonDeconnexion` |

## Écran UI-54 — modules d'un tenant (MT-10 a, 17 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-54 Section « Modules » de la fiche du tenant (état, socle, modules requis) ; modale de modification à cases, socle non modifiable, refus d'une dépendance expliqué sous la liste | `svg/UI-54_modules_du_tenant.svg` | EFT-008, C-08 | `SectionModules`, `ModaleModules`, `PageLocataire` |

## Écrans UI-55 et UI-56 — offres de la plateforme et abonnement d'un tenant (MT-10 b, 18 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-55 Page « Offres de la plateforme » : catalogue (modules inclus, optionnels, licences, plafond) ; modale de création ou de modification, une liste par module hors socle (non compris, inclus, optionnel), dépendance manquante expliquée sous le groupe | `svg/UI-55_offres_de_la_plateforme.svg` | DV-p.8, C-08 | `PageOffres`, `TableauOffres`, `ModaleOffre` |
| UI-56 Section « Abonnement » de la fiche du tenant (offre, licences actives, incluses, en sus, plafond) ; modale d'attribution avec avertissement et refus au-delà du plafond | `svg/UI-56_abonnement_du_tenant.svg` | DV-p.8, C-08 | `SectionAbonnement`, `ModaleAbonnement`, `PageLocataire` |

## Écrans UI-57 et UI-58 — facturation des tenants (MT-10 c, 18 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-57 Page « Facturation des tenants » : taxes (UI-58), calcul d'une période, préfactures (détail, totaux, statut), validation confirmée en modale, export CSV et XLSX des préfactures validées | `svg/UI-57_facturation_des_tenants.svg` | EFT-008 | `PageFacturation`, `TableauTaxes`, `TableauPrefactures`, `ModaleTaxe`, `ModaleConfirmation` |
| UI-58 Modale du tarif d'une offre (abonnement, licence en sus, prix de chaque module optionnel) et modale d'une taxe | `svg/UI-58_tarif_et_taxes.svg` | EFT-008 | `ModaleTarif`, `ModaleTaxe`, `TableauOffres` |

## Écran UI-59 — migration des données (ST-10, 18 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-59 Page « Migration des données » : connecteur actif, fichier du lot HL7, rapport de réconciliation (volumes, taux de rejet, rejets par cause avec échantillons MSH-10), historique paginé des lots ; format du fichier (HL7 ou CSV d'admissions) et, pour un CSV, encodage, séparateur, colonne de chaque donnée, valeur de chaque mouvement et formats de date, avec valeurs proposées (ST-29, 1er décembre 2026) | `svg/UI-59_migration_des_donnees.svg` | EF-013, C-04 | `PageMigration`, `RapportLot`, `TableauLots` |

## Écran UI-60 — contacts d'un patient et acquisition des cas (ST-17, 19 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-60 Contacts du patient (`/patients/:id/contacts`, lien depuis le statut porteur de la fiche) : période et durée minimale, contacts du plus exposé au moins exposé avec leurs expositions par unité, sélection et mise sous suivi en modale ; colonne et filtre « Acquisition » au registre des cas (UI-38) ; seuil d'acquisition nosocomiale dans les définitions de surveillance (UI-37) | `svg/UI-60_contacts_du_patient.svg` | A.1.1, A.2.1 (grille de conformité) | `PageContactsPatient`, `TableauContacts`, `ModaleSuiviContacts`, `FiltreAcquisition`, `SectionAcquisition`, `ModaleSeuilAcquisition` |

## Écran UI-61 — paramètres des patients et sexe (ST-13 bis, 19 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-61 Paramètres des patients (`/administration/patients`) : catalogue des sexes désigné (modale), valeurs en vigueur ou retirées ; sexe affiché sur la fiche patient (UI-32) | `svg/UI-61_parametres_des_patients.svg` | A-15 (addenda 01), EF-023, Q-54 | `PageParametresPatient`, `ModaleParametresPatient`, `SexePatient` |

## Écran UI-62 — séjours d'une installation et contexte clinique (ST-16 a, 19 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-62 Séjours (`/parcours/sejours`, menu Patients) : installation, période d'admission, codes de spécialité et de médecin, durées, code de sexe et âges à l'admission (ST-20, 24 novembre 2026 : colonnes Âge et Sexe, tri par âge), tri ; liste paginée côté serveur, lien vers la fiche ; contexte clinique sur la fiche patient (UI-32) | `svg/UI-62_sejours_d_une_installation.svg` | B.7.11, A.7.1, A.7.2 | `PageSejours`, `TableauSejours`, `SectionParcours` (`ContexteClinique`) |

## Écran UI-63 — calendrier financier et taux ventilés (ST-16 b, 20 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-63 Calendrier financier (`/administration/calendrier-financier`, menu Configuration PCI) : exercices, modale de définition (proposition 13 périodes ou 12 mois, correction, refus de la première période non contiguë) ; ventilation par spécialité, médecin, période financière, chirurgien ou type de chirurgie (ST-21, 24 novembre 2026) dans les rapports (UI-11), et, case « Croiser avec les périodes financières de l'exercice » cochée (ST-27, 26 novembre 2026), tableau valeurs de l'axe × colonnes Exercice, Période 1…13, pied « Taux global », défilable dans sa région focalisable (la page ne défile jamais) ; précisions d'intervention (chirurgien, type de chirurgie) dans la déclaration d'exposition de la fiche | `svg/UI-63_calendrier_financier.svg` | A.1.5, A.1.8, A.7.1, A.7.2, A.1.7.3, A.4.7, A.7.5, B.2.6 | `PageCalendrierFinancier`, `ModaleExercice`, `SectionTaux`, `TableauTauxVentiles`, `TableauVentilationParPeriode` |

## Écran UI-64 — archives et dispositions (MT-08 c, 20 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-64 Archives (`/administration/archives`, `retention.archives.lire`) : documents archivés filtrés par catégorie, contenu en lecture seule ; dans UI-47, durées active et d'archivage par famille, demandes de disposition approuvées par une autre personne, registre avec opération et auteur | `svg/UI-64_archives_et_dispositions.svg` | A-4, ENF-023, B.9.3 | `PageArchives`, `ModaleArchive`, `SectionDispositions`, `ModaleConfirmationDisposition`, `DureesConservation` |

## Écrans UI-65 et UI-66 — aide en ligne (MT-11, 20 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-65 Aide (`/aide`, groupe « Vue d'ensemble », toute session) : index des aides des seuls écrans permis, recherche par mot du titre, commandes clavier ; modale « Aide — écran » ouverte aussi par le bouton « Aide » du bandeau (objet, étapes, notions, consignes de l'organisation en `lang` fr-CA si non traduites) | `svg/UI-65_aide.svg` | B.1.16, B.3, WCAG 3.2.6, 3.1.2 | `PageAide`, `ModaleAide`, `BoutonAide`, `ContenuAide` |
| UI-66 Aides de l'organisation (`/administration/aides`, `configuration.administrer`) : compléments par écran (écran inconnu signalé), modale d'ajout ou de modification, blocs paragraphe ou lien par langue, lien non sûr refusé sur son champ, retrait confirmé | `svg/UI-66_aides_de_l_organisation.svg` | B.1.16, ADR 0029 | `PageAidesTenant`, `ModaleComplementAide`, `EditeurBlocsAide` |

## Écran UI-67 — écouteurs MLLP (ST-15, 20 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-67 Écouteurs MLLP, section de l'écran Intégration (UI-29, `integration.lire`) : par connecteur, port, chiffrement (TLS mutuel, TLS ou en clair restreint par adresses), état, connexions actives, dernier message ; lecture seule, déclarés par l'exploitant | `svg/UI-67_ecouteurs_mllp.svg` | B.7.1, B.10.5, B.11.2 | `PageIntegration`, `TableauEcouteurs` |

## Écran UI-68 — réadmissions (ST-18, 21 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-68 Réadmissions (`/parcours/readmissions`, `parcours.lire`) : installation, période de sortie, délai (30 jours par défaut) ; taux, comptes et détail paginé des réadmissions (séjour index, installation et date de réadmission, écart), sans renseignement nominatif | `svg/UI-68_readmissions.svg` | A.4.11 | `PageReadmissions`, `TableauReadmissions` |

## Écran UI-69 — rapport des événements (ST-19, 21 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-69 Rapport des événements (`/analytique/evenements`, `evenement.lire`) : formulaire publié, champ de liste de répartition, installation, période ; total, répartition par valeur (« non renseigné » compris) et détail paginé (moment, installation, valeur, lien vers la fiche), sans renseignement nominatif | `svg/UI-69_rapport_evenements.svg` | A.4.12, A.1.2.7 | `PageRapportEvenements`, `TableauRepartition`, `TableauDetailRapport` |

## Écran UI-71 — rapport de mortalité (ST-22, 24 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-71 Rapport de mortalité (`/analytique/mortalite`, `mortalite.lire`) : période (366 jours au plus), installation facultative (« Toutes ») ; totaux de la période (décès, associés à une infection nosocomiale, attribuables) et détail paginé (date, installation, cause, imputabilité, statut de porteur, diagnostic des 30 jours avec marque « nosocomial », lien vers la fiche), sans renseignement nominatif. Dans la fiche patient (UI-04), section « Décès » : décès actif ou « aucun décès déclaré », déclaration en modale `<dialog>` (installation, date, cause ≤ 250 caractères, imputabilité « indéterminée » par défaut) et retrait confirmé, selon `mortalite.declarer` | `svg/UI-71_rapport_mortalite.svg` | A.4.6, A.4.8 | `PageRapportMortalite`, `TableauRapportMortalite`, `TotauxRapportMortalite`, `PageDecesPatient`, `FicheDeces`, `ModaleDeclarationDeces`, `ModaleRetraitDeces` |

## Écran UI-72 — alertes de complication (ST-23, 24 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-72 Alertes de complication (`/administration/alertes-complication`, `evenement.administrer`) : cases à cocher des formulaires publiés (code — libellé), enregistrées ensemble ; états « aucun formulaire publié », confirmation et refus expliqué. Les destinataires se désignent en UI-46, type « Complication saisie » | `svg/UI-72_alertes_complication.svg` | A.4.12, A.1.2.7 | `PageAlertesComplication`, `FormulairesAlerte` |

## Écrans UI-73 et UI-74 — connexion par le fournisseur de chaque tenant (MT-12 a, 25 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-73 Identités de connexion (modale de `/administration/acces`, `identite.administrer`) : identités rattachées et détachement, rattachement par l'identifiant immuable (jamais le courriel), invitation à usage unique dont le code n'est affiché qu'une fois | `svg/UI-73_identites_connexion.svg` | EFT-002, EFT-006 | `ModaleIdentites` |
| UI-74 Fournisseur d'identité du tenant (section et modale de `/plateforme/locataires/{id}`, `plateforme.locataires.*`) : émetteur, clés, client public, audience, étendue, revendication du sujet (`oid`, `sub`), actif ; aucun secret. La page Connexion par lien direct (`/connexion?organisation=<code>`) et l'écran « Aucun compte dans l'application » (retour du fournisseur) complètent UI-53 | `svg/UI-74_fournisseur_identite.svg` | EFT-002, EFT-008 | `SectionFournisseurIdentite`, `ModaleFournisseurIdentite`, `CompteNonRattache` |

## Écran UI-75 — choix de l'organisation avant la connexion (MT-12 b, 25 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-75 Choix de l'organisation (`/connexion`, public) : liste déroulante des seules organisations rendues visibles par l'éditeur, « Continuer » mène au lien direct `?organisation=<code>` puis au fournisseur d'identité ; aucune organisation visible : la liste n'apparaît pas | `svg/UI-75_choix_organisation.svg` | EFT-002, EFT-008 | `ChoixOrganisation` |

## Écran UI-77 — fin de session après inactivité (ST-25, 25 novembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-77 Fin de session (section de `/administration/acces`, `identite.administrer`) : délai d'inactivité du tenant en minutes (5 à 480), enregistrement confirmé, refus expliqué sur le champ | `svg/UI-77_fin_de_session.svg` | B.8.3 | `SectionSession` |

## Écrans UI-78 et UI-79 — arrêts planifiés (ST-41, 4 décembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-78 Arrêts planifiés (`/plateforme/arrets`, `plateforme.arrets.*`) : avis paginés (début, fin, message, tenants visés, état écrit « À venir », « En cours », « Terminé », « Retiré ») ; modale `<dialog>` de publication (début et fin, message français et anglais, tous les tenants ou tenants désignés) ; refus du préavis de moins de 24 heures expliqué ; retrait confirmé, l'action nommant l'arrêt | `svg/UI-78_arrets_planifies.svg` | X-7.6, B.13 | `PageArrets`, `TableauAvisArret`, `ModaleAvisArret`, `CiblesAvisArret`, `ModaleConfirmation` |
| UI-79 Bandeau d'arrêt (gabarit de chaque écran d'un tenant visé) : période et message dans la langue de l'interface, région nommée, dans le flux sous l'en-tête | `svg/UI-79_bandeau_arret.svg` | X-7.6, B.13 | `BandeauArret` |
## Écran UI-76 — données de référence administrables (MT-04 bis, 24 novembre 2026)

## Écran UI-80 — fusions de dossiers dans la fiche patient (ST-38, 4 décembre 2026)

| Écran | Maquette | Exigences | Composants |
|---|---|---|---|
| UI-80 Section « Fusions de dossiers » de la fiche patient (UI-32) : bandeau sur un dossier absorbé avec lien vers le survivant, liste des fusions (autre dossier en lien, date, origine ADT A40), trace de défusion (pilote, date, motif) ; défusion en modale `<dialog>` avec motif obligatoire (5 à 500 caractères), selon `patient.fusion.defaire` | `svg/UI-80_fusions_de_dossiers.svg` | Q-76 (addenda 03), ADR 0041 | `FusionsDossiers`, `ModaleDefusion`, composés dans `PageFichePatient` |

## Écran UI-81 — type d'admission et réadmissions programmées (ST-33, 4 décembre 2026)

| Écran | Maquette | Exigences | Composants |
|---|---|---|---|
| UI-81 Déclinaison de UI-59 et UI-68 : colonne facultative « type d'admission » dans les colonnes du CSV d'admissions (proposée sous `type_admission`, reportée en PV1-4) ; explication et aide de l'écran des réadmissions disant que les réadmissions programmées sont exclues et qu'une admission sans type est comptée | `svg/UI-81_type_admission_et_readmissions_programmees.svg` | C-64 / Q-72 (addenda 03), A.4.11 | `DescriptionFichierCsv`, `PageReadmissions` |

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-76 Données de référence administrables (`/administration/catalogues`, `referentiel.administrer`) : déclinaison de UI-34. Action « Modifier » de chaque catalogue (modale `<dialog>` des libellés français et anglais, le code ne change pas) ; dans les valeurs, actions « Modifier » (libellés, ordre), « Suspendre » ou « Réactiver » et « Retirer », chacune nommant la valeur ; état écrit en toutes lettres (« En vigueur », « Suspendue », « Hors vigueur »), jamais par la seule couleur ; confirmation de suspension qui explique l'effet (listes de choix, données existantes, codes reçus) et refus expliqué (déjà suspendue, retirée) | `svg/UI-76_donnees_de_reference_administrables.svg` | EF-016, EF-019, C-09 | `PageCatalogues`, `TableauCatalogues`, `TableauValeurs`, `ModaleModificationCatalogue`, `ModaleModificationValeur`, `ModaleDisponibiliteValeur` |

## Écran UI-82 — avis dans l'application (ST-32, 4 décembre 2026)

| Écran | Fichier | Exigence | Composants |
|---|---|---|---|
| UI-82 Avis dans l'application : lien « Avis » avec compteur de non lus dans l'en-tête (nom accessible, 99+), page « Avis » paginée (type, moment, état, lien vers la vue, « Marquer comme lu », « Tout marquer comme lu ») ; case « Envoyer aussi les notifications par courriel » sur l'écran des notifications (UI-46) | `svg/UI-82_avis_dans_l_application.svg` | Réponses 35, 82 et 65 (addenda 03) | `IndicateurAvis`, `PageAvis`, `ListeAvis`, `CanalCourriel` |

## Écran UI-83 — ventilation par mission de l'installation (ST-36, 4 décembre 2026)

| Écran | Fichier | Exigence | Composants |
|---|---|---|---|
| UI-83 Déclinaison de UI-42 : axe « Mission de l'installation » dans « Ventiler par » ; champ « Installation » dont l'option vide se lit « Aucune — toute ma portée (axe Mission seulement) » ; taux global au périmètre « Toute ma portée », sans bouton d'export ; tableau « Taux par Mission de l'installation » (libellé du type d'installation du tenant, cas, dénominateur, taux) et ligne « Non attribué » | `svg/UI-83_ventilation_par_mission.svg` | C-68 / C-69 / Q-76 (addenda 03), A.1.5, A.7.2 | `SectionTaux`, `ResultatIndicateur`, `TableauTauxVentiles` |

## Écran UI-84 — décès reçu de l'ADT (ST-34, 4 décembre 2026)

| Écran | Fichier | Exigences | Composants |
|---|---|---|---|
| UI-84 Déclinaison de la section « Décès » de la fiche patient (UI-32) et du rapport de mortalité (UI-71) : provenance de la date et de la cause en toutes lettres (« Saisie dans la fiche », « Reçue du système d'admission (ADT) »), date saisie remplacée par l'ADT, cause « À compléter », auteur « Système d'admission CLINIBASE », dernière modification ; bouton « Compléter la cause et l'imputabilité » ouvrant une modale `<dialog>` (cause préremplie, imputabilité, la date ne change pas) ; ligne du rapport marquée « reçu de l'ADT » | `svg/UI-84_deces_recu_de_l_adt.svg` | C-66 / Q-74 (addenda 03), A.4.6, A.4.8, ADR 0044 | `FicheDeces`, `ModaleComplementDeces`, `PageDecesPatient`, `TableauRapportMortalite` |

## Écran UI-85 — jeu de définitions de référence (ST-31, 4 décembre 2026)

| Écran | Fichier | Exigence | Composants |
|---|---|---|---|
| UI-85 Jeu de définitions de référence : section de l'écran des définitions de surveillance (UI-37) ; révision du jeu, tableau paginé (code, libellé, programme, état, codes manquants), bouton « Importer N définitions » ; modale de confirmation | `svg/UI-85_jeu_de_definitions_de_reference.svg` | Réponse 38 (addenda 03), A.3.1, A.3.4, A.3.5 | `SectionJeuReference`, `ModaleImportJeuReference` |

## Écran UI-86 — ventilation par unité, clientèle et tranche d'âge (ST-36 b, 4 décembre 2026)

| Écran | Fichier | Exigence | Composants |
|---|---|---|---|
| UI-86 (A) modale « Tranches d'âge de votre organisation » ouverte depuis Indicateurs : âges de début saisis, aide, erreur de champ ; (B) modale des unités : clientèle de chaque unité (valeurs en vigueur du catalogue désigné, option « Aucune clientèle »), confirmation ; paramètres de la structure : « Catalogue des clientèles des unités » ; (C) déclinaison de UI-42 : axes « Unité de soins », « Clientèle », « Tranche d'âge » et leurs tableaux, ligne « Non attribué » | `svg/UI-86_ventilation_age_unite_clientele.svg` | C-68 / C-69 / Q-76 (addenda 03), A.1.5, A.7.2 | `ModaleTranchesAge`, `PageIndicateurs`, `ModaleUnites`, `ModaleParametresOrganisation`, `TableauTauxVentiles` |

## Écran UI-87 — comparaison de courbes (ST-35, 4 décembre 2026)

| Écran | Fichier | Exigence | Composants |
|---|---|---|---|
| UI-87 Déclinaison de la courbe épidémique de UI-42 : liste « Comparer avec » (aucune comparaison, un autre programme, la même période l'année précédente, d'autres installations de ma portée) ; en mode installations, groupe de cases de 44 px « Installations comparées (de 2 à 6) » à la place de l'installation unique, erreur reliée au groupe ; graphique superposé décoratif (une couleur **et** un motif de trait par courbe), légende textuelle, tableau « Courbes comparées, pas alignés par rang » (une colonne par période ou par installation) | `svg/UI-87_comparaison_de_courbes.svg` | C-67 / Q-75 (addenda 03), A.7.3, A.7.4, EF-008 | `FormulaireCourbe`, `ChampsComparaison`, `SectionCourbe`, `CourbesComparees` |

## Écran UI-88 — chirurgien de l'intervention désigné par le référentiel (ST-37, 4 décembre 2026)

| Écran | Fichier | Exigence | Composants |
|---|---|---|---|
| UI-88 (A) modale « Déclarer une exposition », groupe « Intervention » : liste « Chirurgien » (valeurs en vigueur du catalogue désigné, « Nom (code) », aucune saisie libre) à côté du type de chirurgie ; sans catalogue, message renvoyant aux paramètres ; erreur de champ « chirurgien-inconnu » ; cellule « Dre Roy (C100) · HANCHE » de la liste des expositions ; (B) paramètres des expositions : « Catalogue des chirurgiens » et modale de désignation (option « Aucun ») ; (C) déclinaison de UI-42 : tableau « Taux par Chirurgien » nommé | `svg/UI-88_chirurgien_intervention.svg` | C-71 / Q-79 (addenda 03), A.1.7.3, A.4.7 ; ADR 0046 | `ModaleDeclarationExposition`, `ModaleCatalogueChirurgiens`, `PageParametresExposition`, `TableauTauxVentiles` |

## Écran UI-89 — vue consolidée de la fiche du dossier survivant (ST-38 b, 4 décembre 2026)

| Écran | Fichier | Exigence | Composants |
|---|---|---|---|
| UI-89 (A) fiche du dossier survivant d'une fusion `A40` : chaque section (parcours, précautions, statut porteur, expositions, cas, décès) liste aussi les données des dossiers absorbés, chacune avec la mention textuelle « Dossier d'origine : <référence courte> (dossier absorbé). » et le lien « Ouvrir le dossier d'origine » (cible de 44 px) ; ces lignes sont en lecture seule (« Se modifie depuis le dossier d'origine » à la place de lever, corriger, retirer) ; (B) fiche du dossier absorbé consultée directement : bandeau de ST-38 a inchangé, seulement ses propres données | `svg/UI-89_vue_consolidee_fusion.svg` | Réponse 76 (addenda 03, Q-33), EF-020, EF-024 ; ADR 0047 | `MentionDossierOrigine`, `LectureSeuleDossierOrigine`, `SectionParcours`, `TableauPrecautions`, `TableauPortages`, `TableauExpositions`, `TableauCas`, `PageDecesPatient` |

## Écran UI-90 — clés d'extraction pour Excel et Power BI (ST-45, 5 décembre 2026)

| Écran | Fichier | Exigence | Composants |
|---|---|---|---|
| UI-90 (A) page « Clés d'extraction (Excel, Power BI) » (`/analytique/extraction`, permission `extraction.utiliser`) : explication de l'alternative à l'ODBC, bouton « Émettre une clé », tableau paginé des clés de la personne (libellé, état, émise le, expire le, dernière utilisation, « Révoquer : <libellé> » pour une clé active) ; (B) modale `<dialog>` après émission : avertissement `role="status"` (clé montrée une seule fois, échéance), clé et requête Power Query en zones de lecture seule, consignes Excel ; (C) modale de révocation ; (D) saisie : libellé obligatoire, durée 1 à 90 jours, erreurs de champ | `svg/UI-90_cles_extraction.svg` | B.2.5 (souhaitable) ; Q-95 à Q-97 ; ADR 0049 | `PageClesExtraction`, `TableauCles`, `ModaleEmissionCle`, `ModaleRevocationCle` |

## Écran UI-91 — reprise du système maison (ST-47, ST-48, ST-49, ST-50, 5 décembre 2026)

| Écran | Fichier | Exigence | Composants |
|---|---|---|---|
| UI-91 (A) page « Reprise du système maison » (Interopérabilité, permission `integration.migrer`) : explication, par nature reprise (portages, précautions additionnelles de ST-48, cas de surveillance de ST-49, éclosions de ST-50) un bouton « Télécharger le gabarit des … » (CSV de données fictives, première rangée) et un bouton « Reprendre des … » (seconde rangée) ; un cas repris garde son état historique, ne déclenche ni alerte ni transmission et s'affiche « Repris de <système> » au registre des cas (ADR 0053) ; une éclosion reprise ne crée ni signal ni alerte, et sa fiche porte la rangée « Origine — Reprise de <système> » (ST-50, aucun cas rattaché, Q-108) ; rapport de la reprise (lues, reprises, hors profondeur, doublons, rejetées, taux de rejet) et tableau paginé des lignes rejetées (numéro de ligne et motif traduit, **jamais une valeur du fichier**) ; historique paginé des reprises, « Voir le rapport » par ligne ; (B) modale native `<dialog>`, titrée selon la nature : type d'identifiant du patient (absent pour les éclosions, qui ne désignent aucun patient), système source des codes, encodage, fichier, forme (au gabarit ou décrit) et, pour un fichier décrit, séparateur, colonne de chaque donnée de la nature (obligatoires signalées dans le libellé), format des dates, erreur reliée à la légende des colonnes ; installations et mesures d'une éclosion : codes séparés par `|` | `svg/UI-91_reprise_systeme_maison.svg` | C-28, Q-85, Q-104, Q-105, B.7.18, Q-108, Q-109 ; ADR 0050, ADR 0053 | `PageReprise`, `ModaleReprise`, `DescriptionFichierReprise`, `RapportReprise`, `TableauReprises`, `PageEclosion` |

**ST-52 (7 décembre 2026)** : la modale « Reprendre des … » ajoute, après le système source, le champ date « Reprendre depuis » (prérempli deux ans avant le jour, erreur « date future » sous le champ) et, pour les portages seulement, « Agents à reprendre (facultatif) » (codes séparés par des virgules). Le rapport ajoute « Repris depuis » (« Non consignée (deux ans) » pour une reprise antérieure) et « Agents repris » (« Tous » sans filtre) ; « Hors profondeur » devient « Hors portée ».

**ST-53 (7 décembre 2026)** : pour un fichier décrit de portages ou de précautions, la liste des colonnes se termine par trois données
facultatives — « nom de l'usager (crée le dossier absent) », « prénom de l'usager », « date de naissance de l'usager » ; désignées,
elles permettent de créer le dossier d'un usager introuvable (fiche [ST-53](../05_stories/ST-53/01_story_et_analyse.md)). Le gabarit
publié est inchangé ; le rapport ne montre aucune valeur d'identification.

**ST-54 (7 décembre 2026)** : trois autres colonnes facultatives pour portages et précautions — « notes complémentaires », « date du
prélèvement d'origine », « résultat du prélèvement d'origine ». Sur la fiche du patient (sections Statut porteur et Précautions), un
portage ou une précaution repris avec ces données porte, sous son agent ou son type, un volet natif replié « Origine (système
maison) » (résumé de 44 px, opérable au clavier) qui montre les notes (sauts de ligne conservés) et « date — résultat » du
prélèvement (fiche [ST-54](../05_stories/ST-54/01_story_et_analyse.md)).

## Écran UI-92 — porteurs attendus en clinique (ST-51, 7 décembre 2026)

| Écran | Fichier | Exigence | Composants |
|---|---|---|---|
| UI-92 (A) page « Porteurs attendus en clinique » (`/parcours/rendez-vous-attendus`, groupe Patients, permission `parcours.lire`) : explication, total en `role="status"`, tableau légendé des rendez-vous eRDV à venir dont la version courante a été signalée (date et heure en en-tête de rangée, clinique `AIL-3` ou « Clinique non transmise », installation, lien « Fiche du patient » de 44 px), pagination serveur ; **aucun nom ni identifiant du patient** ; (B) avis `PORTEUR_ATTENDU` de ST-32 (type et moment) menant à (A) ; (C) état vide ; (D) erreur de lecture | `svg/UI-92_porteurs_attendus_en_clinique.svg` | D-101 (addenda 04), Q-116, devis (Interfaces) ; ADR 0054 | `PageRendezVousAttendus`, `TableauRendezVousAttendus`, `Pagination` |

## Écrans UI-95 à UI-98 — billetterie de soutien (ST-68, 9 décembre 2026)

| Écran | Fichier | Exigence | Composants |
|---|---|---|---|
| UI-95 modale native `<dialog>` « Signaler un problème », ouverte par le bouton du bandeau (toute session de tenant, jamais l'opérateur de la plateforme) : l'écran est capturé **avant** l'ouverture (champs de saisie et modales exclus) ; aperçu de la capture avec texte de remplacement et case « Joindre cette capture au billet » (décochée : aperçu et attestation disparaissent) ; titre ; priorité en boutons radio, chacun décrit par la catégorisation et les délais de l'annexe 5 ; description ; consentement à l'envoi ; attestation « aucun renseignement de santé » si la capture est jointe ; toutes les erreurs affichées en une fois sous leur champ ; confirmation `role="status"` et lien « Voir le billet » ; capture impossible : avis, envoi sans capture | `svg/UI-95_signalement_d_un_probleme.svg` | B.13.7, annexe 5, Loi 25, B.10.10 ; ADR 0060 | `BoutonSignalement`, `FormulaireSignalement`, `ApercuCapture`, `ChoixPriorite`, `CaseACocher`, `ChampTexteLong` |
| UI-96 (A) « Mes billets de soutien » (`/soutien/billets`, groupe Vue d'ensemble, toute session de tenant) : tableau légendé des seuls billets de l'utilisateur (titre en lien, priorité en toutes lettres, statut, créé le, échéance de l'étape en cours et « En retard » encadré), pagination serveur, état vide ; (B) fiche `/soutien/billets/:id` : détails et échéances, capture affichée à la demande, consultations de la capture par l'éditeur (« Capture consultée par le soutien le … »), fil des messages (« Vous », « Soutien de l'éditeur »), réponse désactivée si le billet est fermé | `svg/UI-96_mes_billets_de_soutien.svg` | B.13.7, B.13.13 ; ADR 0060 | `PageMesBillets`, `PageMonBillet`, `TableauBillets`, `DetailsBillet`, `FilMessages`, `FormulaireReponse`, `AffichageCapture` |
| UI-97 « Billets de soutien » de la console (`/plateforme/billets`, permission `plateforme.soutien.lire`) : synthèse en `role="status"` (ouverts par priorité, en retard), filtres priorité, statut et « Billets ouverts seulement » (coché par défaut ; un changement relit la page 1), file paginée triée par échéance avec le code du tenant ; retard écrit et encadré, jamais la seule couleur | `svg/UI-97_file_des_billets_de_soutien.svg` | B.13.13, annexe 5 ; ADR 0060 | `PageBilletsPlateforme`, `SyntheseBillets`, `FiltresBillets`, `TableauBillets` |
| UI-98 fiche du billet de la console (`/plateforme/billets/:id`) : métadonnées (tenant, demandeur, écran, échéances, pris en charge le, résolu le) ; « Afficher la capture » (chargée à la demande, consultation consignée et annoncée) ; fil (« Demandeur », « Soutien de l'éditeur ») ; réponse avec case « Mettre le billet en attente du demandeur » ; « Reclasser la priorité » (modale, priorités de l'annexe 5), « Marquer comme résolu » et « Fermer le billet » (modales de confirmation, 409 affiché dans la modale) ; actions et réponse cachées sans `plateforme.soutien.traiter` | `svg/UI-98_fiche_du_billet_de_soutien.svg` | B.13.7, B.13.13, annexe 5 ; ADR 0060 | `PageBilletPlateforme`, `ModaleReclassement`, `ModaleStatut`, `DetailsBillet`, `FilMessages`, `FormulaireReponse`, `AffichageCapture` |

## Compléments UI-14 b et UI-14 c — gestion des rôles (ST-69, 10 décembre 2026)

| Écran | Fichier | Exigence | Composants |
|---|---|---|---|
| UI-14 b modale native `<dialog>` « Modifier le rôle {code} », ouverte par « Modifier le rôle {nom} » de la liste (permission `identite.administrer`) : effet immédiat pour les détenteurs annoncé ; (A) nom prérempli, code immuable dans le titre ; (C) « Permissions accordées » : un `fieldset` par fonctionnalité, une case de 24 px par permission avec son libellé en clair, code technique lié par `aria-describedby` ; (B) refus 422 « Vous détenez ce rôle : une autre personne doit le modifier. » en `role="alert"` (ADR 0062), autres refus 400 et 404 dans la modale ; enregistrement désactivé tant que les permissions ne sont pas chargées | `svg/UI-14b_modification_d_un_role.svg` | EF-014, EF-018, MT-07 ; ADR 0007, ADR 0062 | `ModaleModifierRole`, `ChoixPermissions`, `ChampFormulaire`, `AlerteErreur`, `ModaleDialogue` |
| UI-14 c (liste) rôles du tenant : nom, code, « Droits accordés : n — fonctionnalités couvertes : m », boutons de 44 px « Modifier le rôle {nom} » et « Retirer le rôle {nom} », filtre et pagination ; (A) modale de confirmation « Retirer le rôle {code} » qui explique la règle ; (B) refus 409 « Ce rôle est encore attribué : retirez d'abord ses attributions. » affiché dans la modale, qui reste ouverte ; (C) succès : modale fermée, liste relue | `svg/UI-14c_retrait_d_un_role.svg` | EF-014, EF-018 ; ADR 0062 | `ListeRoles`, `ModaleRetirerRole`, `AlerteErreur`, `ModaleDialogue`, `NavigationListe` |

## Écrans UI-93 et UI-94 — vue d'ensemble et modules de la console (ST-65, 10 décembre 2026)

| Écran | Fichier | Exigence | Composants |
|---|---|---|---|
| UI-93 « Vue d'ensemble de la plateforme » (`/plateforme`, accueil de l'opérateur, permission `plateforme.locataires.lire`) : (A) indicateurs en liste nommée (tenants inscrits, actifs, suspendus, modules au catalogue ; « non disponible » sur refus) ; (B) accès rapides au registre et aux modules ; (C) tableau légendé de l'adoption de chaque module (« n sur m tenants », socle écrit), nom du module en lien vers sa gestion, pagination | `svg/UI-93_vue_d_ensemble_de_la_plateforme.svg` | MT-01 bis, MT-10 a ; ADR 0011, ADR 0019 | `PageVueEnsemble`, `RangeeIndicateurs`, `Indicateur`, `PaginationSiLongue` |
| UI-94 « Modules de la plateforme » (`/plateforme/modules?module=code`) : (A) catalogue filtrable groupé par famille (socle, surveillance et prévention, données cliniques et échanges, analyse et diffusion, autres), nombre retenu en `role="status"`, module choisi en `aria-current` ; (B) module choisi : requis et requis par, tenants paginés (code en lien vers la fiche, statut, état), bouton « Activer / Désactiver chez {tenant} » de 44 px, aucun bouton pour un module du socle ; (C) modale `<dialog>` de bascule annonçant les modules entraînés par les dépendances, refus du serveur affiché dans la modale | `svg/UI-94_modules_de_la_plateforme.svg` | MT-10 a ; ADR 0019 | `PageModules`, `CatalogueModules`, `TableauLocatairesModule`, `ModaleBasculeModule`, `Pagination` |

## Intégration des maquettes dans l'application (12 novembre 2026)

**Ossature commune (UI-01 à UI-16), intégrée à toutes les vues** : bandeau, barre latérale de navigation groupée (Vue d'ensemble,
Surveillance, Patients, Éclosions, Interopérabilité, Analytique, Configuration PCI, Administration ; bouton « Menu » qui replie la barre latérale, chaque groupe étant un sous-menu repliable ; seules les vues livrées y figurent), fil d'Ariane
« Accueil / groupe / vue », titre et sous-titre, rangée de cartes d'indicateurs (registre des cas, alertes, éclosions, flux et
exceptions, tableau de bord), cartes de contenu. La barre latérale passe au-dessus du contenu sous 1024 px (aucun élément fixe).
Chemin inconnu : page « introuvable » dans le gabarit.

**Langage visuel** : les jetons de `frontend/src/app/demarrage/styles.css` reprennent la palette commune à toutes les maquettes
(bandeau `#10243A`, page `#F4F6FA`, cartes blanches bordées, bleu primaire `#1D5FA8`), contrastes recalculés dans
[03-design-ux-accessibilite §2](../../../architecture/03-design-ux-accessibilite.md). **Listes** : dix éléments par page, filtre
« Filtrer la liste » sur les listes référentielles de plus de dix éléments (installations, catalogues, définitions, connecteurs,
types d'identifiant, rôles, signaux).

| Maquette | Statut | Écran de l'application ou story porteuse |
|---|---|---|
| UI-01 tableau de bord régional | **Intégrée** | `/` : indicateurs de la portée retenus et ordonnés par le tenant, filtrés par le rôle (UI-44) ; tendances : `/analytique/rapports` (UI-42) |
| UI-02 surveillance régionale | **Partielle** | ventilation des cas par installation de la portée (`/analytique/rapports`, UI-42) ; tableaux configurables : MT-06 |
| UI-03 registre des cas | **Intégrée** | `/surveillance/cas` (affinée par UI-38) ; indicateur « cas suivis » ; compteurs par état : ST-08 |
| UI-04 fiche patient et parcours | **Intégrée** | `/patients/:id` (affinée par UI-32, UI-36) |
| UI-05 surveillance des procédures | **Intégrée** | `/surveillance/denominateurs` (dénominateurs, UI-41), critère d'exposition, taux sur le dénominateur « exposition » (`/analytique/rapports`, UI-42) |
| UI-06 isolements et transferts | **Intégrée** | `/patients/:id` (précautions, parcours), `/administration/precautions` (UI-36) |
| UI-07 alertes porteurs BMR | **Intégrée** | `/alertes` (indicateurs « à traiter », « émises »), `/administration/alertes` (UI-39) |
| UI-08 gestion des éclosions | **Intégrée** | `/eclosions` (indicateurs ouvertes, signaux, registre ; UI-40) |
| UI-09 flux et exceptions | **Intégrée** | `/administration/integration` (indicateurs flux surveillés, exceptions) |
| UI-10 échanges SI-SPIN | Bloquée | ST-07 (Q-07 : contrat SI-SPIN, ESV2) |
| UI-11 rapports analytiques | **Intégrée** | `/analytique/rapports` : taux d'un indicateur, courbe épidémique hebdomadaire ou quotidienne, ventilation par installation (UI-42) |
| UI-12 exports Microsoft | **Intégrée** | `/analytique/exports` (Excel, CSV, Word, PowerPoint ; ADR de ST-08, Apache POI) et exports d'un résultat (UI-42) |
| UI-13 règles et référentiels | **Intégrée** | `/administration/catalogues`, `/administration/surveillance` (UI-34, UI-37, UI-76) |
| UI-14 utilisateurs, rôles, accès | **Intégrée** | `/administration/acces` |
| UI-15 journal d'audit et sécurité | **Partielle** | `/administration/journal` : journal de configuration, versions, intégrité, export (UI-43) ; audit plateforme et accès anormaux : MT-09, ST-12 |
| UI-16 administration du tenant | À venir | MT-01 bis (console plateforme ; API livrée par MT-01) |
| UI-17 création et édition d'un cas | **Intégrée** | modales de déclaration et de correction (UI-38) |
| UI-18 saisie d'un événement dans la fiche | **Intégrée** | section « Événements » de `/patients/:id` : formulaires publiés du tenant, champs typés (UI-45) |
| UI-19 isolement | **Intégrée** | modales de précaution (ST-04) |
| UI-20 saisie d'un transfert | Par flux | transferts reçus par ADT (ST-01) ; aucune saisie manuelle prévue au Devis |
| UI-21 infection associée aux procédures | **Partielle** | expositions de la fiche patient et critère `EXPOSITION` des définitions (ST-03 bis) ; formulaire clinique dédié : MT-06 |
| UI-22 création et suivi d'une éclosion | **Intégrée** | `/eclosions/:id` (UI-40) |
| UI-23 exception de données | **Intégrée** | `/administration/integration` (messages en exception) |
| UI-24 validation d'un résultat microbiologique | **Intégrée** | résultats ORU (ST-01 bis) et décision sur le cas (`/surveillance/cas`) |
| UI-25 règle de surveillance | **Intégrée** | `/administration/surveillance` (définitions versionnées, ST-03) |
| UI-26 installations et unités | **Intégrée** | `/administration/installations` |
| UI-27 utilisateur et accès | **Intégrée** | `/administration/acces` |
| UI-28 formulaires et champs | **Intégrée** | `/administration/formulaires` : champs typés liés aux catalogues, versions, publication par une autre personne (UI-45) ; règles d'affichage conditionnel : hors portée |
| UI-29 connecteur et correspondances | **Intégrée** | `/administration/integration` (création : case « Installation déterminée par chaque message (flux consolidé) », ST-30 ; liste : mention « (flux consolidé) »), correspondances de `/administration/catalogues` |
| UI-30 extraction (migration) | Bloquée | ST-10 (Q-05) |
| UI-31 recherche patient | **Intégrée** | `/patients` |
| UI-32 à UI-92 | **Intégrées** | écrans des stories livrées (tableaux ci-dessus) |

## Écran UI-99 — déclarations SI-SPIN à saisir à la main (ST-76, 13 décembre 2026)

| Écran | Fichier | Exigence | Composants |
|---|---|---|---|
| UI-99 (A) « Déclarations à saisir dans SI-SPIN » (`/surveillance/declarations-a-saisir`, groupe Surveillance, permission `transmission.saisir`) : explication, tableau légendé et paginé des seules déclarations « à saisir » (préparée le, nature, lien « Ouvrir la fiche du patient » où lire les données à reporter — jamais un identifiant du patient dans la liste —, bouton « Marquer comme saisie ») ; état vide ; (B) modale native `<dialog>` de confirmation : la déclaration est marquée saisie au nom de la personne, à cette heure, et ne sera jamais envoyée ; (C) case « Saisir à la main les déclarations SI-SPIN » et son aide dans la désignation de UI-52 | `svg/UI-99_declarations_a_saisir_si_spin.svg` | E-115, E-117 (addenda 05), B.7.3, B.7.27 | `PageDeclarationsASaisir`, `ListeDeclarationsASaisir`, `ModaleConfirmationSaisie`, `DesignationTransmission` |
| UI-99 (D) deux sections : « À saisir » et « Refusées par SI-SPIN (en exception) » (motif du refus en plus, bouton « Marquer comme saisie ») ; chacune paginée, revenant à la dernière page qui existe encore après la saisie du dernier élément d'une page ; seules les déclarations destinées à SI-SPIN (ST-76 b) | `svg/UI-99_d_declarations_en_exception.svg` | E-115, E-117 | `PageDeclarationsASaisir`, `SectionDeclarations`, `ListeDeclarationsASaisir` |

## Écran UI-100 — comptes ODBC du tenant sur le schéma de rapports dé-identifié (ST-74, 14 décembre 2026)

| Écran | Fichier | Exigence | Composants |
|---|---|---|---|
| UI-100 (A) « Comptes ODBC (rapports) » (`/analytique/comptes-odbc`, groupe Analytique, permission `extraction.odbc.gerer`) : explication, point d'accès (serveur, port, base, schéma `rapports`), bouton « Créer un compte ODBC » désactivé au plafond avec son message, tableau légendé des comptes actifs (libellé, nom de connexion, créé le, mot de passe renouvelé le, « Renouveler le mot de passe : <libellé> », « Révoquer : <libellé> ») ; état vide ; (B) modale native `<dialog>` après création ou renouvellement : avertissement `role="status"`, nom, mot de passe et chaîne de connexion ODBC en lecture seule, montrés une seule fois ; (C) saisie du libellé et erreurs de champ ; (D) confirmations de renouvellement et de révocation | `svg/UI-100_comptes_odbc.svg` | B.2.5 ; E-118, E-119 (addenda 05) ; ADR 0064 | `PageComptesOdbc`, `TableauComptesOdbc`, `IdentifiantsOdbcRemis`, `ModaleCreationCompteOdbc`, `ModaleRenouvellementCompteOdbc`, `ModaleRevocationCompteOdbc` |
| UI-100 b (ST-77, 15 décembre 2026) (A) colonne « Mode » (Mot de passe, Entra ID), un bouton par mode offert (`PCI_ODBC_MODES`), aucun renouvellement pour un compte ENTRA ; (B) modale native `<dialog>` « Rattacher une identité Entra ID » : identité (nom d'utilisateur principal) et libellé, erreur sur le champ (`aria-invalid`), refus du serveur en `role="alert"` ; (C) chaîne de connexion `ActiveDirectoryInteractive` remise après rattachement | `svg/UI-100b_rattachement_entra.svg` | B.2.5 ; E-118, E-119 (addenda 05) ; ADR 0064 | `TableauComptesOdbc`, `LigneCompteOdbc`, `ActionsComptesOdbc`, `ModaleRattachementEntra`, `PointAccesOdbcDetails` |

## Écran UI-101 — Mon espace, thème de l'affichage (ST-78, 17 décembre 2026)

| Écran | Fichier | Exigence | Composants |
|---|---|---|---|
| UI-101 (A) « Mon espace » (`/mon-espace`, groupe Ensemble, sans permission) : explication, section « Apparence », groupe de boutons radio « Thème de l'affichage » (Celui de l'appareil par défaut, Clair, Sombre) avec l'aide de chaque option, appliqué dès le choix et annoncé par « Thème enregistré. » (`role="status"`) ; (B) bouton du bandeau « Thème sombre » / « Thème clair », sur chaque écran, qui propose le thème opposé à celui affiché | `svg/UI-101_mon_espace.svg` | WCAG 2.2 AA / SGQRI 008 3.0 (1.4.3, 1.4.11, 2.5.3, 4.1.3) | `PageMonEspace`, `BoutonTheme` |
