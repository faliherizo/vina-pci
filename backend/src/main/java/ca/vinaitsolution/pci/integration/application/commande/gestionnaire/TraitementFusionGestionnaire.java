package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.integration.domaine.entite.Connecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageFusion;
import ca.vinaitsolution.pci.integration.domaine.valeur.StatutMessage;
import ca.vinaitsolution.pci.patient.application.port.FusionsPatients;

import java.util.Optional;

/**
 * Applique une fusion de dossiers (A40) sans validation humaine (ST-38, réponse 76 de l'addenda 03 : la validation est faite dans le
 * système source). Le survivant est rapproché ou inscrit ; un dossier absorbé inconnu laisse le message sans effet.
 */
public class TraitementFusionGestionnaire {

    static final String ORIGINE = "ADT %s %s";

    private final RapprochementPatientGestionnaire rapprochement;
    private final FusionsPatients fusions;

    public TraitementFusionGestionnaire(RapprochementPatientGestionnaire rapprochement, FusionsPatients fusions) {
        this.rapprochement = rapprochement;
        this.fusions = fusions;
    }

    public StatutMessage appliquer(Connecteur connecteur, MessageFusion message) {
        Optional<String> absorbe = rapprochement.retrouver(connecteur, message.absorbe());
        if (absorbe.isEmpty()) {
            return StatutMessage.SANS_EFFET;
        }
        String survivant = rapprochement.rapprocher(connecteur, message.survivant());
        boolean appliquee = fusions.fusionner(connecteur.locataire(), survivant, absorbe.get(),
                ORIGINE.formatted(message.evenement(), message.controle()));
        return appliquee ? StatutMessage.TRAITE : StatutMessage.SANS_EFFET;
    }
}
