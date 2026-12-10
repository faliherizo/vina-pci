package ca.vinaitsolution.pci.soutien.domaine.valeur;

import java.time.Instant;
import java.util.Optional;

/** Moments atteints par un billet : prise en charge, résolution. */
public record Jalons(Optional<Instant> prisEnChargeLe, Optional<Instant> resoluLe) {

    public static final Jalons AUCUN = new Jalons(Optional.empty(), Optional.empty());

    /** Prise en charge à ce moment, sauf si elle a déjà eu lieu. */
    public Jalons prisEnCharge(Instant le) {
        return new Jalons(Optional.of(prisEnChargeLe.orElse(le)), resoluLe);
    }

    public Jalons resolu(Instant le) {
        return new Jalons(prisEnCharge(le).prisEnChargeLe(), Optional.of(le));
    }

    public Jalons rouvert() {
        return new Jalons(prisEnChargeLe, Optional.empty());
    }
}
