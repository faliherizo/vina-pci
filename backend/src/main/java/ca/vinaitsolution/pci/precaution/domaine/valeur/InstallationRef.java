package ca.vinaitsolution.pci.precaution.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Installation où la précaution s'applique (module organisation) ; fonde la portée de l'utilisateur (MT-07). */
public record InstallationRef(UUID valeur) {

    public InstallationRef {
        Objects.requireNonNull(valeur, "valeur");
    }
}
