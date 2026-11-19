# Validation de l'appel d'offres SQO-2627-034-L et du dossier d'analyse

**Date de la revue :** 9 novembre 2026 · **Objet :** relire les cinq PDF de l'appel d'offres, confronter le dossier d'analyse existant
et consigner ce qui est confirmé, corrigé, ajouté ou reste à obtenir. Ce document fait foi sur l'état de validation ; les autres
documents du dossier y renvoient.

Conventions de statut (inchangées) : **[SOURCE]** cité d'un PDF · **[DÉDUCTION]** dérivé logiquement · **[PROPOSITION]** choix de
conception · **[À VALIDER]** à obtenir du client. Références : `DV-p.N` = Devis page N ; `RG-x.y` = Régie clause x.y ;
`CT-x.y` = Contrat clause x.y ; `FS-x` = Formulaire de soumission ; `FR-n` = Facteurs d'évaluation de rendement, fiche n.

---

> **Addenda 01 (19 novembre 2026)** : réponses aux questions Q-04 à Q-16, Q-36, Q-43 ; analyse, décisions et nouvelles questions
> dans [reponses/02_analyse_addenda_01.md](../reponses/02_analyse_addenda_01.md). Il a préséance sur les constats ci-dessous
> lorsqu'ils divergent (notamment : NAS non nécessaire, A-14 ; données SI-SPIN : date de naissance, numéro de dossier, sexe, A-15 ;
> ESV2 en HL7, A-10 ; 2 ans d'admissions depuis eClinibase, A-4 et A-8).

> **Pièces reçues le 19 novembre 2026** (Q-01 à Q-03) : grille de conformité, critères d'évaluation et bordereau de prix, convertis
> dans `00_sources/06` à `08` et analysés dans [reponses/03_analyse_pieces_manquantes.md](../reponses/03_analyse_pieces_manquantes.md) ;
> réponses proposées énoncé par énoncé dans [reponses/04_reponses_proposees_conformite.md](../reponses/04_reponses_proposees_conformite.md).

## 1. Corpus réellement analysé

| Document | Pages | Transcrit dans `00_sources/` avant la revue | Statut après la revue |
|---|---:|---|---|
| Devis technique | 25 | Oui (`01_devis_technique.md`) | Relu intégralement |
| Régie | 41 | Oui (`02_regie_appel_offres.md`) | Relu intégralement |
| Facteurs d'évaluation de rendement | 8 | Oui (`03_facteurs_evaluation_rendement.md`) | Relu intégralement |
| **Contrat de licence d'utilisation** | 42 | **Non** | Extraits structurants : [`00_sources/04_contrat_extraits.md`](../00_sources/04_contrat_extraits.md) |
| **Formulaire de soumission** | 23 | **Non** | Extraits structurants : [`00_sources/05_formulaire_soumission_extraits.md`](../00_sources/05_formulaire_soumission_extraits.md) |

**Correction :** le dossier affirmait reposer sur « trois PDF ». Cinq PDF sont fournis ; le Contrat et le Formulaire ajoutent des
obligations qui changent l'architecture (renseignements de santé, export structuré, destruction, événements de sécurité).

**Confirmé :** l'annexe 7.00 « Grille des exigences de conformité » est **vide** dans le Formulaire (FS p. 23) : la grille A/B est
un fichier séparé non reçu. Les identifiants A.1.1…B.14.1 cités par FR restent sans libellé. → Question Q-01.

## 2. Faits contractuels confirmés

