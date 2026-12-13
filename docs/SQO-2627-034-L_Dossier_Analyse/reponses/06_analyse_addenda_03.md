# Analyse de l'addenda 03 (3 décembre 2026) — réponses de Santé Québec Outaouais et gabarit SQ-EXI02

> Sources : [ADDENDA_03_REPONSES_AUX_QUESTIONS_SQO-2627-034-L.md](ADDENDA_03_REPONSES_AUX_QUESTIONS_SQO-2627-034-L.md) et
> [ADDENDA_03_SQ-EXI02_ExigencesTechnologiquesAC_V1.10.md](ADDENDA_03_SQ-EXI02_ExigencesTechnologiquesAC_V1.10.md) (PDF joints).
> L'addenda **a préséance** sur les documents initiaux et sur les addendas 01 et 02 en cas de contradiction. Dépôt confirmé au
> **22 décembre 2026, 10 h**.
> Notation : **C-n** = réponse n de l'addenda 03 (questions 31 à 98, dont 59-1) ; **B-n** = addenda 02 ; **A-n** = addenda 01 ;
> **Q-n** = notre [registre des questions](../06_questions_client/01_questions_ouvertes.md) ; **X-§** = section du gabarit SQ-EXI02.
> Questions restées sans réponse : [03_questions_sans_reponse.md](../06_questions_client/03_questions_sans_reponse.md).

## 1. Lecture d'ensemble

L'addenda 03 reprend **nos questions Q-23 à Q-81** presque mot pour mot (souvent deux fois : questions 32 à 79, puis 80 à 98 qui
renvoient aux premières). **54 de nos questions** reçoivent une réponse, complète ou partielle. Trois catégories d'effets :

- **Modifie la solution** (section 2.1) : 10 réponses changent une règle livrée ou ajoutent une fonction. Aucun code n'est modifié par
  cette analyse ; chaque effet est rattaché à une story proposée (section 5).
- **Décision structurante** (section 2.2) : la base de données (C-54) et la portée du chiffrement (C-63) appellent un ADR et une
  décision de l'utilisateur.
- **Confirme une hypothèse ou n'affecte que l'offre** (sections 2.3 et 2.4).

Le gabarit SQ-EXI02 (C-31, notre Q-50) est un **gabarit générique** de Santé Québec, pensé pour un SaaS : ses exigences
s'appliquent « au choix de Santé Québec » ; plusieurs contredisent la grille (installation sur les serveurs de l'organisme,
B.5.1 / B.6.1) ou l'addenda (LDAP direct, C-57). Analyse à la section 3.

## 2. Effets des réponses

### 2.1 Réponses qui modifient la solution

