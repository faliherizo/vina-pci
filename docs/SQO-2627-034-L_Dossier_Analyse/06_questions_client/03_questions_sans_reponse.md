# Questions restées sans réponse après l'addenda 04 — SQO-2627-034-L

> **Toutes répondues par l'addenda 05** (11 décembre 2026, questions 102 à 155 de Santé Québec, dans l'ordre de cette liste).
> Effets : [09_analyse_addenda_05.md](../reponses/09_analyse_addenda_05.md). Document conservé comme trace de l'envoi.

**Appel d'offres SQO-2627-034-L — Acquisition d'une solution informatique en prévention et contrôle des infections**\
**À l'attention de** : la gestionnaire du dossier, Santé Québec Outaouais (Régie 1.03.01)\
**De** : Vina IT Solution inc. — **état au 7 décembre 2026**, après les addendas 01 (19 novembre), 02 (30 novembre),
03 (3 décembre) et 04 (7 décembre 2026)

Ce document liste **uniquement** les questions qui n'ont pas reçu de réponse, en tout ou en partie. Chaque question propose, quand
c'est possible, l'hypothèse que nous retiendrons **sans réponse**, afin qu'une absence de réponse ne bloque pas la soumission.
Les questions marquées ★ conditionnent la conformité ou l'architecture de la solution : nous vous remercions de les traiter en
priorité. Nous savons qu'une question reçue 5 jours ouvrables ou moins avant l'ouverture du **22 décembre 2026 à 10 h** peut être
ignorée : ces questions vous sont transmises **avant le 14 décembre 2026**.

Les numéros **Q-n** sont ceux de notre registre ; les « réponses » citées sont celles de vos addendas.

## 1. Questions sans aucune réponse

### 1.1 Reprise du système maison « Service de protection des infections » (réponse 99, addenda 04)

