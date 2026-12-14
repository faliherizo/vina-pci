package ca.vinaitsolution.pci.patient.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.patient.application.port.IdentifiantProtegeLecture;
import ca.vinaitsolution.pci.patient.application.vue.IdentifiantProtegeVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.IdentifiantPatientId;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.depot.IdentifiantPatientDepot;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur.PatientVueMappeur;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Valeur chiffrée d'un identifiant ; l'identifiant doit appartenir au patient indiqué, dans le tenant. */
@Repository
public class IdentifiantProtegeLectureAdaptateur implements IdentifiantProtegeLecture {

    private final IdentifiantPatientDepot identifiants;
    private final PorteeLocataire portee;

    public IdentifiantProtegeLectureAdaptateur(IdentifiantPatientDepot identifiants, PorteeLocataire portee) {
        this.identifiants = identifiants;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<IdentifiantProtegeVue> lire(LocataireId locataire, PatientId patient, IdentifiantPatientId identifiant) {
        portee.appliquer(locataire);
        return identifiants.findByLocataireIdAndPatientIdAndId(locataire.valeur(), patient.valeur(), identifiant.valeur())
                .map(PatientVueMappeur::protege);
    }
}
