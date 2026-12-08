# Exigences fonctionnelles sans E2E au 8 décembre 2026 — scénarios ajoutés (ST-62)

**Démarche.** Chaque exigence du [catalogue](../../docs/SQO-2627-034-L_Dossier_Analyse/02_exigences/01_exigences_fonctionnelles.md)
(EF-001 à EF-027, EFT-001 à EFT-008) a été rapprochée de la [matrice des cas E2E](../../docs/SQO-2627-034-L_Dossier_Analyse/04_roadmap/03_scenarios_e2e_exigences.md)
et des stories livrées depuis sa dernière mise à jour (26 novembre : ST-24 à ST-61). On a retenu ce qui réunissait trois conditions :
la fonction est livrée, elle répond à une exigence fonctionnelle, et aucun test Playwright ne l'exerce. Cela fait huit écarts :

| # | Exigence | Fonction livrée sans E2E | Avant ST-62 |
|---|---|---|---|
| 1 | EF-003, EF-012 | Actes reçus par interface (`BAR^P12`, ST-46) : interventions du bloc (GIC) et séances d'hémodialyse (Renal insight) | ⛔ Q-60, levé par ST-46 ; intégration seulement |
| 2 | EF-012 | Flux d'admission consolidé (ST-30) : installation déterminée par `PV1-3.4` | intégration seulement |
| 3 | EF-027 | Activation **avec** justification d'un type de sensibilité élevée | ➖ BDD seulement |
| 4 | EF-019, EFT-004 | Simulation d'une version de définition avant publication | intégration seulement |
| 5 | EF-019, A.3.5 | Version publiée pour une date d'effet future | ➖ BDD seulement |
| 6 | EF-007, EF-008, A.4.7 | Taux ventilé par pathogène (ST-24), cas sans résultat « non attribué » | intégration seulement |
| 7 | EF-006, A.4.3 | Statut de porteur renvoyé au système d'admission (ST-28) : déclaration et levée du portage | `st07a` ne prouvait que la case du paramétrage (CA-5) |
| 8 | EF-010, EF-012, EF-013, A.7.5 | SI-SPIN par simulateur (ST-44), rendez-vous eRDV (ST-51), reprise du système maison (ST-47 à ST-54), croisement avec les périodes financières (ST-27) | couverts par `st44`, `st51`, `st47` à `st50`, `st27`, mais la matrice les donnait encore pour ⛔ ou ◐ |

L'écart 8 se règle par la mise à jour de la matrice. Les écarts 1 à 7 reçoivent les scénarios ci-dessous. Chacun s'exécute aux
quatre largeurs (390, 768, 1280, 1680 px), avec `verifierConformite` (axe-core, mise en page, collisions)
sur chaque écran traversé. Les données viennent de `e2e/donnees/*.json`, validés au chargement par `e2e/src/donnees.ts`. Les tests ne
contiennent aucune donnée métier en dur. Ils gardent toutefois, comme les spécifications existantes, les libellés d'écran qu'ils
manipulent (« Nouveau connecteur », « Calculer »…).

