# Scénarios — grille de conformité A (exigences fonctionnelles du client)

> Une ligne par critère de la [grille de conformité](../../00_sources/07_criteres_de_conformite.md) (annexe 7.00). Le scénario est
> exprimé en « Étant donné · Lorsque · Alors » ; la colonne **Vérification** nomme le test qui le prouve. Légende, modes de
> vérification et exécution : [README](README.md).
>
> **Matrice exécutable.** `e2e/donnees/exigences-fonctionnelles.json` relie chaque critère à ses spécifications Playwright ;
> `a00-exigences-fonctionnelles.spec.ts` échoue si un critère de l'annexe n'est cité par aucune spécification. Exécution par
> critère : `outils/tests.sh e2e:exigences A.4.1` ([scénarios ajoutés le 8 décembre 2026](../../../../e2e/scenarios/exigences-a-completes.md)).

## A.1 — Surveillance hospitalière et en CHSLD

| Critère | Exigence (résumé) | Scénario | Vérification | Statut |
|---|---|---|---|---|
| A.1.1 | Surveillance en temps réel des BMR et autres pathogènes, alerte visuelle ; analyses rétrospectives et prospectives | Une définition publiée · un résultat de laboratoire conforme arrive · un cas **candidat** naît aussitôt et figure à la file de surveillance (alerte visuelle) ; l'indicateur de la période le compte (rétrospectif). | BDD `01-surveillance` « Un résultat conforme crée un cas candidat » ; E2E `st03-surveillance` | ✅ |
| A.1.2 | Surveillance de l'intégralité des processus SI-SPIN | Pour chaque programme SI-SPIN du catalogue du tenant · une définition en est publiée · elle s'applique aux résultats reçus, sans code. | BDD `01-surveillance` « Plan : chaque programme SI-SPIN » ; E2E `a51-surveillance-programmes` | ✅ |
| A.1.2.1 | Bactériémies nosocomiales pan-hospitalières, alerte visuelle | Programme « Bactériémies » · hémoculture positive reçue · cas candidat du programme. | BDD `01-surveillance` (exemple BACTERIEMIE) ; E2E `ef002-programmes` | ✅ |
| A.1.2.2 | Bactériémies sur cathéter central aux soins intensifs | Programme « Bactériémies sur cathéter central » et exposition « cathéter central » aux SI · hémoculture positive · cas candidat ; jours-cathéter au dénominateur. | BDD `01-surveillance` (exemple BAC-CVC) ; E2E `st03bis-expositions` | ✅ |
| A.1.2.3 | Bactériémies sur accès veineux en hémodialyse | Programme « Bactériémies en hémodialyse » à l'unité HEMO · résultat positif · cas candidat. | BDD `01-surveillance` (exemple BAC-HEMO) ; E2E `ef003-procedures` | ✅ |
| A.1.2.4 | SARM (infection et colonisation) | Programme SARM · dépistage positif · cas candidat ; colonisation et infection sont des états du catalogue. | BDD `01-surveillance` (exemple SARM) ; E2E `a51-surveillance-programmes` | ✅ |
| A.1.2.5 | ERV (infection et colonisation) | Programme ERV · dépistage positif · cas candidat. | BDD `01-surveillance` (exemple ERV) ; E2E `a51-surveillance-programmes` | ✅ |
| A.1.2.6 | BGNPC (infection et colonisation) | Programme BGNPC · résultat positif · cas candidat. | BDD `01-surveillance` (exemple BGNPC) ; E2E `a51-surveillance-programmes` | ✅ |
| A.1.2.7 | Complications DACD (décès, colectomies) | Formulaire « complication DACD » publié par l'organisation · trois complications saisies · le rapport les compte par issue (2 colectomies, 1 décès), sans renseignement nominatif. | BDD `02-indicateurs` « Les complications DACD sont comptées par issue… » ; INT `RapportEvenementsControllerTest` ; E2E `mt06b-formulaires`, `st19-evenements` | ✅ |
| A.1.2.8 | Résultats COVID-19 reçus en texte | Programme COVID-19 · résultat ORU dont l'observation est textuelle (« Détecté ») · cas candidat. | BDD `01-surveillance` « Un résultat textuel déclenche la définition » ; E2E `a51-surveillance-programmes` (COVID-19, observation ST « DETECTE ») | ✅ |
| A.1.2.9 | BGNMR (infection et colonisation) | Programme BGNMR · résultat positif · cas candidat. | BDD `01-surveillance` (exemple BGNMR) ; E2E `a51-surveillance-programmes` | ✅ |
| A.1.3 | Infections de sites opératoires (souhaitable) | Programme ISO et exposition « intervention » · cas déclaré · compté par type de chirurgie. | BDD `01-surveillance` (exemple ISO), `02-indicateurs` « Le taux d'ISO se ventile par chirurgien… » ; E2E `st21-interventions` (ST-21, ADR 0033) | ✅ intervention saisie ; flux GIC : Q-60 |
| A.1.4 | Infections urinaires associées | Programme « IU sur sonde » et exposition « sonde urinaire » · cas déclaré · compté avec ses jours-sonde. | BDD `01-surveillance` (exemple IU-SONDE) ; E2E `ef003-procedures` | ✅ |
| A.1.5 | Taux d'incidence en temps réel par unité, médecin, groupe de patients | Indicateur publié · cas rattachés à leur séjour · taux ventilé par unité, par médecin, par spécialité. | BDD `02-indicateurs` « Ventilation par axe » ; E2E `st16-taux-ventiles`, `a15-ventilation-specialite` | ✅ |
| A.1.6 | Pathogènes émergents, BGN résistants, ESKAPE, influenza, gastro, COVID-19, complications | Le tenant ajoute un programme « pathogène émergent » au catalogue · publie sa définition · les résultats suivants sont surveillés sans redéploiement. | BDD `01-surveillance` « Un nouveau programme est surveillé sans redéploiement » ; E2E `a51-surveillance-programmes` (Candida auris) | ✅ |
| A.1.7 | Isolements en établissement en temps réel ; exemples de tableaux | Précaution déclarée à l'admission · tableau des précautions actives par unité · levée → historique. | BDD `04-parcours-patients` « Précautions actives » ; E2E `st04-parcours` | ✅ |
| A.1.7.1 | Rapports exportables : nombres absolus et taux par unité, service, médecin, chirurgie, groupe | Indicateur calculé · ventilé · exporté en XLSX/CSV/DOCX/PPTX/PDF · nombres et taux présents. | BDD `02-indicateurs` « Exports par format » ; E2E `ef009-formats` | ✅ |
| A.1.7.2 | Courbes épidémiologiques, graphiques et tableaux exportables (BMR, PAV, bactériémies) | Cas de plusieurs semaines · courbe hebdomadaire demandée · points par semaine ; export du tableau. | BDD `02-indicateurs` « Courbe épidémiologique » ; E2E `st08-indicateurs`, `a74-comparaison-courbes` | ✅ |
| A.1.7.3 | Numérateurs et dénominateurs par service, unité, procédure, chirurgie, chirurgien | Expositions déclarées · dénominateurs de la période · jours-présence et jours-procédure par unité. | E2E `st03bis-expositions`, `ef003-procedures`, `st21-interventions`, `st37-chirurgien` ; BDD `02-indicateurs` (chirurgien, type de chirurgie : ST-21, ADR 0033) | ✅ (type de chirurgie saisi ; chirurgien choisi dans le catalogue désigné par le tenant, nommé par le référentiel : ST-37, ADR 0046, réponse C-71) |
| A.1.8 | Taux par 1 000 / 10 000 jours-présence, par service, médecin, unité, établissement, période financière, année | Calendrier financier en 13 périodes · taux ventilé par période financière, multiplicateur 1 000 ou 10 000. | BDD `02-indicateurs` « Taux par période financière » ; E2E `st16-taux-ventiles` | ✅ |

