# Scénarios — grille de conformité A (exigences fonctionnelles du client)

> Une ligne par critère de la [grille de conformité](../../00_sources/07_criteres_de_conformite.md) (annexe 7.00). Le scénario est
> exprimé en « Étant donné · Lorsque · Alors » ; la colonne **Vérification** nomme le test qui le prouve. Légende, modes de
> vérification et exécution : [README](README.md).

## A.1 — Surveillance hospitalière et en CHSLD

| Critère | Exigence (résumé) | Scénario | Vérification | Statut |
|---|---|---|---|---|
| A.1.1 | Surveillance en temps réel des BMR et autres pathogènes, alerte visuelle ; analyses rétrospectives et prospectives | Une définition publiée · un résultat de laboratoire conforme arrive · un cas **candidat** naît aussitôt et figure à la file de surveillance (alerte visuelle) ; l'indicateur de la période le compte (rétrospectif). | BDD `01-surveillance` « Un résultat conforme crée un cas candidat » ; E2E `st03-surveillance` | ⏳ |
| A.1.2 | Surveillance de l'intégralité des processus SI-SPIN | Pour chaque programme SI-SPIN du catalogue du tenant · une définition en est publiée · elle s'applique aux résultats reçus, sans code. | BDD `01-surveillance` « Plan : chaque programme SI-SPIN » | ⏳ |
| A.1.2.1 | Bactériémies nosocomiales pan-hospitalières, alerte visuelle | Programme « Bactériémies » · hémoculture positive reçue · cas candidat du programme. | BDD `01-surveillance` (exemple BACTERIEMIE) ; E2E `ef002-programmes` | ⏳ |
| A.1.2.2 | Bactériémies sur cathéter central aux soins intensifs | Programme « Bactériémies sur cathéter central » et exposition « cathéter central » aux SI · hémoculture positive · cas candidat ; jours-cathéter au dénominateur. | BDD `01-surveillance` (exemple BAC-CVC) ; BDD `02-indicateurs` « Dénominateurs par procédure » | ⏳ |
| A.1.2.3 | Bactériémies sur accès veineux en hémodialyse | Programme « Bactériémies en hémodialyse » à l'unité HEMO · résultat positif · cas candidat. | BDD `01-surveillance` (exemple BAC-HEMO) ; E2E `ef003-procedures` | ⏳ |
| A.1.2.4 | SARM (infection et colonisation) | Programme SARM · dépistage positif · cas candidat ; colonisation et infection sont des états du catalogue. | BDD `01-surveillance` (exemple SARM) | ⏳ |
| A.1.2.5 | ERV (infection et colonisation) | Programme ERV · dépistage positif · cas candidat. | BDD `01-surveillance` (exemple ERV) | ⏳ |
| A.1.2.6 | BGNPC (infection et colonisation) | Programme BGNPC · résultat positif · cas candidat. | BDD `01-surveillance` (exemple BGNPC) | ⏳ |
| A.1.2.7 | Complications DACD (décès, colectomies) | Cas DACD · complication « colectomie » déclarée par formulaire d'événement · elle figure à la fiche et au rapport. | BDD `01-surveillance` (exemple DACD) ; E2E `mt06b-formulaires` | ◐ complications par formulaire configurable |
| A.1.2.8 | Résultats COVID-19 reçus en texte | Programme COVID-19 · résultat ORU dont l'observation est textuelle (« Détecté ») · cas candidat. | BDD `01-surveillance` « Un résultat textuel déclenche la définition » | ⏳ |
| A.1.2.9 | BGNMR (infection et colonisation) | Programme BGNMR · résultat positif · cas candidat. | BDD `01-surveillance` (exemple BGNMR) | ⏳ |
| A.1.3 | Infections de sites opératoires (souhaitable) | Programme ISO et exposition « intervention » · cas déclaré · compté par type de chirurgie. | BDD `01-surveillance` (exemple ISO) ; flux GIC : Q-04 | ◐ Q-04 |
| A.1.4 | Infections urinaires associées | Programme « IU sur sonde » et exposition « sonde urinaire » · cas déclaré · compté avec ses jours-sonde. | BDD `01-surveillance` (exemple IU-SONDE) ; E2E `ef003-procedures` | ⏳ |
| A.1.5 | Taux d'incidence en temps réel par unité, médecin, groupe de patients | Indicateur publié · cas rattachés à leur séjour · taux ventilé par unité, par médecin, par spécialité. | BDD `02-indicateurs` « Ventilation par axe » ; E2E `st16-taux-ventiles` | ⏳ |
| A.1.6 | Pathogènes émergents, BGN résistants, ESKAPE, influenza, gastro, COVID-19, complications | Le tenant ajoute un programme « pathogène émergent » au catalogue · publie sa définition · les résultats suivants sont surveillés sans redéploiement. | BDD `01-surveillance` « Un nouveau programme est surveillé sans redéploiement » | ⏳ |
| A.1.7 | Isolements en établissement en temps réel ; exemples de tableaux | Précaution déclarée à l'admission · tableau des précautions actives par unité · levée → historique. | BDD `04-parcours-patients` « Précautions actives » ; E2E `st04-parcours` | ⏳ |
| A.1.7.1 | Rapports exportables : nombres absolus et taux par unité, service, médecin, chirurgie, groupe | Indicateur calculé · ventilé · exporté en XLSX/CSV/DOCX/PPTX/PDF · nombres et taux présents. | BDD `02-indicateurs` « Exports par format » ; E2E `ef009-formats` | ⏳ |
| A.1.7.2 | Courbes épidémiologiques, graphiques et tableaux exportables (BMR, PAV, bactériémies) | Cas de plusieurs semaines · courbe hebdomadaire demandée · points par semaine ; export du tableau. | BDD `02-indicateurs` « Courbe épidémiologique » | ⏳ |
| A.1.7.3 | Numérateurs et dénominateurs par service, unité, procédure, chirurgie, chirurgien | Expositions déclarées · dénominateurs de la période · jours-présence et jours-procédure par unité. | BDD `02-indicateurs` « Dénominateurs par procédure » ; E2E `st03bis-expositions` | ◐ par chirurgien : Q-04 |
| A.1.8 | Taux par 1 000 / 10 000 jours-présence, par service, médecin, unité, établissement, période financière, année | Calendrier financier en 13 périodes · taux ventilé par période financière, multiplicateur 1 000 ou 10 000. | BDD `02-indicateurs` « Taux par période financière » ; E2E `st16-taux-ventiles` | ⏳ |

