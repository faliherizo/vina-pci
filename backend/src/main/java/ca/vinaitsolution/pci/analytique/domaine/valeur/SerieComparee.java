package ca.vinaitsolution.pci.analytique.domaine.valeur;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Une courbe d'une comparaison (ST-35) : installation (vide : toute la portée) et période tracées. */
public record SerieComparee(Optional<UUID> installation, Periode periode) {

    public SerieComparee {
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(periode, "periode");
    }
}
