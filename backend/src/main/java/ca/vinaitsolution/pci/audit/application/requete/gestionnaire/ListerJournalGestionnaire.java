package ca.vinaitsolution.pci.audit.application.requete.gestionnaire;

import ca.vinaitsolution.pci.audit.application.port.JournalConfigurationLecture;
import ca.vinaitsolution.pci.audit.application.requete.ListerJournalRequete;
import ca.vinaitsolution.pci.audit.application.validator.PeriodeJournalValidation;
import ca.vinaitsolution.pci.audit.application.vue.EntreeJournalVue;
import ca.vinaitsolution.pci.commun.application.pagination.Page;

/** Journal de configuration du tenant, filtré et paginé côté serveur (MT-05, règle 4, CA-1). */
public class ListerJournalGestionnaire {

    private final JournalConfigurationLecture lecture;

    public ListerJournalGestionnaire(JournalConfigurationLecture lecture) {
        this.lecture = lecture;
    }

    public Page<EntreeJournalVue> traiter(ListerJournalRequete requete) {
        PeriodeJournalValidation.controler(requete.criteres().debut(), requete.criteres().fin());
        return lecture.lister(requete.locataire(), requete.criteres(), requete.pagination());
    }
}
