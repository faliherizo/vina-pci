package ca.vinaitsolution.pci.mortalite.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Installation du décès (module organisation) : porte la portée de l'utilisateur et le filtre du rapport (H-7). */
public record InstallationRef(UUID valeur) {

    public InstallationRef {
        Objects.requireNonNull(valeur, "valeur");
    }
}
