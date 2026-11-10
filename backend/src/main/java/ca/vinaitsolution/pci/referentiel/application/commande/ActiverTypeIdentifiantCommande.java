package ca.vinaitsolution.pci.referentiel.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.TypeIdentifiantId;

import java.util.Optional;

public record ActiverTypeIdentifiantCommande(LocataireId locataire, TypeIdentifiantId type,
                                             Optional<String> justification) {
}