| Sujet | Valeur | Référence |
|---|---|---|
| Émission / dépôt | 4 nov. 2026 / **7 déc. 2026, 10 h 00** | RG sommaire, RG-1.06.11 |
| Questions | Par courriel ; ignorables si reçues ≤ 5 jours ouvrables avant le dépôt sans modification aux documents | RG-1.03.01 |
| Mode d'adjudication | **Prix ajusté le plus bas** ; K = **20 %** ; seuil qualité 70/100 ; prix ajusté = prix / (1 + K·(note − 70)/30) | RG-1.13.06, annexe 1.13.03 B |
| Double enveloppe | Offre qualitative (A) sans aucun prix, offre financière (B) ; deux PDF distincts en électronique | RG-1.06.03, 1.08.04 |
| Démonstration | PCI 45 min + 20 min questions ; technique 30 min + 15 min ; énoncés A **et** B démontrés fonctionnels | DV-p.10 |
| Adjudication conditionnelle | Période de vérification de **30 jours ouvrables** | RG-1.14.06, DV-p.10 |
| Validité de la soumission | 90 jours, prolongeable de 90 jours | RG-1.06.14 |
| Durée du contrat | **3 ans** + **2 options d'un an**, avis 30 jours avant l'échéance | CT-15.01, CT-15.02 |
| Transition | Licences maintenues au plus 6 mois après l'expiration si le successeur n'est pas prêt | CT-2.04 |
| Paiement de la licence | 15 % adjudication · 30 % fin phase 1 · 30 % fin phase 2 · 25 % acceptation finale | DV-p.15, CT-3.02 |
| Structure | **Un seul fournisseur**, **aucun consortium**, **aucun sous-contrat** | RG-1.06.22, RG-1.06.24, CT-10.04.01 |
| Établissement | Au Québec ou territoire visé par un accord intergouvernemental | RG-1.02 |
| Langue | Soumission, formation, soutien et documents en français | RG-1.06.01, RG-10.05, DV-p.13–14 |
| Mises à jour | Gratuites pendant le contrat, **offertes à tous les titulaires de licence** ; un rehaussement exige un amendement | CT-10.09 |
| Déploiement | Phase 1 hôpitaux (hiver 2027), phase 2 milieux de vie, ≤ 3 mois entre les deux | DV-p.10–11 |
| Accompagnement | Sur place ≥ 10 jours (hôpitaux) et ≥ 7 jours (milieux de vie), 8 h–16 h 30 | DV-p.12 |
| Formation | Pilotes : ≥ 2 jours, ≥ 2 pilotes ; ~20 utilisateurs ; technique optionnelle (2 personnes) | DV-p.13–14 |
| Soutien | 8 h–16 h 30 lun.–ven., 8 h–16 h fins de semaine et fériés ; appels illimités ; en français | DV-p.14 |
| Niveaux de service | P1 4 h / 1 j ouvrable · P2 1 j / 2 j · P3 2 j / 4 j · P4 5 j / 10 j | DV annexe 5 |
| Pérennité | Modules, bases de connaissance, thésaurus disponibles ≥ 10 ans | DV-p.13 |
| Environnements | Production **et** test (configuration identique, données fictives ou copie distincte) | DV-p.11–12 |

## 3. Obligations du Contrat absentes du dossier (nouvelles exigences)

Ces clauses n'étaient pas analysées ; elles deviennent des exigences non fonctionnelles (ENF-021 à ENF-030) et contraignent
directement le modèle multi-tenant.

