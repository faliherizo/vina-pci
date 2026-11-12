# Questions ouvertes à Santé Québec Outaouais

> À transmettre par courriel à la gestionnaire du dossier en citant le numéro et le titre de l'appel d'offres (Régie 1.03.01).
> **Date limite utile : 30 novembre 2026** — une question reçue 5 jours ouvrables ou moins avant le 7 décembre 2026 peut être
> ignorée si elle n'entraîne pas d'addenda. Origine de chaque question : [validation de l'appel d'offres](../01_analyse/03_validation_appel_offres.md).

## 1. Pièces manquantes et cadre contractuel

| ID | Question | Origine | Impact si sans réponse | Priorité |
|---|---|---|---|---|
| Q-01 | Pouvez-vous transmettre la **grille des exigences de conformité** (annexe 7.00, énoncés A.1.1 à B.14.1) ? Le PDF du formulaire ne contient que sa page de garde. | FS annexe 7.00, FR | Rejet automatique possible (case sans réponse = non-conformité) | Bloquante |
| Q-02 | Pouvez-vous transmettre le fichier « **Critères d'évaluation** » (annexe 1.13.03 A) avec les poids des critères et ceux exigeant 70 points ? | RG-1.13.03 | Note qualité non optimisable | Bloquante |
| Q-03 | Pouvez-vous transmettre le **bordereau de prix** détaillé (annexe 2.00) ? | FS annexe 2.00 | Offre financière impossible | Bloquante |
| Q-04 | Les interfaces **GIC** (bloc opératoire), **Renal insight** (hémodialyse) et **Medurge** (urgences) sont-elles attendues pour les dénominateurs des infections de sites opératoires, des bactériémies en hémodialyse et l'attribution nosocomiale ? | DV-p.5, annexes 4 et 6 | Dénominateurs saisis manuellement | Haute |
| Q-05 | Quels volumes et quelles profondeurs d'historique faut-il charger pour chaque système marqué « données à charger : Oui » (seul Clinibase CI précise 2 ans) et pour le système maison ? | DV annexe 4 | Migration sous-dimensionnée | Haute |
| Q-06 | Un environnement de **formation** distinct est-il attendu (cité par les facteurs de rendement, absent du Devis) ? | FR-3 vs DV-p.11 | Coût et calendrier | Moyenne |
| Q-07 | Quels standards et transports ESV2 impose-t-il (HL7 v2.x, FHIR R4, MLLP, HTTPS) et qui opère les routes ? | FR-1, DV-p.6 | Connecteurs à refaire | Haute |
| Q-08 | Le **microbiologiste** a-t-il besoin d'une licence et de quels droits (consultation, annotation, validation microbiologique) ? | DV-p.10 vs tableau des licences | Rôle mal dimensionné | Moyenne |
| Q-09 | Comment lire le tableau des licences (20 utilisateurs ; 16 « hôpitaux » ; 12 « CHSLD ») : licences nommées, concurrentes, par type de milieu ? | DV-p.8 | Prix des licences | Haute |
| Q-10 | CT-3.02 annonce « trois versements » mais en énumère quatre (15/30/30/25) : confirmez-vous les quatre jalons ? | CT-3.02 | Facturation | Basse |
| Q-11 | Pouvez-vous transmettre les **politiques de gouvernance des renseignements** citées à CT-10.15.03 c (adresse « xxx à compléter ») et le calendrier de conservation applicable ? | CT-10.15.03 c | Rétention et profils d'accès non figés | Haute |
| Q-12 | La collecte du **NAS** est-elle requise par un programme PCI ou par un échange (SI-SPIN, ESV2) ? Sinon, confirmez-vous que le NAM et le numéro de dossier suffisent (principe de nécessité, CT-10.15.03 a) ? | Ajustement patient | Collecte non justifiée d'un renseignement sensible | Haute |
| Q-13 | Quelles données démographiques du patient sont nécessaires aux surveillances (sexe, date de naissance, langue, date de décès, code postal pour les analyses régionales) ? | Ajustement patient | Formulaire patient incomplet ou excessif | Moyenne |
| Q-14 | L'interdiction de sous-contrat (RG-1.06.24, CT-10.04.01) vise-t-elle l'**hébergement infonuagique** d'un tiers (fournisseur de centre de données certifié) et les licences de composants tiers ? Quels hébergeurs et régions sont autorisés (CT-10.15.03 d iii) ? | RG-1.06.24, CT-10.04.01 | Modèle d'hébergement non conforme | Bloquante |

> Les questions Q-01 à Q-14 ci-dessus couvrent les pièces manquantes, le contrat et les données patient. Les sections suivantes
> (ajoutées le 10 novembre 2026) précisent les **besoins techniques** et les autres exigences non quantifiées. Les questions
> marquées ★ conditionnent l'architecture et sont à poser en priorité ; les autres peuvent attendre l'atelier de cadrage.