## A.2 — Facteurs de risque

| Critère | Exigence (résumé) | Scénario | Vérification | Statut |
|---|---|---|---|---|
| A.2.1 | Facteurs de risque (contacts, temps d'exposition, croisement) ; alertes personnalisables au retour d'un cas contact | Un patient recensé contact d'un porteur · il est réadmis · une alerte « retour de contact » est émise selon le seuil du tenant. | BDD `03-porteurs-alertes` « Retour d'un contact » ; E2E `st17-contacts` | ⏳ |

## A.3 — Normes SPIN

| Critère | Exigence (résumé) | Scénario | Vérification | Statut |
|---|---|---|---|---|
| A.3.1 | Normes et nomenclature SPIN | Le catalogue du tenant porte les codes SPIN · les définitions et exports les emploient. | BDD `01-surveillance` (programmes du jeu = nomenclature SPIN) ; documentation des catalogues | ◐ nomenclature officielle à charger (Q-07) |
| A.3.2 | Classifier selon SPIN et transmettre automatiquement | Un cas décidé dans l'état déclencheur · une transmission vers SI-SPIN est préparée sans saisie. | BDD `06-interoperabilite` « Transmission SI-SPIN » ; E2E `st07a-transmissions` | ◐ format SI-SPIN : Q-07 |
| A.3.3 | Interface fonctionnelle SPIN testée avec succès | Destination SI-SPIN configurée · transmission distribuée · accusé consigné ; destination absente → en attente. | BDD `06-interoperabilite` ; intégration `DistribuerTransmissions` | ◐ Q-07 |
| A.3.4 | Cadre de référence des infections nosocomiales | Définitions versionnées révisables par le tenant. | Documentation (guide des définitions) ; ORG | 📄 |
| A.3.5 | Intégrer les mises à jour INSPQ avant leur entrée en vigueur | Une nouvelle version de définition est publiée avec une date d'effet future · elle s'applique à partir de cette date. | BDD `01-surveillance` « Révision d'une définition » | ⏳ |

## A.4 — Organismes résistants, rapports

| Critère | Exigence (résumé) | Scénario | Vérification | Statut |
|---|---|---|---|---|
| A.4.1 | Comptabiliser les patients colonisés ou infectés par un organisme résistant | Cas SARM colonisé et infecté · statistiques de surveillance · comptes par état. | BDD `02-indicateurs` « Comptes par état » | ⏳ |
| A.4.2 | Marquage « tag » manuel ou automatique des porteurs | Portage déclaré à la main ou né d'un cas · le patient est marqué porteur · alerte à la réadmission. | BDD `03-porteurs-alertes` « Marquage porteur » ; E2E `st05-portages` | ⏳ |
| A.4.3 | Synchronisation bidirectionnelle avec l'admission (souhaitable) | Marquage porteur renvoyé au système d'admission. | — | ⛔ Q-04 (flux sortant ADT) |
| A.4.4 | Nombre total et taux des organismes multirésistants | Indicateur « BMR » publié · taux et numérateur de la période. | BDD `02-indicateurs` « Taux d'un indicateur » | ⏳ |
| A.4.5 | Interroger toutes les installations, filtrer par infection, installation, unité, service, médecin | Cas de deux installations · statistiques filtrées par installation · ventilation par unité et par médecin. | BDD `02-indicateurs` « Ventilation par axe » | ⏳ |
| A.4.6 | Mortalité liée aux infections (souhaitable) | Décès déclaré à la fiche (champ configurable) · rapport filtré par installation. | — | ◐ champs patient Q-13 |
| A.4.7 | Taux d'infections de sites chirurgicaux par site, par pathogène | Indicateur ISO ventilé par spécialité. | BDD `02-indicateurs` (ventilation spécialité) | ◐ flux GIC Q-04 |
| A.4.8 | Rapport de mortalité (souhaitable) | Idem A.4.6 avec statut porteur et diagnostic. | — | ◐ Q-13 |
| A.4.9 | Taux d'infections dus aux organismes résistants et multirésistants | Indicateur par programme résistant · taux de la période. | BDD `02-indicateurs` « Taux d'un indicateur » | ⏳ |
| A.4.10 | Rapport de durée d'hospitalisation (souhaitable) | Séjours clos · durée moyenne par unité. | BDD `04-parcours-patients` « Durée de séjour » | ⏳ |
| A.4.11 | Taux de réadmission < 30 jours (souhaitable) | Deux séjours du même patient à 20 jours · réadmission comptée. | — | ◐ à développer |
| A.4.12 | Complications (colectomies, mortalité post-DACD) avec alertes (souhaitable) | Formulaire d'événement « complication » publié · saisi · compté. | BDD `01-surveillance` (DACD) | ◐ |
| A.4.13 | Indicateurs personnalisables (conformité, incidence) (souhaitable) | Le tenant crée un indicateur (formule) · le révise · le résultat porte sa version. | BDD `02-indicateurs` « Indicateur personnalisé et révision » ; E2E `st08-indicateurs` | ⏳ |

## A.5 — Surveillance automatisée

| Critère | Exigence (résumé) | Scénario | Vérification | Statut |
|---|---|---|---|---|
| A.5.1 | Surveillance automatisée selon algorithmes INSPQ | Définition (organisme, prélèvement, fenêtre) publiée · résultats conformes et non conformes · seul le conforme crée un cas. | BDD `01-surveillance` « Seul un résultat conforme crée un cas » | ⏳ |
| A.5.2 | Adapter les règles aux normes de l'organisme | Le tenant rédige une version 2 de la définition · l'approbatrice la publie · elle remplace la précédente. | BDD `01-surveillance` « Révision d'une définition » | ⏳ |
| A.5.3 | Exemples concrets de règles | Jeu `surveillance.json` (définitions d'exemple) et maquettes UI. | Documentation | 📄 |

## A.6 — Intégration des données

| Critère | Exigence (résumé) | Scénario | Vérification | Statut |
|---|---|---|---|---|
| A.6.1 | Compiler et intégrer diverses bases, surveillance quantitative et qualitative | ADT et ORU de plusieurs systèmes sources · intégrés au bon patient ; message ambigu → exception. | BDD `06-interoperabilite` ; E2E `ef012-sources` | ⏳ |
| A.6.2 | Ajouter de nouvelles règles à tout moment | Définition rédigée et publiée en cours d'exploitation · effective au résultat suivant. | BDD `01-surveillance` « Un nouveau programme est surveillé sans redéploiement » | ⏳ |

## A.7 — Parcours, tendances, alertes

| Critère | Exigence (résumé) | Scénario | Vérification | Statut |
|---|---|---|---|---|
| A.7.1 | Localiser les patients opérés, suivre leur parcours (lieu, durée, service, médecin) avec alerte | Admission ADT avec médecin et spécialité, transfert · séjour avec mouvements, médecin, durée. | BDD `04-parcours-patients` « Parcours d'un séjour » ; E2E `st04-parcours`, `st16-sejours` | ⏳ |
| A.7.2 | Trier selon sexe, âge, spécialité, raison d'admission, durée | Séjours de l'installation filtrés par spécialité et raison d'admission. | BDD `04-parcours-patients` « Séjours filtrés » | ◐ sexe/âge : champs Q-13 |
| A.7.3 | Courbes de tendances, taux d'incidence/prévalence | Courbe mensuelle d'un programme · taux d'incidence de l'indicateur. | BDD `02-indicateurs` « Courbe épidémiologique » | ⏳ |
| A.7.4 | Comparer des courbes de tendances | Deux programmes · deux courbes sur la même période · comparables point par point. | BDD `02-indicateurs` « Comparaison de courbes » | ⏳ |
| A.7.5 | Croiser les domaines pour détecter des corrélations (souhaitable) | Ventilation d'un taux par axe clinique (spécialité, médecin). | BDD `02-indicateurs` | ◐ |
| A.7.6 | Historique des alertes consultable | Alertes émises puis accusées · l'historique les liste avec leur état. | BDD `03-porteurs-alertes` « Historique des alertes » | ⏳ |
| A.7.7 | Créer de nouvelles alertes selon les besoins | Le tenant paramètre une règle d'alerte (porteur, seuil de contacts) · elle s'applique. | BDD `03-porteurs-alertes` « Paramètres d'alerte » | ⏳ |
