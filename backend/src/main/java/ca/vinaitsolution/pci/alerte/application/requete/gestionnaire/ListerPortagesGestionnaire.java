package ca.vinaitsolution.pci.alerte.application.requete.gestionnaire;

import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import java.util.List;
import java.util.UUID;
import ca.vinaitsolution.pci.alerte.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.alerte.application.port.AlerteLecture;
import ca.vinaitsolution.pci.alerte.application.requete.ListerPortagesRequete;
import ca.vinaitsolution.pci.alerte.application.vue.PortageVue;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.commun.application.pagination.Page;

/**
 * Portages d'un patient (ST-05, règle 1) : portés par le patient, ils ne dépendent d'aucune installation. Ceux des dossiers qu'il a
 * absorbés s'y ajoutent (vue consolidée, ST-38 b).
 */
public class ListerPortagesGestionnaire {

    private final AlerteLecture lecture;
    private final RepertoirePatients patients;
    private final EquivalencesPatients equivalences;

    public ListerPortagesGestionnaire(AlerteLecture lecture, RepertoirePatients patients, EquivalencesPatients equivalences) {
        this.lecture = lecture;
        this.patients = patients;
        this.equivalences = equivalences;
    }

    public Page<PortageVue> traiter(ListerPortagesRequete requete) {
        if (!patients.existe(requete.locataire(), requete.patient().toString())) {
            throw new PatientInconnu();
        }
        return lecture.portages(requete.locataire(), dossiers(requete.locataire(), requete.patient()), requete.pagination());
    }

    /** Le dossier demandé puis ceux qu'il a absorbés (vue consolidée, ST-38 b, ADR 0047). */
    private List<PatientRef> dossiers(LocataireId locataire, UUID patient) {
        return equivalences.dossiersReunis(locataire, patient.toString()).stream()
                .map(dossier -> new PatientRef(UUID.fromString(dossier))).toList();
    }
}
