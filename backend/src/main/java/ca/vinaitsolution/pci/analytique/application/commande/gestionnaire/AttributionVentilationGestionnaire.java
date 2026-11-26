package ca.vinaitsolution.pci.analytique.application.commande.gestionnaire;

/** Stratégies d'attribution des cas d'une ventilation : par séjour (ST-16 b), par intervention (ST-21, ADR 0033), par pathogène (ST-24). */
public record AttributionVentilationGestionnaire(AttributionCasGestionnaire sejours, AttributionInterventionsGestionnaire interventions,
                                                 AttributionPathogenesGestionnaire pathogenes) {
}
