package ca.vinaitsolution.pci.precaution.application.port;

import java.util.List;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionVue;
import ca.vinaitsolution.pci.precaution.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;

import java.util.Optional;
import java.util.Set;

public interface PrecautionLecture {

    /**
     * Précautions des dossiers donnés (vue consolidée, ST-38 b), les plus récentes d'abord, limitées aux installations visibles ({@code Optional.empty()} : tout le
     * tenant ; ensemble vide : aucune).
     */
    Page<PrecautionVue> precautions(LocataireId locataire, List<PatientRef> dossiers, Optional<Set<InstallationRef>> visibles,
                                    Pagination pagination);
}
