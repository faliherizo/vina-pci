# ST-28 — Statut de porteur renvoyé au système d'admission

| Épopée | Modules | Exigences |
|---|---|---|
| Porteurs et alertes | `alerte` (événement publié), `transmission` (destination, canal), `parcours` (séjour en cours), client (`transmission`) | A.4.3 (souhaitable) ; EF-006 |

## Récit
En tant que conseillère en PCI, je veux que le système d'admission apprenne qu'un patient est devenu porteur d'un germe résistant, ou
qu'il ne l'est plus, afin que l'admission et l'hébergement le sachent sans ressaisie.

## Validation au regard du besoin
- **A.4.3** : « synchronisation bidirectionnelle avec le système d'admission pour l'identification des porteurs ». Sens entrant livré
  (ST-01 ADT, ST-05 alerte à l'admission d'un porteur) ; sens sortant absent : critère ⛔ (Q-04 « souhaitable », Q-81).
- **EF-006** : porteurs suivis « tout au long de leur parcours ».
- Décision : [ADR 0038](../../../adr/0038-statut-porteur-vers-l-admission.md).

## Hypothèses (à confirmer : Q-81)
| ID | Hypothèse |
|---|---|
| H-1 | Le message est un HL7 v2 `ADT^A08` (mise à jour du patient) portant un `OBX` « PORTEUR » : agent, statut `F` au début, `D` à la fin, date du mouvement. |
| H-2 | Le patient est désigné par son **numéro de dossier** dans l'installation de son **séjour en cours** ; sans séjour en cours, la transmission passe en exception « données incomplètes ». |
| H-3 | L'envoi est activé par le tenant (désignation, faux par défaut) ; l'adresse et le jeton sont fournis par l'exploitation (une destination pour l'organisme). |
| H-4 | Chaque déclaration et chaque levée de portage produit une transmission ; une correction n'existe pas (un portage levé l'est définitivement, ST-05). |

## Règles vérifiables
1. Désignation : `portagesVersAdmission` lu et enregistré avec le déclencheur SI-SPIN (`/api/v1/transmissions/designation`) ; absent = faux.
2. Une déclaration de portage, désignation active : une transmission `ADMISSION` « en attente » est préparée dans la même transaction.
3. Une levée de portage : une seconde transmission (mouvement « FIN »).
4. Désignation inactive : aucune transmission.
5. Destination sans adresse : la transmission reste en attente, revue chaque heure (motif `destination-non-configuree`).
6. Accusé `MSA|AA` : transmise ; `AE`/`AR` ou 4xx : exception avec le motif ; 5xx ou réseau : reprise espacée.
7. La file des transmissions indique la nature (décision de cas ou portage) de chaque élément.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** l'envoi activé et un séjour en cours, **lorsque** un portage est déclaré, **alors** une transmission `ADMISSION` « portage » est en attente. |
| CA-2 | **Étant donné** ce portage, **lorsqu'il** est levé, **alors** une seconde transmission (fin) est préparée. |
| CA-3 | **Étant donné** l'envoi non activé, **alors** aucune transmission n'est préparée. |
| CA-4 | **Étant donné** une adresse d'admission, **alors** le message porte `ADT^A08`, le dossier, l'agent et le statut, et l'accusé fixe l'issue. |
| CA-5 | **Étant donné** l'écran des transmissions, **alors** la case « Renvoyer le statut de porteur au système d'admission » s'enregistre et la file nomme la nature (axe-core à 0, 4 largeurs). |

## Conception
- `alerte` : événement `PortageSignale` publié par `DeclarerPortageGestionnaire` et `LeverPortageGestionnaire`.
- `transmission` : `Charge` scellée (`ChargeTransmission`, `ChargePortage`), `DestinationTransmission.ADMISSION`, `Designation.portagesVersAdmission`,
  `PreparerTransmissionPortageGestionnaire` (séjour en cours par `RepertoireSejours`), `CanalAdmissionAdaptateur`, routage des canaux
  par destination (`CanalParDestination`), éléments HL7 communs (`MessagesHl7`).
- Client : case de la désignation, colonne « Nature » de la file.

## Reste après réponse du client
- Q-81 : format, transport et destination réels ; agents concernés ; besoin d'un renvoi pour les patients sans séjour en cours.
