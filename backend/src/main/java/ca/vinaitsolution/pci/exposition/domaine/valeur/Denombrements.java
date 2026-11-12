package ca.vinaitsolution.pci.exposition.domaine.valeur;

import java.util.Map;
import java.util.Objects;

/** Mode de dénombrement de chaque type d'exposition désigné (règle 3) ; au plus {@value #MAXIMUM} types. */
public record Denombrements(Map<ValeurRef, ModeDenombrement> modes) {

    public static final int MAXIMUM = 200;
    public static final Denombrements AUCUN = new Denombrements(Map.of());

    public Denombrements {
        modes = Map.copyOf(Objects.requireNonNull(modes, "modes"));
        if (modes.size() > MAXIMUM) {
            throw new IllegalArgumentException("trop de types");
        }
    }
}