| Réponse | Notre question | Ce qui est répondu | Hypothèse livrée | Effet sur la solution |
|---|---|---|---|---|
| **C-32 / C-80** | Q-38 | Les définitions **INSPQ** font foi ; c'est le **fournisseur** qui les maintient dans la solution. | Définitions = données du tenant, rédigées par le pilote (ST-03) ; jeu d'exemples. | Livrer un **jeu de définitions INSPQ** (programmes SPIN en vigueur) maintenu par l'éditeur, publié dans le tenant et versionné ; le pilote ne fait plus que le consulter (ou l'adapter si permis). Engagement contractuel de mise à jour à chaque révision INSPQ. → **ST-31** |
| **C-35 / C-82** | Q-41 | **Notification dans l'application** seulement. | Alerte dans l'application ; **courriels** sans renseignement personnel (MT-08), alerte de complication par courriel (ST-23, ADR 0035). | Ajouter un **canal « dans l'application »** aux notifications (centre de notifications, compteur non lu) et rendre le **canal courriel désactivable par le tenant** (désactivé pour SQO). C-33 précise que les rapports sont envoyés **à la main** par courriel : aucun envoi automatisé. → **ST-32** |
| **C-65** | Q-73 | Complications DACD : définitions INSPQ, **saisie par la conseillère**, **alerte dans l'application** souhaitée. | Formulaire paramétré (MT-06 b) ; alerte par **courriel** (ST-23). | Saisie confirmée. L'alerte passe au canal « dans l'application » de ST-32. → **ST-32** |
| **C-64** | Q-72 | Réadmission : **30 jours**, **toute la région**, **exclure les réadmissions programmées**. | 30 jours configurables, tout le tenant, **aucune exclusion** (ST-18). | Exclure une réadmission **programmée** : lire le type d'admission (`PV1-4`, ex. « élective ») et le traduire par une correspondance du tenant ; le CSV d'historique (ST-29) reçoit la colonne correspondante. → **ST-33** |
| **C-66** | Q-74 | Mortalité : la date (et la cause) **viennent de l'ADT**. | Décès **saisi** dans la fiche (ST-22, ADR 0034). | Lire le décès dans l'ADT (`PID-29` date, `PID-30` indicateur, `PV1-36` disposition de sortie) ; la saisie reste possible en complément. La distinction attribuable / toutes causes n'est pas répondue (Q-74 reste partielle). → **ST-34** |
| **C-67** | Q-75 | Comparer **une année à l'autre** pour une même installation, et **une période à l'autre entre installations**. | Deux **programmes**, même installation, même période (A.7.4). | Deux modes de comparaison à ajouter : même courbe sur l'**année précédente** (superposition décalée de 12 mois) et **plusieurs installations** sur la même période. → **ST-35** |
| **C-68 / C-69** | Q-76 | Taux par **regroupements configurables** : tranche d'âge, unité ou secteur, installation ou **mission** (CH, CHSLD), spécialité ou service, type de soins, **clientèle** (pédiatrie, néonatologie). | Axes livrés : spécialité, médecin, période financière, installation. | Ajouter les axes **tranche d'âge** (bornes définies par le tenant), **unité**, **mission de l'installation** et **clientèle** (catalogue du tenant). → **ST-36** |
| **C-71** | Q-79 | Une **saisie** de l'intervention (type, chirurgien, date) est **acceptable** en phase 1. | Exposition « intervention » saisie (ST-03 bis) ; ventilation **par chirurgien non livrée** (◐). | Ajouter le **chirurgien** à l'intervention saisie et l'axe « chirurgien » aux ventilations des sites opératoires (A.1.7.3, A.4.7 passent de ◐ à ●). → **ST-37, livrée le 4 décembre 2026** : chirurgien choisi dans le catalogue désigné par le tenant (ADR 0046), axe « Chirurgien » nommé. |
| **C-76** | Q-33 | Consolider le patient entre installations par le **NAM** et les dossiers ; **recevoir et gérer les fusions** ; la **validation est faite dans eClinibase**, pas dans la solution. | Une fusion `A40` n'est **jamais** appliquée sans validation humaine (`FusionAValider` → file des exceptions). | Appliquer automatiquement une fusion reçue (`A40`, voire `A47` / `A37` à confirmer), avec traçabilité complète et possibilité de défusion par le pilote. → **ST-38** |
| **C-63** | Q-71 | Doivent être **illisibles par les administrateurs** : le **nom** et le **NAM**. | NAM et dossier chiffrés (AES-GCM, ADR 0006) ; **nom en clair** pour la recherche. | Chiffrer le **nom** (et le prénom) comme les identifiants ; recherche par **empreinte HMAC du nom normalisé** (égalité exacte, sans accents ni casse) ou par index aveugle de préfixes. Décision structurante → **D-5** (section 2.2), puis **ST-39**. |

### 2.2 Réponses qui appellent une décision structurante

| Réponse | Notre question | Ce qui est répondu | Pourquoi c'est structurant | Suite |
|---|---|---|---|---|
| **C-54** | Q-62 | Santé Québec **préconise** SQL Server 2022+ ou Oracle 19c+. | La solution repose sur PostgreSQL 17 : RLS forcée (ADR 0004), Liquibase, Testcontainers, JSONB. « Préconise » n'est pas « impose » : la conformité de PostgreSQL à B.6.3 reste incertaine. | Décision **D-4** ([décisions en attente](../../decisions-en-attente.md)) : (a) maintenir PostgreSQL et le justifier dans l'offre, (b) ajouter SQL Server 2022 comme SGBD supporté (RLS par prédicats de sécurité SQL Server, tests de contrat sur les deux), (c) poser une question de suivi (Q-88). |
| **C-63** | Q-71 | Nom et NAM illisibles par les administrateurs. | La recherche par nom partiel (`LIKE`) et le tri par nom deviennent impossibles en base sur des données chiffrées ; l'export et la portabilité doivent déchiffrer. | Décision **D-5** : choix du mode de recherche (égalité exacte, préfixes indexés, déchiffrement en mémoire sur une population bornée). La gestion de clé par l'organisme (BYOK) n'est pas répondue (Q-25, Q-71). |

