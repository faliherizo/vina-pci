package ca.vinaitsolution.pci.audit.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.audit.application.port.ActiviteConsultations;
import ca.vinaitsolution.pci.audit.application.vue.ActiviteActeurVue;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.depot.ConsultationSensibleDepot;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/** Activité d'un acteur lue au journal des consultations (ST-12 a), sous l'isolement du tenant ; se joint à la transaction appelante. */
@Component
public class ActiviteConsultationsAdaptateur implements ActiviteConsultations {

    private final ConsultationSensibleDepot depot;
    private final PorteeLocataire portee;

    public ActiviteConsultationsAdaptateur(ConsultationSensibleDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public ActiviteActeurVue activite(LocataireId locataire, String acteur, String nature, Instant depuis) {
        portee.appliquer(locataire);
        ConsultationSensibleDepot.Activite activite = depot.activite(locataire.valeur(), acteur, nature, depuis);
        return new ActiviteActeurVue(activite.consultations(), activite.patients(), Optional.ofNullable(activite.premiere()));
    }
}
