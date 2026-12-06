# Questionnaire — accès aux données et dépendances externes — SQO-2627-034-L

> Envoi prévu **avant le 14 décembre 2026** à la gestionnaire du dossier (Régie 1.03.01 : citer le numéro et le titre de l'appel
> d'offres). État au **5 décembre 2026**, après l'addenda 03.
> Chaque question est **fermée** : elle propose une solution et dit ce que nous retiendrons **sans réponse**. Les références suivent la
> [convention du dossier](../01_analyse/03_validation_appel_offres.md) : `B.x.y` grille technique, `A.x.y` grille fonctionnelle,
> `CT-x.y` contrat, `C-n` réponse d'un addenda, `Q-n` notre [registre](01_questions_ouvertes.md).
> Les questions marquées ★ conditionnent la conformité ou l'architecture.

## 1. B.2.5 — Lien ODBC sur la base de données

**Exigence (souhaitable, évaluée au dépôt).** B.2.5 : « La SOLUTION permet de configurer aisément un lien ODBC à partir d'un fichier
Excel ou autres sur la base de données, et ce afin d'extraire des données directement à partir des tables. »

**Pourquoi nous ne recommandons pas un lien ODBC direct.** Une connexion ODBC lit les tables sans passer par l'application. Elle
contourne donc les protections que d'autres exigences, obligatoires, imposent :

| Exigence obligatoire | Ce qu'elle impose | Ce qu'un lien ODBC direct ferait |
|---|---|---|
| **B.10.10** (et réponse C-63 : nom et NAM) | Les renseignements personnels sont chiffrés ; le personnel technique et les administrateurs de base de données ne peuvent ni les lire ni les déchiffrer. | Le nom et le NAM sont chiffrés en base (clé par organisation) : l'ODBC ne lirait que des valeurs illisibles, ou il faudrait **déchiffrer dans la base**, ce que B.10.10 interdit. |
| **B.9.1**, **B.10.14** | Toute activité d'accès, de lecture, de modification ou de destruction est identifiée sans équivoque ; les activités de sécurité sont enregistrées et revues. | Une requête SQL échappe au **journal des consultations** de la solution (qui a consulté quel dossier, quand, pourquoi). |
| **B.10.11** | Communication chiffrée entre le poste et le serveur. | Il faudrait ouvrir le port du SGBD aux postes de travail (pilote ODBC, TLS, comptes de base) : surface d'attaque nouvelle, hors du serveur web. |
| **CT-10.15** (protection et destruction des renseignements) | Les accès sont limités au besoin et traçables jusqu'à la destruction. | Des copies non tracées se constituent dans des classeurs Excel hors de la solution. |
| Isolation des organisations ([ADR 0004](../../adr/0004-multi-locataire-base-partagee-rls.md)) et autorisations par rôle (B.8) | Chaque requête est filtrée par l'organisation et les permissions de la personne. | Le compte ODBC porterait des droits SQL, pas ceux du rôle de la personne ; la portée par installation et le masquage des identifiants ne s'appliqueraient pas. |

**Ce que nous proposons à la place** ([ADR 0049](../../adr/0049-extraction-excel-par-api-plutot-qu-odbc.md)) : la même facilité
pour l'utilisateur (« Données → À partir du Web » dans Excel, Power BI ou tout outil qui lit un flux), sans affaiblir la sécurité.

1. **Flux d'extraction de la solution, lisible par Excel (Power Query) et Power BI.** Tables à plat, une ligne par cas, exposition,
   portage, séjour ou taux, au format CSV ou JSON, paginées. L'accès passe par une **clé d'extraction personnelle** : créée par la
   personne dans la solution, limitée à ses propres permissions et à son organisation, d'une durée de validité bornée, révocable, et
   chaque lecture est **journalisée**. Par défaut, les données sont **dé-identifiées** (aucun nom, NAM ni numéro de dossier) ; une
   extraction nominative exige une permission distincte, comme le démasquage d'un identifiant.
2. **Exports Excel et CSV** déjà livrés (B.2.4) depuis chaque rapport et liste, pour une extraction ponctuelle sans configuration.
3. **En option, après adjudication** : un **entrepôt de rapport dé-identifié**, répliqué chaque nuit dans une base séparée, ouvert en
   ODBC en lecture seule. Aucun renseignement personnel, aucun accès à la base de production.

| N° | Question | Sans réponse, nous retenons |
|---|---|---|
| Q-95 ★ | Acceptez-vous que **B.2.5** soit satisfaite par un **flux d'extraction lisible par Excel (Power Query) et Power BI**, authentifié par une clé personnelle révocable et journalisée, plutôt que par un lien ODBC direct sur les tables, pour les motifs de **B.10.10**, **B.9.1** et **B.10.11** ci-dessus ? Sinon, B.2.5 sera-t-elle notée non conforme ? | Le flux d'extraction (options 1 et 2) ; la réponse B.2.5 explique pourquoi l'ODBC direct n'est pas offert. |
| Q-96 | Si un accès de type ODBC reste **attendu**, à quelles données doit-il donner accès : **agrégats** seulement (taux, dénombrements), données **dé-identifiées** par cas, ou données **nominatives** ? Avec quels outils (Excel, Power BI, SAS, autre), pour quels rôles, à quelle fréquence de mise à jour (temps réel, quotidienne) ? | L'entrepôt dé-identifié de l'option 3, offert en option chiffrée après adjudication, mis à jour chaque nuit. |
| Q-97 | Les postes de l'organisme autorisent-ils Power Query « À partir du Web » vers un service HTTPS externe (mandataire, inspection TLS, Q-20), et Power BI passe-t-il par une **passerelle de données** de l'organisme ? | Accès direct en HTTPS (port 443) depuis les postes ; la passerelle Power BI est hors de notre périmètre. |

## 2. B.7.3 et A.1.2 — Interface SI-SPIN avec l'INSPQ

**Ce qui est répondu.** Réponse C-43 (addenda 03, nos Q-51 et Q-07) : SI-SPIN ne passe **pas** par ESV2 ; l'interface se réalise
**avec l'INSPQ**. Notre canal provisoire ([ADR 0022](../../adr/0022-canal-si-spin-provisoire.md)) envoie un message HL7 v2.5
`ORU^R01` en HTTPS et lit l'accusé `MSA`. En attendant l'INSPQ, il est démontré contre un **simulateur SI-SPIN** livré avec la
solution (projet `simulateurs/`).

| N° | Question | Sans réponse, nous retenons |
|---|---|---|
| Q-98 ★ | Pouvez-vous nous mettre en relation avec l'**INSPQ** (répondant technique SI-SPIN) avant l'adjudication, ou faut-il prévoir cette prise de contact au **démarrage de la phase 1** ? | Prise de contact au démarrage ; le canal reste configurable et désactivé tant que l'INSPQ n'a pas validé le format. |
| Q-99 ★ | Pour démontrer B.7.3 (« transfert automatisé … éprouvé »), une démonstration contre un **simulateur** reproduisant le format convenu, puis une validation dans l'**environnement d'essai de l'INSPQ** (B.7.20) avant la production, est-elle acceptée ? | Démonstration contre le simulateur au dépôt ; essai INSPQ en phase 1. |
| Q-100 | Si l'INSPQ impose un autre **format** (CDA, fichier, formulaire web) ou **transport** (SFTP, MLLP, service web authentifié par certificat client), ce changement relève-t-il d'un **addenda au contrat** (B.7.27 : contrepartie aux frais de Santé Québec) ? | Un seul adaptateur à réécrire (port `CanalTransmission`) ; changement de format inclus au prix si l'INSPQ le communique en phase 1. |

## 3. B.7.13, B.7.26 et réponse C-52 — Interfaces souhaitables de la phase 2 (GIC, Renal insight, Medurge)

**Ce qui est répondu.** Réponse C-52 (notre Q-60) : interfaces **valorisées**, réalisées en **phase 2**. Réponse C-79 (Q-37) : les
interventions et la dialyse viendront des **systèmes existants**. La solution reçoit déjà le HL7 v2 en MLLP (B.7.1) ; nous proposons
de recevoir les actes par le segment standard **`PR1`** (procédures), au travers de l'engin d'interface (B.7.16).

| N° | Question | Sans réponse, nous retenons |
|---|---|---|
| Q-101 | **GIC** (bloc opératoire) : quels messages l'engin d'interface peut-il produire pour une intervention réalisée (`ADT^A08` ou `BAR^P12` avec segment `PR1`, `SIU^S12`, fichier) ? Quels champs sont disponibles : code d'intervention (nomenclature), date et heure, durée, chirurgien, classe de plaie, score ASA ? | `BAR^P12` HL7 v2.5 avec `PR1` (code, date, chirurgien), rattaché au séjour par le numéro de visite ; exposition « intervention » créée automatiquement. |
| Q-102 | **Renal insight** (hémodialyse) : les séances sont-elles transmissibles une par une (HL7 `PR1`, fichier quotidien), et qu'est-ce qui identifie le patient (NAM, numéro de dossier de quelle installation) ? | Une séance = un `PR1` dans un `BAR^P12`, patient identifié par le NAM ; exposition « dialyse ». |
| Q-103 | **Medurge** (urgences) : les visites à l'urgence parviennent-elles déjà dans le flux ADT consolidé d'eClinibase (`ADT^A04`, Q-87), ou par un flux propre ? | Flux ADT consolidé (`A04` à `A03`), aucune interface Medurge distincte. |

## 4. Réponse C-28 (addenda 02) et B.7.13 — Reprise du système maison « Service de protection des infections »

**Ce qui reste sans réponse.** Q-85 : les colonnes du CSV ne sont pas connues. Nous proposons d'inverser la démarche : nous
fournissons un **gabarit de reprise** (une feuille par nature de donnée : portages, cas, éclosions, précautions), et la solution
accepte aussi une **description des colonnes** saisie par le pilote, comme pour le CSV des admissions (ST-29), sans programmation.

| N° | Question | Sans réponse, nous retenons |
|---|---|---|
| Q-104 ★ | Acceptez-vous que la reprise du système maison se fasse à partir d'un **gabarit CSV** que nous fournissons (colonnes nommées, valeurs codées selon vos listes), ou d'une **description des colonnes** saisie dans la solution par le pilote, avec un rapport des lignes rejetées et une reprise relançable (B.7.18) ? | Gabarit CSV publié avec la solution et description des colonnes configurable ; chargement des **portages** d'abord (alerte à l'admission, ST-28). |
| Q-105 | Quelle **profondeur** d'historique reprendre (2 ans comme l'ADT, B.7.11, ou tout l'historique des porteurs), et la reprise est-elle une **condition d'acceptation** de la phase 1 (réponse C-30) ? | Portages actifs et levés depuis 2 ans ; condition d'acceptation de la phase 1 seulement pour les portages actifs. |
| Q-108 | Le système maison peut-il exporter la **liaison des cas à chaque éclosion** (numéro de l'éclosion, patient, programme, date de début du cas) ? | Liaison non reprise en phase 1 : une éclosion reprise ouverte reçoit ses cas par le rattachement ordinaire ; une éclosion clôturée garde son périmètre, sa période et ses mesures (ST-50). |
| Q-109 | Le **numéro** d'éclosion du système maison doit-il être conservé tel quel, ou préfixé pour le distinguer des numéros attribués ensuite dans la plateforme ? | Numéro conservé tel quel ; un numéro déjà pris par une autre éclosion rejette la ligne, sans renumérotation (ST-50). |
| Q-110 | À la bascule, le système maison est-il **gelé** (aucune éclosion clôturée après l'extraction du fichier) ? | Gel supposé ; une relance ne met jamais à jour une éclosion déjà reprise (doublon) : une clôture postérieure se saisit dans la plateforme (ST-50). |

## 5. B.7.20 — Environnements d'essai et simulateurs

| N° | Question | Sans réponse, nous retenons |
|---|---|---|
| Q-106 | Pour chaque interface (eClinibase, SIL-P, GIC, Renal insight, SI-SPIN), un **environnement d'essai** de l'engin d'interface sera-t-il disponible dès la phase 1, avec des **messages d'exemple** anonymisés ? | Essais d'abord contre nos **simulateurs** (projet `simulateurs/`, messages fictifs), puis dans votre environnement d'essai quand il sera ouvert. |

## Suivi
- À la réception d'une réponse : marquer la question « répondue » dans le [registre](01_questions_ouvertes.md), remplacer l'hypothèse
  dans la fiche de story, ouvrir une story de correction si le code doit changer, et mettre à jour la grille d'exigences.
- Stories liées : [ST-43](../05_stories/ST-43/01_story_et_analyse.md) (ce questionnaire), ST-44 (simulateurs), ST-45 (extraction pour
  Excel et Power BI), ST-46 (actes reçus par interface), ST-47 (reprise du système maison).
