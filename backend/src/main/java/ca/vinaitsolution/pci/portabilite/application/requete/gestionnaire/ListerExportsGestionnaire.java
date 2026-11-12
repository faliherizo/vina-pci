package ca.vinaitsolution.pci.portabilite.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.portabilite.application.port.ExportLecture;
import ca.vinaitsolution.pci.portabilite.application.requete.ListerExportsRequete;
import ca.vinaitsolution.pci.portabilite.application.vue.ExportVue;

/** Registre des exports complets du tenant, paginé côté serveur (MT-09 a, CA-4). */
public class ListerExportsGestionnaire {

    private final ExportLecture lecture;

    public ListerExportsGestionnaire(ExportLecture lecture) {
        this.lecture = lecture;
    }

    public Page<ExportVue> traiter(ListerExportsRequete requete) {
        return lecture.lister(requete.locataire(), requete.pagination());
    }
}
