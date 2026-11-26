# 02 — Indicateurs, taux, courbes, ventilations et exports

| Exigences couvertes | Jeu de données | Étapes |
|---|---|---|
| A.1.2.7, A.1.3, A.1.5, A.1.7.1, A.1.7.3, A.1.7.2, A.1.8, A.4.1, A.4.4, A.4.5, A.4.6, A.4.7, A.4.8, A.4.9, A.4.12, A.4.13, A.7.3, A.7.4 ; B.1.2, B.1.8, B.2.1 à B.2.4, B.12.1 ; EF-007, EF-008, EF-009 ; ENF-022 | [`indicateurs.json`](../resources/donnees/indicateurs.json), [`evenements.json`](../resources/donnees/evenements.json), [`interventions.json`](../resources/donnees/interventions.json), [`mortalite.json`](../resources/donnees/mortalite.json), [`alerte-complication.json`](../resources/donnees/alerte-complication.json) | `EtapesIndicateurs`, `EtapesRapportEvenements`, `EtapesInterventions`, `EtapesMortalite`, `EtapesAlerteComplication`, `EtapesCommunes` |

**Ce que le client attend.** Des rapports à jour : taux d'incidence par 1 000 ou 10 000 jours-présence, révisables par le tenant,
ventilés par installation, médecin, spécialité et période financière ; des courbes épidémiologiques comparables ; des exports
utilisables dans la suite Microsoft (et PDF accessible), dé-identifiés par défaut.

**Préparation commune.** Un patient fictif admis à Hull le 10 mars 2026 (22 jours-présence en mars) ; six cas déclarés en mars
(quatre SARM dont deux confirmés à Hull et un à Gatineau, deux ERV), confirmés par la conseillère selon le workflow du tenant.
Le taux attendu de l'indicateur « SARM par 1 000 patients-jours » est donc 2 / 22 × 1 000 = 90,91.

```gherkin
# language: fr
Fonctionnalité: Indicateurs, taux, courbes, ventilations et exports

  Contexte:
    Étant donné le tenant de référence configuré par la pilote
    Et les programmes et le workflow des cas paramétrés par la pilote
    Et le patient admis à Hull et les cas du jeu déclarés, puis confirmés par la conseillère
```

## Taux d'incidence et indicateurs personnalisables (A.1.8, A.4.4, A.4.9, A.4.13 ; EF-008)

```gherkin
  Scénario: Le taux d'un indicateur est calculé par 1 000 patients-jours avec sa définition
    Étant donné l'indicateur du jeu créé par la pilote sur les cas confirmés
    Quand « gestionnaire » consulte le résultat de l'indicateur pour Hull sur la période du jeu
    Alors le résultat compte 2 cas pour 22 patients-jours, soit « 90.91 », dans la version 1 de l'indicateur

  Scénario: Un indicateur révisé par le tenant porte sa nouvelle version
    Étant donné l'indicateur du jeu créé par la pilote sur les cas confirmés
    Quand la pilote révise l'indicateur pour compter tous les cas, par 100 patients-jours
    Et « gestionnaire » consulte le résultat de l'indicateur pour Hull sur la période du jeu
    Alors le résultat compte 3 cas pour 22 patients-jours, soit « 13.64 », dans la version 2 de l'indicateur
```

## Courbes épidémiologiques, comparaison et répartition par installation (A.1.7.2, A.4.5, A.7.3, A.7.4 ; B.1.2, B.2.1, B.2.2 ; EF-007)

```gherkin
  Scénario: La courbe hebdomadaire compte les cas de chaque semaine et les répartit par installation
    Quand « conseillère PCI » trace la courbe hebdomadaire du programme « SARM » sur la période du jeu
    Alors la courbe du programme « SARM » compte 5 semaines et 4 cas
    Et la ventilation de la courbe « SARM » compte 3 cas à « HULL »
    Et la ventilation de la courbe « SARM » compte 1 cas à « GATINEAU »

  Scénario: Deux courbes de tendance se comparent semaine par semaine
    Quand « conseillère PCI » trace la courbe hebdomadaire du programme « SARM » sur la période du jeu
    Et « conseillère PCI » trace la courbe hebdomadaire du programme « ERV » sur la période du jeu
    Alors la courbe du programme « ERV » compte 5 semaines et 2 cas
    Et les courbes des programmes « SARM » et « ERV » portent sur les mêmes semaines
```

