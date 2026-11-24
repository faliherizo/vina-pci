# 05 — Gestion des éclosions

| Exigences couvertes | Jeu de données | Étapes |
|---|---|---|
| EF-005, EF-021 ; A.1.1 (alerte visuelle d'un regroupement) | [`eclosions.json`](../resources/donnees/eclosions.json) | `EtapesEclosions`, `EtapesCommunes` |

**Ce que le client attend.** Aider à la gestion des éclosions en soins de courte **et** de longue durée : un regroupement de cas
(seuil et fenêtre fixés par le tenant) propose une investigation, sans jamais créer d'éclosion à la place de l'équipe ; l'éclosion
ouverte réunit les cas liés, chacun rattaché avec sa justification et son autrice ; sa clôture ne peut précéder le dernier cas.

**Préparation commune.** Programme « gastroentérite », catégories courte et longue durée, mesures d'isolement et de cohorte, règle de
signal « 3 cas en 2 jours » ; un patient hospitalisé à Hull.

```gherkin
# language: fr
Fonctionnalité: Gestion des éclosions

  Contexte:
    Étant donné le tenant de référence configuré par la pilote
    Et les catalogues et la règle de signal des éclosions paramétrés par la pilote
```

## Signal de regroupement (EF-005 ; A.1.1)

```gherkin
  Scénario: Trois cas en deux jours proposent une investigation, sans créer d'éclosion
    Étant donné un patient hospitalisé à Hull et 3 cas de gastroentérite déclarés à Hull ces deux derniers jours
    Quand la conseillère consulte les signaux de regroupement
    Alors un signal propose une investigation à Hull pour 3 cas, sans créer d'éclosion

  Scénario: Sous le seuil du tenant, aucun signal n'est proposé
    Étant donné un patient hospitalisé à Hull et 2 cas de gastroentérite déclarés à Hull ces deux derniers jours
    Quand la conseillère consulte les signaux de regroupement
    Alors aucun signal n'est proposé
```

## Éclosion, cas liés et clôture (EF-005, EF-021)

```gherkin
  Scénario: Un cas rattaché à l'éclosion porte sa justification et son autrice, et quitte le signal
    Étant donné un patient hospitalisé à Hull et 3 cas de gastroentérite déclarés à Hull ces deux derniers jours
    Et la conseillère ouvre l'éclosion du jeu, de catégorie « COURTE-DUREE », à Hull, avec la mesure « ISOLEMENT »
    Quand la conseillère rattache le cas 1 à l'éclosion avec la justification du jeu
    Alors la réponse a le statut 204
    Et l'éclosion présente le cas 1, sa justification et son autrice

  Scénario: Un cas ne se rattache pas deux fois
    Étant donné un patient hospitalisé à Hull et 3 cas de gastroentérite déclarés à Hull ces deux derniers jours
    Et la conseillère ouvre l'éclosion du jeu, de catégorie « COURTE-DUREE », à Hull, avec la mesure « ISOLEMENT »
    Et la conseillère rattache le cas 1 à l'éclosion avec la justification du jeu
    Quand la conseillère rattache le cas 1 à l'éclosion avec la justification du jeu
    Alors la réponse est refusée avec le code « eclosion.cas.deja-rattache »

  Scénario: La clôture ne peut précéder le dernier cas rattaché
    Étant donné un patient hospitalisé à Hull et 3 cas de gastroentérite déclarés à Hull ces deux derniers jours
    Et la conseillère ouvre l'éclosion du jeu, de catégorie « COURTE-DUREE », à Hull, avec la mesure « ISOLEMENT »
    Et la conseillère rattache le cas 1 à l'éclosion avec la justification du jeu
    Quand la conseillère clôt l'éclosion 2 jours avant aujourd'hui
    Alors la réponse est refusée avec le code « eclosion.cloture.anterieure-dernier-cas »
    Quand la conseillère clôt l'éclosion aujourd'hui
    Alors la réponse a le statut 204

  Scénario: Une éclosion de longue durée se gère comme une éclosion de courte durée
    Étant donné un patient hospitalisé à Hull et 3 cas de gastroentérite déclarés à Hull ces deux derniers jours
    Et la conseillère ouvre l'éclosion du jeu, de catégorie « LONGUE-DUREE », à Hull, avec la mesure « COHORTE »
    Quand la conseillère rattache le cas 2 à l'éclosion avec la justification du jeu
    Alors l'éclosion présente le cas 2, sa justification et son autrice
    Et la catégorie de l'éclosion est « LONGUE-DUREE »
```
