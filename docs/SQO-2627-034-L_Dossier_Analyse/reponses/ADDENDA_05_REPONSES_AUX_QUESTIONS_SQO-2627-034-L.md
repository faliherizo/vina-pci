# Santé Québec Outaouais

> Transcription du PDF « ADDENDA 5 - RÉPONSES AUX QUESTIONS - SQO-2627-034-L.pdf » (10 pages), même dossier.
> Texte reproduit sans reformulation ; seules les ligatures perdues à l'extraction sont rétablies (« flux » pour « lux »,
> « fichier » pour « ichier », apostrophes rendues « 1 »). Questions en italique dans l'original, réponses en couleur.
> Pièce jointe : [ADDENDA_05_Politique-cadre_acquisition_gestion_contractuelle.md](ADDENDA_05_Politique-cadre_acquisition_gestion_contractuelle.md).
> Analyse : [09_analyse_addenda_05.md](09_analyse_addenda_05.md).

## ADDENDA 05

**À L’ATTENTION DE TOUS LES SOUMISSIONNAIRES**

**OBJET :** Appel d’offres SQO-2627-034-L – Acquisition d’une solution informatique en prévention et contrôle des infections

**Gatineau, le 11 décembre 2026**

Le présent addenda, ainsi que les documents mentionnés ci-dessous, font partie intégrante des documents de l’appel SQO-2627-034-L et doivent être lus conjointement avec les documents initiaux. Ils ont préséance en cas de contradiction.

Les **SOUMISSIONNAIRES** sont priés de tenir compte des réponses aux questions suivantes :

Nous confirmons que le document intitulé « SQ-EXI02_ExigencesTechnologiquesAC_V1.10 », publié dans le cadre de l’addenda 3, notamment sa section 3.1 relative à la propriété du code source, ne s’applique pas au présent appel d’offres.
Ce document est remplacé par la « Politique-cadre en matière d’acquisition et de gestion contractuelle des contrats d’approvisionnement, de services, de travaux de construction et en matière de technologie de l’information » de Santé Québec, déposée dans le cadre du présent addenda 5.

---

### Question 102
*Selon la réponse 99, le système maison contient l'identification de l'usager, les épisodes de soins, les statuts de porteur et précautions additionnelles, ainsi que des prélèvements et résultats. Confirmez-vous qu'il ne contient ni cas d'infection nosocomiale ni éclosions ?*

**Réponse 102 :** Le statut porteur peut provenir d'une infection ou d'une colonisation donc le statut porteur inclus les deux. Cependant, les données sur les éclosions ne sont pas inclues dans le logiciel maison.

### Question 103
*Un porteur connu depuis 2011 peut n'avoir aucun séjour dans les 2 ans d'historique ADT à charger (annexe 4). La reprise doit-elle créer son dossier à partir de l'identification du fichier (NAM, nom, prénom, date de naissance), qu'il soit reconnu à son prochain épisode de soins ? L'adresse et le téléphone ne servant pas à la prévention des infections, nous proposons de ne pas les reprendre?*

**Réponse 103 :** La réponse 99 (addenda 04) prévoit une reprise conditionnelle à la faisabilité. L’identification provient de l’ADT (réponse 99); la gestion des identifiants et des dossiers est précisée à la réponse 76 (addenda 03).

