package ca.vinaitsolution.pci.surveillance.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Date d'effet absente : aujourd'hui. */
public record PublierVersionCommande(LocataireId locataire, UUID definition, Optional<LocalDate> effetDu, Acteur approbateur) {
}
