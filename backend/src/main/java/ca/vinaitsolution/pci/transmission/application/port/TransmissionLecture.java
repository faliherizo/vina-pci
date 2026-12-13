package ca.vinaitsolution.pci.transmission.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.application.vue.TransmissionVue;
import ca.vinaitsolution.pci.transmission.domaine.valeur.StatutTransmission;

import java.util.Optional;

/** File des transmissions du tenant, de la plus récente à la plus ancienne, d'un statut seulement si demandé (ST-76). */
public interface TransmissionLecture {

    Page<TransmissionVue> lister(LocataireId locataire, Optional<StatutTransmission> statut, Pagination pagination);
}
