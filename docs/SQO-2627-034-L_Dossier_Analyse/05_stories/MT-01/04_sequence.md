# MT-01 — Diagramme de séquence

```mermaid
sequenceDiagram
  actor U as Utilisateur du tenant
  participant S as Chaîne de sécurité (commun)
  participant V as ValidateurLocataireActif
  participant R as RegistreLocataires (module locataire)
  participant M as Module métier
  U->>S: requête + jeton (locataire = T)
  S->>V: valider(jeton)
  V->>R: estActif(T)
  alt inconnu ou suspendu
    V-->>U: 401 (échec fermé)
  else actif
    S->>M: requête autorisée (permissions du jeton, sans plateforme.*)
  end
  actor O as Opérateur plateforme
  O->>S: POST /api/v1/plateforme/locataires/{id}/suspension (portee = plateforme)
  S->>M: SuspendreLocataireGestionnaire → statut SUSPENDU
  Note over U,R: la requête suivante de T est refusée
