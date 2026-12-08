# Planificateur de traitement des stories — SQO-2627-034-L

> Tenu à jour à chaque story terminée. Une story n'est commencée que lorsque la précédente est **terminée** au sens de la
> définition de « terminé » (CLAUDE.md). Sources du besoin : [validation de l'appel d'offres](../01_analyse/03_validation_appel_offres.md),
> [exigences fonctionnelles](../02_exigences/01_exigences_fonctionnelles.md), [non fonctionnelles](../02_exigences/02_exigences_non_fonctionnelles.md).
> Dernière mise à jour : 19 novembre 2026 (addenda 01, grille de conformité, critères d'évaluation, bordereau de prix).
> Toutes les stories du planificateur sont livrées (ST-16, ST-07 c, MT-08 c, ST-08 bis, MT-11 et ST-15 le 20 novembre 2026 ; ST-18 et ST-19 le 21 novembre 2026 ; ST-20, ST-21, ST-22 et ST-23 le 24 novembre 2026, sur hypothèses documentées en attendant les réponses du client) ; restent les questions client ouvertes et les tirs de cadence.
> Scénarios d'acceptation par exigence (20 novembre 2026) : [inventaire complet](../04_roadmap/04_scenarios_exigences/README.md) des grilles A, B, EF/EFT et ENF ; 105 scénarios BDD exécutables (`backend/src/bdd`) et E2E complété (EFT-006).

## 1. Méthode appliquée à chaque story (une à la fois, sans multi-agent)

1. **Valider l'analyse contre le besoin du client** : chaque règle et critère rattaché à une exigence (EF, ENF, DV, CT) ; écart
   ou exigence orpheline → règle ou critère ajouté, ou découpage consigné ici.
2. **Valider l'ADR** de la story (options écartées, conséquences) ; ADR de projet si la décision est structurante.
3. Fiche complétée : règles vérifiables, critères, grille OWASP, plan de tests (classes réelles), maquette UI.
4. Implanter : backend (DDD / Clean / CQRS, Spring Data JPA pour tout nouveau module), frontend, migrations, permissions.
5. Tests : unitaires AAA, contrats (doublure **et** PostgreSQL), intégration API, E2E JSON ciblés (4 largeurs), plan JMeter + CSV.
6. Portes : `./mvnw verify` (couverture ≥ 96 % globale et par classe, 100 % domaine), `npm run verifier`, OpenAPI et SLO à jour.
7. Bilan avec chiffres réels ; suite E2E complète, PIT et tirs JMeter signalés « prévus en fin de semaine ».

## 2. État d'avancement

| Rang | Story | Statut | Exigences couvertes | Fiche |
|---|---|---|---|---|
| — | MT-02 — contexte tenant, RLS | **Livrée** (squelette) | MT-CA-1 à 4, ENF-021 | [ADR 0004](../../adr/0004-multi-locataire-base-partagee-rls.md) |
| 1 | ST-13 — identifiants patient | **Livrée** | EF-023 à EF-027, ENF-022 | [fiche](ST-13/01_story_et_analyse.md) |
| 2 | MT-03 — installations, unités | **Livrée** | EF-007, C-09 | [fiche](MT-03/01_story_et_analyse.md) |
| 3 | MT-04 — catalogues, correspondances | **Livrée** | EF-016, EF-019, C-09, Q-34 | [fiche](MT-04/01_story_et_analyse.md) |
| 4 | MT-01 — tenants (API console) | **Livrée** | C-05 (tenant de formation), ENF-027 partiel | [fiche](MT-01/01_story_et_analyse.md) |
| 5 | MT-07 / ST-09 — utilisateurs, rôles, portées | **Livrée** | EF-014, EF-017, ENF-022 | [fiche](MT-07/01_story_et_analyse.md) |
| 6 | ST-01 — flux ADT | **Livrée** | EF-011, EF-012, EF-018, ENF-021 | [fiche](ST-01/01_story_et_analyse.md) |
| 7 | ST-01 bis — résultats ORU^R01 | **Livrée** | EF-012, EF-018, C-06 | [fiche](ST-01-bis/01_story_et_analyse.md) |
| 8 | ST-04 — parcours, précautions | **Livrée** | EF-004, EF-006 (partiel), EF-018, EF-020 | [fiche](ST-04/01_story_et_analyse.md) |
| 9 | **ST-03** — définitions versionnées et évaluation | **Livrée** (11 novembre 2026) | EF-001, EF-002, EF-003, EF-016, EF-019 | [fiche](ST-03/01_story_et_analyse.md) |
| 10 | **ST-02** — validation des cas **et déclaration manuelle** | **Livrée** (11 novembre 2026) | EF-001, EF-002, EF-014, EF-018 | [fiche](ST-02/01_story_et_analyse.md) |
| 11 | **ST-05** — porteurs de BMR et alertes | **Livrée** (11 novembre 2026 ; CA-4 courriel → MT-08) | EF-006, EF-004 | [fiche](ST-05/01_story_et_analyse.md) |
| 12 | **ST-06** — éclosions | **Livrée** (12 novembre 2026 ; signal par installation tant que le cas ne porte pas l'unité) | EF-005, EF-021, EF-008 (ligne du temps, courbe) | [fiche](ST-06/01_story_et_analyse.md) |
| 13 | **ST-03 bis** — expositions et dénominateurs | **Livrée** (12 novembre 2026 ; expositions saisies, interfaces GIC / Renal insight : Q-04) | EF-003, EF-008 | [fiche](ST-03-bis/01_story_et_analyse.md) |
| 14 | **ST-08** — indicateurs, courbes, exports | **Livrée** (12 novembre 2026 ; formules du tenant en attendant Q-01, Apache POI) | EF-007, EF-008, EF-009, ENF-022 | [fiche](ST-08/01_story_et_analyse.md) |
| 15 | **MT-05** — journal et versions de la configuration | **Livrée** (12 novembre 2026 ; approbation généralisée → MT-06) | EF-018, EF-019, ENF-025 | [fiche](MT-05/01_story_et_analyse.md) |
| 16 | **MT-06 a** — menus et tableaux de bord adaptés au rôle | **Livrée** (12 novembre 2026) | EF-015, EF-022 | [fiche](MT-06/01_story_et_analyse.md) |
| 16 bis | **MT-06 b** — formulaires d'événement configurables (UI-18, UI-28) | **Livrée** (12 novembre 2026 ; champs conditionnels hors portée) | EF-014, EF-015, EF-019 | [fiche](MT-06/01_story_et_analyse.md#découpage-12-novembre-2026) |
| 17 | **MT-08 a** — notifications par courriel | **Livrée** (12 novembre 2026 ; SMTP fourni par l'exploitation, ADR 0014) | ST-05 CA-4, ENF-022 | [fiche](MT-08/01_story_et_analyse.md) |
| 17 bis | **MT-08 b** — rétention par catégorie | **Livrée** (12 novembre 2026 ; traces techniques et de preuve, aucune durée par défaut ; dossiers cliniques : Q-11, ADR 0015) | ENF-023, Q-11 | [fiche](MT-08/01_story_et_analyse.md#découpage-12-novembre-2026) |
| 18 | **MT-09 a** — export complet d'un tenant | **Livrée** (12 novembre 2026 ; ADR 0016, identifiants en clair par le module patient) | ENF-027 | [fiche](MT-09/01_story_et_analyse.md) |
| 18 bis | **MT-09 b** — destruction attestée d'un tenant | **Livrée** (12 novembre 2026 ; base effacée, double validation, attestation ; sauvegardes : rotation déclarée en attendant Q-48 ; écran avec MT-01 bis) | ENF-029 | [fiche](MT-09/01_story_et_analyse.md#découpage-12-novembre-2026) |
| 18 ter | **MT-09 c** — dossier de preuves de vérification | **Livrée** (12 novembre 2026 ; consultations, isolement calculé sur la base, dossier ZIP) | ENF-025 | [fiche](MT-09/01_story_et_analyse.md#découpage-12-novembre-2026) |
| 19 | **MT-02 bis** — journalisation corrélée (MDC) | **Livrée** (12 novembre 2026 ; JSON ECS hors local, tâches planifiées isolées par tenant) | ENF-028 (preuve), normes §3.4 | [fiche](MT-02-bis/01_story_et_analyse.md) |
| 19 ter | **MT-02 ter** — connexion de démonstration et garde de session | **Livrée** (13 novembre 2026 ; correctif : session expirée affichant les pages) | ENF-021, MT-02 | [fiche](MT-02-ter/01_story_et_analyse.md) |
| 20 | **MT-01 bis** — écran de la console plateforme | **Livrée** (12 novembre 2026 ; portée plateforme côté client, destruction à deux personnes) | MT-01, MT-09 b | [fiche](MT-01-bis/01_story_et_analyse.md) |
| 21 | **ST-12 a** — événements de sécurité (détection, registre, signalement) | **Livrée** (12 novembre 2026 ; seuils du tenant, six rubriques de CT-10.15.04, rapport post-événement) | ENF-028, CT SLA | [fiche](ST-12/01_story_et_analyse.md) |
| 21 bis | **ST-12 b** — SLI par tenant (métriques étiquetées, Prometheus) | **Livrée** (12 novembre 2026 ; supervision et alertes : outil de l'exploitation) | ENF-008, ENF-009 | [fiche](ST-12/01_story_et_analyse.md) |
| 22 | ST-07 a — boîte d'envoi des transmissions (générique) | **Livrée** (12 novembre 2026 ; destination SI-SPIN non configurée : Q-07) | EF-010, EF-011 | [fiche](ST-07/01_story_et_analyse.md) |
| 22 bis | **ST-07 b** — canal SI-SPIN et accusés | **Livrée en version de base** (18 novembre 2026 ; format provisoire et accusé synchrone, ADR 0022 ; à réviser avec Q-07) | EF-010, EF-011 | [fiche](ST-07/01_story_et_analyse.md) |
| 23 | **ST-10** — migration | **Livrée en version de base** (18 novembre 2026 ; lots HL7 rejoués dans la réception, ADR 0023 ; volumes à confirmer avec Q-05) | EF-013, C-04 | [fiche](ST-10/01_story_et_analyse.md) |
| 24 | **MT-10 a** — modules activables par tenant | **Livrée** (17 novembre 2026 ; E2E complète à relancer sur poste libre) | EFT-008, C-08 | [fiche](MT-10/01_story_et_analyse.md) |
| 24 bis | **MT-10 b** — offres et quotas de licences | **Livrée** (18 novembre 2026 ; licence nommée = utilisateur actif, ADR 0020) | DV-p.8, C-08 | [fiche](MT-10/01_story_et_analyse.md) |
| 24 ter | **MT-10 c** — préfacturation des tenants | **Livrée** (18 novembre 2026 ; utilisation relevée au calcul, ADR 0021) | EFT-008 | [fiche](MT-10/01_story_et_analyse.md) |
| 25 | ST-13 bis — sexe du patient (catalogue du tenant, HL7 PID-8, saisie) | **Livrée** (19 novembre 2026 ; désignation tenue par `referentiel`, journalisée) | EF-023, SI-SPIN | [fiche](ST-13-bis/01_story_et_analyse.md) |
| 26 | **ST-07 c** — SI-SPIN en HL7 v2 provisoire avec date de naissance, dossier et sexe | **Livrée en version de base** (20 novembre 2026 ; dossier = identifiant de l'installation, H-7 ; version et transport : Q-51) | EF-010, EF-011 | [fiche](ST-07/01_story_et_analyse.md) |
| 27 | **MT-08 c** — conservation par famille (clinique, surveillance PCI, administratif, audit), archivage et disposition tracés | **Livrée en version de base** (20 novembre 2026 ; schéma d'archive dédié, ADR 0031 ; catégories surveillance et laboratoire : Q-53) | ENF-023, A-4, B.9.3, B.6.6, B.6.7 | [fiche](MT-08/01_story_et_analyse.md) |
| 28 | **ST-17** — recherche avancée et recherche de contacts (nosocomial / communautaire, contacts intrahospitaliers, alerte au retour d'un contact) | **Livrée** (19 novembre 2026) | A.2.1, critères 3 et 5 | [analyse](../reponses/03_analyse_pieces_manquantes.md) |
| 29 | ST-14 — authentification Active Directory / LDAP, fin de session par inactivité paramétrable, verrouillage | **Livrée** (19 novembre 2026 ; Keycloak fédéré en LDAP, ADR 0026) | B.8.3, B.8.5, B.8.6, B.10.19, critère 6 | [analyse](../reponses/03_analyse_pieces_manquantes.md) |
| 30 | ST-16 — séjour enrichi (médecin, spécialité, diagnostic, raison d'admission) ; taux par médecin et par période financière | **Livrée** (ST-16 a le 19, ST-16 b le 20 novembre 2026, versions de base ; ST-16 a' et b' reportés : tri par sexe et âge, axe unité, exports ventilés) | B.7.11, A.1.5, A.1.8, A.7.1, A.7.2 | [analyse](../reponses/03_analyse_pieces_manquantes.md) |
| 31 | **ST-15** — réception HL7 par MLLP | **Livrée en version de base** (20 novembre 2026 ; ADR 0030 ; UI-67 ; Q-51, Q-69, Q-66 ouvertes) | B.7.1 | [fiche](ST-15/01_story_et_analyse.md) |
| 32 | **ST-08 bis** — export PDF | **Livrée en version de base** (20 novembre 2026 ; PDF balisé PDF/UA visé, ADR 0028 ; validation veraPDF manuelle à faire) | B.2.4, critère 6 | [analyse](../reponses/03_analyse_pieces_manquantes.md) |
| 33 | **MT-11** — aide contextuelle par écran | **Livrée** (20 novembre 2026 ; ADR 0029 ; UI-65, UI-66) | B.1.16, critère 5 | [fiche](MT-11/01_story_et_analyse.md) |
| 34 | **ST-18** — taux de réadmission (30 jours par défaut, délai paramétrable) | **Livrée** (21 novembre 2026 ; UI-68) | A.4.11 | [fiche](ST-18/01_story_et_analyse.md) |
| 35 | **ST-19** — rapport des événements cliniques (complications DACD : colectomies, décès) | **Livrée** (21 novembre 2026 ; UI-69 ; alerte sur complication à paramétrer, mortalité : Q-13) | A.4.12, A.1.2.7 | [fiche](ST-19/01_story_et_analyse.md) |
| 36 | **ST-20** — séjours triés et filtrés selon le sexe et l'âge à l'admission (profil reçu par l'ADT, ADR 0032) | **Livrée** (24 novembre 2026 ; UI-62 mis à jour ; hypothèses à confirmer : Q-13, Q-54, Q-76) | A.7.2 | [fiche](ST-20/01_story_et_analyse.md) |
| 37 | **ST-21** — interventions (chirurgien, type de chirurgie) et taux d'ISO ventilés par intervention (ADR 0033) | **Livrée** (24 novembre 2026 ; fiche patient et UI-63 mis à jour ; par pathogène : Q-79) | A.1.7.3, A.4.7, A.1.3 | [fiche](ST-21/01_story_et_analyse.md) |
| 38 | **ST-22** — décès du patient et rapport de mortalité (cause, imputabilité, statut de porteur, cas des 30 jours ; ADR 0034) | **Livrée** (24 novembre 2026 ; fiche patient, UI-71 ; ADT et nomenclature : Q-74) | A.4.6, A.4.8 | [fiche](ST-22/01_story_et_analyse.md) |
| 39 | **ST-23** — alerte sur complication : formulaires désignés et notification courriel (ADR 0035) | **Livrée** (24 novembre 2026 ; UI-72 ; hypothèses à confirmer : Q-73) | A.4.12, A.1.2.7 | [fiche](ST-23/01_story_et_analyse.md) |
| 40 | **ST-24** — taux ventilé par pathogène : organismes du résultat déclencheur, dénominateur global (hypothèse Q-83) | **Livrée** (25 novembre 2026) | A.4.7, A.7.5, B.2.6 |
| 41 | **ST-27** — taux ventilé croisé avec les périodes financières : forage axe × période (hypothèses Q-84) | **Livrée** (26 novembre 2026) | A.7.5, B.2.6 | [fiche](ST-27/01_story_et_analyse.md) |
| 42 | **ST-28** — statut de porteur renvoyé au système d'admission : boîte d'envoi, destination `ADMISSION`, HL7 `ADT^A08` provisoire (ADR 0038, hypothèses Q-81) | **Livrée** (26 novembre 2026) | A.4.3, EF-006 | [fiche](ST-28/01_story_et_analyse.md) |
| 43 | **ST-29** — historique des admissions chargé depuis un CSV décrit par le tenant (addenda 02, B-27 ; ADR 0023 révisé ; hypothèses Q-86) | **Livrée** (1er décembre 2026) | EF-013, B.6.10, B.7.11 | [fiche](ST-29/01_story_et_analyse.md) |
| 44 | **ST-30** — installation déterminée par message pour un flux d'admission consolidé (addenda 02, B-22 ; hypothèses Q-87) | **Livrée** (1er décembre 2026) | B.7.2, B.7.5, B.7.14, EF-012 | [fiche](ST-30/01_story_et_analyse.md) |
| 45 | **ST-37** — chirurgien de l'intervention choisi dans le catalogue désigné par le tenant, taux d'ISO ventilé par chirurgien nommé (addenda 03, C-71 / Q-79 ; ADR 0046) | **Livrée** (4 décembre 2026) | A.1.7.3, A.4.7 | [fiche](ST-37/01_story_et_analyse.md) |
| 46 | **ST-51** — rendez-vous eRDV reçus en HL7 SIU (`S12` à `S15`, `S26` sans effet) et avis « porteur attendu en clinique » (addenda 04, D-101 ; ADR 0054 ; hypothèses Q-116) | **Livrée** (7 décembre 2026 ; UI-92) | Devis (Interfaces), EF-006, B.7.1 | [fiche](ST-51/01_story_et_analyse.md) |
| — | ST-11 — formation | Hors logiciel (tenant de formation livré par MT-01) | C-05 | [fiche](ST-11/01_story_et_analyse.md) |

## 3. Validation des analyses restantes au regard du besoin du client (11 novembre 2026)

| Story | Écart constaté par rapport au besoin | Correction retenue |
|---|---|---|
| ST-03 | **EF-001 « temps réel »** : la fiche ne dit pas *quand* une définition est évaluée. | Évaluation **déclenchée par l'arrivée d'un résultat** (ST-01 bis) ; le candidat naît dans la même minute, jamais confirmé (ST-02). |
| ST-03 | Rang 2 (approbation par une autre personne) dépendait de MT-05, non livré. | Le cycle brouillon → approuvée → publiée **des définitions** est livré dans ST-03 ; MT-05 généralise ensuite au reste de la configuration. |
| ST-03 | **EF-002** cite des programmes sans résultat de laboratoire (gastroentérite, influenza clinique, **surveillance syndromique**). | Ils passent par la **déclaration manuelle** (ajoutée à ST-02) ; ST-03 se limite aux critères calculables. |
| ST-03 | **EF-003** (PAV, bactériémies sur cathéter d'hémodialyse, infections urinaires sur sonde, ISO) exige des **expositions** (dispositifs, interventions) qu'aucune story ne collecte. | Nouvelle story **ST-03 bis** (expositions saisies ou reçues, dénominateurs) ; GIC et Renal insight restent la question Q-04. Patients-jours calculés depuis les séjours (ST-01). |
| ST-02 | **EF-014** « création, modification et validation » : la fiche ne couvre que la validation. | Ajout de la **déclaration manuelle d'un cas** (programme, patient, installation, date) et de sa modification avant décision. |
| ST-02 | Dépendance MT-06 (workflow) non livrée. | Workflow **minimal configurable** (états, transitions, motifs = données du tenant) dans `surveillance` ; MT-06 le généralise. |
| ST-05 | EF-006 : « pendant tout leur parcours » ; la fiche suppose un portage issu d'un cas confirmé seulement. | Portage créé depuis un cas confirmé **ou** déclaré manuellement ; alerte aussi à l'**admission** via ADT (ST-01) ; lien avec les précautions de ST-04 (proposition de précaution). |
| ST-05 | Canal courriel M365 non confirmé. | Notification **dans l'application** d'abord ; canal courriel derrière un port (MT-08), contenu sans identifiant (CA-4). |
| ST-06 | **EF-008** « lignes du temps, courbes épidémiologiques » : la fiche n'en parle pas. | Ligne du temps et courbe épidémique **de l'éclosion** ajoutées (cas par date de début) ; les courbes générales relèvent de ST-08. |
| ST-08 | EF-008 cite courbes épidémiologiques et lignes du temps ; la fiche ne parle que de taux. | Ajout : courbe épidémique par programme et période, ventilation installation / unité (**EF-007**). |
| ST-08 | Définitions officielles des taux absentes (Q-01, INSPQ). | Formules = données du tenant (numérateur : définition ST-03 ; dénominateur : ST-03 bis) ; aucune formule figée. |
| ST-08 | Formats Word / PowerPoint : bibliothèque à choisir. | Tranché : [ADR de ST-08](ST-08/02_ADR.md) (Apache POI 5.4 : XLSX, DOCX, PPTX ; CSV maison). |
| Transverse | **ENF-023, ENF-027, ENF-029** (rétention, export complet, destruction) : aucune story métier. | MT-08 et MT-09 placés avant la livraison ; ENF-025 (preuves exportables) avec MT-05 et MT-09. |
| Transverse | **ENF-028** (événement de sécurité, détection d'accès anormal). | Part logicielle de ST-12 et MT-02 bis (journal corrélé). |
| Transverse | **EF-022** vues par rôle (microbiologiste, gestionnaire). | Tableaux de bord configurables : MT-06. |

## 4. Questions ouvertes qui bornent le périmètre

| Question | Bloque | Hypothèse de travail |
|---|---|---|
| Q-01 grille A/B officielle | Rattachement final des énoncés | Exigences du Devis et du Contrat |
| Q-04 GIC, Renal insight, Medurge | **Répondue (A-7)** : souhaitables, non obligatoires | Saisie manuelle des expositions ; interfaces en option (Q-60) |
| Q-05 extractions historiques | **Répondue (A-4, A-8)** : 2 ans, 3 systèmes d'admission, depuis eClinibase | Lots HL7 rejoués (ADR 0023) ; forme et volumes : Q-52 |
| Q-07 SI-SPIN, ESV2 | **Partielle (A-10)** : HL7 ; version, transport : Q-51 | Message HL7 v2 provisoire (ST-07 c, ADR 0022 révisé) |
| Q-11 politiques de gouvernance | **Partielle (A-4)** : quatre familles, archivage, disposition tracée ; calendrier : Q-53 | MT-08 c ; durées configurables, aucune valeur par défaut |

## 5. Risques d'outillage relevés pendant le traitement

| Risque | Constat (11 novembre 2026) | Traitement |
|---|---|---|
| Tenant de démonstration saturé par les E2E | 198 installations créées par les tirs successifs, pour un référentiel borné à 200 : écran Installations lent (délais axe-core), MT-03 en échec intermittent ; collisions de codes aléatoires à 4 chiffres. | Gabarits élargis à 6 chiffres ; ST-02 et ST-05 réutilisent une installation **fixe** (`installationFixe`). Reste à faire : tenant E2E dédié, recréé à chaque tir de nuit (MT-01 le permet), et migration des anciens scénarios vers des structures fixes. |
| Tenant de démonstration au-delà de la borne (12 novembre 2026) | 244 installations pour une liste bornée à 200 : une installation créée n'est plus listée (MT-03 CA-4, MT-04 CA-7 en échec). | **Base E2E dédiée** `pci_e2e`, recréée avant le tir (`PCI_BASE=pci_e2e`, commande dans CLAUDE.md) : 176/176 aux 4 largeurs. La borne de 200 du référentiel des installations reste à confronter au besoin réel de Santé Québec Outaouais (MT-03). |
| Test d'ordre instable | Deux décisions au même horodatage, triées ensuite par UUID aléatoire. | Test corrigé (horodatages distincts) ; l'ordre métier reste horodatage puis identifiant. |

