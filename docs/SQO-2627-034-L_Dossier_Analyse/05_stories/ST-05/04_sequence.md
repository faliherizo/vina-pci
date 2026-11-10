# ST-05 — Diagramme de séquence

```mermaid
sequenceDiagram
  participant P as Parcours (événement MouvementEnregistre)
  participant A as AlerteEcouteur
  participant PO as PortagesActifs (port)
  participant N as Notification (configuration du tenant)
  P->>A: MouvementEnregistre(locataire, patient, installation)
  A->>PO: portages actifs du patient
  alt portage actif
    A->>A: créer ALERTE (destination)
    A->>N: notifier selon règles de diffusion (contenu minimisé)
  else aucun
    A->>A: rien
  end
```
