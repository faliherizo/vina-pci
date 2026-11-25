package ca.vinaitsolution.pci.evenement.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Objects;

public record LireAlertesComplicationRequete(LocataireId locataire) {

    public LireAlertesComplicationRequete {
        Objects.requireNonNull(locataire, "locataire");
    }
}
