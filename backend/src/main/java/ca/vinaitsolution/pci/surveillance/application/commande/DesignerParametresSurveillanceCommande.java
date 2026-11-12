package ca.vinaitsolution.pci.surveillance.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;
import java.util.UUID;

public record DesignerParametresSurveillanceCommande(LocataireId locataire, Optional<UUID> catalogueProgrammes) {
}
