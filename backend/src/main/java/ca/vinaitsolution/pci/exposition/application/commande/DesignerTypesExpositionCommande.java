package ca.vinaitsolution.pci.exposition.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;
import java.util.UUID;

public record DesignerTypesExpositionCommande(LocataireId locataire, Optional<UUID> catalogue) {
}
