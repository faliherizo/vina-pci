# Analyse des pièces reçues le 19 novembre 2026 — grille de conformité, critères d'évaluation, bordereau de prix

> Pièces jusque-là manquantes (questions **Q-01, Q-02, Q-03**, bloquantes), converties fidèlement en Markdown :
> [07 — critères de conformité](../00_sources/07_criteres_de_conformite.md) (annexe 7.00, 176 énoncés),
> [08 — critères d'évaluation](../00_sources/08_criteres_d_evaluation.md) (annexe 1.13.03 A),
> [06 — bordereau de prix](../00_sources/06_bordereau_de_prix.md) (annexe 2.00).
> Réponse proposée énoncé par énoncé : [04 — réponses proposées à la grille de conformité](04_reponses_proposees_conformite.md).

## 1. Critères d'évaluation de la qualité

| Critère | Poids | Seuil | Ce que nous montrons |
|---|---|---|---|
| 1. Expérience et réalisations comparables (3 mandats en santé, 10 ans, lettres de recommandation) | 10 % | — | Pièce d'entreprise (hors logiciel) ; inventaire des réalisations web : [10_references_entreprise.md](10_references_entreprise.md) (aucun mandat en santé) |
| 2. Compréhension du mandat et stratégie (implantation progressive multisite, interfaces, chargement, formation, risques) | 10 % | — | Plan de projet (B.13.2), ADR, planificateur |
| **3. Recherche avancée et détection des cas à risque** (nosocomial vs communautaire : date d'admission, durée de séjour… ; contacts intrahospitaliers ; signaux d'éclosion ; liste rapide de cas et de contacts) | **15 %** | **Éliminatoire, 70 %** | Évaluation des définitions (ST-03, critère de délai depuis l'admission), registre des cas filtrable, éclosions (ST-06). **Manque : recherche de contacts et recherche avancée combinée** → story ST-17 |
| **4. Soutien (10 %) et formation (10 %)** | **20 %** | **Éliminatoire, 70 %** | Organisation de soutien, plans de formation (pilotes, super-utilisateurs, utilisateurs), tenant de formation (MT-01, B.1.15) |
| **5. Ergonomie : navigation (20 %) et affichage des alarmes (10 %)** (menus, raccourcis, tableaux de bord, aide-mémoire intégrés, vues par unité ou par usager, **contacts étroits**) | **30 %** | **Éliminatoire, 70 %** | Maquettes UI, tableaux de bord par rôle (MT-06 a), alertes (ST-05). **Manque : aide contextuelle (B.1.16), contacts étroits (ST-17)** |
| 6. Authentification (10 %, **compatibilité Active Directory / LDAP** valorisée) et extraction (5 %, Excel, Word, **PDF**) | 15 % | — | **Manque : authentification AD/LDAP (ST-14), export PDF (ST-08 bis)** |

**Conséquence :** trois critères éliminatoires pèsent 65 % de la note. La démonstration (RG-1.13.04) doit dérouler un scénario
clinique concret de **recherche avancée et de recherche de contacts** (critère 3) et mettre en avant la **navigation et les alarmes**
(critère 5). Ces deux points priment désormais sur les autres travaux.

## 2. Bordereau de prix

- **Licences** : « Nombre utilisateurs » = **20**, coût unitaire **annuel**, années 1 à 3 (durée initiale) puis années 4 et 5
  (options de renouvellement). « Le nombre de licences doit être déterminé par le soumissionnaire » : nous proposons **20 licences
  nommées** (A-12, MT-10 b), une par utilisatrice, quel que soit le milieu (CH, CHSLD).
- **Interfaces** : un poste global « selon le schéma de l'annexe 3 du Devis ».
- **Logiciel** : installation, configuration et implantation ; **chargement des données** ; **environnement de test**.
- **Formation** : pilote (3), utilisateurs (20), technique (2), documentation. Une seconde feuille (« Pilote et conseillères » 3,
  « Utilisateurs » 22) **contredit** la première → Q-67.
- **Support** : couverture complète **8 h à 20 h en semaine et 8 h à 16 h la fin de semaine et les jours fériés** — plus large que
  l'exigence B.13.6 (8 h à 17 h en semaine) → Q-67.
- **Comparaison** : prix total de la durée initiale (3 ans) ; total avec prolongations ; **taux horaire** des services professionnels.
- Le bordereau ne prévoit **aucun abonnement d'hébergement** : cohérent avec une installation **sur les serveurs de l'organisme**
  (B.5.1, B.6.1). La préfacturation SaaS (MT-10) reste un outil de l'éditeur, inactif en installation dédiée (ADR 0024).

## 3. Grille de conformité — synthèse

176 énoncés : **155 obligatoires**, **20 souhaitables**, 1 sans mention (B.8.6). Échéancier : 166 « au dépôt des soumissions »,
6 « au déploiement », 3 « à la période de tests et validations », 1 « au moment de la formation ». La colonne réponse admet **oui**,
**non** ou **engagement au développement dans les délais**.

### 3.1 Écarts obligatoires (réponse proposée : engagement au développement)

| Énoncés | Exigence | État actuel | Travail |
|---|---|---|---|
| **B.5.1, B.6.1, B.5.2** | Solution et base **hébergées sur les serveurs de l'organisme**, virtualisables (VMware) | Conteneurs (ADR 0010), mode dédié proposé (ADR 0024) | **ADR 0024 accepté** ; paquet d'installation et procédures (B.6.4, B.6.8, B.13.9) |
| **B.8.5** (et critère 6) | Accès par identifiant et mot de passe uniques via **LDAP / Active Directory** | Connexion de démonstration ; OIDC prévu (MT-02) | **ST-14** : authentification AD/LDAP |
| **B.8.3** | Fin de session après inactivité, **paramétrable** | Session fixe de 8 h | ST-14 |
| B.8.6 | Verrouillage après essais infructueux paramétrables | Délégué au fournisseur d'identité | ST-14 (compteur local en plus de la politique AD) |
| B.10.19 | CAPTCHA sur l'authentification aux **services externes** | — | ST-14, portée à confirmer (Q-65) |
| **B.7.1** | HL7 **2.3+**, **MLLP privilégié** | Réception HL7 v2 par HTTPS (ST-01) | **ST-15** : écouteur MLLP |
| B.7.11, A.1.5, A.7.1, A.7.2 | ADT avec **médecin**, **spécialité**, **diagnostic**, **raison d'admission** ; tri par sexe, âge, spécialité | Séjour : unité, dates, mouvements | **ST-16** : séjour enrichi ; ST-13 bis (sexe) |
| B.7.12 | Historique **SIL-P** sur 2 ans | ST-10 accepte les ORU^R01 | Contradiction avec A-8 → Q-61 |
| B.7.18 | Rapport des transactions HL7 en échec **et programme de relance** | File des exceptions (UI-23), sans relance | Relance à concevoir → Q-66 |
| **A.2.1** (et critère 3) | Recensement des **contacts**, temps d'exposition, alerte au **retour d'un contact** | Éclosions, parcours, alertes à l'admission des porteurs | **ST-17** : recherche de contacts |
| A.1.8 | Taux par **période financière** | Périodes calendaires | ST-17 (ou ST-08 ter) : calendrier financier en données du tenant (Q-68) |
| **B.2.4** | Exports **Excel** (obligatoire), Word, CSV et **PDF** | XLSX, DOCX, PPTX, CSV | **ST-08 bis** : PDF |
| B.1.16 | **Aide contextuelle** en français | Aides de champ | **MT-11** : aide contextuelle par écran |
| B.9.3, B.6.6, B.6.7 | Journaux **12 mois** en ligne puis **archives 5 ans** ; archivage avec historique ≥ 2 ans | Rétention MT-08 b | **MT-08 c** (déjà décidée, A-4) |
| B.10.10 | Renseignements personnels **chiffrés** : illisibles par les administrateurs de base | Identifiants chiffrés (ADR 0006) ; nom et date de naissance en clair | Portée à confirmer (Q-71) ; liée à Q-48 |
| B.1.6 | « Fonctionne en **mode client local** avec fonctionnalités complémentaires » | Application Web | Sens à confirmer (Q-63) |
| B.6.3 | SGBD : SQL Server 2022+ / Oracle 19+ si SQL Server | PostgreSQL 17 (B.6.2 respecté) | Acceptabilité → Q-62 |

### 3.2 Énoncés couverts par le logiciel livré (réponse « oui »)

Surveillance automatisée et règles adaptables (A.1.1, A.5, A.6 : ST-03, définitions versionnées et approuvées), programmes SPIN et
alertes visuelles (A.1.2.x : définitions du tenant, alertes ST-05), porteurs « tag » (A.4.2 : ST-05), taux et courbes (A.1.7.x, A.7.3,
A.7.4, B.2.1 : ST-08), dénominateurs (A.1.7.3 : ST-03 bis), multi-installations (B.1.2 : MT-03), administration autonome par le pilote
(B.1.12 : MT-07, MT-04, MT-05, MT-06), environnements de test et de formation (B.1.14, B.1.15 : tenants isolés), historique des
alertes (A.7.6), création d'alertes (A.7.7 : définitions), restriction des droits (B.8.2, B.8.7, B.8.8 : MT-07), journalisation et
traçabilité (B.9.1, B.9.2 : MT-05, audit), chiffrement en transit et au repos (B.10.5, B.10.11), gestion des incidents (B.10.13 à
B.10.15 : ST-12 a), propriété et extraction des données (B.6.5 : MT-09 a), consentement préalable à toute extraction (B.12.1), Loi 25
(B.14.1 : ADR 0006, MT-08, MT-09), français (B.1.1).

### 3.3 Énoncés organisationnels (réponse « oui » par engagement d'entreprise)

Formation et documentation (B.3, B.4), soutien en français et billets (B.13.5 à B.13.7), rustines et vulnérabilités (B.10.1, B.10.4,
B.10.7 à B.10.9, B.10.16, B.13.14 à B.13.17), certification (B.10.2 : **à vérifier pour l'entreprise**), plan de relève annuel
(B.12.3), chargé de projet (B.13.1), plan de projet (B.13.2), avis de maintenance (B.13.8), sauvegardes NetWorker (B.13.9), temps de
réponse de 2 secondes (B.13.11 : nos SLO de 150 à 500 ms), réseau (B.11), RITM et Service F (B.8.4).

### 3.4 Énoncés souhaitables (20)

À couvrir en priorité : A.1.3 (sites opératoires : expositions ST-03 bis), B.1.2 (multi-installations : livré), B.1.4 (mobile :
interfaces adaptatives de 390 px), B.1.11 (profil par rôle : MT-06 a), B.2.2 (comparaison de courbes), B.8.1 (SSO : ST-14).
En option chiffrée : A.4.3 (synchronisation bidirectionnelle avec l'admission), A.4.6, A.4.8, A.4.10 à A.4.13 (mortalité, durée,
réadmissions, complications, indicateurs personnalisables), A.7.5 (croisements), B.2.5 (ODBC), B.2.6, B.3.2, B.3.6, B.5.3, B.1.3.

### 3.5 Contradictions entre pièces

| Sujet | Pièce A | Pièce B | Question |
|---|---|---|---|
| Hébergement | A-16 : SaaS privilégié | **B.5.1 et B.6.1 obligatoires** : serveurs de l'organisme | Q-49 (reformulée) |
| Historique SIL-P | A-8 : aucun chargement hors admissions | **B.7.12 obligatoire** : SIL-P 2 ans | Q-61 |
| Formation | Bordereau feuille 1 : 3 / 20 / 2 | Feuille 2 : 3 / 22 / 2 | Q-67 |
| Heures de soutien | B.13.6 : 8 h à 17 h en semaine | Bordereau : 8 h à 20 h en semaine, 8 h à 16 h fins de semaine et fériés | Q-67 |

## 4. Travaux décidés

| Travail | Énoncés | Priorité |
|---|---|---|
| **ST-17** — recherche avancée et recherche de contacts (nosocomial / communautaire, contacts intrahospitaliers, alerte au retour d'un contact) | A.2.1, critère 3 (éliminatoire), critère 5 | 1 |
| **ST-14** — authentification AD/LDAP, fin de session par inactivité paramétrable, verrouillage | B.8.3, B.8.5, B.8.6, B.10.19, critère 6 | 2 |
| **ST-16** — séjour enrichi (médecin, spécialité, diagnostic, raison d'admission) ; taux par médecin et période financière | B.7.11, A.1.5, A.1.8, A.7.1, A.7.2 | 3 |
| **ST-15** — réception HL7 par MLLP | B.7.1 | 4 |
| **ST-08 bis** — export PDF | B.2.4, critère 6 | 5 |
| **MT-11** — aide contextuelle par écran | B.1.16, critère 5 | 6 |
| ST-13 bis, ST-07 c, MT-08 c (addenda 01) | A-15, A-10, A-4 ; B.9.3, B.6.6 | déjà planifiées |
| ADR 0024 → **accepté** : installation dédiée sur les serveurs de l'organisme | B.5.1, B.6.1, B.5.2 | fait |
