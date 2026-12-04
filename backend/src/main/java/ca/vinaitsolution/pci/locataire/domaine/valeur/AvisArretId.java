package ca.vinaitsolution.pci.locataire.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Identifiant d'un avis d'arrêt planifié, donnée de l'éditeur (ST-41, ADR 0020). */
public record AvisArretId(UUID valeur) {

    public AvisArretId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
