package ca.vinaitsolution.pci.locataire.api.mappeur;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.locataire.api.dto.AdoptionModuleReponse;
import ca.vinaitsolution.pci.locataire.api.dto.LocataireModuleReponse;
import ca.vinaitsolution.pci.locataire.api.dto.SynthesePlateformeReponse;
import ca.vinaitsolution.pci.locataire.application.vue.LocataireModuleVue;
import ca.vinaitsolution.pci.locataire.application.vue.SynthesePlateformeVue;

/** Vues de la vue d'ensemble et des tenants d'un module → réponses de la console (ST-65). */
public final class SynthesePlateformeMappeur {

    private SynthesePlateformeMappeur() {
    }

    public static SynthesePlateformeReponse reponse(SynthesePlateformeVue vue) {
        return new SynthesePlateformeReponse(vue.locataires(), vue.actifs(), vue.suspendus(), vue.modules().stream()
                .map(module -> new AdoptionModuleReponse(module.code(), module.estSocle(), module.dependances(), module.dependants(),
                        module.locatairesActifs()))
                .toList());
    }

    public static PageReponse<LocataireModuleReponse> page(Page<LocataireModuleVue> page) {
        return new PageReponse<>(page.elements().stream().map(SynthesePlateformeMappeur::reponse).toList(), page.page(),
                page.taille(), page.total(), page.totalPages());
    }

    private static LocataireModuleReponse reponse(LocataireModuleVue vue) {
        return new LocataireModuleReponse(vue.id(), vue.code(), vue.nom(), vue.estActif() ? LocataireMappeur.ACTIF
                : LocataireMappeur.SUSPENDU, vue.estModuleActif());
    }
}
