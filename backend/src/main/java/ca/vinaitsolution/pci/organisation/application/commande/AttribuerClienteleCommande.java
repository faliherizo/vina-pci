package ca.vinaitsolution.pci.organisation.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.UniteId;

import java.util.Optional;
import java.util.UUID;

/** Clientèle d'une unité (ST-36 b) ; vide = retrait de la clientèle. */
public record AttribuerClienteleCommande(LocataireId locataire, InstallationId installation, UniteId unite, Optional<UUID> clientele) {
}
