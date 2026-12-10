package ca.vinaitsolution.pci.locataire.application.vue;

import java.util.List;

/** Vue d'ensemble de la plateforme (ST-65, CA-1) : décompte des tenants et adoption de chaque module. */
public record SynthesePlateformeVue(long locataires, long actifs, long suspendus, List<AdoptionModuleVue> modules) {

    public SynthesePlateformeVue {
        modules = List.copyOf(modules);
    }
}
