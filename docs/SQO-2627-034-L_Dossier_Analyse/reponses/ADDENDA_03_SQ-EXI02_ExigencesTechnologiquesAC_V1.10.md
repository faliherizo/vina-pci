# Gabarit de devis — Section des Exigences technologiques

**Actif clinique et site Web** · Date : 2025-08-14

> Document SQ-EXI02 (« SanteQc_Gabarit_Exigences_technologiquesAC_V1.10 ») déposé avec l'addenda 03 en réponse à la question 31
> (notre Q-50). C'est un **gabarit** de Santé Québec : ses encadrés d'aide à la rédaction (en retrait « Note du gabarit » ci-dessous)
> s'adressent aux rédacteurs de devis. Transcription fidèle du PDF
> [`ADDENDA 3 - SQ-EXI02_ExigencesTechnologiquesAC_V1.10.pdf`](ADDENDA%203%20-%20SQ-EXI02_ExigencesTechnologiquesAC_V1.10.pdf)
> (18 pages) ; les tableaux d'annexe présentés en images dans le PDF (classification, disponibilité) ne sont pas reproductibles et
> sont signalés. Analyse : [06_analyse_addenda_03.md](06_analyse_addenda_03.md), section 3.

## Table des matières

1. Objectif
2. Cadre de gouvernance
3. Gouvernance et cadre contractuel — 3.1 Propriété et droits d'auteur · 3.2 Certification · 3.3 Sortie de contrat
4. Infrastructure, hébergement et exploitation — 4.1 Hébergement et exploitation · 4.2 Rehaussement des infrastructures ·
   4.3 Géolocalisation · 4.4 Télécommunications · 4.5 Performance · 4.6 Environnements
5. Qualité de la solution — 5.1 Rehaussement des versions · 5.2 Authentification et accès · 5.3 Gestion de l'identification de
   l'usager (GIU) · 5.4 Tests d'intrusion
6. Sauvegarde, surveillance et journalisation — 6.1 Sauvegarde · 6.2 Surveillance · 6.3 SIEM
7. Service à la clientèle — 7.1 Support · 7.2 Niveaux de services · 7.3 Niveau de priorité des requêtes pour des incidents ·
   7.4 Temps de réponse et temps de résolution · 7.5 Procédure d'escalade · 7.6 Arrêts planifiés et non planifiés
- Annexe — Tableau de confidentialité pour la classification · Tableau guide de disponibilité selon la classification · Tableau de
  disponibilités annuel selon la classification · Tableau d'aide des options de sauvegarde en production · Liste des abréviations et
  acronymes

## 1. Objectif

Ce gabarit va servir à toutes personnes de Santé Québec qui a besoin de faire un devis. Cette partie concerne le volet exigences
technologique et va permettre de :

- S'assurer de l'uniformisation des documents, ce qui améliore l'image de Santé Québec ;
- S'assurer que chaque établissement possède les mêmes ententes avec les fournisseurs ;
- Se prémunir d'oublis lors des appels d'offres et empêcher de toujours recommencer à zéro.

## 2. Cadre de gouvernance

Les sources utilisées sont :

- Gouvernance : Vision de Santé Québec.
- Hébergement et exploitation : Règles du marché qui sont observées par les fournisseurs.
- Sécurité : Exigences du MCN, NIST et autres normes du marché.
- Support et soutien : ITIL.
- Gartner.
- Microsoft.
- COCD.
- Cadre normatif de sécurité de Santé Québec.

**Aide aux utilisateurs**

- Chaque section contient un texte générique qui peut être repris, modifié ou complété
- Des instructions et des conseils (encadrés) introduisent quelques sections pour en faciliter leur rédaction ou en préciser
  certaines attentes
- Ce gabarit répond aux actifs cliniques, administratifs et aux sites web, la pertinence des sections est à votre choix
- Ces encadrés doivent par la suite être supprimés pour alléger le document final

## 3. Gouvernance et cadre contractuel

