package ca.vinaitsolution.pci.alerte.domaine.valeur;

import java.time.LocalDateTime;
import java.util.Objects;

/** Mouvement à l'origine d'une alerte : séjour, installation de destination, nature (code neutre) et moment (règle 2). */
public record MouvementRef(SejourRef sejour, InstallationRef installation, String nature, LocalDateTime moment) {

    public MouvementRef {
        Objects.requireNonNull(sejour, "sejour");
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(nature, "nature");
        Objects.requireNonNull(moment, "moment");
    }
}
