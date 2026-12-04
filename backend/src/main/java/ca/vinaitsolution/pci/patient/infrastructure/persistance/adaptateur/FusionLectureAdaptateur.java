package ca.vinaitsolution.pci.patient.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.patient.application.port.FusionLecture;
import ca.vinaitsolution.pci.patient.application.vue.FusionVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.depot.FusionPatientsDepot;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur.FusionPatientsMappeur;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Fusions d'un patient (lecture, ST-38), toujours restreintes au tenant. */
@Repository
public class FusionLectureAdaptateur implements FusionLecture {

    private final FusionPatientsDepot depot;
    private final PorteeLocataire portee;

    public FusionLectureAdaptateur(FusionPatientsDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @ReferentielBorne
    @Transactional(readOnly = true)
    public List<FusionVue> fusionsDe(LocataireId locataire, PatientId patient) {
        portee.appliquer(locataire);
        return depot.fusionsDe(locataire.valeur(), patient.valeur(), Limit.of(ReferentielBorne.MAXIMUM)).stream().map(FusionPatientsMappeur::vue).toList();
    }
}