### 3.1. Propriété et Droits d'auteur

> Note du gabarit :
> - Préciser le propriétaire (exemple, Santé Québec)
> - Préciser le gestionnaire (exemple, le Prestataire)
> - Confirmer et compléter au besoin le partage des rôles et des responsabilités proposés quant au code et aux données

Santé Québec devient le propriétaire du code dès le départ.

Le Prestataire doit remettre à Santé Québec une copie des codes et des mises à jour sous la forme de système de gestion de versions
(SVN) ou dans un logiciel de gestion de versions décentralisé (GiT).

Le Prestataire devra remettre un dictionnaire de modélisation à Santé Québec dans le but d'interpréter les données selon ses besoins.

Toutefois, le Prestataire demeure le gestionnaire de la solution et de son développement.

### 3.2. Certification

Une certification de la solution, effectuée par un organisme auditeur indépendant, doit être réalisée à la demande de Santé
Québec.¹

**Durée**

La durée de validité de toutes les certifications délivrées par le Bureau de certification est de cinq ans. Cependant, elles sont
renouvelables annuellement après évaluation du formulaire d'auto-déclaration démontrant le respect des engagements pris en regard à
la certification obtenue.

La certification est valide tant qu'il n'y a pas eu de changements, à l'application elle-même ou dans les systèmes informationnels
du secteur de la santé et des services sociaux.

**Coûts**

Les coûts liés à la certification sont assumés par les fournisseurs de produits et services technologiques. Ils ne sont pas
remboursables. Ils varient en fonction de la complexité du produit ou du service technologique et des objectifs d'interopérabilité
poursuivis avec les systèmes du secteur de la santé et des services sociaux.

En plus des coûts directs liés à la certification, les fournisseurs de produits et services technologiques doivent prévoir les frais
liés à la réalisation des travaux nécessaires pour mettre à niveau leur produit ou service technologique afin de répondre aux
exigences du SSSS.

¹ https://www.msss.gouv.qc.ca/professionnels/technologies-information/certification-produits-et-services-technologiques/

### 3.3. Sortie de contrat

Dans le cas d'une sortie de contrat, Santé Québec doit prendre les mesures nécessaires avec le prestataire de services 6 mois avant
la fin de contrat. L'exportation des données courantes et sauvegardées, incluant la journalisation vers une source d'hébergement au
choix de Santé Québec tout en respectant les standards du marché.

## 4. Infrastructure, hébergement et exploitation

### 4.1. Hébergement et Exploitation

> Note du gabarit :
> - Préciser la classification de l'actif (exemple, Protégé B Faible, Faible) fournie par l'équipe de sécurité lors de la
>   classification
> - Préciser la disponibilité annuelle (exemple, 99,8 %) à partir du tableau présenté en annexe et selon la classification obtenue

Le prestataire doit fournir une solution infonuagique (privée ou publique) à Santé Québec. De cet hébergement, le mode SaaS doit être
privilégié. La solution infonuagique doit répondre aux critères élevés d'hébergement du Ministère de la Cybersécurité et du Numérique
(MCN). Le site d'hébergement doit être accrédité et doit faire partie du centre d'acquisitions gouvernementales (CAG) du SCT² ;

- Toutes les données au repos doivent être chiffrées ;
- Les mises à jour et l'entretien de la solution sont de la responsabilité du prestataire de services ;
- Les dispositions pour atteindre les niveaux de disponibilité sont de la responsabilité du prestataire de services.

Les infrastructures et tous les logiciels ou composantes requis pour le fonctionnement sécuritaire de la solution conformément aux
exigences décrites dans le présent document sont fournies et hébergées au choix de Santé Québec, incluant notamment :

- L'infrastructure de fondation ;
- Le service de pare-feu ;
- Les environnements ;
- Les licences d'exploitation ;
- Les bases de données ;
- La sauvegarde et la récupération des données ;
- Le service de surveillance, infrastructure et applicatif ;
- La journalisation et les alertes ;
- La redondance et relève géographique ;
- Le lien Internet reliant le site infonuagique et la clientèle ;
- L'ensemble des droits et licences sans limites d'utilisateurs.

