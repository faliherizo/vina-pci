# Synthèse des Besoins Métier - SQO-2627-034-L

## 1. Contexte & Enjeux
Le système doit supporter une architecture **Multi-Tenant** garantissant l'isolation complète des données entre les différents établissements (CIUSSS / Centres hospitaliers).

## 2. Données Métier Clés & Confidencialité
- **Entité Patient / Usager** : Fiche unique intégrant le **Numéro d'Assurance Sociale (NAS)**.
- **Sécurité du NAS** : Le NAS est soumis à un chiffrement fort (AES-256) au repos et son démasquage dans l'interface utilisateur est soumis à un privilège spécifique et consigné dans les registres d'audit.
- **Isolation Logique** : Utilisation systématique de la clef `tenant_id` sur l'ensemble des entités cliniques et administratives.

## 3. Interfaces & Maquettes
Les interfaces UI/UX sont modélisées en formats Markdown et vectoriel SVG sous `07_maquettes_UI/svg/`.
