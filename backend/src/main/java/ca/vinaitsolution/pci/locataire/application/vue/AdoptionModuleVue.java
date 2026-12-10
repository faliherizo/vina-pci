package ca.vinaitsolution.pci.locataire.application.vue;

import java.util.List;

/** Module dans la vue d'ensemble (ST-65, CA-1) : socle, modules requis, modules qui le requièrent, tenants où il est actif. */
public record AdoptionModuleVue(String code, boolean estSocle, List<String> dependances, List<String> dependants,
                                long locatairesActifs) {

    public AdoptionModuleVue {
        dependances = List.copyOf(dependances);
        dependants = List.copyOf(dependants);
    }
}
