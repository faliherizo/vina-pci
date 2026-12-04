# Questions qui peuvent changer le besoin ou les fonctionnalités — SQO-2627-034-L

> **Mise à jour du 4 décembre 2026** : l'addenda 03 répond à la plupart des questions ci-dessous ; les effets sur la solution, les
> stories proposées (ST-31 à ST-41) et les décisions D-4 et D-5 sont dans [06_analyse_addenda_03.md](../reponses/06_analyse_addenda_03.md),
> ce qui reste sans réponse dans [03_questions_sans_reponse.md](03_questions_sans_reponse.md). Les hypothèses ci-dessous restent
> celles du code livré tant que les stories proposées ne sont pas réalisées.
>
> État au **24 novembre 2026**. Ce document isole, parmi les [questions ouvertes](01_questions_ouvertes.md), celles qui restent
> **sans réponse ou partiellement répondues** et dont la réponse **modifierait une fonctionnalité, une règle métier ou la description
> de la solution** dans l'offre ; il ajoute les **questions métier nouvelles** (Q-72 à Q-81) apparues pendant la réalisation de ST-18,
> ST-19, EF-025, A.7.4 et des scénarios de bout en bout.
> **Date limite utile pour poser une question : 30 novembre 2026** (Régie 1.03.01 : une question reçue 5 jours ouvrables ou moins
> avant le dépôt du 22 décembre (reporté par l'addenda 02) peut être ignorée). Les questions marquées ★ sont à envoyer en priorité.

Pour chaque question : ce qui **change selon la réponse**, et l'**hypothèse retenue** dans la solution livrée en attendant, pour que
l'offre reste exacte quelle que soit la réponse.

## 1. Questions nouvelles (à transmettre avant le 30 novembre)

| N° | Question au client | Exigences | Ce qui change selon la réponse | Hypothèse retenue |
|---|---|---|---|---|
| Q-72 ★ | **Définition de la réadmission** : délai compté depuis la **sortie** (30 jours civils) ; réadmission **dans toute la région** ou dans la même installation ; faut-il **exclure** les réadmissions planifiées (chimiothérapie, dialyse, chirurgie programmée), les transferts entre installations le jour même, les séjours d'urgence ou de consultation sans hospitalisation, les décès ? | A.4.11 | Règle de comptage (numérateur et dénominateur), filtres de l'écran Réadmissions, comparabilité avec les indicateurs ministériels. | Séjour index = sortie de l'installation dans la période ; première admission ultérieure du même patient dans **tout le tenant**, strictement après la sortie, au plus N jours (N configurable, 30 par défaut) ; aucune exclusion (ST-18). |
| Q-73 ★ | **Complications de la DACD** : quelle définition fait foi (INSPQ : décès dans les 30 jours attribuable, colectomie, admission aux soins intensifs) ; sont-elles **saisies** par la conseillère ou **déduites** (ADT, bloc opératoire) ; quelle **alerte** est attendue (destinataires, déclencheur, délai) ? | A.4.12, A.1.2.7 | Formulaire d'événement fourni d'office ou paramétré par le pilote ; éventuelle règle d'alerte dédiée ; interface GIC (Q-60) pour les colectomies. | Formulaire « complication DACD » **paramétré par le tenant** (MT-06 b), rapport par issue (ST-19) ; alerte par courriel à la saisie d'un formulaire désigné (ST-23, ADR 0035), sans condition sur les valeurs. |
| Q-74 | **Mortalité** (A.4.6, A.4.8, souhaitables) : la date et la cause du décès viennent-elles de l'ADT (A03 avec disposition « décès », PID-29), d'une saisie, ou d'un autre système ? Faut-il distinguer décès attribuable et toutes causes ? | A.4.6, A.4.8 | Champ patient ou séjour à ajouter ; rapport de mortalité par installation, statut porteur et diagnostic. | Livré sous hypothèses (ST-22, ADR 0034) : décès saisi dans la fiche, cause en texte libre, imputabilité à 4 valeurs, fenêtre de 30 jours ; l'alimentation ADT (PID-29, PID-30) et une nomenclature de cause s'ajouteront après réponse. |
| Q-75 | **Comparaison de courbes** (A.7.4) : quelles comparaisons sont attendues — deux **programmes** sur la même période, deux **installations**, ou une même courbe sur deux **périodes** (année courante contre précédente) ? | A.7.4, A.7.3 | Forme de l'écran Rapports (superposition, période de référence) et des exports. | Deux programmes sur la même installation et la même période, pas par pas (livré le 22 novembre 2026) ; autres comparaisons par deux tracés successifs. |
| Q-76 | **Groupes de patients** (A.1.5 « taux par groupe de patients ») : quels groupes — tranche d'âge, spécialité, unité, type de soins (CH, CHSLD), clientèle (pédiatrie, néonatologie) ? | A.1.5, A.7.2 | Nouveaux axes de ventilation (le code ne porte que des stratégies : spécialité, médecin, période financière). | Axes livrés : spécialité, médecin traitant, période financière, installation ; âge et sexe après Q-13 / Q-54. |
| Q-77 | **Recherche par identifiant** (EF-025) : quels types doivent être recherchables (NAM, numéro de dossier par installation, ancien numéro) ; une recherche par identifiant doit-elle être **consignée** au journal des consultations comme un démasquage ? | EF-025, B.9.1 | Liste des types proposés ; journalisation supplémentaire. | Tous les types **actifs** du tenant ; recherche par empreinte, valeur jamais dans l'URL ni dans un journal ; la consultation de la fiche reste consignée. |
| Q-78 | **Éclosions en CHSLD** (EF-005, milieux de vie) : les règles de signal (seuil de cas, fenêtre, unité ou installation entière) diffèrent-elles de celles des hôpitaux ? | EF-005, A.1.1 | Paramètres de signal par type d'installation. | Même calcul pour toute installation, paramètres de signal du tenant (ST-06). |
| Q-79 | **Infections de sites opératoires par chirurgien** (A.1.7.3, A.4.7) : sans interface GIC (Q-60), une **saisie** de l'intervention (type, chirurgien, date) dans la fiche est-elle acceptable pour la phase 1 ? | A.1.3, A.1.7.3, A.4.7 | Écran de saisie des interventions, ou interface GIC. | Exposition « intervention » saisie (ST-03 bis) ; ventilation par chirurgien non livrée (critère ◐). |
| Q-80 | **Durées et patients-jours** : quelle convention de calcul — jour d'admission compté, jour de sortie exclu (convention « nuits »), séjour d'un jour compté 0 ou 1, recensement de minuit ? | A.4.10, A.1.8 | Valeurs des durées de séjour et des dénominateurs (taux par 1 000 jours-présence). | Différence en jours civils entre admission et sortie, jour de sortie exclu (ST-03 bis, ST-16) : un séjour sorti le jour même compte 0. |
| Q-81 | **Statut porteur** (A.4.2, A.4.3) : quels agents (SARM, ERV, BGNPC, BGNMR, *C. difficile*, *Candida auris*) et quels motifs de fin de portage font foi ; le statut doit-il être **renvoyé** au système d'admission (A.4.3, souhaitable) ? | A.4.2, A.4.3, EF-006 | Catalogue d'agents fourni d'office ; flux sortant ADT. | Agents et motifs **catalogue du tenant** ; renvoi au système d'admission livré sous hypothèse (ST-28, ADR 0038) : HL7 `ADT^A08` provisoire, `OBX` « PORTEUR », dossier de l'installation du séjour en cours, activé par le tenant. À confirmer : format, transport, destination. |
| Q-82 | **Données de référence suspendues** (demande du 24 novembre 2026) : la suspension d'une valeur de liste doit-elle être **datée** ou programmée, porter un **motif**, s'appliquer **par installation** ; une valeur suspendue doit-elle rester reconnue dans les **flux entrants** (correspondances) ; faut-il pouvoir **supprimer** un catalogue vide ou une valeur jamais employée ? | EF-016, EF-019, C-09 | Date et motif de suspension, portée par installation, refus des codes reçus vers une valeur suspendue, suppression physique. | Suspension non datée et réversible, pour tout le tenant ; valeur retirée des listes de choix, données existantes et résolution des correspondances inchangées ; aucune suppression (MT-04 bis). |
| Q-83 | **Taux par pathogène** (A.4.7) : le pathogène d'un cas est-il l'organisme du résultat qui l'a déclenché ? Un cas polymicrobien compte-t-il sous chaque organisme ? Le dénominateur est-il celui du taux global (jours-présence, interventions) ? | A.4.7, A.7.5 | Lignes et totaux de la ventilation par pathogène. | Organismes du résultat déclencheur, cas compté sous chacun, dénominateur global ; cas déclaré « non attribué » (ST-24). |
| Q-84 | **Croisements** (A.7.5, B.2.6) : quels croisements de deux dimensions sont attendus (ex. spécialité × pathogène, unité × période) et, pour un taux croisé, quel dénominateur fait foi (patients-jours de la spécialité, interventions, dénominateur global) ? | A.7.5, B.2.6 | Croisement de deux axes cliniques. | Chaque axe croisé avec les **périodes financières**, taux de l'axe recalculé par période ; pas de croisement de deux axes cliniques (ST-27). |
| Q-85 | **Système maison** (B-28) : données fournies, profondeur, description des colonnes du CSV ; reprise exigée pour l'acceptation de la phase 1 ? | EF-013, B-28 | Reprise des cas, portages et éclosions historiques. | Aucune tant que les colonnes ne sont pas connues ; le chargement CSV de ST-29 sera étendu aux données PCI. |
| Q-86 | **CSV des admissions** (B-27) : encodage, séparateur, en-tête, une ligne par mouvement ou par séjour, codes d'établissement et d'unité, volume. | EF-013, B.7.11, B-27 | Lecture du fichier et conversion des lignes. | UTF-8, en-tête, une ligne par mouvement ; colonnes décrites par le tenant à chaque chargement (ST-29). |
| Q-87 | **Flux consolidé** (B-22) : champ de l'établissement et codes des installations. | B.7.2, B.7.14, B-22 | Installation des séjours reçus. | `PV1-3.4` = code de l'installation du tenant ; absent : installation du connecteur (ST-30). |

## 2. Questions déjà posées, sans réponse, à impact fonctionnel

| N° | Objet | Exigences | Ce qui change selon la réponse | Hypothèse retenue |
|---|---|---|---|---|
| Q-23 ★ | Droits limités par **installation** ou par **unité** ; accès d'urgence (« bris de verre »). | EF-017 | Granularité des portées ; procédure d'accès d'urgence. | Portée par installation (MT-07), vérifiée en E2E (`ef017-portee-installation`) ; pas de bris de verre. |
| Q-31 ★ | **Fraîcheur** attendue du « temps réel » (délai maximal résultat → affichage). | A.1.1, EF-001 | Traitement synchrone ou par lots ; engagement de service. | Évaluation à la réception du résultat, cas candidat dans la même transaction. |
| Q-33 | **Identifiant maître** du patient dans la région et signalement des fusions (A40). | EF-020, EF-024 | Rapprochement des patients entre systèmes ; fusion de dossiers. | NAM et dossier par installation, types configurables ; une fusion reçue (A40) n'est jamais appliquée sans validation humaine (file des exceptions). |
| Q-34 | **Nomenclatures** des résultats du SIL-P (codes locaux, LOINC, SNOMED CT). | A.6.1, EF-016 | Correspondances à construire et à maintenir. | Correspondances par système source, saisies par le pilote (MT-04). |
| Q-35 ★ | Déclarations **SI-SPIN** visées : programmes, champs, format, fréquence. | A.3.2, A.3.3, EF-010 | Contenu du message SI-SPIN ; programmes transmis. | Message HL7 v2 provisoire (ADR 0022), déclencheur configurable (ST-07). |
| Q-37 ★ | Origine des **dénominateurs** (patients-jours, jours-cathéter, interventions, séances de dialyse) : systèmes existants ou saisie. | A.1.7.3, A.1.8, EF-003 | Interfaces à ajouter ou charge de saisie. | Patients-jours depuis l'ADT ; expositions saisies (ST-03 bis). |
| Q-38 ★ | **Définitions de surveillance** qui font foi (INSPQ/SPIN) et **qui les maintient** : le fournisseur ou les pilotes. | A.3.1, A.3.4, A.3.5, A.5.1 | Responsabilité contractuelle des règles cliniques ; définitions livrées d'office. | Définitions = données du tenant, rédigées par le pilote, publiées par une autre personne (ST-03) ; jeu d'exemples fourni. |
| Q-39 ★ | **Rapports obligatoires** et tableaux de bord attendus au démarrage (liste, destinataires, fréquence, modèles). | A.1.7, EF-008, EF-022 | Rapports préconfigurés à livrer en phase 1. | Indicateurs, courbes, ventilations et tableaux de bord **configurables** ; aucun rapport figé. |
| Q-41 | **Canaux d'alerte** autorisés (application, courriel, Teams, SMS) et contenu pouvant quitter la solution. | A.2.1, A.7.7, EF-006 | Canaux de notification. | Alerte dans l'application ; courriel sans renseignement personnel (MT-08). |
| Q-46 ★ | **Scénarios d'acceptation** et jeux de données de la démonstration et de la vérification. | RG-1.13.04 | Préparation de la démonstration. | Scénarios BDD et E2E par exigence ([inventaire](../04_roadmap/04_scenarios_exigences/README.md)). |
| Q-54 | **Sexe** attendu par SI-SPIN (table HL7 0001 ou RAMQ) ; PID-8 toujours renseigné ? | A.7.2, ST-13 bis | Catalogue des sexes ; filtres par sexe. | Catalogue du tenant, correspondances par système source ; filtres sexe/âge non livrés. |
| Q-60 | Interfaces **souhaitables** (GIC, Renal insight, Medurge) **valorisées** à l'évaluation, et dans quelle phase ? | A.1.3, A.1.7.3, A.4.7 | Inclusion dans l'offre ou option. | Option chiffrée hors phase 1 ; saisie manuelle des expositions. |
| Q-61 ★ | **Historique du SIL-P** : B.7.12 (2 ans, obligatoire) contre addenda (aucun chargement hors ADT). | B.7.12, EF-013 | Migration des résultats microbiologiques. | Lots HL7 rejoués (ADR 0023) pour l'ADT ; SIL-P selon la réponse. |
| Q-63 | Sens de B.1.6 « **mode client local** » : une application Web sans client installé est-elle conforme ? | B.1.6 | Nature de la solution (Web ou client lourd). | Application Web, aucun poste à installer. |
| Q-64 | Champs de l'historique ADT (B.7.11 : diagnostic, raison, statut porteur, médecin, spécialité) présents dans les messages ? | B.7.11, A.7.1, A.7.2 | Contexte clinique du séjour. | Lus quand présents (PV1, PV2, DG1 ; ST-16 a). |
| Q-66 | **Relance** des transactions HL7 en échec : par l'engin d'interface ou par la solution (contenu conservé) ? | B.7.18 | Conservation chiffrée des messages en échec. | File des exceptions avec renvoi demandé à l'émetteur. |
| Q-68 | **Calendrier financier** (13 périodes de 4 semaines, exercice d'avril à mars ?). | A.1.8 | Découpage des périodes. | Exercices définis par le tenant (13 × 4 semaines proposé, ST-16 b). |
| Q-69 | **CHSLD et cliniques externes** : reçoivent-ils leurs ADT par les six interfaces nommées ? | B.7.10, EF-005 | Nombre de connecteurs. | Un connecteur par système source, installations configurables. |
| Q-70 ★ | Démonstration au dépôt du transfert **SI-SPIN** sans accès ESV2 : un SI-SPIN simulé est-il accepté ? | A.3.3, B.7.3 | Preuve de conformité au dépôt. | Démonstration sur destination simulée (ST-07). |
| Q-71 | Portée de « **illisible par les administrateurs** » (B.10.10) : identifiants seulement, ou aussi nom et date de naissance ? | B.10.10 | Chiffrement et recherche par nom. | Identifiants chiffrés (AES-GCM) ; nom et naissance en clair pour la recherche. |

## 3. Questions partiellement répondues, relancées, à impact fonctionnel

| N° | Objet | Ce qui reste à préciser | Hypothèse retenue |
|---|---|---|---|
| Q-51 ★ | ESV2 en HL7 | Version, type de message pour une déclaration SI-SPIN, transport, accusé. | Message HL7 v2 provisoire (ADR 0022), MLLP (ADR 0030). |
| Q-52 | Chargement de 2 ans depuis eClinibase | Forme de l'extraction, volumes. | Lots HL7 rejoués (ADR 0023, ST-10). |
| Q-53 | Calendrier de conservation des quatre familles | Durées par famille ; sens de l'archivage. | Durées configurables, aucune valeur par défaut ; archivage puis disposition à double approbation (MT-08 c). |
| Q-56 ★ | Volumes « importants » (installations, unités, messages par jour, utilisateurs) | Chiffres pour le dimensionnement et les budgets de performance. | Budgets SLO actuels ([sli-slo-sla](../../performance/sli-slo-sla.md)), tirs JMeter sur jeux synthétiques. |
| Q-65 | Authentification : LDAP direct ou fédération ; MFA | Mode retenu, rôles soumis au MFA. | LDAP (ADR 0026) et OIDC disponibles ; MFA délégué au fournisseur d'identité. |

## 4. Questions sans réponse sans impact fonctionnel direct

Elles portent sur l'hébergement, le réseau, le contrat ou le calendrier (Q-18, Q-20, Q-22, Q-44, Q-48, Q-50, Q-57, Q-59). Elles
restent dans le [registre](01_questions_ouvertes.md) et n'appellent aucune décision sur les fonctionnalités.

## 5. Suite

- Ajouter Q-72 à Q-81 au [registre des questions ouvertes](01_questions_ouvertes.md) (section 10) et les transmettre avec les
  questions marquées ★ avant le **30 novembre 2026**.
- À réception d'une réponse : mettre à jour l'hypothèse ci-dessus, l'[inventaire des scénarios](../04_roadmap/04_scenarios_exigences/README.md)
  et, si la règle change, la fiche de la story concernée et ses scénarios BDD et E2E.
