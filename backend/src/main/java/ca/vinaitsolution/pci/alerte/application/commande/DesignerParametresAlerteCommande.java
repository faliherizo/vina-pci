package ca.vinaitsolution.pci.alerte.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;
import java.util.UUID;

public record DesignerParametresAlerteCommande(LocataireId locataire, Optional<UUID> agents, Optional<UUID> motifsFin) {
}
