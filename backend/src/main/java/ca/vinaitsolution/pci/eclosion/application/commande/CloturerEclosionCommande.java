package ca.vinaitsolution.pci.eclosion.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public record CloturerEclosionCommande(LocataireId locataire, UUID eclosion, Optional<LocalDate> fin, Acteur auteur) {
}
