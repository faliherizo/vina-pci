package ca.vinaitsolution.pci.laboratoire.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatVue;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.PatientRef;


public interface LaboratoireLecture {

    /** Résultats du patient, les plus récemment reçus d'abord, chacun avec toutes ses versions. */
    Page<ResultatVue> resultats(LocataireId locataire, PatientRef patient, Pagination pagination);
}
