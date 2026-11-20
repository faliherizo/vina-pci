package ca.vinaitsolution.pci.audit.infrastructure.evenement;

import ca.vinaitsolution.pci.audit.application.commande.ConsignerConsultationCommande;
import ca.vinaitsolution.pci.audit.application.commande.gestionnaire.ConsignerConsultationGestionnaire;
import ca.vinaitsolution.pci.audit.domaine.valeur.NatureConsultation;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.transmission.domaine.evenement.DonneesPatientTransmises;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Consigne la remise des données d'un patient à une destination externe (ST-07 c, ADR 0006), de façon synchrone : une erreur ici empêche
 * l'envoi (aucune divulgation sans preuve). L'acteur est la plateforme, le motif la destination.
 */
@Component
public class DonneesPatientTransmisesEcouteur {

    static final String ACTEUR = "plateforme.transmission";
    static final String MOTIF = "transmission.";

    private final ConsignerConsultationGestionnaire consignation;

    public DonneesPatientTransmisesEcouteur(ConsignerConsultationGestionnaire consignation) {
        this.consignation = consignation;
    }

    @EventListener
    public void consigner(DonneesPatientTransmises evenement) {
        consignation.traiter(new ConsignerConsultationCommande(evenement.locataire(), new Acteur(ACTEUR),
                new ConsignerConsultationCommande.Objet(NatureConsultation.TRANSMISSION_EXTERNE, evenement.patient(), evenement.transmission()),
                Optional.of(MOTIF + evenement.destination())));
    }
}
