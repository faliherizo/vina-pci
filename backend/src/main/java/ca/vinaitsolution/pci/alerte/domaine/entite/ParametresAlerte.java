package ca.vinaitsolution.pci.alerte.domaine.entite;

import ca.vinaitsolution.pci.alerte.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Objects;
import java.util.Optional;

/** Catalogues désignés par le tenant : agents (BMR) et motifs de fin de portage ; aucun agent n'est figé (ADR 0005). */
public final class ParametresAlerte {

    private final LocataireId locataire;
    private Designation designation;

    /** Catalogues des agents et des motifs de fin (vides : non désignés). */
    public record Designation(Optional<CatalogueRef> agents, Optional<CatalogueRef> motifsFin) {

        public static final Designation AUCUNE = new Designation(Optional.empty(), Optional.empty());

        public Designation {
            Objects.requireNonNull(agents, "agents");
            Objects.requireNonNull(motifsFin, "motifsFin");
        }
    }

    public ParametresAlerte(LocataireId locataire, Designation designation) {
        this.locataire = Objects.requireNonNull(locataire, "locataire");
        this.designation = Objects.requireNonNull(designation, "designation");
    }

    public static ParametresAlerte initiaux(LocataireId locataire) {
        return new ParametresAlerte(locataire, Designation.AUCUNE);
    }

    public void designer(Designation nouvelle) {
        designation = Objects.requireNonNull(nouvelle, "nouvelle");
    }

    public LocataireId locataire() {
        return locataire;
    }

    public Designation designation() {
        return designation;
    }
}
