# Réponses proposées à la grille de conformité (annexe 7.00)

> Proposition de réponse pour chaque énoncé de la [grille convertie](../00_sources/07_criteres_de_conformite.md), à valider avant le dépôt.
> « Engagement » = **engagement au développement dans les délais** (travail identifié dans [l'analyse](03_analyse_pieces_manquantes.md)).
> Les énoncés organisationnels engagent l'entreprise : à confirmer par la direction (certification B.10.2 notamment).

| Réponse | Nombre au 5 décembre | Nombre au 7 décembre (audit) |
|---|---:|---:|
| Oui | 138 | 173 |
| Oui, par une solution de rechange (B.2.5) | — | 1 |
| Engagement au développement dans les délais | 37 | 1 |
| Non | 1 | 1 |

> **Audit du 7 décembre 2026** ([détail](08_audit_conformite.md)) : 35 engagements sont devenus « Oui » sur preuve d'un test
> automatisé (scénario de la grille au statut ✅) ou d'une implémentation de base démontrée sur simulateur. Restent :
> **B.10.2** (certification de l'entreprise, hors logiciel : décision de la direction). B.10.19 (CAPTCHA) est livré par ST-55.
> **B.1.3** (souhaitable) demeure « Non ».

## A. 1 - Surveillance hospitalière et en centre d'hébergement et de soins de longue durée

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| A.1.1 | Oui | Oui | Évaluation des définitions à l'arrivée de chaque résultat (ST-03, ST-01 bis), alertes (ST-05), indicateurs rétrospectifs (ST-08). |
| A.1.2 | Oui | Oui | Programmes = définitions versionnées du tenant (ST-03) ; programmes sans laboratoire par déclaration (ST-02). |
| A.1.2.1 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.1.2.2 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.1.2.3 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.1.2.4 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.1.2.5 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.1.2.6 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.1.2.7 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.1.2.8 | Oui | Oui | Résultats texte du SIL-P reçus (ORU^R01, ST-01 bis) et évalués par une définition du tenant. |
| A.1.2.9 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.1.3 | Souhaitable | Oui | Souhaitable : expositions « interventions » et dénominateurs (ST-03 bis) ; interface GIC en option (A-7). |
| A.1.4 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.1.5 | Oui | Oui | Taux par unité et installation livrés (ST-08) ; par médecin et groupe de patients : ST-16. **Livré** (audit du 7 décembre 2026) — preuve : BDD `02-indicateurs` « Ventilation par axe » ; E2E `st16-taux-ventiles`, `a15-ventilation-specialite`. |
| A.1.6 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.1.7 | Oui | Oui | Isolements = précautions additionnelles (ST-04) ; tableaux exportés (ST-08). Exemples joints à la soumission. |
| A.1.7.1 | Oui | Oui | Nombres et taux par unité et installation (ST-08) ; par médecin, service, type de chirurgie : ST-16. **Livré** (audit du 7 décembre 2026) — preuve : BDD `02-indicateurs` « Exports par format » ; E2E `ef009-formats`. |
| A.1.7.2 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.1.7.3 | Oui | Oui | Numérateurs et dénominateurs par unité (ST-03 bis, ST-08) ; par chirurgien et procédure : ST-16. **Livré** (audit du 7 décembre 2026) — preuve : E2E `st03bis-expositions`, `ef003-procedures`, `st21-interventions`, `st37-chirurgien` ; BDD `02-indicateurs` (chirurgien, type de chirurgie : ST-21, ADR 0033) ; (type de chirurgie saisi ; chirurgien choisi dans le catalogue désigné par le tenant, nommé par le référentiel : ST-37, ADR 0046, réponse C-71). |
| A.1.8 | Oui | Oui | Taux par 1 000 ou 10 000 jours-présence par unité et installation (ST-08) ; par médecin et période financière : ST-16. **Livré** (audit du 7 décembre 2026) — preuve : BDD `02-indicateurs` « Taux par période financière » ; E2E `st16-taux-ventiles`. |

## A.2 - Qualité des soins et sécurité

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| A.2.1 | Oui | Oui | Contacts, temps d'exposition et alerte au retour d'un contact : ST-17 (alerte à l'admission d'un porteur déjà livrée, ST-05). **Livré** (audit du 7 décembre 2026) — preuve : BDD `03-porteurs-alertes` « Retour d'un contact » ; E2E `st17-contacts`. |

## A.3 - Programme de surveillance provinciale des infections nosocomiales (SPIN) de l'Institut national de santé publique du Québec (INSPQ)

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| A.3.1 | Oui | Oui | Définitions et nomenclatures SPIN = données du tenant (ST-03, MT-04). |
| A.3.2 | Oui | Oui | Classification par définitions SPIN (ST-03) ; transmission automatique préparée à la décision du cas et distribuée (ST-07 a, b, c). **Implémentation de base livrée**, démontrée de bout en bout sur le simulateur SI-SPIN (ST-44 : accusé `MSA AA` → transmise, `MSA AE` → exception motivée), format HL7 provisoire (ADR 0022) ; format officiel à confirmer (Q-07, Q-98, Q-99). Preuve : BDD `06-interoperabilite` « Transmission SI-SPIN », E2E `st07a-transmissions`, `st44-simulateurs`. |
| A.3.3 | Oui | Oui | Interface SI-SPIN fonctionnelle et **testée avec succès sur le simulateur** (ST-44 : transfert automatisé, accusé consigné, refus motivé) ; données validées avant l'envoi (définitions SPIN, ST-03). Démonstration contre l'environnement ESV2 réel subordonnée à son accès (Q-70). Preuve : E2E `st44-simulateurs`, intégration `DistribuerTransmissions`. |
| A.3.4 | Oui | Oui | Engagement ; définitions versionnées et approuvées (ST-03) pour suivre le cadre de référence. |
| A.3.5 | Oui | Oui | Engagement ; publication d'une nouvelle version de définition avant sa date d'effet (ST-03). |

## A.4 - Autres indicateurs à la gestion du programme de PCI

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| A.4.1 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.4.2 | Oui | Oui | Portages et alertes de porteurs (ST-05). |
| A.4.3 | Souhaitable | Oui | Souhaitable : alerte à l'admission livrée (ST-05) ; renvoi vers le système d'admission en option (B.7.16). **Livré** (audit du 7 décembre 2026) — preuve : BDD `03-porteurs-alertes` « renvoyé au système d'admission » ; E2E `st07a-transmissions` (activation) ; intégration `CanalAdmissionAdaptateurTest` ; format HL7 `ADT^A08` provisoire (hypothèse Q-81). |
| A.4.4 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.4.5 | Oui | Oui | Filtres par installation, unité, type d'infection livrés (ST-08) ; par service et médecin : ST-16. **Livré** (audit du 7 décembre 2026) — preuve : BDD `02-indicateurs` « Ventilation par axe » ; E2E `a15-ventilation-specialite`, `ef017-portee-installation`. |
| A.4.6 | Souhaitable | Oui | Souhaitable : en option (date de décès, ST-16). **Livré** (audit du 7 décembre 2026) — preuve : BDD `02-indicateurs` « Le rapport de mortalité montre la cause… » ; INT `MortaliteControllerTest` ; UNIT `RapportMortaliteTest`, `LienInfectionTest` ; E2E `st22-mortalite` ; (hypothèses Q-74). |
| A.4.7 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.4.8 | Souhaitable | Oui | Souhaitable : en option (ST-16). **Livré** (audit du 7 décembre 2026) — preuve : BDD `02-indicateurs` (2 scénarios) ; INT `MortaliteControllerTest`, contrats `DecesContrat`, `StatutPorteurContrat`, `DiagnosticsPatientsContrat` ; E2E `st22-mortalite` ; (hypothèses Q-74). |
| A.4.9 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.4.10 | Souhaitable | Oui | Souhaitable : durée de séjour calculée des séjours (ST-16). **Livré** (audit du 7 décembre 2026) — preuve : BDD `04-parcours-patients` « Les séjours d'une installation se filtrent par durée d'hospitalisation » ; E2E `a410-sejours-duree`. |
| A.4.11 | Souhaitable | Oui | Souhaitable : réadmissions à moins de 30 jours (ST-16). **Livré** (audit du 7 décembre 2026) — preuve : BDD `04-parcours-patients` « Une réadmission à Gatineau… » ; INT `ReadmissionsControllerTest` ; E2E `st18-readmissions`. |
| A.4.12 | Souhaitable | Oui | Souhaitable : complications par déclaration (ST-02) ; rapport dédié en option. **Livré** (audit du 7 décembre 2026) — preuve : BDD `02-indicateurs` (2 scénarios) ; INT `RapportEvenementsControllerTest` ; E2E `st19-evenements`, `st23-alerte-complication` ; rapport ; ✅ alerte par courriel à la saisie d'un formulaire désigné (ST-23, hypothèses Q-73). |
| A.4.13 | Souhaitable | Oui | Souhaitable : indicateurs = formules du tenant (ST-08). |

## A.5 - Autres exigences minimales requises pour la SOLUTION de PCI

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| A.5.1 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.5.2 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.5.3 | Oui | Oui | Exemples de règles joints (définitions de démonstration). |

## A.6 - Exigences techniques pour la SOLUTION de PCI

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| A.6.1 | Oui | Oui | Intégration ADT et laboratoire (ST-01, ST-01 bis), expositions (ST-03 bis). |
| A.6.2 | Oui | Oui | Nouvelles définitions créées, approuvées et publiées par l'organisme (ST-03, quatre yeux). |

## A.7 - Fonctionnalités recherchées pour la SOLUTION de PCI

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| A.7.1 | Oui | Oui | Parcours et lieux (ST-04, ST-01) ; médecin traitant et intervention : ST-16. **Livré** (audit du 7 décembre 2026) — preuve : BDD `04-parcours-patients` « Parcours d'un séjour » ; E2E `st04-parcours`, `st16-sejours`. |
| A.7.2 | Oui | Oui | Sexe : ST-13 bis ; spécialité, raison d'admission, durée : ST-16 ; âge : date de naissance. **Livré** (audit du 7 décembre 2026) — preuve : BDD `04-parcours-patients` « Séjours filtrés », « … par sexe et par âge à l'admission » ; E2E `st16-sejours`, `a410-sejours-duree`, `st20-sejours-profil` (ST-20, ADR 0032 ; hypothèses Q-13, Q-54, Q-76). |
| A.7.3 | Oui | Oui | Couvert par la surveillance configurable (ST-03, ST-05, ST-08). |
| A.7.4 | Oui | Oui | Courbes superposables par période (ST-08). |
| A.7.5 | Souhaitable | Oui | Souhaitable : en option. **Livré** (audit du 7 décembre 2026) — preuve : BDD `02-indicateurs` (« se croise avec les périodes financières ») ; E2E `st27-ventilation-par-periode` ; axe × période (hypothèse Q-84) ; deux axes cliniques croisés : Q-84. |
| A.7.6 | Oui | Oui | Alertes conservées et consultables (ST-05). |
| A.7.7 | Oui | Oui | Alertes = définitions et paramètres du tenant (ST-03, ST-05). |

## B.1 - Solution

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| B.1.1 | Oui | Oui | Interface et documentation en français (fr-CA de référence). |
| B.1.2 | Souhaitable | Oui | Souhaitable : multi-installations et portées par installation (MT-03, MT-07). |
| B.1.3 | Souhaitable | Non | Souhaitable : aucune certification du bureau d'homologation à ce jour. |
| B.1.4 | Souhaitable | Oui | Souhaitable : interfaces adaptatives (390 px à 1 680 px) sur navigateur mobile, sans application native. |
| B.1.5 | Oui | Oui | Application Web ; Edge pris en charge. |
| B.1.6 | Oui | Oui | Application Web, aucun poste à installer : conforme selon l'addenda 03 (réponse C-55 à Q-63). |
| B.1.7 | Oui | Oui | Poste client : navigateur (Windows 11) ; serveurs en conteneurs sur Windows Server 2019+ ou Linux virtualisé. |
| B.1.8 | Oui | Oui | Exports XLSX, DOCX, CSV ouverts par Office 2016+. |
| B.1.9 | Oui | Oui | Optimal dès 1 280 × 720 ; utilisable de 390 px à 1 680 px. |
| B.1.10 | Oui | Oui | Multi-utilisateurs concurrents (tirs JMeter). |
| B.1.11 | Souhaitable | Oui | Souhaitable : tableaux de bord et menus par rôle (MT-06 a). |
| B.1.12 | Oui | Oui | Comptes, rôles, catalogues, définitions, rapports gérés par le pilote (MT-07, MT-04, ST-03, ST-08). |
| B.1.13 | Oui | Oui | Configuration par installation et par unité (MT-03, MT-06). |
| B.1.14 | Oui | Oui | Environnement de test isolé (instance ou tenant distinct), données fictives ou copie (ADR 0024). |
| B.1.15 | Oui | Oui | Tenant de formation à données fictives, mêmes configurations (MT-01, A-9). |
| B.1.16 | Oui | Oui | Aide de champ livrée ; aide contextuelle par écran : MT-11. **Livré** (audit du 7 décembre 2026) — preuve : BDD `08-configuration-multitenant` « Aide de l'organisation » ; E2E `mt11-aide`, `ecrans`. |

## B.2 - Extraction de données et rapports

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| B.2.1 | Oui | Oui | Histogrammes et courbes (ST-08). |
| B.2.2 | Souhaitable | Oui | Souhaitable : comparaison de périodes (ST-08). |
| B.2.3 | Oui | Oui | Rapports préconfigurés (ST-08). |
| B.2.4 | Oui | Oui | Excel, Word, CSV livrés (ST-08) ; PDF : ST-08 bis. **Livré** (audit du 7 décembre 2026) — preuve : BDD `02-indicateurs` « Exports par format ». |
| B.2.5 | Souhaitable | Oui | Accès ODBC en lecture à un schéma de rapports **dé-identifié** (addenda 05, E-118 et E-119 ; ST-74, ADR 0064) : un compte par tenant, à mot de passe ou par identité Entra ID (ST-77), révocable et journalisé ; Excel et Power BI s'y relient par le pilote ODBC de SQL Server. Flux Power Query dé-identifiés à clé personnelle en complément (ST-45, ADR 0049). Preuve : E2E `st77-comptes-odbc`, `st45-extraction` ; [guide](../../exploitation/acces-odbc-rapports.md). |
| B.2.6 | Souhaitable | Oui | Souhaitable : en option. **Livré** (audit du 7 décembre 2026) — preuve : BDD `02-indicateurs` ; E2E `st27-ventilation-par-periode` ; forage axe × période (hypothèse Q-84). |

## B.3 - Formation

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| B.3.1 | Oui | Oui | Engagement : formation en français (plans et curriculums joints). |
| B.3.2 | Souhaitable | Oui | Engagement : formation en français (plans et curriculums joints). |
| B.3.3 | Oui | Oui | Engagement : formation en français (plans et curriculums joints). |
| B.3.4 | Oui | Oui | Engagement : formation en français (plans et curriculums joints). |
| B.3.5 | Oui | Oui | Engagement : formation en français (plans et curriculums joints). |
| B.3.6 | Souhaitable | Oui | Engagement : formation en français (plans et curriculums joints). |

## B.4 - Documentation

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| B.4.1 | Oui | Oui | Engagement : manuels en français. |

## B.5 - Infrastructure - serveur

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| B.5.1 | Oui | Oui | Installation dédiée sur les serveurs de l'organisme, gérée par nous (ADR 0024) ; schéma d'architecture joint. |
| B.5.2 | Oui | Oui | Conteneurs sur machines virtuelles VMware ESXi 7+ ou Hyper-V. |
| B.5.3 | Souhaitable | Oui | Souhaitable : client Web compatible VMware Horizon. |

## B.6 - Base de données

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| B.6.1 | Oui | Oui | Base **SQL Server** sur les serveurs de l'organisme, ou Azure SQL en mode hébergé, administrée par nous (E-121, ADR 0063, ADR 0067). |
| B.6.2 | Oui | Oui | Microsoft **SQL Server 2025** (version 17, novembre 2025 : moins de 2 ans au dépôt du 22 décembre 2026), SGBD relationnel reconnu. **Qualifié le 20 décembre 2026** : les 497 essais qui s'exécutent sur un vrai SQL Server (schéma, politiques de sécurité par tenant, entités JPA, contrats de ports, compte ODBC) réussissent sur SQL Server 2025 17.0.5075.4 (job « Qualification SQL Server », image `mcr.microsoft.com/mssql/server:2025-latest`) comme sur SQL Server 2022. |
| B.6.3 | Oui | Oui | **SQL Server 2022, moteur de livraison** (E-121, ADR 0063, ST-70 livrée le 15 décembre 2026) : schéma, isolation des tenants par prédicats de sécurité et chaque requête vérifiés par la suite automatisée sur SQL Server 2022 réel. **Licences** : en SaaS sur Azure (hébergement retenu), la licence SQL Server est incluse dans le service Azure SQL et l'établissement n'en acquiert aucune. Si l'établissement héberge la base, il faut SQL Server 2022 ou 2025 **Standard** au cœur : au moins 4 licences de cœur par serveur ou machine virtuelle (paquets de 2), sans CAL, car le modèle au cœur couvre tous les utilisateurs ; le nombre exact suit le dimensionnement retenu. Le modèle Serveur + CAL exigerait une CAL par utilisateur clinique, même à travers l'API (multiplexage), d'où notre préférence pour le modèle au cœur. La réplique passive de relève est sans licence sous Software Assurance. **SQL Express est exclu** (base limitée à 10 Go). **Compatibilité** : SQL Server 2022 et SQL Server 2025 vérifiés par la même suite d'essais (B.6.2). Oracle 19c et plus : persistance portable (JPA/HQL, aucun SQL natif hors de la couche du moteur, `PortabiliteSgbdTest`), changelog Oracle à livrer sur demande. Q-88 close. |
| B.6.4 | Oui | Oui | Procédures fournies (maintenance, restauration, RPO/RTO). |
| B.6.5 | Oui | Oui | Procédures fournies (maintenance, restauration, RPO/RTO). |
| B.6.6 | Oui | Oui | Rétention configurable (MT-08 b) ; archivage par famille, historique ≥ 2 ans : MT-08 c. **Livré** (audit du 7 décembre 2026) — preuve : BDD `07-droits-securite` « Conservation et archivage » ; E2E `mt08c-archivage`. |
| B.6.7 | Oui | Oui | Purge des traces livrée (MT-08 b) ; archivage des journaux : MT-08 c. **Livré** (audit du 7 décembre 2026) — preuve : BDD `07-droits-securite` « Conservation et archivage » ; E2E `mt08b-retention`. |
| B.6.8 | Oui | Oui | Procédures fournies (maintenance, restauration, RPO/RTO). |
| B.6.9 | Oui | Oui | Procédures fournies (maintenance, restauration, RPO/RTO). |
| B.6.10 | Oui | Oui | Lots de migration rejoués (ST-10, ADR 0023), en collaboration avec la DTBI. |

## B.7 - Interfaces

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| B.7.1 | Oui | Oui | HL7 v2 (2.3+) reçu en HTTPS (ST-01) ; MLLP : ST-15. **Livré** (audit du 7 décembre 2026) — preuve : BDD `06-interoperabilite` « Réception ADT » ; INT `ReceptionMllpIntegrationTest` ; E2E `st15-mllp`. |
| B.7.2 | Oui | Oui | Réception en temps réel via l'engin régional (ST-01). |
| B.7.3 | Oui | Oui | Voir A.3.3 : transfert automatisé vers SI-SPIN livré et démontré sur simulateur (ST-07 c, ST-44, ADR 0022) ; format officiel : Q-98, Q-99. |
| B.7.4 | Oui | Oui | Traitement message par message, en temps réel (ST-01). |
| B.7.5 | Oui | Oui | Connecteur eClinibase (ST-01) ; index patient et ADT. |
| B.7.6 | Oui | Oui | Tables de pilotage par correspondances synchronisées (MT-04). |
| B.7.7 | Oui | Oui | Chargement initial par lots (ST-10). |
| B.7.8 | Oui | Oui | Métriques par tenant et connecteur (ST-12 b) ; alerte d'arrêt par l'outil de supervision. |
| B.7.9 | Oui | Oui | Spécifications d'interface et diagrammes de flux fournis (ST-01, ADR 0022, ADR 0023). |
| B.7.10 | Oui | Oui | Un connecteur par installation émettrice (ST-01, MT-03). |
| B.7.11 | Oui | Oui | Chargement de l'historique ADT livré : lots HL7 rejoués (ST-10, ADR 0023) et extraction CSV d'eClinibase décrite par le tenant (ST-29) — transferts et historique, diagnostic, raison, médecin et spécialité (ST-16), statut porteur (ST-05, reprise ST-47 et ST-52). Volumes (Q-56) et colonnes exactes (Q-86) à confirmer. Preuve : BDD `06-interoperabilite` « Lot de migration », E2E `st10-migration`. |
| B.7.12 | Oui | Oui | Chargement de l'historique SIL-P livré : lots `ORU^R01` rejoués message par message, idempotents (ST-10, ADR 0023) ; volumes et forme de l'extraction à confirmer (Q-05, Q-61). Preuve : BDD `06-interoperabilite` « Lot de migration ». |
| B.7.13 | Oui | Oui | Spécifications d'interface et diagrammes de flux fournis (ST-01, ADR 0022, ADR 0023). |
| B.7.14 | Oui | Oui | Spécifications d'interface et diagrammes de flux fournis (ST-01, ADR 0022, ADR 0023). |
| B.7.15 | Oui | Oui | Rapprochement d'identité par identifiants (ST-01, ST-13). |
| B.7.16 | Oui | Oui | Toutes les interfaces passent par l'engin organisationnel, en HL7. |
| B.7.17 | Oui | Oui | Temps réel ; lots réservés au chargement initial (ST-10). |
| B.7.18 | Oui | Oui | File des exceptions motivées (UI-23) ; relance : à concevoir (Q-66). **Livré** (audit du 7 décembre 2026) — preuve : BDD `06-interoperabilite` « Exceptions » ; E2E `st01-adt`. |
| B.7.19 | Oui | Oui | Spécifications d'interface et diagrammes de flux fournis (ST-01, ADR 0022, ADR 0023). |
| B.7.20 | Oui | Oui | Spécifications d'interface et diagrammes de flux fournis (ST-01, ADR 0022, ADR 0023). |
| B.7.21 | Oui | Oui | Spécifications d'interface et diagrammes de flux fournis (ST-01, ADR 0022, ADR 0023). |
| B.7.23 | Oui | Oui | Spécifications d'interface et diagrammes de flux fournis (ST-01, ADR 0022, ADR 0023). |
| B.7.24 | Oui | Oui | Spécifications d'interface et diagrammes de flux fournis (ST-01, ADR 0022, ADR 0023). |
| B.7.25 | Oui | Oui | Spécifications d'interface et diagrammes de flux fournis (ST-01, ADR 0022, ADR 0023). |
| B.7.26 | Oui | Oui | Spécifications d'interface et diagrammes de flux fournis (ST-01, ADR 0022, ADR 0023). |
| B.7.27 | Oui | Oui | Spécifications d'interface et diagrammes de flux fournis (ST-01, ADR 0022, ADR 0023). |
| B.7.28 | Oui | Oui | Spécifications d'interface et diagrammes de flux fournis (ST-01, ADR 0022, ADR 0023). |

## B.8 - Gestion des accès

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| B.8.1 | Souhaitable | Oui | Souhaitable : fédération OIDC ou SAML (ST-14). **Livré** (audit du 7 décembre 2026) — preuve : INT ; E2E `st14-authentification`. |
| B.8.2 | Oui | Oui | Permissions par rôle et par installation (MT-07). |
| B.8.3 | Oui | Oui | Session bornée (MT-02 ter) ; inactivité paramétrable : ST-14. **Livré** (audit du 7 décembre 2026) — preuve : INT `ParametresSessionControllerTest` ; client `SectionSession`, `PageRetourOrganisation` ; E2E `st14-authentification` ; ST-25 (hypothèses H-1 à H-4). |
| B.8.4 | Oui | Oui | Engagement : Service F et passerelles RDP de SQO. |
| B.8.5 | Oui | Oui | Identifiant et mot de passe uniques par l'Active Directory de l'organisme via LDAP : Keycloak livré avec la solution, fédéré en LDAP (ST-14, ADR 0026) ; liaison LDAP directe acceptée par l'addenda 03 (Q-65). Preuve : E2E `st14-authentification` (annuaire de démonstration OpenLDAP). |
| B.8.6 | — | Oui | Politique de verrouillage d'Active Directory ; compteur applicatif : ST-14. **Livré** (audit du 7 décembre 2026) — preuve : BDD `07-droits-securite` « Événements de sécurité » ; E2E `st12a-securite`. |
| B.8.7 | Oui | Oui | Aucune élévation de privilège ; refus par défaut (ADR 0007). |
| B.8.8 | Oui | Oui | Révocation et désactivation centrales, effet à la requête suivante (MT-07). |

## B.9 - Journalisation et traçabilité des accès et modifications

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| B.9.1 | Oui | Oui | Journal de configuration (MT-05) et journal de consultation (ST-13, MT-09 c). |
| B.9.2 | Oui | Oui | Date, activité, utilisateur, changements de droits journalisés (MT-05, MT-07). |
| B.9.3 | Oui | Oui | Conservation configurable (MT-08 b) ; 12 mois en ligne puis archives 5 ans : MT-08 c. **Livré** (audit du 7 décembre 2026) — preuve : BDD `07-droits-securite` « Conservation et archivage ». |

## B.10 - Sécurité informatique

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| B.10.1 | Oui | Oui | Engagement : gestion des rustines et des vulnérabilités. |
| B.10.2 | Oui | Engagement au développement dans les délais | ISO 27001 couverte par l'hébergeur partenaire, Microsoft Azure (décision du 14 décembre 2026) ; joindre la certification d'Azure et la matrice de responsabilité partagée. Risque : l'exigence vise le soumissionnaire. |
| B.10.3 | Oui | Oui | Balayage Tenable des serveurs et des images ; dépendances auditées. |
| B.10.4 | Oui | Oui | Engagement : gestion des rustines et des vulnérabilités. |
| B.10.5 | Oui | Oui | Chiffrement au repos du volume ; identifiants chiffrés en application (AES-GCM). |
| B.10.6 | Oui | Oui | Exclusions Defender fournies au déploiement. |
| B.10.7 | Oui | Oui | Engagement : gestion des rustines et des vulnérabilités. |
| B.10.8 | Oui | Oui | Engagement : gestion des rustines et des vulnérabilités. |
| B.10.9 | Oui | Oui | Engagement : gestion des rustines et des vulnérabilités. |
| B.10.10 | Oui | Oui | Nom, prénom et identifiants (NAM, dossier) chiffrés AES-GCM, clé par tenant hors base (ADR 0006, ADR 0040, ST-39) ; recherche par empreinte HMAC, illisibles par les administrateurs (réponse 63). **Livré** (audit du 7 décembre 2026) — preuve : BDD `04-parcours-patients` « Identifiants chiffrés ». |
| B.10.11 | Oui | Oui | TLS de bout en bout. |
| B.10.12 | Oui | Oui | IPS/IDS de l'infrastructure ; événements applicatifs (ST-12 a). |
| B.10.13 | Oui | Oui | Registre et signalement des événements de sécurité (ST-12 a). |
| B.10.14 | Oui | Oui | Gravité et rapport post-événement (ST-12 a). |
| B.10.15 | Oui | Oui | Signalement sous 4 heures (ST-12 a, CT-10.15.04). |
| B.10.16 | Oui | Oui | Engagement : gestion des rustines et des vulnérabilités. |
| B.10.17 | Oui | Oui | Defender EDR compatible. |
| B.10.18 | Oui | Oui | Tests d'intrusion, de performance (JMeter) et de charge avant la mise en ligne. |
| B.10.19 | Oui | Oui | **Livré** (audit du 7 décembre 2026) — preuve : défi anti-robot accessible sur la page de connexion (ST-55, ADR 0055), `DefiAntiRobotKeycloakIT` et E2E `st14-authentification` verts (portée Q-65). |

## B.11 - RÉSEAU LOCAL (LAN) ET RÉSEAU SANS-FIL WIFI

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| B.11.1 | Oui | Oui | Application Web légère, TLS ; preuve : E2E `b111-reseau-etendu` sous lien émulé 150 ms / 10 Mbit/s, ressources statiques compressées (ST-56, ADR 0056). |
| B.11.2 | Oui | Oui | Application Web légère, TLS ; réseau de l'organisme. |
| B.11.3 | Oui | Oui | Application Web légère, TLS ; réseau de l'organisme. |

## B.12 - HÉBERGEMENT (LOCALISATION ET GOUVERNANCE)

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| B.12.1 | Oui | Oui | Aucune extraction sans consentement ; export complet tracé (MT-09 a). |
| B.12.2 | Oui | Oui | Autorisation préalable de tout sous-traitant (A-2, Q-59). |
| B.12.3 | Oui | Oui | Engagement : plan de relève testé annuellement. |
| B.12.4 | Oui | Oui | Sondes de santé et métriques (ST-12 b). |

## B.13 - Profil du soumissionnaire et contrat de service

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| B.13.1 | Oui | Oui | Engagement contractuel (plan de projet, soutien, maintenance). |
| B.13.2 | Oui | Oui | Engagement contractuel (plan de projet, soutien, maintenance). |
| B.13.3 | Oui | Oui | Engagement contractuel (plan de projet, soutien, maintenance). |
| B.13.4 | Oui | Oui | Engagement contractuel (plan de projet, soutien, maintenance). |
| B.13.5 | Oui | Oui | Engagement contractuel (plan de projet, soutien, maintenance). |
| B.13.6 | Oui | Oui | Engagement contractuel (plan de projet, soutien, maintenance). |
| B.13.7 | Oui | Oui | Engagement contractuel (plan de projet, soutien, maintenance). |
| B.13.8 | Oui | Oui | Engagement contractuel (plan de projet, soutien, maintenance). |
| B.13.9 | Oui | Oui | Engagement contractuel (plan de projet, soutien, maintenance). |
| B.13.10 | Oui | Oui | Engagement contractuel (plan de projet, soutien, maintenance). |
| B.13.11 | Oui | Oui | Objectifs de 150 à 500 ms au 95e centile, mesurés (JMeter, SLO). |
| B.13.12 | Oui | Oui | Engagement contractuel (plan de projet, soutien, maintenance). |
| B.13.13 | Oui | Oui | Engagement contractuel (plan de projet, soutien, maintenance). |
| B.13.14 | Oui | Oui | Engagement contractuel (plan de projet, soutien, maintenance). |
| B.13.15 | Oui | Oui | Engagement contractuel (plan de projet, soutien, maintenance). |
| B.13.16 | Oui | Oui | Engagement contractuel (plan de projet, soutien, maintenance). |
| B.13.17 | Oui | Oui | Engagement contractuel (plan de projet, soutien, maintenance). |

## B.14 - Protection des renseignements personnels

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| B.14.1 | oui | Oui | Loi 25 : nécessité, chiffrement, journal de consultation, rétention, export, destruction attestée (ADR 0006, MT-08, MT-09). |

## B.15 - Développement durables

| ID | Obligatoire | Réponse proposée | Justification (référence) |
|---|---|---|---|
| B.15.1 | oui | Oui | Engagement d'entreprise. |