Conséquemment, il doit répondre aux exigences suivantes :

- La solution et l'ensemble des données doivent demeurer au Canada ;
- Les données doivent être chiffrées de bout en bout ;
- La maintenance et l'entretien des serveurs ne doivent pas interférer à la disponibilité et la performance de la solution, hors des
  périodes convenues ;
- La solution permet une exécution qui rencontre la classification (Protégé B, Modéré, Modéré) établie par Santé Québec, ce qui
  signifie une disponibilité annuelle de 99,95 %.

Le prestataire de services doit décrire l'architecture technologique qui doit supporter la solution et celle de l'intelligence
d'affaires ((BI) s'il y a lieu), par exemple, l'architecture détaillée incluant les schémas de flux et tous les aspects de sécurité.
Ces documents doivent être maintenus à jour advenant des modifications pendant toute la durée du contrat.

² https://www.quebec.ca/gouvernement/ministeres-organismes/centre-dacquisitions-gouvernementales

### 4.2. Rehaussement des infrastructures

Tout au long du contrat, le prestataire de services doit procéder au rehaussement de ses infrastructures pour répondre au niveau de
service demandé, basé sur les pratiques courantes et normes de l'industrie connues, notamment ITIL v4, NIST, ISO 27001.

### 4.3. Géolocalisation

La localisation des sites d'hébergement doit être prioritairement au Québec, sinon au Canada, comme décrite dans la mesure 05 des
12 exigences minimales de sécurité³ du MCN.

³ Lien Directive : Exigence 05 - Déterminer la localisation des données (MCN, 2022)

### 4.4. Télécommunications

> Note du gabarit : Il faut noter qu'il est ici question de liens de connectivité

- Le prestataire doit offrir un site offrant minimalement une disponibilité de 99,95 % ;
- Le transport des données et des fichiers doit être chiffré ;
- Les technologies de connexions doivent être sécuritaires, préférablement chiffrées ;
- Le Réseau gouvernemental de télécommunication (RGT) doit être utilisé comme réseau fédérateur, sauf pour les accès citoyens ;
- L'accès à la gestion du site par les administrateurs doit être restreint et sécurisé, par exemple par un VPN.

### 4.5. Performance

Il est de la responsabilité du prestataire de livrer un site performant qui fournit un temps/réponse établi entre Santé Québec et le
prestataire. Par conséquent, des seuils seront paramétrés de sorte qu'ils envoient des alertes au prestataire s'ils sont atteints.

Un outil de surveillance doit être activé pour analyser les performances du site (KPI), autant par un PC que par un appareil mobile,
afin de s'assurer plus particulièrement le temps/réponse des pages au niveau du chargement et du traitement. Il faut également
s'assurer que les tâches d'interactions venant de plusieurs sources répondent instantanément au demandeur pour les besoins du
patient.

Les API nécessaires devront répondre en millisecondes ne dépassant pas 500 ms.

Le chargement de la page d'accueil ne doit pas dépasser 2,8 secondes. La réponse au temps de traitement des interfaces ne doit pas
dépasser 4,2 secondes.

Les mises à jour ou les nouveaux déploiements doivent respecter ces mesures sans les modifier.

### 4.6. Environnements

Le prestataire doit offrir des espaces infonuagiques dédiés à Santé Québec pour ces environnements suivants :

**Développement :** Chaque changement dans la solution doit être d'abord créé dans l'environnement de développement et s'assurer que
ces changements n'altèreront pas les autres fonctions ou la performance de la solution. Une fois complétée, la nouvelle version sera
envoyée dans l'environnement de tests pour continuer la validation et la viabilité du changement ou de l'ajout.

Tout nouveau développement devra être approuvé par Santé Québec avant de poursuivre les étapes tests, préproduction ou production.

