package ca.vinaitsolution.pci.transmission.infrastructure.evenement;

import ca.vinaitsolution.pci.alerte.domaine.evenement.PortageSignale;
import ca.vinaitsolution.pci.transmission.application.commande.PreparerTransmissionPortageCommande;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.PreparerTransmissionPortageGestionnaire;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargePortage;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Prépare le renvoi au système d'admission de chaque mouvement de portage (ST-28, ADR 0038). */
@Component
public class PortageSignaleEcouteur {

    private final PreparerTransmissionPortageGestionnaire preparation;

    public PortageSignaleEcouteur(PreparerTransmissionPortageGestionnaire preparation) {
        this.preparation = preparation;
    }

    @EventListener
    public void preparer(PortageSignale signal) {
        preparation.traiter(new PreparerTransmissionPortageCommande(signal.locataire(),
                new PreparerTransmissionPortageCommande.Portage(signal.portage(), signal.patient(), signal.agent()),
                ChargePortage.Mouvement.valueOf(signal.mouvement().name()), signal.date(), signal.survenuLe()));
    }
}
