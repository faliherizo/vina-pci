package ca.vinaitsolution.pci.analytique.application.commande.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.port.StrategieVentilation;
import ca.vinaitsolution.pci.analytique.domaine.valeur.AxeVentilation;

import java.util.Map;
import java.util.Optional;

/**
 * Stratégies d'attribution des cas d'une ventilation : par séjour (ST-16 b), par intervention (ST-21, ADR 0033), par pathogène (ST-24),
 * et stratégies autonomes par axe (ST-36) : un nouvel axe s'ajoute par une entrée de la configuration, sans modifier l'aiguillage du
 * calcul.
 */
public record AttributionVentilationGestionnaire(AttributionCasGestionnaire sejours, AttributionInterventionsGestionnaire interventions,
                                                 AttributionPathogenesGestionnaire pathogenes,
                                                 Map<AxeVentilation, StrategieVentilation> autonomes) {

    public AttributionVentilationGestionnaire {
        autonomes = Map.copyOf(autonomes);
    }

    /** La stratégie autonome de cet axe, s'il en a une. */
    public Optional<StrategieVentilation> autonome(AxeVentilation axe) {
        return Optional.ofNullable(autonomes.get(axe));
    }
}
