package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.util.Objects;
import java.util.Optional;

/**
 * Données facultatives d'une ligne de portage ou de précaution reprise, absentes du gabarit : identification de l'usager, qui permet
 * de créer son dossier (ST-53), et origine du portage ou de la précaution, conservée avec lui (ST-54).
 */
public record ComplementsRepris(Optional<IdentiteReprise> identite, OrigineReprise origine) {

    public static final ComplementsRepris AUCUN = new ComplementsRepris(Optional.empty(), OrigineReprise.AUCUNE);

    public ComplementsRepris {
        Objects.requireNonNull(identite, "identite");
        Objects.requireNonNull(origine, "origine");
    }
}
