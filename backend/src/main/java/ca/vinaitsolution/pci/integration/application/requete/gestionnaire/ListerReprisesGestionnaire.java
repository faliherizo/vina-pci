package ca.vinaitsolution.pci.integration.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.integration.application.port.RepriseLecture;
import ca.vinaitsolution.pci.integration.application.requete.ListerReprisesRequete;
import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;

/** Rapports des reprises du tenant, paginés (ST-47). */
public class ListerReprisesGestionnaire {

    private final RepriseLecture lecture;

    public ListerReprisesGestionnaire(RepriseLecture lecture) {
        this.lecture = lecture;
    }

    public Page<RepriseVue> traiter(ListerReprisesRequete requete) {
        return lecture.reprises(requete.locataire(), requete.pagination());
    }
}
