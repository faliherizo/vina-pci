package ca.vinaitsolution.pci.extraction.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.Instant;
import java.util.Objects;

/** Ce qui est fixé à l'émission d'une clé : tenant, personne qui la détient, libellé et période de validité. */
public record Emission(LocataireId locataire, Acteur proprietaire, LibelleCle libelle, Instant emiseLe, Instant expireLe) {

    public Emission {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(proprietaire, "proprietaire");
        Objects.requireNonNull(libelle, "libelle");
        Objects.requireNonNull(emiseLe, "emiseLe");
        Objects.requireNonNull(expireLe, "expireLe");
        if (!expireLe.isAfter(emiseLe)) {
            throw new IllegalArgumentException("Échéance antérieure à l'émission");
        }
    }
}