## A.2 — Facteurs de risque

| Critère | Exigence (résumé) | Scénario | Vérification | Statut |
|---|---|---|---|---|
| A.2.1 | Facteurs de risque (contacts, temps d'exposition, croisement) ; alertes personnalisables au retour d'un cas contact | Un patient recensé contact d'un porteur · il est réadmis · une alerte « retour de contact » est émise selon le seuil du tenant. | BDD `03-porteurs-alertes` « Retour d'un contact » ; E2E `st17-contacts` | ✅ |

## A.3 — Normes SPIN

| Critère | Exigence (résumé) | Scénario | Vérification | Statut |
|---|---|---|---|---|
| A.3.1 | Normes et nomenclature SPIN | Le catalogue du tenant porte les codes SPIN · les définitions et exports les emploient. | BDD `01-surveillance` (programmes du jeu = nomenclature SPIN) ; documentation des catalogues; E2E `a31-nomenclature-spin` (catalogues à la nomenclature SPIN, jeu de référence traduit et importé) | ✅ catalogue SPIN du tenant (hypothèse : nomenclature officielle chargée par import du catalogue, Q-07) |
| A.3.2 | Classifier selon SPIN et transmettre automatiquement | Un cas décidé dans l'état déclencheur · une transmission vers SI-SPIN est préparée sans saisie. | BDD `06-interoperabilite` « Transmission SI-SPIN » ; E2E `st07a-transmissions`, `st44-simulateurs` | ✅ transmission préparée et distribuée ; format HL7 provisoire (ADR 0022, hypothèse Q-07) |
| A.3.3 | Interface fonctionnelle SPIN testée avec succès | Destination SI-SPIN configurée · transmission distribuée · accusé consigné ; destination absente → en attente. | E2E `st44-simulateurs` (accusés AA et AE) ; intégration `DistribuerTransmissions` | ✅ sur simulateur SI-SPIN (ST-44) ; environnement ESV2 réel : Q-70 |
| A.3.4 | Cadre de référence des infections nosocomiales | Définitions versionnées révisables par le tenant. | Documentation (guide des définitions) ; ORG; E2E `a52-revision-definition` (version révisée à l'écran, publiée par une autre personne) | ✅ |
| A.3.5 | Intégrer les mises à jour INSPQ avant leur entrée en vigueur | Une nouvelle version de définition est publiée avec une date d'effet future · elle s'applique à partir de cette date. | BDD `01-surveillance` « Révision d'une définition »; E2E `ef019-regles` (version à date d'effet future sans effet avant elle, ST-62) | ✅ |

## A.4 — Organismes résistants, rapports

| Critère | Exigence (résumé) | Scénario | Vérification | Statut |
|---|---|---|---|---|
| A.4.1 | Comptabiliser les patients colonisés ou infectés par un organisme résistant | Cas SARM colonisé et infecté · statistiques de surveillance · comptes par état. | BDD `02-indicateurs` « Le taux d'un indicateur est calculé… » (cas confirmés comptés); E2E `a41-organismes-resistants` (numérateur = patients porteurs déclarés) | ✅ |
| A.4.2 | Marquage « tag » manuel ou automatique des porteurs | Portage déclaré à la main ou né d'un cas · le patient est marqué porteur · alerte à la réadmission. | BDD `03-porteurs-alertes` « Marquage porteur » ; E2E `st05-portages` | ✅ |
| A.4.3 | Synchronisation bidirectionnelle avec l'admission (souhaitable) | Entrant : ADT reçu, alerte à l'admission d'un porteur (ST-05) · sortant : chaque marquage et levée de portage renvoyé au système d'admission par la boîte d'envoi (ST-28, ADR 0038). | BDD `03-porteurs-alertes` « renvoyé au système d'admission » ; E2E `st07a-transmissions` (activation) ; intégration `CanalAdmissionAdaptateurTest` | ✅ format HL7 `ADT^A08` provisoire (hypothèse Q-81) |
| A.4.4 | Nombre total et taux des organismes multirésistants | Indicateur « BMR » publié · taux et numérateur de la période. | BDD `02-indicateurs` « Taux d'un indicateur »; E2E `a41-organismes-resistants` (numérateur et taux de la période) | ✅ |
| A.4.5 | Interroger toutes les installations, filtrer par infection, installation, unité, service, médecin | Cas de deux installations · statistiques filtrées par installation · ventilation par unité et par médecin. | BDD `02-indicateurs` « Ventilation par axe » ; E2E `a15-ventilation-specialite`, `ef017-portee-installation` | ✅ |
| A.4.6 | Mortalité liée aux infections (souhaitable) | Décès déclaré dans la fiche (ST-22) · rapport de mortalité : décès associés à un cas nosocomial des 30 jours précédents, décès attribuables, filtre par installation. | BDD `02-indicateurs` « Le rapport de mortalité montre la cause… » ; INT `MortaliteControllerTest` ; UNIT `RapportMortaliteTest`, `LienInfectionTest` ; E2E `st22-mortalite` | ✅ (hypothèses Q-74) |
| A.4.7 | Taux d'infections de sites chirurgicaux par site, par pathogène | Indicateur ISO ventilé par spécialité. | BDD `02-indicateurs` (ventilation par chirurgien, type de chirurgie, ST-21, et par pathogène, ST-24) ; E2E `st21-interventions`, `st37-chirurgien` | ✅ par site (type de chirurgie), par chirurgien nommé (ST-37, permission `analytique.ventiler-medecin`) et par pathogène (organismes du résultat déclencheur, hypothèse Q-83) |
| A.4.8 | Rapport de mortalité (souhaitable) | Ligne par décès : cause, imputabilité, portages actifs le jour du décès, cas des 30 jours ; filtre par installation ; second décès refusé (`mortalite.deces-deja-declare`). | BDD `02-indicateurs` (2 scénarios) ; INT `MortaliteControllerTest`, contrats `DecesContrat`, `StatutPorteurContrat`, `DiagnosticsPatientsContrat` ; E2E `st22-mortalite` | ✅ (hypothèses Q-74) |
| A.4.9 | Taux d'infections dus aux organismes résistants et multirésistants | Indicateur par programme résistant · taux de la période. | BDD `02-indicateurs` « Taux d'un indicateur »; E2E `a41-organismes-resistants` (taux restreint aux cas confirmés) | ✅ |
| A.4.10 | Rapport de durée d'hospitalisation (souhaitable) | Séjours clos · durée moyenne par unité. | BDD `04-parcours-patients` « Les séjours d'une installation se filtrent par durée d'hospitalisation » ; E2E `a410-sejours-duree` | ✅ |
| A.4.11 | Taux de réadmission < 30 jours (souhaitable) | Patient sorti de Hull puis réadmis à Gatineau 12 jours plus tard · taux à 30 jours de 100 %, à 7 jours de 0 % ; détail sans renseignement nominatif. | BDD `04-parcours-patients` « Une réadmission à Gatineau… » ; INT `ReadmissionsControllerTest` ; E2E `st18-readmissions` | ✅ |
| A.4.12 | Complications (colectomies, mortalité post-DACD) avec alertes (souhaitable) | Rapport des événements (ST-19) : formulaire, champ de liste, installation, période · répartition et détail paginé ; période inversée refusée (`evenement.rapport.periode-invalide`). | BDD `02-indicateurs` (2 scénarios) ; INT `RapportEvenementsControllerTest` ; E2E `st19-evenements`, `st23-alerte-complication` | ✅ rapport ; ✅ alerte par courriel à la saisie d'un formulaire désigné (ST-23, hypothèses Q-73) |
| A.4.13 | Indicateurs personnalisables (conformité, incidence) (souhaitable) | Le tenant crée un indicateur (formule) · le révise · le résultat porte sa version. | BDD `02-indicateurs` « Indicateur personnalisé et révision » ; E2E `st08-indicateurs` | ✅ |

## A.5 — Surveillance automatisée

| Critère | Exigence (résumé) | Scénario | Vérification | Statut |
|---|---|---|---|---|
| A.5.1 | Surveillance automatisée selon algorithmes INSPQ | Définition (organisme, prélèvement, fenêtre) publiée · résultats conformes et non conformes · seul le conforme crée un cas. | BDD `01-surveillance` « Seul un résultat conforme crée un cas » ; E2E `a51-surveillance-programmes` (résultat d'un autre organisme) | ✅ |
| A.5.2 | Adapter les règles aux normes de l'organisme | Le tenant rédige une version 2 de la définition · l'approbatrice la publie · elle remplace la précédente. | BDD `01-surveillance` « Révision d'une définition »; E2E `a52-revision-definition` (96 h remplace 48 h, à l'écran) | ✅ |
| A.5.3 | Exemples concrets de règles | Jeu `surveillance.json` (définitions d'exemple) et maquettes UI. | Documentation; E2E `a31-nomenclature-spin` (trois exemples du jeu de référence importés en brouillons) | ✅ jeu d'exemple (ST-31) ; nomenclature officielle : Q-07 |

## A.6 — Intégration des données

| Critère | Exigence (résumé) | Scénario | Vérification | Statut |
|---|---|---|---|---|
| A.6.1 | Compiler et intégrer diverses bases, surveillance quantitative et qualitative | ADT et ORU de plusieurs systèmes sources · intégrés au bon patient ; message ambigu → exception. | BDD `06-interoperabilite` ; E2E `ef012-sources` | ✅ |
| A.6.2 | Ajouter de nouvelles règles à tout moment | Définition rédigée et publiée en cours d'exploitation · effective au résultat suivant. | BDD `01-surveillance` « Un nouveau programme est surveillé sans redéploiement » ; E2E `a51-surveillance-programmes` | ✅ |

## A.7 — Parcours, tendances, alertes

| Critère | Exigence (résumé) | Scénario | Vérification | Statut |
|---|---|---|---|---|
| A.7.1 | Localiser les patients opérés, suivre leur parcours (lieu, durée, service, médecin) avec alerte | Admission ADT avec médecin et spécialité, transfert · séjour avec mouvements, médecin, durée. | BDD `04-parcours-patients` « Parcours d'un séjour » ; E2E `st04-parcours`, `st16-sejours` | ✅ |
| A.7.2 | Trier selon sexe, âge, spécialité, raison d'admission, durée | Séjours de l'installation filtrés par spécialité et raison d'admission. | BDD `04-parcours-patients` « Séjours filtrés », « … par sexe et par âge à l'admission » ; E2E `st16-sejours`, `a410-sejours-duree`, `st20-sejours-profil` (ST-20, ADR 0032 ; hypothèses Q-13, Q-54, Q-76) | ✅ |
| A.7.3 | Courbes de tendances, taux d'incidence/prévalence | Courbe mensuelle d'un programme · taux d'incidence de l'indicateur. | BDD `02-indicateurs` « Courbe épidémiologique » ; E2E `st08-indicateurs`, `a74-comparaison-courbes` | ✅ |
| A.7.4 | Comparer des courbes de tendances | Deux programmes · deux courbes sur la même période · comparables point par point. | BDD `02-indicateurs` « Comparaison de courbes » ; E2E `a74-comparaison-courbes` (programme comparé dans l'écran Rapports, livré le 22 novembre 2026) | ✅ |
| A.7.5 | Croiser les domaines pour détecter des corrélations (souhaitable) | Ventilation d'un taux par axe clinique (spécialité, médecin, chirurgien, type de chirurgie, pathogène) · croisement de l'axe avec les périodes financières de l'exercice (ST-27). | BDD `02-indicateurs` (« se croise avec les périodes financières ») ; E2E `st27-ventilation-par-periode` | ✅ axe × période (hypothèse Q-84) ; deux axes cliniques croisés : Q-84 |
| A.7.6 | Historique des alertes consultable | Alertes émises puis accusées · l'historique les liste avec leur état. | BDD `03-porteurs-alertes` « Historique des alertes » ; E2E `st05-portages` (alertes accusées affichées) | ✅ |
| A.7.7 | Créer de nouvelles alertes selon les besoins | Le tenant paramètre une règle d'alerte (porteur, seuil de contacts) · elle s'applique. | BDD `03-porteurs-alertes` « Paramètres d'alerte » ; E2E `a77-nouvel-agent` | ✅ |
