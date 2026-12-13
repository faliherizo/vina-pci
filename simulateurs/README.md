# Simulateurs des systèmes externes (ST-44)

Démontrer et éprouver les interfaces de la plateforme PCI **sans environnement d'essai** des systèmes réels (B.7.3, B.7.20 ;
questionnaire [Q-98, Q-99, Q-106](../docs/SQO-2627-034-L_Dossier_Analyse/06_questions_client/04_questionnaire_dependances_externes.md)).
Données **fictives** seulement ; le serveur refuse de démarrer avec `NODE_ENV=production`. Aucune dépendance npm.

## Destinataires simulés (HTTP)

| Chemin | Simule | Accepte | Exige |
|---|---|---|---|
| `POST /si-spin` | SI-SPIN (INSPQ), canal provisoire de l'[ADR 0022](../docs/adr/0022-canal-si-spin-provisoire.md) | `ORU^R01` HL7 v2.5, `x-application/hl7-v2+er7` | jeton porteur, `MSH-10`, `PID-3`, `PID-7` (AAAAMMJJ), `PID-8`, `OBR-2`, `OBX` PROGRAMME et ETAT |
| `POST /admission` | Système d'admission (renvoi du statut de porteur, ADR 0038) | `ADT^A08` | jeton porteur, `MSH-10`, `PID-3`, `OBX` PORTEUR |

Réponse : accusé HL7 synchrone, `MSA|AA` (accepté), `MSA|AR` (mal formé, motif nommant le champ), `MSA|AE` (refus métier, mode
« refuser »), ou `503` (mode « indisponible », la plateforme reprend plus tard). Une même `Idempotency-Key` rend le même accusé.

Pilotage des essais (jamais exposé hors du poste : port publié sur `127.0.0.1` seulement) :
- `POST /_essai/mode` `{"destination":"si-spin","mode":"refuser","texte":"…"}` — modes `accepter`, `refuser`, `indisponible` ;
- `GET /_essai/journal` — métadonnées reçues (destination, contrôle, type, issue, moment), **jamais** un champ du patient ;
- `POST /_essai/reinitialiser`.

Brancher la pile conteneurisée sur les simulateurs :

```bash
PCI_SI_SPIN_ADRESSE=http://simulateurs:8080/si-spin PCI_SI_SPIN_JETON=jeton-simulateurs-local \
PCI_ADMISSION_ADRESSE=http://simulateurs:8080/admission PCI_ADMISSION_JETON=jeton-simulateurs-local \
  docker compose --profile simulateurs up -d --build
PCI_E2E_SIMULATEURS=http://simulateurs:8080 docker compose --profile e2e --profile simulateurs run --rm e2e tests/st44-simulateurs.spec.ts
```

## Systèmes sources émetteurs (MLLP)

`npm run emettre -- <scénario> [--hote 127.0.0.1] [--port 25751] [--etablissement E2E-MLLP] [--unite URG] [--unite-destination MED] [--acte 1VG87LA] [--chirurgien CHIR-SIM] [--clinique CLIN-SIM]`
envoie à l'écouteur MLLP de la plateforme les messages fictifs d'un scénario ([donnees/scenarios.json](donnees/scenarios.json)) et
affiche l'accusé de chacun. Sans scénario : la liste.

| Scénario | Système | Messages |
|---|---|---|
| `eclinibase-admission` | eClinibase, ADT consolidé (B.7.5) | `ADT^A01` |
| `eclinibase-sejour` | eClinibase | `A01`, `A02`, `A03` d'un même séjour |
| `medurge-urgence` | Medurge, visite à l'urgence transmise par le flux ADT d'eClinibase (E-113, ST-71) | `ADT^A04` classe `E` |
| `silp-resultat` | SIL-P | `A01` puis `ORU^R01` (culture positive) |
| `bloc-acte` | Dossier opératoire | `A01` puis `BAR^P12` (un acte `PR1`, ST-46) |
| `erdv-rendez-vous` | eRDV (D-101) | `A01`, puis `SIU^S12` (rendez-vous à J+7, clinique `AIL-3`), `S13` (déplacé à J+8) et `S15` (annulé), ST-51 |

L'installation et le connecteur visés doivent exister dans le tenant (écran Intégration ; l'écouteur de la pile sert le connecteur
`E2E-MLLP`). GIC et Renal insight (actes `PR1`) arrivent avec ST-46.

## Tests

`npm test` (ou `outils/tests.sh simulateurs:test`) : tests `node:test`, couverture ≥ 96 % lignes, ≥ 92 % branches. Deux
fichiers sont exclus de la couverture, chacun pour son motif : `src/serveur.js`, point d'entrée du conteneur (lecture de
l'environnement, démarrage) ; `src/emettre.js`, point d'entrée de la ligne de commande (lecture des options, affichage). Toute
décision vit dans les modules testés (`hl7`, `destinataires`, `http`, `mllp`, `scenarios`).
