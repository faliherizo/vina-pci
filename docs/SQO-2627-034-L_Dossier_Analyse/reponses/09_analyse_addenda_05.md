# Analyse de l'addenda 05 (11 décembre 2026) — réponses de Santé Québec Outaouais

> Sources : [ADDENDA_05_REPONSES_AUX_QUESTIONS_SQO-2627-034-L.md](ADDENDA_05_REPONSES_AUX_QUESTIONS_SQO-2627-034-L.md) et
> [ADDENDA_05_Politique-cadre_acquisition_gestion_contractuelle.md](ADDENDA_05_Politique-cadre_acquisition_gestion_contractuelle.md)
> (transcriptions des PDF joints). L'addenda **a préséance** sur les documents initiaux et sur les addendas 01 à 04 en cas de
> contradiction. Ouverture des soumissions maintenue au **22 décembre 2026, 10 h**.
> Notation : **E-n** = réponse n de l'addenda 05 (questions 102 à 155, numérotation de Santé Québec) ; **D-n** = addenda 04 ;
> **C-n** = addenda 03 ; **Q-n** = notre [registre](../06_questions_client/01_questions_ouvertes.md).

## 1. Lecture d'ensemble

L'addenda 05 répond, dans l'ordre, aux **54 questions** de notre liste
[03_questions_sans_reponse.md](../06_questions_client/03_questions_sans_reponse.md) (E-102 = Q-117 … E-155 = Q-81). Il n'en
reste aucune sans réponse ; plusieurs réponses renvoient toutefois à la conception ou à la faisabilité.

Trois réponses **renversent une hypothèse structurante** :

1. **E-121 — seuls SQL Server et Oracle sont acceptés.** La décision D-4 ([ADR 0039](../../adr/0039-persistance-portable-entre-sgbd.md) :
   PostgreSQL au dépôt, autre moteur après adjudication) n'est plus tenable : B.6.3 est **obligatoire**. → **ST-70**, ADR 0063.
2. **E-118 et E-119 — B.2.5 (lien ODBC) demeure applicable**, sur des données **non nominatives**. Notre solution de rechange
   (flux Power Query, [ADR 0049](../../adr/0049-extraction-excel-par-api-plutot-qu-odbc.md)) ne suffit plus ; l'objection de
   sécurité tombe, puisque les extractions n'ont pas besoin du nom ni du NAM. → **ST-74**, ADR 0064.
3. **Le gabarit SQ-EXI02 (addenda 03) ne s'applique plus** (préambule, E-122, E-123, E-125) ; il est remplacé par la
   politique-cadre de Santé Québec (section 4).

Cinq réponses font apparaître un **écart fonctionnel** : visites à l'urgence `ADT^A04` (E-113 → ST-71), comparaison de **tous**
les hôpitaux (E-133 → ST-72), **MFA** de la solution web (E-143 → ST-73), journaux consultables par le **détenteur de
l'information** (E-144 → ST-75), **saisie manuelle** dans SI-SPIN à défaut d'interface (E-115, E-117 → ST-76). Les autres réponses confirment l'implémentation livrée ou ne touchent que l'offre.

## 2. Réponses qui modifient la solution

