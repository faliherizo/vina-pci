# Analyse de l'addenda 04 (7 décembre 2026) — réponses de Santé Québec Outaouais

> Source : [ADDENDA_04_REPONSES_AUX_QUESTIONS_SQO-2627-034-L.md](ADDENDA_04_REPONSES_AUX_QUESTIONS_SQO-2627-034-L.md)
> (transcription du PDF joint). L'addenda **a préséance** sur les documents initiaux et sur les addendas 01 à 03 en cas de
> contradiction. Dépôt confirmé au **22 décembre 2026, 10 h**.
> Notation : **D-n** = réponse n de l'addenda 04 (questions 99 à 102, **numérotation de Santé Québec**, distincte de notre registre) ;
> **C-n** = addenda 03 ; **B-n** = addenda 02 ; **Q-n** = notre [registre des questions](../06_questions_client/01_questions_ouvertes.md).
> Questions restées sans réponse : [03_questions_sans_reponse.md](../06_questions_client/03_questions_sans_reponse.md).

## 1. Lecture d'ensemble

L'addenda 04 répond à **4 questions**, posées par des soumissionnaires (pas dans notre formulation). Elles recoupent nos questions
sur le **système maison** (Q-85, Q-104, Q-105), le **flux d'admission consolidé** (Q-87, Q-103) et l'**instance unique**. Aucune
autre de nos questions n'est répondue : la liste de [03_questions_sans_reponse.md](../06_questions_client/03_questions_sans_reponse.md)
reste à envoyer **avant le 14 décembre 2026**.

Deux réponses **modifient la solution** : le contenu et la profondeur du système maison (D-99) et le type des messages eRDV (D-101).
Deux **confirment** l'architecture livrée (D-100, D-102). Aucun code n'est modifié par cette analyse ; chaque effet est rattaché à une
story proposée (section 4).

## 2. Effets des réponses

### 2.1 Réponses qui modifient la solution

| Réponse | Nos questions | Ce qui est répondu | Hypothèse livrée | Effet sur la solution |
|---|---|---|---|---|
| **D-99** — contenu | Q-85, Q-104 | Le système maison contient : **identification** (NAM, nom, prénom, date de naissance, adresse, téléphone, issus de l'ADT) ; **épisodes de soins** (admission, départ, installation, unité, chambre) ; **information PCI** (statut de porteur, type de précautions, micro-organisme, dates de début et de fin, **notes complémentaires**) ; **prélèvements et résultats** (dates et résultats). Format : **un export CSV**. | Reprises par gabarit ou description des colonnes : portages (ST-47), précautions (ST-48), **cas** (ST-49), **éclosions** (ST-50). | **Portages et précautions confirmés** : ST-47 et ST-48 couvrent le cœur du fichier ; l'export CSV se reprend par la **description des colonnes** (ST-47 CA-3), sans attendre un gabarit. **Ni cas d'infection ni éclosion** ne sont cités : ST-49 et ST-50 restent des capacités génériques, probablement **sans objet pour SQO** (à confirmer, Q-117) ; Q-108 à Q-115 deviennent alors sans objet. **Non repris aujourd'hui** : notes complémentaires, prélèvement et résultat à l'origine d'un statut (Q-120, Q-121) → **ST-54**. **Adresse et téléphone** ne sont pas nécessaires à la PCI : non repris (minimisation, Loi 5), à confirmer (Q-118). |
| **D-99** — profondeur | Q-105 | Historique depuis **environ 2011** ; la portée pourra être **limitée aux usagers porteurs de BMR** après l'évaluation de faisabilité. | Profondeur **figée à 2 ans** (`LectureReprise.PROFONDEUR = Period.ofYears(2)`, comme l'ADT de B.7.11) ; le patient doit **déjà exister** (reprise ADT de ST-10 ou ST-29). | Deux écarts. (1) Une profondeur figée dans le code contredit l'[ADR 0005](../../adr/0005-configuration-dynamique-par-catalogues.md) et la réponse : la profondeur devient un **paramètre du tenant**, par nature reprise, avec un **filtre d'agents** facultatif (BMR seulement) → **ST-52**. (2) Un porteur de 2011 sans séjour depuis 2 ans **n'existe pas** dans la plateforme : sa ligne serait rejetée, et l'alerte à l'admission ne le reconnaîtrait pas à son retour. La reprise doit **créer le patient** à partir de l'identification du fichier (NAM, nom, prénom, date de naissance ; nom chiffré, ADR 0040) → **ST-53**. |
| **D-101** | Q-07, Q-32 | Les transactions **eRDV** sont des messages **HL7 SIU** (rendez-vous). | Aucun message `SIU` lu ; l'[ADR 0051](../../adr/0051-actes-recus-par-pr1-en-expositions.md) écarte `SIU^S12` **pour les actes** (un rendez-vous n'est pas un acte réalisé). | L'interface eRDV figure à la liste des interfaces **à développer** du devis (section Interfaces) : sans lecteur `SIU`, elle n'est pas livrable. Réception `SIU^S12` à `S15` (création, déplacement, modification, annulation), patient rapproché par ses identifiants, **alerte « porteur attendu en clinique »** sur le canal dans l'application (ST-32) quand un porteur ou un usager sous précautions a un rendez-vous ; l'ADR 0051 n'est pas remis en cause (un rendez-vous ne crée aucune exposition). Usage exact à confirmer (Q-116) → **ST-51**. |

