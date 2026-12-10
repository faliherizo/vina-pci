package ca.vinaitsolution.pci.soutien.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.soutien.application.port.BilletsDemandeurLecture;
import ca.vinaitsolution.pci.soutien.application.requete.ListerBilletsDemandeurRequete;
import ca.vinaitsolution.pci.soutien.application.vue.ResumeBilletVue;

/** Billets de la personne connectée, les plus récents d'abord (ST-68, CA-3). */
public class ListerBilletsDemandeurGestionnaire {

    private final BilletsDemandeurLecture lecture;
    private final Horloge horloge;

    public ListerBilletsDemandeurGestionnaire(BilletsDemandeurLecture lecture, Horloge horloge) {
        this.lecture = lecture;
        this.horloge = horloge;
    }

    public Page<ResumeBilletVue> traiter(ListerBilletsDemandeurRequete requete) {
        return lecture.lister(requete.locataire(), requete.demandeur(), requete.pagination(), horloge.maintenant());
    }
}
