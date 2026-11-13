package ca.vinaitsolution.pci.incident.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.incident.application.vue.EvenementSecuriteVue;

import java.util.Optional;

/** Registre des événements de sécurité du tenant, du plus récent au plus ancien ; fiche d'un événement. */
public interface EvenementSecuriteLecture {

    Page<EvenementSecuriteVue> lister(LocataireId locataire, Pagination pagination);

    Optional<EvenementSecuriteVue> lire(LocataireId locataire, String evenement);
}
