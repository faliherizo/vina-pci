package ca.vinaitsolution.pci.transmission.application.port;

import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargeTransmission;

import java.util.Optional;

/** Canal vers une destination externe (ST-07 a, règle 3) : le format et le protocole relèvent de l'adaptateur (ST-07 b, Q-07). */
public interface CanalTransmission {

    /** Issue d'un envoi. */
    enum Issue {
        ACCEPTEE,
        INDISPONIBLE,
        NON_CONFIGUREE,
        REFUSEE
    }

    /** Issue et, pour un refus, son motif tel que rendu par la destination. */
    record Resultat(Issue issue, Optional<String> motif) {
    }

    Resultat envoyer(String destination, ChargeTransmission charge);
}
