package ca.vinaitsolution.pci.portabilite.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.portabilite.application.vue.ExportVue;

/** Registre des exports du tenant, du plus récent au plus ancien. */
public interface ExportLecture {

    Page<ExportVue> lister(LocataireId locataire, Pagination pagination);
}
