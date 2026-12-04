package ca.vinaitsolution.pci.locataire.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.RegistrePlateforme;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.locataire.application.vue.AvisArretVue;

/** Avis d'arrêt de la plateforme lus par la console (ST-41), en portée plateforme : ils couvrent tous les tenants (ADR 0011). */
@RegistrePlateforme
public interface AvisArretLecture {

    /** Avis du plus récent début au plus ancien. */
    Page<AvisArretVue> lister(Pagination pagination);
}
