package ca.vinaitsolution.pci.eclosion.domaine.valeur;

import java.util.List;
import java.util.Objects;

/** Règles de signal du tenant (règle 6) : au plus {@value #MAXIMUM}, une par programme. */
public record ReglesSignal(List<RegleSignal> regles) {

    public static final int MAXIMUM = 50;
    public static final ReglesSignal AUCUNE = new ReglesSignal(List.of());

    public ReglesSignal {
        regles = List.copyOf(Objects.requireNonNull(regles, "regles"));
        if (regles.size() > MAXIMUM || regles.stream().map(RegleSignal::programme).distinct().count() != regles.size()) {
            throw new IllegalArgumentException("règles de signal invalides");
        }
    }
}
