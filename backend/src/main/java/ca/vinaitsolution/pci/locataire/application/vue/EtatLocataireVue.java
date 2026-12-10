package ca.vinaitsolution.pci.locataire.application.vue;

import java.util.Set;
import java.util.UUID;

/** État d'un tenant pour la vue d'ensemble de la console (ST-65) : statut et modules désactivés. */
public record EtatLocataireVue(UUID id, String code, String nom, boolean estActif, Set<String> modulesInactifs) {

    public EtatLocataireVue {
        modulesInactifs = Set.copyOf(modulesInactifs);
    }

    public boolean aLeModule(String module) {
        return !modulesInactifs.contains(module);
    }
}
