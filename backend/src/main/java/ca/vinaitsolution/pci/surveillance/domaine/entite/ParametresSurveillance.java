package ca.vinaitsolution.pci.surveillance.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.WorkflowCas;

import java.util.Objects;
import java.util.Optional;

/**
 * Paramètres de surveillance du tenant : catalogue de ses programmes (ST-03) et workflow de ses cas (ST-02) ; aucun nom n'est
 * figé (ADR 0005).
 */
public final class ParametresSurveillance {

    private final LocataireId locataire;
    private Optional<CatalogueRef> programmes;
    private WorkflowCas workflow;

    public ParametresSurveillance(LocataireId locataire, Optional<CatalogueRef> programmes, WorkflowCas workflow) {
        this.locataire = Objects.requireNonNull(locataire, "locataire");
        this.programmes = Objects.requireNonNull(programmes, "programmes");
        this.workflow = Objects.requireNonNull(workflow, "workflow");
    }

    public static ParametresSurveillance initiaux(LocataireId locataire) {
        return new ParametresSurveillance(locataire, Optional.empty(), WorkflowCas.vide());
    }

    public void designer(Optional<CatalogueRef> catalogue) {
        programmes = Objects.requireNonNull(catalogue, "catalogue");
    }

    public void configurer(WorkflowCas nouveau) {
        workflow = Objects.requireNonNull(nouveau, "nouveau");
    }

    public LocataireId locataire() {
        return locataire;
    }

    public Optional<CatalogueRef> programmes() {
        return programmes;
    }

    public WorkflowCas workflow() {
        return workflow;
    }
}
