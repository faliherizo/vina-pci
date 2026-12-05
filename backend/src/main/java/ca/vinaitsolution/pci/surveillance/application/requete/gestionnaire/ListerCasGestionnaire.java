package ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire;

import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import java.util.List;
import java.util.UUID;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.surveillance.application.port.SurveillanceLecture;
import ca.vinaitsolution.pci.surveillance.application.requete.ListerCasRequete;
import ca.vinaitsolution.pci.surveillance.application.vue.CasVue;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PermissionSurveillance;

import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Registre des cas des installations visibles par l'utilisateur (ST-02, CA-3 ; ST-03, CA-6), paginé côté serveur ; filtré par
 * patient, il réunit les cas des dossiers que celui-ci a absorbés (vue consolidée, ST-38 b).
 */
public class ListerCasGestionnaire {

    static final String ACQUISITION_INCONNUE = "surveillance.cas.acquisition-inconnue";

    private final SurveillanceLecture lecture;
    private final PorteeUtilisateur portee;
    private final EquivalencesPatients equivalences;

    public ListerCasGestionnaire(SurveillanceLecture lecture, PorteeUtilisateur portee, EquivalencesPatients equivalences) {
        this.lecture = lecture;
        this.portee = portee;
        this.equivalences = equivalences;
    }

    public Page<CasVue> traiter(ListerCasRequete requete) {
        Optional<AcquisitionCas> acquisition = requete.acquisition().map(nom -> AcquisitionCas.parNom(nom)
                .orElseThrow(() -> ValidationEchouee.surLeChamp("acquisition", ACQUISITION_INCONNUE)));
        return lecture.cas(requete.locataire(), new SurveillanceLecture.FiltreCas(
                portee.installationsAutorisees(PermissionSurveillance.LIRE.code()).map(installations -> installations.stream()
                        .map(InstallationRef::new).collect(Collectors.toUnmodifiableSet())),
                requete.patient().map(patient -> dossiers(requete.locataire(), patient)), acquisition), requete.pagination());
    }

    /** Le dossier demandé puis ceux qu'il a absorbés (vue consolidée, ST-38 b, ADR 0047). */
    private List<PatientRef> dossiers(LocataireId locataire, UUID patient) {
        return equivalences.dossiersReunis(locataire, patient.toString()).stream()
                .map(dossier -> new PatientRef(UUID.fromString(dossier))).toList();
    }
}
