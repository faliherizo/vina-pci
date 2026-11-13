package ca.vinaitsolution.pci.transmission.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.transmission.application.port.TransmissionLecture;
import ca.vinaitsolution.pci.transmission.application.requete.ListerTransmissionsRequete;
import ca.vinaitsolution.pci.transmission.application.vue.TransmissionVue;

/** File des transmissions du tenant, paginée côté serveur (ST-07 a, règle 4). */
public class ListerTransmissionsGestionnaire {

    private final TransmissionLecture lecture;

    public ListerTransmissionsGestionnaire(TransmissionLecture lecture) {
        this.lecture = lecture;
    }

    public Page<TransmissionVue> traiter(ListerTransmissionsRequete requete) {
        return lecture.lister(requete.locataire(), requete.pagination());
    }
}
