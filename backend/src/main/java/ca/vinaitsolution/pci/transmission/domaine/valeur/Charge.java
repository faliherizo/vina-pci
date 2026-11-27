package ca.vinaitsolution.pci.transmission.domaine.valeur;

import java.util.Optional;
import java.util.UUID;

/**
 * Charge minimisée d'une transmission (ST-07 a, ST-28, ADR 0038) : décision de cas ou mouvement de portage. Le patient n'y figure que
 * par son identifiant interne ; ses données sont lues au moment de l'envoi, pour l'installation portée par la charge.
 */
public sealed interface Charge permits ChargeTransmission, ChargePortage {

    /** Nature de l'élément transmis. */
    enum Nature {
        CAS,
        PORTAGE
    }

    Nature nature();

    /** Élément visé : le cas décidé ou le portage. */
    UUID objet();

    Optional<UUID> patient();

    Optional<UUID> installation();
}
