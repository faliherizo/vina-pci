# Questions restées sans réponse après l'addenda 03 — SQO-2627-034-L

> État au **4 décembre 2026**, après les addendas 01 (19 novembre), 02 (30 novembre) et 03 (3 décembre 2026).
> Ce document liste **uniquement** les questions que nous avons posées et qui **n'ont pas reçu de réponse**, en tout ou en partie.
> Il sert de base au prochain envoi à la gestionnaire du dossier (Régie 1.03.01 : citer le numéro et le titre de l'appel d'offres).
> **Date limite utile : 14 décembre 2026** : une question reçue 5 jours ouvrables ou moins avant le dépôt du 22 décembre 2026 à 10 h
> peut être ignorée si elle n'entraîne pas d'addenda.
> Numérotation : **Q-n** = notre [registre](01_questions_ouvertes.md). Les questions marquées ★ conditionnent l'architecture ou la
> conformité et sont à envoyer en priorité. Analyse des réponses reçues : [06_analyse_addenda_03.md](../reponses/06_analyse_addenda_03.md).

## 1. Questions sans aucune réponse

| N° | Question | Pourquoi nous la posons |
|---|---|---|
| Q-18 | Le lien **Service F** sert-il seulement au soutien à distance, ou aussi aux interfaces ? Quels délais d'obtention et quels coûts prévoir ? | Calendrier de la phase 1 et coût du raccordement. |
| Q-20 | Les postes passent-ils par un **mandataire (proxy)** ou une **inspection TLS** qui imposerait des contraintes (certificats, domaines à autoriser, WebSocket) ? | Accès à la solution le jour du déploiement. |
| Q-22 | Les rôles et les droits sont-ils gérés dans la solution par le **pilote**, ou **provisionnés depuis les groupes** de l'annuaire (SCIM, synchronisation) ? Quel délai de révocation est attendu au départ d'un employé ? | Cycle de vie des comptes ; lien avec la solution GIA citée par le gabarit SQ-EXI02 (§ 5.2). |
| Q-48 ★ | Pour la **destruction** au terme du contrat (CT-10.15.05), une **rotation bornée et attestée des sauvegardes** suffit-elle, ou l'**effacement cryptographique** des sauvegardes est-il exigé ? Le gabarit SQ-EXI02 (§ 6.1) prévoit en outre une sauvegarde archivée **5 ans** : comment se concilie-t-elle avec la destruction en fin de contrat ? | Portée de la destruction des données et architecture de chiffrement. |
| Q-77 | **Recherche d'un patient par identifiant** (EF-025) : quels types d'identifiant doivent être recherchables (NAM, numéro de dossier par installation, ancien numéro) ? Une recherche par identifiant doit-elle être **consignée** au journal des consultations, comme l'affichage d'un identifiant ? | Liste des types proposés à la recherche ; journalisation des accès. |
| Q-82 | **Valeurs de liste suspendues** (référentiels) : la suspension d'une valeur doit-elle être **datée** ou programmée, porter un **motif**, s'appliquer **par installation** ? Une valeur suspendue doit-elle rester reconnue dans les **flux entrants** ? Faut-il pouvoir **supprimer** une liste vide ou une valeur jamais employée ? | Gestion des données de référence par le pilote. |
| Q-83 | **Taux par pathogène** (A.4.7) : le pathogène d'un cas est-il l'organisme du **résultat qui l'a déclenché** ? Un cas **polymicrobien** compte-t-il sous chaque organisme ? Le dénominateur est-il celui du taux global (jours-présence, interventions) ? | Calcul des taux par microorganisme. |
| Q-84 | **Croisements** (A.7.5, B.2.6) : quels croisements de **deux dimensions** sont attendus (ex. spécialité × pathogène, unité × période) et, pour un taux croisé, quel **dénominateur** fait foi ? | Rapports croisés configurables (réponse 33 : « sélectionner et croiser les données »). |
| Q-85 ★ | **Système maison** « Service de protection des infections » (réponse 28 de l'addenda 02) : quelles données seront fournies (cas, portages, éclosions, résultats, notes), sur quelle **profondeur**, et pouvez-vous transmettre la **description des colonnes** (nom, type, valeurs codées) d'un CSV d'essai, même fictif ? Cette reprise est-elle une **condition d'acceptation de la phase 1** ? | Reprise non chiffrable sans les colonnes ; paiement de la phase 1 lié au chargement des données (réponse 30 de l'addenda 02). |
| Q-86 ★ | **CSV des admissions** (réponses 27 de l'addenda 02 et 44 de l'addenda 03) : **encodage** (UTF-8 ou Windows-1252), **séparateur**, ligne d'**en-tête**, **une ligne par mouvement** (admission, transfert, sortie) ou par séjour, **codes** d'établissement et d'unité utilisés, format des **dates**, et volume par système (CHSLD, MDAA) ? | Lecture et conversion du fichier d'historique. |
| Q-87 | Si le flux d'admission est **consolidé** sous eClinibase (réponse 22 de l'addenda 02, réponse 61 de l'addenda 03) : quel champ HL7 porte l'**établissement** (`MSH-4`, `PV1-3.4`) et quels **codes** désignent chaque installation ? | Rattachement de chaque séjour à la bonne installation. |

## 2. Questions partiellement répondues : ce qui reste sans réponse

| N° | Réponse reçue | Ce qui reste sans réponse |
|---|---|---|
| Q-07, Q-32 ★ | Systèmes d'admission sous eClinibase (réponse 61) ; SI-SPIN hors ESV2 (réponse 43). | Pour les **flux d'admission (ADT) et de résultats (ORU) passant par ESV2** : **version HL7** (2.3, 2.5, 2.5.1), **types de messages** disponibles (`A01` à `A08`, `A13`, `A40` ; `ORU^R01`), **transport** (MLLP, fichier, HTTPS), **accusé** attendu, **environnement d'essai**. |
| Q-11 | Recueil BAnQ 2024 pour la conservation (réponse 45). | Les **politiques de gouvernance des renseignements** citées à CT-10.15.03 c (l'adresse de la réponse 18 de l'addenda 02, « https//cisss-outaouais.gouv.qc.ca », est incomplète). |
| Q-14 ★ | Infonuagique conforme aux orientations de Santé Québec, sinon infrastructure interne (réponse 42) ; hébergeur accrédité CAG (SQ-EXI02 § 4.1). | L'interdiction de **sous-contrat** (RG-1.06.24, CT-10.04.01) vise-t-elle l'**hébergeur infonuagique** et les **composants tiers sous licence** ? |
| Q-15 ★ | — | Que recouvre « accès web sécurisé et **certifié RTSS** » : raccordement au RTSS, certification d'un organisme, liste d'hébergeurs approuvés ? |
| Q-17 | — | Quelle **EFVP** et quelle analyse de sécurité l'organisme mènera-t-il, et quelles **pièces** attend-il du fournisseur (architecture, matrice de contrôles, rapport de tests d'intrusion, SOC 2 / ISO 27001) ? |
| Q-21, Q-65 ★ | Liaison **LDAP directe** (réponses 57 et 98). | Le **MFA** est-il exigé, et pour quels rôles ? Que recouvrent les « **services externes** » soumis au **CAPTCHA** (B.10.19) ? |
| Q-24 | Recueil BAnQ 2024 (réponse 45). | **Qui doit pouvoir consulter** le journal d'audit et le journal des consultations (pilote, responsable de la protection des renseignements personnels) ? |
| Q-25, Q-71 | Portée : **nom et NAM** illisibles par les administrateurs (réponse 63). | Une **clé de chiffrement gérée par l'organisme** (BYOK, coffre de Santé Québec) est-elle exigée ? |
| Q-27 | Disponibilité 99,95 % pour un hébergement infonuagique (SQ-EXI02 § 4.1). | En **installation sur vos serveurs**, quelle disponibilité et quelle **plage horaire** (24/7 ou heures de soutien) sont attendues de la solution ? |
| Q-28 ★ | Fréquences et rétentions de sauvegarde (SQ-EXI02 § 6.1). | Quels **RPO** et **RTO** sont attendus en cas de sinistre ? |
| Q-29, Q-56 ★ | CH 2025 : 39 862 admissions, 223 861 jours-présence (réponse 44) ; autres volumes non chiffrables (réponse 48). | **Utilisateurs simultanés** en pointe, **résultats microbiologiques** par jour (ordre de grandeur), nombre d'**unités** ; à défaut, confirmez-vous les hypothèses de dimensionnement de notre offre ? |
| Q-35, Q-54 | Déclarations et sexe SI-SPIN selon l'**INSPQ** (réponses 43, 46, 78). | Un **contact INSPQ** et un calendrier de travail peuvent-ils être fournis pendant la période de vérification ? Le champ **PID-8** (sexe) des ADT Clinibase CI, Clinibase et SICHELD est-il **toujours renseigné** ? |
| Q-47 | Une équipe d'intégration de la DTBI sera disponible (réponse 41). | **Quelle charge** (jours-personnes, disponibilité hebdomadaire) prévoir dans le calendrier des interfaces ? |
| Q-53 | Règles du Recueil BAnQ 2024, durées paramétrables (réponse 45). | **Qui approuve une disposition** (destruction ou versement) au terme d'une durée de conservation ? |
| Q-73 | Définitions INSPQ, saisie par la conseillère, alerte dans l'application souhaitée (réponse 65). | **Destinataires** de l'alerte de complication de la DACD (conseillère au dossier, toute l'équipe PCI, microbiologiste) et **délai** attendu. |
| Q-74 | Le décès vient de l'ADT (réponse 66). | Faut-il distinguer le **décès attribuable** à l'infection du **décès toutes causes**, et qui en juge (conseillère, microbiologiste) ? |
| Q-80 | Les jours-présence sont fournis par l'ADT (réponse 72). | L'ADT transmet-il un **recensement** des jours-présence (fichier ou message), ou la solution doit-elle les **calculer** à partir des mouvements ? Dans ce cas, quelle **convention** (jour d'admission compté, jour de sortie exclu, séjour d'un jour compté 0 ou 1) ? |
| Q-81 | Les conseillères déterminent et retirent la fin de portage ; renvoi à l'ADT souhaitable (réponse 73). | Quels **agents** (SARM, ERV, BGNPC, BGNMR, *C. difficile*, *Candida auris*) et quels **motifs de fin de portage** font foi ? Pour le renvoi à l'ADT : quel **message**, quel **transport** et quelle **destination** ? |
