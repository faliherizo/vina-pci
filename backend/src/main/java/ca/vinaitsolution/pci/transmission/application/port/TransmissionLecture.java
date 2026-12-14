package ca.vinaitsolution.pci.transmission.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.application.critere.CriteresFileTransmissions;
import ca.vinaitsolution.pci.transmission.application.vue.TransmissionVue;

/** File des transmissions du tenant, de la plus récente à la plus ancienne, d'un statut et d'une destination seulement si demandés (ST-76). */
public interface TransmissionLecture {

    Page<TransmissionVue> lister(LocataireId locataire, CriteresFileTransmissions criteres, Pagination pagination);
}
