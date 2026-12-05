# ST-44 — Simulateurs des systèmes externes

| Épopée | Modules | Exigences |
|---|---|---|
| Interopérabilité | projet `simulateurs/` (hors application), E2E | B.7.1, B.7.3, B.7.5, B.7.18, B.7.20 ; réponses C-43, C-52 ; Q-98, Q-99, Q-103, Q-106 |

## Récit
En tant qu'équipe de réalisation, je veux des **simulateurs** de SI-SPIN, du système d'admission et des systèmes sources (eClinibase,
Medurge, SIL-P), afin de démontrer de bout en bout les interfaces de la plateforme, et d'en éprouver les accusés, refus et reprises,
sans attendre les environnements d'essai de l'INSPQ et de l'engin d'interface.

## Validation au regard du besoin
- **B.7.3** exige de démontrer un transfert SI-SPIN « éprouvé » ; l'INSPQ n'est pas encore joint (C-43, Q-98). La plateforme envoie
  déjà un `ORU^R01` provisoire (ADR 0022) ; sans destinataire, la transmission reste « en attente » (ST-07 a). Un simulateur fidèle au
  message provisoire rend la démonstration possible (Q-99) et isole le format dans une table à changer à la réception du contrat.
- **B.7.20** : toute interface est testée en environnement d'essai avant la production ; les simulateurs en tiennent lieu jusqu'à
  l'ouverture de ceux de l'organisme (Q-106).
- Les simulateurs sont des **outils d'essai**, pas des composants livrés : données fictives, refus de démarrer en production, port
  publié sur le seul poste, journal sans renseignement de patient.

## Conception
- Projet Node.js sans dépendance (`node:http`, `node:net`, `node:test`), même modèle que le bac à sable Entra (MT-12) ; image
  `pci-simulateurs:local`, profil Docker `simulateurs` (lecture seule, aucune capacité).
- **Destinataires** : `POST /si-spin` (`ORU^R01`) et `POST /admission` (`ADT^A08`) ; jeton porteur ; type et champs obligatoires
  contrôlés (table `DESTINATIONS`) ; accusé `MSA` AA, AR (champ nommé), AE (mode « refuser ») ou 503 (mode « indisponible ») ;
  idempotence par `Idempotency-Key` ; pilotage par `/_essai/*`.
- **Émetteurs** : `npm run emettre -- <scénario>` envoie des messages fictifs en MLLP (eClinibase A01/A02/A03, Medurge A04, SIL-P
  ORU, dossier opératoire BAR^P12 de ST-46), avec un contrôle par message et un patient commun au scénario.
- La plateforme n'est pas modifiée : `PCI_SI_SPIN_ADRESSE`, `PCI_ADMISSION_ADRESSE` et leurs jetons sont passés à l'API par
  `docker-compose.yml` (vides par défaut).

## Règles vérifiables
| ID | Règle | Test |
|---|---|---|
| R-1 | Un `ORU^R01` complet reçoit `MSA|AA` avec le contrôle reçu ; un `ADT^A08` avec `OBX` PORTEUR aussi. | `destinataires.test.js` |
| R-2 | Un champ obligatoire absent (`PID-7`, `PID-8`, `OBR-2`, `OBX` ETAT…) ou un autre type donne `AR` en nommant le champ. | `destinataires.test.js` |
| R-3 | Jeton absent ou faux : 401 ; corps non ER7 : 415 ; corps trop grand : 413 ; rien n'est consigné. | `destinataires.test.js`, `http.test.js` |
| R-4 | Mode « refuser » : `AE` et le texte choisi ; « indisponible » : 503 ; la réinitialisation rétablit « accepter ». | `destinataires.test.js` |
| R-5 | Le journal ne contient que des métadonnées, jamais le dossier, la date de naissance ni le sexe ; borné à 1 000 entrées. | `destinataires.test.js` |
| R-6 | Les scénarios se rendent sans champ manquant, un contrôle par message, le même dossier d'un bout à l'autre. | `scenarios.test.js` |
| R-7 | L'émetteur MLLP rend l'accusé, même fragmenté ; connexion fermée, muette ou refusée : erreur explicite. | `mllp.test.js` |
| R-8 | Bout en bout : la décision d'un cas est transmise au simulateur et passe à TRANSMISE ; un refus `AE` la met en EXCEPTION avec le motif reçu. | `st44-simulateurs.spec.ts` (pile avec profil `simulateurs`) |

## Hors périmètre
- GIC et Renal insight : ils émettent des actes (`PR1`) que la plateforme ne reçoit pas encore (ST-46).
- Format définitif SI-SPIN (INSPQ, Q-98) : seule la table `DESTINATIONS` et l'adaptateur `CanalSiSpinAdaptateur` changeront.

## Statut
Livrée le 5 décembre 2026 (`feature/st44-simulateurs`, fusionnée dans develop).

- **Simulateurs** : 50 tests verts, couverture à 100 % des lignes et 99,29 % des branches.
- **Scénario `bloc-acte`** : admission puis `BAR^P12`, pour démontrer la réception des actes de ST-46.
- **E2E** : `st44-simulateurs.spec.ts` (acceptation MSA AA, refus MSA AE) et `st07a-transmissions.spec.ts` verts à 1 280 px. Exécution
  contre l'API locale (port 8092) et le simulateur lancé sous Node sur le port 8097, variables `PCI_SI_SPIN_*` et
  `PCI_E2E_SIMULATEURS` exportées.
  - Correction du test : la spécification déclare la correspondance du sexe pour le système source `ECLINIBASE`. Sans elle,
    l'admission part en exception (`patient.sexe-sans-correspondance`, ST-13 bis).
  - Correction du test : l'outil qui envoie l'admission vérifie le statut `TRAITE`, et non le seul code HTTP 200.
- **Non exécutés** : la même spécification contre la pile conteneurisée (profil `simulateurs`) et la suite E2E complète (nuit ou fin
  de semaine).
