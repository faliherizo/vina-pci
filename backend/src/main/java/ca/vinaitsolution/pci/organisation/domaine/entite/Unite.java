package ca.vinaitsolution.pci.organisation.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.ClienteleId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.Description;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.UniteId;

import java.util.Objects;
import java.util.Optional;

/**
 * Unité de soins d'une installation ; créée seulement par {@link Installation#ouvrirUnite}. Sa clientèle (ST-36 b) est une valeur du
 * catalogue désigné par le tenant ; la vigueur de la valeur est vérifiée par l'application.
 */
public record Unite(UniteId id, LocataireId locataire, InstallationId installation, Description description,
                    Optional<ClienteleId> clientele) {

    public Unite {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(clientele, "clientele");
    }

    /** Unité sans clientèle attribuée. */
    public Unite(UniteId id, LocataireId locataire, InstallationId installation, Description description) {
        this(id, locataire, installation, description, Optional.empty());
    }

    /** La même unité, rangée dans cette clientèle ({@code Optional.empty()} : retrait). */
    public Unite attribuerClientele(Optional<ClienteleId> nouvelle) {
        return new Unite(id, locataire, installation, description, nouvelle);
    }
}
