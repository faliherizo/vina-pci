package ca.vinaitsolution.pci.audit.application.port;

import ca.vinaitsolution.pci.audit.application.critere.CriteresConsultations;
import ca.vinaitsolution.pci.audit.application.vue.ConsultationVue;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Journal des consultations sensibles du tenant, du plus récent au plus ancien. */
public interface ConsultationLecture {

    Page<ConsultationVue> lister(LocataireId locataire, CriteresConsultations criteres, Pagination pagination);
}
