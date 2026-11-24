# 01 — Surveillance automatisée des infections nosocomiales

| Exigences couvertes | Jeu de données | Étapes |
|---|---|---|
| A.1.1, A.1.2, A.1.2.1 à A.1.2.9, A.1.3, A.1.4, A.1.6, A.3.5, A.5.1, A.5.2, A.6.2 ; EF-001, EF-002, EF-019 ; EFT-004, EFT-005 ; ENF-016, ENF-024 | [`surveillance.json`](../resources/donnees/surveillance.json), [`tenant-reference.json`](../resources/donnees/tenant-reference.json) | `EtapesSurveillance`, `EtapesCommunes` |

**Ce que le client attend.** La surveillance est prospective et en temps réel : un résultat de laboratoire conforme à une définition
publiée fait naître aussitôt un cas **candidat** (alerte visuelle de la file de surveillance), jamais confirmé sans décision humaine.
Les définitions sont des données du tenant : rédigées par la pilote, publiées par une **autre** personne, révisables et extensibles à
de nouveaux pathogènes sans redéploiement.

**Préparation commune.** Le tenant de référence (installations de Hull et de Gatineau, connecteurs Clinibase et SIL-P) ; les
catalogues des spécimens, organismes et programmes, avec les codes du SIL-P ; le patient fictif H-123 admis à l'urgence de Hull.

```gherkin
# language: fr
Fonctionnalité: Surveillance automatisée des infections nosocomiales

  Contexte:
    Étant donné le tenant de référence configuré par la pilote
    Et le laboratoire et la surveillance paramétrés par la pilote
    Et le patient admis à l'urgence de Hull il y a 6 jours
```

## Un programme SI-SPIN par exemple (A.1.2, A.1.2.1 à A.1.2.9, A.1.3, A.1.4, A.1.6 ; EF-002)

Chaque ligne d'exemple est une définition du jeu de données : programme, organisme, spécimen et délai depuis l'admission. Le résultat
COVID-19 est **textuel** (observation de type ST, valeur « DETECTE ») : la correspondance de code du laboratoire le reconnaît (A.1.2.8).

```gherkin
  Plan du Scénario: Un résultat conforme fait naître un cas candidat du programme
    Étant donné la définition « <définition> » rédigée par la pilote et publiée par l'approbatrice
    Quand le SIL-P transmet un résultat conforme à la définition « <définition> » prélevé <heures> heures après l'admission
    Alors un cas candidat de la définition « <définition> » est créé, sans état décidé

    Exemples:
      | définition  | heures |
      | SARM        | 72     |
      | ERV         | 72     |
      | BGNPC       | 72     |
      | BGNMR       | 72     |
      | BACTERIEMIE | 72     |
      | BAC-CVC     | 72     |
      | BAC-HEMO    | 72     |
      | DACD        | 96     |
      | COVID19     | 144    |
      | INFLUENZA   | 96     |
      | GASTRO      | 72     |
      | IU-SONDE    | 72     |
      | ISO         | 72     |
      | PAV         | 72     |
```

## Seul un résultat conforme crée un cas (A.5.1)

```gherkin
  Scénario: Un prélèvement antérieur au délai nosocomial ne crée aucun cas
    Étant donné la définition « SARM » rédigée par la pilote et publiée par l'approbatrice
    Quand le SIL-P transmet un résultat conforme à la définition « SARM » prélevé 24 heures après l'admission
    Alors aucun cas n'est créé

  Scénario: Un résultat d'un autre organisme ne crée aucun cas
    Étant donné la définition « SARM » rédigée par la pilote et publiée par l'approbatrice
    Quand le SIL-P transmet un résultat d'un autre organisme que la définition « SARM » prélevé 72 heures après l'admission
    Alors aucun cas n'est créé

  Scénario: Une définition non publiée ne surveille rien
    Étant donné la définition « ERV » rédigée par la pilote
    Quand le SIL-P transmet un résultat conforme à la définition « ERV » prélevé 72 heures après l'admission
    Alors aucun cas n'est créé
```

## Règles configurables, approuvées, sans redéploiement (A.3.5, A.5.2, A.6.2 ; EF-019 ; EFT-004, EFT-005)

```gherkin
  Scénario: Une révision de définition est publiée par une autre personne que son autrice
    Étant donné la définition « SARM » rédigée par la pilote et publiée par l'approbatrice
    Quand la pilote rédige une nouvelle version de la définition « SARM » avec un délai de 72 heures
    Et l'approbatrice publie la définition « SARM »
    Alors la définition « SARM » est en vigueur dans sa version 2, approuvée par une autre personne que son autrice

  Scénario: L'autrice d'une version ne peut pas la publier elle-même
    Étant donné la définition « SARM » rédigée par la pilote et publiée par l'approbatrice
    Quand son autrice tente de publier elle-même la définition « SARM »
    Alors la réponse a le statut 422
    Et la réponse est refusée avec le code « surveillance.definition.auto-approbation »

  Scénario: La révision s'applique au résultat suivant, sans redéploiement
    Étant donné la définition « SARM » rédigée par la pilote et publiée par l'approbatrice
    Et la pilote rédige une nouvelle version de la définition « SARM » avec un délai de 96 heures
    Et l'approbatrice publie la définition « SARM »
    Quand le SIL-P transmet un résultat conforme à la définition « SARM » prélevé 72 heures après l'admission
    Alors aucun cas n'est créé

  Scénario: Un pathogène émergent est surveillé dès sa définition publiée
    Étant donné la pilote ajoute au catalogue des programmes un pathogène émergent et sa correspondance de laboratoire
    Quand le SIL-P transmet un résultat du pathogène émergent prélevé 72 heures après l'admission
    Alors un cas candidat du pathogène émergent est créé
```
