package ca.vinaitsolution.pci.integration.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.vue.ConnecteurVue;
import ca.vinaitsolution.pci.integration.application.vue.MessageVue;

import java.util.List;

public interface IntegrationLecture {

    @ReferentielBorne
    List<ConnecteurVue> connecteurs(LocataireId locataire);

    /** Messages en exception, du plus récent au plus ancien (UI-23). */
    Page<MessageVue> exceptions(LocataireId locataire, Pagination pagination);
}