### Question 104
*Portée Faut-il reprendre tous les statuts de porteur depuis 2011, ou ceux des seuls porteurs de BMR ? Les statuts levés sont-ils repris (antécédent utile à l'admission) ? Quels micro-organismes composent « BMR » pour Santé Québec Outaouais (SARM, ERV, BGNPC, BGNMR ; C. difficile et Candida auris exclus ?)*

**Réponse 104 :** Voir addenda 04, réponse 99 : l’historique remonte approximativement à 2011; la migration pourra être limitée aux données pertinentes des porteurs de BMR selon l’analyse de faisabilité. Selon la faisabilité, il serait idéal d'avoir tous les porteurs BMR ainsi que ceux avec un statut levé. Voir aussi addenda 03, réponse 73.

### Question 105
*Les notes complémentaires du système maison sont-elles à reprendre ? Il s'agit de texte libre, qui peut contenir des renseignements personnels?*

**Réponse 105 :** Les notes complémentaires font partie des données décrites à la réponse 99 (addenda 04). Leur reprise et les modalités d’accès demeurent soumises à l’analyse de faisabilité et aux exigences de confidentialité.

### Question 106
*Les prélèvements et résultats du système maison sont-ils à reprendre comme résultats de laboratoire, ou seulement comme preuve du statut (date du prélèvement, micro-organisme) ? Les résultats postérieurs à la mise en service viendront du SIL-P?*

**Réponse 106 :** Seulement comme preuve de statut.

### Question 107
*Les épisodes de soins du système maison doublent l'historique ADT : faut-il les reprendre au-delà des 2 ans d'historique ADT ?*

**Réponse 107 :** Les deux ans d’historique concernent les systèmes d’admission (addenda 01, réponse 8; addenda 03, réponse 53). La reprise éventuelle des épisodes du système maison demeure conditionnelle à la faisabilité (addenda 04, réponse 99).

### Question 108
*eRDV transmet des messages HL7 SIU (réponse 101). Quel usage en attendez-vous ? Nous proposons d'alerter l'équipe PCI lorsqu'un porteur ou un usager sous précautions additionnelles a un rendez-vous à venir. Quels événements sont transmis (S12 création, S13 déplacement, S14 modification, S15 annulation, S26 absence), dans quelle version HL7, et quel champ désigne la clinique (AIL-3) ?*

**Réponse 108 :** HL7 v.2
L’addenda 04, réponse 101, précise que les messages eRDV sont de type HL7 SIU. Les alertes dans l’application sont retenues (addenda 03, réponses 35 et 82)

### Question 109
*CSV des admissions (réponses 27 de l'addenda 02 et 44 de l'addenda 03) : encodage (UTF-8 ou Windows-1252), séparateur, ligne d'en-tête, une ligne par mouvement (admission, transfert, sortie) ou par séjour, codes d'établissement et d'unité, format des dates, volume par système (CHSLD, MDAA) ?*

**Réponse 109 :** Fichier CSV standard.

### Question 110
*La réponse 61 (addenda 03) cite des flux « **ADT et IndexPatient** » : l'index patient est-il un flux distinct (ex. ADT^A28 / A31) et doit-il alimenter la solution ?*

**Réponse 110 :** Index Patient représente les données nominatives du patient.

### Question 111
*GIC (bloc opératoire) : quels messages l'engin d'interface peut-il produire pour une intervention réalisée (ADT^A08 ou BAR^P12 avec segment PR1, SIU^S12, fichier) ? Quels champs sont disponibles : code d'intervention, date et heure, durée, chirurgien, classe de plaie, score ASA ?*

**Réponse 111 :** L’interface GIC est souhaitable, non obligatoire, et prévue en phase 2 (addenda 01) réponse 7 ; addenda 03, réponse 52). Une saisie manuelle en phase 1 est acceptée (addenda 03, réponse 71).

### Question 112
*Renal insight (hémodialyse) : les séances sont-elles transmissibles une par une (HL7 PR1, fichier quotidien), et qu'est-ce qui identifie le patient (NAM, numéro de dossier de quelle installation) ?*

**Réponse 112 :** Renal Insight est une interface souhaitable de phase 2 (addenda 01, réponse 7 ; addenda 03, réponse 52). Les dénominateurs de dialyse proviennent des systèmes existants (addenda 03, réponse 79)

### Question 113
*Medurge (urgences), non cité à la réponse 100 : les visites à l'urgence parviennent-elles dans le flux ADT d'eClinibase (ADT^A04), ou par un flux propre ?*

**Réponse 113 :** Oui, d'eClinibase

### Question 114
*Pour chaque interface (eClinibase, eRDV, SIL-P, GIC, Renal insight, SI-SPIN), un environnement d'essai de l'engin d'interface sera-t-il disponible dès la phase 1, avec des messages d'exemple anonymisés ?*

**Réponse 114 :** Tout doit être testé dans un environnement de TEST avant la mise en production.

### Question 115
*Pouvez-vous nous mettre en relation avec le répondant technique SI-SPIN de l'INSPQ avant l'adjudication, ou faut-il prévoir cette prise de contact au démarrage de la phase 1 ?*

