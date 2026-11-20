package ca.vinaitsolution.pci.transmission.infrastructure.evenement;

import ca.vinaitsolution.pci.surveillance.domaine.evenement.CasDecide;
import ca.vinaitsolution.pci.transmission.application.commande.PreparerTransmissionCommande;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.PreparerTransmissionGestionnaire;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargeTransmission;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Prépare la transmission d'une décision de cas dans sa transaction (ST-07 a, règle 2, CA-1) : aucune n'est perdue. */
@Component
public class CasDecideEcouteur {

    private final PreparerTransmissionGestionnaire preparation;

    public CasDecideEcouteur(PreparerTransmissionGestionnaire preparation) {
        this.preparation = preparation;
    }

    @EventListener
    public void preparer(CasDecide decision) {
        preparation.traiter(new PreparerTransmissionCommande(decision.locataire(), new ChargeTransmission(decision.cas(),
                Optional.of(decision.patient()), decision.constat().programme(), decision.constat().installation(), decision.constat().debut(), decision.etat(), decision.decideLe())));
    }
}
