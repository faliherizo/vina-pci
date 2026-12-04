package ca.vinaitsolution.pci.organisation.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;
import java.util.UUID;

/** Désignation du catalogue des clientèles des unités (ST-36 b) ; vide = plus aucun catalogue désigné. */
public record DesignerCatalogueClientelesCommande(LocataireId locataire, Optional<UUID> catalogue) {
}
