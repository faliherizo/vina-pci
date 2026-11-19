package ca.vinaitsolution.pci.surveillance.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.politique.PolitiqueAcquisition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.WorkflowCas;

import java.util.Objects;
import java.util.Optional;

/**
 * Paramètres de surveillance du tenant : catalogue de ses programmes (ST-03) et workflow de ses cas (ST-02) ; aucun nom n'est
 * figé (ADR 0005).
 */
public final class ParametresSurveillance {

    static final String SEUIL_INVALIDE = "surveillance.parametres.seuil-invalide";
    static final int SEUIL_MAXIMAL = 720;

    private final LocataireId locataire;
    private Optional<CatalogueRef> programmes;
    private WorkflowCas workflow;
    private PolitiqueAcquisition acquisition = new PolitiqueAcquisition(Optional.empty());

    public ParametresSurveillance(LocataireId locataire, Optional<CatalogueRef> programmes, WorkflowCas workflow) {
        this.locataire = Objects.requireNonNull(locataire, "locataire");
        this.programmes = Objects.requireNonNull(programmes, "programmes");
        this.workflow = Objects.requireNonNull(workflow, "workflow");
    }

    /** Fixe ou retire le seuil d'acquisition nosocomiale (ST-17) : de 1 à 720 heures. */
    public void fixerSeuilNosocomial(Optional<Integer> heures) {
        Objects.requireNonNull(heures, "heures");
        if (heures.filter(valeur -> valeur < 1 || valeur > SEUIL_MAXIMAL).isPresent()) {
            throw ValidationEchouee.surLeChamp("seuilNosocomialHeures", SEUIL_INVALIDE);
        }
        acquisition = new PolitiqueAcquisition(heures);
    }

    public PolitiqueAcquisition acquisition() {
        return acquisition;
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
