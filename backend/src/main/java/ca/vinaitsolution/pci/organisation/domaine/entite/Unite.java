package ca.vinaitsolution.pci.organisation.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.Description;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.UniteId;

import java.util.Objects;

/** Unité de soins d'une installation ; créée seulement par {@link Installation#ouvrirUnite}. */
public record Unite(UniteId id, LocataireId locataire, InstallationId installation, Description description) {

    public Unite {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(description, "description");
    }
}
