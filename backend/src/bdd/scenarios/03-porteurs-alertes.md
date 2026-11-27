# 03 — Porteurs de BMR, alertes et recensement des contacts

| Exigences couvertes | Jeu de données | Étapes |
|---|---|---|
| A.2.1, A.4.2, A.4.3, A.7.6, A.7.7 ; EF-006 | [`alertes.json`](../resources/donnees/alertes.json) | `EtapesAlertes`, `EtapesCommunes` |

**Ce que le client attend.** Un porteur de germe multirésistant est marqué (« tag ») et suivi sur tout son parcours dans
Santé Québec Outaouais : chaque mouvement déclenche une **alerte porteur** à l'unité qui le reçoit, une seule même si le système
source rejoue le message. Les contacts d'un cas sont recensés avec leur durée d'exposition ; mis sous suivi, ils déclenchent à leur
tour une alerte. Les alertes accusées restent consultables. Les agents surveillés sont une liste du tenant, extensible.

**Préparation commune.** Le patient index (H-123) et un autre patient (H-456) admis à l'urgence de Hull le même jour.

```gherkin
# language: fr
Fonctionnalité: Porteurs de BMR, alertes et recensement des contacts

  Contexte:
    Étant donné le tenant de référence configuré par la pilote
    Et les agents de BMR et les motifs de fin de portage paramétrés par la pilote
    Et le patient index et son contact admis à l'urgence de Hull
```

## Marquage des porteurs et alerte porteur (A.4.2 ; EF-006)

```gherkin
  Scénario: Le transfert d'un porteur déclenche une seule alerte, même rejoué
    Étant donné la conseillère marque le patient index porteur de « EPC »
    Quand le patient « index » est transféré en médecine
    Et le même transfert du patient « index » est rejoué par le système source
    Alors une seule alerte en attente concerne le patient « index », pour l'agent « EPC »

  Scénario: Un portage levé ne déclenche plus d'alerte
    Étant donné la conseillère marque le patient index porteur de « EPC »
    Quand la conseillère lève le portage
    Et le patient « index » est transféré en médecine
    Alors aucune alerte n'est en attente
```

## Synchronisation du statut de porteur avec l'admission (A.4.3 ; ST-28, ADR 0038)

```gherkin
  Scénario: Le statut de porteur est renvoyé au système d'admission, au marquage comme à la levée
    Étant donné la pilote active le renvoi du statut de porteur au système d'admission
    Et la conseillère marque le patient index porteur de « EPC »
    Quand la conseillère lève le portage
    Alors 2 transmissions de portage vers le système d'admission sont en attente
```

## Historique et nouvelles alertes (A.7.6, A.7.7)

```gherkin
  Scénario: Une alerte accusée quitte la file et reste à l'historique
    Étant donné la conseillère marque le patient index porteur de « SARM »
    Et le patient « index » est transféré en médecine
    Et une seule alerte en attente concerne le patient « index », pour l'agent « SARM »
    Quand la conseillère accuse réception de l'alerte
    Alors aucune alerte n'est en attente
    Et l'historique des alertes conserve l'alerte accusée, avec son autrice

  Scénario: Un nouvel agent ajouté par le tenant déclenche ses propres alertes
    Étant donné la pilote ajoute un nouvel agent au catalogue des agents de BMR
    Et la conseillère marque le patient index porteur de « CANDIDA-AURIS »
    Quand le patient « index » est transféré en médecine
    Alors une seule alerte en attente concerne le patient « index », pour l'agent « CANDIDA-AURIS »
```

## Recensement et suivi des contacts (A.2.1)

```gherkin
  Scénario: Les contacts d'un cas sont recensés avec leur temps d'exposition
    Quand la conseillère recense les contacts du patient index sur la période du jeu
    Alors le contact partagé à l'urgence est trouvé, avec sa durée d'exposition, non encore suivi

  Scénario: Un contact mis sous suivi déclenche une alerte à son mouvement
    Étant donné la conseillère met le contact sous suivi pour l'agent « EPC »
    Quand le patient « contact » est transféré en médecine
    Alors une seule alerte en attente concerne le patient « contact », pour l'agent « EPC »
```