**Réponse 115 :** La réalisation de l’interface SI-SPIN doit se faire en collaboration avec l’INSPQ (addenda 03, réponses 43 et 46). Si impossible, la saisie dans SI-SPIN se fera manuellement.

### Question 116
*Pour démontrer B.7.3 (« transfert automatisé… éprouvé »), une démonstration contre un simulateur reproduisant le format convenu, puis une validation dans l'environnement d'essai de l'INSPQ (B.7.20) avant la production, est-elle acceptée ?*

**Réponse 116 :** Une démonstration avec SI-SPIN simulé est acceptée (addenda 03, réponses 62 et 92). Les modalités des essais réels seront établies en collaboration avec l’INSPQ (réponse 43)

### Question 117
*Si l'INSPQ impose un autre format (CDA, fichier, formulaire web) ou transport (SFTP, MLLP, service web à certificat client), ce changement relève-t-il d'un addenda au contrat (B.7.27) ?*

**Réponse 117 :** Les modalités d'intégration avec SI-SPIN seront déterminées en collaboration avec Santé Québec Outaouais, l'INSPQ et le fournisseur retenu, selon la faisabilité technique et financière. Le maintien d'un processus manuel demeure une option si l'intégration ne peut être réalisée dans des conditions jugées acceptables.

### Question 118
*Acceptez-vous que B.2.5 soit satisfaite par un flux d'extraction lisible par Excel (Power Query) et Power BI, authentifié par une clé personnelle révocable et journalisée, plutôt que par un lien ODBC direct sur les tables ? Un lien direct contournerait le chiffrement du nom et du NAM (B.10.10, réponse 63), la journalisation des accès (B.9.1) et le contrôle d'accès (B.10.11). Sinon, B.2.5 sera-t-elle notée non conforme ?*

**Réponse 118 :** Les exigences du devis B.2.5 demeurent applicables

### Question 119
*Si un accès de type ODBC reste attendu, à quelles données doit-il donner accès : agrégats seulement, données dé-identifiées par cas, ou données nominatives ? Avec quels outils (Excel, Power BI, SAS), pour quels rôles, à quelle fréquence de mise à jour ?*

**Réponse 119 :** Les extractions de données seront utilisées à des fins d'analyse, de surveillance et de production de rapports. Elles ne nécessiteront pas l'accès aux données nominatives des usagers.

### Question 120
*Les postes autorisent-ils Power Query « À partir du Web » vers un service HTTPS externe (mandataire, inspection TLS), et Power BI passe-t-il par une passerelle de données de l'organisme ?*

**Réponse 120 :** Oui, mais est géré par une autre direction à l'interne.

### Question 121
*La réponse 54 (addenda 03) préconise SQL Server 2022+ ou Oracle 19c+. Une solution sur PostgreSQL 17, installée et administrée par le fournisseur (B.6.1), est-elle conforme à B.6.3, ou non conforme ou pénalisée ?*

**Réponse 121 :** Seuls les SGBD SQL Serveur et Oracle sont acceptés

### Question 122
*Le gabarit SQ-EXI02 (§ 3.1) fait de Santé Québec le propriétaire du code dès le départ. Cette clause s'applique-t-elle à une solution éditeur existante (licence d'utilisation ; seul le code des adaptations propres à Santé Québec Outaouais serait cédé) ? Une mise en dépôt (entiercement) du code est-elle acceptée en alternative ?*

**Réponse 122 :** Nous confirmons que le document « SQ-EXI02_ExigencesTechnologiquesAC_V1.10 », ne s’applique pas au présent appel d’offres.
Les soumissionnaires doivent plutôt se référer à la « Politique-cadre en matière d’acquisition et de gestion contractuelle des contrats d’approvisionnement, de services, de travaux de construction et en matière de technologie de l’information » de Santé Québec, déposée dans le cadre de l’addenda 5.

### Question 123
*Pour la destruction au terme du contrat (CT-10.15.05), une rotation bornée et attestée des sauvegardes suit-elle, ou l'effacement cryptographique (destruction de la clé de chiffrement de l'organisme) est-il exigé ? Comment la sauvegarde archivée 5 ans du gabarit SQ-EXI02 (§ 6.1) se concilie-t-elle avec cette destruction ?*

