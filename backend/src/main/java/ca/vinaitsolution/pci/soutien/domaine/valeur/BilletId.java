package ca.vinaitsolution.pci.soutien.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Identifiant d'un billet de soutien (ST-68). */
public record BilletId(UUID valeur) {

    public BilletId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
