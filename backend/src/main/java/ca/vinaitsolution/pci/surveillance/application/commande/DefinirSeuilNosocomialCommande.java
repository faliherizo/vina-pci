package ca.vinaitsolution.pci.surveillance.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;

/** Seuil d'acquisition nosocomiale en heures (ST-17) ; absent : retiré (acquisition indéterminée). */
public record DefinirSeuilNosocomialCommande(LocataireId locataire, Optional<Integer> heures) {
}
