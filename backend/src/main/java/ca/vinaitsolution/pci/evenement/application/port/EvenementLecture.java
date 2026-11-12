package ca.vinaitsolution.pci.evenement.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementVue;


/** Événements d'un patient, du plus récent au plus ancien, paginés (MT-06 b, règle 5). */
public interface EvenementLecture {

    /** Patient désigné par son identifiant (UUID textuel). */
    Page<EvenementVue> duPatient(LocataireId locataire, String patientId, Pagination pagination);
}
