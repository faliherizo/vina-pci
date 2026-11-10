# Architecture de la Solution SQO-2627-034-L

## 1. Vue d'Ensemble Multi-Tenant
L'architecture de la solution s'appuie sur un modèle multi-tenant partagé à isolation logique (Row Level Security).

## 2. Protection des Données Sensibles (NAS & Patient)
- **NAS (Numéro d'Assurance Sociale)** : Chiffré au niveau applicatif et base de données.
- **Maquettes UI Vectorielles** : Disponibles dans `07_maquettes_UI/svg/` :
  - `01_maquette_recherche_patient_nas.svg`
  - `02_maquette_fiche_patient_nas.svg`

## 3. Composants applicatifs & Sécurité
- Passerelle d'API avec vérification du contexte Tenant.
- Service d'audit centralisé enregistrant la consultation des identifiants sensibles.
