# Analyse de l'addenda 02 (30 novembre 2026) — réponses de Santé Québec Outaouais

> Source : [ADDENDA_02_REPONSES_AUX_QUESTIONS_SQO-2627-034-L.md](ADDENDA_02_REPONSES_AUX_QUESTIONS_SQO-2627-034-L.md) (PDF joint).
> L'addenda **a préséance** sur les documents initiaux et sur l'addenda 01 en cas de contradiction. Un troisième addenda est annoncé.
> Notation : **B-n** = réponse n de l'addenda 02 (numérotation de l'organisme, questions 18 à 30) ; **A-n** = addenda 01 ;
> **Q-n** = notre [registre des questions](../06_questions_client/01_questions_ouvertes.md).

## 1. Ce qui change

| Changement | Effet |
|---|---|
| **Dépôt reporté au 22 décembre 2026, 10 h** (au lieu du 7 décembre) | Calendrier de l'offre, gel de l'offre, fenêtre des tirs lourds ; [décisions en attente](../../decisions-en-attente.md) mises à jour. |
| **B-27 : historique des admissions fourni en CSV** (2 ans, Clinibase, Clinibase CI, SICHELD, depuis eClinibase) | **Modifie la solution.** Le lot de migration (ST-10, ADR 0023) n'accepte que des messages HL7 ; l'ADR prévoyait une conversion hors plateforme. Nouvelle story **ST-29** : chargement d'un CSV d'admissions avec description des colonnes par le tenant, converti dans la plateforme en messages ADT rejoués par la réception courante (ADR 0023 révisé). |
| **B-28 : données du système maison « Service de protection des infections » fournies en CSV** | **Contredit A-8** (« aucun chargement pour les autres ») : B-28 a préséance. La reprise du système maison redevient attendue ; son contenu (cas, portages, éclosions ?), ses colonnes et ses volumes ne sont pas décrits → **Q-85**. Le mécanisme de ST-29 (CSV décrit par le tenant) sera étendu aux données PCI dès que les colonnes seront connues. |
| **B-22 : flux d'admission consolidé sous eClinibase, ou distinct, « à votre convenance »** ; systèmes spécialisés en flux distincts | **Modifie la solution.** Un connecteur est rattaché à **une** installation (`ParametresConnecteur.installation`) : un flux consolidé, ou une instance qui dessert plusieurs installations (Clinibase CI, SICHELD pour les CHSLD), ne se reçoit pas. Nouvelle story **ST-30** : installation déterminée **par message** (code d'établissement HL7 `PV1-3.4`), par une table de correspondance du tenant ; l'installation du connecteur reste la valeur par défaut. |
| **B-21 : interfaces d'admission d'abord** (hôpitaux, CHSLD, MDAA), systèmes spécialisés plus tard | Plan de déploiement : la phase 1 livre ADT et ORU (ST-01, ST-01 bis, ST-15) ; pharmacie, imagerie, chirurgie en lots ultérieurs. Aucun code ; confirme l'ordre des stories et la non-obligation de Q-60 en phase 1. |
| **B-26 : infonuagique conforme aux orientations de Santé Québec, sinon infrastructure interne** | Répond à Q-49 : les deux modes sont recevables. Offre : installation dédiée chez l'organisme (ADR 0010, pile conteneurisée) **ou** SaaS hébergé au Québec. Aucun code. |
| **B-23 : ressource disponible à distance ou sur place**, pas de présence systématique | Plan de soutien à l'implantation ; aucun code. |
| **B-29, B-30 : validation de 30 jours et fin de phase** | Les scénarios de validation suivent la grille de conformité : notre inventaire par exigence (BDD, E2E) sert de base au plan d'essais. Une phase est payée quand interfaces, **chargement des données**, formation et fonctionnement sont acceptés : ST-29 conditionne le paiement de la phase 1. |
| **B-18 : politiques de gouvernance** — réponse limitée à une adresse incomplète (« https//cisss-outaouais.gouv.qc.ca ») | Q-11 reste partielle ; le calendrier de conservation demeure une donnée du tenant (MT-08 c) ; relance Q-53. |
| **B-24, B-25 : pas de grille détaillée ; la démonstration n'est pas pondérée** | Préparer la réponse aux critères 3, 4 et 5 sur leurs éléments écrits ; la démonstration montre la conformité (script de démonstration aligné sur la grille). |
| **B-19, B-20 : procédure des questions ; aucune enveloppe budgétaire** | Aucun effet sur la solution. |

## 2. Correspondance avec notre registre

| Addenda 02 | Notre question | Statut |
|---|---|---|
| B-18 | Q-11 (texte identique), Q-53 | Q-11 toujours partielle (adresse incomplète) ; Q-53 relancée |
| B-21 | Q-45, Q-57 | Partiellement répondues : ordre des interfaces connu, dates non |
| B-22 | Q-32 (partiel) | Partiellement répondue : flux consolidé ou distinct au choix ; versions, types de messages et transport toujours inconnus (Q-32, Q-51) |
| B-26 | Q-14, Q-49 | Q-49 répondue (les deux modes) ; Q-14 partielle (hébergeurs et régions conformes aux orientations de Santé Québec) |
| B-27 | Q-05, **Q-52** | **Q-52 répondue sur le format (CSV)** ; volumes toujours inconnus (Q-56) |
| B-28 | **Q-36** | **Rouverte** : reprise du système maison attendue (contredit A-8) ; contenu et colonnes → Q-85 |
| B-29 | Q-45, Q-57 | Partiellement répondue : critères d'acceptation = grille de conformité |
| B-30 | — | Répondue : fin de phase = livrables acceptés, chargement des données compris |

## 3. Nouvelles questions

| ID | Question | Lien |
|---|---|---|
| **Q-85** | Pour le système maison (B-28) : quelles données seront fournies (cas, portages, éclosions, résultats, notes ?), sur quelle profondeur, et pouvez-vous transmettre la **description des colonnes** (nom, type, valeurs codées) d'un CSV d'essai, même fictif ? La reprise est-elle une condition d'acceptation de la phase 1 ? | B-28, Q-36, ST-29 |
| **Q-86** | Pour le CSV des admissions (B-27) : encodage (UTF-8 ou Windows-1252), séparateur, en-tête, **une ligne par mouvement** (admission, transfert, sortie) ou par séjour, codes d'établissement et d'unité utilisés, et volume par système ? | B-27, Q-52, ST-29 |
| **Q-87** | Si le flux d'admission est **consolidé** sous eClinibase (B-22) : quel champ porte l'établissement (`MSH-4`, `PV1-3.4`) et quels codes désignent chaque installation ? | B-22, Q-32, ST-30 |

## 4. Stories ouvertes par l'addenda

| Story | Exigences | Statut |
|---|---|---|
| [ST-29](../05_stories/ST-29/01_story_et_analyse.md) — historique des admissions chargé depuis un CSV décrit par le tenant | EF-013, B.6.10, B.7.11 ; B-27 | **Livrée** (1er décembre 2026, hypothèses Q-86) |
| [ST-30](../05_stories/ST-30/01_story_et_analyse.md) — installation déterminée par message (flux consolidé) | B.7.2, B.7.5, B.7.14, EF-012 ; B-22 | **Livrée** (1er décembre 2026, hypothèses Q-87) |
| Reprise du système maison | EF-013 ; B-28 | En attente de Q-85 (colonnes inconnues) |