### 2.3 Réponses qui confirment une hypothèse livrée

| Réponse | Notre question | Réponse | Hypothèse confirmée |
|---|---|---|---|
| C-33 / C-81 | Q-39 | Rapports et tableaux de bord **créés et adaptés par les utilisateurs autorisés**, croisements ; exemples : feuille de route des conseillères, indicateurs BMR ; aucun modèle disponible. | Indicateurs, ventilations et tableaux de bord **configurables** ; aucun rapport figé. À ajouter au script de démonstration : une « feuille de route des conseillères » (liste de travail) et un tableau BMR construits par configuration. |
| C-34 | Q-40 | Exports **Word et Excel**. | Formats DOCX et XLSX livrés (`DocxExportAdaptateur`, EF-009). |
| C-36 | Q-42 | **Français seulement**. | fr-CA de référence ; en-CA conservé (tenants futurs), sans coût pour SQO. |
| C-37 | Q-43 | Les gestionnaires d'unités **n'accèdent pas** à la solution. | Aucune licence ni profil « gestionnaire ». |
| C-38 | Q-44 | « Non » (aucune norme imposée, aucune aide technique déclarée). | WCAG 2.2 AA / SGQRI 008 3.0 maintenus (norme interne, sans coût). |
| C-40 / C-83 | Q-46 | Les **scénarios d'acceptation sont fournis par le soumissionnaire**. | Inventaire BDD et E2E par exigence ([scénarios](../04_roadmap/04_scenarios_exigences/README.md)) → plan d'essais de la période de vérification. |
| C-44 / C-95 | Q-52, Q-29 | Historique d'admission en **CSV** produit par l'équipe de bases de données ; CH 2025 : **39 862 admissions**, **223 861 jours-présence** ; CHSLD et MDAA bien moindres. | ST-29 (CSV décrit par le tenant). Volume : ~80 000 admissions sur 2 ans pour les CH → lots de 5 000 lignes (16 lots), à mesurer en tir (PERF). |
| C-45 / C-96 | Q-53, Q-11, Q-24 | Référence : **Recueil BAnQ 2024** ; règles par nature de renseignement, **durées paramétrables**, archives **accessibles aux personnes autorisées** pendant la conservation, intégrité et traçabilité. | Durées configurables sans défaut (MT-08), archivage puis disposition à double approbation (MT-08 c), **consultation des archives** (`ConsulterArchiveRequete`). À vérifier : règles par **nature** plutôt que par famille (granularité du catalogue de rétention). |
| C-50 | Q-58, Q-19 | L'environnement de test doit être **différent** de la production ; données fictives ou anonymisées acceptées. | Instance séparée (pile conteneurisée, ADR 0010) ; jeu de démonstration fictif. Formation dans l'environnement de test ou de préproduction (X-4.6). |
| C-53 / C-86 | Q-61 | **Aucun historique du SIL-P** ; 2 ans d'historique pour les **systèmes d'admission** seulement. | Chargement ADT seul (ST-10, ST-29). B.7.12 se limite à l'ADT. |
| C-55 / C-87 | Q-63 | Une **application Web** est conforme à B.1.6. | Application Web, aucun poste à installer. |
| C-56 / C-88 | Q-64 | Diagnostic, raison, statut porteur, médecin, spécialité **présents** dans les ADT. | Contexte clinique lu dans PV1, PV2, DG1 (ST-16 a). À reproduire dans le CSV d'historique (ST-29 : colonnes optionnelles à ajouter, voir ST-33). |
| C-58 / C-89 | Q-66 | Relance par **l'engin d'interface**. | File des exceptions et renvoi demandé à l'émetteur ; aucun contenu de message conservé. |
| C-60 / C-90 | Q-68 | **12 périodes**, par mois civil, exercice **d'avril à mars**. | Stratégie `MENSUELLE` disponible (ST-16 b) : configurer l'exercice d'avril à mars ; changer l'exemple « 13 × 4 semaines » de la documentation et du jeu de démonstration. |
| C-61 / C-91 | Q-69, Q-32 | Pas de cliniques externes. ADT et **IndexPatient** sous eClinibase : **Clinibase CI** (hôpitaux), **SICHELD** (CHSLD), **Clinibase** (MDAA). | Un connecteur par système, installation par message (ST-30). Le flux « IndexPatient » (index patient, ex. `A28` / `A31`) est à confirmer (Q-89). |
| C-62 / C-92 | Q-70 | Démonstration avec **SI-SPIN simulé** acceptée. | Destination simulée (ST-07). |
| C-70 | Q-78 | Mêmes règles de signal en CHSLD. | Même calcul pour toute installation (ST-06). |
| C-73 | Q-81 | Les **conseillères** déterminent et retirent la fin de portage ; renvoi à l'ADT **souhaitable**. | Fin de portage saisie (EF-006) ; renvoi livré (ST-28, ADR 0038). Agents et motifs non précisés (catalogue du tenant). |
| C-74 | Q-23 | Les conseillères ont accès à **toutes les installations et unités**. | Portée par installation (MT-07) conservée comme option ; profil SQO : toutes installations. Pas de bris de verre. |
| C-75 | Q-31 | « Temps réel » = disponible **dès réception et traitement** ; le **fournisseur précise le délai maximal**. | Évaluation dans la transaction de réception. À engager dans l'offre : délai réception → affichage (proposition : ≤ 5 s au 95e centile, à mesurer en tir). |
| C-77 | Q-34 | Nomenclatures **du SIL-P provincial**, correspondances lorsque requis. | Correspondances par système source (MT-04). |
| C-79 | Q-37 | Jours-présence, interventions, dialyse : **systèmes existants** ; jours-cathéter : **saisie**. | Jours-présence depuis l'ADT ; jours-cathéter saisis. Interventions et dialyse viendront de GIC et Renal insight en **phase 2** (C-52) ; saisie en phase 1 (C-71). |

