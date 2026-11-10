# Maquette UI 01 : Recherche et Gestion des Patients (Multi-Tenant & NAS)

```
+---------------------------------------------------------------------------------------------------+
|  [Logo Santé System]   Tenant Actuel: [ CIUSSS Capitale-Nationale v ]       Utilisateur: Dr. Tremblay  |
+---------------------------------------------------------------------------------------------------+
|  Recherche de Patient / Usager                                                                    |
|                                                                                                   |
|  [ Critères de recherche ]                                                                        |
|  Nom / Prénom:   [ Tremblay, Jean           ]    NAS (Numéro d'Assurance Sociale): [ ***-***-890 ]    |
|  Date de naiss.: [ 1985-04-12             ]    N° Dossier / NAM:                [ TREJ85041201 ]    |
|                                                                                                   |
|  [ Rechercher ]  [ Réinitialiser ]                                                               |
+---------------------------------------------------------------------------------------------------+
|  Résultats de la recherche (Isolation Tenant ID: 104)                                             |
+--------------------+------------+---------------+---------------+--------------------+------------+
| N° Dossier         | Nom, Prénom| Date Naissance| NAS (Masqué)  | Établissement      | Actions    |
+--------------------+------------+---------------+---------------+--------------------+------------+
| TREJ85041201       | Tremblay, J| 1985-04-12    | XXX-XXX-890   | Hôpital St-Sacrement[ Consulter ]|
| TREM12059002       | Tremblay, M| 1990-05-12    | XXX-XXX-112   | CHUL               | [ Consulter ]|
+--------------------+------------+---------------+---------------+--------------------+------------+
|                                                                                                   |
|  Note de Sécurité & Audit:                                                                        |
|  - Le démasquage complet du NAS nécessite un motif de consultation consigné au registre d'audit. |
+---------------------------------------------------------------------------------------------------+
```
