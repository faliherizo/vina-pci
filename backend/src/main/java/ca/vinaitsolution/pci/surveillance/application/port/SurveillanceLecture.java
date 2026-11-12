package ca.vinaitsolution.pci.surveillance.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.vue.CasVue;
import ca.vinaitsolution.pci.surveillance.application.vue.DefinitionVue;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface SurveillanceLecture {

    @ReferentielBorne
    List<DefinitionVue> definitions(LocataireId locataire);

    /**
     * Cas candidats, les plus récents d'abord, dans les installations visibles ({@code Optional.empty()} : tout le tenant ; un cas
     * sans installation n'est visible que d'une portée sur tout le tenant).
     */
    Page<CasVue> cas(LocataireId locataire, Optional<Set<InstallationRef>> visibles, Pagination pagination);
}