### 2.4 Réponses qui n'affectent que l'offre, le contrat ou le calendrier

| Réponse | Notre question | Réponse | Effet |
|---|---|---|---|
| C-31 | Q-50 | SQ-EXI02 déposé. | Analyse à la section 3. |
| C-39, C-49 | Q-45, Q-57 | Adjudication **au plus tard le 31 mars 2027** ; vérification de 30 jours ouvrables **après** l'adjudication ; mise en production selon l'échéancier convenu. | Calendrier de l'offre : phase 1 après l'adjudication ; plus de contrainte « hiver 2027 ». |
| C-41 | Q-47 | Une **équipe d'intégration de la DTBI** est mise à disposition (charge non précisée). | Plan des interfaces. |
| C-42 | Q-49 | Infonuagique conforme aux orientations de Santé Québec, **sinon infrastructure interne** (= B-26). | Deux modes recevables ; SQ-EXI02 précise les orientations infonuagiques (section 3). |
| C-43 / C-94 | Q-51, Q-07, Q-35 | SI-SPIN **ne passe pas par ESV2** ; interface à réaliser **avec l'INSPQ**. | ADR 0022 (message HL7 v2 provisoire via ESV2) à réviser : destination SI-SPIN directe, format et transport à convenir avec l'INSPQ. Aucun code avant l'INSPQ ; le canal configurable (ST-07, ST-28) reste valable. |
| C-46 / C-84 | Q-54 | Sexe pour SI-SPIN : **avec l'INSPQ**. | Correspondances de sexe par système source (ST-13 bis) inchangées. |
| C-47 | Q-55 | **20 licences nommées**, accès CH et CHSLD selon les droits. | Bordereau. |
| C-48 / C-97 | Q-56 | Volumes **non chiffrables** (unités, ADT par jour, utilisateurs simultanés) ; résultats de laboratoire « importants ». | Hypothèses de dimensionnement à afficher dans l'offre (voir Q-56, toujours sans chiffre). |
| C-51 | Q-59 | Autorisation d'un intervenant **par le pilote** de l'application. | Procédure d'accès du soutien : demande au pilote, consignée. |
| C-52 / C-85 | Q-60 | Interfaces souhaitables (GIC, Renal insight, Medurge) **valorisées**, réalisées en **phase 2**. | À offrir en phase 2 (prix distinct). |
| C-57 / C-98 | Q-65, Q-21 | **Liaison LDAP directe**. | LDAP (ADR 0026) proposé par défaut ; OIDC / Entra ID conservé (SQ-EXI02 § 5.2). MFA et CAPTCHA non répondus. |
| C-59, C-59-1 | Q-67 | **Feuille 1** du bordereau ; heures de soutien **du bordereau** (8 h à 20 h en semaine, 8 h à 16 h fins de semaine et fériés). | Bordereau et plan de soutien ; elles priment aussi sur X-7.1 (8 h à 17 h). |
| C-72 | Q-80 | Les jours-présence **sont fournis par l'ADT**. | La convention de calcul n'est pas donnée : notre calcul (jour de sortie exclu) reste une hypothèse ; si un **recensement** de jours-présence est transmis par l'ADT, il pourra remplacer le calcul (Q-80 reste partielle). |

