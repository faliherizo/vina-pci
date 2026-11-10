# ST-09 — Diagramme de séquence

```mermaid
sequenceDiagram
  actor U as Utilisateur
  participant IDP as IdP du tenant
  participant F as Filtre de sécurité
  participant D as ResolveurDroits (identite)
  participant API as Contrôleur
  U->>IDP: authentification (MFA selon politique)
  IDP-->>U: jeton (sub, locataire)
  U->>F: requête + jeton
  F->>F: valider signature, émetteur du tenant
  F->>D: permissions et portées (locataire, sub)
  alt affectation absente ou révoquée
    F-->>U: 403
  else
    F->>API: requête (ContexteLocataire, permissions)
  end
```