| ID | Exigence | Référence | Conséquence d'architecture |
|---|---|---|---|
| ENF-021 | Les données PCI sont des **renseignements de santé** au sens de la LRSSS (RLRQ c. R-22.1), distincts des renseignements personnels (Loi sur l'accès, c. A-2.1). | CT-0.01.23, CT-0.01.24 | Classification par champ ; chiffrement des identifiants ; journal de consultation. |
| ENF-022 | Utiliser une forme **ne permettant pas d'identifier directement** la personne chaque fois que c'est possible ; ne recueillir **que le nécessaire**. | CT-10.15.03 a | Masquage par défaut ; extractions et rapports dé-identifiés par défaut ; collecte d'identifiants **activable par type**, avec justification. |
| ENF-023 | Mesures de sécurité sur **tout le cycle de vie** : collecte, création, transfert, consultation, transmission, conservation, archivage, destruction. | CT-10.15.02 b | Politique de rétention par catégorie configurable ; purge vérifiable. |
| ENF-024 | **Responsable de la sécurité de l'information** désigné dans les 10 jours suivant l'adjudication. | CT-10.15.02 c | Organisationnel (rôle nommé dans le plan de projet). |
| ENF-025 | Droit de **vérification** de l'organisme sur les mesures de sécurité. | CT-10.15.02 d | Preuves exportables (journaux, configuration, rapports de tests). |
| ENF-026 | Produits et services technologiques **autorisés par l'organisme** pour recueillir, conserver, utiliser ou communiquer les renseignements de santé lorsque le contrat est exécuté à distance. | CT-10.15.03 d iii | Hébergement et outils de support à faire approuver ; accès de support JIT audité. |
| ENF-027 | Remettre **tout** renseignement obtenu ou produit, sans frais, dans un **format structuré et couramment utilisé**, chaque fois que requis. | CT-10.15.03 d vi | Export complet **par tenant** (données + configuration), formats ouverts (CSV/JSON). |
| ENF-028 | **Événement de sécurité** : signalement **immédiat** (6 rubriques), enquête, rapport post-événement, préservation de la preuve. | CT-10.15.04 | Journal d'audit inaltérable ; détection d'accès anormal ; procédure d'incident. |
| ENF-029 | Destruction **irréversible** à la demande en cours de contrat et **au terme** du contrat, avec reddition de comptes. | CT-10.15.05 | Purge par tenant (base, sauvegardes, journaux, fichiers) et attestation de destruction. |
| ENF-030 | Engagement de confidentialité signé par **toute personne** affectée au contrat avant tout accès. | CT-10.15.03 d ii, annexe 10.15.03 | Registre des engagements ; aucun accès de support sans engagement enregistré. |

**Effet sur la décision multi-tenant.** Rien dans l'appel d'offres n'impose le multi-tenant ; c'est une décision produit de
l'éditeur ([ADR 0004](../../adr/0004-multi-locataire-base-partagee-rls.md)). Le Contrat la rend exigeante sur trois points
qui deviennent des critères d'acceptation : **export complet d'un tenant** (ENF-027), **destruction complète d'un tenant sans
effet sur les autres** (ENF-029), **preuve d'isolement** opposable lors d'une vérification (ENF-025). CT-10.09 (« mise à jour
offerte à tous les titulaires de licence ») est au contraire cohérent avec une version unique servant tous les tenants.

## 4. Constats sur le Devis non repris par le dossier

| # | Constat | Référence | Traitement |
|---|---|---|---|
| C-01 | **GIC** (bloc opératoire, « données à charger : Oui ») n'est pas dans la liste des interfaces à développer, alors que la surveillance des **infections de sites opératoires** exige les interventions comme dénominateur. | DV-p.5, DV annexe 4 | Ajouté au catalogue d'interfaces candidat (EF-012) ; question Q-04. |
| C-02 | **Renal insight** (hémodialyse) figure au glossaire seulement ; les **bactériémies sur cathéter en hémodialyse** demandent les séances/patients-jours de dialyse. | DV-p.5, DV annexe 6 | Interface candidate ; question Q-04. |
| C-03 | **Medurge** (urgences, tous les hôpitaux) : non chargé, mais les séjours à l'urgence comptent dans l'attribution nosocomiale. | DV annexe 4 | Question Q-04. |
| C-04 | Historique **Clinibase CI : 2 ans** ; les autres volumes ne sont pas précisés. | DV annexe 4 | Exigence de migration précisée (EF-013) ; Q-05. |
| C-05 | Les facteurs de rendement citent des environnements de **production, test et formation**, le Devis seulement production et test. | FR-3 vs DV-p.11 | Prévoir un environnement de formation (tenant de formation sur la même plateforme) ; Q-06. |
| C-06 | Les facteurs citent des **échanges HL7** ; le Devis ne fixe aucun standard. | FR-1 | Connecteurs HL7 v2 (ADT/ORU) par défaut, FHIR si ESV2 l'exige ; Q-07. |
| C-07 | Le **microbiologiste** est cité comme utilisateur mais absent du tableau de licences (19 conseillères + 1 gestionnaire). | DV-p.8, DV-p.10 | Rôle prévu ; licences à confirmer, Q-08. |
| C-08 | Licences : 20 utilisateurs, mais **16** « pour les hôpitaux » et **12** « pour les CHSLD » ; la somme dépasse 20 et suggère des licences concurrentes par type de milieu. | DV-p.8 | Modèle de licence configurable par tenant (plafonds nommés/concurrents) ; Q-09. |
| C-09 | Le texte annonce 7 CH, 14 CHSLD et 1 CRDP ; la liste comporte 8 entrées « Hôpitaux » (dont le CRDP) et 14 « Milieux de vie » (dont des MDAA et un centre de réadaptation). | DV-p.2, DV-p.5 | Aucune liste n'est codée : les installations sont des **données du tenant** (chargement initial), leur type est un référentiel configurable. |
| C-10 | « Accès web sécurisé et **certifié RTSS** », connexion conforme au **RITM**, lien **Service F** à obtenir et à payer par le fournisseur pour accéder aux serveurs. | DV-p.6, DV-p.10 | Exigences d'hébergement/réseau ENF-001 précisées ; coût à inclure. |
| C-11 | Postes : Windows 11, Edge/Chrome, **téléphones et tablettes iOS/Android**, « pas de client léger ». | DV annexe 1 | Interface web responsive (390 → 1680 px), aucune installation sur poste. |
| C-12 | Le Contrat dit « trois versements » puis en énumère **quatre**. | CT-3.02 | Coquille ; à signaler en question (Q-10), sans incidence technique. |
| C-13 | Les politiques de gouvernance des renseignements applicables sont « disponibles à l'adresse : **xxx à compléter** ». | CT-10.15.03 c | Q-11 : obtenir les politiques avant de figer la rétention et les profils d'accès. |

## 5. Constats sur le dossier d'analyse existant

| # | Constat | Correction appliquée |
|---|---|---|
| D-01 | Le bloc « Exigence transverse — architecture multi-tenant » était recopié intégralement dans 9 documents (et deux fois dans la synthèse). Toute modification devait être faite 9 fois. | Une seule source : [`03_architecture/07_architecture_multitenant_parametrage.md`](../03_architecture/07_architecture_multitenant_parametrage.md). Les autres documents y renvoient. |
| D-02 | Dossier `06_questions_client/` annoncé par le README mais absent. | Créé : [`06_questions_client/01_questions_ouvertes.md`](../06_questions_client/01_questions_ouvertes.md). |
| D-03 | Les 12 stories partagent un MCD (« OBJET_PRINCIPAL ») et une séquence génériques identiques, sans lien avec le contenu de la story. | MCD et séquence propres à chaque story ; critères d'acceptation spécifiques. |
| D-04 | Le MCD global ne modélisait ni les **identifiants patient** (NAM, numéro de dossier par installation, NAS…), ni la **configuration** des catalogues, ni la cohérence `tenant_id` des associations. | MCD validé et enrichi : [`03_architecture/03_mcd_global.md`](../03_architecture/03_mcd_global.md). |
| D-05 | Le dossier `…_Complet_SVG` ajoutait le **NAS** comme champ fixe de la fiche patient, avec des données propres à un autre organisme (« CIUSSS Capitale-Nationale », « Hôpital St-Sacrement », « Tenant ID: 104 ») et un « tenant = établissement » contraire au modèle retenu (tenant = organisation cliente, installations = sous-périmètres). | Intégré au dossier principal sous forme de **types d'identifiant configurables** (§6) ; maquettes UI-31 à UI-33 refaites ; le dossier SVG est marqué comme remplacé. |
| D-06 | Aucune architecture **logicielle** (modules, paquets, règles de dépendance, contrat d'API) alors que les normes de développement y renvoient. | Créée : [`docs/architecture/02-architecture-logicielle.md`](../../architecture/02-architecture-logicielle.md), [guide DDD/Clean/CQRS](../../architecture/06-guide-ddd-clean-cqrs.md), [ADR](../../adr/README.md), [glossaire](../../glossaire.md). |
| D-07 | Le `CLAUDE.md` du dépôt décrivait un autre produit (gestion de flottes). | Réécrit pour la plateforme PCI, mêmes règles d'ingénierie. |

## 6. Ajustement « informations du patient » (NAS et autres identifiants)

**Demande :** enrichir la fiche patient, notamment avec le NAS. **Position retenue [PROPOSITION] :**

1. **Aucun identifiant n'est un champ figé de l'entité Patient.** Un patient porte une liste d'`IdentifiantPatient`, chacun
   typé par un `TypeIdentifiant` **défini par le tenant** dans sa console d'administration (code, libellé multilingue, portée
   — tenant ou installation —, règle de validation, sensibilité, nombre de caractères visibles, unicité, motif obligatoire au
   démasquage, statut actif).
2. Types prévus au chargement initial (données d'amorçage modifiables, jamais codées) : **numéro de dossier** par installation
   (identifiant des ADT Clinibase/SICHELD), **NAM** (RAMQ), **NAS**, identifiant source par système. Le tenant les active,
   les désactive ou en ajoute.
3. **NAS — prudence obligatoire.** Le NAS n'est pas un identifiant de santé et n'est demandé nulle part dans l'appel d'offres.
   Le principe de nécessité (CT-10.15.03 a, ENF-022) impose qu'un type de sensibilité `ELEVEE` ne soit **activable qu'avec une
   justification enregistrée** (finalité, approbateur, date) et qu'il soit **inactif par défaut**. Q-12 demande au responsable
   de la protection des renseignements de Santé Québec Outaouais de confirmer le besoin.
4. Protection de toute valeur d'identifiant de sensibilité `ELEVEE` ou `MODEREE` : chiffrement applicatif (AES-GCM, clé
   externe au code et à la base), **empreinte** HMAC pour la recherche exacte sans déchiffrer, affichage **masqué**,
   démasquage soumis à une permission distincte, à un **motif** et à une **écriture au journal de consultation**.
5. Les algorithmes de validation (Luhn pour le NAS, motif pour le NAM, aucun) sont des **stratégies du code** sélectionnées
   par la configuration : le tenant choisit et paramètre, il n'écrit pas de code ([ADR 0006](../../adr/0006-identifiants-patient-configurables.md)).
6. Autres informations patient à valider (Q-13) : sexe, date de naissance, langue de correspondance, date de décès. Elles
   sont modélisées comme **champs configurables** du formulaire patient (activables par tenant), pas comme colonnes figées,
   à l'exception du nom et de la date de naissance nécessaires au rapprochement d'identité.

## 7. Synthèse des actions

| Action | Document |
|---|---|
| Extraits structurants du Contrat et du Formulaire | `00_sources/04_…`, `00_sources/05_…` |
| ENF-021 à ENF-030, exigences patient EF-023 à EF-027 | `02_exigences/01_…`, `02_exigences/02_…` |
| Architecture multi-tenant consolidée (source unique) | `03_architecture/07_…` |
| MCD validé (patient, identifiants, configuration, cohérence tenant) | `03_architecture/03_mcd_global.md`, `08_mcd_multitenant.md` |
| Architecture logicielle, guide, ADR, glossaire, SLO | `docs/architecture/`, `docs/adr/`, `docs/glossaire.md`, `docs/performance/` |
| Stories spécifiques ; story ST-13 « Identifiants patient configurables » | `05_stories/` |
| Maquettes UI-31 à UI-33 (recherche patient, fiche et identifiants, administration des types) | `07_maquettes_UI/svg/` |
| Questions au client Q-01 à Q-14 | `06_questions_client/01_questions_ouvertes.md` |
| Squelette Java / React / E2E conforme aux normes | `backend/`, `frontend/`, `e2e/` |
