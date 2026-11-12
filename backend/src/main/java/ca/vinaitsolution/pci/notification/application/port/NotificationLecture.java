package ca.vinaitsolution.pci.notification.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.application.vue.NotificationVue;

/** Boîte d'envoi du tenant, de la plus récente à la plus ancienne. */
public interface NotificationLecture {

    Page<NotificationVue> lister(LocataireId locataire, Pagination pagination);
}
