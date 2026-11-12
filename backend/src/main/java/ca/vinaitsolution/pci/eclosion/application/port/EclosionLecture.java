package ca.vinaitsolution.pci.eclosion.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionVue;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.InstallationRef;

import java.util.Optional;
import java.util.Set;

public interface EclosionLecture {

    /** Éclosions touchant une installation visible (vide : tout le tenant) ; {@code estOuverte} : les ouvertes seulement. */
    record FiltreEclosions(Optional<Set<InstallationRef>> visibles, boolean estOuverte) {
    }

    /** Registre, les plus récentes d'abord. */
    Page<EclosionVue> eclosions(LocataireId locataire, FiltreEclosions filtre, Pagination pagination);
}
