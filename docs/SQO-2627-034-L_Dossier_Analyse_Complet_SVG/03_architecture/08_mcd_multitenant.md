# Modèle Multi-Tenant & Cloisonnement des Données

## Stratégie d'Isolation
- **Isolation Logique par Tenant ID** : Toutes les tables applicatives et cliniques possèdent un champ obligatoire `tenant_id` avec des règles RLS (Row Level Security) strictes au niveau de la base de données PostgreSQL.
- **Chiffrement des Données Sensibles** : Les identifiants uniques comme le **NAS** (Numéro d'Assurance Sociale) des patients font l'objet d'un chiffrement AES-256 au repos et d'un masquage dynamique selon les rôles utilisateurs.
