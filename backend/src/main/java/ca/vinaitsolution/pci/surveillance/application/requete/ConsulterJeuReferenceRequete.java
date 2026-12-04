package ca.vinaitsolution.pci.surveillance.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Objects;

/** Comparaison du jeu de référence aux définitions du tenant (ST-31, R-3). */
public record ConsulterJeuReferenceRequete(LocataireId locataire) {

    public ConsulterJeuReferenceRequete {
        Objects.requireNonNull(locataire, "locataire");
    }
}
