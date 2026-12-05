package ca.vinaitsolution.pci.surveillance.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.vue.CasDetailVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CasVue;
import ca.vinaitsolution.pci.surveillance.application.vue.DefinitionVue;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface SurveillanceLecture {

    /**
     * Filtre du registre : installations visibles ({@code Optional.empty()} : tout le tenant ; un cas sans installation n'est
     * visible que d'une portée sur tout le tenant) et, facultativement, les dossiers d'un patient (vue consolidée, ST-38 b).
     */
    record FiltreCas(Optional<Set<InstallationRef>> visibles, Optional<List<PatientRef>> dossiers, Optional<AcquisitionCas> acquisition) {

        /** Filtre sans acquisition. */
        public FiltreCas(Optional<Set<InstallationRef>> visibles, Optional<List<PatientRef>> dossiers) {
            this(visibles, dossiers, Optional.empty());
        }
    }

    @ReferentielBorne
    List<DefinitionVue> definitions(LocataireId locataire);

    /** Cas, les plus récents d'abord. */
    Page<CasVue> cas(LocataireId locataire, FiltreCas filtre, Pagination pagination);

    /** Un cas et ses décisions (au plus 200, dans l'ordre), sans contrôle de portée : le gestionnaire l'applique. */
    Optional<CasDetailVue> cas(LocataireId locataire, CasId cas);
}
