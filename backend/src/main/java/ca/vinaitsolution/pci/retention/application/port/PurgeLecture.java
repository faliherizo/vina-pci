package ca.vinaitsolution.pci.retention.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.retention.application.vue.PurgeVue;

/** Registre des purges du tenant, de la plus récente à la plus ancienne. */
public interface PurgeLecture {

    Page<PurgeVue> lister(LocataireId locataire, Pagination pagination);
}