**Réponse 123 :** Nous confirmons que le document « SQ-EXI02_ExigencesTechnologiquesAC_V1.10 », ne s’applique pas au présent appel d’offres.
Les soumissionnaires doivent plutôt se référer à la « Politique-cadre en matière d’acquisition et de gestion contractuelle des contrats d’approvisionnement, de services, de travaux de construction et en matière de technologie de l’information » de Santé Québec, déposée dans le cadre de l’addenda 5.

### Question 124
*Les rôles sont-ils gérés dans la solution par le pilote, ou provisionnés depuis les groupes de l'annuaire (SCIM, synchronisation) ? Qu'est-ce que la solution GIA du gabarit SQ-EXI02 (§ 5.2), et comment se concilie-t-elle avec la liaison LDAP directe retenue à la réponse 57 ? Quel délai de révocation est attendu au départ d'un employé ?*

**Réponse 124 :** Les profils d'accès sont gérés par le pilote applicatif.
L'authentification à l'application se fait par LDAP

### Question 125
*Le seuil de 500 ms (SQ-EXI02 § 4.5) vise-t-il toutes les API, y compris les exports et les calculs d'indicateurs sur deux ans, ou seulement les interactions de l'utilisateur ?*

**Réponse 125 :** Nous confirmons que le document « SQ-EXI02_ExigencesTechnologiquesAC_V1.10 », ne s’applique pas au présent appel d’offres.
Les soumissionnaires doivent plutôt se référer à la « Politique-cadre en matière d’acquisition et de gestion contractuelle des contrats d’approvisionnement, de services, de travaux de construction et en matière de technologie de l’information » de Santé Québec, déposée dans le cadre de l’addenda 5.

### Question 126
*Pouvez-vous transmettre le cadre normatif GIU (annexe à la Circulaire 2024-026), accessible seulement sur l'intranet du RTSS ?*

**Réponse 126 :** Le cadre normatif GIU non pertinent pour le projet.

### Question 127
*Le lien Service F sert-il seulement au soutien à distance, ou aussi aux interfaces ? Quels délais d'obtention et quels coûts prévoir ?*

**Réponse 127 :** Le service F pour les fournisseurs dans le cadre du Réseau intégré des télécommunications multimédia (RITM) permet aux fournisseurs d'accéder aux ressources de Santé Québec Outaouais. Référez-vous au site Web : Information sur les services d’accès au RITM pour les fournisseurs *(lien dans l'original)*

### Question 128
*Les postes passent-ils par un mandataire (proxy) ou une inspection TLS qui imposerait des contraintes (certificats, domaines à autoriser, WebSocket) ?*

**Réponse 128 :** Proxy, TLS et certificat pour site Web

### Question 129
*Recherche d’un patient par identifiant (EF-025) : quels types d'identifiant doivent être recherchables (NAM, numéro de dossier par installation, ancien numéro) ? Une recherche par identifiant doit-elle être consignée au journal des consultations ?*

**Réponse 129 :** Il faut être capable d’effectuer la recherche par tous les identifiants. La consultation de la fiche doit être journalisée, mais pas nécessairement les critères de recherche.

### Question 130
*Valeurs de liste suspendues : la suspension doit-elle être datée ou programmée, porter un motif, s'appliquer par installation ? Une valeur suspendue reste-t-elle reconnue dans les flux entrants ? Faut-il pouvoir supprimer une valeur jamais employée ?*

**Réponse 130 :** Les listes doivent demeurer configurables selon les besoins de PCI.

### Question 131
*Taux par micro-organisme (A.4.7) : le micro-organisme d'un cas est-il celui du résultat qui l'a déclenché ? Un cas polymicrobien compte-t-il sous chaque organisme ? Le dénominateur est-il celui du taux global ?*

**Réponse 131 :** Les taux doivent être calculables par microorganisme selon les exigences du devis.

### Question 132
*Croisements (A.7.5, B.2.6) : quels croisements de deux dimensions sont attendus (ex. spécialité x micro-organisme, unité x période) et, pour un taux croisé, quel dénominateur fait foi ?*