## Ventilations par médecin et par période financière, croisement avec les périodes (A.1.5, A.1.8, A.7.5 ; B.2.6)

```gherkin
  Scénario: Le taux est ventilé par médecin traitant pour la direction
    Étant donné l'indicateur du jeu créé par la pilote sur les cas confirmés
    Quand « gestionnaire » ventile le résultat de l'indicateur par « MEDECIN »
    Alors la ventilation compte 1 ligne dont la première totalise 2 cas

  Scénario: Le taux se ventile par pathogène ; un cas déclaré, sans résultat de laboratoire, n'est attribué à aucun (A.4.7, ST-24)
    Étant donné l'indicateur du jeu créé par la pilote sur les cas confirmés
    Quand « gestionnaire » ventile le résultat de l'indicateur par « PATHOGENE »
    Alors la ventilation ne compte aucune ligne et 2 cas non attribués

  Plan du Scénario: Le taux d'ISO se ventile par chirurgien et par type de chirurgie de l'intervention (A.1.7.3, A.4.7, ST-21)
    Étant donné le type d'exposition « intervention » dénombré en interventions, paramétré par la pilote
    Et les interventions du jeu saisies par la conseillère pour le patient à Hull, avec chirurgien et type de chirurgie
    Et l'indicateur d'ISO du jeu créé par la pilote sur les cas confirmés, rapporté aux interventions
    Quand « gestionnaire » ventile le résultat de l'indicateur par « <axe> »
    Alors la ventilation compte 2 lignes dont la première totalise 1 cas

    Exemples:
      | axe            |
      | CHIRURGIEN     |
      | TYPE_CHIRURGIE |

  Scénario: La ventilation par médecin exige sa permission distincte
    Étant donné l'indicateur du jeu créé par la pilote sur les cas confirmés
    Quand « conseillère PCI » ventile le résultat de l'indicateur par « MEDECIN »
    Alors la réponse a le statut 403

  Scénario: Le taux est ventilé par période financière de l'exercice du tenant
    Étant donné l'indicateur du jeu créé par la pilote sur les cas confirmés
    Et l'exercice financier du jeu enregistré par la pilote
    Quand « gestionnaire » ventile le résultat de l'indicateur par période financière de l'exercice
    Alors la ventilation compte 2 lignes dont la première totalise 1 cas

  Scénario: La ventilation par spécialité se croise avec les périodes financières de l'exercice (A.7.5, B.2.6, ST-27)
    Étant donné l'indicateur du jeu créé par la pilote sur les cas confirmés
    Et l'exercice financier du jeu enregistré par la pilote
    Quand « gestionnaire » croise la ventilation de l'indicateur par « SPECIALITE » avec les périodes de l'exercice
    Alors le croisement compte 2 périodes, 2 cas sur l'exercice dont 1 en première période
```

## Exports utilisables dans la suite Microsoft, dé-identifiés par défaut (A.1.7.1 ; B.1.8, B.2.4, B.12.1 ; EF-009 ; ENF-022)

```gherkin
  Plan du Scénario: La liste des cas s'exporte dans chaque format, nommée d'après la période
    Quand « gestionnaire » exporte la liste des cas du programme « SARM » au format « <format> »
    Alors le fichier exporté est du type attendu pour le format « <format> », nommé d'après la période

    Exemples:
      | format |
      | csv    |
      | xlsx   |
      | docx   |
      | pptx   |
      | pdf    |

  Scénario: Un export est dé-identifié par défaut
    Quand « gestionnaire » exporte la liste des cas du programme « SARM » au format « csv »
    Alors le fichier est dé-identifié : des pseudonymes, aucun nom de patient

  Scénario: Un export nominatif sans motif est refusé
    Quand « enquêteuse » exporte la liste nominative des cas du programme « SARM » au format « csv » sans motif
    Alors la réponse a le statut 400
    Et la réponse est refusée avec le code « analytique.export.motif-requis »

  Scénario: Un export nominatif motivé nomme les patients
    Quand « enquêteuse » exporte la liste nominative des cas du programme « SARM » au format « csv » avec le motif du jeu
    Alors le fichier nomme les patients

  Scénario: Sans la permission dédiée, une demande d'export nominatif reste dé-identifiée
    Quand « gestionnaire » exporte la liste nominative des cas du programme « SARM » au format « csv » avec le motif du jeu
    Alors le fichier est dé-identifié : des pseudonymes, aucun nom de patient
```

