# ST-07 — Diagramme de séquence

```mermaid
sequenceDiagram
  participant S as Surveillance (CasConfirme)
  participant BE as Boîte d'envoi
  participant D as Distributeur planifié (par tenant)
  participant AD as AdaptateurSiSpin
  participant SP as SI-SPIN
  S->>BE: écrire (même transaction)
  D->>BE: lots dus (par tenant)
  D->>AD: transmettre
  AD->>SP: envoi
  alt accusé positif
    D->>BE: marquer traité
  else échec
    D->>BE: replanifier (tentatives + 1)
  end
```