**Réponse 132 :** Voir addenda 03, réponse 33 : la solution doit permettre de sélectionner et croiser les données et critères pertinents, et de configurer les rapports.

### Question 133
*Comparaison de courbes épidémiques (réponse 67) : combien d'installations comparer sur un même graphique ? Au-delà de 6, les courbes ne se distinguent plus?*

**Réponse 133 :** Il faut pouvoir comparer les hôpitaux entre eux.

### Question 134
*Avec une instance régionale unique (réponse 102), comment répartir le prix entre les bons de commande émis par installation ?*

**Réponse 134 :** La solution doit être proposée sur la base d'une instance régionale unique en mode multisite. Aucune ventilation des coûts par installation n'est exigée. Le soumissionnaire doit compléter le bordereau de prix conformément aux documents d'appel d'offres.

### Question 135
*Pouvez-vous transmettre la description des colonnes de l'export (nom, type, valeurs codées, format des dates) ou un fichier d'essai fictif ? À défaut, la solution permet à l'équipe PCI de décrire les colonnes elle-même, sans programmation?*

**Réponse 135 :** Les colonnes correspondront à celles de la solution PCI

### Question 136
*La reprise est-elle une condition d’acceptation de la phase 1 (réponse 30, addenda 02) ? Nous proposons : seuls les statuts de porteur actifs conditionnent l'acceptation.*

**Réponse 136 :** Les conditions d’acceptation de la phase 1 demeurent celles précisées à la réponse 30 de l’addenda 02, notamment en ce qui concerne le chargement et la validation des données prévues au devis, lorsque applicables à cette phase.

### Question 137
*En flux unique, quel champ HL7 porte l'établissement (MSH-4, PV1-3.4) et quels codes désignent chaque installation ? À défaut : PV1-3.4, codes fournis au démarrage.*

**Réponse 137 :** Le fournisseur doit être familier avec le protocole de communication HL7.

### Question 138
*Pour les flux passant par ESV2 (ADT, ORU, SIU) : version HL7 (2.3, 2.5, 2.5.1), types de messages disponibles (A01 à A08, A13, A40; ORU^R01), transport (MLLP, fichier, HTTPS), accusé attendu, environnement d'essai.*

**Réponse 138 :** Tous les types de segments pertinents pour la PCI.