**État partagé.** Le tenant de démonstration est commun à toutes les spécifications, et plusieurs référentiels sont bornés à 200 lignes
triées par code (types d'identifiant, définitions évaluées par le moteur, connecteurs, installations). Rien n'y est donc créé à chaque
tir, sauf ce que le scénario crée lui-même à l'écran :
- un type, deux définitions et deux connecteurs **fixes par largeur**, suffixés du nom du projet Playwright ;
- un organisme dédié à EF-019, pour que ses définitions ne touchent aucun autre jeu ;
- un type sensible désactivé avant et après chaque test ;
- un déclencheur de transmission identique à celui de `st07a`.

Seuls les patients fictifs sont uniques à chaque tir, ainsi que le connecteur que crée la modale d'EF-012, comme dans `st01`.

## 1. EF-003, EF-012 — actes reçus par interface

**Spécification** `ef003-actes.spec.ts` · **données** `ef003-actes.json`.

```gherkin
# language: fr
Fonctionnalité: Procédures de soins reçues des engins d'interface (ST-46)

  Contexte:
    Étant donné le catalogue des types d'exposition désigné par le tenant
    Et une correspondance du code d'acte de chaque source (GIC, Renal insight) vers un type d'exposition
    Et un patient fictif admis par le connecteur de la source

  Plan du scénario: Un acte reçu devient une exposition de la fiche
    Lorsque le connecteur de <source> reçoit un BAR^P12 portant le code d'acte correspondant
    Alors le message est « TRAITE »
    Et la section « Expositions » de la fiche présente le type de l'acte, de provenance « Interface »
    Et l'écran ne présente aucune violation d'accessibilité
    Exemples:
      | source                      |
      | bloc opératoire (GIC)       |
      | hémodialyse (Renal insight) |

  Scénario: Le même acte reçu de nouveau reste sans effet
    Étant donné un acte déjà reçu pour ce patient
    Lorsque le même acte est reçu de nouveau
    Alors le message est « SANS_EFFET » et la fiche ne présente qu'une exposition de ce type

  Scénario: Un acte sans correspondance ne crée rien
    Lorsque le connecteur reçoit un acte dont le code n'a aucune correspondance du tenant
    Alors le message est « SANS_EFFET » et la fiche dit « Aucune exposition pour ce patient. »
```

## 2. EF-012 — flux d'admission consolidé

**Spécification** `ef012-flux-consolide.spec.ts` · **données** `ef012-flux-consolide.json`.

```gherkin
# language: fr
Fonctionnalité: Un connecteur pour plusieurs installations (ST-30, addenda 02 réponse 22)

  Contexte:
    Étant donné deux installations du tenant, l'émettrice et la désignée, chacune avec l'unité reçue

  Scénario: La case « flux consolidé » est enregistrée avec le connecteur
    Étant donné la modale « Nouveau connecteur » remplie, case « Installation déterminée par chaque message (flux consolidé) » cochée
    Lorsque l'administratrice enregistre le connecteur
    Alors la liste le présente avec « ECLINIBASE-E2E (flux consolidé) »
    Et la modale et l'écran ne présentent aucune violation d'accessibilité

  Scénario: Le séjour est ouvert dans l'installation reçue en PV1-3.4
    Étant donné un connecteur consolidé
    Lorsqu'une admission désignant l'installation désignée en PV1-3.4 est reçue
    Alors le message est « TRAITE » et le séjour est ouvert dans l'installation désignée

  Scénario: Un établissement inconnu est mis en exception
    Étant donné un connecteur consolidé
    Lorsqu'une admission désigne un établissement qu'aucune installation ne porte
    Alors le message est en exception, aucun séjour n'est ouvert
    Et la file des exceptions dit quoi corriger : « L'établissement reçu (PV1-3.4) ne correspond au code d'aucune installation… »

  Scénario: Sans l'option, PV1-3.4 est ignoré
    Étant donné un connecteur non consolidé rattaché à l'installation émettrice
    Lorsqu'une admission désignant l'installation désignée est reçue
    Alors le séjour est ouvert dans l'installation émettrice
```

## 3. EF-027 — activation justifiée d'un type sensible

**Spécification** `ef027-activation.spec.ts` · **données** `ef027-activation.json`. Le refus sans justification reste prouvé par
`ef027-sensibilite`. Le type est unique à chaque tir et désactivé après le test, pour que le NAS de démonstration reste inactif.

```gherkin
# language: fr
Fonctionnalité: Principe de nécessité (Contrat 10.15.03 a)

  Scénario: Le type sensible s'active avec sa justification
    Étant donné un type d'identifiant de sensibilité élevée de l'administratrice, inactif (l'inactivité à la création : BDD)
    Lorsqu'elle l'active avec une justification d'au moins 10 caractères
    Alors l'activation est acceptée, la justification est enregistrée avec le type
    Et la console des types d'identifiant l'affiche « Actif », sans violation d'accessibilité

  Scénario: Une justification trop courte est refusée sur son champ
    Lorsqu'elle l'active avec une justification de moins de 10 caractères
    Alors l'activation est refusée sur le champ « justification » (`referentiel.type-identifiant.justification-invalide`)
    Et le type reste inactif
```

## 4. et 5. EF-019, EFT-004, A.3.5 — règle simulée, date d'effet future

**Spécification** `ef019-regles.spec.ts` · **données** `ef019-regles.json`. Programme, catalogues et installation du jeu A.5.1, servis
par le module partagé `e2e/src/surveillance.ts`.

```gherkin
# language: fr
Fonctionnalité: Règles de surveillance testables et évolutives

  Contexte:
    Étant donné un organisme dédié à ce jeu (« SARM-EF019 »), qu'aucune autre spécification ne reçoit
    Et un patient fictif admis il y a six jours, dont le résultat conforme de cet organisme a été reçu

  Scénario: Une version se simule avant sa publication (EFT-004)
    Étant donné une définition de cet organisme, version 1 en brouillon
    Lorsque l'administratrice simule le brouillon sur 7 jours de résultats, dans la modale « Simuler la version 1 de … »
    Alors la modale annonce « N résultats évalués, M cas candidats. » avec au moins un cas candidat
    Et aucun cas n'est créé pour cette définition
    Et la modale ne présente aucune violation d'accessibilité

  Scénario: Une version publiée pour une date future n'agit pas avant cette date (A.3.5)
    Étant donné une définition de cet organisme publiée par une autre personne, en vigueur le 2036-01-01
    Lorsque le résultat conforme du patient est reçu aujourd'hui
    Alors aucun cas n'est créé pour cette définition
    Et l'écran des définitions affiche « Version 1 en vigueur depuis le 2036-01-01 »
```

L'application de la version **à partir** de sa date d'effet reste prouvée par le BDD `01-surveillance`.

## 6. EF-007, EF-008, A.4.7 — taux ventilé par pathogène

**Spécification** `ef007-pathogene.spec.ts` · **données** `ef007-pathogene.json`.

```gherkin
# language: fr
Fonctionnalité: Repérer l'agent qui porte un taux (ST-24)

  Contexte:
    Étant donné un cas détecté sur un résultat SARM dans l'installation des programmes
    Et un cas du même programme déclaré par une personne, sans résultat
    Et un indicateur du programme rapporté aux patients-jours

  Scénario: Le taux se ventile par pathogène
    Lorsque l'utilisatrice calcule le taux sur les 30 derniers jours, ventilé par « Pathogène »
    Alors le tableau « Taux par Pathogène » présente la ligne « SARM »
    Et la ligne « Non attribué (cas sans séjour ou sans valeur) »
    Et l'écran ne présente aucune violation d'accessibilité
```

## 7. EF-006, A.4.3 — statut de porteur renvoyé au système d'admission

**Spécification** `ef006-statut-porteur.spec.ts` · **données** `ef006-statut-porteur.json`. Le déclencheur est posé à l'identique de
`st07a-transmissions`, qui prouve la case et la file à l'écran : les spécifications parallèles ne se contredisent pas. La file ne nomme
pas l'élément visé : la transmission d'un portage précis se lit à l'API. `st07a` cherche désormais sa ligne parmi les décisions de cas,
pour ne plus dépendre des statuts de porteur préparés en parallèle.

```gherkin
# language: fr
Fonctionnalité: Le système d'admission connaît le porteur (ST-28)

  Contexte:
    Étant donné le renvoi du statut de porteur au système d'admission activé
    Et un patient fictif admis, séjour en cours

  Scénario: Le portage déclaré est renvoyé à l'admission
    Lorsqu'un portage de BMR est déclaré pour ce patient
    Alors une transmission « Statut de porteur » est préparée vers le système d'admission (en attente, ou déjà transmise si le
      simulateur d'admission tourne)

  Scénario: La levée du portage est renvoyée aussi
    Étant donné ce portage déclaré
    Lorsqu'il est levé avec son motif de fin
    Alors une seconde transmission vers l'admission est préparée pour ce portage
```

Non repris en E2E : le renvoi désactivé (CA-3), parce que la désignation est commune au tenant et que la désactiver ferait échouer
les spécifications parallèles. Il est prouvé par les tests d'intégration de ST-28.

## Restent hors E2E

| Exigence | Raison |
|---|---|
| EF-011 (ESV2) | Le transport ESV2 et ses accusés attendent la réponse à Q-51 : le simulateur SI-SPIN (`st44-simulateurs`) prouve l'échange HTTP et l'accusé `MSA`, pas ESV2. |
| EF-012 (Radimage) | Aucun flux d'imagerie n'est livré ; la question reste ouverte (Q-60). |
| EF-023 (langue, code postal) | Hors besoin : Q-13 répondue (A-15). |

## Exécution

```bash
cd e2e && npx playwright test tests/ef003-actes.spec.ts tests/ef012-flux-consolide.spec.ts tests/ef027-activation.spec.ts \
  tests/ef019-regles.spec.ts tests/ef007-pathogene.spec.ts tests/ef006-statut-porteur.spec.ts --project=largeur-1280   # une largeur
cd e2e && npx playwright test tests/ef003-actes.spec.ts tests/ef012-flux-consolide.spec.ts tests/ef027-activation.spec.ts \
  tests/ef019-regles.spec.ts tests/ef007-pathogene.spec.ts tests/ef006-statut-porteur.spec.ts                         # toutes les largeurs
```