| N° | Question | Sans réponse, nous retenons |
|---|---|---|
| Q-117 ★ | Selon la réponse 99, le système maison contient l'identification de l'usager, les épisodes de soins, les statuts de porteur et précautions additionnelles, ainsi que des prélèvements et résultats. Confirmez-vous qu'il ne contient **ni cas d'infection nosocomiale ni éclosions** ? | Seuls les statuts de porteur et les précautions additionnelles sont repris. |
| Q-118 ★ | Un porteur connu depuis 2011 peut n'avoir **aucun séjour** dans les 2 ans d'historique ADT à charger (annexe 4). La reprise doit-elle **créer son dossier** à partir de l'identification du fichier (NAM, nom, prénom, date de naissance), afin qu'il soit reconnu à son prochain épisode de soins ? L'**adresse** et le **téléphone** ne servant pas à la prévention des infections, nous proposons de ne pas les reprendre. | Dossier créé à partir du NAM, du nom, du prénom et de la date de naissance ; adresse et téléphone non repris. |
| Q-119 | **Portée** : faut-il reprendre tous les statuts de porteur depuis 2011, ou ceux des seuls porteurs de **BMR** ? Les statuts **levés** sont-ils repris (antécédent utile à l'admission) ? Quels micro-organismes composent « BMR » pour Santé Québec Outaouais (SARM, ERV, BGNPC, BGNMR ; *C. difficile* et *Candida auris* exclus ?) | Porteurs de BMR, statuts actifs et levés, depuis 2011 ; la liste des micro-organismes est paramétrable par l'équipe PCI. |
| Q-120 | Les **notes complémentaires** du système maison sont-elles à reprendre ? Il s'agit de texte libre, qui peut contenir des renseignements personnels. | Reprises et rattachées au statut ou à la précaution, visibles des seuls rôles PCI, jamais transmises (SI-SPIN, exports). |
| Q-121 | Les **prélèvements et résultats** du système maison sont-ils à reprendre comme résultats de laboratoire, ou seulement comme **preuve du statut** (date du prélèvement, micro-organisme) ? Les résultats postérieurs à la mise en service viendront du SIL-P. | Repris comme preuve du statut seulement. |
| Q-122 | Les **épisodes de soins** du système maison doublent l'historique ADT : faut-il les reprendre au-delà des 2 ans d'historique ADT ? | Non repris : les séjours viennent des systèmes d'admission. |

### 1.2 Interfaces

| N° | Question | Sans réponse, nous retenons |
|---|---|---|
| Q-116 ★ | **eRDV** transmet des messages **HL7 SIU** (réponse 101). Quel usage en attendez-vous ? Nous proposons d'**alerter l'équipe PCI** lorsqu'un porteur ou un usager sous précautions additionnelles a un rendez-vous à venir. Quels événements sont transmis (`S12` création, `S13` déplacement, `S14` modification, `S15` annulation, `S26` absence), dans quelle **version HL7**, et quel champ désigne la clinique (`AIL-3`) ? | `S12` à `S15`, HL7 2.5, clinique en `AIL-3`, alerte dans l'application. |
| Q-86 ★ | **CSV des admissions** (réponses 27 de l'addenda 02 et 44 de l'addenda 03) : **encodage** (UTF-8 ou Windows-1252), **séparateur**, ligne d'**en-tête**, **une ligne par mouvement** (admission, transfert, sortie) ou par séjour, **codes** d'établissement et d'unité, format des **dates**, volume par système (CHSLD, MDAA) ? | Fichier décrit dans la solution par l'équipe PCI (colonnes, séparateur, format des dates), sans programmation. |
| Q-89 | La réponse 61 (addenda 03) cite des flux « **ADT et IndexPatient** » : l'index patient est-il un flux distinct (ex. `ADT^A28` / `A31`) et doit-il alimenter la solution ? | L'index patient n'est pas lu ; l'identité vient des messages ADT. |
| Q-101 | **GIC** (bloc opératoire) : quels messages l'engin d'interface peut-il produire pour une intervention réalisée (`ADT^A08` ou `BAR^P12` avec segment `PR1`, `SIU^S12`, fichier) ? Quels champs sont disponibles : code d'intervention, date et heure, durée, chirurgien, classe de plaie, score ASA ? | `BAR^P12` HL7 2.5 avec `PR1` (code, date, chirurgien), rattaché au séjour par le numéro de visite. |
| Q-102 | **Renal insight** (hémodialyse) : les séances sont-elles transmissibles une par une (HL7 `PR1`, fichier quotidien), et qu'est-ce qui identifie le patient (NAM, numéro de dossier de quelle installation) ? | Une séance = un `PR1` dans un `BAR^P12`, patient identifié par le NAM. |
| Q-103 | **Medurge** (urgences), non cité à la réponse 100 : les visites à l'urgence parviennent-elles dans le flux ADT d'eClinibase (`ADT^A04`), ou par un flux propre ? | Flux ADT d'eClinibase, aucune interface Medurge distincte. |
| Q-106 | Pour chaque interface (eClinibase, eRDV, SIL-P, GIC, Renal insight, SI-SPIN), un **environnement d'essai** de l'engin d'interface sera-t-il disponible dès la phase 1, avec des **messages d'exemple** anonymisés ? | Essais d'abord contre nos simulateurs (messages fictifs), puis dans votre environnement d'essai dès son ouverture. |

### 1.3 Transmission à l'INSPQ (SI-SPIN)

| N° | Question | Sans réponse, nous retenons |
|---|---|---|
| Q-98 ★ | Pouvez-vous nous mettre en relation avec le **répondant technique SI-SPIN de l'INSPQ** avant l'adjudication, ou faut-il prévoir cette prise de contact au **démarrage de la phase 1** ? | Prise de contact au démarrage ; la transmission reste désactivée tant que l'INSPQ n'a pas validé le format. |
| Q-99 ★ | Pour démontrer B.7.3 (« transfert automatisé … éprouvé »), une démonstration contre un **simulateur** reproduisant le format convenu, puis une validation dans l'**environnement d'essai de l'INSPQ** (B.7.20) avant la production, est-elle acceptée ? | Démonstration contre le simulateur au dépôt ; essai INSPQ en phase 1. |
| Q-100 | Si l'INSPQ impose un autre **format** (CDA, fichier, formulaire web) ou **transport** (SFTP, MLLP, service web à certificat client), ce changement relève-t-il d'un **addenda au contrat** (B.7.27) ? | Changement de format inclus au prix s'il est communiqué en phase 1. |

### 1.4 Extraction de données (B.2.5)

| N° | Question | Sans réponse, nous retenons |
|---|---|---|
| Q-95 ★ | Acceptez-vous que **B.2.5** soit satisfaite par un **flux d'extraction lisible par Excel (Power Query) et Power BI**, authentifié par une clé personnelle révocable et journalisée, plutôt que par un lien ODBC direct sur les tables ? Un lien direct contournerait le chiffrement du nom et du NAM (B.10.10, réponse 63), la journalisation des accès (B.9.1) et le contrôle d'accès (B.10.11). Sinon, B.2.5 sera-t-elle notée non conforme ? | Flux d'extraction ; notre réponse à B.2.5 explique pourquoi l'ODBC direct n'est pas offert. |
| Q-96 | Si un accès de type ODBC reste attendu, à quelles données doit-il donner accès : **agrégats** seulement, données **dé-identifiées** par cas, ou données **nominatives** ? Avec quels outils (Excel, Power BI, SAS), pour quels rôles, à quelle fréquence de mise à jour ? | Entrepôt dé-identifié offert en option, mis à jour chaque nuit. |
| Q-97 | Les postes autorisent-ils Power Query « À partir du Web » vers un service HTTPS externe (mandataire, inspection TLS), et Power BI passe-t-il par une **passerelle de données** de l'organisme ? | Accès HTTPS direct (port 443) depuis les postes. |

### 1.5 Hébergement, sécurité, identité et contrat

| N° | Question | Sans réponse, nous retenons |
|---|---|---|
| Q-88 ★ | La réponse 54 (addenda 03) **préconise** SQL Server 2022+ ou Oracle 19c+. Une solution sur **PostgreSQL 17**, installée et administrée par le fournisseur (B.6.1), est-elle **conforme** à B.6.3, ou non conforme ou pénalisée ? | PostgreSQL au dépôt ; solution portable vers SQL Server ou Oracle après l'adjudication. |
| Q-90 ★ | Le gabarit SQ-EXI02 (§ 3.1) fait de Santé Québec le **propriétaire du code dès le départ**. Cette clause s'applique-t-elle à une solution **éditeur existante** (licence d'utilisation ; seul le code des adaptations propres à Santé Québec Outaouais serait cédé) ? Une **mise en dépôt** (entiercement) du code est-elle acceptée en alternative ? | — |
| Q-48, Q-94 ★ | Pour la **destruction** au terme du contrat (CT-10.15.05), une rotation bornée et attestée des sauvegardes suffit-elle, ou l'**effacement cryptographique** (destruction de la clé de chiffrement de l'organisme) est-il exigé ? Comment la sauvegarde **archivée 5 ans** du gabarit SQ-EXI02 (§ 6.1) se concilie-t-elle avec cette destruction ? | Effacement cryptographique, attesté, valant destruction des sauvegardes archivées. |
| Q-22, Q-92 | Les rôles sont-ils gérés dans la solution par le **pilote**, ou **provisionnés depuis les groupes** de l'annuaire (SCIM, synchronisation) ? Qu'est-ce que la solution **GIA** du gabarit SQ-EXI02 (§ 5.2), et comment se concilie-t-elle avec la **liaison LDAP directe** retenue à la réponse 57 ? Quel délai de révocation est attendu au départ d'un employé ? | Rôles gérés par le pilote dans la solution ; authentification par LDAP. |
| Q-91 | Le seuil de **500 ms** (SQ-EXI02 § 4.5) vise-t-il toutes les API, y compris les **exports** et les calculs d'indicateurs sur deux ans, ou seulement les interactions de l'utilisateur ? | — |
| Q-93 | Pouvez-vous transmettre le **cadre normatif GIU** (annexe à la Circulaire 2024-026), accessible seulement sur l'intranet du RTSS ? | — |
| Q-18 | Le lien **Service F** sert-il seulement au soutien à distance, ou aussi aux interfaces ? Quels délais d'obtention et quels coûts prévoir ? | — |
| Q-20 | Les postes passent-ils par un **mandataire (proxy)** ou une **inspection TLS** qui imposerait des contraintes (certificats, domaines à autoriser, WebSocket) ? | — |