### 2.2 Réponses qui confirment l'architecture livrée

| Réponse | Nos questions | Ce qui est répondu | Ce qui est livré |
|---|---|---|---|
| **D-100** | Q-87, Q-103 | eClinibase, eRDV, Clinibase CI, Clinibase et SICHELD : **un seul flux ou des flux distincts**, les deux configurations sont acceptées. | Un **connecteur par système source** (ST-10) ou un **flux consolidé** dont l'installation est lue dans `PV1-3.4` (ST-30) : les deux sont déjà paramétrables par le tenant. Restent sans réponse le champ et les **codes** d'établissement (Q-87) et le cas de Medurge (Q-103). |
| **D-102** | — (question d'un autre soumissionnaire) | **Une seule instance régionale multisite** ; les modalités de livraison par installation seront précisées avec le fournisseur retenu. | Un **tenant** SQO et ses **installations** (MT-03, [ADR 0004](../../adr/0004-multi-locataire-base-partagee-rls.md)) : conforme. La répartition des bons de commande par installation n'affecte que l'offre (Q-123, basse). |

## 3. Correspondance avec notre registre

| Nos questions | Réponse | État après l'addenda 04 |
|---|---|---|
| Q-85 | D-99 | **Partielle** : contenu, format CSV et profondeur connus ; **description des colonnes** et lien avec l'acceptation de la phase 1 non donnés |
| Q-104 | D-99 | **Partielle** : un export CSV, sans gabarit ; nous le reprendrons par description des colonnes (ST-47 CA-3) ; la **description** reste à obtenir |
| Q-105 | D-99 | **Partielle** : profondeur ≈ 2011, portée peut-être limitée aux porteurs de BMR ; **condition d'acceptation** de la phase 1 non répondue (le chargement reste « sous réserve de faisabilité ») |
| Q-87 | D-100 | **Partielle** : flux unique ou distincts acceptés ; champ et codes d'établissement non donnés |
| Q-07, Q-32 | D-101 | **Partielle** : eRDV en `SIU` ; version HL7, transport, accusé et environnement d'essai des flux ESV2 non donnés |
| Q-103 | — | **Sans réponse** (Medurge n'est pas cité par D-100) |
| Q-108 à Q-115 | D-99 | **Sans objet probable** : le système maison ne contient ni cas ni éclosions ; remplacées par Q-117 (confirmation) |

## 4. Stories proposées

| Story | Objet | Réponse | Dépend de |
|---|---|---|---|
| **ST-51** | Réception des rendez-vous **eRDV** (`SIU^S12` à `S15`) et alerte « porteur attendu en clinique » dans l'application | D-101, devis (Interfaces) | Q-116 (hypothèse par défaut retenue sans réponse) — **livrée le 7 décembre 2026** ([fiche](../05_stories/ST-51/01_story_et_analyse.md), [ADR 0054](../../adr/0054-rendez-vous-siu-dans-le-parcours.md)) |
| **ST-52** | **Portée de reprise choisie par le pilote** à chaque reprise (date « Reprendre depuis », 2 ans proposés) et filtre d'agents facultatif pour les portages, en remplacement de la constante de 2 ans — **livrée le 7 décembre 2026** ([fiche](../05_stories/ST-52/01_story_et_analyse.md)) | D-99 | Q-119 |
| **ST-53** | **Création du patient** par la reprise des portages et des précautions, à partir de l'identification du fichier (sans adresse ni téléphone) — **livrée le 7 décembre 2026** ([fiche](../05_stories/ST-53/01_story_et_analyse.md)) | D-99 | Q-118 |
| **ST-54** | **Notes complémentaires** et **prélèvement d'origine** (date, résultat) rattachés au portage ou à la précaution repris — **livrée le 7 décembre 2026** ([fiche](../05_stories/ST-54/01_story_et_analyse.md)) | D-99 | Q-120, Q-121 |

ST-49 (cas) et ST-50 (éclosions) restent livrées : une autre organisation peut en avoir l'usage. Si Q-117 confirme leur absence du
système maison, l'offre SQO ne les cite plus comme reprises prévues.

## 5. Questions de suivi (nouvelles)

Chaque question est **fermée** : elle dit ce que nous retiendrons sans réponse. Ajoutées au registre (section 14).

| ID | Question | Réponse source | Hypothèse retenue sans réponse | Priorité |
|---|---|---|---|---|
| Q-116 ★ | **eRDV** (D-101) : quel usage attendez-vous des rendez-vous `SIU` ? Nous proposons d'alerter l'équipe PCI qu'un **porteur** ou un usager **sous précautions** a un rendez-vous à venir. Quels événements sont transmis (`S12` création, `S13` déplacement, `S14` modification, `S15` annulation, `S26` absence), en quelle version HL7, et quel champ porte la clinique (`AIL-3`) ? | D-101 | `S12` à `S15`, HL7 2.5, lieu en `AIL-3`, alerte dans l'application | Haute |
| Q-117 ★ | **Système maison** (D-99) : confirmez-vous qu'il ne contient **ni cas d'infection ni éclosions** ? La reprise se limiterait alors aux statuts de porteur et aux précautions. | D-99 | Ni cas ni éclosions repris | Haute |
| Q-118 ★ | Un porteur connu depuis 2011 peut n'avoir **aucun séjour** dans les 2 ans d'historique ADT : la reprise doit-elle **créer son dossier** à partir de l'identification du fichier (NAM, nom, prénom, date de naissance) ? L'**adresse** et le **téléphone** ne servent pas à la PCI : nous proposons de ne pas les reprendre. | D-99, B.7.11 | Dossier créé ; adresse et téléphone non repris | Haute |
| Q-119 | **Portée** (D-99) : reprendre tous les statuts de porteur depuis 2011, ou les seuls porteurs de **BMR** ? Les statuts **levés** sont-ils repris (antécédent utile à l'admission) ? Quels agents composent « BMR » (SARM, ERV, BGNPC, BGNMR ; *C. difficile* et *Candida auris* exclus ?) | D-99, Q-81 | Porteurs de BMR, statuts actifs et levés, depuis 2011 ; liste d'agents paramétrable par le tenant | Moyenne |
| Q-120 | Les **notes complémentaires** sont-elles à reprendre ? Texte libre pouvant contenir des renseignements personnels : nous proposons de les rattacher au statut ou à la précaution, visibles des seuls rôles PCI, jamais transmises (SI-SPIN, exports). | D-99 | Reprises ainsi | Moyenne |
| Q-121 | Les **prélèvements et résultats** du système maison sont-ils à reprendre comme résultats de laboratoire, ou seulement comme **preuve du statut** (date du prélèvement, micro-organisme) ? Les résultats depuis la mise en service viennent du SIL-P. | D-99 | Preuve du statut seulement | Moyenne |
| Q-122 | Les **épisodes de soins** du système maison doublent l'historique ADT : faut-il les reprendre au-delà des 2 ans de l'ADT (B.7.11) ? | D-99 | Non repris : les séjours viennent de l'ADT (ST-10) et du CSV des admissions (ST-29) | Basse |
| Q-123 | **Livraison** (D-102) : avec une instance régionale unique, comment répartir le prix entre les bons de commande **par installation** (instance et licences au premier bon, activation et formation aux suivants) ? | D-102 | Cette répartition au bordereau | Basse |

## 6. Suite

1. Envoyer avant le **14 décembre 2026** la liste [03_questions_sans_reponse.md](../06_questions_client/03_questions_sans_reponse.md)
   (version PDF jointe), qui intègre Q-116 à Q-123.
2. Décider de l'engagement des stories ST-51 à ST-54 (ST-51 et ST-52 sont indépendantes des réponses ; ST-53 et ST-54 suivent
   l'hypothèse par défaut si Q-118, Q-120 et Q-121 restent sans réponse).
