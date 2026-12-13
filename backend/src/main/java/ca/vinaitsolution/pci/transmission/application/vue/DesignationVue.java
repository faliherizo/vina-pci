package ca.vinaitsolution.pci.transmission.application.vue;

import java.util.List;
import java.util.Optional;

/**
 * État déclencheur et programmes déclarables (identifiants de valeurs de catalogue du tenant) ; renvoi des portages (ST-28) ;
 * déclarations SI-SPIN saisies à la main (ST-76).
 */
public record DesignationVue(Optional<String> etatDeclencheur, List<String> programmes, boolean portagesVersAdmission,
                             boolean declarationsManuelles) {

    public DesignationVue {
        programmes = List.copyOf(programmes);
    }
}