## 2. Hébergement, réseau et environnements

| ID | Question | Origine | Impact si sans réponse | Priorité |
|---|---|---|---|---|
| Q-15 ★ | Que recouvre exactement « accès web sécurisé et **certifié RTSS** » : hébergement raccordé au RTSS, certification d'un organisme, liste d'hébergeurs approuvés ? | DV-p.6 | Hébergement non conforme | Bloquante |
| Q-16 ★ | La résidence des données est-elle exigée **au Québec** ou **au Canada** (production, sauvegardes, journaux, soutien) ? | ENF-026, CT-10.15.03 d iii | Choix de région et de sous-traitant | Bloquante |
| Q-17 | Quelle **évaluation des facteurs relatifs à la vie privée (EFVP)** et quelle analyse de sécurité l'organisme mènera-t-il, et quelles pièces attend-il du fournisseur (architecture, matrice de contrôles, rapport de tests d'intrusion, SOC 2 / ISO 27001) ? | ENF-025, Loi 25 | Calendrier d'approbation | Haute |
| Q-18 | Le lien **Service F** sert-il seulement au soutien à distance, ou aussi aux interfaces ? Quels délais d'obtention et quels coûts prévoir ? | DV-p.10 | Calendrier de la phase 1 | Moyenne |
| Q-19 | Combien d'environnements faut-il : production, test, **formation** (Q-06), préproduction pour les interfaces ? L'environnement de test doit-il contenir une copie des données de production (anonymisée ?) | DV-p.11, FR-3 | Coût et protection des données de test | Haute |
| Q-20 | Les postes passent-ils par un mandataire (proxy) ou une inspection TLS qui imposerait des contraintes (certificats, domaines à autoriser, WebSocket) ? | DV annexe 1 | Accès bloqué au déploiement | Moyenne |

## 3. Identité, accès et sécurité

| ID | Question | Origine | Impact si sans réponse | Priorité |
|---|---|---|---|---|
| Q-21 ★ | L'authentification doit-elle passer par **Microsoft Entra ID** (fédération OIDC/SAML), par l'Active Directory local (LDAP) ou par un fournisseur provincial ? Le **MFA** est-il exigé, et pour quels rôles ? | DV annexe 1, ENF-004 | Intégration d'identité à refaire | Bloquante |
| Q-22 | Les rôles et les droits sont-ils gérés dans la solution par le pilote, ou provisionnés depuis les groupes AD (SCIM, synchronisation) ? Délai de révocation attendu au départ d'un employé ? | ST-09, DV-p.9 | Cycle de vie des comptes | Haute |
| Q-23 | Les droits doivent-ils être limités par **installation** ou par **unité** (une conseillère ne voit-elle que ses installations) ? Existe-t-il un accès d'urgence (« bris de verre ») ? | EF-017 | Modèle d'autorisation | Haute |
| Q-24 | Durée de conservation exigée pour le **journal d'audit** et le journal de consultation ; qui doit pouvoir le consulter (pilote, responsable de la protection des renseignements) ? | ENF-028, Q-11 | Rétention et volumétrie | Moyenne |
| Q-25 | Exigez-vous une gestion des clés par l'organisme (**BYOK**, coffre de Santé Québec) pour le chiffrement des renseignements de santé ? | ENF-029 | Architecture de chiffrement | Moyenne |
| Q-26 | Fréquence et périmètre des **tests d'intrusion** attendus, et qui les finance ? | Contrat 10.15 | Coût du soutien | Basse |

## 4. Disponibilité, performance et continuité

| ID | Question | Origine | Impact si sans réponse | Priorité |
|---|---|---|---|---|
| Q-27 ★ | Quelle **disponibilité** est attendue (plage horaire : 24/7 ou heures de soutien) et quelle tolérance aux interruptions planifiées ? Nous proposons 99,9 % de 7 h à 19 h (SLA 99,5 %). | ENF-007 | Architecture de haute disponibilité et prix | Haute |
| Q-28 ★ | **RPO / RTO** attendus en cas de sinistre ? Nous proposons RPO 15 min, RTO 4 h. | ENF-018 | Coût de la reprise | Haute |
| Q-29 | Nombre d'**utilisateurs simultanés** à l'heure de pointe, et volumes annuels : admissions, mouvements ADT, résultats microbiologiques, cas surveillés ? | ENF-017 | Dimensionnement et jeu de données de performance | Haute |
| Q-30 | Les temps de réponse proposés (lecture ≤ 150 ms, recherche ≤ 300 ms, écriture ≤ 500 ms au 95e centile) vous conviennent-ils ? Faut-il des engagements contractuels ? | ENF-031 | Engagements de service | Moyenne |
| Q-31 | Quelle **fraîcheur** des données est attendue pour la surveillance « en temps réel » : délai maximal entre un résultat de laboratoire et son affichage ? | DV-p.5 | Choix synchrone ou par lots | Haute |
| Q-48 | Pour la destruction au terme du contrat (CT-10.15.05), une **rotation bornée et attestée des sauvegardes** (ex. 35 jours) suffit-elle, ou l'**effacement cryptographique** des sauvegardes est-il exigé tel quel (chiffrement applicatif de tous les champs nominatifs, graine de clé par tenant) ? | CT-10.15.05, ENF-029 | Portée de MT-09 b ; migration de chiffrement si exigé | Haute |

