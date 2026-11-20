# Analyse de l'addenda 01 (19 novembre 2026) — réponses de Santé Québec Outaouais

> Source : [ADDENDA_01_REPONSES_AUX_QUESTIONS_SQO-2627-034-L.md](ADDENDA_01_REPONSES_AUX_QUESTIONS_SQO-2627-034-L.md) (PDF joint).
> L'addenda **a préséance** sur les documents initiaux en cas de contradiction. Un second addenda est annoncé pour les autres questions
> (dont Q-01 à Q-03 : grille de conformité, critères d'évaluation, bordereau de prix — toujours bloquantes).
> Notation : **A-n** = réponse n de l'addenda 01 ; **Q-n** = notre registre ([questions ouvertes](../06_questions_client/01_questions_ouvertes.md)).

## 1. Correspondance des réponses et décisions

| Addenda | Notre question | Réponse (résumé) | Statut de la question | Décision et impact |
|---|---|---|---|---|
| A-1 | Q-14, Q-15 (partiel) | Hébergement **possible dans l'infrastructure de SQO, à l'interne**. | Partiellement répondue | Prévoir un **mode d'installation dédié** (un seul tenant, chez SQO) en plus du SaaS : la pile conteneurisée existe (ADR 0010). **Contradiction avec A-16** → Q-49. |
| A-2 | Q-14 (partiel) | Ressources de l'éditeur permises si le soumissionnaire est partenaire ou intégrateur ; il reste responsable ; tout sous-traitant pouvant accéder aux données doit être **autorisé au préalable**. | Répondue | Registre des intervenants ayant accès aux données dans le dossier de sécurité ; accès de soutien en portée plateforme seulement (ADR 0011), jamais aux données cliniques sans autorisation. Processus d'autorisation → Q-59. |
| A-3 | Q-47 (partiel), Q-32 | Les interfaces des **systèmes d'admission** sont développées par **l'équipe d'intégration de SQO** ; les fournisseurs spécialisés seront sollicités. | Partiellement répondue | Notre rôle : **exposer et documenter** le point d'entrée HL7 v2 (ST-01, contrat d'interface publié) et fournir un environnement d'essai ; pas de développement côté Clinibase/SICHELD. Spécification d'interface à livrer (CA de la phase 1). |
| A-4 | Q-05, **Q-11 (partiel)** | Chargement de **2 ans** des systèmes d'admission (Clinibase, Clinibase CI, SICHELD) **à partir d'eClinibase**. La solution doit **paramétrer et appliquer** conservation, **archivage** et **disposition** selon le calendrier de Santé Québec, en **distinguant** données cliniques, surveillance PCI, administratives et journaux d'audit, avec **traçabilité** de tout archivage ou disposition. | Q-05 répondue ; Q-11 partielle (calendrier non transmis) | **ST-10** : source unique eClinibase, 2 ans, 3 systèmes ; format d'extraction → Q-52. **Nouvelle story MT-08 c** : quatre familles de conservation, archivage puis disposition tracés (le calendrier reste une donnée du tenant, Q-53). |
| A-5 | Q-43 | **Aucun** accès supplémentaire au-delà des 20 utilisateurs PCI. | Répondue | Pas de profil « gestionnaire d'unité » ni de licences de consultation ; EF-022 (vues par rôle) se limite aux profils PCI et microbiologiste. |
| A-6 | Q-45 (partiel) | Début d'implantation entre **janvier et mars 2027**. | Partiellement répondue | Calendrier de projet aligné ; date de mise en production et période de vérification → Q-57. |
| A-7 | Q-04, Q-37 (partiel) | Interfaces GIC, Renal insight, Medurge : **pas obligatoires, souhaitables**. | Répondue | Dénominateurs **saisis** (ST-03 bis, livré) ; interfaces proposées en **option** chiffrée, via les correspondances existantes. Valeur dans l'évaluation → Q-60. |
| A-8 | Q-05, **Q-36** | 2 ans pour les admissions à partir d'eClinibase ; **aucun chargement pour les autres** (dont le système maison). | Répondue | **Q-36 close** : aucune migration du système maison ; ST-10 se limite aux admissions. |
| A-9 | Q-06, Q-19 (partiel) | Environnement de **formation** distinct attendu (critère **B.1.15**), pour tester et former. | Répondue (Q-06) | Tenant de formation (MT-01) livré ; à présenter comme environnement distinct (tenant isolé, RLS) ou instance séparée selon Q-58. |
| A-10 | **Q-07** (partiel), Q-32 | ESV2 : **HL7** ; interfaces d'admission par l'équipe d'intégration de SQO. | Partiellement répondue (version, transport, routes non précisés) | **ADR 0022 révisé** : le format provisoire `pci-si-spin/0` (JSON) est remplacé par un **message HL7 v2** provisoire (story ST-07 c) ; version, type de message, transport (MLLP ou HTTPS) → Q-51. |
| A-11 | Q-08 | Microbiologiste : **même accès** que les conseillères PCI. | Répondue | Aucun rôle particulier : le rôle est une donnée du tenant (ADR 0007) ; la démonstration attribue le rôle PCI au microbiologiste. |
| A-12 | Q-09 | **20 utilisateurs** en tout ; certaines conseillères doivent avoir accès **CH et CHSLD**. | Répondue | Modèle MT-10 b confirmé : **licence nommée = utilisateur actif**, quel que soit le milieu ; la portée par installation (MT-07) couvre CH et CHSLD sans seconde licence. Offre proposée : 20 licences nommées. Confirmation de lecture → Q-55. |
| A-13 | Q-10 | **Quatre jalons** (15/30/30/25) confirmés. | Répondue | Échéancier contractuel de la soumission ; hors préfacturation plateforme (MT-10 c inchangée). |
| A-14 | **Q-12** | **NAS non nécessaire** ; NAM et numéro de dossier suffisent. | Répondue | Aucune collecte de NAS proposée (principe de nécessité). Le type NAS de la démonstration reste **inactif** : il illustre la garde d'activation (justification obligatoire, EF-027) et n'est jamais activé ; un tenant n'a pas à le créer. |
| A-15 | **Q-13** | Données requises par **SI-SPIN** : **date de naissance, numéro de dossier, sexe**. | Répondue | **Nouvelle story ST-13 bis** : sexe du patient (reçu par HL7 PID-8, saisi sinon). **ST-07 c** : la transmission SI-SPIN porte ces trois données, lues au moment de l'envoi (jamais stockées dans la boîte d'envoi). |
| A-16 | **Q-14, Q-16** | Infonuagique privée ou publique, **SaaS privilégié**, conforme MCN / Conseil du trésor ; **données au Canada**, **Québec privilégié** ; référence au document **EXI02_ExigencesTechnologiques AC_V1.10**. | Q-16 répondue ; Q-14 partielle | Région d'hébergement au Québec (Canada en secours) ; EXI02 non transmis → Q-50. Contradiction apparente avec A-1 → Q-49. |
| A-17 | Q-29 (partiel), Q-17 (partiel) | Systèmes sources dans l'appel d'offres ; volumes **importants** ; une **vingtaine d'installations** (hôpitaux, CHSLD, cliniques externes) ; validation clinique et approbation de mise en service par l'établissement. | Partiellement répondue | Plan de vérification : validation clinique par SQO, notre rôle de soutien ; volumes chiffrés toujours requis pour JMeter → Q-56. Les cliniques externes s'ajoutent comme installations (MT-03, aucune limite de type). |

## 2. Questions toujours ouvertes (non traitées par l'addenda 01)

Q-01, Q-02, Q-03 (pièces manquantes, **bloquantes**), Q-11 (calendrier de conservation), Q-15, Q-17 à Q-35 (sauf Q-29 partielle),
Q-38 à Q-42, Q-44, Q-46 à Q-48. Le second addenda annoncé devrait y répondre ; les plus structurantes restent Q-21 (identité,
MFA), Q-27 et Q-28 (disponibilité, reprise), Q-32 (interfaces) et Q-48 (effacement des sauvegardes).

## 3. Nouvelles questions (Q-49 à Q-60)

Ajoutées au [registre](../06_questions_client/01_questions_ouvertes.md#8-questions-issues-de-laddenda-01-19-novembre-2026), section 8.

## 4. Travaux décidés

| Travail | Origine | Statut |
|---|---|---|
| ST-13 bis — sexe du patient (HL7 PID-8, saisie) | A-15 | **Livrée** (19 novembre 2026) |
| ST-07 c — transmission SI-SPIN en HL7 v2 provisoire, avec date de naissance, numéro de dossier et sexe | A-10, A-15 | À traiter |
| MT-08 c — conservation par famille (clinique, surveillance PCI, administratif, audit), archivage puis disposition tracés | A-4 | À traiter |
| ST-10 — portée : 2 ans, Clinibase, Clinibase CI, SICHELD, depuis eClinibase ; aucun autre système | A-4, A-8 | Fiche mise à jour |
| Démonstration : NAS laissé inactif (garde EF-027), aucune collecte proposée | A-14 | Décidé |
| Mode d'installation dédié chez SQO (ADR 0024) | A-1, A-16 | ADR à rédiger ; question Q-49 |

## 5. Suite : pièces reçues le même jour
La grille de conformité, les critères d'évaluation et le bordereau de prix (Q-01 à Q-03) sont analysés dans
[03_analyse_pieces_manquantes.md](03_analyse_pieces_manquantes.md). Ils tranchent l'hébergement (B.5.1, B.6.1 : serveurs de
l'organisme, ADR 0024 accepté) et ajoutent les questions Q-61 à Q-71.
