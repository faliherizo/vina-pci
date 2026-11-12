package ca.vinaitsolution.pci.audit.infrastructure.evenement;

import ca.vinaitsolution.pci.analytique.domaine.evenement.ExportNominatifProduit;
import ca.vinaitsolution.pci.audit.application.commande.ConsignerConsultationCommande;
import ca.vinaitsolution.pci.audit.application.commande.gestionnaire.ConsignerConsultationGestionnaire;
import ca.vinaitsolution.pci.audit.domaine.valeur.NatureConsultation;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Consigne chaque patient d'un export nominatif (ST-08, CA-3), de façon synchrone : une erreur ici fait échouer l'export, qui
 * n'est alors pas remis (aucune divulgation sans preuve).
 */
@Component
public class ExportNominatifEcouteur {

    private final ConsignerConsultationGestionnaire consignation;

    public ExportNominatifEcouteur(ConsignerConsultationGestionnaire consignation) {
        this.consignation = consignation;
    }

    @EventListener
    public void consigner(ExportNominatifProduit evenement) {
        evenement.patients().forEach(patient -> consignation.traiter(new ConsignerConsultationCommande(evenement.locataire(),
                new Acteur(evenement.acteur()), new ConsignerConsultationCommande.Objet(NatureConsultation.EXPORT_NOMINATIF, patient,
                evenement.export()), Optional.of(evenement.motif()))));
    }
}
