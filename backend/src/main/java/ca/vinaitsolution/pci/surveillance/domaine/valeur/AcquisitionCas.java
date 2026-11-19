package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import java.util.Arrays;
import java.util.Optional;

/** Lieu d'acquisition d'un cas (ST-17, règle 4) : calculé à sa création d'après le seuil du tenant. */
public enum AcquisitionCas {
    NOSOCOMIALE,
    COMMUNAUTAIRE,
    INDETERMINEE;

    public static Optional<AcquisitionCas> parNom(String nom) {
        return Arrays.stream(values()).filter(acquisition -> acquisition.name().equals(nom)).findFirst();
    }
}