### Question 139
*Les politiques de gouvernance des renseignements citées à CT-10.15.03 c : l'adresse donnée à la réponse 18 de l'addenda 02 (« https//cisss-outaouais.gouv.qc.ca ») est incomplète.*

**Réponse 139 :** Référez-vous au lien suivant : Politique de gouvernance des renseignements de santé et de services sociaux du ministère de la Santé et des Services sociaux (MSSS) - Publications du ministère de la Santé et des Services sociaux *(lien dans l'original)*

### Question 140
*L'interdiction de sous-contrat (RG-1.06.24, CT-10.04.01) vise-t-elle l'hébergeur infonuagique et les composants tiers sous licence ?*

**Réponse 140 :** Le fournisseur doit se conformer aux exigences de Santé Québec et du ministère de la Cybersécurité et du Numérique (MCN), ainsi qu’aux dispositions prévues aux documents d’appel d’offres.

### Question 141
*Que recouvre « accès web sécurisé et certifié RTSS » : raccordement au RTSS, certification d'un organisme, liste d'hébergeurs approuvés ?*

**Réponse 141 :** La solution doit certifiée selon le Bureau de la certification et l'homologation (BCH) du MSSS/MSPA. Référez-vous au site à cet effet.

### Question 142
*Quelle EFVP et quelle analyse de sécurité l'organisme mènera-t-il, et quelles pièces attend-il du fournisseur (architecture, matrice de contrôles, rapport de tests d'intrusion, SOC 2 / ISO 27001) ?*

**Réponse 142 :** Architecture complète, flux de données, matrice de contrôles, rapport de tests d'intrusion, certifications ISO, etc.

### Question 143
*Le MFA est-il exigé, et pour quels rôles ? Que recouvrent les « services externes » soumis au CAPTCHA (B.10.19) ?*

**Réponse 143 :** MFA pour la solution Web

### Question 144
*Qui doit pouvoir consulter le journal d'audit et le journal des consultations (pilote, responsable de la protection des renseignements personnels) ?*

**Réponse 144 :** Pilote application et détenteur de l'information

### Question 145
*Une clé de chiffrement gérée par l'organisme (BYOK, coffre de Santé Québec) est-elle exigée ?*

**Réponse 145 :** La réponse 63 (addenda 03) précise que le nom et le NAM doivent être illisibles par les administrateurs. Les exigences de sécurité demeurent applicables

### Question 146
*En installation sur vos serveurs, quelle disponibilité et quelle plage horaire (24/7 ou heures de soutien) sont attendues ?*

**Réponse 146 :** Les modalités de soutien du bordereau prévalent (addenda 03, réponse 59-1).

### Question 147
*Quels RPO et RTO sont attendus en cas de sinistre ?*

**Réponse 147 :** Les exigences de sauvegarde et de continuité prévues aux documents d’appel d’offres demeurent applicables.

### Question 148
*Utilisateurs simultanés en pointe, résultats microbiologiques par jour (ordre de grandeur), nombre d'unités ; à défaut, confirmez-vous les hypothèses de dimensionnement de notre offre ?*

**Réponse 148 :** Voir addenda 03, réponses 44, 48 et 97 : les volumes disponibles ont été communiqués; les autres estimations ne peuvent être chiffrées à ce stade.

### Question 149
*Un contact INSPQ et un calendrier de travail peuvent-ils être fournis pendant la période de vérification ? Le champ PID-8 (sexe) des ADT Clinibase CI, Clinibase et SICHELD est-il toujours renseigné ?*

**Réponse 149 :** La collaboration avec l’INSPQ est prévue (addenda 03, réponses 43 et 46).

### Question 150
*Quelle charge (jours-personnes, disponibilité hebdomadaire) prévoir dans le calendrier des interfaces ?*

**Réponse 150 :** Une équipe d’intégration DTBI sera mise à disposition du projet (addenda 03, réponse 41)

### Question 151
*Qui approuve une disposition (destruction ou versement) au terme d'une durée de conservation ?*

**Réponse 151 :** Les règles de conservation et de disposition doivent respecter le Recueil BAnQ 2024 et les règles applicables à Santé Québec (addenda 03, réponse 45) Approbation par l'organisme.

### Question 152
*Destinataires de l'alerte de complication de la DACD (conseillère au dossier, toute l'équipe PCI, microbiologiste) et délai attendu.*

**Réponse 152 :** La réponse 65 (addenda 03) prévoit les définitions INSPQ, une saisie par la conseillère et une alerte dans l’application souhaitée.
Il faut que l'alerte doive être disponible pour toute l'équipe PCI dès qu'elle est mise en place.

### Question 153
*Faut-il distinguer le décès attribuable à l'infection du décès toutes causes, et qui en juge (conseillère, microbiologiste) ?*

**Réponse 153 :** La réponse 66 (addenda 03) précise que l’information de décès provient de l’ADT. Cause et lien établit par l'équipe de PCI.

### Question 154
*L'ADT transmet-il un recensement des jours-présence, ou la solution doit-elle les calculer à partir des mouvements ? Dans ce cas, quelle convention (jour d'admission compté, jour de sortie exclu, séjour d'un jour compté 0 ou 1) ?*

**Réponse 154 :** La réponse 72 (addenda 03) précise que les jours-présence sont fournis par l’ADT.

### Question 155
*Quels agents et quels motifs de fin de portage font foi (voir aussi Q-119) ? Pour le renvoi à l'ADT : quel message, quel transport et quelle destination ?*

**Réponse 155 :** La réponse 73 (addenda 03) précise que les conseillères PCI déterminent la fin du portage et peuvent retirer le statut; le renvoi à l’ADT est souhaitable.

---

Veuillez tenir compte de ces modifications dans la préparation de votre soumission.

Veuillez également noter que **la date d’ouverture des soumissions** est le **22 décembre 2026 à 10 h**.

Caroline Blais
Agente d’approvisionnement
