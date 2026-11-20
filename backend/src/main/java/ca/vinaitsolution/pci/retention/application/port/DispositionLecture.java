package ca.vinaitsolution.pci.retention.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.retention.application.vue.DispositionVue;

/** Demandes de disposition du tenant, de la plus récente à la plus ancienne (MT-08 c). */
public interface DispositionLecture {

    Page<DispositionVue> lister(LocataireId locataire, Pagination pagination);
}