**TESTS :** Dans l'environnement de test, il devrait se trouver minimalement des tests unitaires, d'intégration et les tests
d'assurance qualité.

**Préproduction :** La préproduction doit avoir une architecture identique à la production. Elle permet de valider les nouvelles
versions de l'application sans impacter les environnements de production.

Il est à noter que la formation pourrait être disponible dans l'environnement de tests ou de préproduction.

**Production :** La production est l'interface qui est en interaction avec la clientèle, alors cet environnement ne doit pas faire
l'objet d'arrêt de service aux heures d'affluence.

## 5. Qualité de la solution

### 5.1. Rehaussement des versions

Le prestataire de services doit décrire le processus de rehaussement des versions qu'il entend mettre en œuvre.

Ce processus doit, entre autres, respecter les cibles suivantes :

- Minimiser le temps de non-disponibilité du système, le cas échéant ;
- Être exécuté pendant la période de maintenance planifiée par les deux parties, en dehors des heures normales d'affaires ;
- Établir une plage de maintenance pour les interventions non planifiées ;
- Respecter les périodes d'utilisation intensive ;
- Dois comprendre en tout temps un plan de retour en arrière en cas d'anomalie.

Le prestataire de services doit publier un registre des changements avec chaque version déployée et met à jour toute la
documentation pertinente en conformité avec les changements induits (aide en ligne, guides d'utilisation, guides de formation, etc.).

### 5.2. Authentification et accès

> Note du gabarit : Utiliser systématique des comptes utilisateurs provenant de l'annuaire Santé Québec (Entra ID) afin d'éviter la
> création de comptes depuis l'environnement et la base de données du prestataire.

Le prestataire doit prendre les mesures nécessaires pour permettre aux utilisateurs, administrateurs et gestionnaires du Site
d'utiliser leurs comptes utilisateurs de l'annuaire Santé Québec. Les accès seront gérés par la solution GIA en adéquation avec
Entra ID de Santé Québec.

### 5.3. Gestion de l'identification de l'usager (GIU)

Le prestataire doit respecter le cadre normatif de la gestion de l'identification de l'usager GIU⁴, présenté en annexe à la Circulaire
2024-026 des Normes et pratiques de gestion de Santé Québec.

⁴ https://g26.pub.msss.rtss.qc.ca/Formulaires/Circulaire/ConsCirculaire.aspx?enc=VEn71IJCu6w=

### 5.4. Tests d'intrusion

> Note du gabarit :
> - Il faut noter que les tests d'intrusion sont principalement réalisés par le COCD.
> - Détailler davantage cette section, si le COCD n'est pas responsable des tests d'intrusion.

Des tests d'intrusion doivent être effectués à la première mise en production et à chaque mise à jour de la solution. Le rapport des
résultats obtenus doit être partagé avec Santé Québec.

## 6. Sauvegarde, surveillance et journalisation

### 6.1. Sauvegarde

> Note du gabarit :
> - Préciser la fréquence et la rétention pour chaque énoncé à partir du tableau d'aide proposé en annexe.
> - Il faut noter que la sauvegarde des données doit suivre la sensibilité des données et le RPO.

Toutes les sauvegardes doivent être chiffrées de bout en bout.

L'exercice de restauration et de validation de la qualité des sauvegardes doit être appliqué au moins deux fois par année.

**Application**

- Une sauvegarde de l'interface applicative doit être effectuée quotidiennement et doit être conservée pour une durée de 7 jours ;
- Une sauvegarde hebdomadaire doit être faite la dernière journée et doit être conservée pour une durée de 90 jours ;

**Données**

- Une sauvegarde des données doit être effectuée quotidiennement et doit être conservée pour une durée de 15 jours ;
- Une sauvegarde hebdomadaire doit être faite la dernière journée et doit être conservée pour une durée de 90 jours ;
- Une sauvegarde de type archive doit être effectuée tous les 90 jours et doit être conservée pour une durée de 5 ans.

**Journalisation**

- Une sauvegarde quotidienne ;
- Taux de rétention de 90 jours.

### 6.2. Surveillance

La solution doit disposer d'outils de surveillance des performances et le prestataire de services doit produire des rapports
périodiques à la demande de Santé Québec portant sur la qualité de service et la gestion de la capacité. Le prestataire de services
doit déposer un modèle de rapport et le détail de sa stratégie de surveillance.

Le prestataire de services dispose d'un mécanisme de notifications et d'escalade des alertes sur le dépassement des seuils
acceptables des différents indicateurs de service et de performance. Les seuils seront définis conjointement entre Santé Québec et le
prestataire de services lors du déploiement de la solution.

### 6.3. SIEM

Toute journalisation doit être envoyée dans un SIEM et doit être paramétrée pour les besoins de Santé Québec.

Le résultat dans le SIEM doit être analysé afin de s'assurer de la bonne santé de la solution. Une fois les seuils établis, lorsqu'ils
sont dépassés, les alertes doivent être envoyées au prestataire afin de résoudre le problème.

## 7. Service à la clientèle

> Note du gabarit :
> - Les propositions ci-dessous peuvent être modifiées selon votre standard.
> - Les propositions ci-dessous reflètent celles du centre de services du siège social de Santé Québec.

### 7.1. Support

- Les heures normales d'affaires sont entre 8 h et 17 h du lundi au vendredi ;
- Un processus doit être établi entre le prestataire et Santé Québec afin de répondre aux urgences en dehors de ces heures
  d'affaires.

### 7.2. Niveaux de services

Le support de la solution s'effectue selon 3 niveaux.

- Le niveau 1 est assuré par le centre de services de l'établissement. Le répondant solutionne directement l'incident avec
  l'appelant. S'il n'arrive pas à solutionner l'incident dans le temps alloué, l'incident sera envoyé au niveau 2 ;
- Le soutien de niveau 2 ; l'appel est escaladé aux experts de Santé Québec qui assurent les services ;
- Le soutien de niveau 3 est assuré par le prestataire de services. Si les experts du niveau 2 échouent à résoudre l'incident, les
  développeurs, ingénieurs ou autres spécialistes de la solution devront prendre le relais pour résoudre le problème.

### 7.3. Niveau de priorité des requêtes pour des incidents

> Note du gabarit :
> - Ces définitions sont à titre indicatif, elles proviennent de la méthode ITIL. Elles seront remplacées par les niveaux de
>   priorités du centre de services du siège social de Santé Québec.
> - Une référence sera mise à votre disposition quand les priorités du centre de services seront publiées.

Un niveau de priorité est assigné à chacune des requêtes de soutien reçues par le prestataire de services. L'assignation du niveau de
priorité se fait conjointement par le prestataire de services et Santé Québec en tenant compte de la sévérité et de l'impact sur les
opérations. Si Santé Québec se trouve en désaccord avec la priorité assignée, il doit en référer immédiatement au prestataire de
services selon la procédure d'escalade. Les niveaux de priorité sont définis comme suit :

- **Priorité de niveau 1 :** Il s'agit d'une interruption complète d'un service pour un incident rapporté sur l'environnement de
  production faisant en sorte que la solution dans son ensemble, ou qu'une ou des fonctions critiques de la solution, sont (a) non
  opérationnelles ou (b) opèrent d'une manière qui peut compromettre l'intégrité des données de production ou (c) opèrent d'une
  manière qui peut compromettre la sécurité des soins aux patients.
- **Priorité de niveau 2 :** Il s'agit d'une interruption partielle d'un service pour un incident rapporté sur l'environnement de
  production faisant en sorte qu'une ou des fonctions non critiques du système sont (a) non opérationnelles et (b) opèrent d'une
  manière qui peut compromettre l'intégrité des données de production ou cause de sérieux inconvénients à l'établissement.
- **Priorité de niveau 3 :** Il s'agit d'un événement qui provoque la perte minime d'un service pour un incident rapporté sur
  l'environnement de production faisant en sorte qu'une ou des fonctions de la solution sont (a) non opérationnelles ou opèrent
  d'une manière non conforme aux spécifications ou à la documentation et (b) pour lequel il existe une procédure de contournement
  manuel, acceptable pour l'établissement, pendant le temps de résolution.
- **Priorité de niveau 4 :** Un incident rapporté sur un environnement autre que production, demande d'information ou demande de
  changement.
- **Priorité de niveau 5 :** Déficience de bas niveau impliquant des demandes de fonctionnalités, des améliorations de la
  convivialité ou un retour d'information général susceptible d'améliorer le produit ou le service à long terme.

### 7.4. Temps de réponse et temps de résolution

> Note du gabarit : Le tableau ci-dessous est dans le cas d'appel téléphonique pour les incidents. Dans le cas de demande par
> courriel ou par le service client de billetterie, le temps/réponse sera plus long.

Le prestataire de services s'engage à offrir le service de soutien téléphonique dans un temps inférieur ou égal à :

Pour les incidents des utilisateurs :

| Priorité | Temps de réponse — lundi au vendredi, selon les HNA | Temps de réponse — en dehors de ces heures | Temps de résolution — lundi au vendredi, selon les HNA | Temps de résolution — en dehors de ces heures |
|---|---|---|---|---|
| 1 | 10 minutes | Selon le plan d'urgence établi | 2 heures | Selon le plan d'urgence établi |
| 2 | 15 minutes | Selon le plan d'urgence établi | 4 heures | Selon le plan d'urgence établi |
| 3 | 1 heure | N/A | 1 jour | N/A |
| 4 | 4 heures | N/A | 3 jours | N/A |

### 7.5. Procédure d'escalade

Le prestataire de services doit fournir une procédure d'escalade téléphonique. Cette procédure est disponible pour Santé Québec et
ses partenaires. Si le prestataire de services est dans l'incapacité d'établir la cause du problème et/ou de déterminer la durée
nécessaire pour le régler, il doit immédiatement en informer Santé Québec qui peut alors avoir recours à la procédure d'escalade.

Ce livrable doit être approuvé par Santé Québec selon les modalités d'approbation des biens livrables.

### 7.6. Arrêts planifiés et non planifiés

> Note du gabarit :
> - Il faut noter que cette section ne couvre pas les « incidents ».
> - Les « arrêts planifiés » concernent des périodes convenues pour de la maintenance et des correctifs prévisibles, notamment les
>   rustines, etc.
> - Les « arrêts non planifiés » concernent des correctifs, préalablement approuvés au comité de changement (CAB) et devant être
>   déployés en dehors des périodes planifiées.

- Les arrêts planifiés doivent être convenus avec Santé Québec, en dehors des heures normales d'affaires, soit après 17 h et avant
  8 h le lendemain matin. Un arrêt planifié est convenu pour des maintenances, des rustines ou des corrections prévisibles.
- Les arrêts non planifiés devront être annoncés aux administrateurs du site au moins 7 jours à l'avance. Un arrêt non planifié sert
  à déployer des corrections ou des mises à jour à la suite d'une demande de changement.
- Tous les arrêts de service devront figurer sur le site, en bandeau au moins 24 heures à l'avance.

## Annexe

### Tableau de confidentialité pour la classification

*Tableau présenté en image dans le PDF, non reproduit.* Source citée : grille de confidentialité du MCN —
https://www.cyber.gouv.qc.ca/publications/MCN-AN_2024-05.pdf

### Tableau guide de disponibilité selon la classification

Colonnes : Très faible · Faible · Modéré · Élevé-très élevé. *Contenu présenté en image dans le PDF, non reproduit.* Source citée :
MSSS-GUI04 — Guide de catégorisation de l'information.

### Tableau de disponibilités annuel selon la classification

*Tableau présenté en image dans le PDF, non reproduit.*

### Tableau d'aide des options de sauvegarde en production (les autres environnements varient beaucoup)

| | Fréquence | Plage horaire | Durée rétention | Archivage |
|---|---|---|---|---|
| Application | Quotidienne | 20 h-6 h | 7-15 jours | |
| | Hebdomadaire | 20 h-6 h | 90 jours | |
| | 90 jours | | | 2 ans |
| Données | Quotidienne | 21 h-6 h | 7-15 jours | |
| | Hebdomadaire | 21 h-6 h | 60 jours | |
| | Mensuelle | 21 h-6 h | | 5 à 10 ans selon l'actif |

### Liste des abréviations et acronymes

Document source : SanteQc_Gabarit_Exigences_technologiquesAC_V1.10 (Gabarit de devis). Date du document source : 2025-08-14. Ce
document recense les abréviations et acronymes présents dans le gabarit des exigences technologiques pour les actifs cliniques et
sites Web.

**1. Organismes et Normes**

| Acronyme | Définition complète | Contexte / Usage dans le document |
|---|---|---|
| MCN | Ministère de la Cybersécurité et du Numérique | Référence pour les critères d'hébergement et les 12 exigences minimales de sécurité. |
| CAG | Centre d'acquisitions gouvernementales | Le site d'hébergement doit faire partie du CAG (entité provinciale) tel qu'exigé par le MCN. |
| SSSS | Secteur de la santé et des services sociaux | Mentionné dans le contexte de la mise à niveau pour répondre aux exigences du SSSS. |
| COCD | Centre Opérationnel de Cyberdéfense | Mentionné comme source de gouvernance et responsable principal des tests d'intrusion. |
| NIST | National Institute of Standards and Technology | Cité comme source pour les exigences de sécurité et normes de rehaussement. |
| ISO | International Organization for Standardization | Référence à la norme ISO 27001 pour le rehaussement des infrastructures. |
| ITIL | Information Technology Infrastructure Library | Référence pour le support, le soutien (v4) et la définition des niveaux de priorité. |

**2. Infrastructure et Technologies**

| Acronyme | Définition complète | Contexte / Usage dans le document |
|---|---|---|
| SaaS | Software as a Service (Logiciel en tant que service) | Mode d'hébergement à privilégier. |
| RGT | Réseau gouvernemental de télécommunication | Doit être utilisé comme réseau fédérateur (sauf accès citoyens). |
| VPN | Virtual Private Network (Réseau privé virtuel) | Requis pour sécuriser l'accès à la gestion du site par les administrateurs. |
| SVN | Subversion | Cité comme format possible pour la remise des codes sources. |
| GiT | Git (Logiciel de gestion de versions décentralisé) | Cité comme format possible pour la remise des codes sources. |
| BI | Business Intelligence (Intelligence d'affaires) | Mentionné pour l'architecture technologique qui doit supporter la solution. |
| Entra ID | Microsoft Entra ID | Annuaire de Santé Québec utilisé pour l'authentification (anciennement Azure AD). |
| SIEM | Security Information and Event Management | Système où toute journalisation doit être envoyée pour analyse. |
| API | Application Programming Interface | Les interfaces nécessaires doivent répondre en moins de 500 ms. |

**3. Opérations et Gestion de Service**

| Acronyme | Définition complète | Contexte / Usage dans le document |
|---|---|---|
| GIU | Gestion de l'identification de l'usager | Fait référence au cadre normatif (Circulaire 2024-026). |
| HNA | Heures Normales d'Affaires | Utilisé dans le tableau des temps de réponse (définies comme 8 h à 17 h, lundi au vendredi). |
| CAB | Change Advisory Board (Comité de changement) | Instance qui approuve les correctifs pour les arrêts non planifiés. |
| RPO | Recovery Point Objective (Objectif de point de récupération) | La sauvegarde des données doit suivre la sensibilité et le RPO. |
| KPI | Key Performance Indicator (Indicateur clé de performance) | Outil de surveillance pour analyser les performances du site. |
| PC | Personal Computer | Mentionné pour les tests de performance (affichage PC vs mobile). |
