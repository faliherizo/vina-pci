package ca.vinaitsolution.pci.transmission.infrastructure.canal.adaptateur;

import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargeTransmission;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Canal SI-SPIN (ST-07 b) : le contrat d'interface et les standards ESV2 ne sont pas fournis (Q-07). Tant qu'ils ne le sont pas, la
 * destination est déclarée non configurée : les transmissions restent en attente, revues chaque heure, et ne sont jamais perdues.
 */
@Component
public class CanalSiSpinAdaptateur implements CanalTransmission {

    @Override
    public Resultat envoyer(String destination, ChargeTransmission charge) {
        return new Resultat(Issue.NON_CONFIGUREE, Optional.empty());
    }
}
