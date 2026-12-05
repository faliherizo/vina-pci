package ca.vinaitsolution.pci.precaution.application.requete.gestionnaire;

import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import java.util.List;
import java.util.UUID;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.ContextePrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.port.PrecautionLecture;
import ca.vinaitsolution.pci.precaution.application.requete.ListerPrecautionsRequete;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionVue;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PermissionPrecaution;

/**
 * Précautions d'un patient dans les installations visibles par l'utilisateur (ST-04, CA-4), paginées côté serveur ; un patient inconnu
 * du tenant, dont celui d'un autre tenant, est introuvable (404). Celles des dossiers qu'il a absorbés s'y ajoutent (ST-38 b).
 */
public class ListerPrecautionsGestionnaire {

    private final PrecautionLecture lecture;
    private final ContextePrecautionGestionnaire contexte;
    private final EquivalencesPatients equivalences;

    public ListerPrecautionsGestionnaire(PrecautionLecture lecture, ContextePrecautionGestionnaire contexte,
                                         EquivalencesPatients equivalences) {
        this.lecture = lecture;
        this.contexte = contexte;
        this.equivalences = equivalences;
    }

    public Page<PrecautionVue> traiter(ListerPrecautionsRequete requete) {
        contexte.exigerPatient(requete.locataire(), requete.patient());
        return lecture.precautions(requete.locataire(), dossiers(requete.locataire(), requete.patient()),
                contexte.visibles(PermissionPrecaution.LIRE), requete.pagination());
    }

    /** Le dossier demandé puis ceux qu'il a absorbés (vue consolidée, ST-38 b, ADR 0047). */
    private List<PatientRef> dossiers(LocataireId locataire, UUID patient) {
        return equivalences.dossiersReunis(locataire, patient.toString()).stream()
                .map(dossier -> new PatientRef(UUID.fromString(dossier))).toList();
    }
}
