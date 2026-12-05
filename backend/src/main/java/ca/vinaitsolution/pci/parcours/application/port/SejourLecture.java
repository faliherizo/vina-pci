package ca.vinaitsolution.pci.parcours.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.parcours.application.critere.CriteresSejours;
import ca.vinaitsolution.pci.parcours.application.vue.SejourListeVue;
import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.vue.SejourVue;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;

import java.util.List;

public interface SejourLecture {

    /** Séjours d'un patient, du plus récent au plus ancien (les {@value ReferentielBorne#MAXIMUM} derniers). */
    @ReferentielBorne
    List<SejourVue> sejoursDe(LocataireId locataire, List<PatientRef> dossiers);

    /** ST-16 a : séjours d'une installation selon les critères, page demandée. */
    Page<SejourListeVue> sejours(LocataireId locataire, CriteresSejours criteres);
}
