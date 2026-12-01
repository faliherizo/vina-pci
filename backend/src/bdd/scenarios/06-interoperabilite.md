# 06 — Interopérabilité HL7 v2, migration et transmission SI-SPIN

| Exigences couvertes | Jeu de données | Étapes |
|---|---|---|
| A.3.2, A.6.1 ; B.6.10, B.7.1, B.7.4, B.7.7, B.7.8, B.7.15, B.7.17, B.7.18, B.7.26, B.7.28 ; EF-010, EF-012, EF-013 ; EFT-007 ; ENF-018, ENF-021 | [`interoperabilite.json`](../resources/donnees/interoperabilite.json), [`indicateurs.json`](../resources/donnees/indicateurs.json) | `EtapesInteroperabilite`, `EtapesIndicateurs`, `EtapesCommunes` |

**Ce que le client attend.** Les messages HL7 v2 des systèmes sources sont intégrés **en temps réel**, dans le bon dossier patient ;
une transaction en échec est mise en évidence dans un rapport, avec son motif, sans conserver son contenu ; un message rejoué n'est
jamais appliqué deux fois. Le chargement initial passe par la même réception et produit un rapport de réconciliation. De nouveaux
systèmes s'ajoutent sans redéploiement. Les cas désignés partent vers SI-SPIN sans double saisie.

La réception MLLP (TCP/IP) est prouvée par les tests d'intégration sur vrai socket (`EcouteurMllpAdaptateurTest`,
`ReceptionMllpIntegrationTest`) et l'E2E `st15-mllp` ; ces scénarios passent par la réception HTTPS, qui partage la même règle.

```gherkin
# language: fr
Fonctionnalité: Interopérabilité HL7 v2, migration et transmission SI-SPIN

  Contexte:
    Étant donné le tenant de référence configuré par la pilote
```

## Réception en temps réel, dans le bon dossier (B.7.1, B.7.4, B.7.15, B.7.17 ; A.6.1 ; EF-012 ; ENF-018)

```gherkin
  Scénario: Une admission HL7 v2.5 est traitée à sa réception
    Quand le système d'admission transmet l'admission « ADT-0001 » du patient à l'urgence de Hull
    Alors le message est traité à sa réception, sans doublon
    Et le tenant compte 1 patient et 1 séjour

  Scénario: Les messages successifs d'un patient sont intégrés à son dossier
    Étant donné le système d'admission transmet l'admission « ADT-0001 » du patient à l'urgence de Hull
    Quand le système d'admission transmet le transfert « ADT-0002 » du même patient en médecine
    Alors le message est traité à sa réception, sans doublon
    Et le tenant compte 1 patient et 1 séjour

  Scénario: Un message rejoué par la source n'est jamais appliqué deux fois
    Étant donné le système d'admission transmet l'admission « ADT-0001 » du patient à l'urgence de Hull
    Quand le système d'admission transmet l'admission « ADT-0001 » du patient à l'urgence de Hull
    Alors le message est reconnu comme un doublon déjà traité
    Et le tenant compte 1 patient et 1 séjour
```

## Transactions en échec et surveillance des interfaces (B.7.8, B.7.18 ; EFT-007 ; ENF-021)

```gherkin
  Scénario: Un message vers une unité inconnue est mis en exception et rapporté avec son motif
    Quand le système d'admission transmet l'admission « ADT-0009 » vers une unité inconnue du tenant
    Alors le message est mis en exception avec le motif de l'unité inconnue, sans rien enregistrer
    Et la file des exceptions présente le message « ADT-0009 » avec son motif, sans son contenu

  Scénario: Un message en exception prépare une notification au destinataire désigné
    Étant donné la pilote désigne le destinataire des messages en exception
    Quand le système d'admission transmet l'admission « ADT-0009 » vers une unité inconnue du tenant
    Alors une notification est préparée pour le destinataire désigné, dans le tenant du message

  Scénario: Un connecteur désactivé refuse les messages
    Étant donné la pilote désactive le connecteur « CLINIBASE-HULL »
    Quand le système d'admission transmet l'admission « ADT-0001 » du patient à l'urgence de Hull
    Alors la réponse est refusée avec le code « integration.connecteur.desactive »
```

## Nouveaux systèmes et chargement initial (B.6.10, B.7.7, B.7.26, B.7.28 ; EF-012, EF-013)

```gherkin
  Scénario: Un nouveau système source est intégré sans redéploiement
    Étant donné la pilote crée le connecteur d'un nouveau système source
    Quand le système « SICHELD-HULL » transmet l'admission « SIC-0001 » par son connecteur
    Alors le message est traité à sa réception, sans doublon

  Scénario: Le lot de migration produit son rapport de réconciliation, puis compte les doublons au rejeu
    Quand la pilote charge le lot de migration du jeu par le connecteur « CLINIBASE-HULL »
    Alors le rapport de réconciliation compte 2 messages lus, 1 traité, 1 rejeté et 0 doublon
    Quand la pilote charge le lot de migration du jeu par le connecteur « CLINIBASE-HULL »
    Alors le rapport de réconciliation compte 2 messages lus, 0 traité, 1 rejeté et 1 doublon

  Scénario: L'extraction CSV des admissions, décrite par la pilote, est convertie et rejouée ; seule la ligne fautive est rejetée (B-27, ST-29)
    Quand la pilote charge le CSV d'admissions du jeu par le connecteur « CLINIBASE-HULL »
    Alors le rapport de réconciliation compte 2 messages lus, 1 traité, 1 rejeté et 0 doublon
    Quand la pilote charge le CSV d'admissions du jeu par le connecteur « CLINIBASE-HULL »
    Alors le rapport de réconciliation compte 2 messages lus, 0 traité, 1 rejeté et 1 doublon
```

## Transmission SI-SPIN sans double saisie (A.3.2 ; EF-010)

Le format SI-SPIN et ses accusés attendent la réponse à Q-07 : sans destination configurée, la transmission est préparée et **attend**,
sans tentative perdue.

```gherkin
  Scénario: Un cas confirmé du programme désigné prépare sa transmission vers SI-SPIN
    Étant donné les programmes et le workflow des cas paramétrés par la pilote
    Et la pilote désigne la transmission SI-SPIN des cas confirmés du programme « SARM »
    Et le patient admis à Hull et les cas du jeu déclarés, puis confirmés par la conseillère
    Quand le traitement planifié distribue les transmissions du tenant
    Alors 2 transmissions vers SI-SPIN attendent sa destination, sans tentative perdue
```
