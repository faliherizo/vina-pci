package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.util.Objects;
import java.util.Optional;

/** Issue d'une ligne de reprise (ST-47) : son numéro, son sort et, si elle est rejetée, le code stable du motif. */
public record IssueLigneReprise(int ligne, Sort sort, Optional<String> cause) {

    /** Sort d'une ligne. */
    public enum Sort {
        REPRISE,
        HORS_PROFONDEUR,
        DOUBLON,
        REJETEE
    }

    public IssueLigneReprise {
        Objects.requireNonNull(sort, "sort");
        Objects.requireNonNull(cause, "cause");
    }

    public static IssueLigneReprise rejetee(int ligne, String cause) {
        return new IssueLigneReprise(ligne, Sort.REJETEE, Optional.of(cause));
    }

    public static IssueLigneReprise de(int ligne, Sort sort) {
        return new IssueLigneReprise(ligne, sort, Optional.empty());
    }
}
