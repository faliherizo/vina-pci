# Modèle Conceptuel de Données (MCD) Global & Enrichi

## Entités Principales
1. **Tenant (Établissement / Centre de Santé)**
   - `id` (PK)
   - `nom`
   - `parametres_isolement`
2. **Patient / Usager (Entité Enrichie)**
   - `id` (PK)
   - `tenant_id` (FK)
   - `nas` (Numéro d'Assurance Sociale - chiffré et audité)
   - `dossier_medical_id`
   - `donnees_demographiques`
3. **Séjour / Épisode de Soins**
   - `id` (PK)
   - `patient_id` (FK)
   - `date_admission`
   - `statut`