### 1.6 Fonctions de prévention et contrôle des infections

| N° | Question | Sans réponse, nous retenons |
|---|---|---|
| Q-77 | **Recherche d'un patient par identifiant** (EF-025) : quels types d'identifiant doivent être recherchables (NAM, numéro de dossier par installation, ancien numéro) ? Une recherche par identifiant doit-elle être **consignée** au journal des consultations ? | Tous les types d'identifiant actifs sont recherchables ; la valeur cherchée n'est jamais journalisée, la consultation de la fiche trouvée l'est. |
| Q-82 | **Valeurs de liste suspendues** : la suspension doit-elle être **datée** ou programmée, porter un **motif**, s'appliquer **par installation** ? Une valeur suspendue reste-t-elle reconnue dans les **flux entrants** ? Faut-il pouvoir **supprimer** une valeur jamais employée ? | Suspension non datée et réversible, pour tout l'organisme ; valeur retirée des listes de choix, données existantes et flux entrants inchangés ; aucune suppression. |
| Q-83 | **Taux par micro-organisme** (A.4.7) : le micro-organisme d'un cas est-il celui du **résultat qui l'a déclenché** ? Un cas **polymicrobien** compte-t-il sous chaque organisme ? Le dénominateur est-il celui du taux global ? | Organismes du résultat déclencheur, cas compté sous chacun, dénominateur du taux global. |
| Q-84 | **Croisements** (A.7.5, B.2.6) : quels croisements de deux dimensions sont attendus (ex. spécialité × micro-organisme, unité × période) et, pour un taux croisé, quel **dénominateur** fait foi ? | Chaque dimension croisée avec les périodes financières ; pas de croisement de deux dimensions cliniques. |
| Q-107 | **Comparaison de courbes épidémiques** (réponse 67) : combien d'installations comparer sur un même graphique ? Au-delà de 6, les courbes ne se distinguent plus. | 6 au plus ; au-delà, ventilation par installation. |

