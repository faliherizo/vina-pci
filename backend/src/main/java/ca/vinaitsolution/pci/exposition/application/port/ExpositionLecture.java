package ca.vinaitsolution.pci.exposition.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.vue.CumulVue;
import ca.vinaitsolution.pci.exposition.application.vue.ExpositionVue;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Periode;

import java.util.List;

public interface ExpositionLecture {

    /** Expositions des dossiers donnés (vue consolidée, ST-38 b), les plus récentes d'abord. */
    Page<ExpositionVue> duPatient(LocataireId locataire, List<PatientRef> dossiers, Pagination pagination);

    /** Cumuls par type des expositions de l'installation sur la période (agrégat en base : un par type, borné par le catalogue). */
    @ReferentielBorne
    List<CumulVue> cumuls(LocataireId locataire, InstallationRef installation, Periode periode);
}
