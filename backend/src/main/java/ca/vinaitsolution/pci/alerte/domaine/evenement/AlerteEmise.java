package ca.vinaitsolution.pci.alerte.domaine.evenement;

import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Objects;
import java.util.UUID;

/** Une alerte porteur vient d'être émise (ST-05, MT-08 a) : types neutres seulement, aucun renseignement sur le patient. */
public record AlerteEmise(LocataireId locataire, UUID alerte) implements EvenementDomaine {

    public AlerteEmise {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(alerte, "alerte");
    }
}
