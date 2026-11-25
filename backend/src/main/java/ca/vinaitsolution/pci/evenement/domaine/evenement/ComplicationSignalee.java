package ca.vinaitsolution.pci.evenement.domaine.evenement;

import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Objects;
import java.util.UUID;

/**
 * Un événement d'un formulaire désigné vient d'être saisi (ST-23, ADR 0035) : types neutres seulement, aucun renseignement sur le
 * patient ni valeur saisie.
 */
public record ComplicationSignalee(LocataireId locataire, UUID evenement, UUID formulaire, UUID installation) implements EvenementDomaine {

    public ComplicationSignalee {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(evenement, "evenement");
        Objects.requireNonNull(formulaire, "formulaire");
        Objects.requireNonNull(installation, "installation");
    }
}
