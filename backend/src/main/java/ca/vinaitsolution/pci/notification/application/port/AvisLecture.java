package ca.vinaitsolution.pci.notification.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.application.critere.CriteresLecteurAvis;
import ca.vinaitsolution.pci.notification.application.vue.AvisVue;

import java.util.Optional;

/** Avis visibles d'un lecteur, du plus récent au plus ancien, et nombre de ceux qu'il n'a pas lus (ST-32, R-2 et R-3). */
public interface AvisLecture {

    Page<AvisVue> avis(LocataireId locataire, CriteresLecteurAvis lecteur, Pagination pagination);

    /** Toujours présent (zéro compris) : la forme optionnelle suit la règle des lectures bornées. */
    Optional<Long> nonLus(LocataireId locataire, CriteresLecteurAvis lecteur);
}
