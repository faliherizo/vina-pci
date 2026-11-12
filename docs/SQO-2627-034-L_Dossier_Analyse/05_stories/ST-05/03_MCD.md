# ST-05 — MCD local

Extrait du [MCD global validé](../../03_architecture/03_mcd_global.md) limité à ce récit. `locataire_id` est présent sur chaque
entité (omis du diagramme) ; tout attribut de type, catégorie ou motif référence une valeur de catalogue du tenant.

```mermaid
erDiagram
  PATIENT ||--o{ PORTAGE : "est porteur"
  VALEUR_CATALOGUE ||--o{ PORTAGE : "agent, motif de fin"
  CAS |o--o{ PORTAGE : "fonde (facultatif)"
  PORTAGE ||--o{ ALERTE : declenche
  SEJOUR ||--o{ ALERTE : "mouvement à l'origine"
  INSTALLATION ||--o{ ALERTE : destinataire
```

| Entité | Attributs propres |
|---|---|
| PORTAGE | agent, début, cas cité (facultatif), déclaré par, déclaré le ; à la levée : fin, motif de fin, levé par, levé le |
| ALERTE | portage, patient, installation, séjour, nature et moment du mouvement, émise le, accusée par, accusée le |
