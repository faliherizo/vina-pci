package ca.vinaitsolution.pci.exposition.application.requete.gestionnaire;

import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import java.util.List;
import java.util.UUID;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.ChirurgiensGestionnaire;
import ca.vinaitsolution.pci.exposition.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.exposition.application.port.ExpositionLecture;
import ca.vinaitsolution.pci.exposition.application.requete.ListerExpositionsRequete;
import ca.vinaitsolution.pci.exposition.application.vue.ExpositionVue;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;

import java.util.Optional;
import java.util.function.Function;

/**
 * Expositions d'un patient (ST-03 bis, CA-1), paginées ; portées par le patient comme ses portages (ST-05). Le nom d'un chirurgien est
 * celui de sa valeur dans le catalogue du tenant (ST-37) ; un code absent du catalogue reste sans nom. Les expositions des dossiers
 * qu'il a absorbés s'y ajoutent (vue consolidée, ST-38 b).
 */
public class ListerExpositionsGestionnaire {

    private final ExpositionLecture lecture;
    private final RepertoirePatients patients;
    private final ChirurgiensGestionnaire chirurgiens;
    private final EquivalencesPatients equivalences;

    public ListerExpositionsGestionnaire(ExpositionLecture lecture, RepertoirePatients patients, ChirurgiensGestionnaire chirurgiens,
                                         EquivalencesPatients equivalences) {
        this.lecture = lecture;
        this.patients = patients;
        this.chirurgiens = chirurgiens;
        this.equivalences = equivalences;
    }

    public Page<ExpositionVue> traiter(ListerExpositionsRequete requete) {
        if (!patients.existe(requete.locataire(), requete.patient().toString())) {
            throw new PatientInconnu();
        }
        Page<ExpositionVue> page = lecture.duPatient(requete.locataire(), dossiers(requete.locataire(), requete.patient()),
                requete.pagination());
        if (page.elements().stream().allMatch(vue -> vue.precisions().chirurgienCode().isEmpty())) {
            return page;
        }
        Function<String, Optional<String>> noms = chirurgiens.noms(requete.locataire());
        return page.convertir(vue -> nommer(vue, noms));
    }

    private static ExpositionVue nommer(ExpositionVue vue, Function<String, Optional<String>> noms) {
        ExpositionVue.Precisions precisions = vue.precisions();
        return new ExpositionVue(vue.id(), vue.patientId(), vue.lieu(), vue.periode(), vue.trace(), new ExpositionVue.Precisions(
                precisions.chirurgienCode(), precisions.chirurgienCode().flatMap(noms), precisions.typeChirurgie()));
    }

    /** Le dossier demandé puis ceux qu'il a absorbés (vue consolidée, ST-38 b, ADR 0047). */
    private List<PatientRef> dossiers(LocataireId locataire, UUID patient) {
        return equivalences.dossiersReunis(locataire, patient.toString()).stream()
                .map(dossier -> new PatientRef(UUID.fromString(dossier))).toList();
    }
}
