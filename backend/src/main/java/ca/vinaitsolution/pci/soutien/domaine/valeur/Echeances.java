package ca.vinaitsolution.pci.soutien.domaine.valeur;

import java.time.Instant;
import java.util.Objects;

/** Échéances d'un billet selon sa priorité (annexe 5) : prise en charge, résolution. */
public record Echeances(Instant priseEnCharge, Instant resolution) {

    public Echeances {
        Objects.requireNonNull(priseEnCharge, "priseEnCharge");
        Objects.requireNonNull(resolution, "resolution");
    }
}
