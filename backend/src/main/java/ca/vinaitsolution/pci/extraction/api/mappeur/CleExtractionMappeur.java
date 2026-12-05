package ca.vinaitsolution.pci.extraction.api.mappeur;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.extraction.api.dto.CleEmiseReponse;
import ca.vinaitsolution.pci.extraction.api.dto.CleExtractionReponse;
import ca.vinaitsolution.pci.extraction.application.vue.CleEmiseVue;
import ca.vinaitsolution.pci.extraction.application.vue.CleExtractionVue;
import ca.vinaitsolution.pci.extraction.application.vue.EtatCleExtractionVue;

/** Vues du module extraction ⇄ DTO de l'API (ST-45). */
public final class CleExtractionMappeur {

    private CleExtractionMappeur() {
    }

    public static CleEmiseReponse emise(CleEmiseVue vue) {
        return new CleEmiseReponse(vue.id(), vue.cle(), vue.expireLe());
    }

    public static PageReponse<CleExtractionReponse> page(Page<EtatCleExtractionVue> page) {
        return new PageReponse<>(page.elements().stream().map(CleExtractionMappeur::cle).toList(), page.page(), page.taille(),
                page.total(), page.totalPages());
    }

    private static CleExtractionReponse cle(EtatCleExtractionVue ligne) {
        CleExtractionVue cle = ligne.cle();
        return new CleExtractionReponse(cle.id(), cle.libelle(), ligne.etat().name(), cle.emiseLe(), cle.expireLe(),
                cle.revoqueeLe().orElse(null), cle.derniereUtilisation().orElse(null));
    }
}
