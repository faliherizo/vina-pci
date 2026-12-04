package ca.vinaitsolution.pci.patient.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.vue.FusionVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.List;

/** Fusions où le patient est survivant ou absorbé, les plus récentes d'abord (ST-38). */
public interface FusionLecture {

    @ReferentielBorne
    List<FusionVue> fusionsDe(LocataireId locataire, PatientId patient);
}