## 3. Gabarit SQ-EXI02 — exigences technologiques

> **Caduque depuis l'addenda 05** (11 décembre 2026) : le gabarit SQ-EXI02 ne s'applique pas à l'appel d'offres ; il est remplacé
> par la politique-cadre de Santé Québec, sans exigence technologique. Voir l'[analyse de l'addenda 05](09_analyse_addenda_05.md), section 4.

Le gabarit est **générique** (« la pertinence des sections est à votre choix ») et suppose un SaaS. Pour SQO, la grille impose
l'installation sur les serveurs de l'organisme (B.5.1, B.6.1) et C-42 admet les deux modes. Les exigences ci-dessous sont lues comme
**applicables si l'offre est infonuagique**, et **à titre de bonnes pratiques** en installation interne.

| Section | Exigence | Situation de la solution | Effet |
|---|---|---|---|
| X-3.1 | Santé Québec **propriétaire du code dès le départ** ; remise du code en dépôt **Git** ; **dictionnaire de modélisation** des données. | Dépôt Git ; MCD documenté (`03_mcd_global.md`) ; aucun dictionnaire de données livrable. | **Contrat** : la propriété du code d'une plateforme multi-tenant est incompatible avec un produit éditeur → question de suivi (Q-90) et réserve dans l'offre. **Livrable** : dictionnaire de données généré depuis les changelogs Liquibase (tables, colonnes, sens, chiffrement). |
| X-3.2 | **Certification** MSSS à la demande de Santé Québec, aux frais du fournisseur. | Aucune. | Coût à prévoir dans l'offre. |
| X-3.3 | Sortie de contrat : export des données **courantes et sauvegardées, journalisation comprise**. | Portabilité du tenant (MT-09 a) ; journaux inclus ? | Vérifier que l'archive de portabilité contient le **journal d'audit et le journal des consultations** ; sinon, les ajouter (petite story). |
| X-4.1 | SaaS privilégié, hébergeur accrédité **CAG**, critères élevés du **MCN** ; chiffrement **au repos** et **de bout en bout** ; classification **Protégé B, Modéré, Modéré** ; disponibilité **99,95 %**. | Chiffrement applicatif des identifiants ; TLS ; chiffrement au repos à la charge de l'hébergeur ; SLA proposé 99,9 % de 7 h à 19 h. | Offre infonuagique : hébergeur CAG au Québec, disponibilité 99,95 % (architecture haute disponibilité à chiffrer). Offre interne : disponibilité dépendante de l'infrastructure de SQO. |
| X-4.3 | Hébergement **au Québec** de préférence, sinon au Canada. | Hypothèse Canada/Québec (Q-16). | **Répond à Q-16.** |
| X-4.4 | Transport chiffré, **RGT** comme réseau fédérateur, accès d'administration par **VPN**. | TLS ; MLLP sur TLS (ST-15). | Architecture réseau de l'offre. |
| X-4.5 | **API ≤ 500 ms**, page d'accueil **≤ 2,8 s**, traitement des interfaces **≤ 4,2 s** ; surveillance des KPI PC et mobile ; seuils d'alerte. | SLO p95 : lecture 150 ms, liste 300 ms, écriture 500 ms ; **SLA proposé : écriture ≤ 1 s, traitements analytiques ≤ 4 à 10 s**. | Aligner les SLA sur 500 ms pour les API interactives ; préciser que les **exports et calculs analytiques** sont asynchrones ou hors de ce seuil (question de suivi Q-91). Mesurer la page d'accueil (budget 2,8 s) et le traitement d'un message (4,2 s) dans PERF-01. |
| X-4.6 | Environnements **développement, tests, préproduction (identique à la production), production** ; tout développement **approuvé par Santé Québec**. | Production + test (C-50). | Offre : 4 environnements en SaaS ; préproduction = test en installation interne (à convenir). Processus d'approbation des versions. |
| X-5.1 | Rehaussement hors heures, plan de retour arrière, **registre des changements** publié, documentation à jour. | Changesets Liquibase ; aide en ligne (MT-11). | Publier un registre des changements par version (notes de version). |
| X-5.2 | Comptes de l'annuaire **Entra ID**, accès gérés par la solution **GIA**. | OIDC / Entra ID (ADR 0036) et LDAP (ADR 0026). | **Contredit C-57** (LDAP direct) : les deux sont supportés ; l'offre propose LDAP pour SQO et Entra ID si Santé Québec l'impose. GIA non décrite → Q-92. |
| X-5.3 | Cadre normatif **GIU** (Circulaire 2024-026). | Identification du patient par types configurables (ADR 0006). | Lire la circulaire (non transmise ; lien intranet RTSS) → Q-93. |
| X-5.4 | **Tests d'intrusion** à la première mise en production et **à chaque mise à jour**, rapport partagé (COCD). | Tests de pénétration de la pile locale (`pentest/`). | **Répond à Q-26.** Prévoir le coût d'un test par version majeure. |
| X-6.1 | Sauvegardes chiffrées ; application : quotidienne 7 j, hebdomadaire 90 j ; données : quotidienne **15 j**, hebdomadaire **90 j**, archive **tous les 90 j conservée 5 ans** ; journaux : quotidienne, 90 j ; **restauration testée 2 fois par an**. | Rotation des sauvegardes proposée à 35 jours (Q-48, MT-09 b). | **Contradiction avec la destruction en fin de contrat** (CT-10.15.05) : une archive de 5 ans empêche l'effacement prouvé dans un délai court, sauf par **effacement cryptographique** (destruction de la clé du tenant). Renforce l'option « effacement cryptographique » de Q-48. |
| X-6.2 | Outils de surveillance, rapports périodiques de qualité de service, escalade des alertes. | Micrometer, actuator, SLI/SLO. | Modèle de rapport mensuel de service à joindre à l'offre. |
| X-6.3 | **Toute la journalisation envoyée dans un SIEM** paramétré pour Santé Québec. | SLF4J ; journal d'audit en base ; aucun export SIEM. | Ajouter un **export des journaux vers un SIEM** (format JSON structuré, syslog/HTTPS, sans renseignement personnel) → **ST-40**. |
| X-7.1 à X-7.5 | Soutien à 3 niveaux, priorités ITIL, temps de réponse (P1 10 min / résolution 2 h ; P2 15 min / 4 h ; P3 1 h / 1 j ; P4 4 h / 3 j), procédure d'escalade. | Plan de soutien à rédiger. | Plan de soutien de l'offre (heures du bordereau, C-59-1). |
| X-7.6 | Arrêts planifiés hors 8 h-17 h ; arrêts non planifiés annoncés 7 jours avant ; **bandeau sur le site au moins 24 h avant tout arrêt**. | Aucun bandeau d'annonce. | Ajouter un **bandeau d'arrêt planifié** publié par l'éditeur (console plateforme) et affiché à tous les utilisateurs du tenant → **ST-41**. |

