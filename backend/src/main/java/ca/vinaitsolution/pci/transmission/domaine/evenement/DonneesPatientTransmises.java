package ca.vinaitsolution.pci.transmission.domaine.evenement;

import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Objects;
import java.util.UUID;

/**
 * Les données d'un patient vont être remises à une destination externe (ST-07 c, ADR 0006) : publié avant l'envoi, écouté de façon
 * synchrone par le journal de consultation ; types neutres seulement (aucune donnée transmise).
 */
public record DonneesPatientTransmises(LocataireId locataire, UUID patient, UUID transmission, String destination) implements EvenementDomaine {

    public DonneesPatientTransmises {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(patient, "patient");
        Objects.requireNonNull(transmission, "transmission");
        Objects.requireNonNull(destination, "destination");
    }
}
