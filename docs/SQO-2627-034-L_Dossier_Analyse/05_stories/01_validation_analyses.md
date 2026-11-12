# Validation des analyses de stories — 10 novembre 2026

> Chaque fiche a été relue contre les sources (Devis, Régie, Contrat), le [MCD validé](../03_architecture/03_mcd_global.md), la
> [source unique multi-tenant](../03_architecture/07_architecture_multitenant_parametrage.md) et le code livré. Verdict :
> **Prête** (réalisable maintenant), **Prête après dépendance**, **Bloquée** (information client manquante),
> **Hors logiciel** (livrable organisationnel). La section « Validation » de chaque fiche reprend ses constats.

## 1. Constats communs à toutes les fiches

| # | Constat | Correction |
|---|---|---|
| V-01 | Aucune fiche ne contenait la **grille OWASP** ni le **plan de tests** exigés par la méthode ([recits/README](../../recits/README.md)). | Ajoutés au moment de traiter chaque story (étape 4–5), modèle rempli pour ST-13. |
| V-02 | Aucune fiche ne prévoyait les **tests E2E (données JSON)** ni les **tests JMeter (données CSV)** exigés par les normes §6.1 et §6.4. | Chaque fiche porte désormais une ligne « E2E » et « Performance » ; ils sont livrés avec la story. |
| V-03 | Les stories transverses **MT-01 à MT-09** n'ont pas de fiche alors que plusieurs stories métier en dépendent. | Fiche créée au moment de traiter chaque MT (MT-03 en premier). |
| V-04 | L'ordre du backlog ne respectait pas les dépendances (ST-02 avant ST-03 ; ST-04 sans MT-03). | Ordre de traitement corrigé au §3. |

## 2. Verdict par story

| Story | Verdict | Constats propres | Dépendances |
|---|---|---|---|
| **ST-13** Identifiants patient | **Prête — implantée** (manquaient E2E et JMeter) | CA-1 à CA-7 couverts par tests d'intégration. La portée « installation » vérifie l'existence et l'activité de l'installation depuis MT-03 (CA-5). | MT-03 pour la vérification d'installation |
| **ST-01** Données des systèmes sources | Prête après dépendances | Ajouter les événements ADT de **fusion** (A40) et de **mise à jour** (A08) ; le rapprochement d'identité réutilise l'empreinte de ST-13 ; transport ESV2 inconnu (Q-07) → livrer d'abord un connecteur HL7 v2 générique derrière un port. | MT-03, MT-04, ST-13 |
| **ST-02** Valider les cas | Prête après dépendances | Les candidats sont produits par ST-03 : **ST-03 avant ST-02**. Le workflow configurable dépend de MT-06 ; à défaut, workflow d'amorçage minimal versionné. | ST-03, MT-06 |
| **ST-03** Définitions versionnées | Prête après dépendances | CA « simulation sur 90 jours » exige des données historiques (ST-01 ou ST-10). Dénominateurs ISO / hémodialyse dépendent de GIC et Renal insight (Q-04). | ST-01, MT-04, MT-05 |
| **ST-04** Transferts et isolements | Prête après dépendances | Les unités et installations doivent exister (MT-03) ; types de précaution et motifs = catalogues (MT-04). | MT-03, MT-04, ST-01 |
| **ST-05** Alertes porteurs BMR | Prête après dépendances | Le portage naît d'un cas confirmé (ST-02) ; canal courriel (Outlook M365) à confirmer. | ST-02, ST-04 |
| **ST-06** Éclosions | Prête après dépendances | Seuils d'ouverture d'investigation non définis (à configurer, MT-05). | ST-02 |
| **ST-07** SI-SPIN / ESV2 | **Bloquée** | Contrat d'interface SI-SPIN et standards ESV2 inconnus (Q-07). Seule la boîte d'envoi générique est réalisable. | Q-07, ST-02 |
| **ST-08** Indicateurs et exports | Prête après dépendances | Les formats Word/PowerPoint exigent une bibliothèque (ADR à rédiger) ; définitions officielles des taux à obtenir. | ST-02, ST-04 |
| **ST-09** Utilisateurs, rôles, portées | Prête — **fusionnée avec MT-07** | Même périmètre que MT-07 ; le squelette lit les permissions dans le jeton (ADR 0007). | MT-01 |
| **ST-10** Migration | **Bloquée** | Extractions et volumes inconnus (Q-05) ; réutilise le pipeline de ST-01. | Q-05, ST-01 |
| **ST-11** Formation | **Hors logiciel** | Seul le tenant de formation (MT-01) est logiciel. | MT-01 |
| **ST-12** Incidents et SLA | **Hors logiciel** (en partie) | La billetterie est un outil du fournisseur ; la part logicielle est l'observabilité (SLI par tenant) et PERF-01. | PERF-01 |

## 3. Ordre de traitement retenu (une story à la fois)

> Ordre détaillé, état d'avancement et validation au regard du besoin du client : **[planificateur](02_planificateur.md)** (source à jour).


| Rang | Story | Raison |
|---|---|---|
| 1 | **ST-13** — compléter : E2E JSON + JMeter CSV (+ PERF-01 : projet `perf/`) | Seule story implantée ; établit l'outillage E2E et performance réutilisé ensuite |
| 2 | **MT-03** — installations et unités — **terminée le 10 novembre 2026** | Prérequis de ST-13 (portée installation), ST-01, ST-04 |
| 3 | **MT-04** — catalogues et correspondances — **implantée le 10 novembre 2026** ([fiche](MT-04/01_story_et_analyse.md)) | Prérequis de ST-01, ST-03, ST-04 |
| 4 | **MT-01** — provisionner et gérer un tenant ([fiche](MT-01/01_story_et_analyse.md)) — **avancée et implantée le 11 novembre 2026** : MT-07 en dépend (administrateur initial) | Prérequis de MT-07 |
| 5 | **MT-07 / ST-09** — utilisateurs, rôles, portées ([fiche](MT-07/01_story_et_analyse.md)) — **implantée le 11 novembre 2026** (Spring Data JPA) | Remplace les permissions du jeton |
| 6 | **ST-01** — flux ADT ([fiche](ST-01/01_story_et_analyse.md)) — **implantée le 11 novembre 2026** (modules `integration` et `parcours`, Spring Data JPA, [ADR 0012](../../adr/0012-unite-de-travail-pour-les-commandes-inter-modules.md)) | Prérequis de ST-04, ST-03 |
| 7 | **ST-01 bis** — résultats ORU^R01 ([fiche](ST-01-bis/01_story_et_analyse.md)) — **implantée le 11 novembre 2026** (module `laboratoire`, Spring Data JPA) | Prérequis de ST-03 |
| 8 | **ST-04** — parcours et précautions ([fiche](ST-04/01_story_et_analyse.md)) — **implantée le 11 novembre 2026** (module `precaution`, annulations A12/A13, portée) | Prérequis de ST-05 |
| 9 | **ST-03** — définitions de surveillance ([fiche](ST-03/01_story_et_analyse.md)) — **implantée le 11 novembre 2026** (module `surveillance`) | Prérequis de ST-02 |
| 10 | Suite : voir le [planificateur](02_planificateur.md) | — |
| — | ST-07, ST-10 | Après réponse à Q-07 et Q-05 |

Une story n'est commencée que lorsque la précédente est **terminée** au sens de la définition de « terminé » (CLAUDE.md).
