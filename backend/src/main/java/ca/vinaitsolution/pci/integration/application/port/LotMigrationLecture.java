package ca.vinaitsolution.pci.integration.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.vue.LotMigrationVue;

/** Rapports des lots de migration du tenant, du plus récent au plus ancien (ST-10). */
public interface LotMigrationLecture {

    Page<LotMigrationVue> lots(LocataireId locataire, Pagination pagination);
}
