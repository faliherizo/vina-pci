package ca.vinaitsolution.pci.parcours.domaine.evenement;

import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Objects;
import java.util.UUID;

/**
 * Un porteur ou un usager sous précautions est attendu en clinique (ST-51) : une version d'un rendez-vous à venir vient d'être
 * signalée. Types neutres seulement, aucun renseignement sur le patient ; le module notification en tire l'avis (ST-32).
 */
public record PorteurAttenduSignale(LocataireId locataire, UUID rendezVous) implements EvenementDomaine {

    public PorteurAttenduSignale {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(rendezVous, "rendezVous");
    }
}
