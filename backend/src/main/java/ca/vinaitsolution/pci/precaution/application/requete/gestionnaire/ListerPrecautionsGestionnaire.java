package ca.vinaitsolution.pci.precaution.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.ContextePrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.port.PrecautionLecture;
import ca.vinaitsolution.pci.precaution.application.requete.ListerPrecautionsRequete;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionVue;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PermissionPrecaution;

/**
 * Précautions d'un patient dans les installations visibles par l'utilisateur (ST-04, CA-4), paginées côté serveur ; un patient inconnu
 * du tenant, dont celui d'un autre tenant, est introuvable (404).
 */
public class ListerPrecautionsGestionnaire {

    private final PrecautionLecture lecture;
    private final ContextePrecautionGestionnaire contexte;

    public ListerPrecautionsGestionnaire(PrecautionLecture lecture, ContextePrecautionGestionnaire contexte) {
        this.lecture = lecture;
        this.contexte = contexte;
    }

    public Page<PrecautionVue> traiter(ListerPrecautionsRequete requete) {
        contexte.exigerPatient(requete.locataire(), requete.patient());
        return lecture.precautions(requete.locataire(), new PatientRef(requete.patient()),
                contexte.visibles(PermissionPrecaution.LIRE), requete.pagination());
    }
}