## 5. Interfaces et données

| ID | Question | Origine | Impact si sans réponse | Priorité |
|---|---|---|---|---|
| Q-32 ★ | Pour chaque système (Clinibase CI, Clinibase, SICHELD, SIL-P, eClinibase/ERDV, Radimage, GIC) : version HL7 et types de messages disponibles (ADT^A01–A08, A13, A40 ; ORU^R01), transport (MLLP, fichiers, API), fréquence, environnement de test ? | DV-p.7, annexe 4, Q-07 | Connecteurs non chiffrables | Bloquante |
| Q-33 | Quel est l'**identifiant maître du patient** dans la région (NAM, index patient régional, numéro de dossier par installation) et comment les fusions de dossiers sont-elles signalées ? | EF-020, ST-01 | Rapprochement d'identité | Haute |
| Q-34 | Quelles **nomenclatures** utilisent les résultats microbiologiques du SIL-P (codes locaux, LOINC, SNOMED CT) ? Existe-t-il une table de correspondance maintenue ? | ST-01, MT-04 | Correspondances à construire | Haute |
| Q-35 | Quelles déclarations **SI-SPIN** sont visées (programmes, champs, format, fréquence) et existe-t-il une API ou seulement une saisie Web ? | EF-010, ST-07 | Interopérabilité non réalisable | Haute |
| Q-36 | Quelle est la structure du **système maison** à migrer (base, schéma, volumes, qualité des données) ? Une extraction d'essai est-elle possible avant l'adjudication ? | DV-p.7, ST-10 | Migration non chiffrable | Haute |
| Q-37 | Les **dénominateurs** (patients-jours, jours-cathéter, interventions, séances de dialyse) proviennent-ils de systèmes existants ou doivent-ils être saisis ? | EF-003, ST-03 | Charge de saisie et interfaces | Haute |

## 6. Fonctionnel PCI et rapports

| ID | Question | Origine | Impact si sans réponse | Priorité |
|---|---|---|---|---|
| Q-38 | Quelles **définitions de surveillance** font foi (INSPQ/SPIN, cadre ministériel) et qui les maintient dans la solution : le fournisseur ou les pilotes ? | EF-016, ST-03 | Responsabilité des règles cliniques | Haute |
| Q-39 | Quels **rapports obligatoires** et tableaux de bord sont attendus au démarrage (liste, destinataires, fréquence) ? Des modèles existants peuvent-ils être transmis ? | EF-008 | Périmètre de la phase 1 | Haute |
| Q-40 | Les exports **Microsoft** doivent-ils produire des documents mis en forme (Word, PowerPoint) ou des données tabulaires (Excel/CSV) suffisent-ils ? | EF-009 | Bibliothèques et coût | Moyenne |
| Q-41 | Quels **canaux d'alerte** sont autorisés (notifications dans l'application, courriel Outlook, Teams, SMS) et quel contenu peut quitter la solution ? | ST-05, ENF-022 | Conception des notifications | Moyenne |
| Q-42 | Faut-il une **interface anglaise** (personnel ou partenaires anglophones, Pontiac) ou le français seul suffit-il ? | Charte de la langue française | Coût de traduction | Basse |
| Q-43 | Les gestionnaires d'unités de soins doivent-ils accéder à la solution (lecture de leurs indicateurs), et sont-ils inclus dans les licences ? | DV-p.3, Q-09 | Licences et profils | Moyenne |
| Q-44 | Quelle norme d'accessibilité s'applique : **SGQRI 008 3.0** / WCAG 2.2 AA (proposé) ? Des utilisateurs utilisent-ils des aides techniques ? | ENF-020 | Tests d'acceptation | Basse |

## 7. Projet et acceptation

| ID | Question | Origine | Impact si sans réponse | Priorité |
|---|---|---|---|---|
| Q-45 | Que recouvre « hiver 2027 » pour la fin de la phase 1 (date cible) et la période de vérification de 30 jours ouvrables est-elle incluse ? | DV-p.11 | Calendrier | Haute |
| Q-46 | Quels **scénarios d'acceptation** et quels jeux de données seront utilisés pendant la démonstration et la période de vérification ? | RG-1.13.04, DV-p.10 | Préparation de la démonstration | Haute |
| Q-47 | Quels intervenants de la DTBI seront disponibles pour les interfaces, et selon quelle charge ? | DV-p.9 | Calendrier des interfaces | Moyenne |
