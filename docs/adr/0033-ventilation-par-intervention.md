# ADR 0033 — Ventilation des taux par intervention : précisions saisies et attribution par fenêtre

- **Statut :** Accepté (24 novembre 2026, hypothèse en attente de Q-79, Q-37, Q-60) · **Story :** [ST-21](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-21/01_story_et_analyse.md)
- **Précisé par :** [ADR 0046](0046-chirurgien-designe-par-le-referentiel.md) (ST-37, réponse C-71) : le chirurgien n'est plus saisi en
  texte libre ; c'est une valeur du catalogue désigné par le tenant, et seul son code est conservé. L'attribution par fenêtre reste
  inchangée.

## Contexte
A.1.7.3 et A.4.7 (obligatoires) demandent les numérateurs, dénominateurs et taux d'infections de sites opératoires par type de
chirurgie et par chirurgien. Les interventions sont des expositions saisies (ST-03 bis) ; aucune interface du bloc opératoire n'est
confirmée (Q-60). Les taux sont ventilés par le module `analytique` à travers des ports publiés (ADR 0027 : ventilation par séjour).

## Options
1. **Précisions sur l'exposition et port publié `VentilationInterventions`** : chirurgien et type saisis sur l'exposition ; un cas est
   attribué à l'intervention la plus récente du patient dans une fenêtre de 30 jours ; le module `exposition` rend les valeurs et le
   dénombrement par valeur, sans exposer ses tables.
2. **Lien explicite cas → intervention** saisi par la conseillère à la déclaration du cas.
3. **Attendre l'interface GIC** (Q-60).

## Décision
**Option 1.** Elle respecte l'isolation des modules (port publié, vues neutres), ne demande aucune saisie supplémentaire sur le cas,
et suit la pratique de surveillance des ISO (fenêtre de 30 jours après l'intervention). L'option 2 alourdit chaque déclaration et ne
s'applique pas aux cas nés d'un résultat de laboratoire ; l'option 3 laisse deux exigences obligatoires non satisfaites au dépôt.

## Conséquences
- La fenêtre (30 jours) est une constante de la stratégie d'attribution ; si le client exige 90 jours pour les implants, elle deviendra
  un paramètre du type d'exposition (donnée du tenant), sans changer le port.
- Un cas sans intervention attribuable est compté « non attribué », comme un cas sans séjour dans la ventilation par séjour.
- Le taux par pathogène n'est pas couvert par cet axe : ST-24 l'ajoute comme axe distinct (`PATHOGENE`), à partir des organismes du
  résultat qui a déclenché le cas, sur le dénominateur du taux global (hypothèse Q-83).
