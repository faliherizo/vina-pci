package ca.vinaitsolution.pci.laboratoire.application.requete.gestionnaire;

import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import java.util.List;
import java.util.UUID;
import ca.vinaitsolution.pci.laboratoire.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.laboratoire.application.port.LaboratoireLecture;
import ca.vinaitsolution.pci.laboratoire.application.requete.ListerResultatsRequete;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatVue;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.PatientRef;

/**
 * Résultats d'un patient, paginés ; un patient inconnu du tenant, dont celui d'un autre tenant, est introuvable (404, écart E-10).
 * Ceux des dossiers qu'il a absorbés s'y ajoutent (vue consolidée, ST-38 b).
 */
public class ListerResultatsGestionnaire {

    private final LaboratoireLecture lecture;
    private final RepertoirePatients patients;
    private final EquivalencesPatients equivalences;

    public ListerResultatsGestionnaire(LaboratoireLecture lecture, RepertoirePatients patients, EquivalencesPatients equivalences) {
        this.lecture = lecture;
        this.patients = patients;
        this.equivalences = equivalences;
    }

    public Page<ResultatVue> traiter(ListerResultatsRequete requete) {
        if (!patients.existe(requete.locataire(), requete.patient().toString())) {
            throw new PatientInconnu();
        }
        return lecture.resultats(requete.locataire(), dossiers(requete.locataire(), requete.patient()), requete.pagination());
    }

    /** Le dossier demandé puis ceux qu'il a absorbés (vue consolidée, ST-38 b, ADR 0047). */
    private List<PatientRef> dossiers(LocataireId locataire, UUID patient) {
        return equivalences.dossiersReunis(locataire, patient.toString()).stream()
                .map(dossier -> new PatientRef(UUID.fromString(dossier))).toList();
    }
}