## Rapport des complications DACD et des événements cliniques (A.4.12, A.1.2.7 ; ST-19)

Le devis demande un rapport des complications des DACD (colectomies, décès). La plateforme ne fige aucun type de complication :
l'organisation définit un formulaire d'événement (MT-06 b) dont un champ de liste porte l'issue, et le rapport répartit les
événements saisis par ce champ, pour une installation et une période ; le détail renvoie au patient par son identifiant technique.

```gherkin
  Scénario: Les complications DACD sont comptées par issue, sans renseignement nominatif
    Étant donné le formulaire « complication DACD » défini par la pilote et publié par l'approbatrice
    Et les complications du jeu saisies par la conseillère pour le patient admis à Hull
    Quand « gestionnaire » produit le rapport des complications de Hull, réparti par issue, sur la période « 2026-03-01 » au « 2026-03-31 »
    Alors la réponse a le statut 403
    Quand « conseillère PCI » produit le rapport des complications de Hull, réparti par issue, sur la période « 2026-03-01 » au « 2026-03-31 »
    Alors le rapport compte 3 événements
    Et la répartition compte 2 événements « COLECTOMIE » et 1 « DECES »
    Et le détail ne porte aucun renseignement nominatif du patient

  Scénario: Une période inversée est refusée avec un code stable
    Étant donné le formulaire « complication DACD » défini par la pilote et publié par l'approbatrice
    Quand « conseillère PCI » produit le rapport des complications de Hull, réparti par issue, sur la période « 2026-03-31 » au « 2026-03-01 »
    Alors la réponse est refusée avec le code « evenement.rapport.periode-invalide »
```

## Alerte sur complication (A.4.12 ; ST-23, ADR 0035)

L'organisation désigne les formulaires dont la saisie déclenche une alerte et les destinataires prévenus ; chaque saisie prépare une
notification sans renseignement de santé (hypothèses à confirmer : Q-73).

```gherkin
  Scénario: Chaque complication d'un formulaire désigné prépare une notification
    Étant donné le formulaire « complication DACD » défini par la pilote et publié par l'approbatrice
    Et le destinataire du jeu désigné par la pilote pour les complications
    Et le formulaire « complication DACD » désigné par la pilote pour l'alerte
    Et les complications du jeu saisies par la conseillère pour le patient admis à Hull
    Quand « pilote » consulte « /api/v1/notifications »
    Alors le champ « $.total » vaut « 3 »
    Et le champ « $.elements[0].type » vaut « COMPLICATION »

  Scénario: Un formulaire non désigné ne déclenche aucune alerte
    Étant donné le formulaire « complication DACD » défini par la pilote et publié par l'approbatrice
    Et le destinataire du jeu désigné par la pilote pour les complications
    Et les complications du jeu saisies par la conseillère pour le patient admis à Hull
    Quand « pilote » consulte « /api/v1/notifications »
    Alors le champ « $.total » vaut « 0 »
    Quand « conseillère PCI » consulte « /api/v1/evenements/alertes »
    Alors la réponse a le statut 403
```

## Mortalité liée aux infections (A.4.6, A.4.8 ; ST-22, ADR 0034)

Le patient du jeu décède à Hull le 25 mars 2026. Ses cas débutés dans les 30 jours précédents (du 23 février au 25 mars) sont les
diagnostics du décès : cinq des six cas du jeu, le cas ERV du 27 mars étant postérieur.

```gherkin
  Scénario: Le rapport de mortalité montre la cause, l'imputabilité et les cas des 30 jours précédant le décès
    Étant donné le décès du patient du jeu déclaré par la conseillère à Hull
    Quand « gestionnaire » consulte « /api/v1/mortalite/rapport?debut=2026-03-01&fin=2026-03-31 »
    Alors la réponse a le statut 200
    Et le champ « $.totaux.deces » vaut « 1 »
    Et le champ « $.totaux.attribuables » vaut « 1 »
    Et le champ « $.lignes.elements[0].deces.cause » vaut « Choc septique »
    Et le champ « $.lignes.elements[0].diagnostics » compte 5 éléments

  Scénario: Un second décès du même patient est refusé
    Étant donné le décès du patient du jeu déclaré par la conseillère à Hull
    Quand la conseillère déclare de nouveau le décès du patient du jeu
    Alors la réponse a le statut 409
    Et la réponse est refusée avec le code « mortalite.deces-deja-declare »
```
