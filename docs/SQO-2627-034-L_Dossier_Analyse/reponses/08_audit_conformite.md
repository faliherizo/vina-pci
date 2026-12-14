# Audit de conformité aux exigences du client — 7 décembre 2026

> Objet : vérifier, exigence par exigence, que chaque exigence de l'appel d'offres SQO-2627-034-L a une **implémentation de base
> livrée et prouvée**, y compris quand le client n'a pas répondu aux questions (hypothèse documentée). Sources : la
> [grille de conformité](../00_sources/07_criteres_de_conformite.md) (176 critères), les [EF/EFT](../02_exigences/01_exigences_fonctionnelles.md),
> les [ENF](../02_exigences/02_exigences_non_fonctionnelles.md), et les addenda 01 à 04. Preuve par exigence :
> [scénarios par exigence](../04_roadmap/04_scenarios_exigences/README.md) ; réponses : [grille proposée](04_reponses_proposees_conformite.md).

## Méthode
1. Chaque critère de la grille et chaque EF, EFT et ENF a une ligne de scénario qui nomme le test qui le prouve (BDD sur l'API et
   PostgreSQL réels, E2E aux quatre largeurs, intégration) ou le livrable documentaire.
2. Une exigence n'est déclarée conforme (**✅**) que si ce test existe et a passé. Une hypothèse prise faute de réponse du client est
   écrite à côté du statut, avec sa question (Q-xx) : l'implémentation de base existe, son paramétrage pourra changer.
3. Les réponses « Engagement au développement » de la grille du 5 décembre ont été revues une à une contre les stories livrées
   depuis. Aucune n'a été convertie sans preuve.
4. Les écarts réels ont donné lieu à des stories : **ST-55** (CAPTCHA, B.10.19) et **ST-56** (réseau étendu, B.11.1).

## Résultat

| Ensemble | Lignes | ✅ automatisé et vert | 📄 livrable ou engagement | ◐ partiel |
|---|---:|---:|---:|---:|
| Grille A — exigences fonctionnelles | 51 | 49 | 2 | 0 |
| Grille B — exigences techniques et contractuelles | 90 lignes (125 critères) | 60 (dont B.10.18 : intrusion ✅, performance ◐) | 30 | 0 |
| EF et EFT | 35 | 35 | 0 | 0 |
| ENF | 31 | 20 | 9 | 2 |

**Exigences fonctionnelles (grille A, EF, EFT) : 100 % ont une implémentation de base livrée et prouvée.** Les deux lignes 📄 de la
grille A (A.3.4 cadre de référence, A.5.3 exemples de règles) sont des engagements ou des pièces jointes, servis par les définitions
versionnées et le jeu d'exemple livrés.

Grille de réponses : **173 « Oui », 1 « Oui par une solution de rechange » (B.2.5), 1 « Engagement » (B.10.2), 1 « Non »** sur 176
(détail dans la grille proposée).

## Ce qui reste — et pourquoi
| Exigence | Obligatoire | État | Action |
|---|---|---|---|
| **B.10.19** CAPTCHA à l'authentification des services externes | Oui | **Livré** | **ST-55** : défi anti-robot par preuve de travail sur la page de connexion (accessible, WCAG 3.3.8, sans service tiers), ADR 0055 — intégration Keycloak 5/5, E2E 16/16 |
| **B.11.1** Fonctionnel et performant sur WAN (> 100 ms, 10 Mb/s) | Oui | **Livré** | **ST-56** : compression des ressources statiques, E2E sous lien simulé (150 ms, 10 Mb/s), ADR 0056 — 20/20 sur la pile conteneurisée |
| **B.10.18**, ENF-017, ENF-031 Performance et montée en charge | Oui | Outillage livré (plans JMeter par story, tableau SLO) ; 35 routes mesurées sur 236, toutes sous 2 s | Campagne de tirs complète **de nuit ou en fin de semaine** (cadence des tests lourds) ; tests d'intrusion rejoués le 6 décembre |
| **B.10.2** Certification de l'entreprise (ISO 27001, SOC 2 type II…) | Oui | Hors logiciel | **Décision de la direction (14 décembre 2026)** : ISO 27001 couverte par l'hébergeur partenaire, Microsoft Azure. Risque résiduel : l'exigence vise le soumissionnaire, une lecture stricte pourrait ne pas accepter la certification de l'hébergeur ou en démarche attestée |
| **B.1.3** Certification Santé Québec | Souhaitable | « Non » | Démarche d'homologation à décider par la direction |

## Hypothèses prises faute de réponse (implémentation de base livrée)
| Sujet | Questions | Hypothèse retenue |
|---|---|---|
| Format et transport SI-SPIN | Q-07, Q-70, Q-98, Q-99 | HL7 provisoire (ADR 0022), démontré sur le simulateur ST-44 (accusés `AA` et `AE`) |
| Topologie ESV2 et flux sources | Q-04, Q-51 | MLLP (ST-15) et HTTPS par connecteur, installation lue dans chaque message (ST-30) |
| Historiques ADT et SIL-P | Q-05, Q-56, Q-86 | Lots HL7 rejoués (ST-10) et CSV décrits par le tenant (ST-29) |
| Système maison | Q-85, Q-104, Q-105, Q-118 à Q-121 | Gabarit ou description des colonnes ; portée, création de dossier et origine (ST-47 à ST-54) |
| Authentification | Q-65 | Keycloak fédéré à l'AD par LDAP (ST-14) ; CAPTCHA sur la page de connexion (ST-55) |
| Ventilations et formulaires | Q-74, Q-81, Q-84 | Voir les lignes ✅ (hypothèse) de la grille A |

## Non exécuté à ce jour (à signaler au bilan)
- Suite E2E complète (toutes spécifications × 4 largeurs), PIT et Stryker, campagne JMeter complète : cadence des tests lourds.
- Mesure sur le réseau et l'infrastructure réels de l'organisme (préproduction).
- `b111-reseau-etendu` et `st14-authentification` ne prouvent B.11.1 et B.10.19 que sur la pile conteneurisée : l'exécution de nuit
  doit passer par `docker compose --profile e2e run --rm e2e` (contre Vite, B.11.1 est ignoré).

## Compléments du 7 décembre 2026 (soir)
- ST-55 (B.10.19) et ST-56 (B.11.1) livrés et fusionnés : intégration Keycloak 5/5, E2E `st14-authentification` 16/16,
  `b111-reseau-etendu` 40/40 (dont BREACH) sur la pile conteneurisée.
- ST-57 : web mobile validé sur Galaxy S21 et S21 FE (projets Playwright `mobile-s21`, `mobile-s21-fe`) ; tableaux défilants
  focalisables et nommés sous 768 px. Le site vitrine `vhp-vitrine` (projet distinct) a été contrôlé sur les mêmes appareils :
  conforme, sans correction.
- `AlertesPrometheusTest` : 3/3 avec le groupe `pci-securite` ajouté par cet audit.
