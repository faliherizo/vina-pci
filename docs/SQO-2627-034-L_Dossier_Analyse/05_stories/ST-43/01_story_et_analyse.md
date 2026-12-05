# ST-43 — Questionnaire : accès aux données (B.2.5) et dépendances externes

| Épopée | Modules | Exigences |
|---|---|---|
| Interopérabilité, extraction | aucun (documentation) | B.2.5, B.2.4, B.7.3, B.7.13, B.7.20, B.7.26, B.8, B.9.1, B.10.10, B.10.11 ; réponses C-28, C-43, C-52, C-63, C-79 |

## Récit
En tant que responsable de l'offre, je veux envoyer à Santé Québec Outaouais un questionnaire **fermé**, chaque question citant les
exigences en cause et proposant une solution, afin de lever les dernières dépendances externes avant le dépôt sans promettre un
accès ODBC qui affaiblirait la protection des renseignements de santé.

## Validation au regard du besoin
- **B.2.5** (souhaitable) entre en conflit avec des exigences **obligatoires** : B.10.10 (nom et NAM illisibles des administrateurs,
  réponse C-63), B.9.1 (toute lecture identifiée), B.8 (autorisations), B.10.11 (communication chiffrée). Une réponse argumentée,
  avec une solution de rechange, vaut mieux qu'un « non » ou qu'une promesse contraire au reste de la grille.
- **SI-SPIN** (B.7.3) : hors ESV2, avec l'INSPQ (C-43) ; format et transport inconnus. **GIC, Renal insight, Medurge** : phase 2
  (C-52). **Système maison** : colonnes inconnues (Q-85). Chaque dépendance se démontre en attendant contre un **simulateur**
  (ST-44) et se règle par une question fermée.
- Date limite utile des questions : 14 décembre 2026 (Régie 1.03.01, cinq jours ouvrables avant le dépôt du 22 décembre).

## Livrables
- [Questionnaire](../../06_questions_client/04_questionnaire_dependances_externes.md) : Q-95 à Q-106, chacune avec l'hypothèse
  retenue sans réponse.
- [ADR 0049](../../../adr/0049-extraction-excel-par-api-plutot-qu-odbc.md) : extraction par un flux de l'API et une clé personnelle
  journalisée, plutôt que par ODBC ; entrepôt dé-identifié en option.
- Registre des questions, décisions en attente (D-2 tranchée, D-3 complétée) et carnet des stories (ST-44 à ST-47) mis à jour.

## Règles vérifiables
| ID | Règle | Vérification |
|---|---|---|
| R-1 | Chaque question cite au moins une exigence ou une réponse d'addenda, et dit ce que nous retenons sans réponse. | Relecture du questionnaire |
| R-2 | Aucune question ne promet un accès qui contredit une exigence obligatoire. | Relecture croisée avec la grille B |
| R-3 | Toute référence pointe vers un document existant du dépôt. | Liens relatifs vérifiés |

## Statut
Réalisée le 5 décembre 2026 sur `feature/st43-questionnaire-dependances` (documentation seulement, aucun code).
