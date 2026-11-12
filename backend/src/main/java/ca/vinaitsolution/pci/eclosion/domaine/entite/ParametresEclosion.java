package ca.vinaitsolution.pci.eclosion.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ReglesSignal;

import java.util.Objects;
import java.util.Optional;

/**
 * Paramètres du tenant (ST-06, ADR 0005) : catalogues désignés (catégories, agents, mesures, programmes) et règles de signal.
 * Changer le catalogue des programmes efface les règles, qui en citaient les valeurs.
 */
public final class ParametresEclosion {

    private final LocataireId locataire;
    private Designation designation;
    private ReglesSignal regles;

    /** Catalogues désignés (vides : non désignés). */
    public record Designation(Optional<CatalogueRef> categories, Optional<CatalogueRef> agents, Optional<CatalogueRef> mesures,
                              Optional<CatalogueRef> programmes) {

        public static final Designation AUCUNE = new Designation(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty());

        public Designation {
            Objects.requireNonNull(categories, "categories");
            Objects.requireNonNull(agents, "agents");
            Objects.requireNonNull(mesures, "mesures");
            Objects.requireNonNull(programmes, "programmes");
        }
    }

    public ParametresEclosion(LocataireId locataire, Designation designation, ReglesSignal regles) {
        this.locataire = Objects.requireNonNull(locataire, "locataire");
        this.designation = Objects.requireNonNull(designation, "designation");
        this.regles = Objects.requireNonNull(regles, "regles");
    }

    public static ParametresEclosion initiaux(LocataireId locataire) {
        return new ParametresEclosion(locataire, Designation.AUCUNE, ReglesSignal.AUCUNE);
    }

    public void designer(Designation nouvelle) {
        Objects.requireNonNull(nouvelle, "nouvelle");
        if (!nouvelle.programmes().equals(designation.programmes())) {
            regles = ReglesSignal.AUCUNE;
        }
        designation = nouvelle;
    }

    public void definir(ReglesSignal nouvelles) {
        regles = Objects.requireNonNull(nouvelles, "nouvelles");
    }

    public LocataireId locataire() {
        return locataire;
    }

    public Designation designation() {
        return designation;
    }

    public ReglesSignal regles() {
        return regles;
    }
}