### 1.7 Offre et livraison

| N° | Question | Sans réponse, nous retenons |
|---|---|---|
| Q-123 | Avec une **instance régionale unique** (réponse 102), comment répartir le prix entre les bons de commande émis **par installation** ? | Instance et licences au premier bon de commande ; activation et formation aux suivants. |

## 2. Questions partiellement répondues : ce qui reste sans réponse

| N° | Réponse reçue | Ce qui reste sans réponse |
|---|---|---|
| Q-85, Q-104 ★ | Contenu du système maison et export **CSV** (réponse 99, addenda 04). | Pouvez-vous transmettre la **description des colonnes** de l'export (nom, type, valeurs codées, format des dates) ou un fichier d'essai **fictif** ? À défaut, la solution permet à l'équipe PCI de décrire les colonnes elle-même, sans programmation. |
| Q-105 | Historique depuis **2011** ; portée pouvant être limitée aux porteurs de BMR après une évaluation de faisabilité (réponse 99). | La reprise est-elle une **condition d'acceptation** de la phase 1 (réponse 30, addenda 02) ? Nous proposons : seuls les statuts de porteur **actifs** conditionnent l'acceptation. |
| Q-87 | Flux d'admission **unique ou distincts**, les deux acceptés (réponse 100, addenda 04). | En flux unique, quel champ HL7 porte l'**établissement** (`MSH-4`, `PV1-3.4`) et quels **codes** désignent chaque installation ? À défaut : `PV1-3.4`, codes fournis au démarrage. |
| Q-07, Q-32 ★ | Admissions sous eClinibase (réponse 61) ; SI-SPIN hors ESV2 (réponse 43) ; eRDV en `SIU` (réponse 101). | Pour les flux passant par ESV2 (ADT, ORU, SIU) : **version HL7** (2.3, 2.5, 2.5.1), **types de messages** disponibles (`A01` à `A08`, `A13`, `A40` ; `ORU^R01`), **transport** (MLLP, fichier, HTTPS), **accusé** attendu, **environnement d'essai**. |
| Q-11 | Recueil BAnQ 2024 pour la conservation (réponse 45). | Les **politiques de gouvernance des renseignements** citées à CT-10.15.03 c : l'adresse donnée à la réponse 18 de l'addenda 02 (« https//cisss-outaouais.gouv.qc.ca ») est incomplète. |
| Q-14 ★ | Infonuagique conforme aux orientations de Santé Québec, sinon infrastructure interne (réponse 42) ; hébergeur accrédité CAG (SQ-EXI02 § 4.1). | L'interdiction de **sous-contrat** (RG-1.06.24, CT-10.04.01) vise-t-elle l'**hébergeur infonuagique** et les **composants tiers sous licence** ? |
| Q-15 ★ | — | Que recouvre « accès web sécurisé et **certifié RTSS** » : raccordement au RTSS, certification d'un organisme, liste d'hébergeurs approuvés ? |
| Q-17 | — | Quelle **EFVP** et quelle analyse de sécurité l'organisme mènera-t-il, et quelles **pièces** attend-il du fournisseur (architecture, matrice de contrôles, rapport de tests d'intrusion, SOC 2 / ISO 27001) ? |
| Q-21, Q-65 ★ | Liaison **LDAP directe** (réponses 57 et 98). | Le **MFA** est-il exigé, et pour quels rôles ? Que recouvrent les « **services externes** » soumis au **CAPTCHA** (B.10.19) ? |
| Q-24 | Recueil BAnQ 2024 (réponse 45). | **Qui doit pouvoir consulter** le journal d'audit et le journal des consultations (pilote, responsable de la protection des renseignements personnels) ? |
| Q-25, Q-71 | Portée du chiffrement : **nom et NAM** illisibles par les administrateurs (réponse 63). | Une **clé de chiffrement gérée par l'organisme** (BYOK, coffre de Santé Québec) est-elle exigée ? |
| Q-27 | Disponibilité de 99,95 % pour un hébergement infonuagique (SQ-EXI02 § 4.1). | En **installation sur vos serveurs**, quelle disponibilité et quelle **plage horaire** (24/7 ou heures de soutien) sont attendues ? |
| Q-28 ★ | Fréquences et rétentions de sauvegarde (SQ-EXI02 § 6.1). | Quels **RPO** et **RTO** sont attendus en cas de sinistre ? |
| Q-29, Q-56 ★ | CH 2025 : 39 862 admissions, 223 861 jours-présence (réponse 44) ; autres volumes non chiffrables (réponse 48). | **Utilisateurs simultanés** en pointe, **résultats microbiologiques** par jour (ordre de grandeur), nombre d'**unités** ; à défaut, confirmez-vous les hypothèses de dimensionnement de notre offre ? |
| Q-35, Q-54 | Déclarations et sexe SI-SPIN selon l'**INSPQ** (réponses 43, 46, 78). | Un **contact INSPQ** et un calendrier de travail peuvent-ils être fournis pendant la période de vérification ? Le champ **PID-8** (sexe) des ADT Clinibase CI, Clinibase et SICHELD est-il **toujours renseigné** ? |
| Q-47 | Une équipe d'intégration de la DTBI sera disponible (réponse 41). | **Quelle charge** (jours-personnes, disponibilité hebdomadaire) prévoir dans le calendrier des interfaces ? |
| Q-53 | Règles du Recueil BAnQ 2024, durées paramétrables (réponse 45). | **Qui approuve une disposition** (destruction ou versement) au terme d'une durée de conservation ? |
| Q-73 | Définitions INSPQ, saisie par la conseillère, alerte dans l'application (réponse 65). | **Destinataires** de l'alerte de complication de la DACD (conseillère au dossier, toute l'équipe PCI, microbiologiste) et **délai** attendu. |
| Q-74 | Le décès vient de l'ADT (réponse 66). | Faut-il distinguer le **décès attribuable** à l'infection du **décès toutes causes**, et qui en juge (conseillère, microbiologiste) ? |
| Q-80 | Les jours-présence sont fournis par l'ADT (réponse 72). | L'ADT transmet-il un **recensement** des jours-présence, ou la solution doit-elle les **calculer** à partir des mouvements ? Dans ce cas, quelle **convention** (jour d'admission compté, jour de sortie exclu, séjour d'un jour compté 0 ou 1) ? |
| Q-81 | Les conseillères déterminent et retirent la fin de portage ; renvoi à l'ADT souhaitable (réponse 73). | Quels **agents** et quels **motifs de fin de portage** font foi (voir aussi Q-119) ? Pour le renvoi à l'ADT : quel **message**, quel **transport** et quelle **destination** ? |

## 3. Questions retirées

Q-108 à Q-115 portaient sur la reprise des **cas d'infection** et des **éclosions** du système maison. La réponse 99 n'en fait pas
mention : elles sont retirées, sous réserve de la confirmation demandée à Q-117.

**Total : 33 questions sans aucune réponse et 21 questions partiellement répondues** (numéros regroupés comptés une fois).
