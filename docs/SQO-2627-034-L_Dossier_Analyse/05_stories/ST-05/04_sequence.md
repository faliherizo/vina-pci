# ST-05 — Diagramme de séquence

```mermaid
sequenceDiagram
  participant P as Parcours (AdmettreGestionnaire, PasserGestionnaire)
  participant E as Publicateur (unité de travail, ADR 0012)
  participant A as MouvementEnregistreEcouteur (alerte)
  participant G as EmettreAlertesGestionnaire
  participant R as AlerteRepository
  P->>E: MouvementEnregistre(locataire, patient, séjour, installation, nature, moment)
  E->>A: même transaction
  A->>G: EmettreAlertesCommande
  G->>R: portages actifs du patient à la date du mouvement
  loop chaque portage actif
    G->>R: alerte existe (portage, séjour, moment) ? sinon ajouter
  end
  actor C as Conseillère PCI
  C->>R: GET /api/v1/alertes (portée alerte.lire)
  C->>R: POST /api/v1/alertes/{id}/accuse → 204, 404 hors portée, 422 déjà accusée
```
