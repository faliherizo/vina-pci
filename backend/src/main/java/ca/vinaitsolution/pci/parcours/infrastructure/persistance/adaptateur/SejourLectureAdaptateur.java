package ca.vinaitsolution.pci.parcours.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.SejourLecture;
import ca.vinaitsolution.pci.parcours.application.vue.SejourVue;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot.SejourDepot;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.mappeur.ParcoursPersistanceMappeur;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class SejourLectureAdaptateur implements SejourLecture {

    private final SejourDepot depot;
    private final PorteeLocataire portee;

    public SejourLectureAdaptateur(SejourDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @ReferentielBorne
    @Transactional(readOnly = true)
    public List<SejourVue> sejoursDe(LocataireId locataire, PatientRef patient) {
        portee.appliquer(locataire);
        return depot.findFirst200ByLocataireIdAndPatientIdOrderByAdmisLeDesc(locataire.valeur(), patient.valeur()).stream()
                .map(ParcoursPersistanceMappeur::vue).toList();
    }
}
