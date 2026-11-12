package ca.vinaitsolution.pci.surveillance.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;

import java.util.Objects;
import java.util.Optional;

/** Paramètres de surveillance du tenant : le catalogue de ses programmes (aucun nom figé, ADR 0005). */
public final class ParametresSurveillance {

    private final LocataireId locataire;
    private Optional<CatalogueRef> programmes;

    public ParametresSurveillance(LocataireId locataire, Optional<CatalogueRef> programmes) {
        this.locataire = Objects.requireNonNull(locataire, "locataire");
        this.programmes = Objects.requireNonNull(programmes, "programmes");
    }

    public static ParametresSurveillance initiaux(LocataireId locataire) {
        return new ParametresSurveillance(locataire, Optional.empty());
    }

    public void designer(Optional<CatalogueRef> catalogue) {
        programmes = Objects.requireNonNull(catalogue, "catalogue");
    }

    public LocataireId locataire() {
        return locataire;
    }

    public Optional<CatalogueRef> programmes() {
        return programmes;
    }
}
