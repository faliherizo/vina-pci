package ca.vinaitsolution.pci.surveillance.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public record CreerDefinitionCommande(LocataireId locataire, String code, Map<String, String> libelles, Optional<UUID> programme) {

    public CreerDefinitionCommande {
        libelles = Map.copyOf(libelles);
    }
}
