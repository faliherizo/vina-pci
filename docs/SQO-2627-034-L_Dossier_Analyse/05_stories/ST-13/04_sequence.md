# ST-13 — Diagramme de séquence

```mermaid
sequenceDiagram
  actor A as Administrateur du tenant
  actor C as Conseillère PCI
  participant REF as TypeIdentifiantController
  participant PAT as PatientController
  participant AUD as Journal de consultation
  A->>REF: POST /api/v1/referentiels/types-identifiant (NAS, LUHN, ELEVEE, inactif)
  A->>REF: activation avec justification
  C->>PAT: POST /api/v1/patients (identifiants)
  PAT->>PAT: valider (stratégie du type), chiffrer, empreinte
  C->>PAT: GET /api/v1/patients/{id}
  PAT-->>C: identifiants masqués
  C->>PAT: POST …/identifiants/{id}/demasquage {motif}
  PAT->>AUD: DEMASQUAGE_IDENTIFIANT (même transaction)
  PAT-->>C: valeur (no-store)
```