| Réponse | Nos questions | Ce qui est répondu | Ce qui est livré | Effet |
|---|---|---|---|---|
| **E-121** | Q-88 | « Seuls les SGBD SQL Serveur et Oracle sont acceptés. » | PostgreSQL 17 seul ; persistance rendue portable (port `ContexteSession`, cliquet `PortabiliteSgbdTest`), aucun dialecte SQL Server ni Oracle ; dette : 35 fichiers de SQL natif, 48 changelogs SQL PostgreSQL dont 31 avec politiques RLS. | **Non conforme à B.6.3 (obligatoire) en l'état.** Livrer SQL Server 2022 comme moteur : changelog SQL Server, isolation des tenants par **prédicats de sécurité** (`CREATE SECURITY POLICY` + `SESSION_CONTEXT`), migration de la dette, tests d'intégration et de contrat sur SQL Server (Testcontainers). → **ST-70**, ADR 0063 (révise l'ADR 0039). |
| **E-118, E-119** | Q-95, Q-96 | B.2.5 demeure applicable ; extractions pour l'analyse, la surveillance et les rapports, **sans données nominatives**. | Flux Excel / Power BI dé-identifiés par clé personnelle (ST-45, ADR 0049) ; aucun accès ODBC. | Ouvrir en lecture seule, par ODBC, un **schéma de rapports dé-identifié** (vues sans nom, NAM ni identifiant ; tenant borné par la base), avec un compte de lecture par tenant, révocable et journalisé. Les flux de ST-45 restent un complément (E-120 : Power Query autorisé, géré par une autre direction). → **ST-74**, ADR 0064. |
| **E-113** | Q-103 | Les visites à l'urgence (Medurge) arrivent dans le flux ADT d'**eClinibase** (`ADT^A04`). | `A04` n'est pas traité : le message part en exception (`EvenementNonPrisEnCharge`). Un porteur connu qui se présente à l'urgence ne déclenche donc **aucune alerte**, et sa présence à l'urgence n'entre pas dans les expositions. | Traiter `A04` comme l'inscription d'une visite (séjour ouvert dans l'unité de l'urgence, alerte du porteur à l'arrivée, co-présences) ; `A06` / `A07` (changement de type de patient) comme un passage. → **ST-71**. |
| **E-133** | Q-107 | « Il faut pouvoir comparer les hôpitaux entre eux. » | Comparaison de 2 à **6** installations (`ModeComparaison.INSTALLATIONS_MAXIMUM = 6`, ST-35). SQO compte plus de six hôpitaux. | Lever la borne fixe : comparer toutes les installations choisies, avec une lecture qui reste distincte au-delà de six courbes (tableau des valeurs et petits multiples). → **ST-72**. |
| **E-143** | Q-21, Q-65 | « MFA pour la solution Web. » | Aucun second facteur (Keycloak fédéré à l'annuaire, défi anti-robot ST-55) ; noté comme limite dans l'ADR 0058. | Second facteur **obligatoire** (OTP) dans le flux de connexion de chaque royaume, après le défi anti-robot ; configuration de l'OTP au premier accès ; E2E et essais OVH adaptés. → **ST-73**. |
| **E-115, E-117** | Q-98, Q-100 | Interface SI-SPIN avec l'INSPQ ; si elle est impossible ou jugée inacceptable, **saisie manuelle dans SI-SPIN**. | Transmission automatique seulement : la file ne connaît que `EN_ATTENTE`, `TRANSMISE` et `EXCEPTION` ; une déclaration non transmissible reste en attente sans issue. | Mode **manuel** choisi par le tenant pour SI-SPIN : envoi automatique suspendu, file de travail des déclarations à saisir (données à reporter), déclaration marquée « saisie manuellement » par la conseillère, tracée. Repasser au mode automatique ne renvoie pas ce qui a été saisi. → **ST-76**. |
| **E-144** | Q-24 | Le journal d'audit et le journal des consultations sont consultables par le **pilote** et le **détenteur de l'information**. | Permissions `audit.*` attribuables à tout rôle du tenant (ST-69) ; aucun profil de démonstration « détenteur de l'information ». | Profil de démonstration **Détenteur de l'information** (lecture des deux journaux, aucune donnée clinique) ; ces deux profils sont les seuls à recevoir ces permissions dans le jeu de démonstration. → **ST-75**. |

## 3. Réponses qui confirment l'implémentation ou l'hypothèse retenue

| Réponse | Nos questions | Ce qui est répondu | Ce qui est livré |
|---|---|---|---|
| E-102 | Q-117 | Le statut porteur couvre l'infection et la colonisation ; **aucune éclosion** dans le système maison. | Le portage n'est qu'un statut, quelle qu'en soit l'origine (ST-47). La reprise des éclosions (ST-50) reste livrée pour d'autres organisations, sans objet pour SQO. |
| E-103 | Q-118 | Reprise conditionnelle à la faisabilité ; identification issue de l'ADT ; dossiers selon C-76. | La création du patient par la reprise (ST-53) reste une **option** du pilote ; le rapprochement par l'ADT demeure la voie normale. Adresse et téléphone non repris. |
| E-104 | Q-119 | Idéalement tous les porteurs de BMR, y compris les statuts **levés**, depuis environ 2011, selon la faisabilité. | Portée choisie par le pilote, filtre d'agents, statuts levés compris (ST-47, ST-52). |
| E-105 | Q-120 | Notes complémentaires : reprise et accès selon la faisabilité et la confidentialité. | Notes reprises, visibles des seuls rôles PCI, jamais transmises (ST-54). |
| E-106 | Q-121 | Prélèvements et résultats repris **seulement comme preuve du statut**. | Prélèvement d'origine rattaché au portage (ST-54). |
| E-107 | Q-122 | Les 2 ans visent les systèmes d'admission ; épisodes du système maison selon la faisabilité. | Épisodes non repris ; séjours issus de l'ADT (ST-10, ST-29). |
| E-108 | Q-116 | HL7 v2 ; alertes dans l'application retenues. | Rendez-vous `SIU^S12` à `S15`, alerte « porteur attendu en clinique » (ST-51, ADR 0054). |
| E-109 | Q-86 | « Fichier CSV standard. » | CSV RFC 4180 décrit par le tenant (ST-29). |
| E-110 | Q-89 | L'index patient représente les données nominatives du patient. | Identification portée par l'ADT (`PID`) ; aucun flux distinct requis. |
| E-111, E-112 | Q-101, Q-102 | GIC et Renal insight : souhaitables, phase 2 ; saisie manuelle acceptée en phase 1 ; dénominateurs de dialyse issus des systèmes existants. | Actes `PR1` (ST-46, ADR 0051) et saisie manuelle. |
| E-116 | Q-99 | Démonstration sur SI-SPIN simulé acceptée ; essais réels avec l'INSPQ. | Simulateur SI-SPIN (ST-44), accusés `AA` et `AE`. |
| E-114 | Q-106 | Tout est testé dans un environnement de TEST avant la production. | Environnement de test distinct (C-50) ; simulateurs (ST-44). |
| E-120 | Q-97 | Power Query « À partir du Web » autorisé, géré par une autre direction. | Flux ST-45 conservés en complément de ST-74. |
| E-124 | Q-22, Q-92 | Profils d'accès gérés par le **pilote** ; authentification par **LDAP**. | Gestion des rôles par le pilote (ST-69) ; LDAP (ADR 0026). La solution GIA de SQ-EXI02 est sans objet. |
| E-126 | Q-93 | Cadre normatif GIU non pertinent. | Rien à faire. |
| E-129 | Q-77 | Recherche par **tous** les identifiants ; consultation de la fiche journalisée, pas nécessairement les critères. | Types d'identifiant du tenant tous recherchables par empreinte (ADR 0006) ; consultation journalisée. |
| E-130 | Q-82 | Listes configurables selon les besoins de PCI. | Catalogues du tenant (ADR 0005). |
| E-131, E-132 | Q-83, Q-84 | Taux par micro-organisme ; sélection et croisement configurables. | Ventilations et croisements configurables (A.4.7, A.7.5). |
| E-134 | Q-123 | Instance régionale unique, sans ventilation des coûts par installation. | Un tenant multisite (ADR 0004). Offre seulement. |
| E-135 | Q-85, Q-104 | Les colonnes de l'export correspondront à celles de la solution PCI. | Gabarits CSV publiés par nature (ST-47 CA-1, ST-54). |
| E-136 | Q-105 | Acceptation de la phase 1 selon B-30 (chargement et validation des données prévues). | Rapports de reprise par lot (ST-47). |
| E-137, E-138 | Q-87, Q-07, Q-32 | Le fournisseur doit connaître HL7 ; tous les segments pertinents pour la PCI. | Établissement lu en `PV1-3.4` ou par connecteur (ST-30) ; codes saisis au démarrage. |
| E-145 | Q-25, Q-71 | Nom et NAM illisibles par les administrateurs (C-63) ; aucune clé gérée par l'organisme exigée. | Nom et identifiants chiffrés par tenant (ADR 0006, ADR 0040). |
| E-146, E-147 | Q-27, Q-28 | Modalités de soutien du bordereau ; exigences de sauvegarde et de continuité des documents d'appel d'offres. | Plan de soutien et de continuité de l'offre. |
| E-148, E-150 | Q-29, Q-56, Q-47 | Volumes déjà communiqués ; équipe d'intégration DTBI. | Hypothèses de dimensionnement de l'offre. |
| E-151 | Q-53 | Recueil BAnQ 2024 ; **approbation par l'organisme**. | Disposition à double approbation par le tenant (MT-08 c). |
| E-152 | Q-73 | Alerte de complication DACD disponible pour **toute l'équipe PCI** dès sa mise en place. | Notification « dans l'application » dès la saisie (ST-23, ST-32), destinataires choisis par le tenant : la démonstration désigne l'équipe PCI entière. |
| E-153 | Q-74 | Décès issu de l'ADT ; **cause et lien établis par l'équipe PCI**. | Décès lu dans l'ADT (ST-34) ; imputabilité (`Imputabilite`) jugée lors de la revue de mortalité (ST-22, ADR 0034). |
| E-154 | Q-80 | Jours-présence fournis par l'ADT. | Calculés à partir des mouvements ADT (`CalculDenominateurs`). |
| E-155 | Q-81 | Les conseillères déterminent la fin du portage ; renvoi à l'ADT souhaitable. | Fin de portage par la conseillère (EF-006) ; renvoi livré (ST-28, ADR 0038). |

## 4. Gabarit SQ-EXI02 retiré, politique-cadre de Santé Québec

Le gabarit SQ-EXI02 (addenda 03) **ne s'applique plus**. Conséquences :

- **Q-90** (propriété du code dès le départ, § 3.1) et **Q-94** (sauvegarde archivée 5 ans, § 6.1) tombent avec le gabarit ;
  la propriété intellectuelle et la destruction relèvent du contrat (CT-10.15.05) et de la politique-cadre.
- **Q-91** (500 ms, § 4.5) tombe : les SLO de la plateforme (p95 lecture 150 ms, liste 300 ms) et B.10.18 restent la référence.
- **ST-40** (journaux vers un SIEM, X-6.3) et **ST-41** (bandeau d'arrêt planifié, X-7.6) restent livrées : elles servent B.9,
  B.10 et B.13, mais ne s'appuient plus sur le gabarit. Leurs fiches, l'ADR 0042 et `docs/exploitation/siem.md` sont mis à jour.
- La section 3 de l'[analyse de l'addenda 03](06_analyse_addenda_03.md) est marquée **caduque**.

La **politique-cadre** (48 pages) est un document **administratif** : lignes internes de Santé Québec pour acquérir et gérer
ses contrats (délégations, modes de sollicitation, conflits d'intérêts, reddition de comptes). Elle ne contient **aucune exigence
technologique** (hébergement, sécurité, performance, sauvegarde, accessibilité, niveaux de service, réversibilité) : ces exigences
reposent désormais sur le devis, le contrat et les addendas 01 à 05. Les dispositions qui touchent le fournisseur :

| Disposition | Page | Effet |
|---|---|---|
| **DGC 3.10** — licence du prestataire qui « demeure titulaire des droits d'auteur » : non exclusive, irrévocable, sans limite de temps ni de territoire, libre de redevances, utilisable par un autre organisme public | p. 37 | Répond à **Q-90** : Vina reste titulaire du code de la plateforme et concède une licence ; aucune remise du code ni entiercement exigés. |
| **DGC 3.11** — cession des droits seulement si l'appel d'offres la justifie | p. 37-38 | Le devis n'en prévoit pas : aucune cession. |
| **§ 19** — tout le processus, les documents contractuels et ceux qui accompagnent les biens et services sont **en français** ; un bien qui nécessite une langue s'utilise en français | p. 24 | Interface, aide en ligne, documentation et formation en français de référence (fr-CA, règle 13) : conforme. |
| **§ 6.1** — confidentialité selon les lois applicables (LRSSS, Loi sur l'accès) | p. 13 | Obligation générale, sans mesure technique ; couverte par les règles 11 et 12. |
| **LCOP 25.0.3** — aucun sous-contractant inadmissible (RENA) sans permission | p. 31-32 | Vérifier l'admissibilité de l'hébergeur et des sous-traitants avant le dépôt (avec E-140). |
| **§ 16.1** — déclaration d'intégrité | p. 21 | Pièce de la soumission. |
| **§ 12** — modification de contrat accessoire, écrite, de consentement mutuel | p. 19 | Encadre les évolutions après adjudication (SI-SPIN, E-117). |
| **RCTI art. 82** — évaluation de rendement du fournisseur, commentaires sous 30 jours | p. 36-37 | À prévoir dans le plan de gestion du contrat. |
| **RCTI art. 4 et 6** — cités seulement pour désigner qui peut autoriser une dérogation à l'article 4 (ISO 9001:2015 pour des services professionnels TI de 2 M$ ou plus) | p. 38 | **Aucune exigence pour cette soumission.** La politique ne fait que déléguer le pouvoir de dérogation au sein de Santé Québec ; ni le devis, ni la régie, ni le contrat, ni le formulaire, ni les addendas 01 à 05 ne demandent ISO 9001 (vérifié le 14 décembre 2026 sur le texte des PDF : seules mentions d'ISO, la 27001 de l'addenda 03 SQ-EXI02 et les « certifications ISO » de la réponse 142, voir E-142). Aucune décision de la direction requise. |

## 5. Décisions et pièces hors logiciel (direction)

| Réponse | Sujet | Effet sur l'offre |
|---|---|---|
| **E-141** | « La solution doit [être] certifiée selon le Bureau de la certification et de l'homologation (BCH) du MSSS. » | B.1.3 (souhaitable) était répondu « Non ». La réponse en fait une attente : **décision de la direction** sur la démarche d'homologation BCH et son échéancier, à déclarer dans l'offre. |
| **E-142** | Pièces de sécurité : architecture complète, flux de données, matrice de contrôles, rapport de tests d'intrusion, certifications ISO. | Architecture, flux et tests d'intrusion existent ([rapport](../../securite/rapport-tests-penetration.md)) ; la **matrice de contrôles** est à assembler pour l'offre ; ISO 27001 : **couverte par l'hébergeur partenaire, Microsoft Azure** (décision de la direction, 14 décembre 2026). Réserve : B.10.2 vise « le SOUMISSIONNAIRE » ; l'offre présente la certification de l'hébergeur avec la matrice de responsabilité partagée (infrastructure certifiée Azure, application et exploitation sous la responsabilité de Vina), et le risque d'une lecture stricte demeure. Question Q-124 à Q-126 et argumentaire : [05_question_e142_certification_hebergeur.pdf](../06_questions_client/05_question_e142_certification_hebergeur.pdf). Les certificats déposés dans `certification-hebergeur/` sont **expirés** (ISO 27001:2013 et 27017 de Microsoft : juin 2023 ; ISO 27001:2022 d'Azure DevOps : 2 décembre 2026, et hors périmètre d'hébergement) : joindre les versions en vigueur du *Service Trust Portal*. |
| **E-140** | Sous-contrat : se conformer aux exigences de Santé Québec et du MCN. | Hébergement et composants tiers déclarés dans l'offre. |
| **E-127, E-128** | Service F (RITM) pour l'accès du fournisseur ; postes derrière un mandataire, inspection TLS et certificat. | Soutien à distance par le RITM ; la plateforme n'emploie ni WebSocket ni flux continu, compatible avec l'inspection TLS. |
| **E-139** | Politique de gouvernance des renseignements de santé et de services sociaux du MSSS. | Référence ajoutée à la réponse CT-10.15.03 c. |

## 6. Stories proposées

| Story | Objet | Réponse | Exigences | Décision |
|---|---|---|---|---|
| **ST-70** | **SQL Server 2022** moteur de livraison : changelog et isolation des tenants par prédicats de sécurité, dette de portabilité migrée, tests sur SQL Server | E-121 | B.6.3, B.6.1 | ADR 0063 |
| **ST-71** | Visites à l'urgence `ADT^A04` (Medurge par eClinibase) : séjour à l'urgence, alerte du porteur, co-présences ; `A06` / `A07` | E-113 | EF-020, A.2.1, B.7 | — |
| **ST-72** | Comparaison de **toutes** les installations choisies (borne de 6 levée), lecture par tableau et petits multiples | E-133 | A.7.4 | — |
| **ST-73** | **MFA obligatoire** (OTP) à la connexion web, après le défi anti-robot | E-143 | B.10.11, B.10.19 | ADR 0065 |
| **ST-74** | **Accès ODBC** en lecture à un schéma de rapports dé-identifié, compte par tenant révocable et journalisé | E-118, E-119 | B.2.5 | ADR 0064 |
| **ST-75** | Profil **Détenteur de l'information** : journal d'audit et journal des consultations | E-144 | B.9.1, B.10.11 | — |
| **ST-76** | **Mode manuel SI-SPIN** : envoi suspendu, file des déclarations à saisir, marquage « saisie manuellement » tracé | E-115, E-117 | B.7.3, B.7.27 | — |

Ordre proposé : ST-71, ST-72, ST-75 et ST-76 (petites, écart fonctionnel net), puis ST-73, ST-74 et ST-70. ST-70 est la plus lourde ;
son ampleur (voir l'ADR 0063) conditionne ce qui peut être **démontré** au dépôt du 22 décembre.

## 7. Correspondance avec notre registre

Toutes les questions de [03_questions_sans_reponse.md](../06_questions_client/03_questions_sans_reponse.md) sont répondues par
E-102 à E-155 (sections 2 à 5). Restent ouvertes, par renvoi à la conception ou à la faisabilité : le format définitif SI-SPIN
(E-117), les codes d'établissement HL7 (E-137), le contenu exact de la reprise du système maison (E-103 à E-107).
