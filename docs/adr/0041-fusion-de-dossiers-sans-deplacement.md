# ADR 0041 — Fusion de dossiers patient appliquée automatiquement, par chaînage et sans déplacement de données

- **Statut :** Accepté (4 décembre 2026) · **Story :** [ST-38](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-38/01_story_et_analyse.md)

## Contexte
La réponse 76 de l'addenda 03 demande de **recevoir et gérer les fusions** de dossiers ; la validation est faite dans eClinibase.
La plateforme refusait tout `A40` (validation humaine exigée). Les données d'un patient sont réparties dans une dizaine de modules
(séjours, portages, résultats, expositions, décès, précautions, événements, cas), chacun propriétaire de ses tables (règle 5 :
aucun module ne touche les tables d'un autre). Une fusion doit pouvoir être **défaite** par le pilote.

## Options
1. **Déplacer les données** de l'absorbé vers le survivant dans chaque module (événement `PatientsFusionnes`) : vue immédiatement
   consolidée, mais la défusion exige de mémoriser, module par module, chaque ligne déplacée ; les fusions en chaîne rendent la
   défusion ambiguë.
2. **Chaîner les dossiers sans rien déplacer** : une fusion est un enregistrement (survivant, absorbé, origine, moment, défusion
   éventuelle) ; le survivant final d'un dossier se calcule en suivant les fusions actives ; la défusion désactive l'enregistrement.
3. **Refuser toujours** (statu quo) : contraire à la réponse 76.

## Décision
**Option 2.**
- `patient.fusion` (Spring Data JPA, ADR 0039) ; le domaine (`FusionPatients`, `ResolutionSurvivant`) ramène survivant et absorbé à
  leur survivant final avant d'enregistrer : une fusion déjà acquise est sans effet, un cycle est impossible.
- L'intégration applique l'`A40` par le port publié `RepertoirePatients#fusionner` ; le rapprochement d'un identifiant renvoie le
  survivant final, si bien que les données reçues après la fusion vont au survivant.
- La recherche à l'écran masque les dossiers absorbés ; la fiche d'un absorbé reste lisible et désigne le survivant.
- Défusion : permission `patient.fusion.defaire`, motif obligatoire, tracée dans l'enregistrement.

## Conséquences
- **Positives** : réversible sans perte ; aucune écriture dans les autres modules ; traçabilité complète.
- **Négatives** : les données antérieures à la fusion restent sur le dossier absorbé (consultables depuis sa fiche) tant que la
  vue consolidée n'est pas livrée (ST-38 b : port d'équivalences lu par chaque module) ; les indicateurs agrégés peuvent compter
  deux patients pour une personne sur la période antérieure à la fusion.