## 4. Correspondance avec notre registre

| Notre question | Réponse | Statut après l'addenda 03 |
|---|---|---|
| Q-16 | X-4.3 | **Répondue** (Québec de préférence, sinon Canada) |
| Q-19, Q-58 | C-50 | **Répondues** |
| Q-23 | C-74 | **Répondue** |
| Q-26 | X-5.4 | **Répondue** |
| Q-27 | X-4.1, X-4.4 | **Répondue** si infonuagique (99,95 %) ; plage horaire non précisée en installation interne |
| Q-30 | X-4.5 | **Répondue** (500 ms, 2,8 s, 4,2 s) ; portée des 500 ms à préciser (Q-91) |
| Q-31 | C-75 | **Répondue** (délai maximal à engager par nous) |
| Q-33 | C-76 | **Répondue** |
| Q-34 | C-77 | **Répondue** |
| Q-35 | C-78, C-43 | **Partielle** : champs, formats et fréquences selon l'INSPQ |
| Q-37 | C-79 | **Répondue** |
| Q-38 | C-32 | **Répondue** |
| Q-39 | C-33 | **Répondue** |
| Q-41 | C-35, C-82 | **Répondue** |
| Q-42 | C-36 | **Répondue** (confirme B.1.1) |
| Q-43 | C-37 | **Répondue** |
| Q-44 | C-38 | **Répondue** (« Non ») |
| Q-45, Q-57 | C-39, C-49 | **Répondues** (adjudication au plus tard le 31 mars 2027 ; date de production à convenir) |
| Q-46 | C-40 | **Répondue** |
| Q-47 | C-41 | **Partielle** : charge de l'équipe DTBI non précisée |
| Q-49 | C-42 | **Répondue** |
| Q-50 | C-31 | **Répondue** (SQ-EXI02 reçu) |
| Q-51, Q-07 | C-43 | **Répondues** pour SI-SPIN (hors ESV2, avec l'INSPQ) ; Q-07 reste partielle pour l'ADT (version HL7, transport) |
| Q-52 | C-44 | **Répondue** (CSV, volumes CH 2025) |
| Q-53, Q-11, Q-24 | C-45 | **Partielles** : référence BAnQ reçue ; approbation d'une disposition, politiques de gouvernance (Q-11) et consultation du journal (Q-24) non répondues |
| Q-54 | C-46 | **Partielle** : renvoyée à l'INSPQ ; présence de PID-8 non répondue |
| Q-55 | C-47 | **Répondue** |
| Q-56, Q-29 | C-48, C-44 | **Partielles** : seuls les volumes annuels des CH sont donnés |
| Q-59 | C-51 | **Répondue** |
| Q-60 | C-52 | **Répondue** (phase 2) |
| Q-61 | C-53 | **Répondue** |
| Q-62 | C-54 | **Répondue** (« préconise ») ; acceptabilité de PostgreSQL à confirmer (Q-88) |
| Q-63 | C-55 | **Répondue** |
| Q-64 | C-56 | **Répondue** |
| Q-65, Q-21 | C-57 | **Partielles** : LDAP direct ; MFA et CAPTCHA (B.10.19) non répondus |
| Q-66 | C-58 | **Répondue** |
| Q-67 | C-59, C-59-1 | **Répondue** |
| Q-68 | C-60 | **Répondue** |
| Q-69 | C-61 | **Répondue** |
| Q-70 | C-62 | **Répondue** |
| Q-71, Q-25 | C-63 | **Partielles** : portée = nom et NAM ; clé gérée par l'organisme non répondue |
| Q-72 | C-64 | **Répondue** |
| Q-73 | C-65 | **Répondue** (destinataires et délai de l'alerte non précisés) |
| Q-74 | C-66 | **Partielle** : décès attribuable ou toutes causes non répondu |
| Q-75 | C-67 | **Répondue** |
| Q-76 | C-68, C-69 | **Répondue** |
| Q-78 | C-70 | **Répondue** |
| Q-79 | C-71 | **Répondue** |
| Q-80 | C-72 | **Partielle** : convention de calcul non donnée |
| Q-81 | C-73 | **Partielle** : agents et motifs de fin de portage non précisés |

Sans réponse : voir [03_questions_sans_reponse.md](../06_questions_client/03_questions_sans_reponse.md).

## 5. Stories proposées (non commencées)

Aucune n'est codée par cette analyse. Ordre proposé : effet sur la conformité, puis sur la démonstration.

| Story | Objet | Réponses | Exigences | Dépend de |
|---|---|---|---|---|
| ST-32 | Notifications **dans l'application** (centre, non lus) ; canal courriel désactivable par le tenant ; alerte de complication DACD dans l'application | C-35, C-65, C-82 | A.2.1, A.4.12, A.7.7, EF-006 | — |
| ST-38 | Fusion de dossiers (`A40`) **appliquée automatiquement**, tracée, défusion par le pilote | C-76 | EF-020, EF-024 | — |
| ST-33 | Réadmissions : **exclusion des réadmissions programmées** (type d'admission `PV1-4` + correspondance du tenant) | C-64 | A.4.11 | — |
| ST-36 | Ventilations : **tranche d'âge**, **unité**, **mission**, **clientèle** | C-68 | A.1.5, A.7.2 | — |
| ST-37 | **Chirurgien** de l'intervention saisie ; axe « chirurgien » des sites opératoires — **livrée** ([fiche](../05_stories/ST-37/01_story_et_analyse.md), ADR 0046) | C-71 | A.1.7.3, A.4.7 | — |
| ST-35 | Comparaison de courbes : **année précédente**, **plusieurs installations** | C-67 | A.7.4 | — |
| ST-34 | **Décès lu dans l'ADT** (`PID-29`, `PID-30`, `PV1-36`), saisie conservée | C-66 | A.4.6, A.4.8 | — |
| ST-31 | **Jeu de définitions INSPQ** maintenu par l'éditeur, publié et versionné dans le tenant | C-32 | A.3.1, A.3.4, A.3.5, A.5.1 | Définitions SPIN en vigueur (publiques, INSPQ) |
| ST-39 | **Nom chiffré** et recherche par empreinte | C-63 | B.10.10 | **D-5** |
| ST-40 | Export des journaux vers un **SIEM** | X-6.3 | B.9, B.10 | — |
| ST-41 | **Bandeau d'arrêt planifié** publié depuis la console plateforme | X-7.6 | B.13 | — |
| — | SGBD SQL Server 2022 supporté | C-54 | B.6.3 | **D-4** |

## 6. Questions de suivi (nouvelles)

| ID | Question | Lien |
|---|---|---|
| **Q-88** ★ | C-54 « préconise » SQL Server 2022+ ou Oracle 19c+ : une solution sur **PostgreSQL 17** (installée et administrée par le fournisseur, B.6.1) est-elle **conforme** à B.6.3, ou est-elle non conforme ou pénalisée ? | C-54, Q-62 |
| **Q-89** | C-61 cite des flux « **ADT et IndexPatient** » : l'index patient est-il un flux distinct (ex. `ADT^A28` / `A31`, mise à jour démographique) et doit-il alimenter la solution ? | C-61, C-76 |
| **Q-90** ★ | SQ-EXI02 § 3.1 fait de Santé Québec le **propriétaire du code dès le départ** : cette clause s'applique-t-elle à une solution **éditeur existante** (licence d'utilisation, code des adaptations propres à SQO), et une **mise en dépôt** (entiercement) du code est-elle une alternative acceptée ? | X-3.1, CT |
| **Q-91** | SQ-EXI02 § 4.5 : le seuil de **500 ms** vise-t-il toutes les API, y compris les **exports** et calculs d'indicateurs sur deux ans, ou seulement les interactions de l'utilisateur (lecture, recherche, enregistrement) ? | X-4.5, Q-30 |
| **Q-92** | SQ-EXI02 § 5.2 : qu'est-ce que la solution **GIA** et doit-elle provisionner les comptes et les rôles de la solution (SCIM, groupes) ? Comment se concilie-t-elle avec la liaison **LDAP directe** retenue en C-57 ? | X-5.2, C-57, Q-22 |
| **Q-93** | Pouvez-vous transmettre le **cadre normatif GIU** (annexe à la Circulaire 2024-026), accessible seulement sur l'intranet du RTSS ? | X-5.3 |
| **Q-94** | SQ-EXI02 § 6.1 prévoit une sauvegarde **archivée 5 ans** ; le contrat (CT-10.15.05) exige la **destruction** des données en fin de contrat. L'**effacement cryptographique** (destruction de la clé du tenant, rendant les sauvegardes illisibles) est-il accepté comme destruction des sauvegardes archivées ? | X-6.1, CT-10.15.05, Q-48 |

## 7. Suite

- Faire trancher **D-4** (SGBD) et **D-5** (chiffrement du nom) : [décisions en attente](../../decisions-en-attente.md).
- Transmettre les [questions sans réponse](../06_questions_client/03_questions_sans_reponse.md) et Q-88 à Q-94 avant le
  **14 décembre 2026** (5 jours ouvrables avant le dépôt du 22 décembre).
- Rédiger les fiches des stories de la section 5 avant tout code, dans l'ordre retenu par l'utilisateur.
- Réviser l'ADR 0022 (SI-SPIN hors ESV2), et mettre à jour la grille de conformité (B.6.3, B.10.10, A.1.5, A.4.11, A.7.4) après les
  décisions.
