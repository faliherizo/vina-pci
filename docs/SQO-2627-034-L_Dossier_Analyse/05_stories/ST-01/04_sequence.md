# ST-01 — Diagramme de séquence

```mermaid
sequenceDiagram
  participant SRC as Système source (ADT / SIL-P)
  participant ESV as ESV2
  participant CON as Connecteur (integration)
  participant ID as RapprochementIdentite (port patient)
  participant PAR as Parcours / Laboratoire
  participant EXC as Exceptions
  SRC->>ESV: HL7 v2 (ADT^A01, ORU^R01)
  ESV->>CON: message (route authentifiée → tenant)
  CON->>CON: idempotence (identifiant_message)
  alt déjà reçu
    CON-->>ESV: ACK (sans retraitement)
  else nouveau
    CON->>CON: valider le schéma, traduire les codes
    alt code sans correspondance
      CON->>EXC: créer exception (code-inconnu)
    else codes traduits
      CON->>ID: rapprocher(empreintes d'identifiants)
      alt ambigu ou inconnu
        CON->>EXC: créer exception (identite)
      else patient unique
        CON->>PAR: enregistrer séjour / mouvement / résultat (provenance)
      end
    end
    CON-->>ESV: ACK
  end
```
