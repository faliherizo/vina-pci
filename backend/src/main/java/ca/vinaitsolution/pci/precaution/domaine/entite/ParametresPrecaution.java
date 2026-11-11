package ca.vinaitsolution.pci.precaution.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.RolePrecaution;

import java.util.Objects;
import java.util.Optional;

/**
 * Paramètres des précautions propres au tenant (ST-04, règle 7) : quels catalogues fournissent les types, les motifs et les
 * motifs de levée. Rien n'est nommé par le logiciel ; un catalogue non désigné ne propose aucune valeur.
 */
public final class ParametresPrecaution {

    private final LocataireId locataire;
    private Designation designation;

    /** Catalogues désignés ; vide : non désigné. */
    public record Designation(Optional<CatalogueRef> types, Optional<CatalogueRef> motifs, Optional<CatalogueRef> motifsLevee) {

        public Designation {
            Objects.requireNonNull(types, "types");
            Objects.requireNonNull(motifs, "motifs");
            Objects.requireNonNull(motifsLevee, "motifsLevee");
        }

        /** Le catalogue que le tenant a désigné pour ce rôle, s'il l'a fait. */
        public Optional<CatalogueRef> catalogue(RolePrecaution role) {
            return switch (role) {
                case TYPE -> types;
                case MOTIF -> motifs;
                case MOTIF_LEVEE -> motifsLevee;
            };
        }
    }

    public ParametresPrecaution(LocataireId locataire, Designation designation) {
        this.locataire = Objects.requireNonNull(locataire, "locataire");
        this.designation = Objects.requireNonNull(designation, "designation");
    }

    public static ParametresPrecaution initiaux(LocataireId locataire) {
        return new ParametresPrecaution(locataire, new Designation(Optional.empty(), Optional.empty(), Optional.empty()));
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
