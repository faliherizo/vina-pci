package ca.vinaitsolution.pci.analytique.application.commande.gestionnaire;

/** Stratégies d'attribution des cas d'une ventilation : par séjour (ST-16 b) et par intervention (ST-21, ADR 0033). */
public record AttributionVentilationGestionnaire(AttributionCasGestionnaire sejours, AttributionInterventionsGestionnaire interventions) {
}
