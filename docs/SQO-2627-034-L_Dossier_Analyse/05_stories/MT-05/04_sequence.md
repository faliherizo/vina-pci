# MT-05 — Séquences

## Commande de configuration journalisée
```mermaid
sequenceDiagram
    participant C as Contrôleur du module
    participant A as JournalConfigurationAspect (audit)
    participant G as Gestionnaire annoté
    participant M as Adaptateur du module
    participant J as JournalConfigurationAdaptateur
    participant DB as PostgreSQL
    C->>A: traiter(commande)
    A->>A: ouvrir la transaction (TransactionTemplate)
    A->>G: traiter(commande)
    G->>M: écrire (joint la transaction, RLS)
    M->>DB: INSERT / UPDATE
    G-->>A: résultat (identifiant éventuel)
    A->>J: ajouter(locataire, famille, objet, contenu)
    J->>DB: SELECT tête FOR UPDATE ; version de l'objet
    J->>DB: INSERT entrée (rang + 1, empreinte chaînée) ; UPDATE tête
    A-->>C: résultat (validation de la transaction)
    Note over A,DB: exception du gestionnaire ou du journal : tout est annulé, aucune entrée
```

## Vérification et export
```mermaid
sequenceDiagram
    participant U as Responsable sécurité
    participant API as JournalConfigurationController
    participant Q as ExporterJournalGestionnaire
    participant J as JournalConfigurationLecture
    U->>API: GET /api/v1/audit/configuration/export?debut&fin&format
    API->>Q: traiter(requête)
    Q->>J: entrées de la période (≤ 10 000) et chaîne complète
    Q->>Q: vérifier la chaîne (premier rang altéré)
    Q-->>API: fichier (CSV ou JSON) + vérification
    API-->>U: pièce jointe ; entrée « audit.journal.exporter » ajoutée
```
