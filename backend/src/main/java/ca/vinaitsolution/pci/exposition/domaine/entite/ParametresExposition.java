package ca.vinaitsolution.pci.exposition.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Denombrements;

import java.util.Objects;
import java.util.Optional;

/** Catalogue des types d'exposition désigné et modes de dénombrement (règle 3) ; changer de catalogue efface les modes. */
public final class ParametresExposition {

    private final LocataireId locataire;
    private Optional<CatalogueRef> types;
    private Denombrements denombrements;

    public ParametresExposition(LocataireId locataire, Optional<CatalogueRef> types, Denombrements denombrements) {
        this.locataire = Objects.requireNonNull(locataire, "locataire");
        this.types = Objects.requireNonNull(types, "types");
        this.denombrements = Objects.requireNonNull(denombrements, "denombrements");
    }

    public static ParametresExposition initiaux(LocataireId locataire) {
        return new ParametresExposition(locataire, Optional.empty(), Denombrements.AUCUN);
    }

    public void designer(Optional<CatalogueRef> catalogue) {
        Objects.requireNonNull(catalogue, "catalogue");
        if (!catalogue.equals(types)) {
            denombrements = Denombrements.AUCUN;
        }
        types = catalogue;
    }

    public void definir(Denombrements nouveaux) {
        denombrements = Objects.requireNonNull(nouveaux, "nouveaux");
    }

    public LocataireId locataire() {
        return locataire;
    }

    public Optional<CatalogueRef> types() {
        return types;
    }

    public Denombrements denombrements() {
        return denombrements;
    }
}
